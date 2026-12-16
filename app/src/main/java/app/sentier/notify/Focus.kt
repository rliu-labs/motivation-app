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
import app.sentier.SentierApplication
import app.sentier.data.FocusSession
import app.sentier.data.Gain
import app.sentier.domain.tr
import kotlinx.coroutines.flow.first
import java.util.concurrent.TimeUnit

/** Séances de concentration : le minuteur tient sur l'heure de fin, donc il survit à la fermeture de l'appli. */
object Focus {
    private const val WORK = "concentration"

    suspend fun start(app: SentierApplication, minutes: Int, task: String, now: Long = System.currentTimeMillis()) {
        val session = FocusSession(now, minutes, task.replace('|', ' '))
        app.settings.setFocus(session)
        val request = OneTimeWorkRequestBuilder<FocusWorker>().setInitialDelay(minutes.toLong(), TimeUnit.MINUTES).build()
        WorkManager.getInstance(app).enqueueUniqueWork(WORK, ExistingWorkPolicy.REPLACE, request)
    }

    suspend fun cancel(app: SentierApplication) {
        app.settings.setFocus(null)
        WorkManager.getInstance(app).cancelUniqueWork(WORK)
    }

    /** Si la séance en cours est finie : verse la récompense, la range et renvoie (séance, gain). */
    suspend fun finishIfDue(app: SentierApplication, now: Long = System.currentTimeMillis()): Pair<FocusSession, Gain?>? {
        val session = app.settings.focus.first() ?: return null
        if (now < session.endMs) return null
        val gain = app.game.onFocusDone(session.startMs, session.minutes)
        app.settings.setFocus(null)
        return session to gain
    }
}

class FocusWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val app = applicationContext as SentierApplication
        // Un peu de marge : le travail peut partir quelques secondes avant l'heure exacte.
        Focus.finishIfDue(app, System.currentTimeMillis() + 15_000)?.let { (session, gain) ->
            val title = tr("Séance terminée, bravo !", "Session over, well done!")
            val reward = gain?.let { tr(" +${it.xp} XP, +${it.gold} or", " +${it.xp} XP, +${it.gold} gold") }.orEmpty()
            Notifier.showFocusDone(app, title, tr("${session.minutes} minutes de concentration.$reward", "${session.minutes} focused minutes.$reward"))
        }
        return Result.success()
    }
}
