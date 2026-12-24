/*
 * Sentier — appli de motivation personnelle.
 * Copyright (C) 2026 Les auteurs de Sentier
 * Licence GPL-3.0 ou ultérieure, voir le fichier LICENSE.
 */
package app.sentier.ui.routine

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import app.sentier.SentierApplication
import app.sentier.data.Gain
import app.sentier.data.Habit
import app.sentier.data.HabitWithStats
import app.sentier.domain.RoutineKind
import app.sentier.ui.common.app
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class RoutineState(
    val kind: RoutineKind,
    val today: Long = 0,
    /** Les habitudes de la routine, dans l'ordre choisi (celles qui n'existent plus ou sont archivées sont écartées). */
    val items: List<HabitWithStats> = emptyList(),
    /** Toutes les habitudes qu'on peut mettre dans une routine (oui/non, non archivées). */
    val choices: List<Habit> = emptyList(),
    val loading: Boolean = true,
) {
    val done: Int get() = items.count { it.isDoneOn(today) }
    val complete: Boolean get() = items.isNotEmpty() && done == items.size
}

class RoutineViewModel(private val app: SentierApplication, private val kind: RoutineKind) : ViewModel() {
    private val today = app.habits.today().toEpochDay()

    val state: StateFlow<RoutineState> = combine(app.settings.routine(kind), app.habits.observeHabitsWithStats()) { ids, habits ->
        val byId = habits.filter { !it.habit.archived && !it.habit.isNumeric && !it.isSkippedOn(today) }.associateBy { it.habit.id }
        RoutineState(
            kind, today,
            items = ids.mapNotNull(byId::get),
            choices = byId.values.map { it.habit },
            loading = false,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RoutineState(kind, today))

    private val _bonus = MutableSharedFlow<Gain>(extraBufferCapacity = 1)
    /** La routine vient d'être terminée : bonus à annoncer. */
    val bonus: SharedFlow<Gain> = _bonus

    init {
        viewModelScope.launch {
            state.collect { s -> if (s.complete) app.game.onRoutineDone(kind, today)?.let(_bonus::tryEmit) }
        }
    }

    fun toggle(habit: Habit) = viewModelScope.launch { app.habits.toggle(habit) }

    fun save(ids: List<Long>) = viewModelScope.launch { app.settings.setRoutine(kind, ids) }

    companion object {
        fun factory(kind: RoutineKind) = viewModelFactory { initializer { RoutineViewModel(app(), kind) } }
    }
}
