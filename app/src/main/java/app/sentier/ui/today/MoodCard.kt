/*
 * Sentier — appli de motivation personnelle.
 * Copyright (C) 2026 Les auteurs de Sentier
 * Licence GPL-3.0 ou ultérieure, voir le fichier LICENSE.
 */
package app.sentier.ui.today

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import app.sentier.domain.Moods
import app.sentier.domain.tr

/** « Comment s'est passée ta journée ? » : cinq emojis, un seul choix par jour, modifiable. */
@Composable
fun MoodCard(modifier: Modifier = Modifier, vm: MoodViewModel = viewModel(factory = MoodViewModel.Factory)) {
    val level by vm.level.collectAsStateWithLifecycle()
    MoodCardContent(level, vm::choose, modifier)
}

@Composable
fun MoodCardContent(level: Int?, onChoose: (Int) -> Unit, modifier: Modifier = Modifier) {
    Card(
        modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(tr("Humeur du jour", "Mood of the day"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text(
                level?.let { tr("Ce soir : ${Moods.label(it).lowercase()}. Touche pour changer.", "Tonight: ${Moods.label(it).lowercase()}. Tap to change.") }
                    ?: tr("Comment s'est passée ta journée ?", "How was your day?"),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                for (l in Moods.MIN..Moods.MAX) {
                    val chosen = level == l
                    val desc = Moods.label(l)
                    Box(
                        Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(if (chosen) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface)
                            .clickable(role = Role.RadioButton) { onChoose(l) }
                            .semantics { contentDescription = desc; selected = chosen },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(Moods.emoji(l), fontSize = if (chosen) 30.sp else 26.sp)
                    }
                }
            }
        }
    }
}
