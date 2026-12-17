package app.sentier.data

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import app.sentier.domain.GameRules
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class GameRepositoryTest {

    private val today = LocalDate.of(2026, 11, 26)
    private lateinit var db: AppDatabase
    private lateinit var game: GameRepository
    private lateinit var tasks: TaskRepository
    private lateinit var habits: HabitRepository

    @Before
    fun setUp() {
        db = AppDatabase.create(ApplicationProvider.getApplicationContext(), inMemory = true)
        game = GameRepository(db.gameDao()) { today }
        tasks = TaskRepository(db.taskDao(), game) { today }
        habits = HabitRepository(db.habitDao(), game) { today }
    }

    @After
    fun tearDown() = db.close()

    @Test
    fun top3BonusIsPaidOncePerDay() = runBlocking {
        val first = game.onTop3Done()
        assertEquals(GameRules.TOP3_BONUS_XP, first!!.xp)
        assertNull(game.onTop3Done())
        assertEquals(GameRules.TOP3_BONUS_XP, game.observe().first().totalXp)
    }

    @Test
    fun chestUnlocksAfterThreeActionsAndOpensOncePerDay() = runBlocking {
        assertNull(game.openChest())
        (1..3).forEach { tasks.complete(tasks.addTask("T$it")) }
        assertTrue(game.chestState().ready)
        val reward = game.openChest()
        assertTrue(reward != null)
        assertNull(game.openChest())
        assertTrue(game.chestState().opened)
        // Le coffre ne compte pas comme une action : la série ne change pas.
        assertEquals(1, db.gameDao().observeActiveDays().first().size)
    }

    @Test
    fun focusSessionPaysOnceAndIsNotAnActivity() = runBlocking {
        val gain = game.onFocusDone(1_000_000L, 25)!!
        assertEquals(20, gain.xp)
        assertNull(game.onFocusDone(1_000_000L, 25))
        assertEquals(0, db.gameDao().observeActiveDays().first().size)
        assertEquals(FocusSession(5L, 25, "Écrire"), FocusSession.parse(FocusSession(5L, 25, "Écrire").encode()))
        assertNull(FocusSession.parse("n'importe quoi"))
    }

    @Test
    fun routineBonusIsPaidOncePerRoutineAndDay() = runBlocking {
        val morning = game.onRoutineDone(app.sentier.domain.RoutineKind.MORNING)
        assertEquals(GameRules.ROUTINE_BONUS_XP, morning!!.xp)
        assertNull(game.onRoutineDone(app.sentier.domain.RoutineKind.MORNING))
        assertTrue(game.onRoutineDone(app.sentier.domain.RoutineKind.EVENING) != null)
        assertEquals(0, db.gameDao().observeActiveDays().first().size)
    }

    @Test
    fun bonusAfterFiveTasksOncePerDayAndUndoRemovesIt() = runBlocking {
        val ids = (1..7).map { tasks.addTask("T$it") }
        val results = ids.map { tasks.complete(it)!! }
        // Les cinq premières : pas de bonus. La sixième : bonus. La septième : pas de second bonus.
        assertTrue(results.take(5).all { it.gain!!.bonusXp == 0 })
        assertEquals(GameRules.DAILY_BONUS_XP, results[5].gain!!.bonusXp)
        assertEquals(10 + GameRules.DAILY_BONUS_XP, results[5].gain!!.xp)
        assertEquals(0, results[6].gain!!.bonusXp)
        assertEquals(7 * 10 + GameRules.DAILY_BONUS_XP, game.observe().first().totalXp)

        // En annulant jusqu'à 5 tâches, le bonus part avec.
        tasks.undo(results[6])
        assertEquals(6 * 10 + GameRules.DAILY_BONUS_XP, game.observe().first().totalXp)
        tasks.undo(results[5])
        assertEquals(5 * 10, game.observe().first().totalXp)
        // Et il revient si on revalide.
        assertEquals(GameRules.DAILY_BONUS_XP, tasks.complete(ids[5])!!.gain!!.bonusXp)
    }

    @Test
    fun cheersAreSentForTasksAndHabits() = runBlocking {
        val received = mutableListOf<Cheer>()
        val job = kotlinx.coroutines.CoroutineScope(Dispatchers.Unconfined).launch { game.cheers.toList(received) }
        tasks.complete(tasks.addTask("Ranger"))
        val water = habits.getHabit(habits.addFromTemplate(app.sentier.domain.HabitTemplates.first()))!!
        habits.toggle(water)
        job.cancel()
        assertEquals(listOf(true, false), received.map { it.isTask })
        assertEquals("Ranger", received[0].name)
        assertEquals(1, received[0].doneToday)
        assertEquals(1, received[1].doneToday)
    }

    @Test
    fun exampleRewardsExist() = runBlocking {
        assertEquals(3, game.observe().first().rewards.size)
    }

    @Test
    fun completingATaskGivesXpAndGoldAndUndoTakesThemBack() = runBlocking {
        val id = tasks.addTask("Difficile")
        tasks.update(db.taskDao().getTask(id)!!.copy(difficulty = 3))
        val result = tasks.complete(id)!!
        assertEquals(Gain(30, 6), result.gain)
        var state = game.observe().first()
        assertEquals(30, state.totalXp)
        assertEquals(6, state.gold)
        assertEquals(1, state.streak.current)

        tasks.undo(result)
        state = game.observe().first()
        assertEquals(0, state.totalXp)
        assertEquals(0, state.gold)
    }

    @Test
    fun uncompletingATaskTakesTheGainBack() = runBlocking {
        val id = tasks.addTask("Simple")
        tasks.complete(id)
        tasks.uncomplete(id)
        assertEquals(0, game.observe().first().totalXp)
    }

    @Test
    fun repeatedTaskGivesXpEachTime() = runBlocking {
        val id = tasks.addTask("Arroser", dueDay = today)
        tasks.update(db.taskDao().getTask(id)!!.copy(recurrence = "FREQ=DAILY"))
        tasks.complete(id)
        tasks.complete(id)
        assertEquals(20, game.observe().first().totalXp)
    }

    @Test
    fun habitRewardsOncePerDay() = runBlocking {
        val habit = habits.getHabit(habits.addHabit(Habit(name = "Méditer", color = 0, createdDay = 0)))!!
        assertTrue(habits.toggle(habit))
        assertEquals(10, game.observe().first().totalXp)
        assertFalse(habits.toggle(habit))
        assertEquals(0, game.observe().first().totalXp)

        val water = habits.getHabit(
            habits.addHabit(Habit(name = "Eau", color = 0, type = Habit.TYPE_NUMERIC, target = 8.0, createdDay = 0))
        )!!
        habits.setValue(water, today, 4.0)
        assertEquals(0, game.observe().first().totalXp)
        habits.setValue(water, today, 8.0)
        habits.setValue(water, today, 9.0)
        assertEquals(10, game.observe().first().totalXp)
        habits.setValue(water, today, 2.0)
        assertEquals(0, game.observe().first().totalXp)
    }

    @Test
    fun buyingNeedsEnoughGold() = runBlocking {
        val reward = game.observe().first().rewards.first { it.cost == 20 }
        assertFalse(game.buy(reward))
        repeat(5) { tasks.complete(tasks.addTask("T$it")) }
        assertEquals(10, game.observe().first().gold)
        game.onStepsGoal(today.toEpochDay())
        game.onStepsGoal(today.toEpochDay())
        val days = (1L..3L).map { today.minusDays(it).toEpochDay() }
        days.forEach { game.onStepsGoal(it) }
        // 5 tâches (10 or) + 4 jours d'objectif de pas (16 or) = 26 or.
        assertEquals(26, game.observe().first().gold)
        assertTrue(game.buy(reward))
        val state = game.observe().first()
        assertEquals(6, state.gold)
        assertTrue(state.badges.first { it.id == "reward_1" }.unlocked)
        // Un achat ne compte pas comme une journée active.
        assertEquals(4, state.streak.current)
    }

    @Test
    fun twoQuickTapsCannotSpendTheSameGoldTwice() = runBlocking {
        val reward = game.observe().first().rewards.first { it.cost == 20 }
        repeat(15) { tasks.complete(tasks.addTask("T$it")) } // 30 or : assez pour un seul achat
        val results = (1..2).map { async(Dispatchers.Default) { game.buy(reward) } }.awaitAll()
        assertEquals(1, results.count { it })
        // 15 tâches = 30 or, plus 5 or du bonus de la journée productive, moins l'achat de 20.
        assertEquals(15, game.observe().first().gold)
    }

    @Test
    fun buyAFreezeWithGold() = runBlocking {
        // Le gel de bienvenue est déjà là.
        assertEquals(1, game.observe().first().streak.freezes)
        assertFalse(game.buyFreeze()) // pas encore d'or
        repeat(20) { tasks.complete(tasks.addTask("T$it")) } // 20 x 2 or
        assertTrue(game.buyFreeze())
        val state = game.observe().first()
        assertEquals(2, state.streak.freezes)
        // 20 tâches = 40 or + 5 or de bonus (une fois par jour), moins le gel.
        assertEquals(5, state.gold)
        // Réserve pleine : plus d'achat possible.
        repeat(20) { tasks.complete(tasks.addTask("U$it")) }
        assertFalse(game.buyFreeze())
        // Un achat de gel ne débloque pas le badge de la boutique.
        assertFalse(state.badges.first { it.id == "reward_1" }.unlocked)
    }

    @Test
    fun rewardsCanBeEdited() = runBlocking {
        val id = game.addReward("  Un café  ", 15)
        val reward = game.observe().first().rewards.first { it.id == id }
        assertEquals("Un café", reward.name)
        game.updateReward(reward.copy(cost = 0))
        assertEquals(1, game.observe().first().rewards.first { it.id == id }.cost)
        game.deleteReward(reward)
        assertNull(game.observe().first().rewards.firstOrNull { it.id == id })
    }

    @Test
    fun purchasesAreKeptInHistoryEvenIfTheRewardChanges() = runBlocking {
        val id = game.addReward("Un resto", 5, icon = "cake")
        val reward = game.observe().first().rewards.first { it.id == id }
        repeat(5) { tasks.complete(tasks.addTask("T$it")) } // 10 or
        assertTrue(game.buy(reward))
        assertFalse(game.buy(reward.copy(cost = 500))) // pas assez d'or : rien dans l'historique
        // La récompense est renommée puis supprimée : l'historique garde ce qui a été obtenu.
        game.updateReward(reward.copy(name = "Autre chose", cost = 9))
        game.deleteReward(reward)
        val history = game.purchases().first()
        assertEquals(1, history.size)
        assertEquals("Un resto", history.single().name)
        assertEquals("cake", history.single().icon)
        assertEquals(5, history.single().cost)
        assertEquals(today.toEpochDay(), history.single().day)
    }

    @Test
    fun historyCanBeRebuiltFromTheGameLog() = runBlocking {
        val id = game.addReward("Un café", 3, icon = "star")
        db.gameDao().insertEvent(GameEvent(kind = GameEvent.PURCHASE, refId = id, day = 20_000, xp = 0, gold = -3))
        db.gameDao().insertEvent(GameEvent(kind = GameEvent.PURCHASE, refId = 9_999, day = 20_001, xp = 0, gold = -7))
        AppDatabase.backfillPurchases(db.openHelper.writableDatabase)
        val history = game.purchases().first()
        assertEquals(listOf(20_001L, 20_000L), history.map { it.day })
        assertEquals(listOf(7, 3), history.map { it.cost })
        assertEquals("Un café", history.last().name)
        assertEquals("star", history.last().icon)
        assertEquals("gift", history.first().icon) // récompense supprimée : icône par défaut
    }

    @Test
    fun appRewardsAreBoughtOnceWithGoldAndDoNotCountAsActivity() = runBlocking {
        val theme = app.sentier.domain.Cosmetics.byKey("theme_ocean")!! // 60 or
        assertFalse(game.buyItem(theme)) // pas d'or
        db.gameDao().insertEvent(GameEvent(kind = GameEvent.STEPS, refId = 0, day = today.minusDays(5).toEpochDay(), xp = 0, gold = 100))
        val streakBefore = game.observe().first().streak
        assertTrue(game.buyItem(theme))
        assertFalse(game.buyItem(theme)) // déjà à soi : pas de second achat
        assertFalse(game.buyItem(app.sentier.domain.Cosmetics.default(app.sentier.domain.CosmeticKind.THEME))) // offert : rien à acheter
        assertEquals(setOf(theme.id), game.ownedItems().first())
        val state = game.observe().first()
        assertEquals(40, state.gold)
        // L'achat n'est pas une action : il ne prolonge pas la série et ne compte pas comme une récompense réelle.
        assertEquals(streakBefore, state.streak)
        assertFalse(state.badges.first { it.id == "reward_1" }.unlocked)
        assertTrue(game.purchases().first().isEmpty())
    }
}
