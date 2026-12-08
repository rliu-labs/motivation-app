/*
 * Sentier — appli de motivation personnelle.
 * Copyright (C) 2026 Les auteurs de Sentier
 * Licence GPL-3.0 ou ultérieure, voir le fichier LICENSE.
 */
package app.sentier.ui.celebrate

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.sentier.data.Cheer
import app.sentier.domain.CheerText
import app.sentier.domain.Cheers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharedFlow

/**
 * Petite pop-up de félicitations en haut de l'écran quand on valide une tâche ou une habitude :
 * message varié, points gagnés, disparition toute seule. Elle ne bloque rien (on peut continuer à
 * cocher) et chaque nouvelle validation remplace la précédente au lieu de s'empiler.
 */
@Composable
fun CheerHost(cheers: SharedFlow<Cheer>, modifier: Modifier = Modifier) {
    var shown by remember { mutableStateOf<Pair<Cheer, CheerText>?>(null) }
    var serial by remember { mutableIntStateOf(0) }
    var lastTitle by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(cheers) {
        cheers.collect { cheer ->
            val text = Cheers.pick(cheer, last = lastTitle)
            lastTitle = text.title
            shown = cheer to text
            serial++
        }
    }
    // Disparition automatique ; une nouvelle validation relance le compte à rebours.
    LaunchedEffect(serial) {
        val current = shown ?: return@LaunchedEffect
        delay(if (current.second.milestone) 3_600L else 2_300L)
        shown = null
    }

    Box(modifier.fillMaxWidth().statusBarsPadding().padding(top = 8.dp), contentAlignment = Alignment.TopCenter) {
        shown?.let { (cheer, text) ->
            CheerCard(cheer, text, serial, onDismiss = { shown = null })
            if (text.milestone) Confetti("cheer-$serial")
        }
    }
}

@Composable
private fun CheerCard(cheer: Cheer, text: CheerText, serial: Int, onDismiss: () -> Unit) {
    val off = animationsOff()
    val pop = remember(serial) { Animatable(if (off) 1f else 0.6f) }
    LaunchedEffect(serial) {
        if (!off) pop.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium))
    }
    val gain = cheer.gain
    Card(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .widthIn(max = 420.dp)
            .scale(pop.value)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onDismiss)
            .semantics { liveRegion = LiveRegionMode.Polite },
        colors = CardDefaults.cardColors(
            containerColor = if (text.milestone) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.primaryContainer,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(48.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surface.copy(alpha = 0.7f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    when {
                        text.milestone -> Icons.Filled.LocalFireDepartment
                        cheer.isTask -> Icons.Filled.TaskAlt
                        else -> Icons.Filled.EmojiEvents
                    },
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(text.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(text.subtitle, style = MaterialTheme.typography.bodySmall)
                Text(
                    Cheers.gainText(gain.xp, gain.gold),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}
