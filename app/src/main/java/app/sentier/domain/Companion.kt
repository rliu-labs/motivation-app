/*
 * Sentier — appli de motivation personnelle.
 * Copyright (C) 2026 Les auteurs de Sentier
 * Licence GPL-3.0 ou ultérieure, voir le fichier LICENSE.
 */
package app.sentier.domain

/** Les étapes de croissance du compagnon, selon le niveau du joueur. */
enum class CompanionStage(val minLevel: Int) {
    EGG(1), BABY(3), YOUNG(8), ADULT(15), LEGEND(25);

    val label: String
        get() = when (this) {
            EGG -> tr("Œuf", "Egg")
            BABY -> tr("Bébé", "Baby")
            YOUNG -> tr("Jeune", "Young")
            ADULT -> tr("Adulte", "Grown-up")
            LEGEND -> tr("Légendaire", "Legendary")
        }

    /** L'étape suivante, ou null à la dernière. */
    val next: CompanionStage? get() = entries.getOrNull(ordinal + 1)

    companion object {
        fun of(level: Int): CompanionStage = entries.last { level >= it.minLevel }
    }
}

/** L'humeur du compagnon, selon l'avancement de la journée. */
enum class CompanionMood {
    SLEEPY, HAPPY, STAR;

    companion object {
        /** [done] actions faites sur [total] prévues aujourd'hui. */
        fun of(done: Int, total: Int): CompanionMood = when {
            total > 0 && done >= total -> STAR
            done > 0 -> HAPPY
            else -> SLEEPY
        }
    }
}

object Companion {
    const val DEFAULT_NAME = "Pépin"
    const val MAX_NAME = 16

    fun cleanName(raw: String): String = raw.trim().take(MAX_NAME).ifBlank { DEFAULT_NAME }

    /** Une phrase du compagnon ; [seed] fait varier le choix à chaque appui. */
    fun says(mood: CompanionMood, name: String, seed: Int): String {
        val lines = when (mood) {
            CompanionMood.SLEEPY -> listOf(
                tr("Je dors encore… une petite tâche pour me réveiller ?", "Still sleepy… one small task to wake me up?"),
                tr("Un petit pas suffit pour commencer la journée !", "One small step is enough to start the day!"),
                tr("$name t'attend, on s'y met quand tu veux.", "$name is waiting, let's start whenever you like."),
            )
            CompanionMood.HAPPY -> listOf(
                tr("Super, on avance ! Continue comme ça.", "Great, we're moving! Keep it up."),
                tr("Je me sens plus fort à chaque action.", "I feel stronger with every action."),
                tr("Bravo, $name est fier de toi !", "Well done, $name is proud of you!"),
            )
            CompanionMood.STAR -> listOf(
                tr("Tout est fait ! Quelle journée !", "All done! What a day!"),
                tr("Je brille grâce à toi ! ✨", "I'm shining thanks to you! ✨"),
                tr("Mission accomplie, repose-toi bien.", "Mission accomplished, get some rest."),
            )
        }
        return lines[Math.floorMod(seed, lines.size)]
    }
}
