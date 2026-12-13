package app.sentier.domain

import app.sentier.data.Habit
import app.sentier.data.Weekdays
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class HabitInsightsTest {
    // Lundi 23 novembre 2026.
    private val monday = LocalDate.of(2026, 11, 23).toEpochDay()

    private fun habit(num: Int = 1, den: Int = 1, weekdays: Int = 0) =
        Habit(id = 1, name = "H", color = 0, createdDay = monday - 60, freqNum = num, freqDen = den, weekdays = weekdays)

    private fun done(vararg days: Long): (Long) -> Boolean = { it in days.toSet() }

    @Test
    fun weeklyQuotaCountsDaysOfTheCurrentWeek() {
        val h = habit(3, 7)
        val p = HabitInsights.progress(h, monday + 3, done(monday, monday + 2, monday - 1))!!
        assertEquals(2, p.done)
        assertEquals(3, p.target)
        assertEquals(false, p.reached)
    }

    @Test
    fun dailyHabitHasNoQuota() {
        assertNull(HabitInsights.progress(habit(), monday, done()))
        assertNull(HabitInsights.progress(habit(weekdays = Weekdays.WORK_DAYS), monday, done()))
    }

    @Test
    fun dailyStreakIgnoresUndoneToday() {
        val h = habit()
        val s = HabitInsights.currentStreak(h, monday + 2, monday - 60, done(monday, monday + 1))
        assertEquals(2, s.count)
    }

    @Test
    fun weekdaysStreakSkipsDaysOff() {
        val h = habit(weekdays = Weekdays.WORK_DAYS)
        // Vendredi précédent, lundi et mardi faits ; le week-end est hors programme.
        val s = HabitInsights.currentStreak(h, monday + 1, monday - 60, done(monday - 3, monday, monday + 1))
        assertEquals(3, s.count)
    }

    @Test
    fun weeklyStreakCountsReachedWeeks() {
        val h = habit(2, 7)
        val d = done(monday - 14, monday - 13, monday - 7, monday - 6)
        val s = HabitInsights.currentStreak(h, monday + 1, monday - 60, d)
        assertEquals(StreakUnit.WEEKS, s.unit)
        assertEquals(2, s.count)
    }

    @Test
    fun statusMarksMissedOffAndPending() {
        val h = habit(weekdays = Weekdays.WORK_DAYS)
        val today = monday + 2
        val d = done(monday)
        assertEquals(DayStatus.DONE, HabitInsights.status(h, monday, today, monday - 5, d))
        assertEquals(DayStatus.MISSED, HabitInsights.status(h, monday + 1, today, monday - 5, d))
        assertEquals(DayStatus.OFF, HabitInsights.status(h, monday - 1, today, monday - 5, d))
        assertEquals(DayStatus.PENDING, HabitInsights.status(h, today, today, monday - 5, d))
        assertEquals(DayStatus.FUTURE, HabitInsights.status(h, today + 1, today, monday - 5, d))
    }

    @Test
    fun bestStreakFindsLongestRun() {
        val h = habit()
        val d = done(monday - 10, monday - 9, monday - 8, monday - 6, monday - 5)
        assertEquals(3, HabitInsights.bestStreak(h, monday, monday - 12, d).count)
    }

    @Test
    fun successRateOnScheduledDays() {
        val h = habit(weekdays = Weekdays.WORK_DAYS)
        // Vendredi (aujourd'hui) pas encore fait n'est pas compté : 3 faits sur 4 jours passés.
        val rate = HabitInsights.successRate(h, monday + 4, monday, 5, done(monday, monday + 1, monday + 2))!!
        assertEquals(0.75, rate, 0.001)
    }
}
