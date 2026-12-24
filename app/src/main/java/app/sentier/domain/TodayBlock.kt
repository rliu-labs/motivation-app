/*
 * Sentier — appli de motivation personnelle.
 * Copyright (C) 2026 Les auteurs de Sentier
 * Licence GPL-3.0 ou ultérieure, voir le fichier LICENSE.
 */
package app.sentier.domain

/** Les blocs facultatifs de l'écran « Aujourd'hui ». [id] est enregistré dans les réglages. */
enum class TodayBlock(val id: String) {
    STEPS("steps"), MOOD("mood"), TOP3("top3"), CHEST("chest"), ROUTINES("routines"), FOCUS("focus");

    val label: String
        get() = when (this) {
            STEPS -> tr("Pas", "Steps")
            MOOD -> tr("Humeur du jour", "Mood of the day")
            TOP3 -> tr("Mon Top 3", "My Top 3")
            CHEST -> tr("Coffre surprise", "Surprise chest")
            ROUTINES -> tr("Routines du matin et du soir", "Morning and evening routines")
            FOCUS -> tr("Séance de concentration", "Focus session")
        }
}
