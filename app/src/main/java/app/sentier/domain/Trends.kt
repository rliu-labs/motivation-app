/*
 * Sentier — appli de motivation personnelle.
 * Copyright (C) 2026 Les auteurs de Sentier
 * Licence GPL-3.0 ou ultérieure, voir le fichier LICENSE.
 */
package app.sentier.domain

import app.sentier.data.HabitWithStats
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.TextStyle
import java.time.temporal.TemporalAdjusters
import kotlin.math.abs
import kotlin.math.roundToInt

/** Activité moyenne d'un jour de la semaine (lundi, mardi…) sur la période analysée. */
data class WeekdayStat(val day: DayOfWeek, val average: Double, val total: Int)

/** Pics et creux par jour de la semaine. [peak] et [trough] sont null tant que l'historique est trop court. */
data class WeekdayAnalysis(val stats: List<WeekdayStat>, val peak: WeekdayStat?, val trough: WeekdayStat?) {
    fun summary(): String {
        val p = peak
        val t = trough
        if (p == null || t == null) return tr("Pas encore assez d'historique : reviens dans quelques semaines.", "Not enough history yet: come back in a few weeks.")
        return tr(
            "Ton pic : le ${name(p.day, fr = true)} (${fmt(p.average)} actions en moyenne). Ton creux : le ${name(t.day, fr = true)} (${fmt(t.average)}).",
            "Your peak: ${name(p.day, fr = false)} (${fmt(p.average)} actions on average). Your low: ${name(t.day, fr = false)} (${fmt(t.average)}).",
        )
    }

    private fun fmt(v: Double) = "%.1f".format(Lang.locale, v)
    private fun name(d: DayOfWeek, fr: Boolean) = d.getDisplayName(TextStyle.FULL, if (fr) java.util.Locale.FRANCE else java.util.Locale.UK)
}

/** Taux de réussite d'une habitude sur les 30 derniers jours, comparé aux 30 jours d'avant. */
data class HabitTrend(val name: String, val color: Long, val now: Double, val before: Double) {
    val delta: Double get() = now - before
}

/** Tendances dans le temps, calculées à partir du journal d'actions (jour → nombre d'actions). */
data class Trends(
    val all: WeekdayAnalysis,
    val tasks: WeekdayAnalysis,
    val habits: WeekdayAnalysis,
    /** Actions par semaine, de la plus ancienne à la semaine en cours. */
    val weekly: List<Int>,
    /** Premier jour (lundi) de chaque semaine de [weekly]. */
    val weekStarts: List<LocalDate>,
    val last28: Int,
    val previous28: Int,
    val habitTrends: List<HabitTrend>,
) {
    /** Phrases courtes qui résument les tendances. */
    fun insights(): List<String> {
        val out = mutableListOf<String>()
        if (previous28 >= 5) {
            val pct = ((last28 - previous28) * 100.0 / previous28).roundToInt()
            out += when {
                abs(pct) < 5 -> tr("Rythme stable sur les 4 dernières semaines.", "Steady pace over the last 4 weeks.")
                pct > 0 -> tr("En hausse : +$pct % d'actions sur les 4 dernières semaines par rapport aux 4 précédentes.", "Up: +$pct% actions over the last 4 weeks compared with the 4 before.")
                else -> tr("En baisse : $pct % d'actions sur les 4 dernières semaines par rapport aux 4 précédentes.", "Down: $pct% actions over the last 4 weeks compared with the 4 before.")
            }
        }
        val up = habitTrends.filter { it.delta >= 0.1 }.maxByOrNull { it.delta }
        if (up != null) out += tr("${up.name} progresse : ${pct(up.before)} → ${pct(up.now)}.", "${up.name} is improving: ${pct(up.before)} → ${pct(up.now)}.")
        val down = habitTrends.filter { it.delta <= -0.1 }.minByOrNull { it.delta }
        if (down != null) out += tr("${down.name} décroche : ${pct(down.before)} → ${pct(down.now)}. Un petit effort pour la relancer ?", "${down.name} is slipping: ${pct(down.before)} → ${pct(down.now)}. A small push to restart it?")
        return out
    }

    private fun pct(v: Double) = "${(v * 100).roundToInt()} %"

    companion object {
        /** Jours analysés pour les pics et creux : 12 semaines. */
        const val WEEKDAY_WINDOW = 84

        /**
         * Moyenne d'actions par jour de la semaine entre [from] et [to] (jours complets).
         * On compte à partir de la première action, pour ne pas pénaliser les jours d'avant l'installation.
         */
        fun weekday(counts: Map<Long, Int>, from: Long, to: Long): WeekdayAnalysis {
            val first = counts.filter { it.value > 0 && it.key in from..to }.keys.minOrNull()
            val totals = IntArray(7)
            val occurrences = IntArray(7)
            if (first != null) {
                for (day in first..to) {
                    val i = LocalDate.ofEpochDay(day).dayOfWeek.value - 1
                    occurrences[i]++
                    totals[i] += counts[day] ?: 0
                }
            }
            val stats = DayOfWeek.entries.map { d ->
                val i = d.value - 1
                WeekdayStat(d, if (occurrences[i] == 0) 0.0 else totals[i].toDouble() / occurrences[i], totals[i])
            }
            val enough = first != null && to - first + 1 >= 14 && totals.sum() >= 10 && occurrences.all { it >= 2 }
            val peak = stats.maxByOrNull { it.average }
            val trough = stats.minByOrNull { it.average }
            return if (enough && peak != null && trough != null && peak.average > trough.average) {
                WeekdayAnalysis(stats, peak, trough)
            } else WeekdayAnalysis(stats, null, null)
        }

        /** Total d'actions par semaine (du lundi au dimanche) sur les [weeks] dernières semaines, la plus récente en dernier. */
        fun weekly(counts: Map<Long, Int>, today: LocalDate, weeks: Int): Pair<List<LocalDate>, List<Int>> {
            val thisMonday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
            val starts = (weeks - 1 downTo 0).map { thisMonday.minusWeeks(it.toLong()) }
            val totals = starts.map { s -> (s.toEpochDay()..s.toEpochDay() + 6).sumOf { counts[it] ?: 0 } }
            return starts to totals
        }

        fun habitTrends(habits: List<HabitWithStats>, today: Long): List<HabitTrend> = habits.mapNotNull { h ->
            val start = minOf(h.habit.createdDay, h.values.keys.minOrNull() ?: h.habit.createdDay)
            // Il faut au moins 45 jours d'historique pour comparer deux périodes de 30 jours.
            if (start > today - 45) return@mapNotNull null
            val now = HabitInsights.successRate(h.habit, today, start, 30, h::isDoneOn, h::isSkippedOn) ?: return@mapNotNull null
            val before = HabitInsights.successRate(h.habit, today - 30, start, 30, h::isDoneOn, h::isSkippedOn) ?: return@mapNotNull null
            HabitTrend(h.habit.name, h.habit.color, now, before)
        }

        fun build(
            today: LocalDate,
            all: Map<Long, Int>,
            tasks: Map<Long, Int>,
            habits: Map<Long, Int>,
            habitStats: List<HabitWithStats>,
        ): Trends {
            val t = today.toEpochDay()
            val from = t - WEEKDAY_WINDOW
            val (starts, weekly) = weekly(all, today, 12)
            return Trends(
                all = weekday(all, from, t - 1),
                tasks = weekday(tasks, from, t - 1),
                habits = weekday(habits, from, t - 1),
                weekly = weekly,
                weekStarts = starts,
                last28 = (t - 27..t).sumOf { all[it] ?: 0 },
                previous28 = (t - 55..t - 28).sumOf { all[it] ?: 0 },
                habitTrends = habitTrends(habitStats, t),
            )
        }
    }
}
