/*
 * Sentier — appli de motivation personnelle.
 * Copyright (C) 2026 Les auteurs de Sentier
 * Licence GPL-3.0 ou ultérieure, voir le fichier LICENSE.
 */
package app.sentier.data

import app.sentier.domain.Moods
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

/** Humeur du jour : un emoji de 1 à 5 par jour, modifiable et effaçable. */
class MoodRepository(
    private val dao: HabitDao,
    private val clock: () -> LocalDate = { LocalDate.now() },
    private val now: () -> Long = { System.currentTimeMillis() },
) {
    fun today(): LocalDate = clock()

    fun observeToday(): Flow<Mood?> = dao.observeMood(today().toEpochDay())

    /** Enregistre l'humeur d'un jour (aujourd'hui par défaut) ; une valeur hors 1 à 5 est refusée. */
    suspend fun set(level: Int, day: LocalDate = today()) {
        require(level in Moods.MIN..Moods.MAX) { "Humeur hors limites : $level" }
        dao.putMood(Mood(day.toEpochDay(), level, now()))
    }

    suspend fun clear(day: LocalDate = today()) = dao.deleteMood(day.toEpochDay())
}
