/*
 * Sentier — appli de motivation personnelle.
 * Copyright (C) 2026 Les auteurs de Sentier
 * Licence GPL-3.0 ou ultérieure, voir le fichier LICENSE.
 */
package app.sentier.domain

import java.time.DayOfWeek
import java.time.LocalDate

/**
 * Réglages des pénalités de fin de journée. Désactivées par défaut : tant que l'interrupteur
 * est éteint, rien n'est jamais retiré.
 */
data class PenaltySettings(
    val on: Boolean = false,
    /** Nombre de tâches à faire par jour pour éviter la pénalité. */
    val minTasks: Int = DEFAULT_MIN_TASKS,
    /** XP perdue par tâche manquante. */
    val xpPerMissing: Int = DEFAULT_XP,
    /** Or perdu par tâche manquante. */
    val goldPerMissing: Int = DEFAULT_GOLD,
    /** Perte maximale d'XP en une journée. */
    val maxXp: Int = DEFAULT_MAX_XP,
    /** Perte maximale d'or en une journée. */
    val maxGold: Int = DEFAULT_MAX_GOLD,
    /** Jours de repos de la semaine (1 = lundi … 7 = dimanche) : ni pénalité ni alerte. */
    val restDays: Set<Int> = setOf(DayOfWeek.SUNDAY.value),
    /** Mode pause (vacances, maladie) : ni pénalité ni alerte. */
    val paused: Boolean = false,
    /** Premier jour où une pénalité peut tomber (jour de l'activation, jamais rétroactif). */
    val startDay: Long = 0L,
) {
    /** Vrai si [date] est un jour de repos ou si la pause est active. */
    fun isOff(date: LocalDate): Boolean = paused || date.dayOfWeek.value in restDays

    companion object {
        const val DEFAULT_MIN_TASKS = 3
        const val DEFAULT_XP = 10
        const val DEFAULT_GOLD = 2
        const val DEFAULT_MAX_XP = 30
        const val DEFAULT_MAX_GOLD = 6
        val XP_RANGE = 0..20
        val GOLD_RANGE = 0..5
        val MAX_XP_RANGE = 0..100
        val MAX_GOLD_RANGE = 0..25
        val MIN_TASKS_RANGE = 1..10

        /** Ramène chaque valeur dans sa plage permise. */
        fun PenaltySettings.sanitized() = copy(
            minTasks = minTasks.coerceIn(MIN_TASKS_RANGE),
            xpPerMissing = xpPerMissing.coerceIn(XP_RANGE),
            goldPerMissing = goldPerMissing.coerceIn(GOLD_RANGE),
            maxXp = maxXp.coerceIn(MAX_XP_RANGE),
            maxGold = maxGold.coerceIn(MAX_GOLD_RANGE),
            restDays = restDays.filter { it in 1..7 }.toSet(),
        )

        fun restMask(days: Set<Int>): Int = days.filter { it in 1..7 }.fold(0) { m, d -> m or (1 shl (d - 1)) }
        fun restFromMask(mask: Int): Set<Int> = (1..7).filter { mask and (1 shl (it - 1)) != 0 }.toSet()
    }
}

/** Perte du jour : [xp] et [gold] sont positifs (ce qui est retiré). */
data class PenaltyLoss(val missing: Int, val xp: Int, val gold: Int) {
    val any: Boolean get() = xp > 0 || gold > 0
}

object Penalties {
    /**
     * Nombre de tâches attendues ce jour-là : le minimum réglé, mais jamais plus que ce qui était prévu
     * ([planned] = tâches faites + tâches encore à faire pour ce jour). Sans rien de prévu, rien n'est attendu.
     */
    fun required(settings: PenaltySettings, planned: Int): Int = minOf(settings.minTasks, planned.coerceAtLeast(0))

    /** Ce que coûte une journée avec [done] tâches faites sur [planned] prévues (avant les plafonds du niveau et de l'or). */
    fun loss(settings: PenaltySettings, done: Int, planned: Int): PenaltyLoss {
        val missing = (required(settings, planned) - done).coerceAtLeast(0)
        return PenaltyLoss(
            missing = missing,
            xp = minOf(missing * settings.xpPerMissing, settings.maxXp),
            gold = minOf(missing * settings.goldPerMissing, settings.maxGold),
        )
    }

    /**
     * Applique les garde-fous : on ne perd jamais de niveau ([xpInLevel] est l'XP déjà gagnée dans le niveau actuel)
     * et l'or ne passe jamais sous zéro ([gold] en réserve).
     */
    fun capped(loss: PenaltyLoss, xpInLevel: Int, gold: Int): PenaltyLoss =
        loss.copy(xp = minOf(loss.xp, xpInLevel.coerceAtLeast(0)), gold = minOf(loss.gold, gold.coerceAtLeast(0)))
}
