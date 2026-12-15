/*
 * Sentier — appli de motivation personnelle.
 * Copyright (C) 2026 Les auteurs de Sentier
 * Licence GPL-3.0 ou ultérieure, voir le fichier LICENSE.
 */
package app.sentier.domain

import java.time.LocalDate

/** Les cinq logos au choix. [key] sert de nom aux ressources et aux alias du manifeste. */
enum class AppLogo(val key: String) {
    DEFI("defi"),
    PAS("pas"),
    OBJECTIF("objectif"),
    BOOST("boost"),
    MOTIVA("motiva"),
}

/** Période de l'année, d'un jour à un autre (elle peut enjamber le Nouvel An). */
data class YearWindow(val startMonth: Int, val startDay: Int, val endMonth: Int, val endDay: Int) {
    fun contains(date: LocalDate): Boolean {
        val d = date.monthValue * 100 + date.dayOfMonth
        val start = startMonth * 100 + startDay
        val end = endMonth * 100 + endDay
        return if (start <= end) d in start..end else d >= start || d <= end
    }
}

/**
 * Habillage de l'icône. Les cinq paliers se débloquent avec le niveau et restent acquis ;
 * les saisons sont ouvertes à tous, pendant une période étendue autour de la fête.
 */
enum class IconStyle(val key: String, val minLevel: Int = 1, val window: YearWindow? = null) {
    BASE("base"),
    BRONZE("bronze", minLevel = AppIcons.LEVEL_BRONZE),
    ARGENT("argent", minLevel = AppIcons.LEVEL_ARGENT),
    OR("or", minLevel = AppIcons.LEVEL_OR),
    PLATINE("platine", minLevel = AppIcons.LEVEL_PLATINE),
    DIAMANT("diamant", minLevel = AppIcons.LEVEL_DIAMANT),
    NOEL("noel", window = YearWindow(12, 1, 1, 6)),
    HALLOWEEN("halloween", window = YearWindow(10, 15, 11, 3)),
    VALENTIN("valentin", window = YearWindow(2, 1, 2, 21)),
    ;

    val isSeason: Boolean get() = window != null
}

object AppIcons {
    const val LEVEL_BRONZE = 3
    const val LEVEL_ARGENT = 8
    const val LEVEL_OR = 15
    const val LEVEL_PLATINE = 25
    const val LEVEL_DIAMANT = 40

    /** Vrai si l'habillage peut être choisi aujourd'hui, au niveau [level]. */
    fun isAvailable(style: IconStyle, level: Int, today: LocalDate): Boolean {
        val window = style.window
        return if (window != null) window.contains(today) else level >= style.minLevel
    }

    /** Habillage à garder quand celui qui est choisi n'est plus disponible (saison terminée). */
    fun fallback(style: IconStyle, level: Int, today: LocalDate): IconStyle =
        if (isAvailable(style, level, today)) style else IconStyle.BASE

    fun styleName(style: IconStyle): String = when (style) {
        IconStyle.BASE -> tr("Classique", "Classic")
        IconStyle.BRONZE -> "Bronze"
        IconStyle.ARGENT -> tr("Argent", "Silver")
        IconStyle.OR -> tr("Or", "Gold")
        IconStyle.PLATINE -> tr("Platine", "Platinum")
        IconStyle.DIAMANT -> tr("Diamant", "Diamond")
        IconStyle.NOEL -> tr("Noël", "Christmas")
        IconStyle.HALLOWEEN -> "Halloween"
        IconStyle.VALENTIN -> tr("Saint-Valentin", "Valentine's Day")
    }

    /** Pourquoi un habillage n'est pas disponible. */
    fun lockedHint(style: IconStyle): String {
        val w = style.window
        return if (w != null) {
            tr("Du ${w.startDay}/${w.startMonth} au ${w.endDay}/${w.endMonth}", "From ${w.startMonth}/${w.startDay} to ${w.endMonth}/${w.endDay}")
        } else {
            tr("Niveau ${style.minLevel}", "Level ${style.minLevel}")
        }
    }
}
