/*
 * Sentier — appli de motivation personnelle.
 * Copyright (C) 2026 Les auteurs de Sentier
 * Licence GPL-3.0 ou ultérieure, voir le fichier LICENSE.
 */
package app.sentier.ui.routine

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import app.sentier.domain.GameRules
import app.sentier.domain.RoutineKind
import app.sentier.domain.tr
import app.sentier.ui.common.rememberTick

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoutineScreen(kind: RoutineKind, onBack: () -> Unit, vm: RoutineViewModel = viewModel(key = "routine-$kind", factory = RoutineViewModel.factory(kind))) {
    val state by vm.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    var editing by remember { mutableStateOf(false) }
    val tick = rememberTick()

    LaunchedEffect(vm) {
        vm.bonus.collect { g ->
            snackbar.showSnackbar(tr("Routine terminée ! +${g.xp} XP, +${g.gold} or", "Routine complete! +${g.xp} XP, +${g.gold} gold"))
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("${kind.emoji} ${kind.title}") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, tr("Retour", "Back")) } },
                actions = { TextButton(onClick = { editing = true }) { Text(tr("Modifier", "Edit")) } },
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (state.items.isEmpty()) {
                Text(
                    tr(
                        "Une routine enchaîne quelques habitudes d'une traite. Choisis celles de ta ${if (kind == RoutineKind.MORNING) "matinée" else "soirée"} : les finir toutes rapporte +${GameRules.ROUTINE_BONUS_XP} XP.",
                        "A routine chains a few habits in one go. Pick those for your ${if (kind == RoutineKind.MORNING) "morning" else "evening"}: finishing them all earns +${GameRules.ROUTINE_BONUS_XP} XP.",
                    ),
                    style = MaterialTheme.typography.bodyLarge,
                )
                Button(onClick = { editing = true }) { Text(tr("Choisir mes habitudes", "Choose my habits")) }
            } else {
                Text("${state.done} / ${state.items.size}", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                LinearProgressIndicator(progress = { state.done.toFloat() / state.items.size }, modifier = Modifier.fillMaxWidth())
                // La prochaine étape est mise en avant : on avance d'une habitude à la fois.
                val next = state.items.firstOrNull { !it.isDoneOn(state.today) }
                state.items.forEach { h ->
                    val done = h.isDoneOn(state.today)
                    val color = Color(h.habit.color)
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable { if (!done) tick(); vm.toggle(h.habit) },
                        colors = CardDefaults.cardColors(
                            containerColor = if (h === next) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        ),
                    ) {
                        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier.size(36.dp).clip(CircleShape).background(if (done) color else Color.Transparent)
                                    .border(2.dp, if (done) color else MaterialTheme.colorScheme.outline, CircleShape),
                                contentAlignment = Alignment.Center,
                            ) { if (done) Icon(Icons.Filled.Check, null, tint = Color.White) }
                            Spacer(Modifier.width(16.dp))
                            Text(h.habit.name, style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }
                if (state.complete) {
                    Text("🎉 " + tr("Routine terminée, bravo !", "Routine complete, well done!"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (editing) {
        var chosen by remember { mutableStateOf(state.items.map { it.habit.id }) }
        AlertDialog(
            onDismissRequest = { editing = false },
            title = { Text(kind.title) },
            text = {
                if (state.choices.isEmpty()) {
                    Text(tr("Crée d'abord des habitudes (oui/non) dans l'onglet Habitudes.", "First create some yes/no habits in the Habits tab."))
                } else {
                    LazyColumn(Modifier.heightIn(max = 360.dp)) {
                        items(state.choices, key = { it.id }) { h ->
                            val on = h.id in chosen
                            Row(
                                Modifier.fillMaxWidth().clickable { chosen = if (on) chosen - h.id else chosen + h.id },
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Checkbox(checked = on, onCheckedChange = null)
                                Spacer(Modifier.width(8.dp))
                                Text(h.name, style = MaterialTheme.typography.bodyLarge)
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { vm.save(chosen); editing = false }) { Text(tr("Enregistrer", "Save")) } },
            dismissButton = { TextButton(onClick = { editing = false }) { Text(tr("Annuler", "Cancel")) } },
        )
    }
}
