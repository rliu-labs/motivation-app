package app.sentier.notify

import app.sentier.data.AppliedPenalty
import app.sentier.domain.PenaltyLoss
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PenaltyAlertTest {
    @Test
    fun nothingToAnnounceWithoutPenalty() {
        assertNull(PenaltyAlert.message(emptyList()))
    }

    @Test
    fun announcesOneDay() {
        val (_, text) = PenaltyAlert.message(listOf(AppliedPenalty(day = 1, done = 1, required = 3, xp = 20, gold = 4)))!!
        assertTrue(text, text.contains("−20 XP"))
        assertTrue(text, text.contains("4"))
    }

    @Test
    fun sumsSeveralDays() {
        val applied = listOf(AppliedPenalty(1, 0, 3, 30, 6), AppliedPenalty(2, 2, 3, 10, 2))
        val (title, text) = PenaltyAlert.message(applied)!!
        assertTrue(title, title.contains("2"))
        assertTrue(text, text.contains("−40 XP"))
    }

    @Test
    fun alertSilentOnceTheGoalIsReached() {
        assertNull(ReminderContent.alert(done = 5, goal = 5, pending = emptyList(), loss = null))
        assertNull(ReminderContent.alert(done = 7, goal = 5, pending = emptyList(), loss = null))
    }

    @Test
    fun alertCountsWhatIsLeft() {
        val msg = ReminderContent.alert(done = 3, goal = 5, pending = emptyList(), loss = null)!!
        assertTrue(msg.title, msg.title.contains("3/5"))
        assertTrue(msg.text, msg.text.contains("2"))
    }

    @Test
    fun alertWarnsAboutThePenaltyOnlyWhenItIsOn() {
        val risky = ReminderContent.alert(1, 5, emptyList(), PenaltyLoss(missing = 2, xp = 20, gold = 4))!!
        assertTrue(risky.text, risky.text.contains("−20 XP"))
        val safe = ReminderContent.alert(3, 5, emptyList(), PenaltyLoss(0, 0, 0))!!
        assertTrue(safe.text, !safe.text.contains("−"))
        val off = ReminderContent.alert(1, 5, emptyList(), null)!!
        assertTrue(off.text, !off.text.contains("XP"))
    }

    @Test
    fun lossTextSkipsZeroParts() {
        assertEquals("−10 XP", ReminderContent.lossText(10, 0))
        assertEquals("", ReminderContent.lossText(0, 0))
    }
}
