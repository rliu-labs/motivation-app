package app.sentier.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CompanionTest {
    @Test
    fun stageFollowsLevel() {
        assertEquals(CompanionStage.EGG, CompanionStage.of(1))
        assertEquals(CompanionStage.EGG, CompanionStage.of(2))
        assertEquals(CompanionStage.BABY, CompanionStage.of(3))
        assertEquals(CompanionStage.ADULT, CompanionStage.of(20))
        assertEquals(CompanionStage.LEGEND, CompanionStage.of(99))
        assertNull(CompanionStage.LEGEND.next)
    }

    @Test
    fun moodFollowsTheDay() {
        assertEquals(CompanionMood.SLEEPY, CompanionMood.of(0, 0))
        assertEquals(CompanionMood.SLEEPY, CompanionMood.of(0, 4))
        assertEquals(CompanionMood.HAPPY, CompanionMood.of(2, 4))
        assertEquals(CompanionMood.STAR, CompanionMood.of(4, 4))
    }

    @Test
    fun nameIsCleaned() {
        assertEquals(Companion.DEFAULT_NAME, Companion.cleanName("   "))
        assertEquals(16, Companion.cleanName("x".repeat(40)).length)
    }
}
