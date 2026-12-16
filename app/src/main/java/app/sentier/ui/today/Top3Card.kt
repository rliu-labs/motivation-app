/*
 * Sentier — appli de motivation personnelle.
 * Copyright (C) 2026 Les auteurs de Sentier
 * Licence GPL-3.0 ou ultérieure, voir le fichier LICENSE.
 */
package app.sentier.ui.today

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import app.sentier.data.TaskWithCounts
import app.sentier.domain.GameRules
import app.sentier.domain.tr

/**
 * « Top 3 du jour » : on choisit les trois tâches qui comptent vraiment, et on gagne un bonus
 * en les finissant toutes les trois.
 */
@Composable
fun Top3Card(
    state: TodayState,
    onToggle: (TaskWithCounts, Boolean) -> Unit,
    onChoose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val top = state.top3
    Card(
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "⭐ " + tr("Mon Top 3", "My Top 3"),
                    style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                )
                if (top.isNotEmpty()) {
                    Text("${state.top3Done.size}/${top.size}", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.width(8.dp))
                }
                TextButton(onClick = onChoose) { Text(if (top.isEmpty()) tr("Choisir", "Choose") else tr("Modifier", "Edit")) }
            }
            if (top.isEmpty()) {
                Text(
                    tr(
                        "Choisis les 3 tâches qui comptent le plus aujourd'hui. Les finir toutes rapporte +${GameRules.TOP3_BONUS_XP} XP.",
                        "Pick the 3 tasks that matter most today. Finishing all of them earns +${GameRules.TOP3_BONUS_XP} XP.",
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                )
            } else {
                top.forEach { task ->
                    val done = task.id in state.top3Done
                    Row(
                        Modifier.fillMaxWidth().clickable { onToggle(task, done) },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Checkbox(
                            checked = done,
                            onCheckedChange = { onToggle(task, done) },
                            modifier = Modifier.semantics { contentDescription = if (done) tr("${task.title} : fait", "${task.title}: done") else tr("Valider ${task.title}", "Complete ${task.title}") },
                        )
                        Text(
                            task.title,
                            style = MaterialTheme.typography.bodyLarge,
                            textDecoration = if (done) TextDecoration.LineThrough else null,
                        )
                    }
                }
                if (top.size == 3 && state.top3Done.size == 3) {
                    Text(tr("Top 3 accompli, bravo ! 🎉", "Top 3 complete, well done! 🎉"), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

/** Choix des (jusqu'à trois) tâches du Top 3 parmi celles du jour. */
@Composable
fun Top3Dialog(
    candidates: List<TaskWithCounts>,
    selected: List<Long>,
    onDismiss: () -> Unit,
    onSave: (List<Long>) -> Unit,
) {
    var chosen by remember { mutableStateOf(selected) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr("Mon Top 3 du jour", "My Top 3 of the day")) },
        text = {
            if (candidates.isEmpty()) {
                Text(tr("Ajoute d'abord quelques tâches pour aujourd'hui.", "Add a few tasks for today first."))
            } else {
                LazyColumn(Modifier.heightIn(max = 360.dp)) {
                    items(candidates, key = { it.id }) { task ->
                        val on = task.id in chosen
                        Row(
                            Modifier.fillMaxWidth().clickable {
                                chosen = if (on) chosen - task.id else if (chosen.size < 3) chosen + task.id else chosen
                            },
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Checkbox(checked = on, onCheckedChange = null, enabled = on || chosen.size < 3)
                            Spacer(Modifier.width(8.dp))
                            Text(task.title, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = { onSave(chosen) }) { Text(tr("Valider (${chosen.size}/3)", "Save (${chosen.size}/3)")) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(tr("Annuler", "Cancel")) } },
    )
}
