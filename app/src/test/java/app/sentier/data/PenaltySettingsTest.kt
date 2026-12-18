package app.sentier.data

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.sentier.domain.PenaltySettings
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class PenaltySettingsTest {
    private val settings = Settings(ApplicationProvider.getApplicationContext())

    // Le DataStore est partagé entre les tests : on repart d'un état éteint.
    @Before
    fun reset() = runBlocking {
        settings.setPenalties(PenaltySettings())
        Unit
    }

    @Test
    fun offByDefaultAndAlertOnByDefault() = runBlocking {
        assertFalse(PenaltySettings().on)
        val r = ReminderSettings()
        assertTrue(r.alertOn)
        assertEquals(22 * 60, r.alertMinute)
        assertEquals(5, r.alertGoal)
    }

    @Test
    fun turningOnStartsTodayAndNeverLooksBack() = runBlocking {
        settings.setPenalties(PenaltySettings(on = true, xpPerMissing = 15, goldPerMissing = 3, restDays = setOf(6, 7)), today = 500L)
        val p = settings.currentPenalties()
        assertTrue(p.on)
        assertEquals(500L, p.startDay)
        assertEquals(15, p.xpPerMissing)
        assertEquals(setOf(6, 7), p.restDays)
        assertEquals(499L, settings.penaltySettledThrough())
        // Modifier un réglage plus tard ne repousse pas le jour de départ.
        settings.setPenalties(p.copy(maxXp = 40), today = 900L)
        assertEquals(500L, settings.currentPenalties().startDay)
    }

    @Test
    fun valuesAreKeptInRange() = runBlocking {
        settings.setPenalties(PenaltySettings(on = true, xpPerMissing = 99, goldPerMissing = 99, minTasks = 0))
        val p = settings.currentPenalties()
        assertEquals(20, p.xpPerMissing)
        assertEquals(5, p.goldPerMissing)
        assertEquals(1, p.minTasks)
    }

    @Test
    fun settingsSurviveABackup() = runBlocking {
        settings.setPenalties(PenaltySettings(on = true, xpPerMissing = 7, minTasks = 5, paused = true), today = 300L)
        settings.setReminders(settings.currentReminders().copy(alertGoal = 6, alertOn = false))
        val saved = settings.exportJson()
        settings.setPenalties(PenaltySettings())
        settings.setReminders(settings.currentReminders().copy(alertGoal = 3, alertOn = true))
        settings.importJson(saved)
        val p = settings.currentPenalties()
        assertTrue(p.on)
        assertEquals(7, p.xpPerMissing)
        assertEquals(5, p.minTasks)
        assertTrue(p.paused)
        assertEquals(6, settings.currentReminders().alertGoal)
        assertFalse(settings.currentReminders().alertOn)
    }
}
