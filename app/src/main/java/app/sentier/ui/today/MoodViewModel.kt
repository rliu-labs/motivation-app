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
import app.sentier.data.MoodRepository
import app.sentier.ui.common.app
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Humeur d'aujourd'hui : le niveau choisi (1 à 5) ou null. */
class MoodViewModel(private val repo: MoodRepository) : ViewModel() {
    val level: StateFlow<Int?> = repo.observeToday().map { it?.level }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    /** Choisir l'humeur ; toucher à nouveau la même l'efface. */
    fun choose(level: Int) {
        viewModelScope.launch { if (this@MoodViewModel.level.value == level) repo.clear() else repo.set(level) }
    }

    companion object {
        val Factory = viewModelFactory { initializer { MoodViewModel(app().moods) } }
    }
}
