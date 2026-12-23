/*
 * Sentier — appli de motivation personnelle.
 * Copyright (C) 2026 Les auteurs de Sentier
 * Licence GPL-3.0 ou ultérieure, voir le fichier LICENSE.
 */
package app.sentier.widget

import app.sentier.domain.tr
import app.sentier.data.isDoneOn
import app.sentier.data.GameRepository
import app.sentier.data.HabitDao
import app.sentier.data.HabitRepository
import app.sentier.data.Settings
import app.sentier.data.StepSource
import app.sentier.data.TaskRepository
import app.sentier.notify.ReminderContent
import app.sentier.notify.ReminderItem
import kotlinx.coroutines.flow.first
import java.text.NumberFormat
import java.util.Locale

/** Ce qu'affichent les widgets de l'écran d'accueil. */
data class WidgetData(
    val streak: Int = 0,
    /** Vrai si aujourd'hui compte déjà dans la série. */
    val activeToday: Boolean = false,
    val level: Int = 1,
    val steps: Long = 0,
    val stepGoal: Int = 8000,
    /** Faux si le comptage des pas n'est pas activé. */
    val stepsOn: Boolean = false,
    /** Les premières choses à faire aujourd'hui (tâches puis habitudes). */
    val items: List<ReminderItem> = emptyList(),
    /** Nombre total de choses à faire aujourd'hui. */
    val remaining: Int = 0,
    /** Tâches à faire aujourd'hui qui ne sont pas en retard. */
    val dueTasks: Int = 0,
    /** Tâches dont l'échéance est passée. */
    val lateTasks: Int = 0,
    /** Tâches validées aujourd'hui. */
    val doneTasks: Int = 0,
) {
    /** Part des tâches du jour déjà faites (1 s'il n'y avait rien à faire). */
    val taskProgress: Float
        get() {
            val total = doneTasks + dueTasks + lateTasks
            return if (total == 0) 1f else doneTasks.toFloat() / total
        }

    val stepProgress: Float get() = if (stepGoal <= 0) 0f else (steps.toFloat() / stepGoal).coerceIn(0f, 1f)

    val stepsText: String get() = formatInt(steps)
    val goalText: String get() = formatInt(stepGoal.toLong())

    val streakText: String
        get() = when (streak) {
            0 -> tr("Pas de série", "No streak")
            1 -> tr("1 jour", "1 day")
            else -> tr("$streak jours", "$streak days")
        }

    /** Résumé sous le titre du widget « Aujourd'hui ». */
    val summary: String
        get() = when {
            remaining == 0 -> tr("Tout est fait pour aujourd'hui. Bravo !", "All done for today. Well done!")
            remaining == 1 -> tr("Encore 1 chose à faire", "1 thing left to do")
            else -> tr("Encore $remaining choses à faire", "$remaining things left to do")
        }

    companion object {
        /** Nombre de lignes affichées au plus dans le widget « Aujourd'hui ». */
        const val MAX_ITEMS = 8

        private fun formatInt(n: Long): String = NumberFormat.getIntegerInstance(app.sentier.domain.Lang.locale).format(n)

        suspend fun load(
            tasks: TaskRepository,
            habits: HabitRepository,
            habitDao: HabitDao,
            game: GameRepository,
            settings: Settings,
        ): WidgetData {
            val today = tasks.today().toEpochDay()
            val (done, todayTasks) = tasks.observeToday().first().partition { it.isDoneOn(today) }
            val late = todayTasks.count { t -> t.dueDay != null && t.dueDay < today }
            val pending = ReminderContent.pendingTasks(todayTasks, today) +
                ReminderContent.pendingHabits(habits.observeHabitsWithStats().first(), today)
            val state = game.observe().first()
            val stepSettings = settings.currentSteps()
            val steps = habitDao.observeStepsSince(today).first().firstOrNull { it.day == today }?.steps ?: 0L
            return WidgetData(
                streak = state.streak.current,
                activeToday = state.streak.activeToday,
                level = state.level.level,
                steps = steps,
                stepGoal = stepSettings.goal,
                stepsOn = stepSettings.source != StepSource.NONE,
                items = pending.take(MAX_ITEMS),
                remaining = pending.size,
                dueTasks = todayTasks.size - late,
                lateTasks = late,
                doneTasks = done.size,
            )
        }
    }
}
