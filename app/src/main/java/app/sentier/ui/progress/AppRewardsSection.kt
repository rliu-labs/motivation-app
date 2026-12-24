/*
 * Sentier — appli de motivation personnelle.
 * Copyright (C) 2026 Les auteurs de Sentier
 * Licence GPL-3.0 ou ultérieure, voir le fichier LICENSE.
 */
package app.sentier.ui.progress

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.Palette
import app.sentier.domain.CompanionMood
import app.sentier.domain.CompanionStage
import app.sentier.domain.Cosmetic
import app.sentier.domain.CosmeticKind
import app.sentier.domain.Cosmetics
import app.sentier.domain.Equipped
import app.sentier.domain.tr
import app.sentier.ui.common.SectionHeader
import app.sentier.ui.today.CompanionView

/** Récompenses de l'appli (thèmes, icônes de profil, confettis), achetées avec l'or. */
@Composable
fun AppRewardsSection(
    gold: Int,
    owned: Set<Int>,
    equipped: Equipped,
    onBuy: (Cosmetic) -> Unit,
    onEquip: (Cosmetic) -> Unit,
) {
    var buying by remember { mutableStateOf<Cosmetic?>(null) }
    SectionHeader(tr("Récompenses de l'appli", "App rewards"))
    Text(
        tr("Change l'allure de Défi du Jour avec ton or : thèmes, icônes de profil, confettis et accessoires du compagnon.", "Change how Défi du Jour looks with your gold: themes, profile icons, confetti and companion accessories."),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 20.dp),
    )
    for (kind in CosmeticKind.entries) {
        Text(
            when (kind) {
                CosmeticKind.THEME -> tr("Thèmes de couleurs", "Colour themes")
                CosmeticKind.AVATAR -> tr("Icônes de profil", "Profile icons")
                CosmeticKind.CONFETTI -> tr("Effets de confettis", "Confetti effects")
                CosmeticKind.ACCESSORY -> tr("Accessoires du compagnon", "Companion accessories")
            },
            style = MaterialTheme.typography.titleSmall,
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp),
        )
        for (item in Cosmetics.of(kind)) {
            val mine = item.cost == 0 || item.id in owned
            val on = item.key == when (kind) {
                CosmeticKind.THEME -> equipped.theme.key
                CosmeticKind.AVATAR -> equipped.avatar.key
                CosmeticKind.CONFETTI -> equipped.confetti.key
                CosmeticKind.ACCESSORY -> equipped.accessory.key
            }
            ListItem(
                headlineContent = { Text(item.name) },
                supportingContent = { if (!mine) Text(tr("${item.cost} or", "${item.cost} gold")) },
                leadingContent = {
                    Box(
                        Modifier.size(40.dp).clip(CircleShape).background(Color(item.color).copy(alpha = if (kind == CosmeticKind.AVATAR || kind == CosmeticKind.ACCESSORY) 0.18f else 1f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        when (kind) {
                            CosmeticKind.AVATAR -> Icon(GameIcons.of(item.icon), contentDescription = null, tint = Color(item.color))
                            CosmeticKind.THEME -> Icon(Icons.Filled.Palette, contentDescription = null, tint = Color.White)
                            CosmeticKind.CONFETTI -> Icon(Icons.Filled.Celebration, contentDescription = null, tint = Color.White)
                            // Aperçu sur un compagnon jeune.
                            CosmeticKind.ACCESSORY -> CompanionView(CompanionStage.YOUNG, CompanionMood.HAPPY, item.name, 36.dp, accessory = item.key)
                        }
                    }
                },
                trailingContent = {
                    when {
                        on -> Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            Text(tr(" Équipé", " Equipped"), color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
                        }
                        mine -> OutlinedButton(onClick = { onEquip(item) }) { Text(tr("Équiper", "Equip")) }
                        else -> FilledTonalButton(onClick = { buying = item }, enabled = gold >= item.cost) { Text(tr("Acheter", "Buy")) }
                    }
                },
            )
        }
    }
    buying?.let { item ->
        AlertDialog(
            onDismissRequest = { buying = null },
            title = { Text(tr("Acheter « ${item.name} » ?", "Buy “${item.name}”?")) },
            text = { Text(tr("Cela coûte ${item.cost} or. Il t'en restera ${gold - item.cost}. Il sera équipé tout de suite.", "It costs ${item.cost} gold. You will have ${gold - item.cost} left. It will be equipped right away.")) },
            confirmButton = { TextButton(onClick = { onBuy(item); buying = null }) { Text(tr("Acheter", "Buy")) } },
            dismissButton = { TextButton(onClick = { buying = null }) { Text(tr("Plus tard", "Later")) } },
        )
    }
}
