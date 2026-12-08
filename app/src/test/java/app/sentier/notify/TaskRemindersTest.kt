package app.sentier.notify

import app.sentier.data.Task
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime

class TaskRemindersTest {
    private val today = LocalDate.of(2026, 12, 8)
    private fun at(h: Int, m: Int = 0) = today.atTime(h, m)
    private fun task(due: LocalDate?, minute: Int? = 9 * 60, completed: Boolean = false) =
        Task(id = 1, title = "Appeler", dueDay = due?.toEpochDay(), reminderMinute = minute, completedAt = if (completed) 1L else null)

    @Test
    fun dueTodayBeforeTheHourRingsToday() {
        assertEquals(at(9), TaskReminders.nextFire(task(today), at(7)))
    }

    @Test
    fun dueTodayAfterTheHourWaitsForTomorrow() {
        assertEquals(at(9).plusDays(1), TaskReminders.nextFire(task(today), at(10)))
    }

    @Test
    fun futureDueDateRingsThatDay() {
        assertEquals(today.plusDays(5).atTime(9, 0), TaskReminders.nextFire(task(today.plusDays(5)), at(10)))
    }

    @Test
    fun overdueRingsEveryDay() {
        assertEquals(at(9).plusDays(1), TaskReminders.nextFire(task(today.minusDays(3)), at(12)))
    }

    @Test
    fun nothingWithoutHourDueDateOrWhenDone() {
        assertNull(TaskReminders.nextFire(task(today, minute = null), at(7)))
        assertNull(TaskReminders.nextFire(task(null), at(7)))
        assertNull(TaskReminders.nextFire(task(today, completed = true), at(7)))
    }

    @Test
    fun messageOnlyWhenDueAndNotDone() {
        val todayEpoch = today.toEpochDay()
        assertTrue(ReminderContent.taskReminder(task(today), todayEpoch) != null)
        assertTrue(ReminderContent.taskReminder(task(today.minusDays(1)), todayEpoch)!!.items.single().detail != null)
        assertNull(ReminderContent.taskReminder(task(today.plusDays(1)), todayEpoch))
        assertNull(ReminderContent.taskReminder(task(today, completed = true), todayEpoch))
    }
}
