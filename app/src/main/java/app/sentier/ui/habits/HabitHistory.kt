/*
 * Sentier — appli de motivation personnelle.
 * Copyright (C) 2026 Les auteurs de Sentier
 * Licence GPL-3.0 ou ultérieure, voir le fichier LICENSE.
 */
package app.sentier.ui.habits

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.sentier.data.HabitWithStats
import app.sentier.domain.DayStatus
import app.sentier.domain.HabitInsights
import app.sentier.domain.Lang
import app.sentier.domain.tr
import app.sentier.ui.tasks.calendarDays
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import kotlin.math.roundToInt

/** Historique d'une habitude : chiffres clés et calendrier des jours faits, manqués et hors programme. */
@Composable
fun HabitHistory(s: HabitWithStats, today: LocalDate, modifier: Modifier = Modifier, onDay: (LocalDate) -> Unit = {}) {
    val h = s.habit
    val todayEpoch = today.toEpochDay()
    val start = minOf(h.createdDay, s.values.keys.minOrNull() ?: h.createdDay)
    val color = Color(h.color)
    var month by remember { mutableStateOf(YearMonth.from(today)) }
    // On peut remonter un an en arrière pour corriger, même avant la création de l'habitude.
    val firstMonth = minOf(YearMonth.from(LocalDate.ofEpochDay(start)), YearMonth.from(today).minusMonths(11))

    val current = HabitInsights.currentStreak(h, todayEpoch, start, s::isDoneOn, s::isSkippedOn)
    val best = HabitInsights.bestStreak(h, todayEpoch, start, s::isDoneOn, s::isSkippedOn)
    val rate30 = HabitInsights.successRate(h, todayEpoch, start, 30, s::isDoneOn, s::isSkippedOn)
    val total = s.values.keys.count { s.isDoneOn(it) }

    Card(modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(tr("Historique", "History"), style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Fact(tr("Série en cours", "Current streak"), current.label(), Modifier.weight(1f))
                Fact(tr("Meilleure série", "Best streak"), best.label(), Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Fact(tr("Réussite sur 30 jours", "Success, last 30 days"), rate30?.let { "${(it * 100).roundToInt()} %" } ?: "–", Modifier.weight(1f))
                Fact(tr("Total", "Total"), if (total == 1) tr("1 fois", "1 time") else tr("$total fois", "$total times"), Modifier.weight(1f))
            }
            HabitInsights.progress(h, todayEpoch, s::isDoneOn)?.let { p ->
                Text(
                    p.label() + if (p.reached) tr(" · objectif atteint !", " · goal reached!") else "",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (p.reached) color else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { month = month.minusMonths(1) }, enabled = month > firstMonth) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, tr("Mois précédent", "Previous month"))
                }
                Text(
                    month.month.getDisplayName(TextStyle.FULL, Lang.locale).replaceFirstChar { it.uppercase() } + " ${month.year}",
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.titleSmall,
                )
                IconButton(onClick = { month = month.plusMonths(1) }, enabled = month < YearMonth.from(today)) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, tr("Mois suivant", "Next month"))
                }
            }
            Row(Modifier.fillMaxWidth()) {
                for (d in DayOfWeek.entries) {
                    Text(
                        d.getDisplayName(TextStyle.NARROW, Lang.locale),
                        Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            for (week in calendarDays(month).chunked(7)) {
                Row(Modifier.fillMaxWidth()) {
                    for (day in week) {
                        Box(Modifier.weight(1f).aspectRatio(1f).padding(3.dp), contentAlignment = Alignment.Center) {
                            if (day != null) DayCell(
                                day, HabitInsights.status(h, day.toEpochDay(), todayEpoch, start, s::isDoneOn, s::isSkippedOn), color, day == today,
                                onClick = if (day <= today) ({ onDay(day) }) else null,
                            )
                        }
                    }
                }
            }
            Text(
                tr("Touche un jour pour le corriger.", "Tap a day to correct it."),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Legend(color, tr("Fait", "Done"))
                if (!HabitInsights.isQuota(h)) Legend(MaterialTheme.colorScheme.error.copy(alpha = 0.55f), tr("Manqué", "Missed"))
                if (s.values.containsValue(app.sentier.data.Habit.SKIP)) Legend(MaterialTheme.colorScheme.tertiaryContainer, tr("Pause", "Paused"))
                if (h.weekdays != 0) Legend(MaterialTheme.colorScheme.surfaceVariant, tr("Hors programme", "Not planned"))
            }
        }
    }
}

@Composable
private fun Fact(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier.clip(MaterialTheme.shapes.medium).background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)).padding(10.dp),
    ) {
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun DayCell(day: LocalDate, status: DayStatus, color: Color, isToday: Boolean, onClick: (() -> Unit)? = null) {
    val (bg, fg) = when (status) {
        DayStatus.DONE -> color to Color.White
        DayStatus.MISSED -> MaterialTheme.colorScheme.error.copy(alpha = 0.3f) to MaterialTheme.colorScheme.onSurface
        DayStatus.OFF -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f) to MaterialTheme.colorScheme.onSurfaceVariant
        DayStatus.SKIPPED -> MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
        else -> Color.Transparent to MaterialTheme.colorScheme.onSurfaceVariant
    }
    val label = when (status) {
        DayStatus.DONE -> tr("fait", "done")
        DayStatus.MISSED -> tr("manqué", "missed")
        DayStatus.OFF -> tr("hors programme", "not planned")
        DayStatus.SKIPPED -> tr("en pause", "paused")
        else -> ""
    }
    Box(
        Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(CircleShape)
            .background(bg)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .then(if (isToday) Modifier.border(2.dp, MaterialTheme.colorScheme.primary, CircleShape) else Modifier)
            .semantics { contentDescription = "${day.dayOfMonth} $label".trim() },
        contentAlignment = Alignment.Center,
    ) {
        Text("${day.dayOfMonth}", style = MaterialTheme.typography.labelMedium, color = fg)
    }
}

@Composable
private fun Legend(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(12.dp).clip(CircleShape).background(color))
        Text(label, Modifier.padding(start = 4.dp), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
