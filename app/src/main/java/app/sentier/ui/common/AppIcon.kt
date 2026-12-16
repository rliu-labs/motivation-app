/*
 * Sentier — appli de motivation personnelle.
 * Copyright (C) 2026 Les auteurs de Sentier
 * Licence GPL-3.0 ou ultérieure, voir le fichier LICENSE.
 */
package app.sentier.ui.common

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import app.sentier.R
import app.sentier.domain.AppIcons
import app.sentier.domain.AppLogo
import app.sentier.domain.IconStyle
import java.time.LocalDate

/**
 * Icône et nom de l'appli sur l'écran d'accueil : un logo et un habillage (palier ou saison).
 * Chaque combinaison est un « alias » du manifeste ; un seul est activé à la fois. Aucune donnée n'est
 * touchée : seul le raccourci de lancement change. Le choix est lu dans l'état des composants.
 */
object AppIconSetting {
    private fun alias(logo: AppLogo, style: IconStyle): String =
        "app.sentier.launcher." + logo.key.replaceFirstChar { it.uppercase() } + style.key.replaceFirstChar { it.uppercase() } + "Alias"

    private fun component(context: Context, logo: AppLogo, style: IconStyle) =
        ComponentName(context.packageName, alias(logo, style))

    private fun isEnabled(context: Context, logo: AppLogo, style: IconStyle): Boolean =
        when (context.packageManager.getComponentEnabledSetting(component(context, logo, style))) {
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED -> true
            PackageManager.COMPONENT_ENABLED_STATE_DEFAULT -> logo == AppLogo.DEFI && style == IconStyle.BASE
            else -> false
        }

    /** Choix actuel ; « Défi du Jour » classique si rien n'est activé. */
    fun current(context: Context): Pair<AppLogo, IconStyle> {
        runCatching {
            for (logo in AppLogo.entries) for (style in IconStyle.entries) {
                if (isEnabled(context, logo, style)) return logo to style
            }
        }
        return AppLogo.DEFI to IconStyle.BASE
    }

    /** Active le nouvel alias avant de désactiver les autres, pour ne jamais être sans icône. */
    fun set(context: Context, logo: AppLogo, style: IconStyle) {
        val pm = context.packageManager
        val (curLogo, curStyle) = current(context)
        pm.setComponentEnabledSetting(
            component(context, logo, style), PackageManager.COMPONENT_ENABLED_STATE_ENABLED, PackageManager.DONT_KILL_APP,
        )
        if (curLogo != logo || curStyle != style) {
            pm.setComponentEnabledSetting(
                component(context, curLogo, curStyle), PackageManager.COMPONENT_ENABLED_STATE_DISABLED, PackageManager.DONT_KILL_APP,
            )
        }
    }

    /** Quand une saison est finie, l'icône revient à la version classique du même logo. */
    fun expireSeason(context: Context, today: LocalDate = LocalDate.now()) {
        runCatching {
            val (logo, style) = current(context)
            val ok = AppIcons.fallback(style, Int.MAX_VALUE, today)
            if (ok != style) set(context, logo, ok)
        }
    }

    fun labelRes(logo: AppLogo): Int = when (logo) {
        AppLogo.DEFI -> R.string.launcher_defi
        AppLogo.PAS -> R.string.launcher_pas
        AppLogo.OBJECTIF -> R.string.launcher_objectif
        AppLogo.BOOST -> R.string.launcher_boost
        AppLogo.MOTIVA -> R.string.launcher_motiva
    }
}

/** Aperçu rond d'une icône, comme sur l'écran d'accueil. */
@Composable
fun AppIconPreview(logo: AppLogo, style: IconStyle, size: Dp, modifier: Modifier = Modifier) {
    val key = "${logo.key}_${style.key}"
    val (start, end) = AppIconArt.background.getValue(key)
    Box(
        modifier
            .size(size)
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(Color(start), Color(end)))),
        contentAlignment = Alignment.Center,
    ) {
        // Le motif est dessiné sur 108 unités dont seules les 72 du centre se voient sur l'écran d'accueil.
        Image(
            painterResource(AppIconArt.foreground.getValue(key)),
            contentDescription = null,
            modifier = Modifier.requiredSize(size * 1.5f),
        )
    }
}
