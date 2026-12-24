/*
 * Sentier — appli de motivation personnelle.
 * Copyright (C) 2026 Les auteurs de Sentier
 * Licence GPL-3.0 ou ultérieure, voir le fichier LICENSE.
 */
package app.sentier.widget

import app.sentier.notify.Notifier
import app.sentier.domain.tr
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import androidx.glance.layout.Box
import androidx.glance.LocalContext
import android.graphics.Path
import android.graphics.Paint
import android.graphics.Canvas
import android.graphics.Bitmap
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.ColorFilter
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.actionStartActivity
import androidx.glance.appwidget.action.actionStartActivity as actionStartIntent
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.LinearProgressIndicator
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.lazy.LazyColumn
import androidx.glance.appwidget.lazy.items
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.unit.ColorProvider
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import app.sentier.MainActivity
import app.sentier.R
import app.sentier.SentierApplication
import app.sentier.notify.ReminderActions
import app.sentier.notify.ReminderItem

/** Met à jour les widgets posés sur l'écran d'accueil. */
object Widgets {
    /** Vrai si au moins un widget de Sentier est posé. */
    fun anyPlaced(context: Context): Boolean {
        val manager = AppWidgetManager.getInstance(context) ?: return false
        return listOf(TodayWidgetReceiver::class.java, StepsWidgetReceiver::class.java, TasksWidgetReceiver::class.java, HabitWidgetReceiver::class.java).any { cls ->
            runCatching { manager.getAppWidgetIds(ComponentName(context, cls)).isNotEmpty() }.getOrDefault(false)
        }
    }

    suspend fun updateAll(context: Context) {
        TodayWidget().updateAll(context)
        StepsWidget().updateAll(context)
        TasksWidget().updateAll(context)
        HabitWidget().updateAll(context)
    }

    internal suspend fun load(context: Context): WidgetData {
        val app = context.applicationContext as SentierApplication
        return runCatching {
            WidgetData.load(app.tasks, app.habits, app.database.habitDao(), app.game, app.settings)
        }.getOrDefault(WidgetData())
    }
}

/** Widget « Aujourd'hui » : la série, les pas et les choses à faire, à cocher d'un geste. */
class TodayWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val data = Widgets.load(context)
        provideContent { GlanceTheme { TodayContent(data) } }
    }
}

/** Petit widget « Pas et série ». */
class StepsWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val data = Widgets.load(context)
        provideContent { GlanceTheme { StepsContent(data) } }
    }
}

/** Petit widget « Tâches » : combien restent à faire et combien sont en retard. */
class TasksWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val data = Widgets.load(context)
        provideContent { GlanceTheme { TasksContent(data) } }
    }
}

class TasksWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = TasksWidget()

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        (context.applicationContext as? SentierApplication)?.startWidgetSync()
    }
}

class TodayWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = TodayWidget()

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        (context.applicationContext as? SentierApplication)?.startWidgetSync()
    }
}

class StepsWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = StepsWidget()

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        (context.applicationContext as? SentierApplication)?.startWidgetSync()
    }
}

/** Coche une tâche ou une habitude depuis le widget, XP et or compris, sans ouvrir l'appli. */
class CompleteFromWidget : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val app = context.applicationContext as SentierApplication
        val type = parameters[TYPE]?.let { runCatching { ReminderItem.Type.valueOf(it) }.getOrNull() } ?: return
        val id = parameters[ID] ?: return
        runCatching { ReminderActions.complete(app.tasks, app.habits, type, id) }
        Widgets.updateAll(context)
    }

    companion object {
        val TYPE = ActionParameters.Key<String>("type")
        val ID = ActionParameters.Key<Long>("id")
    }
}

@Composable
private fun TodayContent(data: WidgetData) {
    val colors = GlanceTheme.colors
    Column(
        GlanceModifier
            .fillMaxSize()
            .appWidgetBackground()
            .cornerRadius(20.dp)
            .background(colors.widgetBackground)
            .padding(14.dp),
    ) {
        Row(
            GlanceModifier.fillMaxWidth().clickable(actionStartActivity<MainActivity>()),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(GlanceModifier.defaultWeight()) {
                Text(
                    tr("Aujourd'hui", "Today"),
                    style = TextStyle(color = colors.onSurface, fontSize = 17.sp, fontWeight = FontWeight.Bold),
                )
                Text(data.summary, style = TextStyle(color = colors.onSurfaceVariant, fontSize = 13.sp), maxLines = 1)
            }
            Text(
                "🔥 ${data.streak}",
                style = TextStyle(color = colors.onSurface, fontSize = 15.sp, fontWeight = FontWeight.Bold),
            )
            if (data.stepsOn) {
                Spacer(GlanceModifier.width(10.dp))
                Text(
                    "👣 ${data.stepsText}",
                    style = TextStyle(color = colors.onSurface, fontSize = 15.sp, fontWeight = FontWeight.Bold),
                )
            }
        }
        Spacer(GlanceModifier.height(8.dp))
        if (data.items.isEmpty()) {
            Text(
                tr("Rien d'autre au programme. Profite !", "Nothing else planned. Enjoy!"),
                style = TextStyle(color = colors.onSurfaceVariant, fontSize = 14.sp),
                modifier = GlanceModifier.clickable(actionStartActivity<MainActivity>()),
            )
        } else {
            LazyColumn(GlanceModifier.fillMaxWidth()) {
                items(data.items, itemId = { it.id * 2 + if (it.type == ReminderItem.Type.HABIT) 1 else 0 }) { item ->
                    ItemRow(item)
                }
            }
        }
    }
}

@Composable
private fun ItemRow(item: ReminderItem) {
    val colors = GlanceTheme.colors
    Row(
        GlanceModifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (item.canComplete) {
            Image(
                provider = ImageProvider(R.drawable.ic_widget_check),
                contentDescription = tr("Valider ${item.title}", "Complete ${item.title}"),
                colorFilter = ColorFilter.tint(colors.primary),
                modifier = GlanceModifier
                    .size(28.dp)
                    .padding(2.dp)
                    .clickable(
                        actionRunCallback<CompleteFromWidget>(
                            actionParametersOf(CompleteFromWidget.TYPE to item.type.name, CompleteFromWidget.ID to item.id)
                        )
                    ),
            )
        } else {
            Spacer(GlanceModifier.size(28.dp))
        }
        Spacer(GlanceModifier.width(8.dp))
        Column(GlanceModifier.defaultWeight().clickable(actionStartActivity<MainActivity>())) {
            Text(item.title, style = TextStyle(color = colors.onSurface, fontSize = 14.sp), maxLines = 1)
            item.detail?.let {
                Text(it, style = TextStyle(color = if (it == tr("En retard", "Overdue")) colors.error else colors.onSurfaceVariant, fontSize = 12.sp), maxLines = 1)
            }
        }
    }
}

@Composable
private fun StepsContent(data: WidgetData) {
    val colors = GlanceTheme.colors
    Column(
        GlanceModifier
            .fillMaxSize()
            .appWidgetBackground()
            .cornerRadius(20.dp)
            .background(colors.widgetBackground)
            .padding(14.dp)
            .clickable(actionStartActivity<MainActivity>()),
        verticalAlignment = Alignment.CenterVertically,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (data.stepsOn) {
            Text(
                "👣 ${data.stepsText}",
                style = TextStyle(color = colors.onSurface, fontSize = 20.sp, fontWeight = FontWeight.Bold),
                maxLines = 1,
            )
            Text(tr("sur ${data.goalText} pas", "of ${data.goalText} steps"), style = TextStyle(color = colors.onSurfaceVariant, fontSize = 12.sp), maxLines = 1)
            Spacer(GlanceModifier.height(6.dp))
            LinearProgressIndicator(
                progress = data.stepProgress,
                modifier = GlanceModifier.fillMaxWidth().height(6.dp),
                color = colors.primary,
                backgroundColor = colors.surfaceVariant,
            )
        } else {
            Text(tr("Pas non comptés", "Steps not counted"), style = TextStyle(color = colors.onSurfaceVariant, fontSize = 13.sp), maxLines = 2)
        }
        Spacer(GlanceModifier.height(8.dp))
        Text(
            "🔥 ${data.streakText}",
            style = TextStyle(color = colors.onSurface, fontSize = 15.sp, fontWeight = FontWeight.Bold),
            maxLines = 1,
        )
        Text(tr("Niveau ${data.level}", "Level ${data.level}"), style = TextStyle(color = colors.onSurfaceVariant, fontSize = 12.sp), maxLines = 1)
    }
}

/** Capsule sombre translucide, assortie aux widgets Santé : anneau du jour, puis à faire et en retard. */
@Composable
internal fun TasksContent(data: WidgetData) {
    val context = LocalContext.current
    // Ouvre directement « Aujourd'hui », même si l'appli était restée sur un autre écran.
    val openToday = Intent(context, MainActivity::class.java)
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        .putExtra(Notifier.EXTRA_OPEN, Notifier.OPEN_TODAY)
    Box(
        GlanceModifier.fillMaxSize().appWidgetBackground().clickable(actionStartIntent(openToday)),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            GlanceModifier
                .fillMaxWidth()
                .height(72.dp)
                .background(ImageProvider(R.drawable.widget_pill_background))
                .padding(start = 12.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                provider = ImageProvider(taskRing(context.resources.displayMetrics.density, data.taskProgress)),
                contentDescription = tr(
                    "${data.doneTasks} tâches faites aujourd'hui",
                    "${data.doneTasks} tasks done today",
                ),
                modifier = GlanceModifier.size(46.dp),
            )
            Spacer(GlanceModifier.width(9.dp))
            Column {
                TaskCount(R.drawable.ic_widget_todo, data.dueTasks, tr("à faire", "to do"))
                Spacer(GlanceModifier.height(6.dp))
                TaskCount(
                    if (data.lateTasks > 0) R.drawable.ic_widget_late else R.drawable.ic_widget_late_none,
                    data.lateTasks,
                    tr("en retard", "overdue"),
                )
            }
        }
    }
}

@Composable
private fun TaskCount(icon: Int, count: Int, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Image(ImageProvider(icon), contentDescription = null, modifier = GlanceModifier.size(16.dp))
        Spacer(GlanceModifier.width(5.dp))
        Text(
            "$count",
            style = TextStyle(color = ColorProvider(R.color.widget_pill_text), fontSize = 15.sp, fontWeight = FontWeight.Bold),
            maxLines = 1,
        )
        Spacer(GlanceModifier.width(4.dp))
        Text(label, style = TextStyle(color = ColorProvider(R.color.widget_pill_text_secondary), fontSize = 11.sp), maxLines = 1)
    }
}

/** L'anneau de progression et sa coche, dessinés à la densité de l'écran. */
private fun taskRing(density: Float, progress: Float): Bitmap {
    val size = (46 * density).toInt()
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    canvas.scale(size / 128f, size / 128f)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        strokeWidth = 12f
        color = 0xFF1F3B30.toInt()
    }
    canvas.drawCircle(64f, 64f, 50f, paint)
    paint.color = 0xFF5FD89A.toInt()
    if (progress > 0f) canvas.drawArc(14f, 14f, 114f, 114f, -90f, 360f * progress, false, paint)
    paint.strokeWidth = 10f
    canvas.drawPath(Path().apply { moveTo(44f, 66f); lineTo(58f, 80f); lineTo(85f, 49f) }, paint)
    return bitmap
}
