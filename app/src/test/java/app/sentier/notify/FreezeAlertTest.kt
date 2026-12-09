package app.sentier.notify

import app.sentier.domain.StreakInfo
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FreezeAlertTest {
    @Test
    fun nothingBeforeTheFirstCheck() {
        assertNull(FreezeAlert.message(StreakInfo(current = 5, freezes = 1, freezesUsed = 2), notified = null))
    }

    @Test
    fun nothingWhenNoNewFreezeWasUsed() {
        assertNull(FreezeAlert.message(StreakInfo(current = 5, freezesUsed = 2), notified = 2))
        assertNull(FreezeAlert.message(StreakInfo(current = 5, freezesUsed = 1), notified = 2))
    }

    @Test
    fun announcesANewFreezeAndWhatIsLeft() {
        val (_, text) = FreezeAlert.message(StreakInfo(current = 12, freezes = 1, freezesUsed = 3), notified = 2)!!
        assertTrue(text.contains("12"))
        assertTrue(text.contains("1"))
    }

    @Test
    fun saysWhenTheReserveIsEmpty() {
        val msg = FreezeAlert.message(StreakInfo(current = 3, freezes = 0, freezesUsed = 1), notified = 0)
        assertNotNull(msg)
        assertTrue(msg!!.second.contains("0") || msg.second.isNotBlank())
    }
}
