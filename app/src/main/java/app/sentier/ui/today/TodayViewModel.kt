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
import app.sentier.data.CompletionResult
import app.sentier.data.TaskList
import app.sentier.data.TaskRepository
import app.sentier.data.TaskWithCounts
import app.sentier.data.isDoneOn
import app.sentier.ui.common.app
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class TodayState(
    val today: LocalDate,
    val todo: List<TaskWithCounts> = emptyList(),
    val done: List<TaskWithCounts> = emptyList(),
    val lists: Map<Long, TaskList> = emptyMap(),
    val loading: Boolean = true,
) {
    val total: Int get() = todo.size + done.size
    /** Tâches à faire dont l'échéance est dépassée. */
    val late: List<TaskWithCounts> get() = todo.filter { it.dueDay != null && it.dueDay < today.toEpochDay() }
}

class TodayViewModel(private val repo: TaskRepository) : ViewModel() {

    private val today = repo.today()

    val state: StateFlow<TodayState> = combine(repo.observeToday(), repo.observeLists()) { tasks, lists ->
        val todayDay = today.toEpochDay()
        val (done, todo) = tasks.partition { it.isDoneOn(todayDay) }
        TodayState(today, todo, done, lists.associateBy { it.id }, loading = false)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TodayState(today))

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
        viewModelScope.launch { repo.addTask(title, dueDay = today, recurrence = recurrence, repeatFromCompletion = fromCompletion) }

    companion object {
        val Factory = viewModelFactory { initializer { TodayViewModel(app().tasks) } }
    }
}
