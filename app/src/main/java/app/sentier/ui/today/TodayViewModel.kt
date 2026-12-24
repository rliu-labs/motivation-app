/*
 * Sentier — appli de motivation personnelle.
 * Copyright (C) 2026 Les auteurs de Sentier
 * Licence GPL-3.0 ou ultérieure, voir le fichier LICENSE.
 */
package app.sentier.ui.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import app.sentier.domain.Recurrence
import app.sentier.domain.QuickAddParser
import app.sentier.notify.TaskReminders
import app.sentier.data.CompletionResult
import app.sentier.data.Gain
import app.sentier.data.TaskList
import app.sentier.data.TaskRepository
import app.sentier.data.TaskWithCounts
import app.sentier.data.isDoneOn
import app.sentier.SentierApplication
import app.sentier.ui.common.app
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import app.sentier.domain.Companion as CompanionRules
import app.sentier.domain.ChestState
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class TodayState(
    val today: LocalDate,
    val todo: List<TaskWithCounts> = emptyList(),
    val done: List<TaskWithCounts> = emptyList(),
    val lists: Map<Long, TaskList> = emptyMap(),
    val loading: Boolean = true,
    /** Les tâches du Top 3 choisi pour aujourd'hui (à faire ou faites), dans l'ordre du choix. */
    val top3: List<TaskWithCounts> = emptyList(),
    /** Identifiants des tâches du Top 3 déjà faites. */
    val top3Done: Set<Long> = emptySet(),
) {
    val total: Int get() = todo.size + done.size
    /** Tâches à faire dont l'échéance est dépassée. */
    val late: List<TaskWithCounts> get() = todo.filter { it.dueDay != null && it.dueDay < today.toEpochDay() }
}

class TodayViewModel(private val app: SentierApplication) : ViewModel() {
    private val repo = app.tasks


    private val today = repo.today()

    val state: StateFlow<TodayState> = combine(repo.observeToday(), repo.observeLists(), app.settings.top3) { tasks, lists, top ->
        val todayDay = today.toEpochDay()
        val (done, todo) = tasks.partition { it.isDoneOn(todayDay) }
        val byId = tasks.associateBy { it.id }
        val chosen = if (top.first == todayDay) top.second.mapNotNull(byId::get) else emptyList()
        TodayState(
            today, todo, done, lists.associateBy { it.id }, loading = false,
            top3 = chosen, top3Done = chosen.filter { it.isDoneOn(todayDay) }.map { it.id }.toSet(),
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TodayState(today))

    private val _top3Bonus = MutableSharedFlow<Gain>(extraBufferCapacity = 1)
    /** Le Top 3 du jour vient d'être accompli : bonus à annoncer. */
    val top3Bonus: SharedFlow<Gain> = _top3Bonus

    init {
        // Dès que les trois tâches choisies sont faites, le bonus du jour est versé (une seule fois).
        viewModelScope.launch {
            state.collect { s ->
                if (s.top3.size == 3 && s.top3Done.size == 3) app.game.onTop3Done(today.toEpochDay())?.let(_top3Bonus::tryEmit)
            }
        }
    }

    val companionName: StateFlow<String> = app.settings.companionName
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CompanionRules.DEFAULT_NAME)

    fun renameCompanion(name: String) = viewModelScope.launch { app.settings.setCompanionName(name) }

    val hiddenBlocks: StateFlow<Set<String>> = app.settings.hiddenBlocks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    /** Vrai si la journée d'aujourd'hui est en « petite énergie ». */
    val lowEnergy: StateFlow<Boolean> = app.settings.lowEnergyDay
        .map { it == today.toEpochDay() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    fun setLowEnergy(on: Boolean) = viewModelScope.launch { app.settings.setLowEnergyDay(if (on) today.toEpochDay() else null) }

    /** Choisit (ou change) le Top 3 du jour : jusqu'à trois tâches. */
    fun setTop3(ids: List<Long>) = viewModelScope.launch { app.settings.setTop3(today.toEpochDay(), ids.distinct().take(3)) }

    /** Le coffre surprise du jour, remis à jour à chaque gain. */
    val chest: StateFlow<ChestState> = app.game.observe()
        .map { app.game.chestState(today.toEpochDay()) }
        .distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ChestState())

    private val _completions = MutableSharedFlow<CompletionResult>(extraBufferCapacity = 1)
    /** Validations, pour afficher « Bravo » et proposer « Annuler ». */
    val completions: SharedFlow<CompletionResult> = _completions

    /** Dernière validation de chaque tâche répétée, pour pouvoir la décocher. */
    private val recentCompletions = mutableMapOf<Long, CompletionResult>()

    fun toggle(task: TaskWithCounts, isDone: Boolean) = viewModelScope.launch {
        if (isDone) {
            val previous = recentCompletions.remove(task.id)
            when {
                task.completedAt != null -> repo.uncomplete(task.id)
                previous != null -> repo.undo(previous)
            }
        } else {
            repo.complete(task.id)?.let {
                if (it.nextDue != null) recentCompletions[task.id] = it
                _completions.tryEmit(it)
            }
        }
    }

    fun undo(result: CompletionResult) = viewModelScope.launch {
        recentCompletions.remove(result.before.id)
        repo.undo(result)
    }

    /** Nouvel ordre choisi en faisant glisser les tâches (le même que « Mon ordre » dans l'onglet Tâches). */
    fun reorder(ids: List<Long>) = viewModelScope.launch { repo.reorder(ids) }

    /** Ramène à aujourd'hui toutes les tâches en retard. */
    fun moveLateToToday() = viewModelScope.launch {
        repo.postpone(state.value.late.map { it.id }, today)
    }

    fun add(title: String, recurrence: Recurrence? = null, fromCompletion: Boolean = false) =
        viewModelScope.launch {
            val q = QuickAddParser.parse(title, today)
            val id = repo.addTask(q.title, dueDay = q.day ?: today, recurrence = recurrence, repeatFromCompletion = fromCompletion, reminderMinute = q.minute)
            if (q.minute != null) runCatching { TaskReminders.update(app, id) }
        }

    companion object {
        val Factory = viewModelFactory { initializer { TodayViewModel(app()) } }
    }
}
