/*
 * Sentier — appli de motivation personnelle.
 * Copyright (C) 2026 Les auteurs de Sentier
 * Licence GPL-3.0 ou ultérieure, voir le fichier LICENSE.
 */
package app.sentier.notify

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import app.sentier.SentierApplication
import app.sentier.data.Task
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

/**
 * Rappel d'une tâche à l'heure choisie dans sa fiche, le jour de son échéance (et chaque jour
 * tant qu'elle est en retard). Une seule tâche de fond par tâche ; au moment de sonner, elle
 * relit la tâche : si elle est faite, supprimée ou repoussée, elle ne dit rien.
 */
object TaskReminders {
    private const val TAG = "rappel-tache"

    private fun workName(taskId: Long) = "$TAG-$taskId"

    /**
     * Prochain rappel d'une tâche, ou null s'il n'y en a pas (pas d'heure, pas d'échéance, tâche finie).
     * C'est l'heure choisie, le jour de l'échéance ou, si elle est passée, le prochain passage de cette heure.
     */
    fun nextFire(task: Task, now: LocalDateTime): LocalDateTime? {
        val minute = task.reminderMinute ?: return null
        val due = task.dueDay ?: return null
        if (task.isCompleted) return null
        val next = ReminderContent.nextOccurrence(now, minute)
        val dueDate = LocalDate.ofEpochDay(due)
        return if (dueDate.isAfter(next.toLocalDate())) dueDate.atTime(LocalTime.of(minute / 60, minute % 60)) else next
    }

    /** Programme (ou annule) le rappel d'une tâche d'après son état actuel dans la base. */
    suspend fun update(app: SentierApplication, taskId: Long, policy: ExistingWorkPolicy = ExistingWorkPolicy.REPLACE) {
        val task = app.database.taskDao().getTask(taskId)
        if (task == null) cancel(app, taskId) else schedule(app, task, policy)
    }

    internal fun schedule(context: Context, task: Task, policy: ExistingWorkPolicy) {
        val now = LocalDateTime.now()
        val next = nextFire(task, now)
        if (next == null) {
            cancel(context, task.id)
            return
        }
        val at = next.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val request = OneTimeWorkRequestBuilder<TaskReminderWorker>()
            .setInitialDelay(Duration.between(now, next))
            .setInputData(workDataOf(TaskReminderWorker.KEY_ID to task.id, TaskReminderWorker.KEY_AT to at))
            .addTag(TAG)
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(workName(task.id), policy, request)
    }

    fun cancel(context: Context, taskId: Long) {
        WorkManager.getInstance(context).cancelUniqueWork(workName(taskId))
    }

    /** À l'ouverture de l'appli : s'assure que les rappels des tâches sont bien programmés. */
    suspend fun ensureScheduled(app: SentierApplication) {
        for (t in app.database.taskDao().tasksWithReminder()) schedule(app, t, ExistingWorkPolicy.KEEP)
    }

    /** Après une restauration : repart de zéro avec les tâches de la sauvegarde. */
    suspend fun rescheduleAll(app: SentierApplication) {
        WorkManager.getInstance(app).cancelAllWorkByTag(TAG)
        for (t in app.database.taskDao().tasksWithReminder()) schedule(app, t, ExistingWorkPolicy.REPLACE)
    }

    /** Affiche le rappel tout de suite. Renvoie false s'il n'y avait rien à rappeler. */
    suspend fun show(app: SentierApplication, taskId: Long): Boolean {
        val task = app.database.taskDao().getTask(taskId) ?: return false
        val message = ReminderContent.taskReminder(task, app.tasks.today().toEpochDay()) ?: return false
        Notifier.showTask(app, message)
        return true
    }
}

/** Affiche le rappel d'une tâche, puis programme le suivant (lendemain si elle est en retard). */
class TaskReminderWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val app = applicationContext as SentierApplication
        val id = inputData.getLong(KEY_ID, -1L).takeIf { it > 0 } ?: return Result.success()
        val task = app.database.taskDao().getTask(id) ?: return Result.success()
        if (task.reminderMinute == null) return Result.success()

        val target = inputData.getLong(KEY_AT, System.currentTimeMillis())
        if (!Reminders.isTooLate(target, System.currentTimeMillis())) {
            runCatching { TaskReminders.show(app, id) }
        }
        // Le rappel suivant est calculé sur l'état actuel : une tâche faite ou repoussée n'en a plus (ou plus tard).
        TaskReminders.schedule(app, task, ExistingWorkPolicy.APPEND_OR_REPLACE)
        return Result.success()
    }

    companion object {
        const val KEY_ID = "id"
        const val KEY_AT = "at"
    }
}
