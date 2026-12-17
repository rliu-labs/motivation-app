package app.sentier.domain

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PenaltiesTest {
    private val on = PenaltySettings(on = true)

    @Test
    fun defaultsAreOffAndGentle() {
        val d = PenaltySettings()
        assertFalse(d.on)
        assertEquals(3, d.minTasks)
        assertEquals(10, d.xpPerMissing)
        assertEquals(2, d.goldPerMissing)
        assertEquals(30, d.maxXp)
        assertEquals(6, d.maxGold)
    }

    @Test
    fun costGrowsWithMissingTasksUpToTheCap() {
        assertEquals(PenaltyLoss(0, 0, 0), Penalties.loss(on, done = 3, planned = 6))
        assertEquals(PenaltyLoss(1, 10, 2), Penalties.loss(on, done = 2, planned = 6))
        assertEquals(PenaltyLoss(3, 30, 6), Penalties.loss(on, done = 0, planned = 6))
        val strict = on.copy(minTasks = 5, maxXp = 30, maxGold = 6)
        assertEquals(PenaltyLoss(5, 30, 6), Penalties.loss(strict, done = 0, planned = 9))
    }

    @Test
    fun nothingPlannedMeansNothingExpected() {
        assertFalse(Penalties.loss(on, done = 0, planned = 0).any)
        // Deux tâches prévues, aucune faite : seulement 2 manquantes, pas 3.
        assertEquals(2, Penalties.loss(on, done = 0, planned = 2).missing)
    }

    @Test
    fun xpAndGoldAreIndependent() {
        val xpOnly = on.copy(goldPerMissing = 0)
        assertEquals(PenaltyLoss(3, 30, 0), Penalties.loss(xpOnly, 0, 5))
        val off = on.copy(xpPerMissing = 0, goldPerMissing = 0)
        assertFalse(Penalties.loss(off, 0, 5).any)
    }

    @Test
    fun neverLoseALevelNorGoldYouDoNotHave() {
        val loss = PenaltyLoss(3, 30, 6)
        assertEquals(PenaltyLoss(3, 12, 6), Penalties.capped(loss, xpInLevel = 12, gold = 50))
        assertEquals(PenaltyLoss(3, 30, 1), Penalties.capped(loss, xpInLevel = 40, gold = 1))
        assertFalse(Penalties.capped(loss, xpInLevel = 0, gold = 0).any)
    }

    @Test
    fun restDaysAndPause() {
        val sunday = LocalDate.of(2026, 12, 20)
        val monday = LocalDate.of(2026, 12, 21)
        assertTrue(on.isOff(sunday))
        assertFalse(on.isOff(monday))
        assertTrue(on.copy(paused = true).isOff(monday))
        assertFalse(on.copy(restDays = emptySet()).isOff(sunday))
    }

    @Test
    fun restMaskRoundTrips() {
        val days = setOf(1, 6, 7)
        assertEquals(days, PenaltySettings.restFromMask(PenaltySettings.restMask(days)))
        assertEquals(emptySet<Int>(), PenaltySettings.restFromMask(0))
    }

    @Test
    fun sanitizedKeepsValuesInRange() {
        val s = with(PenaltySettings.Companion) {
            PenaltySettings(minTasks = 99, xpPerMissing = 500, goldPerMissing = -3, maxXp = 9999, maxGold = -1, restDays = setOf(0, 3, 9)).sanitized()
        }
        assertEquals(10, s.minTasks)
        assertEquals(20, s.xpPerMissing)
        assertEquals(0, s.goldPerMissing)
        assertEquals(100, s.maxXp)
        assertEquals(0, s.maxGold)
        assertEquals(setOf(3), s.restDays)
    }
}
