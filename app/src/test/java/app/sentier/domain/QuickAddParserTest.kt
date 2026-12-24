/*
 * Sentier — appli de motivation personnelle.
 * Copyright (C) 2026 Les auteurs de Sentier
 * Licence GPL-3.0 ou ultérieure, voir le fichier LICENSE.
 */
package app.sentier.domain

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class QuickAddParserTest {
    private val today = LocalDate.of(2026, 12, 24) // un jeudi

    private fun parse(s: String) = QuickAddParser.parse(s, today)

    @Test
    fun readsDayAndTimeAtTheEnd() {
        assertEquals(QuickTask("sport", today.plusDays(1), 18 * 60), parse("sport demain 18h"))
        assertEquals(QuickTask("sport", today.plusDays(1), 18 * 60 + 30), parse("sport à 18:30 demain"))
        assertEquals(QuickTask("Appeler Sam", today.plusDays(4)), parse("Appeler Sam lundi"))
        assertEquals(QuickTask("Loyer", today.plusDays(10)), parse("Loyer dans 10 jours"))
        assertEquals(QuickTask("Courses", today.plusDays(2), 9 * 60), parse("Courses après-demain à 9 h"))
        assertEquals(QuickTask("Run", today.plusDays(1), 7 * 60), parse("Run tomorrow at 7h"))
    }

    @Test
    fun leavesOtherTitlesAlone() {
        assertEquals(QuickTask("Lire Demain dès l'aube"), parse("Lire Demain dès l'aube"))
        assertEquals(QuickTask("Courir 10 km"), parse("Courir 10 km"))
        assertEquals(QuickTask("Demain"), parse("Demain"))
        assertEquals(QuickTask("Acheter 2 pains"), parse("Acheter 2 pains"))
    }
}
