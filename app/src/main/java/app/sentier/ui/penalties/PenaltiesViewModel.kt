/*
 * Sentier — appli de motivation personnelle.
 * Copyright (C) 2026 Les auteurs de Sentier
 * Licence GPL-3.0 ou ultérieure, voir le fichier LICENSE.
 */
package app.sentier.ui.penalties

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import app.sentier.SentierApplication
import app.sentier.domain.PenaltySettings
import app.sentier.ui.common.app
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PenaltiesViewModel(private val app: SentierApplication) : ViewModel() {
    val settings: StateFlow<PenaltySettings> = app.settings.penalties
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PenaltySettings())

    fun update(new: PenaltySettings) {
        viewModelScope.launch { app.settings.setPenalties(new) }
    }

    companion object {
        val Factory = viewModelFactory { initializer { PenaltiesViewModel(app()) } }
    }
}
