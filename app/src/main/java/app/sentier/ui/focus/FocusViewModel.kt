/*
 * Sentier — appli de motivation personnelle.
 * Copyright (C) 2026 Les auteurs de Sentier
 * Licence GPL-3.0 ou ultérieure, voir le fichier LICENSE.
 */
package app.sentier.ui.focus

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import app.sentier.SentierApplication
import app.sentier.data.FocusSession
import app.sentier.data.Gain
import app.sentier.data.isDoneOn
import app.sentier.notify.Focus
import app.sentier.ui.common.app
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Une séance qui vient de se terminer, à fêter. */
data class FocusResult(val minutes: Int, val gain: Gain?)

class FocusViewModel(private val app: SentierApplication) : ViewModel() {
    val session: StateFlow<FocusSession?> = app.settings.focus
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    /** Titres des tâches du jour encore à faire, à proposer pour la séance. */
    val tasks: StateFlow<List<String>> = app.tasks.observeToday()
        .map { list -> list.filter { !it.isDoneOn(app.tasks.today().toEpochDay()) }.map { it.title } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _result = MutableStateFlow<FocusResult?>(null)
    val result: StateFlow<FocusResult?> = _result

    fun start(minutes: Int, task: String) = viewModelScope.launch {
        _result.value = null
        Focus.start(app, minutes, task)
    }

    fun cancel() = viewModelScope.launch { Focus.cancel(app) }

    /** À appeler à chaque seconde : termine la séance dès que l'heure est passée. */
    fun checkDone() = viewModelScope.launch {
        Focus.finishIfDue(app)?.let { (s, gain) -> _result.value = FocusResult(s.minutes, gain) }
    }

    fun dismissResult() { _result.value = null }

    companion object {
        val Factory = viewModelFactory { initializer { FocusViewModel(app()) } }
    }
}
