/*
 * Sentier — appli de motivation personnelle.
 * Copyright (C) 2026 Les auteurs de Sentier
 * Licence GPL-3.0 ou ultérieure, voir le fichier LICENSE.
 */
package app.sentier.domain

import kotlin.random.Random

/** Ce que contient un coffre surprise. */
enum class ChestKind { GOLD, XP, BOTH, FREEZE }

data class ChestReward(val kind: ChestKind, val xp: Int, val gold: Int)

/** État du coffre du jour : [done] actions faites sur [needed] pour le débloquer. */
data class ChestState(val done: Int = 0, val needed: Int = Chest.ACTIONS_NEEDED, val opened: Boolean = false) {
    val ready: Boolean get() = !opened && done >= needed
}

/**
 * Le coffre surprise : un par jour, qui se débloque après quelques tâches ou habitudes faites.
 * Le contenu est tiré au hasard mais fixé pour la journée (le relancer l'appli ne le change pas).
 */
object Chest {
    const val ACTIONS_NEEDED = 3

    fun roll(day: Long, freezeAllowed: Boolean = true): ChestReward {
        val random = Random(day * 7919 + 13)
        val roll = random.nextInt(100)
        return when {
            roll < 45 -> ChestReward(ChestKind.GOLD, 0, random.nextInt(10, 31))
            roll < 85 -> ChestReward(ChestKind.XP, random.nextInt(15, 41), 0)
            roll < 95 || !freezeAllowed -> ChestReward(ChestKind.BOTH, 25, 25)
            else -> ChestReward(ChestKind.FREEZE, 0, 0)
        }
    }

    fun describe(r: ChestReward): String = when (r.kind) {
        ChestKind.GOLD -> tr("+${r.gold} or", "+${r.gold} gold")
        ChestKind.XP -> "+${r.xp} XP"
        ChestKind.BOTH -> tr("Gros coffre ! +${r.xp} XP et +${r.gold} or", "Big chest! +${r.xp} XP and +${r.gold} gold")
        ChestKind.FREEZE -> tr("Rare : un gel de série offert ! ❄️", "Rare: a free streak freeze! ❄️")
    }
}
