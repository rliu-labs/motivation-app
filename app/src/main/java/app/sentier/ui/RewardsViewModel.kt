/*
 * Sentier — appli de motivation personnelle.
 * Copyright (C) 2026 Les auteurs de Sentier
 * Licence GPL-3.0 ou ultérieure, voir le fichier LICENSE.
 */
package app.sentier.ui

import app.sentier.domain.tr
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import app.sentier.data.ChallengeRepository
import app.sentier.data.GameRepository
import app.sentier.data.SeasonRepository
import app.sentier.data.Settings
import app.sentier.domain.Challenge
import app.sentier.domain.Treasure
import app.sentier.ui.common.app
import app.sentier.ui.celebrate.Celebration
import app.sentier.ui.celebrate.ChestPopup
import app.sentier.ui.progress.GameIcons
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Le coffre à l'écran ; [popup] est vide le temps que son contenu soit enregistré. */
data class ChestDialog(val popup: ChestPopup? = null)

/**
 * Surveille, tant que l'appli est ouverte, les défis relevés (pour verser leur bonus aussitôt)
 * et les trésors gagnés (pour les annoncer, où que l'on soit dans l'appli).
 */
class RewardsViewModel(
    private val gameRepo: GameRepository,
    private val challenges: ChallengeRepository,
    private val settings: Settings,
    private val seasons: SeasonRepository? = null,
) : ViewModel() {

    private val _challengeDone = MutableSharedFlow<Challenge>(extraBufferCapacity = 8)
    /** Défis qui viennent d'être relevés. */
    val challengeDone: SharedFlow<Challenge> = _challengeDone
    private val _questBonus = MutableSharedFlow<Unit>(extraBufferCapacity = 2)
    /** Les trois quêtes de la semaine viennent d'être accomplies. */
    val questBonus: SharedFlow<Unit> = _questBonus

    private val _chest = MutableStateFlow<ChestDialog?>(null)
    /** Coffre en cours d'ouverture ou annoncé : les autres fêtes attendent qu'il soit fermé. */
    val chest: StateFlow<ChestDialog?> = _chest

    /** Ouvre le coffre du jour [day] et annonce son contenu. */
    fun openChest(day: Long) {
        if (_chest.value != null) return
        // Posé avant d'enregistrer le gain : un niveau gagné grâce au coffre ne passe pas devant.
        _chest.value = ChestDialog()
        viewModelScope.launch {
            _chest.value = gameRepo.openChest(day)?.let { reward ->
                val g = gameRepo.observe().first()
                ChestDialog(ChestPopup(reward, g.gold, g.level, g.streak.freezes))
            }
        }
    }

    fun dismissChest() {
        _chest.value = null
    }

    /** Trésors gagnés pas encore annoncés (le plus précieux en dernier). */
    val newTreasures: StateFlow<List<Treasure>> =
        combine(gameRepo.observe(), settings.treasuresSeen) { g, seen -> g.treasures.filter { it.owned && it.id !in seen } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** Niveau ou badge à fêter (null s'il n'y a rien de nouveau). */
    val celebration: StateFlow<Celebration?> =
        combine(gameRepo.observe(), settings.celebrated) { g, done ->
            val unlocked = (g.badges + g.rareBadges).filter { it.unlocked }
            if (done == null) {
                // Premier lancement avec cette version : rien de ce qui est déjà acquis n'est refêté.
                settings.setCelebrated(g.level.level, unlocked.map { it.id }.toSet())
                return@combine null
            }
            val (level, badges) = done
            val badge = unlocked.firstOrNull { it.id !in badges }
            when {
                g.level.level > level -> Celebration(
                    key = "level-${g.level.level}",
                    title = tr("Niveau ${g.level.level} !", "Level ${g.level.level}!"),
                    text = tr("Bravo, tu passes au niveau ${g.level.level}. Continue comme ça : chaque action compte.", "Well done, you reach level ${g.level.level}. Keep it up: every action counts."),
                    icon = Icons.Filled.Star,
                )
                badge != null -> Celebration(
                    key = "badge-${badge.id}",
                    title = (if (badge.rare) tr("Badge rare obtenu : ", "Rare badge earned: ") else tr("Badge obtenu : ", "Badge earned: ")) + badge.title,
                    text = badge.description + ".",
                    icon = GameIcons.of(badge.icon),
                )
                else -> null
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    /** La fête a été vue. S'il y a encore autre chose à fêter (un badge en plus du niveau), il suit. */
    fun dismissCelebration() = viewModelScope.launch {
        val shown = celebration.value ?: return@launch
        val g = gameRepo.observe().first()
        val (level, badges) = settings.celebrated.first() ?: (g.level.level to emptySet())
        if (shown.key.startsWith("level-")) {
            settings.setCelebrated(g.level.level, badges)
        } else {
            settings.setCelebrated(level, badges + shown.key.removePrefix("badge-"))
        }
    }

    init {
        viewModelScope.launch {
            challenges.observe().collect { week ->
                if (week.list.any { it.done && it.index !in week.rewarded } || (week.allDone && !week.bonusPaid)) {
                    runCatching { challenges.sync() }.getOrNull()?.let { paid ->
                        paid.quests.forEach { _challengeDone.tryEmit(it) }
                        if (paid.bonus) _questBonus.tryEmit(Unit)
                    }
                }
            }
        }
        seasons?.let { repo ->
            viewModelScope.launch {
                repo.observe().collect { s ->
                    val c = s.active
                    if (c != null && c.done && !c.rewarded) runCatching { repo.sync() }
                }
            }
        }
    }

    fun markSeen(treasures: List<Treasure>) = viewModelScope.launch { settings.addTreasuresSeen(treasures.map { it.id }) }

    companion object {
        val Factory = viewModelFactory { initializer { RewardsViewModel(app().game, app().challenges, app().settings, app().seasons) } }
    }
}
