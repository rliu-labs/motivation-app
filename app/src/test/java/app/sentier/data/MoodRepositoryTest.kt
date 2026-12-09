package app.sentier.data

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.sentier.domain.HabitTemplates
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class MoodRepositoryTest {

    private val today = LocalDate.of(2026, 11, 27)
    private lateinit var db: AppDatabase
    private lateinit var moods: MoodRepository

    @Before
    fun setUp() {
        db = AppDatabase.create(ApplicationProvider.getApplicationContext(), inMemory = true)
        moods = MoodRepository(db.habitDao(), { today }, { 42L })
    }

    @After
    fun tearDown() = db.close()

    @Test
    fun oneMoodPerDayCanBeChangedAndCleared() = runBlocking {
        assertNull(moods.observeToday().first())
        moods.set(3)
        moods.set(5)
        assertEquals(5, moods.observeToday().first()!!.level)
        assertEquals(1, db.habitDao().observeMoodsSince(0).first().size)
        moods.clear()
        assertNull(moods.observeToday().first())
    }

    @Test
    fun refusesLevelsOutsideOneToFive() = runBlocking {
        for (bad in listOf(0, 6, -1)) {
            try {
                moods.set(bad)
                fail("Le niveau $bad aurait dû être refusé")
            } catch (_: IllegalArgumentException) {
            }
        }
        assertTrue(db.habitDao().observeMoodsSince(0).first().isEmpty())
    }

    @Test
    fun statsCrossMoodWithStepsAndSleep() = runBlocking {
        val game = GameRepository(db.gameDao()) { today }
        val habits = HabitRepository(db.habitDao(), game) { today }
        val stats = StatsRepository(db.gameDao(), db.habitDao(), habits) { today }
        val sleep = habits.getHabit(habits.addFromTemplate(HabitTemplates.first { it.icon == "sleep" }))!!
        // Trois bonnes journées (beaucoup de pas, nuit longue) et trois autres (peu de pas, nuit courte).
        for (i in 0 until 6) {
            val day = today.minusDays(i.toLong())
            val good = i < 3
            moods.set(if (good) 5 else 2, day)
            db.habitDao().putSteps(DailySteps(day.toEpochDay(), if (good) 10_000 else 4_000))
            habits.setValue(sleep, day, if (good) 8.0 else 6.0)
        }
        val week = stats.observe(StatsPeriod.WEEK).first()
        assertEquals(6, week.moodDays)
        assertEquals(3.5, week.moodAverage, 0.001)
        assertEquals(7, week.moodLevels.size)
        assertEquals(5f, week.moodLevels.last(), 0f)
        assertEquals(0f, week.moodLevels.first(), 0f)
        assertTrue(week.stepsByMood.comparable)
        assertEquals(10_000.0, week.stepsByMood.goodDays, 0.001)
        assertEquals(4_000.0, week.stepsByMood.otherDays, 0.001)
        assertEquals(8.0, week.sleepByMood.goodDays, 0.001)
        assertEquals(6.0, week.sleepByMood.otherDays, 0.001)
        // Le graphique de l'année a un point par mois.
        assertEquals(12, stats.observe(StatsPeriod.YEAR).first().moodLevels.size)
    }
}
