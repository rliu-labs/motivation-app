/*
 * Sentier — appli de motivation personnelle.
 * Copyright (C) 2026 Les auteurs de Sentier
 * Licence GPL-3.0 ou ultérieure, voir le fichier LICENSE.
 */
package app.sentier.ui.celebrate

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOutBack
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import app.sentier.domain.ChestKind
import app.sentier.domain.ChestReward
import app.sentier.domain.Cosmetics
import app.sentier.domain.LevelInfo
import app.sentier.domain.Streaks
import app.sentier.domain.tr
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

/** Ce qu'annonce le popup du coffre : le gain, et où en sont l'or, le niveau et les gels juste après. */
data class ChestPopup(val reward: ChestReward, val gold: Int, val level: LevelInfo, val freezes: Int)

/** Couleurs propres à chaque type de gain. */
private class ChestStyle(
    val stageTop: Color,
    val stageBottom: Color,
    val accent: Color,
    /** L'accent en thème sombre, plus clair pour rester lisible. */
    val accentDark: Color,
    val confetti: List<Color>,
)

private val Gold = Color(0xFFE0A100)
private val GoldLight = Color(0xFFFFC93C)
private val GoldDark = Color(0xFF8A5A00)
private val XpGreen = Color(0xFF2E7D5B)
private val IceBlue = Color(0xFF2A86C4)

private fun styleOf(kind: ChestKind): ChestStyle = when (kind) {
    ChestKind.GOLD -> ChestStyle(
        Color(0xFFFFF1C2), Color(0xFFFFD66B), GoldDark, GoldLight,
        listOf(Gold, Color(0xFFFFC107), Color(0xFFFFD54F), Color(0xFFFF8F00), XpGreen),
    )
    ChestKind.XP -> ChestStyle(
        Color(0xFFD6F8E6), Color(0xFF8FE0BA), Color(0xFF1E6043), Color(0xFF98D5B6),
        listOf(XpGreen, Color(0xFF26A69A), Color(0xFF42A5F5), Color(0xFFAB47BC), Gold),
    )
    ChestKind.BOTH -> ChestStyle(
        Color(0xFFEBDDFF), Color(0xFFC3A4F2), Color(0xFF5B3A8C), Color(0xFFD3BBFF),
        listOf(Color(0xFFEF5350), Color(0xFF42A5F5), Color(0xFFFFEB3B), Color(0xFF66BB6A), Color(0xFFAB47BC), Color(0xFFFF9800)),
    )
    ChestKind.FREEZE -> ChestStyle(
        Color(0xFFE3F5FF), Color(0xFF8FCDF2), Color(0xFF135C87), Color(0xFF9CD4F5),
        listOf(Color.White, Color(0xFFBBDEFB), Color(0xFF64B5F6), Color(0xFFB3E5FC), Color(0xFF90CAF9)),
    )
}

// Déroulé de l'animation, en millisecondes.
private const val END = 1_900f
private const val OPEN_AT = 850f

private fun part(t: Float, from: Float, to: Float): Float = ((t - from) / (to - from)).coerceIn(0f, 1f)

/**
 * Le popup « tu as gagné » du coffre surprise : le coffre tremble, s'ouvre, puis le gain en jaillit.
 * Animations coupées dans le téléphone : le résultat est montré directement.
 */
@Composable
fun ChestPopupDialog(popup: ChestPopup, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        ChestPopupContent(popup, onDismiss)
    }
}

@Composable
private fun ChestPopupContent(popup: ChestPopup, onDismiss: () -> Unit) {
    val off = animationsOff()
    val time = remember(popup) { Animatable(if (off) END else 0f) }
    LaunchedEffect(popup) {
        if (!off) time.animateTo(END, tween(END.toInt(), easing = LinearEasing))
    }
    val t = time.value
    val style = styleOf(popup.reward.kind)
    // Un effet de confettis acheté et équipé l'emporte sur les couleurs du type de gain.
    val equipped = LocalConfettiColors.current
    val classic = remember { Cosmetics.confettiColors("confetti_default").map { Color(it) } }
    val confetti = if (equipped == classic) style.confetti else equipped

    Box(
        Modifier
            .fillMaxSize()
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onDismiss),
        contentAlignment = Alignment.Center,
    ) {
        Card(
            Modifier
                .padding(horizontal = 28.dp, vertical = 24.dp)
                .widthIn(max = 320.dp)
                .graphicsLayer {
                    val s = 0.6f + 0.4f * EaseOutBack.transform(part(time.value, 0f, 300f))
                    scaleX = s
                    scaleY = s
                }
                // Un appui sur la carte elle-même ne ferme pas le popup.
                .pointerInput(Unit) { detectTapGestures { } }
                .testTag("chestPopup")
                .semantics { liveRegion = LiveRegionMode.Polite },
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
        ) {
            Column(Modifier.verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally) {
                Stage(popup.reward.kind, style, t)
                Column(
                    Modifier.fillMaxWidth().padding(start = 22.dp, end = 22.dp, top = 16.dp, bottom = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Result(popup, style, t)
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier.padding(top = 16.dp).fillMaxWidth().alpha(part(t, 1_400f, 1_700f)),
                    ) { Text(tr("Génial !", "Great!")) }
                }
            }
        }
        if (t >= OPEN_AT) {
            CompositionLocalProvider(LocalConfettiColors provides confetti) { Confetti("chest-${popup.reward}") }
        }
    }
}

/** Le haut du popup : rayons de lumière, coffre et médaillon du gain. */
@Composable
private fun Stage(kind: ChestKind, style: ChestStyle, t: Float) {
    Box(
        Modifier.fillMaxWidth().height(214.dp).clipToBounds().background(Brush.verticalGradient(listOf(style.stageTop, style.stageBottom))),
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val alpha = 0.55f * part(t, 900f, 1_200f)
            if (alpha == 0f) return@Canvas
            val center = Offset(size.width / 2, size.height / 2)
            val ray = PathParser().parsePathString("M0 0L-16 -200H16Z").toPath()
            translate(center.x, center.y) {
                scale(density, pivot = Offset.Zero) {
                    repeat(14) { i -> rotate(i * 360f / 14 + t / 60f, pivot = Offset.Zero) { drawPath(ray, Color.White, alpha = alpha) } }
                }
            }
        }
        Text(
            when (kind) {
                ChestKind.BOTH -> tr("JACKPOT", "JACKPOT")
                ChestKind.FREEZE -> tr("★ RARE ★", "★ RARE ★")
                else -> tr("COFFRE OUVERT", "CHEST OPENED")
            },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 14.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.85f))
                .padding(horizontal = 14.dp, vertical = 5.dp),
            color = style.accent,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
        )
        ChestDrawing(
            t,
            ice = kind == ChestKind.FREEZE,
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 8.dp).size(150.dp, 120.dp),
        )
        val rise = EaseOutBack.transform(part(t, 950f, 1_450f))
        Row(
            Modifier.align(Alignment.TopCenter).offset(y = 50.dp + 70.dp * (1f - rise)).scale(rise),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            when (kind) {
                ChestKind.GOLD -> CoinMedal(76)
                ChestKind.XP -> IconMedal(Icons.Filled.Bolt, XpGreen, 76)
                ChestKind.FREEZE -> IconMedal(Icons.Filled.AcUnit, IceBlue, 80)
                ChestKind.BOTH -> {
                    IconMedal(Icons.Filled.Bolt, XpGreen, 66)
                    CoinMedal(66)
                }
            }
        }
    }
}

@Composable
private fun CoinMedal(size: Int) {
    Box(Modifier.size(size.dp).shadow(6.dp, CircleShape).background(Gold, CircleShape), contentAlignment = Alignment.Center) {
        Box(Modifier.size((size * 0.76f).dp).background(GoldLight, CircleShape), contentAlignment = Alignment.Center) {
            Text("$", color = GoldDark, fontSize = (size * 0.5f).sp, lineHeight = (size * 0.6f).sp, fontWeight = FontWeight.Black)
        }
    }
}

@Composable
private fun IconMedal(icon: ImageVector, color: Color, size: Int) {
    Box(Modifier.size(size.dp).shadow(6.dp, CircleShape).background(color, CircleShape), contentAlignment = Alignment.Center) {
        Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size((size * 0.7f).dp))
    }
}

/** Le coffre, dessiné sur une grille de 150 × 120 : il tremble puis son couvercle bascule. */
@Composable
private fun ChestDrawing(t: Float, ice: Boolean, modifier: Modifier) {
    val dome = remember { PathParser().parsePathString("M17 62V50Q17 26 45 26h60q28 0 28 24v12z").toPath() }
    val straps = remember { PathParser().parsePathString("M33 62V29h12v33zM105 62V29h12v33z").toPath() }
    val body = if (ice) Color(0xFF4A8DB8) else Color(0xFFA8622F)
    val dark = if (ice) Color(0xFF2F6C94) else Color(0xFF7E451C)
    val metal = if (ice) Color(0xFFE3F5FF) else GoldLight
    Canvas(modifier) {
        val shaking = part(t, 200f, OPEN_AT)
        val wobble = if (shaking > 0f && shaking < 1f) (sin(shaking * PI * 8) * 9 * shaking).toFloat() else 0f
        val open = EaseOutBack.transform(part(t, OPEN_AT, 1_100f))
        scale(size.width / 150f, pivot = Offset.Zero) {
            oval(Color.Black.copy(alpha = 0.13f), 75f, 112f, 62f, 7f)
            rotate(wobble, pivot = Offset(75f, 112f)) {
                if (open > 0f) {
                    oval(Color(0xFF5A3010), 75f, 60f, 56f, 14f * open)
                    oval(Color(0xFFFFF3B0), 75f, 60f, 46f, 10f * open)
                }
                box(body, 17f, 60f, 116f, 50f, 8f)
                box(dark.copy(alpha = 0.55f), 17f, 92f, 116f, 18f, 8f)
                box(metal, 33f, 60f, 12f, 50f)
                box(metal, 105f, 60f, 12f, 50f)
                translate(0f, -14f * open) {
                    rotate(-38f * open, pivot = Offset(17f, 60f)) {
                        drawPath(dome, body)
                        drawPath(straps, metal)
                        box(dark, 15f, 55f, 120f, 9f, 4f)
                        box(metal, 64f, 50f, 22f, 24f, 5f)
                        drawCircle(dark, 4f, Offset(75f, 60f))
                        box(dark, 73.5f, 61f, 3f, 7f)
                    }
                }
            }
        }
    }
}

private fun DrawScope.box(color: Color, x: Float, y: Float, w: Float, h: Float, radius: Float = 0f) =
    drawRoundRect(color, Offset(x, y), Size(w, h), CornerRadius(radius))

private fun DrawScope.oval(color: Color, cx: Float, cy: Float, rx: Float, ry: Float) =
    drawOval(color, Offset(cx - rx, cy - ry), Size(rx * 2, ry * 2))

/** Le bas du popup : ce qui est gagné, en toutes lettres. Le chiffre défile. */
@Composable
private fun Result(popup: ChestPopup, style: ChestStyle, t: Float) {
    val reward = popup.reward
    val count = part(t, 1_100f, 1_700f)
    val xp = (reward.xp * count).roundToInt()
    val gold = (reward.gold * count).roundToInt()
    val dark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    Column(Modifier.alpha(part(t, 1_150f, 1_450f)), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            when (reward.kind) {
                ChestKind.GOLD -> tr("+$gold or", "+$gold gold")
                ChestKind.XP -> "+$xp XP"
                ChestKind.BOTH -> tr("Gros coffre !", "Big chest!")
                ChestKind.FREEZE -> tr("Gel de série !", "Streak freeze!")
            },
            color = if (dark) style.accentDark else style.accent,
            fontSize = 32.sp,
            lineHeight = 37.sp,
            fontWeight = FontWeight.Black,
            textAlign = TextAlign.Center,
        )
        if (reward.kind == ChestKind.BOTH) {
            Row(Modifier.padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Chip("+$xp XP")
                Chip(tr("+$gold or", "+$gold gold"))
            }
        }
        Text(
            when (reward.kind) {
                ChestKind.GOLD -> tr("De quoi te rapprocher d'une récompense.", "One step closer to a reward.")
                ChestKind.XP -> tr("Un bel élan vers le niveau suivant !", "A great push toward the next level!")
                ChestKind.BOTH -> tr("Les deux d'un coup, bravo !", "Both at once, well done!")
                ChestKind.FREEZE -> tr("Il protège ta série si tu manques un jour.", "It protects your streak if you miss a day.")
            },
            modifier = Modifier.padding(top = 6.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        when (reward.kind) {
            ChestKind.GOLD -> InfoLine {
                CoinMedal(18)
                Text(tr("Solde : ${popup.gold} or", "Balance: ${popup.gold} gold"), style = MaterialTheme.typography.labelLarge)
            }
            ChestKind.FREEZE -> InfoLine {
                Text(
                    tr("Gels en réserve : ${popup.freezes} / ${Streaks.MAX_FREEZES}", "Freezes in reserve: ${popup.freezes} / ${Streaks.MAX_FREEZES}"),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
            ChestKind.XP -> InfoLine {
                Text(tr("Niveau ${popup.level.level}", "Level ${popup.level.level}"), style = MaterialTheme.typography.labelLarge)
                val level = popup.level
                val before = (level.xpInLevel - reward.xp).coerceAtLeast(0)
                val shown = before + (level.xpInLevel - before) * part(t, 1_200f, END)
                LinearProgressIndicator(progress = { shown / level.xpForNext }, modifier = Modifier.width(120.dp))
            }
            ChestKind.BOTH -> Unit
        }
    }
}

@Composable
private fun Chip(text: String) {
    Text(
        text,
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHighest)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        fontWeight = FontWeight.Bold,
    )
}

@Composable
private fun InfoLine(content: @Composable () -> Unit) {
    Row(
        Modifier
            .padding(top = 12.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHighest)
            .padding(horizontal = 12.dp, vertical = 9.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) { content() }
}
