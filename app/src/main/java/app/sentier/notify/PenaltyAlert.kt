/*
 * Sentier — appli de motivation personnelle.
 * Copyright (C) 2026 Les auteurs de Sentier
 * Licence GPL-3.0 ou ultérieure, voir le fichier LICENSE.
 */
package app.sentier.notify

import app.sentier.SentierApplication
import app.sentier.data.AppliedPenalty
import app.sentier.data.PenaltyRepository
import app.sentier.domain.tr

/** Applique les pénalités des jours écoulés et les annonce (une fois par jour, à l'ouverture ou en tâche de fond). */
object PenaltyAlert {
    /** Titre et texte de l'annonce, ou null s'il n'y a rien de nouveau. */
    fun message(applied: List<AppliedPenalty>): Pair<String, String>? {
        if (applied.isEmpty()) return null
        val xp = applied.sumOf { it.xp }
        val gold = applied.sumOf { it.gold }
        val total = ReminderContent.lossText(xp, gold)
        return if (applied.size == 1) {
            val p = applied.first()
            tr("Journée sous le minimum", "Day under the minimum") to
                tr(
                    "Hier : ${p.done} tâche(s) sur ${p.required}. Perdu : $total. Une bonne journée aujourd'hui rattrape tout !",
                    "Yesterday: ${p.done} of ${p.required} tasks. Lost: $total. A good day today makes up for it!",
                )
        } else {
            tr("${applied.size} journées sous le minimum", "${applied.size} days under the minimum") to
                tr("Perdu en tout : $total. Une bonne journée aujourd'hui rattrape tout !", "Lost in total: $total. A good day today makes up for it!")
        }
    }

    /** Examine les jours écoulés, retire ce qui est dû, note le dernier jour examiné et annonce. */
    suspend fun check(app: SentierApplication) {
        val settings = app.settings.currentPenalties()
        if (!settings.on) return
        val repo = PenaltyRepository(app.database.gameDao(), app.database.taskDao(), app.game)
        val run = repo.settle(settings, app.settings.penaltySettledThrough())
        app.settings.setPenaltySettledThrough(run.settledThrough)
        message(run.applied)?.let { (title, text) -> Notifier.showPenalty(app, title, text) }
    }
}
