/*
 * Sentier — appli de motivation personnelle.
 * Copyright (C) 2026 Les auteurs de Sentier
 * Licence GPL-3.0 ou ultérieure, voir le fichier LICENSE.
 */
package app.sentier.data

import app.sentier.domain.Recurrence
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

/** Résultat d'une validation, pour pouvoir l'annuler et l'annoncer. */
data class CompletionResult(
    val before: Task,
    /** Nouvelle échéance si la tâche est répétée. */
    val nextDue: LocalDate?,
    /** XP et or gagnés (null sans le jeu). */
    val gain: Gain? = null,
)

class TaskRepository(
    private val dao: TaskDao,
    private val game: GameRepository? = null,
    private val clock: () -> LocalDate = { LocalDate.now() },
) {
    fun today(): LocalDate = clock()

    fun observeToday(): Flow<List<TaskWithCounts>> = dao.observeToday(today().toEpochDay())
    fun observeTasks(listId: Long?): Flow<List<TaskWithCounts>> = dao.observeTasks(listId)
    fun observeTask(id: Long): Flow<Task?> = dao.observeTask(id)
    fun observeSubtasks(parentId: Long): Flow<List<Task>> = dao.observeSubtasks(parentId)
    fun observeLists(): Flow<List<TaskList>> = dao.observeLists()

    suspend fun addTask(
        title: String,
        listId: Long? = null,
        dueDay: LocalDate? = null,
        parentId: Long? = null,
        recurrence: Recurrence? = null,
        repeatFromCompletion: Boolean = false,
        reminderMinute: Int? = null,
    ): Long {
        val clean = title.trim()
        require(clean.isNotEmpty())
        return dao.insert(
            Task(
                title = clean,
                listId = listId,
                // Une tâche répétée a toujours une échéance : aujourd'hui par défaut.
                dueDay = (dueDay ?: if (recurrence != null) today() else null)?.toEpochDay(),
                recurrence = recurrence?.toRRule(),
                repeatFromCompletion = recurrence != null && repeatFromCompletion,
                reminderMinute = reminderMinute,
                parentId = parentId,
                position = dao.maxPosition(parentId) + 1,
            )
        )
    }

    suspend fun update(task: Task) = dao.update(task)

    suspend fun delete(task: Task) = dao.delete(task)

    /**
     * Valide une tâche. Une tâche répétée n'est pas marquée finie : elle passe
     * à sa prochaine échéance et ses sous-tâches sont remises à zéro
     * (comportement de Tasks.org).
     */
    suspend fun complete(id: Long): CompletionResult? {
        val task = dao.getTask(id) ?: return null
        if (task.isCompleted) return null
        val today = today()
        val recurrence = Recurrence.parse(task.recurrence)
        // Une répétition avec date de fin se termine pour de bon quand la prochaine occurrence la dépasse.
        val next = if (recurrence != null && task.parentId == null) {
            recurrence.nextDueDateOrNull(task.dueDay?.let(LocalDate::ofEpochDay), today, task.repeatFromCompletion)
        } else null
        return if (next != null) {
            dao.update(
                task.copy(
                    dueDay = next.toEpochDay(),
                    lastCompletedDay = today.toEpochDay(),
                    completionCount = task.completionCount + 1,
                )
            )
            dao.resetSubtasks(task.id)
            CompletionResult(task, next, game?.onTaskCompleted(task))
        } else {
            dao.update(
                task.copy(
                    completedAt = System.currentTimeMillis(),
                    lastCompletedDay = today.toEpochDay(),
                    completionCount = task.completionCount + 1,
                )
            )
            CompletionResult(task, null, game?.onTaskCompleted(task))
        }
    }

    /** Remet une tâche finie à faire. */
    suspend fun uncomplete(id: Long) {
        val task = dao.getTask(id) ?: return
        if (!task.isCompleted) return
        dao.update(
            task.copy(
                completedAt = null,
                lastCompletedDay = null,
                completionCount = (task.completionCount - 1).coerceAtLeast(0),
            )
        )
        game?.onTaskUndone(id)
    }

    /** Annule une validation (bouton « Annuler »). */
    suspend fun undo(result: CompletionResult) {
        dao.update(result.before)
        game?.onTaskUndone(result.before.id)
    }

    suspend fun toggleSubtask(subtask: Task) {
        dao.update(
            subtask.copy(completedAt = if (subtask.isCompleted) null else System.currentTimeMillis())
        )
    }

    /** Range les tâches dans l'ordre donné (« Mon ordre »). */
    suspend fun reorder(ids: List<Long>) {
        // Les tâches se partagent les places qu'elles occupaient déjà : celles qui ne bougent pas
        // (autres listes, tâches du jour…) gardent leur place les unes par rapport aux autres.
        val slots = ids.mapNotNull { dao.getTask(it)?.position }.sorted().toMutableList()
        if (slots.size != ids.size) return
        for (i in 1 until slots.size) if (slots[i] <= slots[i - 1]) slots[i] = slots[i - 1] + 1
        ids.forEachIndexed { i, id -> dao.setPosition(id, slots[i]) }
    }

    // --- Actions groupées (sélection multiple) ---

    /** Valide les tâches données ; renvoie les résultats (pour pouvoir tout annuler). */
    suspend fun completeMany(ids: List<Long>): List<CompletionResult> = ids.mapNotNull { complete(it) }

    /** Annule une validation groupée. */
    suspend fun undoMany(results: List<CompletionResult>) = results.forEach { undo(it) }

    /** Décale l'échéance des tâches à [date]. Renvoie les tâches avant le changement (pour annuler). */
    suspend fun postpone(ids: List<Long>, date: LocalDate): List<Task> {
        val before = dao.getTasks(ids).filter { !it.isCompleted }
        before.forEach { dao.update(it.copy(dueDay = date.toEpochDay())) }
        return before
    }

    /** Remet les tâches telles qu'elles étaient (annulation d'un décalage ou d'un changement de liste). */
    suspend fun restoreAll(tasks: List<Task>) = tasks.forEach { dao.update(it) }

    /** Change la liste des tâches ([listId] null = aucune). Renvoie les tâches avant le changement. */
    suspend fun moveToList(ids: List<Long>, listId: Long?): List<Task> {
        val before = dao.getTasks(ids)
        before.forEach { dao.update(it.copy(listId = listId)) }
        return before
    }

    /** Copie les tâches (et leurs sous-tâches, remises à faire). Renvoie les identifiants des copies. */
    suspend fun duplicate(ids: List<Long>): List<Long> {
        val originals = dao.getTasks(ids).sortedBy { it.position }
        val created = mutableListOf<Long>()
        for (t in originals) {
            val copyId = dao.insert(
                t.copy(
                    id = 0,
                    completedAt = null,
                    lastCompletedDay = null,
                    completionCount = 0,
                    createdAt = System.currentTimeMillis(),
                    position = dao.maxPosition(t.parentId) + 1,
                )
            )
            created += copyId
            for (sub in dao.subtasksOf(listOf(t.id))) {
                dao.insert(sub.copy(id = 0, parentId = copyId, completedAt = null, lastCompletedDay = null, completionCount = 0, createdAt = System.currentTimeMillis()))
            }
        }
        return created
    }

    /** Supprime les tâches (leurs sous-tâches partent avec). Renvoie ce qu'il faut pour les remettre. */
    suspend fun deleteMany(ids: List<Long>): List<Task> {
        val tasks = dao.getTasks(ids)
        val withSubs = tasks + dao.subtasksOf(tasks.map { it.id })
        tasks.forEach { dao.delete(it) }
        return withSubs
    }

    /** Remet des tâches supprimées avec leurs anciens identifiants (parentes d'abord). */
    suspend fun restoreDeleted(tasks: List<Task>) {
        val parents = tasks.filter { it.parentId == null }
        val children = tasks.filter { it.parentId != null }
        (parents + children).forEach { dao.insert(it) }
    }

    /** Tâches à faire dont l'échéance est dépassée. */
    suspend fun overdue(): List<Task> = dao.overdueTasks(today().toEpochDay())

    suspend fun addList(name: String, color: Long): Long =
        dao.insertList(TaskList(name = name.trim(), color = color, position = Int.MAX_VALUE / 2))

    suspend fun updateList(list: TaskList) = dao.updateList(list)
    suspend fun deleteList(list: TaskList) = dao.deleteList(list)
}
