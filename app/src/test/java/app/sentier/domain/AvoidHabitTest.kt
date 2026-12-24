/*
 * Sentier — appli de motivation personnelle.
 * Copyright (C) 2026 Les auteurs de Sentier
 * Licence GPL-3.0 ou ultérieure, voir le fichier LICENSE.
 */
package app.sentier.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class AvoidHabitTest {
    @Test
    fun countsFromCreationWithoutAnySlip() {
        assertEquals(10L, AvoidHabit.daysWithout(mapOf(105L to 1.0), createdDay = 100, today = 110))
    }

    @Test
    fun countsFromTheLastSlip() {
        val values = mapOf(102L to -1.0, 107L to -1.0, 108L to 1.0)
        assertEquals(3L, AvoidHabit.daysWithout(values, createdDay = 100, today = 110))
        assertEquals(0L, AvoidHabit.daysWithout(values + (110L to -1.0), createdDay = 100, today = 110))
    }
}
