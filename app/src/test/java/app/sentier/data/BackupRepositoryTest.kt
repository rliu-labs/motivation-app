package app.sentier.data

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.sentier.domain.AppLanguage
import app.sentier.domain.HabitTemplates
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class BackupRepositoryTest {

    private val today = LocalDate.of(2026, 11, 27)
    private val context get() = ApplicationProvider.getApplicationContext<android.content.Context>()
    private lateinit var source: AppDatabase
    private lateinit var target: AppDatabase
    private lateinit var settings: Settings

    @Before
    fun setUp() {
        source = AppDatabase.create(context, inMemory = true)
        target = AppDatabase.create(context, inMemory = true)
        settings = Settings(context)
    }

    @After
    fun tearDown() {
        source.close()
        target.close()
    }

    private suspend fun fill() {
        val game = GameRepository(source.gameDao()) { today }
        val tasks = TaskRepository(source.taskDao(), game) { today }
        val habits = HabitRepository(source.habitDao(), game) { today }
        val parent = tasks.addTask("Faire les courses", dueDay = today)
        tasks.addTask("Pain", parentId = parent)
        tasks.complete(tasks.addTask("Appeler le dentiste", dueDay = today))
        val water = habits.getHabit(habits.addFromTemplate(HabitTemplates.first { it.name == "Boire de l'eau" }))!!
        habits.setValue(water, today, 8.0)
        habits.setValue(water, today.minusDays(1), 5.5)
        habits.setNote(water.id, today, "Une bouteille au bureau, ça aide.")
        source.habitDao().putSteps(DailySteps(today.toEpochDay(), 9_120))
        game.addReward("Un café en terrasse", 25)
    }

    @Test
    fun exportThenRestoreGivesTheSameData() = runBlocking {
        fill()
        settings.setGoal(9_000)
        settings.addTreasuresSeen(listOf("compass"))
        settings.setLanguage(AppLanguage.EN)
        settings.setHealthAuto(true)
        settings.setFreezeNotified(3)
        val text = BackupRepository(source, settings).export()

        // Réglages modifiés entre-temps : la restauration les remet.
        settings.setGoal(6_000)
        settings.setLanguage(AppLanguage.FR)
        settings.setHealthAuto(false)
        settings.setFreezeNotified(0)
        val repo = BackupRepository(target, settings)
        val file = repo.read(text)
        assertEquals(3, file.tasks)
        assertEquals(1, file.habits)
        repo.restore(file)
        assertEquals(3, settings.freezeNotified())

        val tasks = target.taskDao()
        assertEquals(
            source.taskDao().observeTasks(null).first().map { it.title }.sorted(),
            tasks.observeTasks(null).first().map { it.title }.sorted(),
        )
        assertEquals(listOf(5.5, 8.0), target.habitDao().observeLogsSince(0).first().map { it.value }.sorted())
        assertEquals(9_120L, target.habitDao().observeTotalSteps().first())
        val waterId = target.habitDao().observeHabits().first().single().id
        assertEquals(listOf("Une bouteille au bureau, ça aide."), target.habitDao().observeNotes(waterId).first().map { it.text })
        val game = GameRepository(target.gameDao()) { today }.observe().first()
        assertEquals(GameRepository(source.gameDao()) { today }.observe().first().totalXp, game.totalXp)
        assertTrue(game.rewards.any { it.name == "Un café en terrasse" })
        assertEquals(9_000, settings.currentSteps().goal)
        assertEquals(setOf("compass"), settings.treasuresSeen.first())
        assertEquals(AppLanguage.EN, settings.language.first())
        assertTrue(settings.healthAuto.first())
        // Les réglages vivent dans un fichier partagé entre les tests : on remet le français.
        settings.setLanguage(AppLanguage.FR)
        settings.setHealthAuto(false)

        // Les nouvelles données continuent normalement après la restauration.
        val newId = TaskRepository(tasks, GameRepository(target.gameDao()) { today }) { today }.addTask("Après")
        assertTrue(newId > 0)
    }

    @Test
    fun restoreReplacesEverything() = runBlocking {
        fill()
        val text = BackupRepository(source, settings).export()
        val tasks = TaskRepository(target.taskDao(), GameRepository(target.gameDao()) { today }) { today }
        tasks.addTask("Tâche qui doit disparaître")
        val repo = BackupRepository(target, settings)
        repo.restore(repo.read(text))
        val titles = target.taskDao().observeTasks(null).first().map { it.title }
        assertTrue("Tâche qui doit disparaître" !in titles)
    }

    @Test
    fun unknownColumnsAreIgnored() = runBlocking {
        fill()
        val json = JSONObject(BackupRepository(source, settings).export())
        val row = json.getJSONObject("tables").getJSONArray("reward").getJSONObject(0)
        row.put("cost) VALUES (1); DROP TABLE task; --", 1)
        val repo = BackupRepository(target, settings)
        repo.restore(repo.read(json.toString()))
        assertEquals(source.taskDao().observeTasks(null).first().size, target.taskDao().observeTasks(null).first().size)
        assertEquals(source.gameDao().observeRewards().first(), target.gameDao().observeRewards().first())
    }

    @Test
    fun badFilesAreRejectedWithoutChangingAnything() = runBlocking {
        val repo = BackupRepository(target, settings)
        TaskRepository(target.taskDao(), GameRepository(target.gameDao()) { today }) { today }.addTask("À garder")
        fun rejects(text: String, message: String) {
            try {
                repo.read(text)
                fail("Le fichier aurait dû être refusé")
            } catch (e: BackupException) {
                assertTrue(e.message!!, e.message!!.contains(message))
            }
        }
        rejects("pas du json", "n'est pas une sauvegarde")
        rejects("""{"format":"autre"}""", "n'est pas une sauvegarde")
        rejects("""{"format":"sentier-sauvegarde","schema":99,"tables":{}}""", "plus récente")
        rejects("""{"format":"sentier-sauvegarde","schema":3,"tables":{}}""", "incomplète")
        rejects("""{"format":"sentier-sauvegarde","schema":2,"tables":{}}""", "trop ancienne")

        // Une ligne impossible (tâche sans titre) : tout est annulé.
        fill()
        val json = JSONObject(BackupRepository(source, settings).export())
        json.getJSONObject("tables").getJSONArray("task").getJSONObject(0).put("title", JSONObject.NULL)
        try {
            repo.restore(repo.read(json.toString()))
            fail("La restauration aurait dû échouer")
        } catch (e: BackupException) {
            assertTrue(e.message!!.contains("rien n'a été modifié"))
        }
        assertEquals(listOf("À garder"), target.taskDao().observeTasks(null).first().map { it.title })
    }

    @Test
    fun habitReminderIsKeptAndOlderBackupsStillRestore() = runBlocking {
        fill()
        val water = source.habitDao().observeHabits().first().single()
        source.habitDao().update(water.copy(reminderMinute = 9 * 60 + 30))
        val text = BackupRepository(source, settings).export()

        val repo = BackupRepository(target, settings)
        repo.restore(repo.read(text))
        assertEquals(9 * 60 + 30, target.habitDao().observeHabits().first().single().reminderMinute)

        // Sauvegarde faite avant les rappels d'habitude (schéma 3, sans la colonne) : toujours lisible.
        val old = JSONObject(text).put("schema", 3)
        val habitsRows = old.getJSONObject("tables").getJSONArray("habit")
        for (i in 0 until habitsRows.length()) habitsRows.getJSONObject(i).remove("reminder_minute")
        // … ni les notes du jour (schéma 5).
        old.getJSONObject("tables").remove("habit_note")
        repo.restore(repo.read(old.toString()))
        val restored = target.habitDao().observeHabits().first().single()
        assertEquals("Boire de l'eau", restored.name)
        assertEquals(null, restored.reminderMinute)
        assertTrue(target.habitDao().observeNotes(restored.id).first().isEmpty())
    }

    @Test
    fun moodsSurviveBackupAndOlderBackupsStillRestore() = runBlocking {
        fill()
        source.habitDao().putMood(Mood(today.toEpochDay(), 5, 1L))
        source.habitDao().putMood(Mood(today.minusDays(1).toEpochDay(), 2, 1L))
        val text = BackupRepository(source, settings).export()

        val repo = BackupRepository(target, settings)
        repo.restore(repo.read(text))
        assertEquals(listOf(2, 5), target.habitDao().observeMoodsSince(0).first().map { it.level })

        // Sauvegarde du schéma 7 (avant l'humeur, sans la table) : toujours lisible, aucune humeur.
        val old = JSONObject(text).put("schema", 7)
        old.getJSONObject("tables").remove("mood")
        repo.restore(repo.read(old.toString()))
        assertTrue(target.habitDao().observeMoodsSince(0).first().isEmpty())
    }

    @Test
    fun newFieldsSurviveBackupAndOlderBackupsStillRestore() = runBlocking {
        fill()
        val water = source.habitDao().observeHabits().first().single()
        source.habitDao().update(water.copy(weekdays = Weekdays.WEEKEND))
        val task = source.taskDao().observeTasks(null).first().first()
        source.taskDao().update(source.taskDao().getTask(task.id)!!.copy(reminderMinute = 8 * 60 + 15))
        val text = BackupRepository(source, settings).export()

        val repo = BackupRepository(target, settings)
        repo.restore(repo.read(text))
        assertEquals(Weekdays.WEEKEND, target.habitDao().observeHabits().first().single().weekdays)
        assertEquals(listOf(8 * 60 + 15), target.taskDao().tasksWithReminder().map { it.reminderMinute })

        // Sauvegarde du schéma 5 (sans ces colonnes) : toujours lisible, valeurs par défaut.
        val old = JSONObject(text).put("schema", 5)
        val habitsRows = old.getJSONObject("tables").getJSONArray("habit")
        for (i in 0 until habitsRows.length()) habitsRows.getJSONObject(i).remove("weekdays")
        val taskRows = old.getJSONObject("tables").getJSONArray("task")
        for (i in 0 until taskRows.length()) taskRows.getJSONObject(i).remove("reminder_minute")
        repo.restore(repo.read(old.toString()))
        assertEquals(0, target.habitDao().observeHabits().first().single().weekdays)
        assertTrue(target.taskDao().tasksWithReminder().isEmpty())
    }

    /** Garde-fou : la sauvegarde contient toutes les tables de la base et suit la version de son schéma. */
    @Test
    fun backupCoversEveryTable() {
        val sql = source.openHelper.readableDatabase
        assertEquals(sql.version, BackupRepository.SCHEMA)
        val tables = mutableSetOf<String>()
        sql.query("SELECT name FROM sqlite_master WHERE type = 'table'").use { c -> while (c.moveToNext()) tables += c.getString(0) }
        val internal = setOf("android_metadata", "room_master_table", "sqlite_sequence")
        assertEquals((tables - internal).sorted(), BackupRepository.TABLES.sorted())
    }

    @Test
    fun purchaseHistorySurvivesBackupAndOldBackupsRebuildIt() = runBlocking {
        fill()
        val game = GameRepository(source.gameDao()) { today }
        val reward = game.observe().first().rewards.first { it.name == "Un café en terrasse" }
        source.gameDao().insertEvent(GameEvent(kind = GameEvent.STEPS, refId = 0, day = today.toEpochDay(), xp = 0, gold = 100))
        assertTrue(game.buy(reward))
        val text = BackupRepository(source, settings).export()

        val repo = BackupRepository(target, settings)
        repo.restore(repo.read(text))
        assertEquals(listOf("Un café en terrasse"), target.gameDao().observePurchases().first().map { it.name })

        // Sauvegarde d'avant l'historique (schéma 6, sans la table) : il est reconstitué depuis le journal.
        val old = JSONObject(text).put("schema", 6)
        old.getJSONObject("tables").remove("reward_purchase")
        repo.restore(repo.read(old.toString()))
        assertEquals(listOf("Un café en terrasse"), target.gameDao().observePurchases().first().map { it.name })
    }

    @Test
    fun appRewardsAndTheirChoiceSurviveBackup() = runBlocking {
        fill()
        val game = GameRepository(source.gameDao()) { today }
        source.gameDao().insertEvent(GameEvent(kind = GameEvent.STEPS, refId = 0, day = today.toEpochDay(), xp = 0, gold = 100))
        val confetti = app.sentier.domain.Cosmetics.byKey("confetti_gold")!!
        assertTrue(game.buyItem(confetti))
        settings.equip(confetti)
        val text = BackupRepository(source, settings).export()

        settings.equip(app.sentier.domain.Cosmetics.default(app.sentier.domain.CosmeticKind.CONFETTI))
        val repo = BackupRepository(target, settings)
        repo.restore(repo.read(text))
        assertEquals(setOf(confetti.id), GameRepository(target.gameDao()) { today }.ownedItems().first())
        assertEquals("confetti_gold", settings.equipped.first().confetti.key)
        // Réglages partagés entre les tests : on remet l'effet d'origine.
        settings.equip(app.sentier.domain.Cosmetics.default(app.sentier.domain.CosmeticKind.CONFETTI))
        Unit
    }

    @Test
    fun everySettingComesBackAndNothingOldRemains() = runBlocking {
        fill()
        settings.setCompanionName("Pixel")
        settings.setRoutine(app.sentier.domain.RoutineKind.MORNING, listOf(3, 1))
        settings.setTop3(today.toEpochDay(), listOf(2, 1))
        settings.setLowEnergyDay(today.toEpochDay())
        settings.setAutoBackup(true, "content://dossier")
        val text = BackupRepository(source, settings).export()
        assertTrue("Le dossier de sauvegarde reste sur ce téléphone", "content://dossier" !in text)

        settings.setCompanionName("Autre")
        settings.setRoutine(app.sentier.domain.RoutineKind.MORNING, emptyList())
        settings.setRoutine(app.sentier.domain.RoutineKind.EVENING, listOf(9))
        settings.setTop3(1, listOf(9))
        settings.setLowEnergyDay(null)
        val repo = BackupRepository(target, settings)
        repo.restore(repo.read(text))
        assertEquals("Pixel", settings.companionName.first())
        assertEquals(listOf(3L, 1L), settings.routine(app.sentier.domain.RoutineKind.MORNING).first())
        assertTrue("Une routine d'avant la restauration ne reste pas", settings.routine(app.sentier.domain.RoutineKind.EVENING).first().isEmpty())
        assertEquals(today.toEpochDay() to listOf(2L, 1L), settings.top3.first())
        assertEquals(today.toEpochDay(), settings.lowEnergyDay.first())
        assertEquals("content://dossier", settings.currentAutoBackup().folder)
        settings.setAutoBackup(false, null)
        Unit
    }

    /** Appli tuée entre le remplacement de la base et celui des réglages : terminé au lancement suivant. */
    @Test
    fun interruptedRestoreIsFinishedOrForgotten() = runBlocking {
        fill()
        settings.setCompanionName("Pixel")
        val text = BackupRepository(source, settings).export()
        val pending = java.io.File(context.noBackupFilesDir, "restauration-en-cours")
        val saved = JSONObject(text).getJSONObject("settings")
        settings.setCompanionName("Avant")

        // Coupure avant la fin de la transaction : la base n'a pas le numéro, tout reste comme avant.
        pending.writeText(JSONObject().put("token", 1234).put("settings", saved).toString())
        val repo = BackupRepository(target, settings)
        assertTrue(repo.wasInterrupted)
        repo.finishInterrupted()
        assertEquals("Avant", settings.companionName.first())
        assertTrue(!repo.wasInterrupted)

        // Coupure juste après : la base a été remplacée, les réglages suivent.
        target.openHelper.writableDatabase.execSQL("PRAGMA application_id = 1234")
        pending.writeText(JSONObject().put("token", 1234).put("settings", saved).toString())
        repo.finishInterrupted()
        assertEquals("Pixel", settings.companionName.first())
        assertTrue(!repo.wasInterrupted)

        // Fichier provisoire illisible : ignoré.
        pending.writeText("{")
        repo.finishInterrupted()
        assertTrue(!repo.wasInterrupted)
        assertEquals("Pixel", settings.companionName.first())
    }

    /** Fichier refusé pendant la restauration : ni la base ni les réglages ne changent. */
    @Test
    fun failedRestoreLeavesSettingsAlone() = runBlocking {
        fill()
        settings.setCompanionName("Pixel")
        val json = JSONObject(BackupRepository(source, settings).export())
        json.getJSONObject("tables").getJSONArray("task").getJSONObject(0).put("title", JSONObject.NULL)
        settings.setCompanionName("Avant")
        val repo = BackupRepository(target, settings)
        try {
            repo.restore(repo.read(json.toString()))
            fail("La restauration aurait dû échouer")
        } catch (e: BackupException) {
            assertEquals("Avant", settings.companionName.first())
            assertTrue(!repo.wasInterrupted)
        }
    }
}
