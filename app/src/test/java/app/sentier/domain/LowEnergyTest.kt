/*
 * Sentier — appli de motivation personnelle.
 * Copyright (C) 2026 Les auteurs de Sentier
 * Licence GPL-3.0 ou ultérieure, voir le fichier LICENSE.
 */
package app.sentier.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LowEnergyTest {
    @Test
    fun showsFirstThreeTasksWithoutTop3() {
        assertEquals(listOf(1, 2, 3), LowEnergy.tasks(listOf(1, 2, 3, 4, 5), emptyList(), top3Chosen = false))
    }

    @Test
    fun showsOnlyTheRemainingTop3WhenChosen() {
        assertEquals(listOf(4), LowEnergy.tasks(listOf(1, 4, 5), listOf(4, 9), top3Chosen = true))
    }

    @Test
    fun proposesTheFirstHabitStillToDo() {
        assertEquals(2, LowEnergy.habit(listOf(1, 2, 3)) { it == 1 })
        assertNull(LowEnergy.habit(listOf(1)) { true })
    }
}
