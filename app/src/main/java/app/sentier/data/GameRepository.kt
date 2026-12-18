/*
 * Sentier — appli de motivation personnelle.
 * Copyright (C) 2026 Les auteurs de Sentier
 * Licence GPL-3.0 ou ultérieure, voir le fichier LICENSE.
 */
package app.sentier.data

import app.sentier.domain.Badge
import app.sentier.domain.Cosmetic
import app.sentier.domain.Badges
import app.sentier.domain.GameRules
import app.sentier.domain.WorldTour
import app.sentier.domain.GameStats
import app.sentier.domain.LevelInfo
import app.sentier.domain.RareBadges
import app.sentier.domain.Seasons
import app.sentier.domain.StreakInfo
import app.sentier.domain.Treasure
import app.sentier.domain.Treasures
import app.sentier.domain.Streaks
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import app.sentier.domain.Chest
import app.sentier.domain.RoutineKind
import app.sentier.domain.ChestKind
import app.sentier.domain.ChestReward
import app.sentier.domain.ChestState
import java.time.LocalDate

/** Gain affiché après une action (« +20 XP · +4 or »). */
data class Gain(
    val xp: Int,
    val gold: Int,
    /** Part de [xp] qui vient du bonus de la journée productive (0 s'il n'y en a pas). */
    val bonusXp: Int = 0,
)

/** Une tâche ou une habitude vient d'être validée : de quoi féliciter (voir CheerHost). */
data class Cheer(
    val isTask: Boolean,
    val name: String,
    val gain: Gain,
    /** Nombre de tâches validées aujourd'hui, celle-ci comprise (habitudes : nombre d'habitudes faites). */
    val doneToday: Int,
)

data class GameState(
    val level: LevelInfo = GameRules.levelOf(0),
    val totalXp: Int = 0,
    val gold: Int = 0,
    val streak: StreakInfo = StreakInfo(),
    val badges: List<Badge> = Badges.of(GameStats()),
    val rewards: List<Reward> = emptyList(),
    /** Objets rares du carnet. */
    val treasures: List<Treasure> = Treasures.of(GameStats(), 0),
    /** Badges rares des défis saisonniers (à part : ils ne comptent pas pour les trésors). */
    val rareBadges: List<Badge> = RareBadges.of(emptyMap()),
)

class GameRepository(
    private val dao: GameDao,
    private val clock: () -> LocalDate = { LocalDate.now() },
) {
    fun today(): LocalDate = clock()

    private val _cheers = MutableSharedFlow<Cheer>(extraBufferCapacity = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST)

    /** Validations à fêter par une petite pop-up (rien n'est reçu si aucun écran n'écoute). */
    val cheers: SharedFlow<Cheer> = _cheers

    /** Un seul achat à la fois. */
    private val purchase = Mutex()

    fun observe(): Flow<GameState> {
        val today = clock().toEpochDay()
        return combine(
            dao.observeTotals(),
            dao.observeActiveDays(),
            dao.observeCounts(),
            dao.observeRewards(),
            combine(dao.observeFreezeDays(), dao.observeRefDays(GameEvent.SEASON)) { f, s -> f to s },
        ) { totals, days, counts, rewards, (freezes, seasons) ->
            val level = GameRules.levelOf(totals.xp)
            val streak = Streaks.compute(days.toSet(), today, freezes, gifts = true)
            val byKind = counts.associate { it.kind to it.count }
            val stats = GameStats(
                tasksDone = byKind[GameEvent.TASK] ?: 0,
                habitsDone = byKind[GameEvent.HABIT] ?: 0,
                stepGoals = byKind[GameEvent.STEPS] ?: 0,
                rewardsTaken = byKind[GameEvent.PURCHASE] ?: 0,
                stops = byKind[GameEvent.STOP] ?: 0,
                challenges = byKind[GameEvent.CHALLENGE] ?: 0,
                level = level.level,
                bestStreak = streak.best,
            )
            val badges = Badges.of(stats)
            GameState(
                level, totals.xp, totals.gold, streak, badges, rewards, Treasures.of(stats, badges.count { it.unlocked }),
                rareBadges = RareBadges.of(Seasons.winsOf(seasons.map { it.refId })),
            )
        }
    }

    /** Une tâche vient d'être validée. */
    suspend fun onTaskCompleted(task: Task): Gain {
        val xp = GameRules.xpFor(task.difficulty)
        var gain = Gain(xp, GameRules.goldFor(xp))
        val day = today().toEpochDay()
        dao.insertEvent(GameEvent(kind = GameEvent.TASK, refId = task.id, day = day, xp = gain.xp, gold = gain.gold))
        val doneToday = dao.countKindOnDay(GameEvent.TASK, day)
        // Journée productive : à partir de la 6e tâche, un bonus (une seule fois par jour).
        if (doneToday > GameRules.BONUS_AFTER_TASKS && dao.countKindOnDay(GameEvent.DAILY_BONUS, day) == 0) {
            val bonus = GameRules.DAILY_BONUS_XP
            dao.insertEvent(GameEvent(kind = GameEvent.DAILY_BONUS, refId = 0, day = day, xp = bonus, gold = GameRules.goldFor(bonus)))
            gain = Gain(gain.xp + bonus, gain.gold + GameRules.goldFor(bonus), bonusXp = bonus)
        }
        _cheers.tryEmit(Cheer(isTask = true, name = task.title, gain = gain, doneToday = doneToday))
        return gain
    }

    /** La dernière validation d'une tâche est annulée (et le bonus du jour avec elle s'il n'est plus mérité). */
    suspend fun onTaskUndone(taskId: Long) {
        dao.deleteLastEvent(GameEvent.TASK, taskId)
        dao.removeBonusIfBelow(today().toEpochDay(), GameRules.BONUS_AFTER_TASKS)
    }

    /**
     * Une habitude est faite (ou ne l'est plus) un jour donné.
     * Une seule récompense par habitude et par jour.
     */
    suspend fun onHabit(habit: Habit, day: Long, done: Boolean): Gain? {
        if (!done) {
            dao.deleteEvents(GameEvent.HABIT, habit.id, day)
            return null
        }
        if (dao.countEvents(GameEvent.HABIT, habit.id, day) > 0) return null
        val xp = GameRules.xpFor(habit.difficulty)
        val gain = Gain(xp, GameRules.goldFor(xp))
        dao.insertEvent(GameEvent(kind = GameEvent.HABIT, refId = habit.id, day = day, xp = gain.xp, gold = gain.gold))
        _cheers.tryEmit(Cheer(isTask = false, name = habit.name, gain = gain, doneToday = dao.countKindOnDay(GameEvent.HABIT, day)))
        return gain
    }

    /** L'objectif de pas est atteint ce jour-là (une seule fois par jour). */
    suspend fun onStepsGoal(day: Long) {
        if (dao.countEvents(GameEvent.STEPS, 0, day) > 0) return
        val xp = GameRules.STEPS_XP
        dao.insertEvent(GameEvent(kind = GameEvent.STEPS, refId = 0, day = day, xp = xp, gold = GameRules.goldFor(xp)))
    }

    /** Une étape du voyage est atteinte. Récompensée une seule fois ; renvoie null si déjà fait. */
    suspend fun onStopReached(key: Long, day: Long = today().toEpochDay()): Gain? {
        if (dao.countEventsEver(GameEvent.STOP, key) > 0) return null
        val xp = WorldTour.STOP_XP
        val gain = Gain(xp, GameRules.goldFor(xp))
        dao.insertEvent(GameEvent(kind = GameEvent.STOP, refId = key, day = day, xp = gain.xp, gold = gain.gold))
        return gain
    }

    /** Un défi de la semaine est relevé. Son bonus n'est versé qu'une fois ; renvoie null si déjà fait. */
    suspend fun onChallengeDone(key: Long, xp: Int, day: Long = today().toEpochDay()): Gain? {
        if (dao.countEventsEver(GameEvent.CHALLENGE, key) > 0) return null
        val gain = Gain(xp, GameRules.goldFor(xp))
        dao.insertEvent(GameEvent(kind = GameEvent.CHALLENGE, refId = key, day = day, xp = gain.xp, gold = gain.gold))
        return gain
    }

    /** Les trois quêtes de la semaine sont accomplies : le gros bonus n'est versé qu'une fois par semaine. */
    suspend fun onQuestBonus(weekStart: Long, xp: Int, day: Long = today().toEpochDay()): Gain? {
        if (dao.countEventsEver(GameEvent.QUEST_BONUS, weekStart) > 0) return null
        val gain = Gain(xp, GameRules.goldFor(xp))
        dao.insertEvent(GameEvent(kind = GameEvent.QUEST_BONUS, refId = weekStart, day = day, xp = gain.xp, gold = gain.gold))
        return gain
    }

    /** Le Top 3 du jour est accompli : bonus versé une seule fois par jour ; renvoie null si déjà fait. */
    suspend fun onTop3Done(day: Long = today().toEpochDay()): Gain? {
        if (dao.countEventsEver(GameEvent.TOP3_BONUS, day) > 0) return null
        val xp = GameRules.TOP3_BONUS_XP
        val gain = Gain(xp, GameRules.goldFor(xp))
        dao.insertEvent(GameEvent(kind = GameEvent.TOP3_BONUS, refId = day, day = day, xp = gain.xp, gold = gain.gold))
        return gain
    }

    /** Une séance de concentration de [minutes] minutes, commencée à [startMs], est terminée. Une seule récompense par séance. */
    suspend fun onFocusDone(startMs: Long, minutes: Int): Gain? {
        val key = startMs / 1000
        if (dao.countEventsEver(GameEvent.FOCUS, key) > 0) return null
        val xp = (minutes * 4 / 5).coerceIn(5, 60)
        val gain = Gain(xp, GameRules.goldFor(xp))
        dao.insertEvent(GameEvent(kind = GameEvent.FOCUS, refId = key, day = today().toEpochDay(), xp = gain.xp, gold = gain.gold))
        return gain
    }

    /** Nombre de tâches validées un jour donné. */
    suspend fun tasksDoneOn(day: Long = today().toEpochDay()): Int = dao.countKindOnDay(GameEvent.TASK, day)

    /** Une routine (matin ou soir) est entièrement faite : bonus versé une seule fois par routine et par jour. */
    suspend fun onRoutineDone(kind: RoutineKind, day: Long = today().toEpochDay()): Gain? {
        val key = day * 2 + kind.ordinal
        if (dao.countEventsEver(GameEvent.ROUTINE, key) > 0) return null
        val xp = GameRules.ROUTINE_BONUS_XP
        val gain = Gain(xp, GameRules.goldFor(xp))
        dao.insertEvent(GameEvent(kind = GameEvent.ROUTINE, refId = key, day = day, xp = gain.xp, gold = gain.gold))
        return gain
    }

    /** Avancement du coffre surprise d'un jour. */
    suspend fun chestState(day: Long = today().toEpochDay()): ChestState = ChestState(
        done = dao.countKindOnDay(GameEvent.TASK, day) + dao.countKindOnDay(GameEvent.HABIT, day),
        opened = dao.countEventsEver(GameEvent.CHEST, day) > 0,
    )

    /** Ouvre le coffre du jour s'il est prêt. Renvoie son contenu, ou null s'il n'est pas prêt ou déjà ouvert. */
    suspend fun openChest(day: Long = today().toEpochDay()): ChestReward? = purchase.withLock {
        if (!chestState(day).ready) return@withLock null
        val freezeAllowed = observe().first().streak.freezes < Streaks.MAX_FREEZES
        val reward = Chest.roll(day, freezeAllowed)
        // Le gain du coffre ; le gel offert est un gel de plus, sans or dépensé.
        dao.insertEvent(GameEvent(kind = GameEvent.CHEST, refId = day, day = day, xp = reward.xp, gold = reward.gold))
        if (reward.kind == ChestKind.FREEZE) {
            dao.insertEvent(GameEvent(kind = GameEvent.FREEZE, refId = 0, day = day, xp = 0, gold = 0))
        }
        reward
    }

    /** Un défi saisonnier est réussi. Son bonus n'est versé qu'une fois ; renvoie null si déjà fait. */
    suspend fun onSeasonDone(key: Long, xp: Int, day: Long = today().toEpochDay()): Gain? {
        if (dao.countEventsEver(GameEvent.SEASON, key) > 0) return null
        val gain = Gain(xp, GameRules.goldFor(xp))
        dao.insertEvent(GameEvent(kind = GameEvent.SEASON, refId = key, day = day, xp = gain.xp, gold = gain.gold))
        return gain
    }

    /** Prend une récompense si l'or suffit. Renvoie false sinon. */
    suspend fun buy(reward: Reward): Boolean = purchase.withLock {
        // Le verrou empêche deux appuis rapides de dépenser deux fois le même or.
        if (dao.gold() < reward.cost) return@withLock false
        val day = today().toEpochDay()
        dao.insertEvent(GameEvent(kind = GameEvent.PURCHASE, refId = reward.id, day = day, xp = 0, gold = -reward.cost))
        // Le nom, l'icône et le prix sont recopiés : l'historique reste juste si la récompense change plus tard.
        dao.insertPurchase(RewardPurchase(rewardId = reward.id, name = reward.name, icon = reward.icon, cost = reward.cost, day = day))
        true
    }

    /** Achète un gel de série si l'or suffit et que la réserve n'est pas pleine. */
    suspend fun buyFreeze(): Boolean = purchase.withLock {
        val state = observe().first()
        if (state.streak.freezes >= Streaks.MAX_FREEZES || dao.gold() < Streaks.FREEZE_COST) return@withLock false
        dao.insertEvent(GameEvent(kind = GameEvent.FREEZE, refId = 0, day = today().toEpochDay(), xp = 0, gold = -Streaks.FREEZE_COST))
        true
    }

    /** Identifiants des récompenses de l'appli déjà achetées. */
    fun ownedItems(): Flow<Set<Int>> = dao.observeRefDays(GameEvent.ITEM).map { rows -> rows.map { it.refId.toInt() }.toSet() }

    /** Achète une récompense de l'appli si l'or suffit et qu'elle n'est pas déjà à soi. */
    suspend fun buyItem(item: Cosmetic): Boolean = purchase.withLock {
        if (item.cost <= 0 || dao.countEventsEver(GameEvent.ITEM, item.id.toLong()) > 0 || dao.gold() < item.cost) return@withLock false
        dao.insertEvent(GameEvent(kind = GameEvent.ITEM, refId = item.id.toLong(), day = today().toEpochDay(), xp = 0, gold = -item.cost))
        true
    }

    /** Récompenses déjà obtenues, la plus récente d'abord. */
    fun purchases(): Flow<List<RewardPurchase>> = dao.observePurchases()

    suspend fun addReward(name: String, cost: Int, icon: String = "gift"): Long =
        dao.insertReward(Reward(name = name.trim(), cost = cost.coerceAtLeast(1), icon = icon))

    suspend fun updateReward(reward: Reward) = dao.updateReward(reward.copy(name = reward.name.trim(), cost = reward.cost.coerceAtLeast(1)))
    suspend fun deleteReward(reward: Reward) = dao.deleteReward(reward)
}
