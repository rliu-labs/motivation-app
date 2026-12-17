/*
 * Sentier — appli de motivation personnelle.
 * Copyright (C) 2026 Les auteurs de Sentier
 * Licence GPL-3.0 ou ultérieure, voir le fichier LICENSE.
 */
package app.sentier.domain

/** Les cinq humeurs possibles, de 1 à 5. */
object Moods {
    const val MIN = 1
    const val MAX = 5

    private val emojis = listOf("😞", "😕", "😐", "🙂", "😄")

    fun emoji(level: Int): String = emojis[level.coerceIn(MIN, MAX) - 1]

    fun label(level: Int): String = when (level.coerceIn(MIN, MAX)) {
        1 -> tr("Très dur", "Very hard")
        2 -> tr("Bof", "Meh")
        3 -> tr("Correct", "Okay")
        4 -> tr("Bien", "Good")
        else -> tr("Super", "Great")
    }

    /** Une humeur de 4 ou 5 est une « bonne journée ». */
    fun isGood(level: Int): Boolean = level >= 4
}

/** Moyenne d'une mesure (pas ou heures de sommeil) selon l'humeur du jour, avec le nombre de jours comptés. */
data class MoodAverage(val goodDays: Double, val goodCount: Int, val otherDays: Double, val otherCount: Int) {
    /** Assez de jours des deux côtés pour comparer sans raconter n'importe quoi. */
    val comparable: Boolean get() = goodCount >= MIN_DAYS && otherCount >= MIN_DAYS

    companion object { const val MIN_DAYS = 3 }
}

/** Croise l'humeur avec les pas et le sommeil, jour par jour (clés = jours epoch). */
/** Part des jours où une habitude est faite, les bonnes journées (humeur 4-5) contre les autres jours notés. */
data class MoodRate(val goodRate: Double, val goodCount: Int, val otherRate: Double, val otherCount: Int) {
    val comparable: Boolean get() = goodCount >= MoodAverage.MIN_DAYS && otherCount >= MoodAverage.MIN_DAYS

    /** Écart en points de pourcentage (positif : l'habitude va avec les bonnes journées). */
    val gap: Double get() = goodRate - otherRate
}

object MoodInsights {
    /** Comme [compare], mais un jour sans valeur compte pour 0 (utile pour « tâches faites par jour »). */
    fun compareAll(moods: Map<Long, Int>, values: Map<Long, Double>): MoodAverage {
        val good = mutableListOf<Double>()
        val other = mutableListOf<Double>()
        for ((day, level) in moods) {
            val v = values[day] ?: 0.0
            if (Moods.isGood(level)) good += v else other += v
        }
        return MoodAverage(good.averageOrZero(), good.size, other.averageOrZero(), other.size)
    }

    /** Pour chaque jour noté à partir de [since], l'habitude est-elle faite ? Compare les bonnes journées aux autres. */
    fun rate(moods: Map<Long, Int>, since: Long, isDone: (Long) -> Boolean): MoodRate {
        var good = 0; var goodDone = 0; var other = 0; var otherDone = 0
        for ((day, level) in moods) {
            if (day < since) continue
            val done = isDone(day)
            if (Moods.isGood(level)) { good++; if (done) goodDone++ } else { other++; if (done) otherDone++ }
        }
        return MoodRate(
            if (good == 0) 0.0 else goodDone.toDouble() / good, good,
            if (other == 0) 0.0 else otherDone.toDouble() / other, other,
        )
    }

    /** Moyenne de [values] les « bonnes » journées (humeur 4-5) contre les autres jours notés. */
    fun compare(moods: Map<Long, Int>, values: Map<Long, Double>): MoodAverage {
        val good = mutableListOf<Double>()
        val other = mutableListOf<Double>()
        for ((day, level) in moods) {
            val v = values[day]?.takeIf { it > 0.0 } ?: continue
            if (Moods.isGood(level)) good += v else other += v
        }
        return MoodAverage(good.averageOrZero(), good.size, other.averageOrZero(), other.size)
    }

    /** Humeur moyenne des jours de [days] notés, ou 0 si aucun. */
    fun average(moods: Map<Long, Int>, days: LongRange): Double =
        days.mapNotNull { moods[it] }.map { it.toDouble() }.averageOrZero()

    private fun List<Double>.averageOrZero(): Double = if (isEmpty()) 0.0 else sum() / size
}
