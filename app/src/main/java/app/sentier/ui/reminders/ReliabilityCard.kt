/*
 * Sentier — appli de motivation personnelle.
 * Copyright (C) 2026 Les auteurs de Sentier
 * Licence GPL-3.0 ou ultérieure, voir le fichier LICENSE.
 */
package app.sentier.ui.reminders

import android.content.Context
import android.content.Intent
import android.os.PowerManager
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import app.sentier.domain.tr
import app.sentier.notify.ReminderTest

private fun batteryRestricted(context: Context): Boolean =
    context.getSystemService(PowerManager::class.java)?.isIgnoringBatteryOptimizations(context.packageName) == false

/** Vérifier que les rappels arrivent, et aider à régler l'économie de batterie (aucune permission demandée). */
@Composable
fun ReliabilityCard(canPost: Boolean) {
    val context = LocalContext.current
    var restricted by remember { mutableStateOf(batteryRestricted(context)) }
    var waiting by remember { mutableStateOf(false) }
    LifecycleResumeEffect(Unit) {
        restricted = batteryRestricted(context)
        onPauseOrDispose { }
    }
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(tr("Mes rappels n'arrivent pas ?", "Reminders not showing up?"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            OutlinedButton(onClick = { ReminderTest.now(context) }, enabled = canPost) { Text(tr("Tester maintenant", "Test now")) }
            OutlinedButton(onClick = { ReminderTest.inOneMinute(context); waiting = true }, enabled = canPost) {
                Text(tr("Tester dans 1 minute", "Test in 1 minute"))
            }
            if (waiting) {
                Text(
                    tr("Ferme l'appli et attends : la notification doit arriver d'ici une à deux minutes.", "Close the app and wait: the notification should arrive within a minute or two."),
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            if (restricted) {
                Text(
                    tr(
                        "Android économise la batterie sur Défi du Jour et peut retarder les rappels. Dans la liste, choisis Défi du Jour puis « Sans restriction ».",
                        "Android is saving battery on Défi du Jour and may delay reminders. In the list, pick Défi du Jour, then “Unrestricted”.",
                    ),
                    style = MaterialTheme.typography.bodySmall,
                )
                OutlinedButton(onClick = {
                    runCatching {
                        context.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    }
                }) { Text(tr("Ouvrir les réglages de batterie", "Open battery settings")) }
            }
        }
    }
}
