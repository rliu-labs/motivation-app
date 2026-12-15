package app.sentier.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.DayOfWeek.FRIDAY
import java.time.DayOfWeek.MONDAY
import java.time.DayOfWeek.WEDNESDAY
import java.time.LocalDate

class RecurrenceTest {

    // Mercredi 25 novembre 2026
    private val today = LocalDate.of(2026, 11, 25)

    @Test
    fun rruleRoundTrip() {
        val rules = listOf(
            Recurrence(Recurrence.Frequency.DAILY),
            Recurrence(Recurrence.Frequency.DAILY, 3),
            Recurrence(Recurrence.Frequency.WEEKLY, days = setOf(MONDAY, WEDNESDAY, FRIDAY)),
            Recurrence(Recurrence.Frequency.WEEKLY, 2),
            Recurrence(Recurrence.Frequency.MONTHLY),
        )
        for (r in rules) assertEquals(r, Recurrence.parse(r.toRRule()))
        assertEquals("FREQ=WEEKLY;BYDAY=MO,WE,FR", rules[2].toRRule())
    }

    @Test
    fun parseInvalid() {
        assertNull(Recurrence.parse(null))
        assertNull(Recurrence.parse(""))
        assertNull(Recurrence.parse("FREQ=HOURLY"))
        assertEquals(Recurrence(Recurrence.Frequency.DAILY, 2), Recurrence.parse("RRULE:FREQ=DAILY;INTERVAL=2"))
    }

    @Test
    fun dailyFromDueDate() {
        val r = Recurrence(Recurrence.Frequency.DAILY)
        assertEquals(today.plusDays(1), r.nextDueDate(today, today, fromCompletion = false))
    }

    @Test
    fun overdueTaskJumpsToFuture() {
        val r = Recurrence(Recurrence.Frequency.DAILY, 2)
        // Échéance il y a 5 jours (20/11) : 22, 24, 26 → le 26.
        assertEquals(LocalDate.of(2026, 11, 26), r.nextDueDate(today.minusDays(5), today, fromCompletion = false))
    }

    @Test
    fun fromCompletionUsesToday() {
        val r = Recurrence(Recurrence.Frequency.DAILY, 3)
        assertEquals(today.plusDays(3), r.nextDueDate(today.minusDays(10), today, fromCompletion = true))
    }

    @Test
    fun earlyCompletionKeepsSchedule() {
        val r = Recurrence(Recurrence.Frequency.DAILY, 7)
        // Due demain, faite aujourd'hui → dans 8 jours.
        assertEquals(today.plusDays(8), r.nextDueDate(today.plusDays(1), today, fromCompletion = false))
    }

    @Test
    fun weekdaysSkipWeekend() {
        val r = Recurrence(Recurrence.Frequency.WEEKLY, days = Recurrence.WEEKDAYS)
        val friday = LocalDate.of(2026, 11, 27)
        assertEquals(LocalDate.of(2026, 11, 30), r.nextAfter(friday))
    }

    @Test
    fun specificDays() {
        val r = Recurrence(Recurrence.Frequency.WEEKLY, days = setOf(MONDAY, FRIDAY))
        assertEquals(LocalDate.of(2026, 11, 27), r.nextAfter(today)) // mer. → ven.
        assertEquals(LocalDate.of(2026, 11, 30), r.nextAfter(LocalDate.of(2026, 11, 27))) // ven. → lun.
    }

    @Test
    fun everyTwoWeeksOnMonday() {
        val r = Recurrence(Recurrence.Frequency.WEEKLY, 2, setOf(MONDAY))
        val monday = LocalDate.of(2026, 11, 23)
        assertEquals(LocalDate.of(2026, 12, 7), r.nextAfter(monday))
    }

    @Test
    fun monthly() {
        val r = Recurrence(Recurrence.Frequency.MONTHLY)
        assertEquals(LocalDate.of(2026, 12, 25), r.nextDueDate(today, today, false))
        // 31 janvier → 28 février
        assertEquals(LocalDate.of(2027, 2, 28), r.nextAfter(LocalDate.of(2027, 1, 31)))
    }

    @Test
    fun descriptions() {
        assertEquals("Chaque jour", Recurrence(Recurrence.Frequency.DAILY).describe())
        assertEquals("Tous les 3 jours", Recurrence(Recurrence.Frequency.DAILY, 3).describe())
        assertEquals("En semaine (lun.–ven.)", Recurrence(Recurrence.Frequency.WEEKLY, days = Recurrence.WEEKDAYS).describe())
        assertEquals("Chaque semaine : lun., ven.", Recurrence(Recurrence.Frequency.WEEKLY, days = setOf(FRIDAY, MONDAY)).describe())
        assertEquals("Chaque mois", Recurrence(Recurrence.Frequency.MONTHLY).describe())
    }

    @Test
    fun yearlyAndEveryNMonthsAndWeeks() {
        val yearly = Recurrence(Recurrence.Frequency.YEARLY)
        assertEquals(LocalDate.of(2027, 11, 25), yearly.nextDueDate(today, today, fromCompletion = false))
        assertEquals("Chaque année", yearly.describe())
        val every3Months = Recurrence(Recurrence.Frequency.MONTHLY, 3)
        assertEquals(LocalDate.of(2027, 2, 25), every3Months.nextAfter(today))
        assertEquals("Tous les 3 mois", every3Months.describe())
        val every2Weeks = Recurrence(Recurrence.Frequency.WEEKLY, 2)
        assertEquals(today.plusWeeks(2), every2Weeks.nextAfter(today))
        assertEquals(every2Weeks, Recurrence.parse(every2Weeks.toRRule()))
        assertEquals(yearly, Recurrence.parse(yearly.toRRule()))
    }

    @Test
    fun nthWeekdayOfTheMonth() {
        // 2e mardi du mois.
        val r = Recurrence(Recurrence.Frequency.MONTHLY, days = setOf(java.time.DayOfWeek.TUESDAY), nth = 2)
        assertEquals("FREQ=MONTHLY;BYDAY=2TU", r.toRRule())
        assertEquals(r, Recurrence.parse(r.toRRule()))
        // Après le 2e mardi de novembre 2026 (10/11), le suivant est le 8 décembre.
        assertEquals(LocalDate.of(2026, 12, 8), r.nextAfter(today))
        // Avant le 2e mardi du mois, c'est celui du mois en cours.
        assertEquals(LocalDate.of(2026, 11, 10), r.nextAfter(LocalDate.of(2026, 11, 2)))
        val last = Recurrence(Recurrence.Frequency.MONTHLY, days = setOf(FRIDAY), nth = -1)
        assertEquals("FREQ=MONTHLY;BYDAY=-1FR", last.toRRule())
        assertEquals(LocalDate.of(2026, 11, 27), last.nextAfter(today))
        assertEquals(last, Recurrence.parse(last.toRRule()))
        assertEquals(2, Recurrence.nthOfMonth(LocalDate.of(2026, 11, 10)))
        assertEquals(-1, Recurrence.nthOfMonth(LocalDate.of(2026, 11, 30)))
    }

    @Test
    fun untilEndsTheRepetition() {
        val r = Recurrence(Recurrence.Frequency.DAILY, until = LocalDate.of(2026, 11, 27))
        assertEquals("FREQ=DAILY;UNTIL=20261127", r.toRRule())
        assertEquals(r, Recurrence.parse(r.toRRule()))
        assertEquals(today.plusDays(1), r.nextDueDateOrNull(today, today, fromCompletion = false))
        assertEquals(LocalDate.of(2026, 11, 27), r.nextDueDateOrNull(today.plusDays(1), today.plusDays(1), fromCompletion = false))
        assertNull(r.nextDueDateOrNull(LocalDate.of(2026, 11, 27), LocalDate.of(2026, 11, 27), fromCompletion = false))
    }
}
