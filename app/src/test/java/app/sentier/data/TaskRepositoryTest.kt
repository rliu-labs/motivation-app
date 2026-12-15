package app.sentier.data

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.sentier.domain.Recurrence
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class TaskRepositoryTest {

    private val today = LocalDate.of(2026, 11, 25)
    private lateinit var db: AppDatabase
    private lateinit var repo: TaskRepository

    @Before
    fun setUp() {
        db = AppDatabase.create(ApplicationProvider.getApplicationContext(), inMemory = true)
        repo = TaskRepository(db.taskDao()) { today }
    }

    @After
    fun tearDown() = db.close()

    @Test
    fun seedListsExist() = runBlocking {
        assertEquals(listOf("Perso", "Maison", "Travail"), repo.observeLists().first().map { it.name })
    }

    @Test
    fun todayShowsDueAndOverdueButNotFuture() = runBlocking {
        repo.addTask("Aujourd'hui", dueDay = today)
        repo.addTask("En retard", dueDay = today.minusDays(2))
        repo.addTask("Demain", dueDay = today.plusDays(1))
        repo.addTask("Sans date")
        val titles = repo.observeToday().first().map { it.title }.toSet()
        assertEquals(setOf("Aujourd'hui", "En retard"), titles)
    }

    @Test
    fun completeSimpleTask() = runBlocking {
        val id = repo.addTask("Courses", dueDay = today)
        val result = repo.complete(id)
        assertNotNull(result)
        assertNull(result!!.nextDue)
        val task = db.taskDao().getTask(id)!!
        assertTrue(task.isCompleted)
        assertEquals(1, task.completionCount)
        // Toujours visible aujourd'hui, dans « Fait ».
        assertEquals(listOf(id), repo.observeToday().first().map { it.id })

        repo.uncomplete(id)
        assertNull(db.taskDao().getTask(id)!!.completedAt)
    }

    @Test
    fun completeRecurringTaskMovesDueDateAndResetsSubtasks() = runBlocking {
        val id = repo.addTask("Arroser les plantes", dueDay = today)
        val task = db.taskDao().getTask(id)!!
        repo.update(task.copy(recurrence = Recurrence(Recurrence.Frequency.DAILY, 2).toRRule()))
        val subId = repo.addTask("Balcon", parentId = id)
        repo.toggleSubtask(db.taskDao().getTask(subId)!!)

        val result = repo.complete(id)!!
        assertEquals(today.plusDays(2), result.nextDue)
        val after = db.taskDao().getTask(id)!!
        assertNull(after.completedAt)
        assertEquals(today.plusDays(2).toEpochDay(), after.dueDay)
        assertEquals(today.toEpochDay(), after.lastCompletedDay)
        assertNull(db.taskDao().getTask(subId)!!.completedAt)

        // Visible dans « Fait aujourd'hui » malgré la nouvelle échéance.
        assertEquals(listOf(id), repo.observeToday().first().map { it.id })

        repo.undo(result)
        assertEquals(today.toEpochDay(), db.taskDao().getTask(id)!!.dueDay)
    }

    @Test
    fun subtaskCountsAndCascadeDelete() = runBlocking {
        val id = repo.addTask("Préparer le voyage", dueDay = today)
        val a = repo.addTask("Valise", parentId = id)
        repo.addTask("Billets", parentId = id)
        repo.toggleSubtask(db.taskDao().getTask(a)!!)
        val row = repo.observeToday().first().single()
        assertEquals(2, row.subtaskCount)
        assertEquals(1, row.subtaskDone)

        repo.delete(db.taskDao().getTask(id)!!)
        assertNull(db.taskDao().getTask(a))
    }

    @Test
    fun deletingListKeepsTasks() = runBlocking {
        val list = repo.observeLists().first().first()
        val id = repo.addTask("Lire", listId = list.id)
        repo.deleteList(list)
        val task = db.taskDao().getTask(id)!!
        assertNull(task.listId)
    }

    @Test
    fun todayFollowsMyOrderAndReorderingTodayKeepsOtherTasksInPlace() = runBlocking {
        val a = repo.addTask("A", dueDay = today)
        val other = repo.addTask("Autre jour", dueDay = today.plusDays(3))
        val b = repo.addTask("B", dueDay = today)
        val c = repo.addTask("C", dueDay = today.minusDays(1))
        // Même ordre que « Mon ordre » : l'ordre de création, pas la priorité ni la date.
        assertEquals(listOf(a, b, c), repo.observeToday().first().map { it.id })
        repo.reorder(listOf(c, a, b))
        assertEquals(listOf(c, a, b), repo.observeToday().first().map { it.id })
        // L'onglet Tâches en « Mon ordre » voit le même ordre, et la tâche d'un autre jour n'a pas bougé.
        val mine = repo.observeTasks(null).first().sortedWith(compareBy({ it.position }, { it.id })).map { it.id }
        assertEquals(listOf(c, other, a, b), mine)
    }

    @Test
    fun reorderKeepsTheChosenOrder() = runBlocking {
        val a = repo.addTask("A")
        val b = repo.addTask("B")
        val c = repo.addTask("C")
        repo.reorder(listOf(c, a, b))
        val byPosition = repo.observeTasks(null).first().sortedBy { it.position }.map { it.title }
        assertEquals(listOf("C", "A", "B"), byPosition)
    }

    @Test
    fun postponeMovesSeveralTasksAndCanBeRestored() = runBlocking {
        val a = repo.addTask("A", dueDay = today.minusDays(3))
        val b = repo.addTask("B", dueDay = today)
        val done = repo.addTask("Faite", dueDay = today)
        repo.complete(done)
        val before = repo.postpone(listOf(a, b, done), today.plusDays(2))
        // La tâche déjà terminée ne bouge pas.
        assertEquals(setOf(a, b), before.map { it.id }.toSet())
        val tasks = repo.observeTasks(null).first().associateBy { it.id }
        assertEquals(today.plusDays(2).toEpochDay(), tasks[a]!!.dueDay)
        assertEquals(today.plusDays(2).toEpochDay(), tasks[b]!!.dueDay)
        repo.restoreAll(before)
        assertEquals(today.minusDays(3).toEpochDay(), repo.observeTasks(null).first().first { it.id == a }.dueDay)
    }

    @Test
    fun overdueListsOnlyOpenPastDueMainTasks() = runBlocking {
        val late = repo.addTask("Retard", dueDay = today.minusDays(1))
        repo.addTask("Aujourd'hui", dueDay = today)
        repo.addTask("Sans date")
        val doneLate = repo.addTask("Faite en retard", dueDay = today.minusDays(5))
        repo.complete(doneLate)
        assertEquals(listOf(late), repo.overdue().map { it.id })
    }

    @Test
    fun duplicateCopiesSubtasksAsToDo() = runBlocking {
        val parent = repo.addTask("Parent", dueDay = today)
        val sub = repo.addTask("Sous", parentId = parent)
        repo.toggleSubtask(db.taskDao().getTask(sub)!!)
        val copy = repo.duplicate(listOf(parent)).single()
        assertTrue(copy != parent)
        val subs = repo.observeSubtasks(copy).first()
        assertEquals(listOf("Sous"), subs.map { it.title })
        assertNull(subs.single().completedAt)
    }

    @Test
    fun deleteManyThenRestoreBringsBackTasksAndSubtasks() = runBlocking {
        val a = repo.addTask("A")
        val sub = repo.addTask("Sous-A", parentId = a)
        val b = repo.addTask("B")
        val removed = repo.deleteMany(listOf(a, b))
        assertEquals(3, removed.size)
        assertTrue(repo.observeTasks(null).first().isEmpty())
        repo.restoreDeleted(removed)
        assertEquals(setOf(a, b), repo.observeTasks(null).first().map { it.id }.toSet())
        assertEquals(listOf(sub), repo.observeSubtasks(a).first().map { it.id })
    }

    @Test
    fun repeatingTaskWithEndDateFinishesForGood() = runBlocking {
        val rule = Recurrence(Recurrence.Frequency.DAILY, until = today.plusDays(1))
        val id = repo.addTask("Cure", dueDay = today, recurrence = rule)
        // 1re validation : revient demain (dernier jour permis).
        assertEquals(today.plusDays(1), repo.complete(id)!!.nextDue)
        assertNull(db.taskDao().getTask(id)!!.completedAt)
        // Le lendemain, la suivante dépasserait la date de fin : la tâche est terminée.
        val tomorrow = TaskRepository(db.taskDao()) { today.plusDays(1) }
        assertNull(tomorrow.complete(id)!!.nextDue)
        assertNotNull(db.taskDao().getTask(id)!!.completedAt)
    }

    @Test
    fun addTaskWithRecurrenceGetsADueDate() = runBlocking {
        val id = repo.addTask("Sport", recurrence = Recurrence(Recurrence.Frequency.YEARLY))
        val t = db.taskDao().getTask(id)!!
        assertEquals(today.toEpochDay(), t.dueDay)
        assertEquals("FREQ=YEARLY", t.recurrence)
    }
}
