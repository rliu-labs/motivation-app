package app.sentier.domain

import app.sentier.data.Habit
import app.sentier.data.HabitWithStats
import app.sentier.data.Weekdays
import app.sentier.notify.ReminderContent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class WeekdaysHabitTest {
    private val monday = LocalDate.of(2026, 11, 23)
    private fun day(offset: Long) = monday.plusDays(offset).toEpochDay()

    private fun habit(weekdays: Int) = Habit(id = 1, name = "Sport", color = 0, createdDay = day(-30), weekdays = weekdays)

    @Test
    fun noWeekdaysMeansEveryDay() {
        val h = habit(0)
        assertTrue((0L..6L).all { h.isScheduledOn(day(it)) })
    }

    @Test
    fun workDaysAndWeekendAreDisjointAndCoverTheWeek() {
        val work = habit(Weekdays.WORK_DAYS)
        val weekend = habit(Weekdays.WEEKEND)
        for (i in 0L..6L) assertEquals(i < 5, work.isScheduledOn(day(i)))
        for (i in 0L..6L) assertEquals(i >= 5, weekend.isScheduledOn(day(i)))
        assertEquals(Weekdays.ALL, Weekdays.WORK_DAYS or Weekdays.WEEKEND)
    }

    @Test
    fun everyMondayOnly() {
        val h = habit(Weekdays.bit(java.time.DayOfWeek.MONDAY))
        assertTrue(h.isScheduledOn(day(0)))
        assertTrue(h.isScheduledOn(day(7)))
        assertFalse(h.isScheduledOn(day(1)))
        assertFalse(h.isScheduledOn(day(6)))
    }

    @Test
    fun noReminderOnDaysOffButOnScheduledDays() {
        val h = habit(Weekdays.WORK_DAYS)
        val stats = HabitWithStats(h, emptyMap(), 0.0)
        assertTrue(ReminderContent.isDueToday(stats, day(2)))
        assertFalse(ReminderContent.isDueToday(stats, day(5)))
        assertNotNullReminder(stats, day(0))
        assertEquals(null, ReminderContent.habitReminder(stats, day(6)))
    }

    private fun assertNotNullReminder(stats: HabitWithStats, today: Long) {
        assertTrue(ReminderContent.habitReminder(stats, today) != null)
    }

    @Test
    fun daysOffDoNotLowerTheScore() {
        // Fait tous les jours ouvrés pendant 4 semaines, rien le week-end : le score reste aussi haut
        // qu'une habitude quotidienne sans aucun jour raté.
        val days = (0L until 28L).filter { it % 7 < 5 }.map { day(it - 28) }
        val completion = days.associateWith { 1.0 }
        val start = day(-28)
        val saturday = day(-2)
        val sunday = day(-1)
        // Le samedi (hors programme) ne change rien au score ; sans jours précis, il le fait baisser.
        val friday = HabitScore.compute(completion, 1, 1, start, saturday, Weekdays.WORK_DAYS)
        val afterWeekend = HabitScore.compute(completion, 1, 1, start, sunday, Weekdays.WORK_DAYS)
        assertEquals(friday, afterWeekend, 1e-9)
        assertTrue("score $friday", friday > 0.3)
        val plainFriday = HabitScore.compute(completion, 1, 1, start, saturday)
        val plainAfter = HabitScore.compute(completion, 1, 1, start, sunday)
        assertTrue("sans jours précis : $plainFriday puis $plainAfter", plainAfter < plainFriday)
    }

    @Test
    fun descriptionsAreReadable() {
        Lang.english = false
        assertEquals("En semaine (lun-ven)", describeWeekdays(Weekdays.WORK_DAYS))
        assertEquals("Le week-end", describeWeekdays(Weekdays.WEEKEND))
        assertEquals("Tous les lundis", describeWeekdays(Weekdays.bit(java.time.DayOfWeek.MONDAY)))
        assertEquals("Chaque jour", describeWeekdays(Weekdays.ALL))
        assertEquals("Chaque jour", describeFrequency(1, 1))
        assertEquals("Le week-end", describeFrequency(1, 1, Weekdays.WEEKEND))
    }
}
