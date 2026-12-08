package app.sentier.domain

import app.sentier.data.Cheer
import app.sentier.data.Gain
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CheersTest {
    @org.junit.Before
    fun french() {
        Lang.english = false
    }

    private fun task(done: Int, bonus: Int = 0) = Cheer(true, "Appeler le dentiste", Gain(10 + bonus, 2, bonus), done)

    @Test
    fun bonusIsACelebration() {
        val text = Cheers.pick(task(6, bonus = GameRules.DAILY_BONUS_XP), Random(1))
        assertTrue(text.milestone)
        assertTrue(text.subtitle.contains("${GameRules.DAILY_BONUS_XP}"))
    }

    @Test
    fun fifthTaskAnnouncesTheBonus() {
        val text = Cheers.pick(task(GameRules.BONUS_AFTER_TASKS), Random(1))
        assertFalse(text.milestone)
        assertTrue(text.subtitle.contains("bonus"))
    }

    @Test
    fun titlesVaryAndNeverRepeatTheLastOne() {
        val seen = mutableSetOf<String>()
        var last: String? = null
        repeat(40) {
            val t = Cheers.pick(task(2), Random(it), last)
            assertTrue(t.title != last)
            last = t.title
            seen += t.title
        }
        assertTrue("seulement $seen", seen.size >= 4)
    }

    @Test
    fun habitsGetTheirOwnMessages() {
        val h = Cheers.pick(Cheer(false, "Boire de l'eau", Gain(10, 2), 1), Random(3))
        assertTrue(h.subtitle.contains("Boire de l'eau"))
        assertEquals("+10 XP · +2 or", Cheers.gainText(10, 2))
    }
}
