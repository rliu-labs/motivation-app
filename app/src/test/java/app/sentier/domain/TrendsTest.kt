package app.sentier.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate

class TrendsTest {
    private val monday = LocalDate.of(2026, 11, 23)

    /** 8 semaines : 6 actions le mercredi, 1 le dimanche, 3 les autres jours. */
    private fun history(): Map<Long, Int> = (0L until 56L).associate { i ->
        val day = monday.minusDays(56).plusDays(i)
        day.toEpochDay() to when (day.dayOfWeek) {
            DayOfWeek.WEDNESDAY -> 6
            DayOfWeek.SUNDAY -> 1
            else -> 3
        }
    }

    @Test
    fun findsPeakAndTrough() {
        val a = Trends.weekday(history(), monday.minusDays(56).toEpochDay(), monday.minusDays(1).toEpochDay())
        assertEquals(DayOfWeek.WEDNESDAY, a.peak?.day)
        assertEquals(DayOfWeek.SUNDAY, a.trough?.day)
        assertEquals(6.0, a.peak!!.average, 0.001)
    }

    @Test
    fun noVerdictWithTooLittleHistory() {
        val short = mapOf(monday.minusDays(3).toEpochDay() to 4, monday.minusDays(2).toEpochDay() to 1)
        val a = Trends.weekday(short, monday.minusDays(84).toEpochDay(), monday.minusDays(1).toEpochDay())
        assertNull(a.peak)
        assertNull(a.trough)
    }

    @Test
    fun noVerdictWhenEveryDayIsEqual() {
        val flat = (0L until 56L).associate { monday.minusDays(56).plusDays(it).toEpochDay() to 2 }
        val a = Trends.weekday(flat, monday.minusDays(56).toEpochDay(), monday.minusDays(1).toEpochDay())
        assertNull(a.peak)
    }

    @Test
    fun weeklyTotalsEndWithCurrentWeek() {
        val counts = mapOf(monday.toEpochDay() to 2, monday.plusDays(2).toEpochDay() to 3, monday.minusDays(1).toEpochDay() to 4)
        val (starts, totals) = Trends.weekly(counts, monday.plusDays(2), 3)
        assertEquals(3, totals.size)
        assertEquals(monday, starts.last())
        assertEquals(5, totals.last())
        assertEquals(4, totals[1])
    }

    @Test
    fun insightsDescribeTheTrend() {
        val all = history()
        val t = Trends.build(monday, all, all, emptyMap(), emptyList())
        assertNotNull(t.all.peak)
        assertEquals(t.last28 > 0, true)
        // Rythme identique d'une période à l'autre : « stable ».
        assertEquals(1, t.insights().size)
    }
}
