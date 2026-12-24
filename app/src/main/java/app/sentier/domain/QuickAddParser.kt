/*
 * Sentier — appli de motivation personnelle.
 * Copyright (C) 2026 Les auteurs de Sentier
 * Licence GPL-3.0 ou ultérieure, voir le fichier LICENSE.
 */
package app.sentier.domain

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

/** Ce que la saisie rapide a compris : le titre, et si on les a écrits, le jour et l'heure (minutes depuis minuit). */
data class QuickTask(val title: String, val day: LocalDate? = null, val minute: Int? = null)

/**
 * Comprend « sport demain 18h » en français et en anglais. Seule la fin de la phrase est lue,
 * pour ne pas découper un titre comme « Lire Demain dès l'aube ».
 */
object QuickAddParser {
    private val time = Regex("""\s+(?:(?:à|a|at)\s+)?([01]?\d|2[0-3])\s*(?:h\s*([0-5]\d)?|:([0-5]\d))$""", RegexOption.IGNORE_CASE)
    private val inDays = Regex("""\s+(?:dans|in)\s+(\d{1,3})\s+(?:jours?|days?)$""", RegexOption.IGNORE_CASE)
    private val words: List<Pair<Regex, (LocalDate) -> LocalDate>> = buildList {
        fun word(pattern: String, to: (LocalDate) -> LocalDate) =
            add(Regex("""\s+(?:$pattern)$""", RegexOption.IGNORE_CASE) to to)
        word("après[- ]demain|apres[- ]demain") { it.plusDays(2) }
        word("demain|tomorrow") { it.plusDays(1) }
        word("aujourd['’]hui|today") { it }
        val days = listOf(
            "lundi|monday", "mardi|tuesday", "mercredi|wednesday", "jeudi|thursday",
            "vendredi|friday", "samedi|saturday", "dimanche|sunday",
        )
        days.forEachIndexed { i, names ->
            word(names) { it.with(TemporalAdjusters.next(DayOfWeek.of(i + 1))) }
        }
    }

    fun parse(text: String, today: LocalDate): QuickTask {
        var rest = text.trim()
        var day: LocalDate? = null
        var minute: Int? = null
        // Le jour et l'heure peuvent être écrits dans les deux ordres.
        repeat(2) {
            if (minute == null) {
                time.find(rest)?.let { m ->
                    minute = m.groupValues[1].toInt() * 60 + (m.groupValues[2].ifEmpty { m.groupValues[3] }.toIntOrNull() ?: 0)
                    rest = rest.substring(0, m.range.first).trimEnd()
                }
            }
            if (day == null) {
                val relative = inDays.find(rest)
                if (relative != null) {
                    day = today.plusDays(relative.groupValues[1].toLong())
                    rest = rest.substring(0, relative.range.first).trimEnd()
                } else {
                    for ((regex, to) in words) {
                        val m = regex.find(rest) ?: continue
                        day = to(today)
                        rest = rest.substring(0, m.range.first).trimEnd()
                        break
                    }
                }
            }
        }
        return if (rest.isBlank()) QuickTask(text.trim()) else QuickTask(rest, day, minute)
    }
}
