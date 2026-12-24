/*
 * Sentier — appli de motivation personnelle.
 * Copyright (C) 2026 Les auteurs de Sentier
 * Licence GPL-3.0 ou ultérieure, voir le fichier LICENSE.
 */
package app.sentier.domain

/**
 * Journée « petite énergie » : au lieu de toute la liste, on ne montre que l'essentiel.
 * C'est seulement un affichage : rien n'est supprimé, reporté ni compté autrement.
 */
object LowEnergy {
    const val MAX_TASKS = 3

    /** Les tâches à montrer : le Top 3 encore à faire, sinon les premières de la liste (dans ton ordre). */
    fun <T> tasks(todo: List<T>, top3: List<T>, top3Chosen: Boolean): List<T> =
        if (top3Chosen) top3.filter { it in todo } else todo.take(MAX_TASKS)

    /** La seule habitude proposée : la première encore à faire, sinon aucune. */
    fun <T> habit(habits: List<T>, isDone: (T) -> Boolean): T? = habits.firstOrNull { !isDone(it) }
}
