/*
 * Sentier — appli de motivation personnelle.
 * Copyright (C) 2026 Les auteurs de Sentier
 * Licence GPL-3.0 ou ultérieure, voir le fichier LICENSE.
 */
package app.sentier.data

import app.sentier.domain.HealthLink
import app.sentier.domain.MoodAverage
import app.sentier.domain.MoodInsights
import app.sentier.domain.MoodRate
import app.sentier.domain.tr
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

/** Période des statistiques. */
enum class StatsPeriod(val label: String) {
    WEEK(tr("7 jours", "7 days")),
    MONTH(tr("30 jours", "30 days")),
    YEAR(tr("12 mois", "12 months")),
}

/** Une barre d'un graphique : un jour (semaine, mois) ou un mois (année). */
data class StatsBucket(
    val label: String,
    val steps: Long = 0,
    val habits: Int = 0,
    val tasks: Int = 0,
    val xp: Int = 0,
)

/** Taux de réussite d'une habitude sur la période. */
data class HabitRate(val name: String, val color: Long, val done: Int, val days: Int) {
    val rate: Float get() = if (days <= 0) 0f else done.toFloat() / days
}

data class Stats(
    val period: StatsPeriod = StatsPeriod.WEEK,
    val buckets: List<StatsBucket> = emptyList(),
    val days: Int = 7,
    val totalSteps: Long = 0,
    /** Moyenne par jour avec des pas enregistrés. */
    val averageSteps: Long = 0,
    val bestDaySteps: Long = 0,
    val goalDays: Int = 0,
    val habitsDone: Int = 0,
    val tasksDone: Int = 0,
    val xp: Int = 0,
    val activeDays: Int = 0,
    val habitRates: List<HabitRate> = emptyList(),
    /** Humeur moyenne de chaque barre (1 à 5), 0 quand rien n'est noté ; même ordre que [buckets]. */
    val moodLevels: List<Float> = emptyList(),
    /** Nombre de jours notés sur la période. */
    val moodDays: Int = 0,
    /** Humeur moyenne sur la période, 0 si rien n'est noté. */
    val moodAverage: Double = 0.0,
    /** Pas des bonnes journées (humeur 4-5) comparés aux autres jours notés. */
    val stepsByMood: MoodAverage = MoodAverage(0.0, 0, 0.0, 0),
    /** Heures de sommeil des bonnes journées comparées aux autres (vide sans habitude de sommeil chiffrée). */
    val sleepByMood: MoodAverage = MoodAverage(0.0, 0, 0.0, 0),
    /** Tâches faites par jour, bonnes journées comparées aux autres (jours sans tâche compris). */
    val tasksByMood: MoodAverage = MoodAverage(0.0, 0, 0.0, 0),
    /** Les habitudes les plus liées aux bonnes journées (écart d'au moins 15 points), les plus fortes d'abord. */
    val habitMoods: List<HabitMood> = emptyList(),
    val loading: Boolean = true,
)

/** Une habitude et la part des jours où elle est faite, selon l'humeur. */
data class HabitMood(val name: String, val color: Long, val rate: MoodRate)

/** Activité de l'année, jour par jour, pour le calendrier de chaleur. */
data class YearActivity(
    /** Premier jour affiché : un lundi, il y a 52 semaines. */
    val start: LocalDate,
    val today: LocalDate,
    /** Nombre d'actions (habitudes, tâches, objectif de pas…) par jour (epoch day). */
    val counts: Map<Long, Int> = emptyMap(),
) {
    val weeks: Int get() = ((today.toEpochDay() - start.toEpochDay()) / 7 + 1).toInt()
    val activeDays: Int get() = counts.count { it.value > 0 }
    val total: Int get() = counts.values.sum()
    private val max: Int get() = counts.values.maxOrNull() ?: 0

    fun countOn(day: Long): Int = counts[day] ?: 0

    /** Intensité de 0 (rien) à 4 (journée la plus remplie), relative à la meilleure journée. */
    fun levelOn(day: Long): Int {
        val c = countOn(day)
        if (c <= 0) return 0
        val m = max.coerceAtLeast(1)
        return ((c * 4 + m - 1) / m).coerceIn(1, 4)
    }

    /** Plus longue suite de jours actifs sur l'année. */
    val bestRun: Int get() {
        var best = 0
        var run = 0
        for (day in start.toEpochDay()..today.toEpochDay()) {
            run = if (countOn(day) > 0) run + 1 else 0
            best = maxOf(best, run)
        }
        return best
    }

    companion object {
        fun firstDay(today: LocalDate): LocalDate =
            today.minusWeeks(52).with(java.time.temporal.TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY))

        fun of(today: LocalDate, events: List<GameEvent>): YearActivity {
            val start = firstDay(today)
            val range = start.toEpochDay()..today.toEpochDay()
            val counts = events.filter { GameEvent.isActivity(it.kind) && it.day in range }
                .groupingBy { it.day }.eachCount()
            return YearActivity(start, today, counts)
        }
    }
}

/** Statistiques calculées à partir de l'historique des pas, du journal du jeu et des habitudes. */
class StatsRepository(
    private val gameDao: GameDao,
    private val habitDao: HabitDao,
    private val habits: HabitRepository,
    private val clock: () -> LocalDate = { LocalDate.now() },
) {
    fun observe(period: StatsPeriod): Flow<Stats> {
        val today = clock()
        val from = firstDay(period, today).toEpochDay()
        return combine(
            habitDao.observeStepsSince(from),
            gameDao.observeEventsSince(from),
            habits.observeHabitsWithStats(),
            habitDao.observeMoodsSince(from),
        ) { steps, events, habitStats, moods ->
            build(period, today, steps.associate { it.day to it.steps }, events, habitStats, moods.associate { it.day to it.level })
        }
    }

    /** L'année jour par jour, pour le calendrier de chaleur. */
    fun observeYear(): Flow<YearActivity> {
        val today = clock()
        return gameDao.observeEventsSince(YearActivity.firstDay(today).toEpochDay()).map { YearActivity.of(today, it) }
    }

    /** Pics et creux par jour de la semaine, tendances et comparaisons dans le temps. */
    fun observeTrends(): Flow<app.sentier.domain.Trends> {
        val today = clock()
        val from = today.toEpochDay() - TRENDS_DAYS
        return combine(gameDao.observeEventsSince(from), habits.observeHabitsWithStats()) { events, habitStats ->
            fun perDay(keep: (GameEvent) -> Boolean) = events.filter(keep).groupingBy { it.day }.eachCount()
            app.sentier.domain.Trends.build(
                today = today,
                all = perDay { GameEvent.isActivity(it.kind) },
                tasks = perDay { it.kind == GameEvent.TASK },
                habits = perDay { it.kind == GameEvent.HABIT },
                habitStats = habitStats,
            )
        }
    }

    companion object {
        /** Historique lu pour les tendances : 16 semaines. */
        const val TRENDS_DAYS = 112L

        fun firstDay(period: StatsPeriod, today: LocalDate): LocalDate = when (period) {
            StatsPeriod.WEEK -> today.minusDays(6)
            StatsPeriod.MONTH -> today.minusDays(29)
            StatsPeriod.YEAR -> today.withDayOfMonth(1).minusMonths(11)
        }

        fun build(
            period: StatsPeriod,
            today: LocalDate,
            steps: Map<Long, Long>,
            events: List<GameEvent>,
            habitStats: List<HabitWithStats>,
            moods: Map<Long, Int> = emptyMap(),
        ): Stats {
            val start = firstDay(period, today)
            val first = start.toEpochDay()
            val last = today.toEpochDay()
            val inRange = events.filter { it.day in first..last }
            val stepDays = steps.filterKeys { it in first..last }

            val buckets = when (period) {
                StatsPeriod.WEEK, StatsPeriod.MONTH -> (first..last).map { day ->
                    val date = LocalDate.ofEpochDay(day)
                    val label = if (period == StatsPeriod.WEEK) {
                        date.dayOfWeek.getDisplayName(TextStyle.NARROW, app.sentier.domain.Lang.locale).uppercase(app.sentier.domain.Lang.locale)
                    } else {
                        date.dayOfMonth.toString()
                    }
                    bucket(label, stepDays.filterKeys { it == day }, inRange.filter { it.day == day })
                }
                StatsPeriod.YEAR -> (0L..11L).map { m ->
                    val month = start.plusMonths(m)
                    val range = month.toEpochDay()..month.plusMonths(1).minusDays(1).toEpochDay()
                    val label = month.month.getDisplayName(TextStyle.NARROW, app.sentier.domain.Lang.locale).uppercase(app.sentier.domain.Lang.locale)
                    bucket(label, stepDays.filterKeys { it in range }, inRange.filter { it.day in range })
                }
            }

            val walked = stepDays.values.filter { it > 0 }
            val rates = habitStats.filter { !it.habit.archived }.map { h ->
                val since = maxOf(first, h.habit.createdDay)
                val days = ((last - since + 1).toInt() - (since..last).count { h.isSkippedOn(it) }).coerceAtLeast(1)
                HabitRate(h.habit.name, h.habit.color, (since..last).count { h.isDoneOn(it) }, days)
            }
            val moodRange = moods.filterKeys { it in first..last }
            val moodLevels = when (period) {
                StatsPeriod.WEEK, StatsPeriod.MONTH -> (first..last).map { MoodInsights.average(moodRange, it..it).toFloat() }
                StatsPeriod.YEAR -> (0L..11L).map { m ->
                    val month = start.plusMonths(m)
                    MoodInsights.average(moodRange, month.toEpochDay()..month.plusMonths(1).minusDays(1).toEpochDay()).toFloat()
                }
            }
            // Heures de sommeil par jour : l'habitude de sommeil chiffrée, qu'elle soit saisie à la main ou lue dans Health Connect.
            val sleep = habitStats.filter { !it.habit.archived && HealthLink.isSleep(it.habit) }
                .flatMap { h -> h.values.mapNotNull { (day, v) -> HealthLink.sleepHours(h.habit, v)?.let { day to it } } }
                .toMap()
            return Stats(
                period = period,
                buckets = buckets,
                days = (last - first + 1).toInt(),
                totalSteps = walked.sum(),
                averageSteps = if (walked.isEmpty()) 0 else walked.sum() / walked.size,
                bestDaySteps = walked.maxOrNull() ?: 0,
                goalDays = inRange.count { it.kind == GameEvent.STEPS },
                habitsDone = inRange.count { it.kind == GameEvent.HABIT },
                tasksDone = inRange.count { it.kind == GameEvent.TASK },
                xp = inRange.sumOf { it.xp },
                activeDays = inRange.filter { GameEvent.isActivity(it.kind) }.map { it.day }.distinct().size,
                habitRates = rates,
                moodLevels = moodLevels,
                moodDays = moodRange.size,
                moodAverage = MoodInsights.average(moodRange, first..last),
                stepsByMood = MoodInsights.compare(moodRange, stepDays.mapValues { it.value.toDouble() }),
                sleepByMood = MoodInsights.compare(moodRange, sleep),
                tasksByMood = MoodInsights.compareAll(
                    moodRange, inRange.filter { it.kind == GameEvent.TASK }.groupingBy { it.day }.eachCount().mapValues { it.value.toDouble() },
                ),
                habitMoods = habitStats.filter { !it.habit.archived }
                    .map { h -> HabitMood(h.habit.name, h.habit.color, MoodInsights.rate(moodRange, h.habit.createdDay) { h.isDoneOn(it) }) }
                    .filter { it.rate.comparable && it.rate.gap >= 0.15 }
                    .sortedByDescending { it.rate.gap }
                    .take(3),
                loading = false,
            )
        }

        private fun bucket(label: String, steps: Map<Long, Long>, events: List<GameEvent>) = StatsBucket(
            label = label,
            steps = steps.values.sum(),
            habits = events.count { it.kind == GameEvent.HABIT },
            tasks = events.count { it.kind == GameEvent.TASK },
            xp = events.filter { it.kind != GameEvent.PURCHASE }.sumOf { it.xp },
        )
    }
}
