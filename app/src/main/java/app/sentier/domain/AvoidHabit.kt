/*
 * Sentier — appli de motivation personnelle.
 * Copyright (C) 2026 Les auteurs de Sentier
 * Licence GPL-3.0 ou ultérieure, voir le fichier LICENSE.
 */
package app.sentier.domain

/** Compteur des habitudes à éviter. */
object AvoidHabit {
    /** Jours écoulés depuis le dernier écart, ou depuis la création s'il n'y en a aucun (jours en epoch day). */
    fun daysWithout(values: Map<Long, Double>, createdDay: Long, today: Long): Long {
        val last = values.entries.filter { it.value == app.sentier.data.Habit.RELAPSE && it.key <= today }.maxOfOrNull { it.key }
        return (today - (last ?: createdDay)).coerceAtLeast(0)
    }

    fun label(days: Long): String =
        if (days <= 1) tr("$days jour sans", "$days day without") else tr("$days jours sans", "$days days without")
}
