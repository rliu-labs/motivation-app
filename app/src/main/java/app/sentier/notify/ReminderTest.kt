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
import app.sentier.domain.tr
import java.time.Duration

/** Notification d'essai : tout de suite, ou dans une minute comme un vrai rappel en arrière-plan. */
object ReminderTest {
    fun now(context: Context) = Notifier.showTest(
        context,
        tr("Test de rappel", "Reminder test"),
        tr("Les notifications fonctionnent.", "Notifications work."),
    )

    fun inOneMinute(context: Context) {
        val request = OneTimeWorkRequestBuilder<ReminderTestWorker>().setInitialDelay(Duration.ofMinutes(1)).build()
        WorkManager.getInstance(context).enqueueUniqueWork("rappel-test", ExistingWorkPolicy.REPLACE, request)
    }
}

class ReminderTestWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        ReminderTest.now(applicationContext)
        return Result.success()
    }
}
