/*
 * Sentier — appli de motivation personnelle.
 * Copyright (C) 2026 Les auteurs de Sentier
 * Licence GPL-3.0 ou ultérieure, voir le fichier LICENSE.
 */
package app.sentier.ui.reminders

import app.sentier.domain.tr
import android.Manifest
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import app.sentier.notify.Notifier
import app.sentier.notify.ReminderContent
import app.sentier.notify.ReminderKind

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RemindersScreen(onBack: () -> Unit, onOpenPenalties: () -> Unit = {}, vm: RemindersViewModel = viewModel(factory = RemindersViewModel.Factory)) {
    val context = LocalContext.current
    val settings by vm.settings.collectAsStateWithLifecycle()
    val preview by vm.preview.collectAsStateWithLifecycle()
    var canPost by remember { mutableStateOf(Notifier.canPost(context)) }
    var picking by remember { mutableStateOf<ReminderKind?>(null) }
    var pickingWeekly by remember { mutableStateOf(false) }

    LifecycleResumeEffect(Unit) {
        canPost = Notifier.canPost(context)
        onPauseOrDispose { }
    }

    fun openSystemSettings() {
        context.startActivity(
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }

    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        canPost = Notifier.canPost(context)
        if (!granted) vm.showHint(tr("Sans autorisation, Android bloque les rappels. Tu peux l'accorder dans les réglages.", "Without permission, Android blocks reminders. You can grant it in the settings."))
    }

    fun askIfNeeded() {
        if (Build.VERSION.SDK_INT >= 33 && !canPost) permission.launch(Manifest.permission.POST_NOTIFICATIONS)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(tr("Rappels", "Reminders")) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, tr("Retour", "Back")) } },
            )
        },
    ) { padding ->
        Column(
            Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                tr("Un petit signe le matin pour lancer la journée, un autre le soir pour ne rien oublier. ", "A little nudge in the morning to start the day, another in the evening so nothing is forgotten. ") +
                    tr("Les rappels sont calculés sur ton téléphone, rien n'est envoyé ailleurs.", "Reminders are computed on your phone, nothing is sent anywhere."),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
            )

            ReliabilityCard(canPost)

            ReminderCard(
                title = tr("Le matin", "Morning"),
                description = tr("Le programme de la journée : tâches et habitudes à faire.", "The plan for the day: tasks and habits to do."),
                on = settings.morningOn,
                minute = settings.morningMinute,
                onToggle = { on -> vm.update(settings.copy(morningOn = on)); if (on) askIfNeeded() },
                onPickTime = { picking = ReminderKind.MORNING },
            )
            ReminderCard(
                title = tr("Le soir", "Evening"),
                description = tr("Ce qui reste à faire, avec un bouton « Fait » pour valider sans ouvrir l'appli. ", "What is left to do, with a “Done” button to tick it off without opening the app. ") +
                    tr("Si tout est fait, Défi du Jour ne dit rien.", "If everything is done, Défi du Jour stays quiet."),
                on = settings.eveningOn,
                minute = settings.eveningMinute,
                onToggle = { on -> vm.update(settings.copy(eveningOn = on)); if (on) askIfNeeded() },
                onPickTime = { picking = ReminderKind.EVENING },
            )

            ReminderCard(
                title = tr("Tâches en retard", "Overdue tasks"),
                description = tr("Chaque jour, la liste de ce qui a dépassé sa date, avec un bouton pour tout replanifier à aujourd'hui. ", "Every day, the list of what is past its date, with a button to move everything to today. ") +
                    tr("S'il n'y a aucun retard, Défi du Jour ne dit rien.", "If nothing is overdue, Défi du Jour stays quiet."),
                on = settings.overdueOn,
                minute = settings.overdueMinute,
                onToggle = { on -> vm.update(settings.copy(overdueOn = on)); if (on) askIfNeeded() },
                onPickTime = { picking = ReminderKind.OVERDUE },
            )

            ReminderCard(
                title = tr("Alerte du soir", "Evening alert"),
                description = tr(
                    "Si tu as fait moins de ${settings.alertGoal} tâches à cette heure, une alerte te dit combien il en reste. Silencieuse si l'objectif est atteint, un jour de repos ou en pause.",
                    "If you have done fewer than ${settings.alertGoal} tasks by then, an alert tells you how many are left. Quiet once the goal is reached, on a rest day or in pause mode.",
                ),
                on = settings.alertOn,
                minute = settings.alertMinute,
                onToggle = { on -> vm.update(settings.copy(alertOn = on)); if (on) askIfNeeded() },
                onPickTime = { picking = ReminderKind.ALERT },
            ) {
                Row(Modifier.padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(tr("Objectif", "Goal"), style = MaterialTheme.typography.bodyMedium)
                    for (n in listOf(3, 4, 5, 6, 8)) {
                        FilterChip(selected = settings.alertGoal == n, onClick = { vm.update(settings.copy(alertGoal = n)) }, label = { Text("$n") })
                    }
                }
            }

            Card(
                onClick = onOpenPenalties,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(tr("Pénalités", "Penalties"), style = MaterialTheme.typography.titleMedium)
                    Text(
                        tr("Perdre un peu d'XP et d'or sous le minimum de tâches (facultatif, réglable).", "Lose a little XP and gold under the minimum number of tasks (optional, adjustable)."),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
            }

            ReminderCard(
                title = tr("Le bilan du dimanche", "Sunday review"),
                description = tr("Le résumé de ta semaine : tes moments forts et un objectif pour la suivante.", "A summary of your week: your highlights and a goal for the next one."),
                on = settings.weeklyOn,
                minute = settings.weeklyMinute,
                onToggle = { on -> vm.update(settings.copy(weeklyOn = on)); if (on) askIfNeeded() },
                onPickTime = { pickingWeekly = true },
                timeLabel = tr("Le dimanche à", "On Sunday at"),
            )

            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
                Column(Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            tr("Cacher sur l'écran verrouillé", "Hide on the lock screen"),
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.weight(1f),
                        )
                        Switch(
                            checked = settings.hideOnLockScreen,
                            onCheckedChange = { vm.update(settings.copy(hideOnLockScreen = it)) },
                            modifier = Modifier.semantics { contentDescription = tr("Cacher les rappels sur l'écran verrouillé", "Hide reminders on the lock screen") },
                        )
                    }
                    Text(
                        tr(
                            "Tes tâches et habitudes n'apparaissent qu'une fois le téléphone déverrouillé : personne ne les lit par-dessus ton épaule.",
                            "Your tasks and habits only show once the phone is unlocked: nobody reads them over your shoulder.",
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
            }

            if (settings.anyOn && !canPost) {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                    Column(Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.NotificationsOff, contentDescription = null, modifier = Modifier.size(20.dp))
                            Text(
                                tr("Les notifications de Défi du Jour sont bloquées", "Défi du Jour's notifications are blocked"),
                                style = MaterialTheme.typography.titleSmall,
                                modifier = Modifier.padding(start = 8.dp),
                            )
                        }
                        Button(
                            onClick = { if (Build.VERSION.SDK_INT >= 33) askIfNeeded() else openSystemSettings() },
                            modifier = Modifier.padding(top = 8.dp),
                        ) { Text(tr("Autoriser", "Allow")) }
                        TextButton(onClick = ::openSystemSettings) { Text(tr("Ouvrir les réglages d'Android", "Open Android settings")) }
                    }
                }
            }

            OutlinedButton(
                onClick = { vm.sendPreview(); askIfNeeded() },
                modifier = Modifier.fillMaxWidth(),
            ) { Text(tr("M'envoyer le rappel du soir maintenant", "Send me the evening reminder now")) }
            preview?.let {
                Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }

    if (pickingWeekly) {
        TimeDialog(
            initial = settings.weeklyMinute,
            onDismiss = { pickingWeekly = false },
            onConfirm = { m ->
                vm.update(settings.copy(weeklyMinute = m, weeklyOn = true))
                askIfNeeded()
                pickingWeekly = false
            },
        )
    }

    picking?.let { kind ->
        val minute = when (kind) {
            ReminderKind.MORNING -> settings.morningMinute
            ReminderKind.EVENING -> settings.eveningMinute
            ReminderKind.OVERDUE -> settings.overdueMinute
            ReminderKind.ALERT -> settings.alertMinute
        }
        TimeDialog(
            initial = minute,
            onDismiss = { picking = null },
            onConfirm = { m ->
                vm.update(
                    when (kind) {
                        ReminderKind.MORNING -> settings.copy(morningMinute = m, morningOn = true)
                        ReminderKind.EVENING -> settings.copy(eveningMinute = m, eveningOn = true)
                        ReminderKind.OVERDUE -> settings.copy(overdueMinute = m, overdueOn = true)
                        ReminderKind.ALERT -> settings.copy(alertMinute = m, alertOn = true)
                    }
                )
                askIfNeeded()
                picking = null
            },
        )
    }
}

@Composable
private fun ReminderCard(
    title: String,
    description: String,
    on: Boolean,
    minute: Int,
    onToggle: (Boolean) -> Unit,
    onPickTime: () -> Unit,
    timeLabel: String = tr("À", "At"),
    extra: @Composable () -> Unit = {},
) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                Switch(
                    checked = on,
                    onCheckedChange = onToggle,
                    modifier = Modifier.semantics { contentDescription = tr("Rappel : ${title.lowercase()}", "Reminder: ${title.lowercase()}") },
                )
            }
            Text(
                description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp),
            )
            Row(
                Modifier.padding(top = 8.dp).clickable(onClick = onPickTime).padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Filled.Schedule, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(
                    "$timeLabel ${ReminderContent.formatMinute(minute)}",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(start = 8.dp),
                )
            }
            extra()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TimeDialog(initial: Int, onDismiss: () -> Unit, onConfirm: (Int) -> Unit) {
    val state = rememberTimePickerState(initialHour = initial / 60, initialMinute = initial % 60, is24Hour = true)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr("Heure du rappel", "Reminder time")) },
        text = { TimePicker(state = state) },
        confirmButton = { TextButton(onClick = { onConfirm(state.hour * 60 + state.minute) }) { Text("OK") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(tr("Annuler", "Cancel")) } },
    )
}

