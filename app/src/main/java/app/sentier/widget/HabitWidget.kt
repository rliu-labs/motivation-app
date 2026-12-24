/*
 * Sentier — appli de motivation personnelle.
 * Copyright (C) 2026 Les auteurs de Sentier
 * Licence GPL-3.0 ou ultérieure, voir le fichier LICENSE.
 */
package app.sentier.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.background
import androidx.glance.currentState
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import app.sentier.MainActivity
import app.sentier.SentierApplication
import app.sentier.data.HabitWithStats
import app.sentier.domain.tr
import app.sentier.ui.habits.formatValue
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val HabitKey = longPreferencesKey("habit_id")

/**
 * Widget d'une seule habitude avec un gros bouton « +1 » (ou « ✓ »).
 * Toucher son nom passe à l'habitude suivante : pas besoin d'écran de configuration.
 */
class HabitWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val app = context.applicationContext as SentierApplication
        val initial = runCatching { widgetHabits(app) }.getOrDefault(emptyList())
        val today = app.habits.today().toEpochDay()
        provideContent {
            // Suivi en direct : plusieurs « +1 » d'affilée s'affichent tout de suite.
            val habits by remember { app.habits.observeHabitsWithStats().map { list -> list.filter { !it.habit.archived } } }
                .collectAsState(initial)
            GlanceTheme { HabitContent(shownHabit(habits, currentState(HabitKey)), today) }
        }
    }
}

class HabitWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = HabitWidget()

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        (context.applicationContext as? SentierApplication)?.startWidgetSync()
    }
}

private suspend fun widgetHabits(app: SentierApplication): List<HabitWithStats> =
    app.habits.observeHabitsWithStats().first().filter { !it.habit.archived }

/** L'habitude choisie, sinon la première chiffrée (l'eau…), sinon la première. */
internal fun shownHabit(habits: List<HabitWithStats>, chosen: Long?): HabitWithStats? =
    habits.firstOrNull { it.habit.id == chosen } ?: habits.firstOrNull { it.habit.isNumeric } ?: habits.firstOrNull()

@Composable
private fun HabitContent(h: HabitWithStats?, today: Long) {
    val colors = GlanceTheme.colors
    Column(
        GlanceModifier.fillMaxSize().appWidgetBackground().cornerRadius(20.dp).background(colors.widgetBackground).padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (h == null) {
            Text(
                tr("Ajoute une habitude dans l'appli", "Add a habit in the app"),
                style = TextStyle(color = colors.onSurfaceVariant, fontSize = 13.sp),
                modifier = GlanceModifier.clickable(actionStartActivity<MainActivity>()),
            )
            return@Column
        }
        val done = h.isDoneOn(today)
        Text(
            "${h.habit.name}  ⇄",
            style = TextStyle(color = colors.onSurface, fontSize = 13.sp, fontWeight = FontWeight.Bold),
            maxLines = 1,
            modifier = GlanceModifier.clickable(actionRunCallback<NextHabit>()),
        )
        Spacer(GlanceModifier.height(6.dp))
        Box(
            GlanceModifier.size(52.dp).cornerRadius(26.dp)
                .background(if (done) colors.primary else colors.primaryContainer)
                .clickable(actionRunCallback<PlusOne>()),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                if (h.habit.isNumeric) "+1" else "✓",
                style = TextStyle(color = if (done) colors.onPrimary else colors.onPrimaryContainer, fontSize = 20.sp, fontWeight = FontWeight.Bold),
            )
        }
        Spacer(GlanceModifier.height(4.dp))
        Text(
            when {
                h.habit.isNumeric -> "${formatValue(h.valueOn(today).coerceAtLeast(0.0))} / ${formatValue(h.habit.target)} ${h.habit.unit}"
                done -> tr("Fait", "Done")
                else -> tr("À faire", "To do")
            },
            style = TextStyle(color = colors.onSurfaceVariant, fontSize = 12.sp),
            maxLines = 1,
        )
    }
}

/** Ajoute 1 à une habitude chiffrée, ou coche les autres (sans jamais décocher). */
internal suspend fun addOne(app: SentierApplication, h: HabitWithStats) {
    val today = app.habits.today()
    if (h.habit.isNumeric) {
        app.habits.setValue(h.habit, today, h.valueOn(today.toEpochDay()).coerceAtLeast(0.0) + 1)
    } else if (!h.isDoneOn(today.toEpochDay())) {
        app.habits.toggle(h.habit, today)
    }
}

class PlusOne : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val app = context.applicationContext as SentierApplication
        var chosen: Long? = null
        updateAppWidgetState(context, glanceId) { chosen = it[HabitKey] }
        runCatching { shownHabit(widgetHabits(app), chosen)?.let { addOne(app, it) } }
        Widgets.updateAll(context)
    }
}

class NextHabit : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val app = context.applicationContext as SentierApplication
        val habits = runCatching { widgetHabits(app) }.getOrDefault(emptyList())
        updateAppWidgetState(context, glanceId) { state ->
            val current = shownHabit(habits, state[HabitKey]) ?: return@updateAppWidgetState
            val next = habits[(habits.indexOf(current) + 1) % habits.size]
            state[HabitKey] = next.habit.id
        }
        HabitWidget().update(context, glanceId)
    }
}
