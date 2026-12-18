package app.sentier.data

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.sentier.domain.PenaltySettings
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class PenaltyRepositoryTest {
    // Un mardi : la veille (lundi) n'est pas un jour de repos.
    private val today = LocalDate.of(2026, 12, 22)
    private val yesterday = today.minusDays(1)
    private lateinit var db: AppDatabase
    private lateinit var game: GameRepository
    private lateinit var tasks: TaskRepository
    private lateinit var repo: PenaltyRepository
    private val on = PenaltySettings(on = true, startDay = today.minusDays(10).toEpochDay())

    @Before
    fun setUp() {
        db = AppDatabase.create(ApplicationProvider.getApplicationContext(), inMemory = true)
        game = GameRepository(db.gameDao()) { today }
        tasks = TaskRepository(db.taskDao(), game) { today }
        repo = PenaltyRepository(db.gameDao(), db.taskDao(), game)
    }

    @After
    fun tearDown() = db.close()

    private suspend fun doneOn(day: LocalDate, n: Int) {
        repeat(n) {
            db.gameDao().insertEvent(GameEvent(kind = GameEvent.TASK, refId = 100L + it, day = day.toEpochDay(), xp = 10, gold = 2))
        }
    }

    private suspend fun plan(n: Int, day: LocalDate) = repeat(n) { tasks.addTask("P$it", dueDay = day) }

    private suspend fun xp() = game.observe().first().totalXp
    private suspend fun gold() = game.observe().first().gold
    private val since get() = today.minusDays(2).toEpochDay()

    @Test
    fun offMeansNothingIsEverTaken() = runBlocking {
        doneOn(yesterday.minusDays(1), 5)
        plan(5, yesterday)
        val run = repo.settle(on.copy(on = false), since)
        assertTrue(run.applied.isEmpty())
        assertEquals(50, xp())
    }

    @Test
    fun missingTasksCostXpAndGold() = runBlocking {
        doneOn(yesterday.minusDays(3), 10) // 100 XP en réserve
        doneOn(yesterday, 1)
        plan(4, yesterday)
        val before = xp()
        val run = repo.settle(on, since)
        assertEquals(1, run.applied.size)
        assertEquals(20, run.applied.first().xp)
        assertEquals(4, run.applied.first().gold)
        assertEquals(before - 20, xp())
        assertEquals(today.minusDays(1).toEpochDay(), run.settledThrough)
    }

    @Test
    fun aDayIsOnlyChargedOnce() = runBlocking {
        doneOn(yesterday.minusDays(3), 10)
        plan(4, yesterday)
        repo.settle(on, since)
        val after = xp()
        val again = repo.settle(on, since)
        assertTrue(again.applied.isEmpty())
        assertEquals(after, xp())
    }

    @Test
    fun nothingPlannedNothingTaken() = runBlocking {
        doneOn(yesterday.minusDays(3), 10)
        val run = repo.settle(on, since)
        assertTrue(run.applied.isEmpty())
    }

    @Test
    fun enoughTasksMeansNoPenalty() = runBlocking {
        doneOn(yesterday.minusDays(3), 10)
        doneOn(yesterday, 3)
        plan(5, yesterday)
        assertTrue(repo.settle(on, since).applied.isEmpty())
    }

    @Test
    fun restDayAndPauseAreForgiven() = runBlocking {
        doneOn(yesterday.minusDays(3), 10)
        plan(4, yesterday)
        // Lundi en repos.
        assertTrue(repo.settle(on.copy(restDays = setOf(1)), since).applied.isEmpty())
        assertTrue(repo.settle(on.copy(paused = true), since).applied.isEmpty())
    }

    @Test
    fun neverBeforeActivationDay() = runBlocking {
        doneOn(yesterday.minusDays(3), 10)
        plan(4, yesterday)
        val run = repo.settle(on.copy(startDay = today.toEpochDay()), since)
        assertTrue(run.applied.isEmpty())
    }

    @Test
    fun neverLoseALevelOrGoldYouDoNotHave() = runBlocking {
        // 10 XP gagnés seulement : on ne peut pas perdre plus que cela.
        doneOn(yesterday.minusDays(3), 1)
        plan(4, yesterday)
        val run = repo.settle(on, since)
        assertEquals(10, run.applied.first().xp)
        assertEquals(2, run.applied.first().gold)
        assertEquals(0, xp())
        assertEquals(0, gold())
    }

    @Test
    fun penaltyDoesNotCountAsAnActiveDay() = runBlocking {
        doneOn(yesterday.minusDays(3), 10)
        plan(4, yesterday)
        repo.settle(on, since)
        val streak = game.observe().first().streak
        assertTrue(!streak.activeToday)
        assertTrue(yesterday.toEpochDay() !in db.gameDao().observeActiveDays().first())
    }

    @Test
    fun longAbsenceOnlyLooksBackOneWeek() = runBlocking {
        doneOn(today.minusDays(40), 20)
        plan(4, today.minusDays(30))
        val run = repo.settle(on.copy(startDay = 0), today.minusDays(30).toEpochDay())
        assertTrue(run.applied.size <= PenaltyRepository.MAX_BACKLOG.toInt())
    }
}
