package app.sentier.data

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.sentier.domain.HabitTemplates
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class HabitRepositoryTest {
    private var today = LocalDate.of(2026, 11, 25)
    private lateinit var db: AppDatabase
    private lateinit var repo: HabitRepository

    @Before
    fun setUp() {
        db = AppDatabase.create(ApplicationProvider.getApplicationContext(), inMemory = true)
        repo = HabitRepository(db.habitDao()) { today }
    }

    @After
    fun tearDown() = db.close()

    @Test
    fun toggleBooleanHabit() = runBlocking {
        val id = repo.addFromTemplate(HabitTemplates.first { it.name == "Méditer" })
        val habit = repo.getHabit(id)!!
        assertTrue(repo.toggle(habit))
        var stats = repo.observeHabitsWithStats().first().single()
        assertTrue(stats.isDoneOn(today.toEpochDay()))
        assertTrue(stats.strength > 0)

        assertFalse(repo.toggle(habit))
        stats = repo.observeHabitsWithStats().first().single()
        assertFalse(stats.isDoneOn(today.toEpochDay()))
        assertEquals(0.0, stats.strength, 1e-9)
    }

    @Test
    fun numericHabitPartialAndComplete() = runBlocking {
        val id = repo.addFromTemplate(HabitTemplates.first { it.name == "Boire de l'eau" })
        val habit = repo.getHabit(id)!!
        repo.setValue(habit, today, 4.0)
        var stats = repo.observeHabitsWithStats().first().single()
        assertEquals(0.5, stats.completionOn(today.toEpochDay()), 1e-9)
        assertFalse(stats.isDoneOn(today.toEpochDay()))

        repo.setValue(habit, today, 8.0)
        stats = repo.observeHabitsWithStats().first().single()
        assertTrue(stats.isDoneOn(today.toEpochDay()))

        repo.setValue(habit, today, 0.0)
        stats = repo.observeHabitsWithStats().first().single()
        assertTrue(stats.values.isEmpty())
    }

    @Test
    fun strengthGrowsOverDays() = runBlocking {
        val created = today
        val id = repo.addFromTemplate(HabitTemplates.first { it.name == "Méditer" })
        val habit = repo.getHabit(id)!!
        for (i in 0 until 14) repo.toggle(habit, created.plusDays(i.toLong()))
        today = created.plusDays(13)
        repo = HabitRepository(db.habitDao()) { today }
        val stats = repo.observeHabitsWithStats().first().single()
        assertTrue("force ${stats.strength}", stats.strength > 0.5)
    }

    @Test
    fun deletingHabitDeletesLogs() = runBlocking {
        val id = repo.addFromTemplate(HabitTemplates.first())
        val habit = repo.getHabit(id)!!
        repo.setValue(habit, today, 3.0)
        repo.delete(habit)
        assertTrue(db.habitDao().observeLogsSince(0).first().isEmpty())
    }

    @Test
    fun dailyNoteIsSavedTrimmedAndErased() = runBlocking {
        val id = repo.addFromTemplate(HabitTemplates.first { it.name == "Méditer" })
        repo.setNote(id, today, "  10 minutes, calme retrouvé.  ")
        repo.setNote(id, today.minusDays(1), "Difficile de se concentrer")
        assertEquals(mapOf(id to "10 minutes, calme retrouvé."), repo.observeNotesOn(today).first())
        assertEquals(
            listOf("10 minutes, calme retrouvé.", "Difficile de se concentrer"),
            repo.observeNotes(id).first().map { it.text },
        )

        // Réécrire remplace, un texte vide efface, un texte trop long est coupé.
        repo.setNote(id, today, "Encore mieux")
        assertEquals("Encore mieux", repo.observeNotesOn(today).first()[id])
        repo.setNote(id, today, "   ")
        assertTrue(repo.observeNotesOn(today).first().isEmpty())
        repo.setNote(id, today, "x".repeat(HabitNote.MAX_LENGTH + 50))
        assertEquals(HabitNote.MAX_LENGTH, repo.observeNotesOn(today).first()[id]!!.length)

        // Supprimer l'habitude supprime son journal.
        repo.delete(repo.getHabit(id)!!)
        assertTrue(repo.observeNotes(id).first().isEmpty())
    }

    @Test
    fun slipIsNeverCountedAsDoneAndCanBeUndone() = runBlocking {
        val id = repo.addHabit(Habit(name = "Sucre", color = 0, type = Habit.TYPE_AVOID, createdDay = 0))
        val habit = repo.getHabit(id)!!
        repo.toggle(habit)
        assertTrue(repo.toggleRelapse(habit))
        var stats = repo.observeHabitWithStats(id).first()!!
        assertFalse(stats.isDoneOn(today.toEpochDay()))
        assertTrue(stats.isRelapseOn(today.toEpochDay()))
        assertFalse(repo.toggleRelapse(habit))
        stats = repo.observeHabitWithStats(id).first()!!
        assertFalse(stats.isRelapseOn(today.toEpochDay()))
        // « J'ai tenu » remplace un écart noté par erreur.
        repo.toggleRelapse(habit)
        assertTrue(repo.toggle(habit))
    }


    @Test
    fun pauseKeepsTheStreakAndCanBeResumed() = runBlocking {
        val id = repo.addHabit(Habit(name = "Lire", color = 0, createdDay = 0))
        val habit = repo.getHabit(id)!!
        val t = today.toEpochDay()
        repo.toggle(habit, today.minusDays(3))
        repo.skip(habit, today.minusDays(2))
        repo.skip(habit, today.minusDays(1))
        repo.pause(habit, 3)
        var stats = repo.observeHabitWithStats(id).first()!!
        assertEquals(t + 2, stats.pausedUntil(t))
        val start = stats.values.keys.min()
        val streak = app.sentier.domain.HabitInsights.currentStreak(stats.habit, t, start, stats::isDoneOn, stats::isSkippedOn)
        assertEquals(1, streak.count)
        repo.resume(habit)
        stats = repo.observeHabitWithStats(id).first()!!
        assertEquals(null, stats.pausedUntil(t))
        assertTrue(stats.isSkippedOn(t - 1))
    }


    @Test
    fun oldCorrectionsEarnNothing() {
        assertTrue(repo.correctionRewards(today.minusDays(6)))
        assertFalse(repo.correctionRewards(today.minusDays(7)))
    }

}
