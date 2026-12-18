package app.sentier.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MoodTest {
    @Test
    fun habitRateAndTasksCompareGoodDaysWithOthers() {
        val moods = mapOf(1L to 5, 2L to 4, 3L to 5, 4L to 2, 5L to 3, 6L to 1)
        val rate = MoodInsights.rate(moods, 0L) { it in 1L..3L }
        assertEquals(1.0, rate.goodRate, 0.001)
        assertEquals(0.0, rate.otherRate, 0.001)
        assertTrue(rate.comparable)
        assertEquals(1.0, rate.gap, 0.001)
        val tasks = MoodInsights.compareAll(moods, mapOf(1L to 4.0, 2L to 2.0))
        assertEquals(2.0, tasks.goodDays, 0.001)
        assertEquals(0.0, tasks.otherDays, 0.001)
    }

    @Test
    fun fiveDistinctMoods() {
        val emojis = (Moods.MIN..Moods.MAX).map { Moods.emoji(it) }
        assertEquals(5, emojis.toSet().size)
        assertTrue(Moods.isGood(4) && Moods.isGood(5))
        assertFalse(Moods.isGood(3))
    }

    @Test
    fun comparisonNeedsEnoughDaysOnBothSides() {
        val moods = mapOf(1L to 5, 2L to 4, 3L to 5, 4L to 2, 5L to 1, 6L to 3)
        val steps = mapOf(1L to 9000.0, 2L to 11000.0, 3L to 10000.0, 4L to 4000.0, 5L to 2000.0, 6L to 3000.0)
        val c = MoodInsights.compare(moods, steps)
        assertEquals(10_000.0, c.goodDays, 0.001)
        assertEquals(3_000.0, c.otherDays, 0.001)
        assertTrue(c.comparable)
        // Un jour sans mesure (0) n'est pas compté.
        val few = MoodInsights.compare(moods, steps - 4L - 5L)
        assertEquals(1, few.otherCount)
        assertFalse(few.comparable)
    }

    @Test
    fun averageIgnoresUnnotedDays() {
        assertEquals(4.0, MoodInsights.average(mapOf(1L to 5, 3L to 3), 1L..5L), 0.001)
        assertEquals(0.0, MoodInsights.average(emptyMap(), 1L..5L), 0.0)
    }
}
