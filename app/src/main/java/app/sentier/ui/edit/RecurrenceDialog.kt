/*
 * Sentier — appli de motivation personnelle.
 * Copyright (C) 2026 Les auteurs de Sentier
 * Licence GPL-3.0 ou ultérieure, voir le fichier LICENSE.
 */
package app.sentier.ui.edit

import app.sentier.domain.tr
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilledIconToggleButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import app.sentier.domain.Recurrence
import app.sentier.domain.letterFr
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

private enum class Mode(val label: String) {
    NONE(tr("Ne se répète pas", "Does not repeat")),
    DAILY(tr("Chaque jour", "Every day")),
    EVERY_N_DAYS(tr("Tous les N jours", "Every N days")),
    WEEKDAYS(tr("Certains jours de la semaine", "Some days of the week")),
    MONTHLY(tr("Chaque mois", "Every month")),
    YEARLY(tr("Chaque année", "Every year")),
}

/**
 * Choix de la répétition : chaque jour, tous les N jours, certains jours (toutes les N semaines),
 * chaque mois (même quantième ou « le 2e mardi »), chaque année, avec une date de fin facultative.
 * [reference] est l'échéance de la tâche : elle sert à proposer « le 2e mardi du mois ».
 */
@Composable
fun RecurrenceDialog(
    initial: Recurrence?,
    initialFromCompletion: Boolean,
    onDismiss: () -> Unit,
    onSave: (Recurrence?, Boolean) -> Unit,
    reference: LocalDate = LocalDate.now(),
) {
    var mode by remember {
        mutableStateOf(
            when {
                initial == null -> Mode.NONE
                initial.frequency == Recurrence.Frequency.YEARLY -> Mode.YEARLY
                initial.frequency == Recurrence.Frequency.MONTHLY -> Mode.MONTHLY
                initial.frequency == Recurrence.Frequency.WEEKLY -> Mode.WEEKDAYS
                initial.interval > 1 -> Mode.EVERY_N_DAYS
                else -> Mode.DAILY
            }
        )
    }
    var interval by remember { mutableIntStateOf(initial?.interval?.coerceAtLeast(1) ?: 1) }
    var days by remember { mutableStateOf(initial?.days?.takeIf { it.isNotEmpty() && initial.nth == 0 } ?: Recurrence.WEEKDAYS) }
    var fromCompletion by remember { mutableStateOf(initialFromCompletion) }
    var nthWeekday by remember { mutableStateOf(initial?.nth?.let { it != 0 } ?: false) }
    var until by remember { mutableStateOf(initial?.until) }
    var pickingEnd by remember { mutableStateOf(false) }

    // Une règle « le 2e mardi » déjà enregistrée garde son jour ; sinon on part de l'échéance.
    val keep = initial?.takeIf { it.nth != 0 && it.days.size == 1 }
    val nthDay = keep?.days?.first() ?: reference.dayOfWeek
    val nth = keep?.nth ?: Recurrence.nthOfMonth(reference)

    if (pickingEnd) {
        DueDateDialog(
            initial = until ?: reference.plusMonths(1),
            onDismiss = { pickingEnd = false },
            onPick = { until = it; pickingEnd = false },
        )
        return
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr("Répétition", "Repeat")) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                for (m in Mode.entries) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = mode == m,
                                onClick = {
                                    mode = m
                                    if (m == Mode.EVERY_N_DAYS && interval < 2) interval = 2
                                },
                                role = Role.RadioButton,
                            )
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = mode == m, onClick = null)
                        Text(m.label, Modifier.padding(start = 8.dp))
                    }
                    if (mode == m) when (m) {
                        Mode.EVERY_N_DAYS -> Stepper(interval, 2, 365, tr("Tous les", "Every"), tr("jours", "days")) { interval = it }
                        Mode.WEEKDAYS -> {
                            Stepper(interval, 1, 52, tr("Toutes les", "Every"), if (interval > 1) tr("semaines", "weeks") else tr("semaine", "week")) { interval = it }
                            Row(
                                Modifier.padding(start = 8.dp, top = 4.dp, bottom = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                for (d in DayOfWeek.entries) {
                                    FilledIconToggleButton(
                                        checked = d in days,
                                        onCheckedChange = { on -> days = if (on) days + d else (days - d).ifEmpty { days } },
                                        modifier = Modifier.size(36.dp),
                                        shape = CircleShape,
                                    ) { Text(d.letterFr()) }
                                }
                            }
                        }
                        Mode.MONTHLY -> {
                            Stepper(interval, 1, 24, tr("Tous les", "Every"), tr("mois", "months")) { interval = it }
                            SubChoice(!nthWeekday, tr("Le ${reference.dayOfMonth} du mois", "On day ${reference.dayOfMonth}")) { nthWeekday = false }
                            SubChoice(nthWeekday, Recurrence.nthLabel(nth, nthDay).replaceFirstChar { it.uppercase() }) { nthWeekday = true }
                        }
                        Mode.YEARLY -> Stepper(interval, 1, 20, tr("Tous les", "Every"), if (interval > 1) tr("ans", "years") else tr("an", "year")) { interval = it }
                        else -> {}
                    }
                }
                if (mode != Mode.NONE) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable { fromCompletion = !fromCompletion }
                            .padding(top = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Checkbox(checked = fromCompletion, onCheckedChange = null)
                        Column(Modifier.padding(start = 8.dp)) {
                            Text(tr("Compter à partir du jour où je la termine", "Count from the day I complete it"))
                            Text(
                                tr("Sinon, à partir de l'échéance prévue.", "Otherwise, from the planned due date."),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable { until = if (until == null) reference.plusMonths(1) else null }
                            .padding(top = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Checkbox(checked = until != null, onCheckedChange = null)
                        Text(tr("Se termine à une date", "Ends on a date"), Modifier.padding(start = 8.dp))
                    }
                    until?.let { end ->
                        FilledTonalButton(onClick = { pickingEnd = true }, modifier = Modifier.padding(start = 40.dp)) {
                            Text(end.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)))
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val end = until
                val rec = when (mode) {
                    Mode.NONE -> null
                    Mode.DAILY -> Recurrence(Recurrence.Frequency.DAILY, until = end)
                    Mode.EVERY_N_DAYS -> Recurrence(Recurrence.Frequency.DAILY, interval.coerceAtLeast(2), until = end)
                    Mode.WEEKDAYS -> if (days.size == 7 && interval == 1) Recurrence(Recurrence.Frequency.DAILY, until = end)
                        else Recurrence(Recurrence.Frequency.WEEKLY, interval, days = days, until = end)
                    Mode.MONTHLY ->
                        if (nthWeekday) Recurrence(Recurrence.Frequency.MONTHLY, interval, setOf(nthDay), nth, end)
                        else Recurrence(Recurrence.Frequency.MONTHLY, interval, until = end)
                    Mode.YEARLY -> Recurrence(Recurrence.Frequency.YEARLY, interval, until = end)
                }
                onSave(rec, fromCompletion)
            }) { Text("OK") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(tr("Annuler", "Cancel")) } },
    )
}

/** « Tous les [- 3 +] jours ». */
@Composable
private fun Stepper(value: Int, min: Int, max: Int, prefix: String, unit: String, onChange: (Int) -> Unit) {
    Row(Modifier.padding(start = 40.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(prefix)
        IconButton(onClick = { if (value > min) onChange(value - 1) }) { Icon(Icons.Filled.Remove, tr("Moins", "Less")) }
        Text("$value", style = MaterialTheme.typography.titleMedium)
        IconButton(onClick = { if (value < max) onChange(value + 1) }) { Icon(Icons.Filled.Add, tr("Plus", "More")) }
        Text(unit)
    }
}

@Composable
private fun SubChoice(selected: Boolean, label: String, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(start = 32.dp)
            .selectable(selected = selected, onClick = onClick, role = Role.RadioButton)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = null)
        Text(label, Modifier.padding(start = 8.dp))
    }
}
