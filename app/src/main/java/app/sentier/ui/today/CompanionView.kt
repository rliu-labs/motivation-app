/*
 * Sentier — appli de motivation personnelle.
 * Copyright (C) 2026 Les auteurs de Sentier
 * Licence GPL-3.0 ou ultérieure, voir le fichier LICENSE.
 */
package app.sentier.ui.today

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.sentier.domain.Companion
import app.sentier.domain.CompanionMood
import app.sentier.domain.CompanionStage
import app.sentier.domain.Cosmetics
import app.sentier.domain.tr

private val Body = mapOf(
    CompanionStage.EGG to Color(0xFFF3E5C8),
    CompanionStage.BABY to Color(0xFF8FD3A5),
    CompanionStage.YOUNG to Color(0xFF5FB8C9),
    CompanionStage.ADULT to Color(0xFF8E7CC3),
    CompanionStage.LEGEND to Color(0xFFF2B33D),
)

/** Le compagnon, dessiné par l'appli : un œuf qui grandit avec le niveau et dont le visage suit la journée. */
@Composable
fun CompanionView(stage: CompanionStage, mood: CompanionMood, name: String, size: Dp, modifier: Modifier = Modifier, accessory: String = "accessory_none") {
    val ink = Color(0xFF3B2F2F)
    val description = tr("$name, compagnon ${stage.label.lowercase()}", "$name, ${stage.label.lowercase()} companion")
    Canvas(modifier.size(size).semantics { contentDescription = description }) {
        val w = this.size.width
        val body = Body.getValue(stage)
        if (stage == CompanionStage.EGG) {
            drawOval(body, Offset(w * 0.15f, w * 0.05f), Size(w * 0.7f, w * 0.9f))
            drawCircle(Color(0xFFD9C08E), w * 0.06f, Offset(w * 0.38f, w * 0.3f))
            drawCircle(Color(0xFFD9C08E), w * 0.05f, Offset(w * 0.62f, w * 0.42f))
            face(mood, w, ink, eyeY = 0.58f, spread = 0.12f)
            accessory(accessory, w, eyeY = 0.58f, spread = 0.12f)
            return@Canvas
        }
        // Oreilles ou cornes, plus grandes avec l'âge.
        val ear = if (stage == CompanionStage.BABY) 0.14f else 0.2f
        drawCircle(body, w * ear, Offset(w * 0.25f, w * 0.2f))
        drawCircle(body, w * ear, Offset(w * 0.75f, w * 0.2f))
        drawCircle(body, w * 0.4f, Offset(w * 0.5f, w * 0.55f))
        if (stage.ordinal >= CompanionStage.ADULT.ordinal) {
            drawCircle(Color.White.copy(alpha = 0.35f), w * 0.2f, Offset(w * 0.5f, w * 0.68f)) // ventre
        }
        if (stage == CompanionStage.LEGEND) {
            // Une petite couronne.
            val c = Color(0xFFFFD54F)
            drawRect(c, Offset(w * 0.32f, w * 0.1f), Size(w * 0.36f, w * 0.1f))
            listOf(0.32f, 0.47f, 0.62f).forEach { x -> drawCircle(c, w * 0.04f, Offset(w * (x + 0.03f), w * 0.09f)) }
        }
        face(mood, w, ink, eyeY = 0.5f, spread = 0.16f)
        accessory(accessory, w, eyeY = 0.5f, spread = 0.16f)
    }
}

/** L'accessoire acheté dans la boutique, dessiné par-dessus le compagnon. */
private fun DrawScope.accessory(key: String, w: Float, eyeY: Float, spread: Float) {
    val color = Color(Cosmetics.byKey(key)?.color ?: return)
    when (key) {
        "accessory_bowtie" -> {
            val y = w * 0.84f
            listOf(-1f, 1f).forEach { side ->
                drawPath(
                    Path().apply {
                        moveTo(w * 0.5f, y)
                        lineTo(w * (0.5f + side * 0.16f), y - w * 0.08f)
                        lineTo(w * (0.5f + side * 0.16f), y + w * 0.08f)
                        close()
                    },
                    color,
                )
            }
            drawCircle(color, w * 0.04f, Offset(w * 0.5f, y))
        }
        "accessory_flower" -> {
            val c = Offset(w * 0.74f, w * 0.2f)
            listOf(0f to -1f, 0.95f to -0.3f, 0.6f to 0.8f, -0.6f to 0.8f, -0.95f to -0.3f).forEach { (x, y) ->
                drawCircle(color, w * 0.065f, Offset(c.x + x * w * 0.075f, c.y + y * w * 0.075f))
            }
            drawCircle(Color(0xFFFFD54F), w * 0.05f, c)
        }
        "accessory_glasses" -> {
            val y = w * eyeY
            listOf(0.5f - spread, 0.5f + spread).forEach { x -> drawCircle(color, w * 0.095f, Offset(w * x, y), style = Stroke(w * 0.025f)) }
            drawLine(color, Offset(w * (0.5f - spread) + w * 0.095f, y), Offset(w * (0.5f + spread) - w * 0.095f, y), w * 0.025f)
        }
        "accessory_scarf" -> {
            drawRoundRect(color, Offset(w * 0.19f, w * 0.78f), Size(w * 0.62f, w * 0.11f), CornerRadius(w * 0.05f))
            drawRoundRect(color, Offset(w * 0.62f, w * 0.83f), Size(w * 0.11f, w * 0.17f), CornerRadius(w * 0.03f))
        }
        "accessory_cap" -> {
            drawArc(color, 180f, 180f, true, Offset(w * 0.3f, w * 0.07f), Size(w * 0.4f, w * 0.3f))
            drawRoundRect(color, Offset(w * 0.5f, w * 0.19f), Size(w * 0.34f, w * 0.06f), CornerRadius(w * 0.03f))
        }
    }
}

private fun DrawScope.face(mood: CompanionMood, w: Float, ink: Color, eyeY: Float, spread: Float) {
    val lx = w * (0.5f - spread)
    val rx = w * (0.5f + spread)
    val y = w * eyeY
    when (mood) {
        CompanionMood.SLEEPY -> listOf(lx, rx).forEach { x ->
            // Yeux fermés : un petit arc.
            drawArc(ink, 0f, 180f, false, Offset(x - w * 0.05f, y - w * 0.03f), Size(w * 0.1f, w * 0.06f), style = Stroke(w * 0.02f))
        }
        CompanionMood.HAPPY -> listOf(lx, rx).forEach { x -> drawCircle(ink, w * 0.04f, Offset(x, y)) }
        CompanionMood.STAR -> listOf(lx, rx).forEach { x ->
            drawCircle(ink, w * 0.055f, Offset(x, y))
            drawCircle(Color.White, w * 0.02f, Offset(x - w * 0.015f, y - w * 0.015f))
        }
    }
    val my = y + w * 0.12f
    when (mood) {
        CompanionMood.SLEEPY -> drawLine(ink, Offset(w * 0.45f, my), Offset(w * 0.55f, my), w * 0.02f)
        CompanionMood.HAPPY -> drawArc(ink, 0f, 180f, false, Offset(w * 0.42f, my - w * 0.05f), Size(w * 0.16f, w * 0.1f), style = Stroke(w * 0.02f))
        CompanionMood.STAR -> drawArc(ink, 0f, 180f, true, Offset(w * 0.42f, my - w * 0.05f), Size(w * 0.16f, w * 0.12f))
    }
}

/** La fiche du compagnon : grand dessin, phrase, étape suivante et nom modifiable. */
@Composable
fun CompanionDialog(
    stage: CompanionStage,
    mood: CompanionMood,
    level: Int,
    name: String,
    onRename: (String) -> Unit,
    onDismiss: () -> Unit,
    accessory: String = "accessory_none",
) {
    var seed by remember { mutableIntStateOf(0) }
    var editing by remember { mutableStateOf(false) }
    var draft by remember { mutableStateOf(name) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(name, fontWeight = FontWeight.Bold) },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                CompanionView(stage, mood, name, 140.dp, accessory = accessory)
                Text(Companion.says(mood, name, seed), textAlign = TextAlign.Center, style = MaterialTheme.typography.bodyLarge)
                Text(
                    stage.next?.let {
                        tr("${stage.label} · devient « ${it.label.lowercase()} » au niveau ${it.minLevel} (tu es niveau $level)", "${stage.label} · becomes “${it.label.lowercase()}” at level ${it.minLevel} (you are level $level)")
                    } ?: tr("${stage.label} · étape maximale atteinte !", "${stage.label} · top stage reached!"),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center,
                )
                Text(
                    tr("Ses accessoires s'achètent avec ton or, dans l'onglet Progrès.", "Buy accessories with your gold in the Progress tab."),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center,
                )
                if (editing) {
                    OutlinedTextField(
                        value = draft, onValueChange = { draft = it.take(Companion.MAX_NAME) }, singleLine = true,
                        label = { Text(tr("Nom du compagnon", "Companion's name")) },
                    )
                }
            }
        },
        confirmButton = {
            if (editing) TextButton(onClick = { onRename(draft); editing = false }) { Text(tr("Enregistrer", "Save")) }
            else TextButton(onClick = { seed++ }) { Text(tr("Parler", "Talk")) }
        },
        dismissButton = {
            if (editing) TextButton(onClick = { editing = false }) { Text(tr("Annuler", "Cancel")) }
            else Column {
                TextButton(onClick = { draft = name; editing = true }) { Text(tr("Renommer", "Rename")) }
            }
        },
    )
}
