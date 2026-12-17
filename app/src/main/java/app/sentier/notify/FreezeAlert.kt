/*
 * Sentier — appli de motivation personnelle.
 * Copyright (C) 2026 Les auteurs de Sentier
 * Licence GPL-3.0 ou ultérieure, voir le fichier LICENSE.
 */
package app.sentier.notify

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import app.sentier.SentierApplication
import app.sentier.domain.StreakInfo
import app.sentier.domain.tr
import kotlinx.coroutines.flow.first
import java.util.concurrent.TimeUnit

/**
 * Prévient quand un gel de série vient d'être utilisé. Le gel s'applique tout seul (la série est
 * recalculée à partir de l'historique) : on compare donc le nombre de gels utilisés au nombre déjà annoncé.
 */
object FreezeAlert {
    private const val WORK = "gel-serie"

    /** Message à afficher, ou null s'il n'y a rien de nouveau. [notified] vaut null avant la première vérification. */
    fun message(streak: StreakInfo, notified: Int?): Pair<String, String>? {
        if (notified == null || streak.freezesUsed <= notified) return null
        val n = streak.freezesUsed - notified
        val left = streak.freezes
        val title = tr("Un gel a protégé ta série", "A freeze protected your streak")
        val kept = if (streak.current > 0) tr("Ta série de ${streak.current} jours continue.", "Your ${streak.current}-day streak goes on.") else ""
        val reserve = when (left) {
            0 -> tr("Plus aucun gel en réserve : fais une action aujourd'hui.", "No freezes left: do something today.")
            1 -> tr("Il te reste 1 gel.", "You have 1 freeze left.")
            else -> tr("Il te reste $left gels.", "You have $left freezes left.")
        }
        val used = if (n > 1) tr("$n gels ont été utilisés pour tes jours manqués.", "$n freezes were used for your missed days.")
        else tr("Tu n'as pas atteint tes objectifs hier : un gel a été utilisé.", "You missed your goals yesterday: a freeze was used.")
        return title to listOf(used, kept, reserve).filter { it.isNotBlank() }.joinToString(" ")
    }

    /** Vérifie et annonce. Au tout premier appel, rien n'est annoncé : on note seulement l'état actuel. */
    suspend fun check(app: SentierApplication) {
        val streak = app.game.observe().first().streak
        val notified = app.settings.freezeNotified()
        message(streak, notified)?.let { (title, text) -> Notifier.showFreezeUsed(app, title, text) }
        if (notified != streak.freezesUsed) app.settings.setFreezeNotified(streak.freezesUsed)
    }

    /** Une vérification par jour, même si l'appli n'est pas ouverte. */
    fun ensureScheduled(context: Context) {
        val request = PeriodicWorkRequestBuilder<FreezeWorker>(1, TimeUnit.DAYS).build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(WORK, ExistingPeriodicWorkPolicy.KEEP, request)
    }
}

class FreezeWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        runCatching { FreezeAlert.check(applicationContext as SentierApplication) }
        runCatching { PenaltyAlert.check(applicationContext as SentierApplication) }
        return Result.success()
    }
}
