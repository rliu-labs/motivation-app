/*
 * Sentier — appli de motivation personnelle.
 * Copyright (C) 2026 Les auteurs de Sentier
 * Licence GPL-3.0 ou ultérieure, voir le fichier LICENSE.
 */
package app.sentier.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import app.sentier.domain.AppLanguage
import app.sentier.domain.CosmeticKind
import app.sentier.domain.TodayBlock
import app.sentier.domain.Cosmetics
import app.sentier.domain.Cosmetic
import app.sentier.domain.Equipped
import app.sentier.domain.PenaltySettings
import app.sentier.domain.PenaltySettings.Companion.sanitized
import app.sentier.domain.RoutineKind
import app.sentier.domain.tr
import app.sentier.domain.Journeys
import app.sentier.domain.WorldTour
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "reglages")

/** Une séance de concentration : début, durée en minutes et tâche travaillée (facultative). */
data class FocusSession(val startMs: Long, val minutes: Int, val task: String = "") {
    val endMs: Long get() = startMs + minutes * 60_000L
    fun encode() = "$startMs|$minutes|$task"

    companion object {
        fun parse(raw: String?): FocusSession? {
            val parts = raw?.split('|', limit = 3) ?: return null
            val start = parts.getOrNull(0)?.toLongOrNull() ?: return null
            val minutes = parts.getOrNull(1)?.toIntOrNull()?.takeIf { it in 1..180 } ?: return null
            return FocusSession(start, minutes, parts.getOrNull(2).orEmpty())
        }
    }
}

/** D'où viennent les pas. */
enum class StepSource { NONE, HEALTH_CONNECT, SENSOR }

data class StepSettings(
    val goal: Int = 8000,
    /** Longueur d'un pas en centimètres. */
    val stepLengthCm: Int = 75,
    val source: StepSource = StepSource.NONE,
    /** L'objectif s'ajuste chaque jour aux pas des deux dernières semaines. */
    val adaptive: Boolean = false,
)

/** Thème de l'appli : celui du téléphone, ou toujours clair, ou toujours sombre. */
enum class ThemeMode(val label: String) {
    SYSTEM(tr("Comme le téléphone", "Same as the phone")), LIGHT(tr("Clair", "Light")), DARK(tr("Sombre", "Dark"))
}

/** Copie chiffrée chaque nuit dans un dossier choisi. */
data class AutoBackupSettings(
    val on: Boolean = false,
    /** Dossier choisi (adresse du sélecteur de dossiers d'Android). */
    val folder: String? = null,
    /** Date de la dernière sauvegarde réussie (millisecondes). */
    val lastAt: Long? = null,
    /** Dernière erreur, à montrer telle quelle. */
    val error: String? = null,
)

/** Présentation de l'onglet Tâches. */
enum class TaskView(val label: String) {
    BY_DATE(tr("Par date", "By date")), MANUAL(tr("Mon ordre", "My order")), CALENDAR(tr("Calendrier", "Calendar"))
}

/** Rappels du matin et du soir. Les heures sont en minutes depuis minuit. */
data class ReminderSettings(
    val morningOn: Boolean = false,
    val morningMinute: Int = DEFAULT_MORNING,
    val eveningOn: Boolean = false,
    val eveningMinute: Int = DEFAULT_EVENING,
    /** Bilan de la semaine, le dimanche à [weeklyMinute]. Actif par défaut. */
    val weeklyOn: Boolean = true,
    val weeklyMinute: Int = DEFAULT_WEEKLY,
    /** Cacher les rappels sur l'écran verrouillé (protégé par un code) : actif par défaut. */
    val hideOnLockScreen: Boolean = true,
    /** Rappel des tâches en retard, chaque jour à [overdueMinute] (muet s'il n'y en a aucune). Actif par défaut. */
    val overdueOn: Boolean = true,
    val overdueMinute: Int = DEFAULT_OVERDUE,
    /** Alerte du soir : prévient s'il y a moins de [alertGoal] tâches faites à [alertMinute]. Active par défaut. */
    val alertOn: Boolean = true,
    val alertMinute: Int = DEFAULT_ALERT,
    val alertGoal: Int = DEFAULT_ALERT_GOAL,
) {
    val anyOn: Boolean get() = morningOn || eveningOn || weeklyOn || overdueOn || alertOn

    companion object {
        const val DEFAULT_MORNING = 8 * 60
        const val DEFAULT_EVENING = 20 * 60 + 30
        const val DEFAULT_WEEKLY = 18 * 60
        const val DEFAULT_OVERDUE = 10 * 60
        const val DEFAULT_ALERT = 22 * 60
        const val DEFAULT_ALERT_GOAL = 5
        val ALERT_GOAL_RANGE = 1..10
    }
}

/** Réglages de l'appli (DataStore). */
class Settings(private val context: Context) {
    /** Dossier privé qu'Android n'inclut jamais dans ses propres sauvegardes. */
    internal val noBackupDir: java.io.File get() = context.noBackupFilesDir

    private object Keys {
        val goal = intPreferencesKey("step_goal")
        val stepLength = intPreferencesKey("step_length_cm")
        val source = stringPreferencesKey("step_source")
        val sensorLastCounter = floatPreferencesKey("sensor_last_counter")
        val sensorDay = longPreferencesKey("sensor_day")
        val sensorToday = longPreferencesKey("sensor_today_steps")
        val morningOn = booleanPreferencesKey("reminder_morning_on")
        val morningMinute = intPreferencesKey("reminder_morning_minute")
        val eveningOn = booleanPreferencesKey("reminder_evening_on")
        val eveningMinute = intPreferencesKey("reminder_evening_minute")
        val weeklyOn = booleanPreferencesKey("reminder_weekly_on")
        val hideOnLockScreen = booleanPreferencesKey("reminder_hide_lock_screen")
        val weeklyMinute = intPreferencesKey("reminder_weekly_minute")
        val overdueOn = booleanPreferencesKey("reminder_overdue_on")
        val overdueMinute = intPreferencesKey("reminder_overdue_minute")
        val journeySeen = intPreferencesKey("journey_seen_stops")
        val journeyCurrent = stringPreferencesKey("journey_current")
        val journeyStartSteps = longPreferencesKey("journey_start_steps")
        val journeysDone = stringSetPreferencesKey("journeys_done")
        val treasuresSeen = stringSetPreferencesKey("treasures_seen")
        val adaptive = booleanPreferencesKey("step_goal_adaptive")
        val adaptiveDay = longPreferencesKey("step_goal_adaptive_day")
        val theme = stringPreferencesKey("theme_mode")
        val celebratedLevel = intPreferencesKey("celebrated_level")
        val celebratedBadges = stringSetPreferencesKey("celebrated_badges")
        val onboarded = booleanPreferencesKey("onboarded")
        val taskView = stringPreferencesKey("task_view")
        val autoBackupOn = booleanPreferencesKey("auto_backup_on")
        val autoBackupFolder = stringPreferencesKey("auto_backup_folder")
        val autoBackupLast = longPreferencesKey("auto_backup_last")
        val autoBackupError = stringPreferencesKey("auto_backup_error")
        val healthAuto = booleanPreferencesKey("health_sleep_sport")
        val language = stringPreferencesKey("language")
        val freezeNotified = intPreferencesKey("freeze_notified_used")
        val alertOn = booleanPreferencesKey("reminder_alert_on")
        val alertMinute = intPreferencesKey("reminder_alert_minute")
        val alertGoal = intPreferencesKey("reminder_alert_goal")
        val penOn = booleanPreferencesKey("penalty_on")
        val penMin = intPreferencesKey("penalty_min_tasks")
        val penXp = intPreferencesKey("penalty_xp")
        val penGold = intPreferencesKey("penalty_gold")
        val penMaxXp = intPreferencesKey("penalty_max_xp")
        val penMaxGold = intPreferencesKey("penalty_max_gold")
        val penRest = intPreferencesKey("penalty_rest_mask")
        val penPaused = booleanPreferencesKey("penalty_paused")
        val penStart = longPreferencesKey("penalty_start_day")
        val penSettled = longPreferencesKey("penalty_settled_through")
        val equippedTheme = stringPreferencesKey("equipped_theme")
        val equippedAvatar = stringPreferencesKey("equipped_avatar")
        val equippedConfetti = stringPreferencesKey("equipped_confetti")
        val equippedAccessory = stringPreferencesKey("equipped_accessory")
        val top3 = stringPreferencesKey("top3")
        val companionName = stringPreferencesKey("companion_name")
        val lowEnergyDay = longPreferencesKey("low_energy_day")
        val todayHidden = stringSetPreferencesKey("today_hidden_blocks")
        val routineMorning = stringPreferencesKey("routine_morning")
        val routineEvening = stringPreferencesKey("routine_evening")
        val focus = stringPreferencesKey("focus_session")
    }

    private companion object {
        /** Réglages propres à ce téléphone : ni copiés dans une sauvegarde, ni effacés par une restauration. */
        val PHONE_KEYS = setOf<Preferences.Key<*>>(Keys.autoBackupOn, Keys.autoBackupFolder, Keys.autoBackupLast, Keys.autoBackupError, Keys.onboarded)
        val ID_LIST = Regex("""\d{1,18}(,\d{1,18}){0,199}""")
        val TOP3 = Regex("""\d{1,18}:\d{1,18}(,\d{1,18}){0,2}""")
    }

    /** Nom du compagnon. */
    val companionName: Flow<String> = context.dataStore.data.map { it[Keys.companionName] ?: app.sentier.domain.Companion.DEFAULT_NAME }

    suspend fun setCompanionName(name: String) = context.dataStore.edit { it[Keys.companionName] = app.sentier.domain.Companion.cleanName(name) }

    /** Jour (epoch day) passé en « petite énergie » ; le lendemain, l'écran redevient normal tout seul. */
    val lowEnergyDay: Flow<Long?> = context.dataStore.data.map { it[Keys.lowEnergyDay] }

    suspend fun setLowEnergyDay(day: Long?) = context.dataStore.edit {
        if (day == null) it.remove(Keys.lowEnergyDay) else it[Keys.lowEnergyDay] = day
    }

    /** Blocs masqués sur « Aujourd'hui » (identifiants de TodayBlock). */
    val hiddenBlocks: Flow<Set<String>> = context.dataStore.data.map { it[Keys.todayHidden] ?: emptySet() }

    suspend fun setBlockHidden(id: String, hidden: Boolean) = context.dataStore.edit {
        val now = it[Keys.todayHidden] ?: emptySet()
        it[Keys.todayHidden] = if (hidden) now + id else now - id
    }

    private fun routineKey(kind: RoutineKind) = if (kind == RoutineKind.MORNING) Keys.routineMorning else Keys.routineEvening

    /** Identifiants des habitudes d'une routine, dans l'ordre choisi. */
    fun routine(kind: RoutineKind): Flow<List<Long>> = context.dataStore.data.map { p ->
        p[routineKey(kind)].orEmpty().split(',').mapNotNull { it.toLongOrNull() }
    }

    suspend fun setRoutine(kind: RoutineKind, ids: List<Long>) = context.dataStore.edit {
        if (ids.isEmpty()) it.remove(routineKey(kind)) else it[routineKey(kind)] = ids.distinct().joinToString(",")
    }

    /** Séance de concentration en cours (null s'il n'y en a pas). */
    val focus: Flow<FocusSession?> = context.dataStore.data.map { p -> FocusSession.parse(p[Keys.focus]) }

    suspend fun setFocus(session: FocusSession?) = context.dataStore.edit {
        if (session == null) it.remove(Keys.focus) else it[Keys.focus] = session.encode()
    }

    /** Top 3 du jour choisi : (jour, identifiants des tâches). Vide si rien n'est choisi. */
    val top3: Flow<Pair<Long, List<Long>>> = context.dataStore.data.map { p ->
        val raw = p[Keys.top3].orEmpty()
        val day = raw.substringBefore(':', "").toLongOrNull()
        val ids = raw.substringAfter(':', "").split(',').mapNotNull { it.toLongOrNull() }.take(3)
        if (day == null) 0L to emptyList() else day to ids
    }

    suspend fun setTop3(day: Long, ids: List<Long>) = context.dataStore.edit {
        if (ids.isEmpty()) it.remove(Keys.top3) else it[Keys.top3] = "$day:" + ids.take(3).joinToString(",")
    }

    /** Nombre de gels déjà annoncés par notification (null tant que la première vérification n'a pas eu lieu). */
    suspend fun freezeNotified(): Int? = context.dataStore.data.first()[Keys.freezeNotified]

    suspend fun setFreezeNotified(used: Int) = context.dataStore.edit { it[Keys.freezeNotified] = used.coerceAtLeast(0) }

    /** Langue de l'appli. Français par défaut, comme avant l'arrivée de l'anglais. */
    val language: Flow<AppLanguage> = context.dataStore.data.map { p ->
        p[Keys.language]?.let { v -> AppLanguage.entries.firstOrNull { it.name == v } } ?: AppLanguage.FR
    }

    suspend fun setLanguage(language: AppLanguage) = context.dataStore.edit { it[Keys.language] = language.name }

    /** Sommeil et sport lus dans Health Connect pour cocher les habitudes (propre à ce téléphone). */
    val healthAuto: Flow<Boolean> = context.dataStore.data.map { it[Keys.healthAuto] ?: false }

    suspend fun setHealthAuto(on: Boolean) = context.dataStore.edit { it[Keys.healthAuto] = on }

    /** Sauvegarde automatique : propre à ce téléphone (ni le dossier ni la clé n'ont de sens ailleurs), donc jamais exportée. */
    val autoBackup: Flow<AutoBackupSettings> = context.dataStore.data.map { p ->
        AutoBackupSettings(
            on = p[Keys.autoBackupOn] ?: false,
            folder = p[Keys.autoBackupFolder],
            lastAt = p[Keys.autoBackupLast],
            error = p[Keys.autoBackupError],
        )
    }

    suspend fun currentAutoBackup(): AutoBackupSettings = autoBackup.first()

    suspend fun setAutoBackup(on: Boolean, folder: String?) = context.dataStore.edit {
        it[Keys.autoBackupOn] = on
        if (folder != null) it[Keys.autoBackupFolder] = folder
        it.remove(Keys.autoBackupError)
    }

    suspend fun setAutoBackupResult(at: Long?, error: String?) = context.dataStore.edit {
        if (at != null) it[Keys.autoBackupLast] = at
        if (error != null) it[Keys.autoBackupError] = error else it.remove(Keys.autoBackupError)
    }

    val taskView: Flow<TaskView> = context.dataStore.data.map { p ->
        p[Keys.taskView]?.let { v -> TaskView.entries.firstOrNull { it.name == v } } ?: TaskView.BY_DATE
    }

    suspend fun setTaskView(view: TaskView) = context.dataStore.edit { it[Keys.taskView] = view.name }

    /** Vrai une fois l'accueil du premier lancement terminé ou passé (null s'il n'a jamais été montré). */
    suspend fun onboarded(): Boolean? = context.dataStore.data.first()[Keys.onboarded]

    suspend fun setOnboarded() = context.dataStore.edit { it[Keys.onboarded] = true }

    val themeMode: Flow<ThemeMode> = context.dataStore.data.map { p ->
        p[Keys.theme]?.let { v -> ThemeMode.entries.firstOrNull { it.name == v } } ?: ThemeMode.SYSTEM
    }

    suspend fun setThemeMode(mode: ThemeMode) = context.dataStore.edit { it[Keys.theme] = mode.name }

    /** Niveau et badges déjà fêtés à l'écran (null au premier lancement). */
    val celebrated: Flow<Pair<Int, Set<String>>?> = context.dataStore.data.map { p ->
        p[Keys.celebratedLevel]?.let { it to (p[Keys.celebratedBadges] ?: emptySet()) }
    }

    suspend fun setCelebrated(level: Int, badges: Set<String>) = context.dataStore.edit {
        it[Keys.celebratedLevel] = level
        it[Keys.celebratedBadges] = badges
    }

    suspend fun setAdaptive(on: Boolean) = context.dataStore.edit {
        it[Keys.adaptive] = on
        it.remove(Keys.adaptiveDay)
    }

    /** Jour du dernier ajustement de l'objectif adaptatif. */
    suspend fun adaptiveDay(): Long? = context.dataStore.data.first()[Keys.adaptiveDay]

    suspend fun setAdaptedGoal(goal: Int, day: Long) = context.dataStore.edit {
        it[Keys.goal] = goal.coerceIn(500, 50_000)
        it[Keys.adaptiveDay] = day
    }

    /** Réglages copiés dans une sauvegarde (sans l'état du capteur, propre au téléphone). */
    suspend fun exportJson(): JSONObject {
        val p = context.dataStore.data.first()
        return JSONObject().apply {
            p[Keys.goal]?.let { put("step_goal", it) }
            p[Keys.stepLength]?.let { put("step_length_cm", it) }
            p[Keys.source]?.let { put("step_source", it) }
            p[Keys.morningOn]?.let { put("reminder_morning_on", it) }
            p[Keys.morningMinute]?.let { put("reminder_morning_minute", it) }
            p[Keys.eveningOn]?.let { put("reminder_evening_on", it) }
            p[Keys.eveningMinute]?.let { put("reminder_evening_minute", it) }
            p[Keys.weeklyOn]?.let { put("reminder_weekly_on", it) }
            p[Keys.weeklyMinute]?.let { put("reminder_weekly_minute", it) }
            p[Keys.hideOnLockScreen]?.let { put("reminder_hide_lock_screen", it) }
            p[Keys.overdueOn]?.let { put("reminder_overdue_on", it) }
            p[Keys.overdueMinute]?.let { put("reminder_overdue_minute", it) }
            p[Keys.alertOn]?.let { put("reminder_alert_on", it) }
            p[Keys.alertMinute]?.let { put("reminder_alert_minute", it) }
            p[Keys.alertGoal]?.let { put("reminder_alert_goal", it) }
            p[Keys.penOn]?.let { put("penalty_on", it) }
            p[Keys.penMin]?.let { put("penalty_min_tasks", it) }
            p[Keys.penXp]?.let { put("penalty_xp", it) }
            p[Keys.penGold]?.let { put("penalty_gold", it) }
            p[Keys.penMaxXp]?.let { put("penalty_max_xp", it) }
            p[Keys.penMaxGold]?.let { put("penalty_max_gold", it) }
            p[Keys.penRest]?.let { put("penalty_rest_mask", it) }
            p[Keys.penPaused]?.let { put("penalty_paused", it) }
            p[Keys.penStart]?.let { put("penalty_start_day", it) }
            p[Keys.penSettled]?.let { put("penalty_settled_through", it) }
            p[Keys.journeySeen]?.let { put("journey_seen_stops", it) }
            p[Keys.journeyCurrent]?.let { put("journey_current", it) }
            p[Keys.journeyStartSteps]?.let { put("journey_start_steps", it) }
            p[Keys.journeysDone]?.let { put("journeys_done", JSONArray(it.toList())) }
            p[Keys.treasuresSeen]?.let { put("treasures_seen", JSONArray(it.toList())) }
            p[Keys.adaptive]?.let { put("step_goal_adaptive", it) }
            p[Keys.theme]?.let { put("theme_mode", it) }
            p[Keys.taskView]?.let { put("task_view", it) }
            p[Keys.celebratedLevel]?.let { put("celebrated_level", it) }
            p[Keys.celebratedBadges]?.let { put("celebrated_badges", JSONArray(it.toList())) }
            p[Keys.language]?.let { put("language", it) }
            p[Keys.healthAuto]?.let { put("health_sleep_sport", it) }
            p[Keys.freezeNotified]?.let { put("freeze_notified_used", it) }
            p[Keys.equippedTheme]?.let { put("equipped_theme", it) }
            p[Keys.equippedAvatar]?.let { put("equipped_avatar", it) }
            p[Keys.equippedConfetti]?.let { put("equipped_confetti", it) }
            p[Keys.equippedAccessory]?.let { put("equipped_accessory", it) }
            p[Keys.todayHidden]?.let { put("today_hidden_blocks", JSONArray(it.toList())) }
            p[Keys.companionName]?.let { put("companion_name", it) }
            p[Keys.routineMorning]?.let { put("routine_morning", it) }
            p[Keys.routineEvening]?.let { put("routine_evening", it) }
            p[Keys.top3]?.let { put("top3", it) }
            p[Keys.lowEnergyDay]?.let { put("low_energy_day", it) }
        }
    }

    /**
     * Remplace les réglages par ceux d'une sauvegarde. Une valeur absente, inconnue ou invalide revient à sa valeur
     * par défaut : rien ne reste des données d'avant. Ce qui est propre au téléphone (copie de nuit) est gardé.
     */
    suspend fun importJson(o: JSONObject) = context.dataStore.edit { p ->
        for (key in p.asMap().keys) if (key !in PHONE_KEYS) p.remove(key)
        fun int(name: String, range: IntRange): Int? = if (o.has(name)) o.optInt(name, Int.MIN_VALUE).takeIf { it in range } else null
        fun bool(name: String): Boolean? = if (o.opt(name) is Boolean) o.getBoolean(name) else null
        int("step_goal", 500..50_000)?.let { p[Keys.goal] = it }
        int("step_length_cm", 30..150)?.let { p[Keys.stepLength] = it }
        o.optString("step_source").takeIf { v -> StepSource.entries.any { it.name == v } }?.let { p[Keys.source] = it }
        bool("reminder_morning_on")?.let { p[Keys.morningOn] = it }
        int("reminder_morning_minute", 0 until 24 * 60)?.let { p[Keys.morningMinute] = it }
        bool("reminder_evening_on")?.let { p[Keys.eveningOn] = it }
        int("reminder_evening_minute", 0 until 24 * 60)?.let { p[Keys.eveningMinute] = it }
        bool("reminder_weekly_on")?.let { p[Keys.weeklyOn] = it }
        int("reminder_weekly_minute", 0 until 24 * 60)?.let { p[Keys.weeklyMinute] = it }
        bool("reminder_hide_lock_screen")?.let { p[Keys.hideOnLockScreen] = it }
        bool("reminder_overdue_on")?.let { p[Keys.overdueOn] = it }
        int("reminder_overdue_minute", 0 until 24 * 60)?.let { p[Keys.overdueMinute] = it }
        bool("reminder_alert_on")?.let { p[Keys.alertOn] = it }
        int("reminder_alert_minute", 0 until 24 * 60)?.let { p[Keys.alertMinute] = it }
        int("reminder_alert_goal", ReminderSettings.ALERT_GOAL_RANGE)?.let { p[Keys.alertGoal] = it }
        bool("penalty_on")?.let { p[Keys.penOn] = it }
        int("penalty_min_tasks", PenaltySettings.MIN_TASKS_RANGE)?.let { p[Keys.penMin] = it }
        int("penalty_xp", PenaltySettings.XP_RANGE)?.let { p[Keys.penXp] = it }
        int("penalty_gold", PenaltySettings.GOLD_RANGE)?.let { p[Keys.penGold] = it }
        int("penalty_max_xp", PenaltySettings.MAX_XP_RANGE)?.let { p[Keys.penMaxXp] = it }
        int("penalty_max_gold", PenaltySettings.MAX_GOLD_RANGE)?.let { p[Keys.penMaxGold] = it }
        int("penalty_rest_mask", 0..127)?.let { p[Keys.penRest] = it }
        bool("penalty_paused")?.let { p[Keys.penPaused] = it }
        if (o.has("penalty_start_day")) o.optLong("penalty_start_day", -1).takeIf { it >= 0 }?.let { p[Keys.penStart] = it }
        if (o.has("penalty_settled_through")) o.optLong("penalty_settled_through", -1).takeIf { it >= 0 }?.let { p[Keys.penSettled] = it }
        int("journey_seen_stops", 0..1000)?.let { p[Keys.journeySeen] = it }
        o.optString("journey_current").takeIf { Journeys.byId(it) != null }?.let { p[Keys.journeyCurrent] = it }
        if (o.has("journey_start_steps")) o.optLong("journey_start_steps", -1).takeIf { it >= 0 }?.let { p[Keys.journeyStartSteps] = it }
        o.optJSONArray("journeys_done")?.let { a ->
            p[Keys.journeysDone] = (0 until a.length()).mapNotNull { a.opt(it) as? String }.filter { Journeys.byId(it) != null }.toSet()
        }
        o.optJSONArray("treasures_seen")?.let { a ->
            p[Keys.treasuresSeen] = (0 until a.length()).mapNotNull { a.opt(it) as? String }.filter { it.length <= 40 }.toSet()
        }
        bool("step_goal_adaptive")?.let { p[Keys.adaptive] = it }
        o.optString("theme_mode").takeIf { v -> ThemeMode.entries.any { it.name == v } }?.let { p[Keys.theme] = it }
        o.optString("task_view").takeIf { v -> TaskView.entries.any { it.name == v } }?.let { p[Keys.taskView] = it }
        int("celebrated_level", 1..10_000)?.let { p[Keys.celebratedLevel] = it }
        o.optJSONArray("celebrated_badges")?.let { a ->
            p[Keys.celebratedBadges] = (0 until a.length()).mapNotNull { a.opt(it) as? String }.filter { it.length <= 40 }.toSet()
        }
        // La langue choisie s'applique à la prochaine ouverture de l'appli.
        o.optString("language").takeIf { v -> AppLanguage.entries.any { it.name == v } }?.let { p[Keys.language] = it }
        bool("health_sleep_sport")?.let { p[Keys.healthAuto] = it }
        int("freeze_notified_used", 0..100_000)?.let { p[Keys.freezeNotified] = it }
        listOf(
            Triple("equipped_theme", Keys.equippedTheme, CosmeticKind.THEME),
            Triple("equipped_avatar", Keys.equippedAvatar, CosmeticKind.AVATAR),
            Triple("equipped_confetti", Keys.equippedConfetti, CosmeticKind.CONFETTI),
            Triple("equipped_accessory", Keys.equippedAccessory, CosmeticKind.ACCESSORY),
        ).forEach { (name, key, kind) ->
            o.optString(name).takeIf { v -> Cosmetics.byKey(v)?.kind == kind }?.let { p[key] = it }
        }
        o.optJSONArray("today_hidden_blocks")?.let { a ->
            p[Keys.todayHidden] = (0 until a.length()).mapNotNull { a.opt(it) as? String }.filter { id -> TodayBlock.entries.any { it.id == id } }.toSet()
        }
        o.optString("companion_name").takeIf { it.isNotBlank() }?.let { p[Keys.companionName] = app.sentier.domain.Companion.cleanName(it) }
        o.optString("routine_morning").takeIf { ID_LIST.matches(it) }?.let { p[Keys.routineMorning] = it }
        o.optString("routine_evening").takeIf { ID_LIST.matches(it) }?.let { p[Keys.routineEvening] = it }
        o.optString("top3").takeIf { TOP3.matches(it) }?.let { p[Keys.top3] = it }
        if (o.has("low_energy_day")) o.optLong("low_energy_day", -1).takeIf { it >= 0 }?.let { p[Keys.lowEnergyDay] = it }
        // Le capteur de pas repart de zéro (déjà effacé plus haut) : son compteur est propre à chaque téléphone.
    }

    /** Récompenses de l'appli équipées (ce qui n'existe plus ou n'est pas du bon type est ignoré). */
    val equipped: Flow<Equipped> = context.dataStore.data.map { p ->
        fun pick(key: Preferences.Key<String>, kind: CosmeticKind) = Cosmetics.byKey(p[key])?.takeIf { it.kind == kind } ?: Cosmetics.default(kind)
        Equipped(pick(Keys.equippedTheme, CosmeticKind.THEME), pick(Keys.equippedAvatar, CosmeticKind.AVATAR), pick(Keys.equippedConfetti, CosmeticKind.CONFETTI), pick(Keys.equippedAccessory, CosmeticKind.ACCESSORY))
    }

    suspend fun equip(item: Cosmetic) = context.dataStore.edit {
        it[when (item.kind) {
            CosmeticKind.THEME -> Keys.equippedTheme
            CosmeticKind.AVATAR -> Keys.equippedAvatar
            CosmeticKind.CONFETTI -> Keys.equippedConfetti
            CosmeticKind.ACCESSORY -> Keys.equippedAccessory
        }] = item.key
    }

    /** Trésors déjà annoncés à l'écran. */
    val treasuresSeen: Flow<Set<String>> = context.dataStore.data.map { it[Keys.treasuresSeen] ?: emptySet() }

    suspend fun addTreasuresSeen(ids: Collection<String>) = context.dataStore.edit {
        it[Keys.treasuresSeen] = (it[Keys.treasuresSeen] ?: emptySet()) + ids
    }

    /** Nombre d'étapes du voyage déjà annoncées à l'écran. */
    val journeySeen: Flow<Int> = context.dataStore.data.map { it[Keys.journeySeen] ?: 0 }

    suspend fun setJourneySeen(count: Int) = context.dataStore.edit { it[Keys.journeySeen] = count }

    /** Le voyage en cours, le nombre total de pas à son départ et les voyages finis. */
    val journey: Flow<JourneySettings> = context.dataStore.data.map { p ->
        JourneySettings(
            current = p[Keys.journeyCurrent] ?: WorldTour.journey.id,
            startSteps = p[Keys.journeyStartSteps] ?: 0L,
            done = p[Keys.journeysDone] ?: emptySet(),
            seen = p[Keys.journeySeen] ?: 0,
        )
    }

    suspend fun currentJourney(): JourneySettings = journey.first()

    /** Commence un nouveau voyage : ses escales repartent de zéro, aucune n'est encore annoncée. */
    suspend fun startJourney(id: String, startSteps: Long, done: Set<String>) = context.dataStore.edit {
        it[Keys.journeyCurrent] = id
        it[Keys.journeyStartSteps] = startSteps
        it[Keys.journeysDone] = done
        it[Keys.journeySeen] = 0
    }

    val reminders: Flow<ReminderSettings> = context.dataStore.data.map { p ->
        ReminderSettings(
            morningOn = p[Keys.morningOn] ?: false,
            morningMinute = p[Keys.morningMinute] ?: ReminderSettings.DEFAULT_MORNING,
            eveningOn = p[Keys.eveningOn] ?: false,
            eveningMinute = p[Keys.eveningMinute] ?: ReminderSettings.DEFAULT_EVENING,
            weeklyOn = p[Keys.weeklyOn] ?: true,
            weeklyMinute = p[Keys.weeklyMinute] ?: ReminderSettings.DEFAULT_WEEKLY,
            hideOnLockScreen = p[Keys.hideOnLockScreen] ?: true,
            overdueOn = p[Keys.overdueOn] ?: true,
            overdueMinute = p[Keys.overdueMinute] ?: ReminderSettings.DEFAULT_OVERDUE,
            alertOn = p[Keys.alertOn] ?: true,
            alertMinute = p[Keys.alertMinute] ?: ReminderSettings.DEFAULT_ALERT,
            alertGoal = p[Keys.alertGoal] ?: ReminderSettings.DEFAULT_ALERT_GOAL,
        )
    }

    /** Pénalités de fin de journée (désactivées par défaut). */
    val penalties: Flow<PenaltySettings> = context.dataStore.data.map { p ->
        val d = PenaltySettings()
        PenaltySettings(
            on = p[Keys.penOn] ?: false,
            minTasks = p[Keys.penMin] ?: d.minTasks,
            xpPerMissing = p[Keys.penXp] ?: d.xpPerMissing,
            goldPerMissing = p[Keys.penGold] ?: d.goldPerMissing,
            maxXp = p[Keys.penMaxXp] ?: d.maxXp,
            maxGold = p[Keys.penMaxGold] ?: d.maxGold,
            restDays = p[Keys.penRest]?.let { PenaltySettings.restFromMask(it) } ?: d.restDays,
            paused = p[Keys.penPaused] ?: false,
            startDay = p[Keys.penStart] ?: 0L,
        ).sanitized()
    }

    suspend fun currentPenalties(): PenaltySettings = penalties.first()

    /** Enregistre les pénalités. Quand on les allume, elles ne valent qu'à partir d'aujourd'hui (rien n'est rétroactif). */
    suspend fun setPenalties(new: PenaltySettings, today: Long = java.time.LocalDate.now().toEpochDay()) {
        val old = currentPenalties()
        val clean = new.sanitized()
        context.dataStore.edit {
            it[Keys.penOn] = clean.on
            it[Keys.penMin] = clean.minTasks
            it[Keys.penXp] = clean.xpPerMissing
            it[Keys.penGold] = clean.goldPerMissing
            it[Keys.penMaxXp] = clean.maxXp
            it[Keys.penMaxGold] = clean.maxGold
            it[Keys.penRest] = PenaltySettings.restMask(clean.restDays)
            it[Keys.penPaused] = clean.paused
            if (clean.on && !old.on) {
                it[Keys.penStart] = today
                // Rien avant aujourd'hui n'est jamais examiné.
                it[Keys.penSettled] = today - 1
            }
        }
    }

    /** Dernier jour déjà examiné pour les pénalités (0 si aucun). */
    suspend fun penaltySettledThrough(): Long = context.dataStore.data.first()[Keys.penSettled] ?: 0L

    suspend fun setPenaltySettledThrough(day: Long) = context.dataStore.edit { it[Keys.penSettled] = day }

    suspend fun currentReminders(): ReminderSettings = reminders.first()

    suspend fun setReminders(r: ReminderSettings) = context.dataStore.edit {
        it[Keys.morningOn] = r.morningOn
        it[Keys.morningMinute] = r.morningMinute.coerceIn(0, 24 * 60 - 1)
        it[Keys.eveningOn] = r.eveningOn
        it[Keys.eveningMinute] = r.eveningMinute.coerceIn(0, 24 * 60 - 1)
        it[Keys.weeklyOn] = r.weeklyOn
        it[Keys.weeklyMinute] = r.weeklyMinute.coerceIn(0, 24 * 60 - 1)
        it[Keys.hideOnLockScreen] = r.hideOnLockScreen
        it[Keys.overdueOn] = r.overdueOn
        it[Keys.overdueMinute] = r.overdueMinute.coerceIn(0, 24 * 60 - 1)
        it[Keys.alertOn] = r.alertOn
        it[Keys.alertMinute] = r.alertMinute.coerceIn(0, 24 * 60 - 1)
        it[Keys.alertGoal] = r.alertGoal.coerceIn(ReminderSettings.ALERT_GOAL_RANGE)
    }

    val steps: Flow<StepSettings> = context.dataStore.data.map { p ->
        StepSettings(
            goal = p[Keys.goal] ?: 8000,
            stepLengthCm = p[Keys.stepLength] ?: 75,
            source = p[Keys.source]?.let { runCatching { StepSource.valueOf(it) }.getOrNull() } ?: StepSource.NONE,
            adaptive = p[Keys.adaptive] ?: false,
        )
    }

    suspend fun currentSteps(): StepSettings = steps.first()

    suspend fun setGoal(goal: Int) = context.dataStore.edit { it[Keys.goal] = goal.coerceIn(500, 50_000) }
    suspend fun setStepLength(cm: Int) = context.dataStore.edit { it[Keys.stepLength] = cm.coerceIn(30, 150) }
    suspend fun setSource(source: StepSource) = context.dataStore.edit { it[Keys.source] = source.name }

    /** État du compteur du capteur : (dernière valeur lue, jour, pas du jour). */
    suspend fun sensorState(): Triple<Float?, Long?, Long> {
        val p = context.dataStore.data.first()
        return Triple(p[Keys.sensorLastCounter], p[Keys.sensorDay], p[Keys.sensorToday] ?: 0L)
    }

    suspend fun saveSensorState(counter: Float, day: Long, todaySteps: Long) = context.dataStore.edit {
        it[Keys.sensorLastCounter] = counter
        it[Keys.sensorDay] = day
        it[Keys.sensorToday] = todaySteps
    }
}

/** Où l'on en est des voyages. [seen] compte les escales du voyage en cours déjà annoncées. */
data class JourneySettings(
    val current: String = WorldTour.journey.id,
    val startSteps: Long = 0L,
    val done: Set<String> = emptySet(),
    val seen: Int = 0,
)
