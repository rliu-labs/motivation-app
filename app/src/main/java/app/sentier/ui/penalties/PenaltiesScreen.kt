/*
 * Sentier — appli de motivation personnelle.
 * Copyright (C) 2026 Les auteurs de Sentier
 * Licence GPL-3.0 ou ultérieure, voir le fichier LICENSE.
 */
package app.sentier.ui.penalties

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import app.sentier.domain.Lang
import app.sentier.domain.PenaltySettings
import app.sentier.domain.tr
import java.time.DayOfWeek
import java.time.format.TextStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PenaltiesScreen(onBack: () -> Unit, vm: PenaltiesViewModel = viewModel(factory = PenaltiesViewModel.Factory)) {
    val s by vm.settings.collectAsStateWithLifecycle()
    val cardColors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(tr("Pénalités", "Penalties")) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, tr("Retour", "Back")) } },
            )
        },
    ) { padding ->
        Column(
            Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                tr(
                    "Un petit coup de pouce pour tenir le rythme : si tu fais moins de tâches que le minimum, tu perds un peu d'XP et d'or. " +
                        "C'est facultatif, et tu ne perds jamais de niveau ni d'or que tu n'as pas.",
                    "A little nudge to keep the pace: if you do fewer tasks than the minimum, you lose a little XP and gold. " +
                        "It is optional, and you never lose a level or gold you do not have.",
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
            )

            Card(colors = cardColors) {
                Column(Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(tr("Activer les pénalités", "Turn penalties on"), style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                        Switch(
                            checked = s.on,
                            onCheckedChange = { vm.update(s.copy(on = it)) },
                            modifier = Modifier.semantics { contentDescription = tr("Activer les pénalités", "Turn penalties on") },
                        )
                    }
                    Text(
                        if (s.on) tr("Actives : examinées chaque matin pour la veille.", "On: checked each morning for the day before.")
                        else tr("Éteintes : rien n'est jamais retiré. Allumées, elles ne valent qu'à partir d'aujourd'hui.", "Off: nothing is ever taken away. Once on, they only count from today."),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
            }

            Card(colors = cardColors) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(tr("Minimum de tâches par jour", "Minimum tasks per day"), style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        for (n in listOf(3, 5)) {
                            FilterChip(selected = s.minTasks == n, onClick = { vm.update(s.copy(minTasks = n)) }, label = { Text("$n") }, enabled = s.on)
                        }
                    }
                    Text(
                        tr(
                            "Si tu avais moins de tâches de prévues ce jour-là, c'est ce nombre-là qui compte : on ne te punit pas de n'avoir rien planifié.",
                            "If you had fewer tasks planned that day, that number is what counts: you are not punished for planning nothing.",
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Card(colors = cardColors) {
                Column(Modifier.padding(16.dp)) {
                    Text(tr("Ce que coûte une tâche manquante", "Cost of each missing task"), style = MaterialTheme.typography.titleMedium)
                    SliderRow(tr("XP perdue", "XP lost"), s.xpPerMissing, PenaltySettings.XP_RANGE, s.on) { vm.update(s.copy(xpPerMissing = it)) }
                    SliderRow(tr("Or perdu", "Gold lost"), s.goldPerMissing, PenaltySettings.GOLD_RANGE, s.on) { vm.update(s.copy(goldPerMissing = it)) }
                    Text(tr("Plafond par jour", "Daily cap"), style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))
                    SliderRow(tr("XP au plus", "XP at most"), s.maxXp, 0..60, s.on, step = 5) { vm.update(s.copy(maxXp = it)) }
                    SliderRow(tr("Or au plus", "Gold at most"), s.maxGold, 0..15, s.on) { vm.update(s.copy(maxGold = it)) }
                    Text(
                        tr("Exemple : 0 tâche sur ${s.minTasks} = ", "Example: 0 tasks out of ${s.minTasks} = ") +
                            example(s),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
            }

            Card(colors = cardColors) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(tr("Jours de repos", "Rest days"), style = MaterialTheme.typography.titleMedium)
                    Text(
                        tr("Ces jours-là, ni pénalité ni alerte du soir.", "On these days, no penalty and no evening alert."),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        for (d in DayOfWeek.entries) {
                            val on = d.value in s.restDays
                            FilterChip(
                                selected = on,
                                onClick = { vm.update(s.copy(restDays = if (on) s.restDays - d.value else s.restDays + d.value)) },
                                label = { Text(d.getDisplayName(TextStyle.NARROW, Lang.locale)) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(tr("Mode pause", "Pause mode"), style = MaterialTheme.typography.titleMedium)
                            Text(
                                tr("Vacances, maladie : plus de pénalité ni d'alerte jusqu'à ce que tu le désactives.", "Holiday, illness: no penalty or alert until you turn it off."),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Switch(
                            checked = s.paused,
                            onCheckedChange = { vm.update(s.copy(paused = it)) },
                            modifier = Modifier.semantics { contentDescription = tr("Mode pause", "Pause mode") },
                        )
                    }
                }
            }

            Text(
                tr(
                    "Un jour sauvé par un jour de repos de la série ou par un gel est pardonné : pas de double peine. " +
                        "Les habitudes et les pas ne comptent pas dans le minimum, seulement les tâches.",
                    "A day saved by a streak rest day or a freeze is forgiven: no double penalty. " +
                        "Habits and steps do not count toward the minimum, only tasks.",
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
            )
        }
    }
}

/** Texte du pire cas : aucune tâche faite. */
private fun example(s: PenaltySettings): String {
    val loss = app.sentier.domain.Penalties.loss(s, done = 0, planned = s.minTasks)
    return app.sentier.notify.ReminderContent.lossText(loss.xp, loss.gold).ifEmpty { tr("rien", "nothing") }
}

@Composable
private fun SliderRow(label: String, value: Int, range: IntRange, enabled: Boolean, step: Int = 1, onChange: (Int) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(0.45f))
        Slider(
            value = value.toFloat(),
            onValueChange = { onChange(((it / step).toInt() * step).coerceIn(range)) },
            valueRange = range.first.toFloat()..range.last.toFloat(),
            steps = ((range.last - range.first) / step - 1).coerceAtLeast(0),
            enabled = enabled,
            modifier = Modifier.weight(1f).semantics { contentDescription = label },
        )
        Text("$value", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(start = 8.dp))
    }
}
