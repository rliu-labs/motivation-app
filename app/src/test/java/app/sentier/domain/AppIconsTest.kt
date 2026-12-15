package app.sentier.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class AppIconsTest {
    @Test
    fun tiersUnlockWithLevel() {
        val day = LocalDate.of(2027, 5, 10)
        assertTrue(AppIcons.isAvailable(IconStyle.BASE, 1, day))
        assertFalse(AppIcons.isAvailable(IconStyle.BRONZE, 2, day))
        assertTrue(AppIcons.isAvailable(IconStyle.BRONZE, AppIcons.LEVEL_BRONZE, day))
        assertFalse(AppIcons.isAvailable(IconStyle.DIAMANT, AppIcons.LEVEL_DIAMANT - 1, day))
        assertTrue(AppIcons.isAvailable(IconStyle.DIAMANT, 99, day))
    }

    @Test
    fun tierLevelsIncrease() {
        val tiers = IconStyle.entries.filter { !it.isSeason && it != IconStyle.BASE }.map { it.minLevel }
        assertEquals(tiers.sorted(), tiers)
        assertEquals(tiers.toSet().size, tiers.size)
    }

    @Test
    fun christmasSpansTheNewYear() {
        assertTrue(AppIcons.isAvailable(IconStyle.NOEL, 1, LocalDate.of(2026, 12, 1)))
        assertTrue(AppIcons.isAvailable(IconStyle.NOEL, 1, LocalDate.of(2027, 1, 6)))
        assertFalse(AppIcons.isAvailable(IconStyle.NOEL, 1, LocalDate.of(2027, 1, 7)))
        assertFalse(AppIcons.isAvailable(IconStyle.NOEL, 1, LocalDate.of(2026, 11, 30)))
    }

    @Test
    fun seasonsAreOpenToEveryLevelAndEndsFallBack() {
        assertTrue(AppIcons.isAvailable(IconStyle.HALLOWEEN, 1, LocalDate.of(2026, 10, 31)))
        assertTrue(AppIcons.isAvailable(IconStyle.VALENTIN, 1, LocalDate.of(2027, 2, 14)))
        assertEquals(IconStyle.BASE, AppIcons.fallback(IconStyle.VALENTIN, 50, LocalDate.of(2027, 3, 1)))
        assertEquals(IconStyle.OR, AppIcons.fallback(IconStyle.OR, 50, LocalDate.of(2027, 3, 1)))
    }
}
