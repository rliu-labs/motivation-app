/*
 * Sentier — appli de motivation personnelle.
 * Copyright (C) 2026 Les auteurs de Sentier
 * Licence GPL-3.0 ou ultérieure, voir le fichier LICENSE.
 */
package app.sentier.data

import app.sentier.domain.HabitScore
import app.sentier.domain.HabitTemplate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.time.LocalDate

/** Une habitude avec ses valeurs récentes et son score de force. */
data class HabitWithStats(
    val habit: Habit,
    /** Valeur saisie par jour (epoch day). */
    val values: Map<Long, Double>,
    /** Score de force, 0 à 1. */
    val strength: Double,
) {
    fun valueOn(day: Long): Double = values[day] ?: 0.0
    fun completionOn(day: Long): Double = HabitScore.completionOf(valueOn(day), habit.isNumeric, habit.target)
    fun isDoneOn(day: Long): Boolean = completionOn(day) >= 1.0
    fun isRelapseOn(day: Long): Boolean = valueOn(day) == Habit.RELAPSE
    fun isSkippedOn(day: Long): Boolean = valueOn(day) == Habit.SKIP
    /** Dernier jour d'une pause en cours à partir d'aujourd'hui, ou null s'il n'y en a pas. */
    fun pausedUntil(today: Long): Long? {
        if (!isSkippedOn(today)) return null
        var day = today
        while (isSkippedOn(day + 1)) day++
        return day
    }
    fun daysWithout(today: Long): Long = app.sentier.domain.AvoidHabit.daysWithout(values, habit.createdDay, today)

    /** Avancement de la semaine ou du mois en cours pour une habitude « X fois par semaine / mois », sinon null. */
    fun progress(today: Long): app.sentier.domain.PeriodProgress? =
        app.sentier.domain.HabitInsights.progress(habit, today, ::isDoneOn)
}

class HabitRepository(
    private val dao: HabitDao,
    private val game: GameRepository? = null,
    private val clock: () -> LocalDate = { LocalDate.now() },
) {
    fun today(): LocalDate = clock()

    /** Habitudes actives avec leurs statistiques (valeurs sur la dernière année). */
    fun observeHabitsWithStats(): Flow<List<HabitWithStats>> {
        val today = today().toEpochDay()
        return combine(dao.observeHabits(), dao.observeLogsSince(today - HISTORY_DAYS)) { habits, logs ->
            val byHabit = logs.groupBy { it.habitId }
            habits.map { habit -> stats(habit, byHabit[habit.id].orEmpty(), today) }
        }
    }

    fun observeHabitWithStats(id: Long): Flow<HabitWithStats?> {
        val today = today().toEpochDay()
        return combine(dao.observeHabit(id), dao.observeLogs(id)) { habit, logs ->
            habit?.let { stats(it, logs, today) }
        }
    }

    private fun stats(habit: Habit, logs: List<HabitLog>, today: Long): HabitWithStats {
        val values = logs.associate { it.day to it.value }
        val completion = values.mapValues { (_, v) -> HabitScore.completionOf(v, habit.isNumeric, habit.target) }
        val start = minOf(habit.createdDay, logs.minOfOrNull { it.day } ?: habit.createdDay)
            .coerceAtLeast(today - HISTORY_DAYS)
        val skipped = values.filterValues { it == Habit.SKIP }.keys
        val strength = HabitScore.compute(completion, habit.freqNum, habit.freqDen, start, today, habit.weekdays, skipped)
        return HabitWithStats(habit, values, strength)
    }

    suspend fun getHabit(id: Long): Habit? = dao.getHabit(id)

    suspend fun addHabit(habit: Habit): Long =
        dao.insert(habit.copy(id = 0, createdDay = today().toEpochDay(), position = dao.maxPosition() + 1))

    suspend fun addFromTemplate(t: HabitTemplate): Long = addHabit(
        Habit(
            name = t.name, color = t.color, icon = t.icon, type = t.type, target = t.target, unit = t.unit,
            freqNum = t.freqNum, freqDen = t.freqDen, createdDay = 0,
        )
    )

    suspend fun update(habit: Habit) = dao.update(habit)
    suspend fun delete(habit: Habit) = dao.delete(habit)

    /** Coche ou décoche une habitude oui/non. Renvoie true si elle est maintenant faite. */
    suspend fun toggle(habit: Habit, day: LocalDate = today(), rewards: Boolean = true): Boolean {
        val epoch = day.toEpochDay()
        val current = dao.getLog(habit.id, epoch)
        val done = if (current != null && current.value > 0) {
            dao.deleteLog(habit.id, epoch)
            false
        } else {
            dao.putLog(HabitLog(habit.id, epoch, 1.0))
            true
        }
        if (rewards || !done) game?.onHabit(habit, epoch, done)
        return done
    }

    /** Note (ou annule) un écart pour une habitude à éviter. Renvoie true si l'écart est maintenant noté. */
    suspend fun toggleRelapse(habit: Habit, day: LocalDate = today()): Boolean {
        val epoch = day.toEpochDay()
        val noted = dao.getLog(habit.id, epoch)?.value == Habit.RELAPSE
        if (noted) dao.deleteLog(habit.id, epoch) else dao.putLog(HabitLog(habit.id, epoch, Habit.RELAPSE))
        game?.onHabit(habit, epoch, done = false)
        return !noted
    }

    /** Enregistre une valeur chiffrée (0 efface). */
    suspend fun setValue(habit: Habit, day: LocalDate, value: Double, rewards: Boolean = true) {
        val epoch = day.toEpochDay()
        if (value <= 0) dao.deleteLog(habit.id, epoch) else dao.putLog(HabitLog(habit.id, epoch, value))
        val done = HabitScore.completionOf(value, habit.isNumeric, habit.target) >= 1.0
        if (rewards || !done) game?.onHabit(habit, epoch, done)
    }

    /**
     * Une correction depuis le calendrier ne rapporte XP et or que pour les [REWARD_DAYS] derniers jours,
     * pour ne pas fabriquer de l'or en remplissant le passé. Décocher retire toujours le gain.
     */
    fun correctionRewards(day: LocalDate): Boolean = day.toEpochDay() > today().toEpochDay() - REWARD_DAYS

    /** Efface ce qui est noté pour un jour. */
    suspend fun clear(habit: Habit, day: LocalDate) {
        dao.deleteLog(habit.id, day.toEpochDay())
        game?.onHabit(habit, day.toEpochDay(), false)
    }

    /** Marque un jour comme « passé » : ni réussi ni manqué. */
    suspend fun skip(habit: Habit, day: LocalDate) {
        dao.putLog(HabitLog(habit.id, day.toEpochDay(), Habit.SKIP))
        game?.onHabit(habit, day.toEpochDay(), false)
    }

    /** Met l'habitude en pause [days] jours à partir d'aujourd'hui, sans écraser ce qui est déjà noté. */
    suspend fun pause(habit: Habit, days: Int) {
        val start = today().toEpochDay()
        for (day in start until start + days.coerceIn(1, MAX_PAUSE_DAYS)) {
            if (dao.getLog(habit.id, day) == null) dao.putLog(HabitLog(habit.id, day, Habit.SKIP))
        }
    }

    /** Termine la pause : retire les jours « passés » à partir d'aujourd'hui. */
    suspend fun resume(habit: Habit) {
        val start = today().toEpochDay()
        for (day in start until start + MAX_PAUSE_DAYS) {
            if (dao.getLog(habit.id, day)?.value == Habit.SKIP) dao.deleteLog(habit.id, day)
        }
    }

    /** Notes d'une habitude, la plus récente en premier. */
    fun observeNotes(habitId: Long): Flow<List<HabitNote>> = dao.observeNotes(habitId)

    /** Notes du jour, par habitude. */
    fun observeNotesOn(day: LocalDate = today()): Flow<Map<Long, String>> =
        dao.observeNotesOn(day.toEpochDay()).map { notes -> notes.associate { it.habitId to it.text } }

    suspend fun getNote(habitId: Long, day: LocalDate): String? = dao.getNote(habitId, day.toEpochDay())?.text

    /** Écrit la note du jour d'une habitude ; un texte vide l'efface. */
    suspend fun setNote(habitId: Long, day: LocalDate, text: String) {
        val clean = text.trim().take(HabitNote.MAX_LENGTH)
        val epoch = day.toEpochDay()
        if (clean.isEmpty()) dao.deleteNote(habitId, epoch) else dao.putNote(HabitNote(habitId, epoch, clean))
    }

    companion object {
        const val HISTORY_DAYS = 365L
        const val REWARD_DAYS = 7L
        const val MAX_PAUSE_DAYS = 90
    }
}
