/*
 * Sentier — appli de motivation personnelle.
 * Copyright (C) 2026 Les auteurs de Sentier
 * Licence GPL-3.0 ou ultérieure, voir le fichier LICENSE.
 */
package app.sentier.domain

import app.sentier.data.Habit
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.TemporalAdjusters

/** État d'un jour pour une habitude, pour le calendrier d'historique. */
enum class DayStatus { DONE, MISSED, OFF, SKIPPED, PENDING, FUTURE, NONE }

/** Avancement d'une habitude « X fois par semaine / par mois » dans la période en cours. */
data class PeriodProgress(val done: Int, val target: Int, val monthly: Boolean) {
    val reached: Boolean get() = done >= target

    fun label(): String = if (monthly) tr("$done/$target ce mois-ci", "$done/$target this month")
    else tr("$done/$target cette semaine", "$done/$target this week")
}

/** Une série : [count] périodes (jours, semaines ou mois) d'affilée. */
data class Streak(val count: Int, val unit: StreakUnit) {
    fun label(): String = when (unit) {
        StreakUnit.DAYS -> if (count == 1) tr("1 jour", "1 day") else tr("$count jours", "$count days")
        StreakUnit.WEEKS -> if (count == 1) tr("1 semaine", "1 week") else tr("$count semaines", "$count weeks")
        StreakUnit.MONTHS -> tr("$count mois", if (count == 1) "1 month" else "$count months")
    }
}

enum class StreakUnit { DAYS, WEEKS, MONTHS }

/**
 * Calculs d'historique d'une habitude qui tiennent compte de sa fréquence : jours précis,
 * « X fois par semaine » ou « X fois par mois » (quota), ou chaque jour.
 * Tout est pur : on passe [isDone] (le jour est-il réussi ?) et les jours en epoch day.
 */
object HabitInsights {

    /** Habitude à quota : X fois par semaine ou par mois, sans jours précis. */
    fun isQuota(h: Habit): Boolean = h.weekdays == 0 && h.freqNum < h.freqDen

    private fun isMonthly(h: Habit) = h.freqDen > 7

    /** Première et dernière journée de la période (semaine du lundi, ou mois) qui contient [day]. */
    fun periodRange(h: Habit, day: Long): LongRange {
        val d = LocalDate.ofEpochDay(day)
        return if (isMonthly(h)) {
            val m = YearMonth.from(d)
            m.atDay(1).toEpochDay()..m.atEndOfMonth().toEpochDay()
        } else {
            val monday = d.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
            monday.toEpochDay()..monday.plusDays(6).toEpochDay()
        }
    }

    /** Avancement de la période en cours, ou null si l'habitude n'est pas à quota. */
    fun progress(h: Habit, today: Long, isDone: (Long) -> Boolean): PeriodProgress? {
        if (!isQuota(h)) return null
        val done = periodRange(h, today).count { it <= today && isDone(it) }
        return PeriodProgress(done, h.freqNum, isMonthly(h))
    }

    /** Statut d'un jour pour le calendrier. */
    fun status(h: Habit, day: Long, today: Long, startDay: Long, isDone: (Long) -> Boolean, isSkipped: (Long) -> Boolean = { false }): DayStatus = when {
        isSkipped(day) -> DayStatus.SKIPPED
        day > today -> DayStatus.FUTURE
        isDone(day) -> DayStatus.DONE
        day < startDay -> DayStatus.NONE
        isQuota(h) -> if (day == today) DayStatus.PENDING else DayStatus.NONE
        !h.isScheduledOn(day) -> DayStatus.OFF
        day == today -> DayStatus.PENDING
        else -> DayStatus.MISSED
    }

    /** Série en cours. Aujourd'hui non fait ne casse pas la série. */
    fun currentStreak(h: Habit, today: Long, startDay: Long, isDone: (Long) -> Boolean, isSkipped: (Long) -> Boolean = { false }): Streak {
        val unit = unitOf(h)
        if (isQuota(h)) {
            var count = 0
            var range = periodRange(h, today)
            // La période en cours compte si elle est déjà atteinte, sinon elle ne casse rien.
            if (range.count { it <= today && isDone(it) } >= h.freqNum) count++
            while (true) {
                range = periodRange(h, range.first - 1)
                if (range.last < startDay) break
                // Une période avec une pause ne casse pas la série.
                if (range.count { isDone(it) } >= h.freqNum) count++ else if (range.none(isSkipped)) break
            }
            return Streak(count, unit)
        }
        var count = 0
        var day = today
        if (!isDone(today)) day--
        while (day >= startDay) {
            when {
                isDone(day) -> count++
                h.isScheduledOn(day) && !isSkipped(day) -> break
            }
            day--
        }
        return Streak(count, unit)
    }

    /** Meilleure série de toute l'histoire connue. */
    fun bestStreak(h: Habit, today: Long, startDay: Long, isDone: (Long) -> Boolean, isSkipped: (Long) -> Boolean = { false }): Streak {
        val unit = unitOf(h)
        var best = 0
        var run = 0
        if (isQuota(h)) {
            var range = periodRange(h, startDay)
            while (range.first <= today) {
                val reached = range.count { it <= today && isDone(it) } >= h.freqNum
                val isCurrent = today in range
                if (reached) { run++; best = maxOf(best, run) } else if (!isCurrent && range.none(isSkipped)) run = 0
                range = periodRange(h, range.last + 1)
            }
            return Streak(best, unit)
        }
        for (day in startDay..today) {
            when {
                isDone(day) -> { run++; best = maxOf(best, run) }
                h.isScheduledOn(day) && day != today && !isSkipped(day) -> run = 0
            }
        }
        return Streak(best, unit)
    }

    /** Taux de réussite (0 à 1) sur les [days] derniers jours, ou null s'il n'y a rien à mesurer. */
    fun successRate(h: Habit, today: Long, startDay: Long, days: Int, isDone: (Long) -> Boolean, isSkipped: (Long) -> Boolean = { false }): Double? {
        val from = maxOf(startDay, today - days + 1)
        if (from > today) return null
        val doneDays = (from..today).count(isDone)
        val expected = if (isQuota(h)) {
            (from..today).count { !isSkipped(it) }.toDouble() * h.freqNum / h.freqDen.coerceAtLeast(1)
        } else {
            (from..today).count { h.isScheduledOn(it) && !isSkipped(it) && (it != today || isDone(it)) }.toDouble()
        }
        if (expected <= 0.0) return null
        return (doneDays / expected).coerceIn(0.0, 1.0)
    }

    private fun unitOf(h: Habit) = when {
        !isQuota(h) -> StreakUnit.DAYS
        isMonthly(h) -> StreakUnit.MONTHS
        else -> StreakUnit.WEEKS
    }
}
