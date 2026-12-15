/*
 * Sentier — appli de motivation personnelle.
 * Copyright (C) 2026 Les auteurs de Sentier
 *
 * Ce programme est un logiciel libre : vous pouvez le redistribuer et/ou le
 * modifier selon les termes de la GNU General Public License version 3
 * publiée par la Free Software Foundation, ou (à votre choix) toute version
 * ultérieure. Voir le fichier LICENSE.
 *
 * Le principe (règle de répétition au format RRULE, option « à partir de la
 * date de fin ») est inspiré de Tasks.org (https://github.com/tasks/tasks,
 * GPL-3.0). Code réécrit et simplifié pour Sentier.
 */
package app.sentier.domain

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.format.TextStyle
import java.time.temporal.TemporalAdjusters
import java.util.Locale

/**
 * Règle de répétition d'une tâche.
 *
 * Stockée sous forme d'une chaîne RRULE simplifiée (RFC 5545), par exemple
 * `FREQ=DAILY;INTERVAL=2` ou `FREQ=WEEKLY;BYDAY=MO,WE,FR`.
 */
data class Recurrence(
    val frequency: Frequency,
    val interval: Int = 1,
    val days: Set<DayOfWeek> = emptySet(),
    /**
     * Pour une répétition mensuelle « le Ne jour de semaine du mois » : 1 à 4, ou -1 pour le dernier.
     * 0 = le même quantième chaque mois. Le jour de semaine est alors l'unique élément de [days].
     */
    val nth: Int = 0,
    /** Dernier jour où la tâche peut revenir (inclus), ou null si elle se répète sans fin. */
    val until: LocalDate? = null,
) {
    enum class Frequency { DAILY, WEEKLY, MONTHLY, YEARLY }

    init {
        require(interval >= 1) { "interval doit être ≥ 1" }
        require(nth == -1 || nth in 0..4) { "nth doit valoir -1 ou 0 à 4" }
    }

    /** Vrai pour « le Ne jour de semaine du mois ». */
    private val byNthWeekday: Boolean get() = frequency == Frequency.MONTHLY && nth != 0 && days.size == 1

    fun toRRule(): String = buildString {
        append("FREQ=").append(frequency.name)
        if (interval > 1) append(";INTERVAL=").append(interval)
        if (frequency == Frequency.WEEKLY && days.isNotEmpty()) {
            append(";BYDAY=")
            append(days.sorted().joinToString(",") { it.rruleCode() })
        }
        if (byNthWeekday) append(";BYDAY=").append(nth).append(days.first().rruleCode())
        until?.let { append(";UNTIL=").append(it.format(DateTimeFormatter.BASIC_ISO_DATE)) }
    }

    /** Prochaine occurrence strictement après [from]. */
    fun nextAfter(from: LocalDate): LocalDate = when (frequency) {
        Frequency.DAILY -> from.plusDays(interval.toLong())
        Frequency.MONTHLY -> if (byNthWeekday) nthWeekdayAfter(from) else from.plusMonths(interval.toLong())
        Frequency.YEARLY -> from.plusYears(interval.toLong())
        Frequency.WEEKLY -> if (days.isEmpty()) {
            from.plusWeeks(interval.toLong())
        } else {
            nextWeekday(from)
        }
    }

    private fun nthWeekdayAfter(from: LocalDate): LocalDate {
        var month = YearMonth.from(from)
        while (true) {
            val d = month.atDay(1).with(TemporalAdjusters.dayOfWeekInMonth(nth, days.first()))
            if (d.isAfter(from)) return d
            month = month.plusMonths(interval.toLong())
        }
    }

    private fun nextWeekday(from: LocalDate): LocalDate {
        var candidate = from
        while (true) {
            candidate = candidate.plusDays(1)
            // En passant à une nouvelle semaine, sauter les semaines non concernées.
            if (candidate.dayOfWeek == DayOfWeek.MONDAY && interval > 1) {
                candidate = candidate.plusWeeks((interval - 1).toLong())
            }
            if (candidate.dayOfWeek in days) return candidate
        }
    }

    /**
     * Calcule la prochaine échéance quand on valide une tâche.
     *
     * @param dueDate échéance actuelle (ou null)
     * @param today date du jour
     * @param fromCompletion true pour « répéter à partir de la date de fin »
     *
     * Contrairement à Tasks.org, on ne laisse jamais la nouvelle échéance
     * dans le passé : après plusieurs jours de retard, la tâche revient à la
     * prochaine occurrence à venir, pour ne pas accumuler de culpabilité.
     */
    fun nextDueDate(dueDate: LocalDate?, today: LocalDate, fromCompletion: Boolean): LocalDate {
        val base = if (fromCompletion || dueDate == null) today else dueDate
        var next = nextAfter(base)
        while (!next.isAfter(today)) next = nextAfter(next)
        return next
    }

    /**
     * Comme [nextDueDate], mais renvoie null quand la prochaine occurrence dépasse la date de fin
     * ([until]) : la tâche est alors terminée pour de bon.
     */
    fun nextDueDateOrNull(dueDate: LocalDate?, today: LocalDate, fromCompletion: Boolean): LocalDate? {
        val next = nextDueDate(dueDate, today, fromCompletion)
        return if (until != null && next.isAfter(until)) null else next
    }

    /** Description en français, par ex. « Tous les 2 jours ». */
    fun describe(): String {
        val base = describeRule()
        val end = until ?: return base
        val date = end.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM))
        return base + tr(", jusqu'au $date", ", until $date")
    }

    private fun describeRule(): String = when (frequency) {
        Frequency.YEARLY -> if (interval == 1) tr("Chaque année", "Every year") else tr("Tous les $interval ans", "Every $interval years")
        Frequency.DAILY -> if (interval == 1) tr("Chaque jour", "Every day") else tr("Tous les $interval jours", "Every $interval days")
        Frequency.MONTHLY -> {
            val prefix = if (interval == 1) tr("Chaque mois", "Every month") else tr("Tous les $interval mois", "Every $interval months")
            if (byNthWeekday) prefix + ", " + nthLabel(nth, days.first()) else prefix
        }
        Frequency.WEEKLY -> {
            val prefix = if (interval == 1) tr("Chaque semaine", "Every week") else tr("Toutes les $interval semaines", "Every $interval weeks")
            when {
                days.isEmpty() -> prefix
                days == WEEKDAYS -> if (interval == 1) tr("En semaine (lun.–ven.)", "Weekdays (Mon–Fri)") else tr("$prefix, du lundi au vendredi", "$prefix, Monday to Friday")
                days.size == 7 && interval == 1 -> tr("Chaque jour", "Every day")
                else -> tr("$prefix : ", "$prefix: ") + days.sorted().joinToString(", ") { it.shortFr() }
            }
        }
    }

    companion object {
        val WEEKDAYS: Set<DayOfWeek> = setOf(
            DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
            DayOfWeek.THURSDAY, DayOfWeek.FRIDAY,
        )

        /** « le 2e mardi », « le dernier vendredi » (et en anglais « the 2nd Tuesday »). */
        fun nthLabel(nth: Int, day: DayOfWeek): String {
            val name = day.getDisplayName(TextStyle.FULL, Locale.getDefault())
            val fr = when (nth) { -1 -> "le dernier $name"; 1 -> "le 1er $name"; else -> "le ${nth}e $name" }
            val en = when (nth) { -1 -> "the last $name"; 1 -> "the 1st $name"; 2 -> "the 2nd $name"; 3 -> "the 3rd $name"; else -> "the ${nth}th $name" }
            return tr(fr, en)
        }

        /** Rang du jour [date] dans son mois pour son jour de semaine : 1 à 4, ou -1 s'il est dans la 5e semaine. */
        fun nthOfMonth(date: LocalDate): Int = ((date.dayOfMonth - 1) / 7 + 1).let { if (it > 4) -1 else it }

        /** Lit une RRULE ; renvoie null si vide ou illisible. */
        fun parse(rrule: String?): Recurrence? {
            if (rrule.isNullOrBlank()) return null
            val parts = rrule.removePrefix("RRULE:").split(';')
                .mapNotNull { p -> p.split('=', limit = 2).takeIf { it.size == 2 }?.let { it[0].uppercase() to it[1] } }
                .toMap()
            val freq = when (parts["FREQ"]?.uppercase()) {
                "DAILY" -> Frequency.DAILY
                "WEEKLY" -> Frequency.WEEKLY
                "MONTHLY" -> Frequency.MONTHLY
                "YEARLY" -> Frequency.YEARLY
                else -> return null
            }
            val interval = parts["INTERVAL"]?.toIntOrNull()?.coerceAtLeast(1) ?: 1
            val byDay = parts["BYDAY"]?.split(',')?.map { it.trim() }.orEmpty()
            val days = byDay.mapNotNull { dayFromCode(it) }.toSet()
            val until = parts["UNTIL"]?.take(8)?.let { runCatching { LocalDate.parse(it, DateTimeFormatter.BASIC_ISO_DATE) }.getOrNull() }
            if (freq == Frequency.MONTHLY) {
                val first = byDay.firstOrNull()
                val ordinal = first?.dropLast(2)?.toIntOrNull()
                val day = first?.let { dayFromCode(it) }
                if (ordinal != null && day != null && (ordinal == -1 || ordinal in 1..4)) {
                    return Recurrence(freq, interval, setOf(day), ordinal, until)
                }
            }
            return Recurrence(freq, interval, if (freq == Frequency.WEEKLY) days else emptySet(), until = until)
        }

        private fun dayFromCode(code: String): DayOfWeek? = when (code.takeLast(2).uppercase()) {
            "MO" -> DayOfWeek.MONDAY
            "TU" -> DayOfWeek.TUESDAY
            "WE" -> DayOfWeek.WEDNESDAY
            "TH" -> DayOfWeek.THURSDAY
            "FR" -> DayOfWeek.FRIDAY
            "SA" -> DayOfWeek.SATURDAY
            "SU" -> DayOfWeek.SUNDAY
            else -> null
        }
    }
}

fun DayOfWeek.rruleCode(): String = name.take(2)

fun DayOfWeek.shortFr(): String = when (this) {
    DayOfWeek.MONDAY -> tr("lun.", "Mon")
    DayOfWeek.TUESDAY -> tr("mar.", "Tue")
    DayOfWeek.WEDNESDAY -> tr("mer.", "Wed")
    DayOfWeek.THURSDAY -> tr("jeu.", "Thu")
    DayOfWeek.FRIDAY -> tr("ven.", "Fri")
    DayOfWeek.SATURDAY -> tr("sam.", "Sat")
    DayOfWeek.SUNDAY -> tr("dim.", "Sun")
}

fun DayOfWeek.letterFr(): String = when (this) {
    DayOfWeek.MONDAY -> tr("L", "M")
    DayOfWeek.TUESDAY -> tr("M", "T")
    DayOfWeek.WEDNESDAY -> tr("M", "W")
    DayOfWeek.THURSDAY -> tr("J", "T")
    DayOfWeek.FRIDAY -> tr("V", "F")
    DayOfWeek.SATURDAY -> tr("S", "S")
    DayOfWeek.SUNDAY -> tr("D", "S")
}
