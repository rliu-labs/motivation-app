/*
 * Sentier — appli de motivation personnelle.
 * Copyright (C) 2026 Les auteurs de Sentier
 * Licence GPL-3.0 ou ultérieure, voir le fichier LICENSE.
 */
package app.sentier

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import app.sentier.ui.common.AppLocale
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import app.sentier.data.AutoBackup
import app.sentier.data.ThemeMode
import app.sentier.notify.FreezeAlert
import app.sentier.notify.PenaltyAlert
import app.sentier.notify.HabitReminders
import app.sentier.notify.TaskReminders
import app.sentier.notify.Notifier
import app.sentier.notify.Reminders
import app.sentier.ui.SentierRoot
import app.sentier.ui.onboarding.OnboardingScreen
import app.sentier.ui.onboarding.OnboardingViewModel
import app.sentier.ui.theme.SentierTheme
import androidx.compose.runtime.CompositionLocalProvider
import app.sentier.domain.Cosmetics
import app.sentier.domain.Equipped
import app.sentier.ui.celebrate.LocalConfettiColors
import app.sentier.ui.progress.LocalAvatar
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import java.time.LocalDate

class MainActivity : ComponentActivity() {
    // Dans la langue choisie, même si le téléphone est réglé dans une autre langue.
    override fun attachBaseContext(newBase: Context) = super.attachBaseContext(AppLocale.wrap(newBase))

    /** Écran demandé par la notification touchée (le bilan du dimanche). */
    private var openRequest by mutableStateOf<String?>(null)

    /** Jour affiché par les écrans. */
    private var shownDay: LocalDate = LocalDate.now()

    /**
     * Après minuit (appli restée ouverte, ou reprise le lendemain), tous les écrans repartent
     * sur la nouvelle date : leurs données sont recalculées, l'écran ouvert reste le même.
     */
    private fun watchForNewDay() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                while (true) {
                    if (LocalDate.now() != shownDay) {
                        shownDay = LocalDate.now()
                        viewModelStore.clear()
                        recreate()
                        break
                    }
                    delay(30_000)
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        openRequest = intent.getStringExtra(Notifier.EXTRA_OPEN)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        app.sentier.ui.common.AppIconSetting.expireSeason(this)
        if (savedInstanceState == null) openRequest = intent?.getStringExtra(Notifier.EXTRA_OPEN)
        val settings = (application as SentierApplication).settings
        // Lu tout de suite pour que l'appli s'ouvre directement dans le bon thème.
        val initialTheme = runCatching { runBlocking { settings.themeMode.first() } }.getOrDefault(ThemeMode.SYSTEM)
        // L'accueil ne s'affiche qu'au tout premier lancement (et revient si l'écran tourne avant la fin).
        val firstLaunch = runCatching { runBlocking { OnboardingViewModel.needed(application as SentierApplication) } }.getOrDefault(false)
        // Reprogramme les rappels actifs s'ils ont été perdus (mise à jour de l'appli, arrêt forcé…).
        lifecycleScope.launch {
            runCatching { Reminders.ensureScheduled(application as SentierApplication) }
            runCatching { HabitReminders.ensureScheduled(application as SentierApplication) }
            runCatching { TaskReminders.ensureScheduled(application as SentierApplication) }
            runCatching { AutoBackup.ensureScheduled(application as SentierApplication) }
            runCatching { FreezeAlert.ensureScheduled(application) }
            runCatching { FreezeAlert.check(application as SentierApplication) }
            runCatching { PenaltyAlert.check(application as SentierApplication) }
        }
        watchForNewDay()
        setContent {
            val mode by settings.themeMode.collectAsStateWithLifecycle(initialTheme)
            val dark = when (mode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            // Les icônes de la barre d'état suivent le thème choisi, pas celui du téléphone.
            LaunchedEffect(dark) {
                val style = if (dark) {
                    SystemBarStyle.dark(Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
            }
            val equipped by settings.equipped.collectAsStateWithLifecycle(Equipped())
            val accent = equipped.theme.takeIf { it.cost > 0 }?.let { androidx.compose.ui.graphics.Color(it.color) }
            SentierTheme(darkTheme = dark, accent = accent) {
              CompositionLocalProvider(
                LocalConfettiColors provides Cosmetics.confettiColors(equipped.confetti.key).map { androidx.compose.ui.graphics.Color(it) },
                LocalAvatar provides equipped.avatar,
              ) {
                var showOnboarding by remember { mutableStateOf(firstLaunch) }
                if (showOnboarding) {
                    OnboardingScreen(onDone = { showOnboarding = false })
                } else {
                    SentierRoot(openRequest = openRequest, onOpenHandled = { openRequest = null })
                }
              }
            }
        }
    }
}
