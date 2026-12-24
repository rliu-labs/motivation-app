/*
 * Sentier — appli de motivation personnelle.
 * Copyright (C) 2026 Les auteurs de Sentier
 * Licence GPL-3.0 ou ultérieure, voir le fichier LICENSE.
 */
package app.sentier.ui.habits

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import app.sentier.data.HabitWithStats
import app.sentier.domain.tr
import app.sentier.ui.common.friendlyDate
import java.time.LocalDate

/** Ce qu'on peut noter pour un jour depuis le calendrier. */
sealed interface DayChoice {
    data object Done : DayChoice
    data object Nothing : DayChoice
    data object Skip : DayChoice
    data object Slip : DayChoice
    data class Value(val value: Double) : DayChoice
}

/** Corriger un jour passé : fait, pas fait, pause, ou écart pour une habitude à éviter. */
@Composable
fun HabitDayDialog(s: HabitWithStats, day: LocalDate, today: LocalDate, onChoose: (DayChoice) -> Unit, onDismiss: () -> Unit) {
    val h = s.habit
    val current = s.valueOn(day.toEpochDay())
    var text by remember { mutableStateOf(if (current > 0) formatValue(current) else "") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(friendlyDate(day, today)) },
        text = {
            Column {
                @Composable
                fun choice(label: String, value: DayChoice) =
                    OutlinedButton(onClick = { onChoose(value) }, modifier = Modifier.fillMaxWidth()) { Text(label) }
                if (h.isNumeric) {
                    OutlinedTextField(
                        value = text, onValueChange = { text = it }, singleLine = true,
                        label = { Text(h.unit.ifBlank { tr("Valeur", "Value") }) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    choice(tr("Enregistrer la valeur", "Save the value"), DayChoice.Value(text.replace(',', '.').toDoubleOrNull() ?: 0.0))
                } else {
                    choice(if (h.isAvoid) tr("J'ai tenu", "I held on") else tr("Fait", "Done"), DayChoice.Done)
                }
                if (h.isAvoid) choice(tr("J'ai craqué", "I slipped"), DayChoice.Slip)
                choice(tr("Jour en pause", "Paused day"), DayChoice.Skip)
                choice(tr("Effacer", "Clear"), DayChoice.Nothing)
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(tr("Fermer", "Close")) } },
    )
}
