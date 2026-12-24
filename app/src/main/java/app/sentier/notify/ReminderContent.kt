/*
 * Sentier — appli de motivation personnelle.
 * Copyright (C) 2026 Les auteurs de Sentier
 * Licence GPL-3.0 ou ultérieure, voir le fichier LICENSE.
 */
package app.sentier.notify

import app.sentier.domain.tr
import app.sentier.data.HabitWithStats
import app.sentier.data.Task
import app.sentier.data.TaskWithCounts
import app.sentier.data.isDoneOn
import app.sentier.domain.PenaltyLoss
import app.sentier.domain.StreakInfo
import app.sentier.ui.habits.formatValue
import java.time.LocalDateTime
import java.time.LocalTime

/** Une chose à faire, telle qu'affichée dans un rappel. */
data class ReminderItem(
    val type: Type,
    val id: Long,
    val title: String,
    /** Précision affichée sous le titre (ex. « 5 / 8 verres », « En retard »). */
    val detail: String? = null,
    /** Vrai si on peut la valider d'un geste depuis la notification. */
    val canComplete: Boolean = true,
) {
    enum class Type { TASK, HABIT }
}

/** Contenu d'un rappel : le résumé et les choses listées. */
data class ReminderMessage(
    val title: String,
    val text: String,
    val items: List<ReminderItem>,
)

/**
 * Textes des rappels du matin et du soir. Tout est calculé ici, sans Android,
 * pour être testé facilement.
 */
object ReminderContent {
    /** Nombre maximum de choses détaillées dans un rappel. */
    const val MAX_ITEMS = 5

    /** Tâches encore à faire aujourd'hui (en retard comprises). */
    fun pendingTasks(tasks: List<TaskWithCounts>, today: Long): List<ReminderItem> =
        tasks.filter { !it.isDoneOn(today) }.map { t ->
            val late = t.dueDay != null && t.dueDay < today
            ReminderItem(ReminderItem.Type.TASK, t.id, t.title, detail = if (late) tr("En retard", "Overdue") else null)
        }

    /** Habitudes encore à faire aujourd'hui. */
    fun pendingHabits(habits: List<HabitWithStats>, today: Long): List<ReminderItem> =
        habits.filter { isDueToday(it, today) }.map { h ->
            val detail = if (h.habit.isNumeric) {
                "${formatValue(h.valueOn(today))} / ${formatValue(h.habit.target)} ${h.habit.unit}".trim()
            } else null
            ReminderItem(ReminderItem.Type.HABIT, h.habit.id, h.habit.name, detail, canComplete = !h.habit.isNumeric)
        }

    /**
     * Une habitude est à faire aujourd'hui si elle ne l'est pas déjà et si son quota
     * n'est pas atteint : « 3 fois par semaine » déjà fait 3 fois ces 7 derniers jours
     * ne rappelle rien.
     */
    fun isDueToday(h: HabitWithStats, today: Long): Boolean {
        if (h.habit.archived || h.isDoneOn(today) || h.isSkippedOn(today)) return false
        // Jours précis : rien à faire les autres jours.
        if (!h.habit.isScheduledOn(today)) return false
        if (h.habit.weekdays != 0) return true
        if (h.habit.freqNum >= h.habit.freqDen) return true
        val window = (today - h.habit.freqDen + 1)..today
        return window.count { h.isDoneOn(it) } < h.habit.freqNum
    }

    /** Le matin : le programme de la journée. Rien à envoyer si la journée est vide. */
    fun morning(tasks: List<ReminderItem>, habits: List<ReminderItem>, streak: StreakInfo): ReminderMessage? {
        if (tasks.isEmpty() && habits.isEmpty()) return null
        val late = tasks.count { it.detail == tr("En retard", "Overdue") }
        val lateText = if (late > 0) tr(" (dont $late en retard)", " ($late overdue)") else ""
        val tasksText = if (tasks.isNotEmpty()) count(tasks.size, tr("tâche", "task"), tr("tâches", "tasks")) + lateText else null
        val habitsText = if (habits.isNotEmpty()) count(habits.size, tr("habitude", "habit"), tr("habitudes", "habits")) else null
        val streakText = if (streak.current > 1) tr(" Série en cours : ${streak.current} jours.", " Current streak: ${streak.current} days.") else ""
        return ReminderMessage(
            title = tr("Au programme aujourd'hui", "On the plan today"),
            text = listOfNotNull(tasksText, habitsText).joinToString(tr(" et ", " and ")) + "." + streakText,
            items = (tasks + habits).take(MAX_ITEMS),
        )
    }

    /** Le soir : ce qui reste, à valider d'un geste. Rien à envoyer si tout est fait. */
    fun evening(tasks: List<ReminderItem>, habits: List<ReminderItem>, streak: StreakInfo): ReminderMessage? {
        if (tasks.isEmpty() && habits.isEmpty()) return null
        val rest = tr("Il reste ", "Still to do: ") + remaining(tasks.size, habits.size)
        return if (streak.current > 0 && !streak.activeToday) {
            ReminderMessage(
                title = tr("Ta série de ${count(streak.current, "jour", "jours")} t'attend", "Your ${count(streak.current, "day", "days")} streak is waiting"),
                text = tr("$rest. Une seule suffit pour la garder.", "$rest. Just one is enough to keep it."),
                items = (tasks + habits).take(MAX_ITEMS),
            )
        } else {
            ReminderMessage(
                title = tr("Encore un petit effort ?", "One more little effort?"),
                text = tr("$rest pour aujourd'hui.", "$rest for today."),
                items = (tasks + habits).take(MAX_ITEMS),
            )
        }
    }

    /**
     * L'alerte du soir : moins de [goal] tâches faites ([done]). Rien à dire si l'objectif est atteint.
     * [loss] est ce que coûterait la journée en pénalité si elle s'arrêtait là (null si les pénalités sont éteintes).
     */
    fun alert(done: Int, goal: Int, pending: List<ReminderItem>, loss: PenaltyLoss?): ReminderMessage? {
        if (done >= goal) return null
        val left = goal - done
        val title = tr(
            "Attention : $done/$goal tâches aujourd'hui",
            "Heads up: $done/$goal tasks today",
        )
        val goalText = tr(
            "Encore " + count(left, "tâche", "tâches") + " pour ton objectif.",
            "" + count(left, "task", "tasks") + " to go for your goal.",
        )
        val penaltyText = when {
            loss == null -> ""
            loss.any -> tr(
                " Il en faut encore ${loss.missing} avant minuit pour éviter ${lossText(loss.xp, loss.gold)}.",
                " ${loss.missing} more before midnight to avoid ${lossText(loss.xp, loss.gold)}.",
            )
            else -> tr(" Le minimum du jour est atteint : pas de pénalité.", " Today's minimum is reached: no penalty.")
        }
        return ReminderMessage(title = title, text = goalText + penaltyText, items = pending.take(MAX_ITEMS))
    }

    /** « −20 XP et −4 or ». */
    fun lossText(xp: Int, gold: Int): String = listOfNotNull(
        if (xp > 0) "−$xp XP" else null,
        if (gold > 0) tr("−$gold or", "−$gold gold") else null,
    ).joinToString(tr(" et ", " and "))

    /**
     * Rappel d'une habitude à son heure : rien si elle est déjà faite aujourd'hui
     * ou si son quota de la période est atteint.
     */
    fun habitReminder(h: HabitWithStats, today: Long): ReminderMessage? {
        if (!isDueToday(h, today)) return null
        val item = pendingHabits(listOf(h), today).first()
        val text = if (h.habit.isNumeric) {
            tr("Aujourd'hui : ${item.detail}. Chaque petit pas compte.", "Today: ${item.detail}. Every little step counts.")
        } else {
            tr("C'est l'heure. Un geste suffit pour la cocher.", "It's time. One tap is enough to check it.")
        }
        return ReminderMessage(title = h.habit.name, text = text, items = listOf(item))
    }

    /** Rappel d'une tâche à son heure : rien si elle est déjà faite ou pas encore à l'échéance. */
    fun taskReminder(task: Task, today: Long): ReminderMessage? {
        if (task.isCompleted) return null
        val due = task.dueDay ?: return null
        if (due > today) return null
        val late = due < today
        val text = if (late) tr("En retard : un petit pas suffit pour la rattraper.", "Overdue: one small step is enough to catch up.")
        else tr("C'est l'heure. Un geste suffit pour la valider.", "It's time. One tap is enough to complete it.")
        return ReminderMessage(
            title = task.title,
            text = text,
            items = listOf(ReminderItem(ReminderItem.Type.TASK, task.id, task.title, detail = if (late) tr("En retard", "Overdue") else null)),
        )
    }

    /**
     * Rappel quotidien des tâches en retard (échéance avant [today], pas encore faites).
     * Rien à envoyer s'il n'y en a aucune.
     */
    fun overdue(tasks: List<Task>, today: Long): ReminderMessage? {
        val late = tasks.filter { !it.isCompleted && it.parentId == null && it.dueDay != null && it.dueDay < today }
            .sortedWith(compareBy<Task> { it.dueDay }.thenByDescending { it.priority })
        if (late.isEmpty()) return null
        val items = late.map { t ->
            val days = (today - t.dueDay!!).toInt()
            ReminderItem(ReminderItem.Type.TASK, t.id, t.title, detail = lateBy(days))
        }
        val title = if (late.size > 1) tr("${late.size} tâches en retard", "${late.size} overdue tasks") else tr("1 tâche en retard", "1 overdue task")
        val text = tr(
            "Pas de panique : choisis-en une et fais un petit pas, ou replanifie-les d'un geste.",
            "No panic: pick one and take a small step, or reschedule them in one tap.",
        )
        return ReminderMessage(title = title, text = text, items = items.take(MAX_ITEMS))
    }

    /** « En retard d'1 jour », « En retard de 3 jours ». */
    fun lateBy(days: Int): String =
        if (days <= 1) tr("En retard d'1 jour", "1 day overdue") else tr("En retard de $days jours", "$days days overdue")

    /** Prochain passage à [minuteOfDay] (minutes depuis minuit), strictement après [now]. */
    fun nextOccurrence(now: LocalDateTime, minuteOfDay: Int): LocalDateTime {
        val time = LocalTime.of(minuteOfDay / 60, minuteOfDay % 60)
        val today = now.toLocalDate().atTime(time)
        return if (today.isAfter(now)) today else today.plusDays(1)
    }

    /** Heure lisible, ex. « 08:00 ». */
    fun formatMinute(minuteOfDay: Int): String = "%02d:%02d".format(minuteOfDay / 60, minuteOfDay % 60)

    private fun remaining(tasks: Int, habits: Int): String = listOfNotNull(
        if (tasks > 0) count(tasks, tr("tâche", "task"), tr("tâches", "tasks")) else null,
        if (habits > 0) count(habits, tr("habitude", "habit"), tr("habitudes", "habits")) else null,
    ).joinToString(tr(" et ", " and "))

    private fun count(n: Int, one: String, many: String) = "$n ${if (n > 1) many else one}"
}
