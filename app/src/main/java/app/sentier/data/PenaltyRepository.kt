/*
 * Sentier — appli de motivation personnelle.
 * Copyright (C) 2026 Les auteurs de Sentier
 * Licence GPL-3.0 ou ultérieure, voir le fichier LICENSE.
 */
package app.sentier.data

import app.sentier.domain.GameRules
import app.sentier.domain.PenaltySettings
import app.sentier.domain.Penalties
import kotlinx.coroutines.flow.first
import java.time.LocalDate

/** Une pénalité tombée pour un jour manqué. [xp] et [gold] sont positifs (ce qui a été retiré). */
data class AppliedPenalty(val day: Long, val done: Int, val required: Int, val xp: Int, val gold: Int)

/** Résultat d'un examen : les pénalités tombées et le dernier jour examiné. */
data class PenaltyRun(val applied: List<AppliedPenalty>, val settledThrough: Long)

/**
 * Examine les journées terminées et retire l'XP et l'or prévus quand le minimum de tâches n'a pas été fait.
 * Un jour de repos, la pause et les jours sauvés par un jour de repos ou un gel de série sont pardonnés.
 */
class PenaltyRepository(
    private val gameDao: GameDao,
    private val taskDao: TaskDao,
    private val game: GameRepository,
) {
    /**
     * Examine les jours de [settledThrough] + 1 à la veille d'aujourd'hui (au plus [MAX_BACKLOG] jours en arrière,
     * jamais avant [PenaltySettings.startDay]). Chaque jour ne peut coûter qu'une seule fois.
     */
    suspend fun settle(settings: PenaltySettings, settledThrough: Long): PenaltyRun {
        val today = game.today().toEpochDay()
        if (!settings.on) return PenaltyRun(emptyList(), settledThrough)
        val from = maxOf(settledThrough + 1, settings.startDay, today - MAX_BACKLOG)
        val to = today - 1
        if (from > to) return PenaltyRun(emptyList(), maxOf(settledThrough, to))
        val absorbed = game.observe().first().streak.absorbedDays
        val applied = mutableListOf<AppliedPenalty>()
        for (day in from..to) {
            if (LocalDate.ofEpochDay(day).let(settings::isOff) || day in absorbed) continue
            if (gameDao.countEventsEver(GameEvent.PENALTY, day) > 0) continue
            val done = gameDao.countKindOnDay(GameEvent.TASK, day)
            val planned = done + taskDao.countOpenDueBy(day)
            val raw = Penalties.loss(settings, done, planned)
            if (!raw.any) continue
            val level = GameRules.levelOf(gameDao.totalXp())
            val loss = Penalties.capped(raw, level.xpInLevel, gameDao.gold())
            if (!loss.any) continue
            gameDao.insertEvent(GameEvent(kind = GameEvent.PENALTY, refId = day, day = day, xp = -loss.xp, gold = -loss.gold))
            applied += AppliedPenalty(day, done, Penalties.required(settings, planned), loss.xp, loss.gold)
        }
        return PenaltyRun(applied, to)
    }

    companion object {
        /** Au plus une semaine de retard : après de longues vacances, on ne tombe pas sur une avalanche. */
        const val MAX_BACKLOG = 7L
    }
}
