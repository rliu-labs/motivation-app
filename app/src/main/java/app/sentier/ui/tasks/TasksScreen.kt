/*
 * Sentier — appli de motivation personnelle.
 * Copyright (C) 2026 Les auteurs de Sentier
 * Licence GPL-3.0 ou ultérieure, voir le fichier LICENSE.
 */
package app.sentier.ui.tasks

import app.sentier.domain.tr
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Surface
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.time.DayOfWeek
import java.time.temporal.TemporalAdjusters
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import app.sentier.data.TaskList
import app.sentier.data.TaskView
import app.sentier.data.TaskWithCounts
import app.sentier.ui.common.OverdueBanner
import app.sentier.ui.common.QuickAddBar
import app.sentier.ui.edit.DueDateDialog
import app.sentier.ui.edit.RecurrenceDialog
import app.sentier.domain.Recurrence
import app.sentier.ui.common.SectionHeader
import app.sentier.ui.common.TaskRow
import app.sentier.ui.common.friendlyDate
import app.sentier.ui.common.longDate
import app.sentier.ui.theme.ListPalette

@Composable
fun TasksScreen(
    snackbar: SnackbarHostState,
    onOpenTask: (Long) -> Unit,
    modifier: Modifier = Modifier,
    vm: TasksViewModel = viewModel(factory = TasksViewModel.Factory),
) {
    val state by vm.state.collectAsStateWithLifecycle()
    var editingList by remember { mutableStateOf<TaskList?>(null) }
    var creatingList by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(vm) {
        vm.completions.collect { result ->
            val message = if (result.nextDue != null) {
                tr("Bravo ! Prochaine fois : ${friendlyDate(result.nextDue, state.today).lowercase()}", "Well done! Next time: ${friendlyDate(result.nextDue, state.today).lowercase()}")
            } else {
                tr("Bravo, tâche terminée !", "Well done, task finished!")
            }
            val action = snackbar.showSnackbar(message, actionLabel = tr("Annuler", "Undo"), duration = SnackbarDuration.Short)
            if (action == SnackbarResult.ActionPerformed) vm.undo(result)
        }
    }

    LaunchedEffect(vm) {
        vm.bulkEvents.collect { event ->
            val action = snackbar.showSnackbar(event.message, actionLabel = tr("Annuler", "Undo"), duration = SnackbarDuration.Long)
            if (action == SnackbarResult.ActionPerformed) vm.undoBulk(event)
        }
    }

    var quickRecurrence by remember { mutableStateOf<Recurrence?>(null) }
    var quickFromCompletion by remember { mutableStateOf(false) }
    var pickingRecurrence by remember { mutableStateOf(false) }
    var postponing by remember { mutableStateOf(false) }
    var moving by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    BackHandler(enabled = state.selecting) { vm.clearSelection() }

    val listState = rememberLazyListState()
    val reorder = rememberReorderState(listState, vm::reorder)
    LaunchedEffect(state.ordered) { reorder.sync(state.ordered) }
    var searchOpen by rememberSaveable { mutableStateOf(false) }

    Column(modifier.fillMaxSize().imePadding()) {
        if (state.selecting) {
            Row(
                Modifier.fillMaxWidth().padding(start = 8.dp, end = 8.dp, top = 12.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = vm::clearSelection) { Icon(Icons.Filled.Close, contentDescription = tr("Quitter la sélection", "Exit selection")) }
                Text(
                    if (state.selection.size > 1) tr("${state.selection.size} sélectionnées", "${state.selection.size} selected")
                    else tr("1 sélectionnée", "1 selected"),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = vm::selectAll) { Icon(Icons.Filled.SelectAll, contentDescription = tr("Tout sélectionner", "Select all")) }
            }
        } else Row(
            Modifier.fillMaxWidth().padding(start = 20.dp, end = 8.dp, top = 16.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                tr("Tâches", "Tasks"),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
            )
            IconButton(onClick = { searchOpen = !searchOpen; if (!searchOpen) vm.setQuery("") }) {
                Icon(
                    if (searchOpen) Icons.Filled.Close else Icons.Filled.Search,
                    contentDescription = if (searchOpen) tr("Fermer la recherche", "Close search") else tr("Chercher une tâche", "Search tasks"),
                )
            }
        }
        if (searchOpen) {
            val focus = remember { FocusRequester() }
            OutlinedTextField(
                value = state.query,
                onValueChange = vm::setQuery,
                placeholder = { Text(tr("Chercher dans les titres et les notes", "Search titles and notes")) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp)
                    .focusRequester(focus)
                    .testTag("taskSearch"),
            )
            LaunchedEffect(Unit) { runCatching { focus.requestFocus() } }
        }
        if (!state.selecting && !state.searching && state.overdue.isNotEmpty()) {
            OverdueBanner(count = state.overdue.size, actionLabel = tr("Replanifier", "Reschedule"), onAction = vm::selectOverdue)
        }
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                FilterChip(selected = state.selectedListId == null, onClick = { vm.selectList(null) }, label = { Text(tr("Toutes", "All")) })
            }
            items(state.lists, key = { it.id }) { list ->
                FilterChip(
                    selected = state.selectedListId == list.id,
                    onClick = { vm.selectList(list.id) },
                    label = { Text(list.name) },
                    leadingIcon = { Box(Modifier.size(10.dp).clip(CircleShape).background(Color(list.color))) },
                )
            }
            item {
                FilterChip(
                    selected = false,
                    onClick = { creatingList = true },
                    label = { Text(tr("Liste", "List")) },
                    leadingIcon = { Icon(Icons.Filled.Add, null, Modifier.size(18.dp)) },
                )
            }
        }
        state.selectedListId?.let { id ->
            state.listsById[id]?.let { list ->
                TextButton(onClick = { editingList = list }, modifier = Modifier.padding(horizontal = 8.dp)) {
                    Text(tr("Modifier la liste « ${list.name} »", "Edit the list “${list.name}”"))
                }
            }
        }
        if (!state.searching) {
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)) {
                TaskView.entries.forEachIndexed { i, v ->
                    SegmentedButton(
                        selected = state.view == v,
                        onClick = { vm.setView(v) },
                        shape = SegmentedButtonDefaults.itemShape(i, TaskView.entries.size),
                        icon = {},
                    ) { Text(v.label, maxLines = 1) }
                }
            }
        }

        val row: @Composable (TaskWithCounts, Boolean, Modifier, (@Composable () -> Unit)?) -> Unit = { task, checked, m, trailing ->
            TaskRow(
                task = task, checked = checked,
                list = if (state.selectedListId == null) task.listId?.let(state.listsById::get) else null,
                today = state.today,
                onToggle = { vm.toggle(task) },
                onClick = { if (state.selecting) vm.toggleSelected(task.id) else onOpenTask(task.id) },
                modifier = m,
                trailing = if (state.selecting) null else trailing,
                onLongClick = if (checked) null else {
                    { if (state.selecting) vm.toggleSelected(task.id) else vm.startSelection(task.id) }
                },
                selectionMode = state.selecting,
                selected = task.id in state.selection,
            )
        }

        LazyColumn(Modifier.weight(1f), state = listState) {
            when {
                state.searching -> {
                    if (state.results.isEmpty()) {
                        item {
                            EmptyText(tr("Aucune tâche ne correspond à « ${state.query.trim()} ».", "No task matches “${state.query.trim()}”."))
                        }
                    }
                    items(state.results, key = { it.id }) { task ->
                        row(task, task.completedAt != null, Modifier.animateItem(), null)
                    }
                }
                state.view == TaskView.CALENDAR -> {
                    item(key = "calendrier") {
                        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                            TaskCalendar(
                                month = state.month,
                                today = state.today,
                                selected = state.selectedDay,
                                dueByDay = state.dueByDay,
                                listsById = state.listsById,
                                onMonth = vm::showMonth,
                                onSelect = vm::selectDay,
                            )
                        }
                    }
                    item(key = "h-jour") { SectionHeader(longDate(state.selectedDay)) }
                    if (state.selectedDayTasks.isEmpty()) {
                        item(key = "vide-jour") { EmptyText(tr("Rien de prévu ce jour-là. Ajoute une tâche juste en dessous.", "Nothing planned that day. Add a task just below.")) }
                    }
                    items(state.selectedDayTasks, key = { it.id }) { task ->
                        row(task, false, Modifier.animateItem(), null)
                    }
                }
                else -> {
                    if (!state.loading && state.isEmpty) {
                        item { EmptyText(tr("Aucune tâche ici. Ajoute la première juste en dessous !", "No tasks here. Add the first one just below!")) }
                    }
                    if (state.view == TaskView.MANUAL) {
                        if (reorder.items.isNotEmpty()) {
                            item(key = "h-ordre") {
                                SectionHeader(tr("Fais glisser la poignée pour ranger tes tâches", "Drag the handle to order your tasks"))
                            }
                        }
                        reorderableTasks(reorder) { task, m, handle -> row(task, false, m, handle) }
                    } else {
                        for (group in state.groups) {
                            item(key = "h-${group.title}") {
                                SectionHeader(
                                    group.title,
                                    color = if (group.late) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                                )
                            }
                            items(group.tasks, key = { it.id }) { task ->
                                row(task, false, Modifier.animateItem(), null)
                            }
                        }
                    }
                    if (state.completed.isNotEmpty()) {
                        item(key = "h-done") {
                            Row(
                                Modifier.fillMaxWidth().clickable { vm.toggleShowCompleted() }.padding(end = 16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                SectionHeader(tr("Terminées (${state.completed.size})", "Completed (${state.completed.size})"), Modifier.weight(1f))
                                Icon(if (state.showCompleted) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, contentDescription = null)
                            }
                        }
                        if (state.showCompleted) {
                            items(state.completed, key = { it.id }) { task ->
                                TaskRow(
                                    task = task, checked = true, list = null, today = state.today,
                                    onToggle = { vm.toggle(task) }, onClick = { onOpenTask(task.id) },
                                    modifier = Modifier.animateItem(),
                                )
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.size(16.dp)) }
        }
        val listName = state.selectedListId?.let { state.listsById[it]?.name }
        if (state.selecting) {
            SelectionBar(
                onComplete = vm::completeSelected,
                onPostpone = { postponing = true },
                onDuplicate = vm::duplicateSelected,
                onMove = { moving = true },
                onDelete = { confirmDelete = true },
            )
        } else QuickAddBar(
            placeholder = when {
                state.view == TaskView.CALENDAR && !state.searching ->
                    tr("Ajouter : ${friendlyDate(state.selectedDay, state.today).lowercase()}", "Add: ${friendlyDate(state.selectedDay, state.today).lowercase()}")
                listName != null -> tr("Ajouter à « $listName »", "Add to “$listName”")
                else -> tr("Ajouter une tâche", "Add a task")
            },
            onAdd = { title ->
                vm.add(title, quickRecurrence, quickFromCompletion)
                quickRecurrence = null
                quickFromCompletion = false
            },
            onRepeatClick = { pickingRecurrence = true },
            repeatLabel = quickRecurrence?.describe(),
        )
    }

    if (pickingRecurrence) {
        RecurrenceDialog(
            initial = quickRecurrence,
            initialFromCompletion = quickFromCompletion,
            reference = if (state.view == TaskView.CALENDAR && !state.searching) state.selectedDay else state.today,
            onDismiss = { pickingRecurrence = false },
            onSave = { rec, from -> quickRecurrence = rec; quickFromCompletion = from; pickingRecurrence = false },
        )
    }
    if (postponing) {
        PostponeDialog(
            today = state.today,
            onDismiss = { postponing = false },
            onPick = { vm.postponeSelected(it); postponing = false },
        )
    }
    if (moving) {
        AlertDialog(
            onDismissRequest = { moving = false },
            title = { Text(tr("Déplacer vers une liste", "Move to a list")) },
            text = {
                Column {
                    TextButton(onClick = { vm.moveSelectedToList(null); moving = false }) { Text(tr("Aucune liste", "No list")) }
                    for (list in state.lists) {
                        TextButton(onClick = { vm.moveSelectedToList(list.id); moving = false }) {
                            Box(Modifier.size(10.dp).clip(CircleShape).background(Color(list.color)))
                            Spacer(Modifier.size(8.dp))
                            Text(list.name)
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { moving = false }) { Text(tr("Annuler", "Cancel")) } },
        )
    }
    if (confirmDelete) {
        val n = state.selection.size
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text(if (n > 1) tr("Supprimer $n tâches ?", "Delete $n tasks?") else tr("Supprimer cette tâche ?", "Delete this task?")) },
            text = { Text(tr("Leurs sous-tâches seront supprimées aussi. Tu pourras annuler juste après.", "Their subtasks are deleted too. You can undo right after.")) },
            confirmButton = {
                TextButton(onClick = { vm.deleteSelected(); confirmDelete = false }) {
                    Text(tr("Supprimer", "Delete"), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text(tr("Garder", "Keep")) } },
        )
    }

    if (creatingList) {
        ListDialog(
            initial = null,
            onDismiss = { creatingList = false },
            onSave = { name, color -> vm.addList(name, color); creatingList = false },
            onDelete = null,
        )
    }
    editingList?.let { list ->
        ListDialog(
            initial = list,
            onDismiss = { editingList = null },
            onSave = { name, color -> vm.updateList(list.copy(name = name.trim(), color = color)); editingList = null },
            onDelete = { vm.deleteList(list); editingList = null },
        )
    }
}

@Composable
private fun EmptyText(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(24.dp),
    )
}

/** Création ou modification d'une liste : nom et couleur. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ListDialog(
    initial: TaskList?,
    onDismiss: () -> Unit,
    onSave: (String, Long) -> Unit,
    onDelete: (() -> Unit)?,
) {
    var name by rememberSaveable { mutableStateOf(initial?.name ?: "") }
    var color by rememberSaveable { mutableStateOf(initial?.color ?: ListPalette.first()) }
    var confirmDelete by remember { mutableStateOf(false) }

    if (confirmDelete && onDelete != null) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text(tr("Supprimer la liste ?", "Delete the list?")) },
            text = { Text(tr("Les tâches de cette liste ne sont pas supprimées : elles restent dans « Toutes ».", "The tasks in this list are not deleted: they stay in “All”.")) },
            confirmButton = { TextButton(onClick = onDelete) { Text(tr("Supprimer", "Delete")) } },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text(tr("Garder", "Keep")) } },
        )
        return
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) tr("Nouvelle liste", "New list") else tr("Modifier la liste", "Edit list")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text(tr("Nom", "Name")) }, singleLine = true)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    for (c in ListPalette) {
                        Box(
                            Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color(c))
                                .then(if (c == color) Modifier.border(3.dp, MaterialTheme.colorScheme.onSurface, CircleShape) else Modifier)
                                .clickable { color = c }
                                .semantics { contentDescription = tr("Couleur", "Color") },
                        )
                    }
                }
                if (onDelete != null) {
                    TextButton(onClick = { confirmDelete = true }) {
                        Text(tr("Supprimer cette liste", "Delete this list"), color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(name, color) }, enabled = name.isNotBlank()) { Text(tr("Enregistrer", "Save")) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(tr("Annuler", "Undo")) } },
    )
}

/** Actions groupées sur les tâches sélectionnées. */
@Composable
private fun SelectionBar(
    onComplete: () -> Unit,
    onPostpone: () -> Unit,
    onDuplicate: () -> Unit,
    onMove: () -> Unit,
    onDelete: () -> Unit,
) {
    Surface(color = MaterialTheme.colorScheme.surfaceContainerHigh, tonalElevation = 3.dp, modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(horizontal = 4.dp, vertical = 6.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
            BarAction(Icons.Filled.Check, tr("Valider", "Done"), onComplete)
            BarAction(Icons.Filled.Event, tr("Décaler", "Move date"), onPostpone)
            BarAction(Icons.Filled.ContentCopy, tr("Dupliquer", "Copy"), onDuplicate)
            BarAction(Icons.Filled.Folder, tr("Liste", "List"), onMove)
            BarAction(Icons.Filled.Delete, tr("Supprimer", "Delete"), onDelete, danger = true)
        }
    }
}

@Composable
private fun RowScope.BarAction(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit, danger: Boolean = false) {
    val color = if (danger) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
    Column(
        Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).clickable(onClick = onClick).padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(icon, contentDescription = null, tint = color)
        Text(label, style = MaterialTheme.typography.labelSmall, color = color, maxLines = 1)
    }
}

/** Choix de la nouvelle date pour les tâches sélectionnées. */
@Composable
private fun PostponeDialog(today: java.time.LocalDate, onDismiss: () -> Unit, onPick: (java.time.LocalDate) -> Unit) {
    var custom by remember { mutableStateOf(false) }
    if (custom) {
        DueDateDialog(initial = today, onDismiss = onDismiss, onPick = onPick)
        return
    }
    val nextMonday = today.with(TemporalAdjusters.next(DayOfWeek.MONDAY))
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr("Décaler à quelle date ?", "Move to which date?")) },
        text = {
            Column {
                TextButton(onClick = { onPick(today) }) { Text(tr("Aujourd'hui", "Today")) }
                TextButton(onClick = { onPick(today.plusDays(1)) }) { Text(tr("Demain", "Tomorrow")) }
                TextButton(onClick = { onPick(nextMonday) }) { Text(tr("Lundi prochain", "Next Monday")) }
                TextButton(onClick = { onPick(today.plusWeeks(1)) }) { Text(tr("Dans une semaine", "In one week")) }
                TextButton(onClick = { custom = true }) { Text(tr("Choisir une date…", "Pick a date…")) }
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = onDismiss) { Text(tr("Annuler", "Cancel")) } },
    )
}
