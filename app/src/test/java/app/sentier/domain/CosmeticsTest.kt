package app.sentier.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CosmeticsTest {
    @Test
    fun idsAndKeysAreUnique() {
        assertEquals(Cosmetics.all.size, Cosmetics.all.map { it.id }.toSet().size)
        assertEquals(Cosmetics.all.size, Cosmetics.all.map { it.key }.toSet().size)
    }

    @Test
    fun everyKindHasExactlyOneFreeDefault() {
        for (kind in CosmeticKind.entries) {
            assertEquals(1, Cosmetics.of(kind).count { it.cost == 0 })
            assertEquals(0, Cosmetics.default(kind).cost)
        }
    }

    @Test
    fun lookupsAndPalettes() {
        assertNotNull(Cosmetics.byKey("theme_ocean"))
        assertEquals(null, Cosmetics.byKey("inconnu"))
        assertEquals("theme_ocean", Cosmetics.byId(101)!!.key)
        for (c in Cosmetics.of(CosmeticKind.CONFETTI)) assertTrue(Cosmetics.confettiColors(c.key).size >= 5)
    }
}
