/*
 * Sentier — appli de motivation personnelle.
 * Copyright (C) 2026 Les auteurs de Sentier
 * Licence GPL-3.0 ou ultérieure, voir le fichier LICENSE.
 */
package app.sentier.ui.focus

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import app.sentier.domain.tr
import kotlinx.coroutines.delay

private val DURATIONS = listOf(15, 25, 45)

@OptIn(ExperimentalMaterial3Api::class, androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
fun FocusScreen(onBack: () -> Unit, vm: FocusViewModel = viewModel(factory = FocusViewModel.Factory)) {
    val session by vm.session.collectAsStateWithLifecycle()
    val tasks by vm.tasks.collectAsStateWithLifecycle()
    val result by vm.result.collectAsStateWithLifecycle()
    var minutes by remember { mutableStateOf(25) }
    var task by remember { mutableStateOf("") }
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }

    // Le temps avance chaque seconde tant qu'une séance est en cours.
    LaunchedEffect(session) {
        while (session != null) {
            now = System.currentTimeMillis()
            if (now >= session!!.endMs) { vm.checkDone(); break }
            delay(1_000)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(tr("Concentration", "Focus")) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, tr("Retour", "Back")) } },
            )
        },
    ) { padding ->
        Column(
            Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            result?.let { r ->
                Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                    Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🎉 " + tr("Séance terminée !", "Session complete!"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(
                            tr("${r.minutes} minutes de concentration.", "${r.minutes} focused minutes.") +
                                (r.gain?.let { tr(" +${it.xp} XP, +${it.gold} or", " +${it.xp} XP, +${it.gold} gold") } ?: ""),
                            style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center,
                        )
                    }
                }
            }
            val s = session
            if (s == null) {
                Text(tr("Combien de temps ?", "How long?"), style = MaterialTheme.typography.titleMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DURATIONS.forEach { d ->
                        FilterChip(selected = minutes == d, onClick = { minutes = d }, label = { Text("$d min") })
                    }
                }
                if (tasks.isNotEmpty()) {
                    Text(tr("Sur quelle tâche ? (facultatif)", "On which task? (optional)"), style = MaterialTheme.typography.titleMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        tasks.take(8).forEach { t ->
                            FilterChip(selected = task == t, onClick = { task = if (task == t) "" else t }, label = { Text(t, maxLines = 1) })
                        }
                    }
                }
                Spacer(Modifier.size(8.dp))
                Button(onClick = { vm.start(minutes, task) }, modifier = Modifier.fillMaxWidth()) {
                    Text(tr("Commencer ($minutes min)", "Start ($minutes min)"))
                }
                Text(
                    tr(
                        "Une séance menée jusqu'au bout rapporte de l'XP et de l'or. Tu peux fermer l'appli : une notification t'avertit à la fin.",
                        "A session seen through earns XP and gold. You can close the app: a notification tells you when it is over.",
                    ),
                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center,
                )
            } else {
                val left = (s.endMs - now).coerceAtLeast(0)
                val total = s.minutes * 60_000L
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(top = 16.dp)) {
                    CircularProgressIndicator(progress = { 1f - left.toFloat() / total }, modifier = Modifier.size(240.dp), strokeWidth = 12.dp)
                    val secs = (left + 999) / 1000
                    Text("%02d:%02d".format(secs / 60, secs % 60), fontSize = 52.sp, fontWeight = FontWeight.Bold)
                }
                if (s.task.isNotBlank()) Text(s.task, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
                Text(tr("Reste concentré, tu y es presque.", "Stay focused, you're getting there."), style = MaterialTheme.typography.bodyMedium)
                OutlinedButton(onClick = { vm.cancel() }) { Text(tr("Abandonner", "Give up")) }
            }
        }
    }
}
