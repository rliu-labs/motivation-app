/*
 * Sentier — appli de motivation personnelle.
 * Copyright (C) 2026 Les auteurs de Sentier
 * Licence GPL-3.0 ou ultérieure, voir le fichier LICENSE.
 */
package app.sentier.notify

import app.sentier.domain.tr
import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import kotlinx.coroutines.runBlocking
import app.sentier.MainActivity
import app.sentier.SentierApplication
import app.sentier.R

/** Affiche les notifications de Sentier. */
object Notifier {
    const val CHANNEL = "rappels"
    const val CHANNEL_HABITS = "rappels-habitudes"
    const val CHANNEL_WEEKLY = "bilan-semaine"
    const val CHANNEL_TASKS = "rappels-taches"
    const val CHANNEL_FREEZE = "gel-serie"
    const val CHANNEL_OVERDUE = "retards"
    private const val GROUP_EVENING = "app.sentier.SOIR"
    const val ID_MORNING = 1
    const val ID_EVENING = 2
    const val ID_WEEKLY = 3
    const val ID_FREEZE = 4
    const val ID_OVERDUE = 5
    const val CHANNEL_FOCUS = "concentration"
    const val ID_FOCUS = 6
    const val ID_ALERT = 7
    const val ID_PENALTY = 8
    const val ID_TEST = 9
    const val CHANNEL_PENALTY = "penalites"
    const val CHANNEL_BACKUP = "sauvegarde"
    const val ID_BACKUP_FAILED = 10
    const val ID_BACKUP_SEND = 11

    /** Écran à ouvrir quand on touche une notification. */
    const val EXTRA_OPEN = "app.sentier.OUVRIR"
    const val OPEN_REVIEW = "bilan"
    const val OPEN_BACKUP = "sauvegarde"
    /** La page « Aujourd'hui » (les tâches du jour), demandée par le widget « Tâches ». */
    const val OPEN_TODAY = "aujourdhui"

    /** Identifiant de la notification d'une chose à faire (stable d'un soir à l'autre). */
    fun itemId(type: ReminderItem.Type, id: Long): Int = when (type) {
        ReminderItem.Type.TASK -> 100_000 + (id % 100_000).toInt()
        ReminderItem.Type.HABIT -> 200_000 + (id % 100_000).toInt()
    }

    /** Vrai si Android laisse Sentier afficher des notifications. */
    fun canPost(context: Context): Boolean {
        val granted = Build.VERSION.SDK_INT < 33 ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        return granted && NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    fun ensureChannel(context: Context) {
        NotificationManagerCompat.from(context).createNotificationChannel(
            NotificationChannelCompat.Builder(CHANNEL, NotificationManagerCompat.IMPORTANCE_DEFAULT)
                .setName(tr("Rappels", "Reminders"))
                .setDescription(tr("Le programme du matin et ce qui reste à faire le soir", "The morning plan and what is left to do in the evening"))
                .build()
        )
    }

    fun ensureHabitChannel(context: Context) {
        NotificationManagerCompat.from(context).createNotificationChannel(
            NotificationChannelCompat.Builder(CHANNEL_HABITS, NotificationManagerCompat.IMPORTANCE_DEFAULT)
                .setName(tr("Rappels des habitudes", "Habit reminders"))
                .setDescription(tr("Le rappel de chaque habitude, à l'heure choisie", "Each habit's reminder, at the chosen time"))
                .build()
        )
    }

    fun ensureTaskChannel(context: Context) {
        NotificationManagerCompat.from(context).createNotificationChannel(
            NotificationChannelCompat.Builder(CHANNEL_TASKS, NotificationManagerCompat.IMPORTANCE_DEFAULT)
                .setName(tr("Rappels des tâches", "Task reminders"))
                .setDescription(tr("Le rappel d'une tâche, à l'heure choisie", "A task's reminder, at the chosen time"))
                .build()
        )
    }

    /** Le rappel d'une tâche à son heure, avec un bouton « Fait ». */
    fun showTask(context: Context, message: ReminderMessage) {
        if (!canPost(context)) return
        val item = message.items.firstOrNull() ?: return
        ensureTaskChannel(context)
        val id = itemId(item.type, item.id)
        val builder = base(context, message.title, message.text, CHANNEL_TASKS)
        builder.addAction(0, tr("Fait", "Done"), ReminderActionReceiver.intent(context, item.type, item.id, id))
        post(context, id, builder.build())
    }

    /** Les tâches en retard : la liste, et un bouton pour tout replanifier à aujourd'hui. */
    fun showOverdue(context: Context, message: ReminderMessage) {
        if (!canPost(context)) return
        NotificationManagerCompat.from(context).createNotificationChannel(
            NotificationChannelCompat.Builder(CHANNEL_OVERDUE, NotificationManagerCompat.IMPORTANCE_DEFAULT)
                .setName(tr("Tâches en retard", "Overdue tasks"))
                .setDescription(tr("Un rappel quotidien des tâches dont la date est passée", "A daily reminder of tasks whose date has passed"))
                .build()
        )
        val notification = base(context, message.title, message.text, CHANNEL_OVERDUE)
            .setStyle(inbox(message))
            .addAction(0, tr("Replanifier à aujourd'hui", "Move to today"), ReminderActionReceiver.rescheduleOverdueIntent(context))
            .build()
        post(context, ID_OVERDUE, notification)
    }

    /** Annonce qu'un gel de série vient de protéger la série. */
    fun showFreezeUsed(context: Context, title: String, text: String) {
        if (!canPost(context)) return
        NotificationManagerCompat.from(context).createNotificationChannel(
            NotificationChannelCompat.Builder(CHANNEL_FREEZE, NotificationManagerCompat.IMPORTANCE_DEFAULT)
                .setName(tr("Gel de série", "Streak freeze"))
                .setDescription(tr("Prévient quand un gel a protégé ta série", "Tells you when a freeze has protected your streak"))
                .build()
        )
        val notification = base(context, title, text, CHANNEL_FREEZE)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .build()
        post(context, ID_FREEZE, notification)
    }

    /** L'alerte du soir : l'objectif de tâches n'est pas atteint, avec les tâches qui restent. */
    fun showAlert(context: Context, message: ReminderMessage) {
        if (!canPost(context)) return
        ensureChannel(context)
        val notification = base(context, message.title, message.text)
            .setStyle(if (message.items.isEmpty()) NotificationCompat.BigTextStyle().bigText(message.text) else inbox(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()
        post(context, ID_ALERT, notification)
    }

    /** Notification d'essai, sur le même canal que les rappels. */
    fun showTest(context: Context, title: String, text: String) {
        if (!canPost(context)) return
        ensureChannel(context)
        post(context, ID_TEST, base(context, title, text).build())
    }

    /** Annonce qu'une pénalité est tombée pour un jour manqué. */
    fun showPenalty(context: Context, title: String, text: String) {
        if (!canPost(context)) return
        NotificationManagerCompat.from(context).createNotificationChannel(
            NotificationChannelCompat.Builder(CHANNEL_PENALTY, NotificationManagerCompat.IMPORTANCE_DEFAULT)
                .setName(tr("Pénalités", "Penalties"))
                .setDescription(tr("Annonce l'XP et l'or retirés après un jour sous le minimum", "Tells you the XP and gold lost after a day under the minimum"))
                .build()
        )
        val notification = base(context, title, text, CHANNEL_PENALTY)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .build()
        post(context, ID_PENALTY, notification)
    }

    /** La copie de nuit a échoué. */
    fun showBackupFailed(context: Context, reason: String) =
        showBackup(context, ID_BACKUP_FAILED, tr("Copie de nuit non faite", "Nightly copy not done"), reason, NotificationCompat.CATEGORY_ERROR)

    /** Le rappel du dimanche : envoyer une copie hors du téléphone. */
    fun showBackupSend(context: Context) = showBackup(
        context, ID_BACKUP_SEND,
        tr("Mets une copie à l'abri", "Put a copy somewhere safe"),
        tr("Envoie ta sauvegarde chiffrée vers Proton Drive : si tu perds ton téléphone, tu retrouves tout.", "Send your encrypted backup to Proton Drive: if you lose your phone, you get everything back."),
        NotificationCompat.CATEGORY_REMINDER,
    )

    private fun showBackup(context: Context, id: Int, title: String, text: String, category: String) {
        if (!canPost(context)) return
        NotificationManagerCompat.from(context).createNotificationChannel(
            NotificationChannelCompat.Builder(CHANNEL_BACKUP, NotificationManagerCompat.IMPORTANCE_DEFAULT)
                .setName(tr("Sauvegarde", "Backup"))
                .setDescription(tr("Prévient si la copie de nuit échoue, et rappelle chaque semaine d'en envoyer une ailleurs", "Tells you if the nightly copy fails, and reminds you weekly to send one elsewhere"))
                .build()
        )
        val notification = base(context, title, text, CHANNEL_BACKUP)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(openApp(context, OPEN_BACKUP))
            .setCategory(category)
            .build()
        post(context, id, notification)
    }

    /** Retire les anciens rappels, mais pas l'alerte de sauvegarde : elle arrive la nuit, avant le rappel du matin. */
    private fun clearReminders(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java)
        for (n in manager.activeNotifications) {
            if (n.id != ID_BACKUP_FAILED && n.id != ID_BACKUP_SEND) manager.cancel(n.tag, n.id)
        }
    }

    /** Annonce la fin d'une séance de concentration. */
    fun showFocusDone(context: Context, title: String, text: String) {
        if (!canPost(context)) return
        NotificationManagerCompat.from(context).createNotificationChannel(
            NotificationChannelCompat.Builder(CHANNEL_FOCUS, NotificationManagerCompat.IMPORTANCE_DEFAULT)
                .setName(tr("Concentration", "Focus"))
                .setDescription(tr("Prévient quand une séance de concentration est terminée", "Tells you when a focus session is over"))
                .build()
        )
        val notification = base(context, title, text, CHANNEL_FOCUS)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .build()
        post(context, ID_FOCUS, notification)
    }

    /** Le bilan du dimanche : un résumé, et l'écran du bilan quand on le touche. */
    fun showWeeklyReview(context: Context, title: String, text: String) {
        if (!canPost(context)) return
        NotificationManagerCompat.from(context).createNotificationChannel(
            NotificationChannelCompat.Builder(CHANNEL_WEEKLY, NotificationManagerCompat.IMPORTANCE_DEFAULT)
                .setName(tr("Bilan de la semaine", "Weekly review"))
                .setDescription(tr("Le résumé de ta semaine, chaque dimanche", "A summary of your week, every Sunday"))
                .build()
        )
        val notification = base(context, title, text, CHANNEL_WEEKLY)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(openApp(context, OPEN_REVIEW))
            .setCategory(NotificationCompat.CATEGORY_RECOMMENDATION)
            .build()
        post(context, ID_WEEKLY, notification)
    }

    /** Le rappel d'une habitude à son heure, avec un bouton « Fait » si elle se coche d'un geste. */
    fun showHabit(context: Context, message: ReminderMessage) {
        if (!canPost(context)) return
        val item = message.items.firstOrNull() ?: return
        ensureHabitChannel(context)
        val id = itemId(item.type, item.id)
        val builder = base(context, message.title, message.text, CHANNEL_HABITS)
        if (item.canComplete) {
            builder.addAction(0, tr("Fait", "Done"), ReminderActionReceiver.intent(context, item.type, item.id, id))
        }
        post(context, id, builder.build())
    }

    /** Le programme de la journée, un seul message. */
    fun showMorning(context: Context, message: ReminderMessage) {
        if (!canPost(context)) return
        ensureChannel(context)
        clearReminders(context)
        val notification = base(context, message.title, message.text)
            .setStyle(inbox(message))
            .build()
        post(context, ID_MORNING, notification)
    }

    /**
     * Ce qui reste le soir : un résumé, puis une notification par chose à faire
     * avec un bouton « Fait ». Seul le résumé fait du bruit.
     */
    fun showEvening(context: Context, message: ReminderMessage) {
        if (!canPost(context)) return
        ensureChannel(context)
        clearReminders(context)
        val summary = base(context, message.title, message.text)
            .setStyle(inbox(message))
            .setGroup(GROUP_EVENING)
            .setGroupSummary(true)
            .setGroupAlertBehavior(NotificationCompat.GROUP_ALERT_SUMMARY)
            .build()
        for (item in message.items) {
            val id = itemId(item.type, item.id)
            val builder = base(context, item.title, item.detail ?: tr("À faire aujourd'hui", "To do today"))
                .setGroup(GROUP_EVENING)
                .setGroupAlertBehavior(NotificationCompat.GROUP_ALERT_SUMMARY)
            if (item.canComplete) {
                builder.addAction(0, tr("Fait", "Done"), ReminderActionReceiver.intent(context, item.type, item.id, id))
            }
            post(context, id, builder.build())
        }
        post(context, ID_EVENING, summary)
    }

    /** Remplace la notification d'une chose validée par un bravo qui s'efface tout seul. */
    fun showDone(context: Context, notificationId: Int, text: String) {
        if (!canPost(context)) return
        val notification = base(context, tr("Bravo !", "Well done!"), text)
            .setGroup(GROUP_EVENING)
            .setSilent(true)
            .setTimeoutAfter(4_000)
            .build()
        post(context, notificationId, notification)
    }

    fun cancel(context: Context, notificationId: Int) = NotificationManagerCompat.from(context).cancel(notificationId)

    private fun base(context: Context, title: String, text: String, channel: String = CHANNEL) =
        NotificationCompat.Builder(context, channel)
            .setSmallIcon(R.drawable.ic_notification)
            .setColor(0xFF2E7D5B.toInt())
            .setContentTitle(title)
            .setContentText(text)
            .setContentIntent(openApp(context))
            .setAutoCancel(true)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setVisibility(lockScreenVisibility(hideOnLockScreen(context)))
            .setPublicVersion(publicVersion(context, channel))

    /**
     * Sur l'écran verrouillé (protégé par un code) : rien du tout si le réglage est actif,
     * sinon un message neutre quand Android masque le contenu sensible. Les titres des tâches
     * et des habitudes n'apparaissent qu'une fois le téléphone déverrouillé.
     */
    fun lockScreenVisibility(hide: Boolean): Int =
        if (hide) NotificationCompat.VISIBILITY_SECRET else NotificationCompat.VISIBILITY_PRIVATE

    private fun hideOnLockScreen(context: Context): Boolean {
        val settings = (context.applicationContext as? SentierApplication)?.settings ?: return true
        return runCatching { runBlocking { settings.currentReminders().hideOnLockScreen } }.getOrDefault(true)
    }

    /** Version sans détail, montrée à la place de la notification quand le contenu doit rester caché. */
    private fun publicVersion(context: Context, channel: String): android.app.Notification =
        NotificationCompat.Builder(context, channel)
            .setSmallIcon(R.drawable.ic_notification)
            .setColor(0xFF2E7D5B.toInt())
            .setContentTitle("Défi du Jour")
            .setContentText(tr("Un rappel t'attend. Déverrouille ton téléphone pour le voir.", "A reminder is waiting. Unlock your phone to see it."))
            .build()

    private fun inbox(message: ReminderMessage): NotificationCompat.InboxStyle {
        val style = NotificationCompat.InboxStyle().setSummaryText(message.text)
        for (item in message.items) style.addLine(item.detail?.let { "${item.title} · $it" } ?: item.title)
        return style
    }

    private fun openApp(context: Context, open: String? = null): PendingIntent = PendingIntent.getActivity(
        context, when (open) { null -> 0; OPEN_BACKUP -> 2; else -> 1 },
        Intent(context, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            .apply { if (open != null) putExtra(EXTRA_OPEN, open) },
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )

    @SuppressLint("MissingPermission") // vérifié par canPost()
    private fun post(context: Context, id: Int, notification: android.app.Notification) {
        runCatching { NotificationManagerCompat.from(context).notify(id, notification) }
    }
}
