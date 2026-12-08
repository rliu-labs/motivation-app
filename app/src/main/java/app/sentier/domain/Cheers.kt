/*
 * Sentier — appli de motivation personnelle.
 * Copyright (C) 2026 Les auteurs de Sentier
 * Licence GPL-3.0 ou ultérieure, voir le fichier LICENSE.
 */
package app.sentier.domain

import app.sentier.data.Cheer
import kotlin.random.Random

/** Texte de la pop-up de félicitations. */
data class CheerText(val title: String, val subtitle: String, val milestone: Boolean)

/**
 * Messages d'encouragement quand on valide une tâche ou une habitude : variés, jamais deux fois
 * le même de suite si le hasard le permet, et plus festifs aux paliers (bonus de la journée).
 * Calculés ici, sans Android, pour être testés facilement.
 */
object Cheers {
    private val taskTitles = listOf(
        "Bravo !" to "Well done!",
        "Une de moins !" to "One less!",
        "Bien joué !" to "Nice one!",
        "Tu avances !" to "You're moving!",
        "Efficace !" to "Efficient!",
        "Chapeau !" to "Hats off!",
        "Excellent !" to "Excellent!",
        "Dans le mille !" to "Nailed it!",
    )

    private val habitTitles = listOf(
        "Belle régularité !" to "Great consistency!",
        "Bon réflexe !" to "Good habit!",
        "Tu tiens le rythme !" to "You're keeping the pace!",
        "Une brique de plus !" to "One more brick!",
        "C'est comme ça qu'on progresse !" to "That's how progress happens!",
        "Super, continue !" to "Super, keep going!",
    )

    /** Choisit le message ; [last] est le titre précédent, pour ne pas le répéter. */
    fun pick(cheer: Cheer, random: Random = Random, last: String? = null): CheerText {
        val gain = cheer.gain
        if (gain.bonusXp > 0) {
            return CheerText(
                title = tr("Journée productive ! 🔥", "Productive day! 🔥"),
                subtitle = tr(
                    "Plus de ${GameRules.BONUS_AFTER_TASKS} tâches aujourd'hui : bonus de +${gain.bonusXp} XP !",
                    "More than ${GameRules.BONUS_AFTER_TASKS} tasks today: +${gain.bonusXp} XP bonus!",
                ),
                milestone = true,
            )
        }
        val pool = if (cheer.isTask) taskTitles else habitTitles
        val titles = pool.map { tr(it.first, it.second) }.filter { it != last }.ifEmpty { pool.map { tr(it.first, it.second) } }
        val title = titles[random.nextInt(titles.size)]
        val subtitle = when {
            cheer.isTask && cheer.doneToday == GameRules.BONUS_AFTER_TASKS -> tr(
                "« ${cheer.name} » : ${cheer.doneToday} tâches aujourd'hui. Encore une et c'est le bonus !",
                "“${cheer.name}”: ${cheer.doneToday} tasks today. One more and you get the bonus!",
            )
            cheer.isTask && cheer.doneToday == 1 -> tr(
                "« ${cheer.name} » : le premier pas du jour, c'est le plus important.",
                "“${cheer.name}”: the first step of the day is the most important.",
            )
            cheer.isTask && cheer.doneToday >= 2 -> tr(
                "« ${cheer.name} » : déjà ${cheer.doneToday} tâches aujourd'hui.",
                "“${cheer.name}”: already ${cheer.doneToday} tasks today.",
            )
            cheer.isTask -> tr("« ${cheer.name} » est faite.", "“${cheer.name}” is done.")
            cheer.doneToday >= 2 -> tr(
                "${cheer.name} : ${cheer.doneToday} habitudes validées aujourd'hui.",
                "${cheer.name}: ${cheer.doneToday} habits done today.",
            )
            else -> tr("${cheer.name} : chaque jour compte.", "${cheer.name}: every day counts.")
        }
        return CheerText(title, subtitle, milestone = false)
    }

    /** « +20 XP · +4 or ». */
    fun gainText(xp: Int, gold: Int): String =
        if (gold > 0) tr("+$xp XP · +$gold or", "+$xp XP · +$gold gold") else "+$xp XP"
}
