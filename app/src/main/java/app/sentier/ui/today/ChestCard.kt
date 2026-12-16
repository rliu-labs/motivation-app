/*
 * Sentier — appli de motivation personnelle.
 * Copyright (C) 2026 Les auteurs de Sentier
 * Licence GPL-3.0 ou ultérieure, voir le fichier LICENSE.
 */
package app.sentier.ui.today

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.sentier.domain.ChestState
import app.sentier.domain.tr

/** Le coffre surprise du jour : se débloque après quelques actions, s'ouvre d'un appui. */
@Composable
fun ChestCard(chest: ChestState, onOpen: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (chest.ready) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.surfaceVariant,
        ),
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(if (chest.opened) "📭" else "🎁", style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(tr("Coffre surprise", "Surprise chest"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                when {
                    chest.opened -> Text(tr("Ouvert aujourd'hui. À demain pour le suivant !", "Opened today. See you tomorrow for the next one!"), style = MaterialTheme.typography.bodyMedium)
                    chest.ready -> Text(tr("Il est prêt, ouvre-le !", "It's ready, open it!"), style = MaterialTheme.typography.bodyMedium)
                    else -> {
                        Text(
                            tr("Encore ${chest.needed - chest.done} tâche(s) ou habitude(s) pour le débloquer.", "${chest.needed - chest.done} more task(s) or habit(s) to unlock it."),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        LinearProgressIndicator(progress = { chest.done.toFloat() / chest.needed }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp))
                    }
                }
            }
            if (chest.ready) {
                Spacer(Modifier.width(12.dp))
                Button(onClick = onOpen) { Text(tr("Ouvrir", "Open")) }
            }
        }
    }
}
