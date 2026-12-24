/*
 * Sentier — appli de motivation personnelle.
 * Copyright (C) 2026 Les auteurs de Sentier
 * Licence GPL-3.0 ou ultérieure, voir le fichier LICENSE.
 */
package app.sentier.ui.today

import app.sentier.domain.tr
import app.sentier.domain.CompanionMood
import app.sentier.domain.CompanionStage
import app.sentier.domain.LowEnergy
import app.sentier.domain.TodayBlock
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.outlined.BatterySaver
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.compose.LifecycleResumeEffect
import app.sentier.data.Habit
import app.sentier.data.HabitWithStats
import app.sentier.ui.habits.HabitIcons
import androidx.compose.ui.text.style.TextOverflow
import app.sentier.ui.habits.HabitsViewModel
import app.sentier.ui.habits.NumericValueDialog
import app.sentier.ui.habits.StepsMiniCard
import app.sentier.ui.habits.StrengthRing
import app.sentier.ui.habits.formatValue
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import app.sentier.ui.common.rememberTick
import app.sentier.ui.common.QuickAddBar
import app.sentier.ui.progress.GameSummary
import app.sentier.ui.progress.ProgressViewModel
import app.sentier.ui.common.SectionHeader
import app.sentier.ui.common.OverdueBanner
import app.sentier.ui.edit.RecurrenceDialog
import app.sentier.domain.Recurrence
import app.sentier.ui.common.TaskRow
import app.sentier.ui.tasks.rememberReorderState
import app.sentier.ui.tasks.reorderableTasks
import app.sentier.ui.common.friendlyDate
import app.sentier.ui.common.longDate

@Composable
fun TodayScreen(
    snackbar: SnackbarHostState,
    onOpenTask: (Long) -> Unit,
    onOpenHabits: () -> Unit,
    onOpenProgress: () -> Unit,
    onOpenReminders: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenFocus: () -> Unit = {},
    onOpenRoutine: (app.sentier.domain.RoutineKind) -> Unit = {},
    modifier: Modifier = Modifier,
    onOpenNote: (Long) -> Unit = {},
    onOpenChest: (day: Long) -> Unit = {},
    vm: TodayViewModel = viewModel(factory = TodayViewModel.Factory),
    habitsVm: HabitsViewModel = viewModel(factory = HabitsViewModel.Factory),
    gameVm: ProgressViewModel = viewModel(factory = ProgressViewModel.Factory),
) {
    val game by gameVm.state.collectAsStateWithLifecycle()
    val accessory = gameVm.equipped.collectAsStateWithLifecycle().value.accessory.key
    val state by vm.state.collectAsStateWithLifecycle()
    val chest by vm.chest.collectAsStateWithLifecycle()
    val habits by habitsVm.state.collectAsStateWithLifecycle()
    var editingHabit by remember { mutableStateOf<Habit?>(null) }
    var quickRecurrence by remember { mutableStateOf<Recurrence?>(null) }
    var quickFromCompletion by remember { mutableStateOf(false) }
    var pickingRecurrence by remember { mutableStateOf(false) }
    var pickingTop3 by remember { mutableStateOf(false) }
    var showCompanion by remember { mutableStateOf(false) }
    val companionName by vm.companionName.collectAsStateWithLifecycle()
    val notes by habitsVm.notes.collectAsStateWithLifecycle()
    val lowEnergy by vm.lowEnergy.collectAsStateWithLifecycle()
    val hidden by vm.hiddenBlocks.collectAsStateWithLifecycle()
    fun shows(block: TodayBlock) = block.id !in hidden

    val listState = rememberLazyListState()
    val reorder = rememberReorderState(listState, vm::reorder)
    LaunchedEffect(state.todo) { reorder.sync(state.todo) }

    LifecycleResumeEffect(habitsVm) {
        habitsVm.refreshSteps()
        onPauseOrDispose { }
    }

    LaunchedEffect(vm) {
        vm.completions.collect { result ->
            val base = if (result.nextDue != null) {
                tr("Bravo ! Prochaine fois : ${friendlyDate(result.nextDue, state.today).lowercase()}", "Well done! Next time: ${friendlyDate(result.nextDue, state.today).lowercase()}")
            } else {
                tr("Bravo, « ${result.before.title} » est faite !", "Well done, “${result.before.title}” is done!")
            }
            val message = result.gain?.let { tr("$base +${it.xp} XP, +${it.gold} or", "$base +${it.xp} XP, +${it.gold} gold") } ?: base
            val action = snackbar.showSnackbar(message, actionLabel = tr("Annuler", "Undo"), duration = SnackbarDuration.Short)
            if (action == SnackbarResult.ActionPerformed) vm.undo(result)
        }
    }

    LaunchedEffect(vm) {
        vm.top3Bonus.collect { gain ->
            snackbar.showSnackbar(
                tr("Top 3 accompli ! +${gain.xp} XP, +${gain.gold} or", "Top 3 complete! +${gain.xp} XP, +${gain.gold} gold"),
                duration = SnackbarDuration.Short,
            )
        }
    }

    Column(modifier.fillMaxSize().imePadding()) {
        LazyColumn(Modifier.weight(1f), state = listState) {
            item {
                Box(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 8.dp)) {
                        Text(tr("Aujourd'hui", "Today"), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                        Text(longDate(state.today), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        GameSummary(game, onClick = onOpenProgress, modifier = Modifier.padding(top = 12.dp))
                    }
                    Row(Modifier.align(Alignment.TopEnd).padding(top = 20.dp, end = 8.dp)) {
                        IconButton(onClick = { vm.setLowEnergy(!lowEnergy) }) {
                            Icon(
                                Icons.Outlined.BatterySaver,
                                contentDescription = if (lowEnergy) tr("Quitter la petite énergie", "Leave low energy") else tr("Journée petite énergie", "Low-energy day"),
                                tint = if (lowEnergy) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        IconButton(onClick = onOpenSettings) {
                            Icon(Icons.Outlined.Settings, contentDescription = tr("Paramètres", "Settings"), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = onOpenReminders) {
                            Icon(Icons.Outlined.Notifications, contentDescription = tr("Rappels", "Reminders"), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
            item {
                ProgressCard(
                    done = state.done.size, total = state.total,
                    companion = {
                        CompanionView(CompanionStage.of(game.level.level), CompanionMood.of(state.done.size, state.total), companionName, 56.dp, Modifier.clickable { showCompanion = true }, accessory = accessory)
                    },
                )
            }
            if (lowEnergy) {
                item(key = "energie") {
                    Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            tr("Petite énergie : juste l'essentiel. Le reste attendra.", "Low energy: just the essentials. The rest can wait."),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f),
                        )
                        androidx.compose.material3.TextButton(onClick = { vm.setLowEnergy(false) }) { Text(tr("Tout voir", "Show all")) }
                    }
                }
            }
            if (!lowEnergy) {
                if (shows(TodayBlock.STEPS)) item { StepsMiniCard(habits.steps, onClick = onOpenHabits) }
                if (shows(TodayBlock.MOOD)) item { MoodCard() }
            }
            val todayHabits = habits.habits.filter { (it.habit.isScheduledOn(habits.today.toEpochDay()) && !it.isSkippedOn(habits.today.toEpochDay())) || it.isDoneOn(habits.today.toEpochDay()) }
            val shownHabits = if (lowEnergy) listOfNotNull(LowEnergy.habit(todayHabits) { it.isDoneOn(habits.today.toEpochDay()) }) else todayHabits
            if (shownHabits.isNotEmpty()) {
                item { SectionHeader(if (lowEnergy) tr("Une habitude", "One habit") else tr("Habitudes du jour", "Today's habits")) }
                items(shownHabits, key = { "h-${it.habit.id}" }) { h ->
                    TodayHabitRow(
                        h = h,
                        today = habits.today.toEpochDay(),
                        note = notes[h.habit.id],
                        onClick = { if (h.habit.isNumeric) editingHabit = h.habit else habitsVm.toggle(h.habit) },
                        onNote = { onOpenNote(h.habit.id) },
                    )
                }
            }

            if (!lowEnergy && shows(TodayBlock.TOP3)) item { Top3Card(state, onToggle = { t, done -> vm.toggle(t, done) }, onChoose = { pickingTop3 = true }) }
            if (!lowEnergy && state.late.isNotEmpty()) {
                item(key = "retard") {
                    OverdueBanner(count = state.late.size, actionLabel = tr("Tout à aujourd'hui", "Move all to today"), onAction = vm::moveLateToToday)
                }
            }
            if (lowEnergy) {
                val essentials = LowEnergy.tasks(state.todo, state.top3, state.top3.isNotEmpty())
                if (essentials.isNotEmpty()) {
                    item(key = "h-essentiel") { SectionHeader(tr("L'essentiel", "The essentials")) }
                    items(essentials, key = { "e-${it.id}" }) { task ->
                        TaskRow(
                            task = task, checked = false, list = task.listId?.let(state.lists::get), today = state.today,
                            onToggle = { vm.toggle(task, isDone = false) }, onClick = { onOpenTask(task.id) },
                            modifier = Modifier.animateItem(),
                        )
                    }
                }
            } else if (reorder.items.isNotEmpty()) {
                item(key = "h-todo") { SectionHeader(tr("À faire, dans ton ordre", "To do, in your order")) }
                // Même ordre que « Mon ordre » dans l'onglet Tâches : glisse la poignée pour changer les priorités.
                reorderableTasks(reorder) { task, m, handle ->
                    TaskRow(
                        task = task, checked = false, list = task.listId?.let(state.lists::get), today = state.today,
                        onToggle = { vm.toggle(task, isDone = false) }, onClick = { onOpenTask(task.id) },
                        modifier = m, trailing = handle,
                    )
                }
            }
            if (state.done.isNotEmpty()) {
                item { SectionHeader(tr("Fait aujourd'hui", "Done today")) }
                items(state.done, key = { "d-${it.id}" }) { task ->
                    TaskRow(
                        task = task, checked = true, list = task.listId?.let(state.lists::get), today = state.today,
                        onToggle = { vm.toggle(task, isDone = true) }, onClick = { onOpenTask(task.id) },
                        modifier = Modifier.animateItem(),
                    )
                }
            }
            if (shows(TodayBlock.CHEST)) item { ChestCard(chest, onOpen = { onOpenChest(state.today.toEpochDay()) }) }
            if (!lowEnergy && shows(TodayBlock.ROUTINES)) item {
                Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    app.sentier.domain.RoutineKind.entries.forEach { k ->
                        androidx.compose.material3.OutlinedButton(onClick = { onOpenRoutine(k) }, modifier = Modifier.weight(1f)) {
                            Text("${k.emoji} ${k.title}", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
            if (!lowEnergy && shows(TodayBlock.FOCUS)) item {
                androidx.compose.material3.OutlinedButton(
                    onClick = onOpenFocus,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                ) { Text("⏱ " + tr("Séance de concentration", "Focus session")) }
            }
            item { Spacer(Modifier.size(16.dp)) }
        }
        QuickAddBar(
            placeholder = tr("Ajouter une tâche pour aujourd'hui", "Add a task for today"),
            onAdd = { title ->
                vm.add(title, quickRecurrence, quickFromCompletion)
                quickRecurrence = null
                quickFromCompletion = false
            },
            onRepeatClick = { pickingRecurrence = true },
            repeatLabel = quickRecurrence?.describe(),
        )
    }

    if (showCompanion) {
        CompanionDialog(
            stage = CompanionStage.of(game.level.level),
            mood = CompanionMood.of(state.done.size, state.total),
            level = game.level.level,
            name = companionName,
            onRename = vm::renameCompanion,
            onDismiss = { showCompanion = false },
            accessory = accessory,
        )
    }

    if (pickingTop3) {
        Top3Dialog(
            candidates = (state.todo + state.top3.filter { it.id in state.top3Done }).distinctBy { it.id },
            selected = state.top3.map { it.id },
            onDismiss = { pickingTop3 = false },
            onSave = { vm.setTop3(it); pickingTop3 = false },
        )
    }

    if (pickingRecurrence) {
        RecurrenceDialog(
            initial = quickRecurrence,
            initialFromCompletion = quickFromCompletion,
            reference = state.today,
            onDismiss = { pickingRecurrence = false },
            onSave = { rec, from -> quickRecurrence = rec; quickFromCompletion = from; pickingRecurrence = false },
        )
    }

    editingHabit?.let { habit ->
        val current = habits.habits.firstOrNull { it.habit.id == habit.id }?.valueOn(habits.today.toEpochDay()) ?: 0.0
        NumericValueDialog(
            habit = habit, day = habits.today, today = habits.today, initial = current,
            onDismiss = { editingHabit = null },
            onSave = { v -> habitsVm.setValue(habit, habits.today, v); editingHabit = null },
        )
    }
}

/** Une habitude sur l'écran Aujourd'hui : un geste pour la cocher. */
@Composable
private fun TodayHabitRow(h: HabitWithStats, today: Long, note: String?, onClick: () -> Unit, onNote: () -> Unit) {
    val color = Color(h.habit.color)
    val done = h.isDoneOn(today)
    val tick = rememberTick()
    Row(
        Modifier.fillMaxWidth().clickable { if (!done && !h.habit.isNumeric) tick(); onClick() }.padding(horizontal = 16.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        StrengthRing(h.strength, color, HabitIcons.of(h.habit.icon), size = 36)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(h.habit.name, style = MaterialTheme.typography.bodyLarge)
            if (h.habit.isAvoid) {
                Text(
                    app.sentier.domain.AvoidHabit.label(h.daysWithout(today)) + if (h.isRelapseOn(today)) tr(" · écart noté, demain est un nouveau jour", " · slip noted, tomorrow is a new day") else "",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            h.progress(today)?.let { p ->
                Text(
                    p.label() + if (p.reached) " ✓" else "",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (p.reached) color else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (note != null) {
                Text(
                    note,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        IconButton(onClick = onNote) {
            Icon(
                if (note != null) Icons.Filled.EditNote else Icons.Outlined.EditNote,
                contentDescription = if (note != null) tr("Modifier la note : ${h.habit.name}", "Edit the note: ${h.habit.name}") else tr("Note du jour : ${h.habit.name}", "Note of the day: ${h.habit.name}"),
                tint = if (note != null) color else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (h.habit.isNumeric) {
            Text(
                "${formatValue(h.valueOn(today))} / ${formatValue(h.habit.target)} ${h.habit.unit}",
                color = if (done) color else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = if (done) FontWeight.Bold else FontWeight.Normal,
                style = MaterialTheme.typography.bodyMedium,
            )
        } else {
            Box(
                Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(if (done) color else Color.Transparent)
                    .border(2.dp, if (done) color else MaterialTheme.colorScheme.outlineVariant, CircleShape)
                    .semantics { contentDescription = if (done) tr("${h.habit.name} : fait", "${h.habit.name}: done") else tr("Cocher ${h.habit.name}", "Check ${h.habit.name}") },
                contentAlignment = Alignment.Center,
            ) {
                if (done) Icon(Icons.Filled.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
            }
        }
    }
}

/** Anneau de progression du jour et message encourageant. */
@Composable
private fun ProgressCard(done: Int, total: Int, companion: @Composable () -> Unit = {}) {
    val target = if (total == 0) 0f else done.toFloat() / total
    val progress by animateFloatAsState(target, label = "progress")
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
    ) {
        Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(contentAlignment = Alignment.Center) {
                CircularProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.size(72.dp),
                    strokeWidth = 8.dp,
                    trackColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.6f),
                )
                Text("$done/$total", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(20.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    encouragement(done, total),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                if (total > 0 && done < total) {
                    val left = total - done
                    Text(
                        if (left == 1) tr("Plus qu'une tâche.", "Just one task left.") else tr("Encore $left tâches.", "$left tasks left."),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            companion()
        }
    }
}

internal fun encouragement(done: Int, total: Int): String = when {
    total == 0 -> tr("Rien de prévu. Ajoute une petite tâche pour bien démarrer !", "Nothing planned. Add a small task to get started!")
    done == 0 -> tr("Un petit pas suffit pour commencer.", "One small step is enough to start.")
    done == total -> tr("Tout est fait, bravo ! 🎉", "All done, well done! 🎉")
    done * 2 >= total -> tr("Bien joué, déjà $done sur $total !", "Nice, already $done of $total!")
    else -> tr("C'est parti, continue comme ça !", "Off you go, keep it up!")
}
