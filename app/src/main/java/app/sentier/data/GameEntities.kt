/*
 * Sentier — appli de motivation personnelle.
 * Copyright (C) 2026 Les auteurs de Sentier
 * Licence GPL-3.0 ou ultérieure, voir le fichier LICENSE.
 */
package app.sentier.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Journal du jeu : chaque gain (tâche, habitude, pas) ou dépense (récompense) est une ligne.
 * L'XP et l'or sont la somme du journal, ce qui permet d'annuler une action simplement.
 */
@Entity(tableName = "game_event", indices = [Index("kind", "ref_id", "day"), Index("day")])
data class GameEvent(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val kind: Int,
    /** Tâche, habitude ou récompense concernée (0 pour les pas). */
    @ColumnInfo(name = "ref_id") val refId: Long,
    val day: Long,
    val xp: Int,
    val gold: Int,
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis(),
) {
    companion object {
        const val TASK = 1
        const val HABIT = 2
        const val STEPS = 3
        const val PURCHASE = 4
        /** Escale d'un voyage atteinte (ref_id = clé de l'escale). */
        const val STOP = 5
        /** Défi de la semaine relevé (ref_id = clé du défi). */
        const val CHALLENGE = 6
        /** Gel de série acheté dans la boutique (or négatif). */
        const val FREEZE = 7
        /** Défi saisonnier réussi (ref_id = année × 100 + code du défi). */
        const val SEASON = 8
        /** Bonus de la journée productive : plus de 5 tâches validées le même jour. */
        const val DAILY_BONUS = 9
        /** Gros bonus des trois quêtes de la semaine (ref_id = lundi de la semaine, en jour epoch). */
        const val QUEST_BONUS = 10
        /** Bonus du Top 3 du jour accompli (ref_id = jour, en jour epoch). */
        const val TOP3_BONUS = 11
        /** Coffre surprise du jour ouvert (ref_id = jour, en jour epoch). */
        const val CHEST = 12
        /** Séance de concentration terminée (ref_id = début de la séance en secondes). */
        const val FOCUS = 13
        /** Pénalité de fin de journée (ref_id = jour manqué ; XP et or négatifs). */
        const val PENALTY = 15
        /** Routine du matin ou du soir accomplie (ref_id = jour × 2 + 0 pour le matin, 1 pour le soir). */
        const val ROUTINE = 14

        /** Récompense de l'appli achetée (thème, icône de profil, confettis ; ref_id = identifiant de Cosmetics, or négatif). */
        const val ITEM = 20

        /** Vrai pour les actions qui font avancer la série (pas les achats ni les bonus). */
        fun isActivity(kind: Int): Boolean = kind != PURCHASE && kind != CHALLENGE && kind != FREEZE && kind != SEASON && kind != DAILY_BONUS && kind != QUEST_BONUS && kind != TOP3_BONUS && kind != CHEST && kind != FOCUS && kind != ROUTINE && kind != PENALTY && kind != ITEM
    }
}

/** Récompense de la boutique, choisie par l'utilisateur. */
@Entity(tableName = "reward")
data class Reward(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    /** Prix en or. */
    val cost: Int,
    val icon: String = "gift",
    val position: Int = 0,
)

/**
 * Historique des récompenses obtenues. Le nom, l'icône et le prix sont recopiés au moment de l'achat :
 * l'historique reste juste même si la récompense est ensuite renommée, changée de prix ou supprimée.
 * L'or dépensé, lui, reste compté par le journal du jeu (un événement d'achat).
 */
@Entity(tableName = "reward_purchase", indices = [Index("day")])
data class RewardPurchase(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "reward_id") val rewardId: Long,
    val name: String,
    val icon: String,
    val cost: Int,
    val day: Long,
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis(),
)

data class GameTotals(val xp: Int, val gold: Int)

data class KindCount(val kind: Int, val count: Int)

/** Une clé (escale, défi…) et le premier jour où elle a été gagnée. */
data class RefDay(@ColumnInfo(name = "ref_id") val refId: Long, val day: Long)
