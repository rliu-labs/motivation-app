/*
 * Sentier — appli de motivation personnelle.
 * Copyright (C) 2026 Les auteurs de Sentier
 * Licence GPL-3.0 ou ultérieure, voir le fichier LICENSE.
 */
package app.sentier.ui.common

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import app.sentier.R

/**
 * Icône et nom de l'appli sur l'écran d'accueil. Chaque choix est un « alias » du manifeste ; un seul est
 * activé à la fois. Aucune donnée n'est touchée : seul le raccourci de lancement change.
 */
enum class AppIcon(val alias: String, val iconRes: Int, val labelRes: Int) {
    DEFI("DefiAlias", R.mipmap.ic_launcher_defi, R.string.launcher_defi),
    PAS("PasAPasAlias", R.mipmap.ic_launcher_pas, R.string.launcher_pas),
    OBJECTIF("ObjectifAlias", R.mipmap.ic_launcher_objectif, R.string.launcher_objectif),
    BOOST("BoostAlias", R.mipmap.ic_launcher_boost, R.string.launcher_boost),
    MOTIVA("MotivaAlias", R.mipmap.ic_launcher_motiva, R.string.launcher_motiva);

    private fun component(context: Context) = ComponentName(context.packageName, "app.sentier.launcher.$alias")

    private fun isEnabled(context: Context): Boolean =
        when (context.packageManager.getComponentEnabledSetting(component(context))) {
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED -> true
            PackageManager.COMPONENT_ENABLED_STATE_DEFAULT -> this == DEFI
            else -> false
        }

    companion object {
        /** Choix actuel ; « Défi du Jour » si rien d'autre n'est activé. */
        fun current(context: Context): AppIcon = entries.firstOrNull { it.isEnabled(context) } ?: DEFI

        /** Active le nouvel alias avant de désactiver les autres, pour ne jamais être sans icône. */
        fun set(context: Context, choice: AppIcon) {
            val pm = context.packageManager
            pm.setComponentEnabledSetting(
                choice.component(context), PackageManager.COMPONENT_ENABLED_STATE_ENABLED, PackageManager.DONT_KILL_APP,
            )
            for (other in entries) if (other != choice) {
                pm.setComponentEnabledSetting(
                    other.component(context), PackageManager.COMPONENT_ENABLED_STATE_DISABLED, PackageManager.DONT_KILL_APP,
                )
            }
        }
    }
}
