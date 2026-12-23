package app.sentier.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.sentier.notify.Notifier
import app.sentier.ui.theme.SentierTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** Le widget « Tâches » ramène à « Aujourd'hui », quel que soit l'écran resté ouvert. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class OpenTodayTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun widgetRequestReturnsToToday() {
        lateinit var nav: NavHostController
        var request by mutableStateOf<String?>(null)
        compose.setContent {
            nav = rememberNavController()
            SentierTheme { SentierRoot(nav, openRequest = request, onOpenHandled = { request = null }) }
        }
        compose.runOnIdle { nav.navigate("tasks") }
        compose.runOnIdle { assertEquals("tasks", nav.currentDestination?.route) }
        compose.runOnIdle { request = Notifier.OPEN_TODAY }
        compose.runOnIdle {
            assertEquals("today", nav.currentDestination?.route)
            assertEquals(null, request)
        }
    }
}
