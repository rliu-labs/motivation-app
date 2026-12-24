/*
 * Sentier — appli de motivation personnelle.
 * Copyright (C) 2026 Les auteurs de Sentier
 * Licence GPL-3.0 ou ultérieure, voir le fichier LICENSE.
 */
package app.sentier.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Une habitude, à la manière de Loop Habit Tracker : oui/non ou chiffrée,
 * avec une fréquence souple « [freqNum] fois tous les [freqDen] jours ».
 */
@Entity(tableName = "habit")
data class Habit(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val color: Long,
    /** Nom de l'icône (voir HabitIcons). */
    val icon: String = "check",
    /** 0 = oui/non, 1 = chiffrée, 2 = à éviter. */
    val type: Int = TYPE_BOOLEAN,
    /** Valeur à atteindre chaque jour pour une habitude chiffrée (ex. 8 verres). */
    val target: Double = 1.0,
    val unit: String = "",
    @ColumnInfo(name = "freq_num") val freqNum: Int = 1,
    @ColumnInfo(name = "freq_den") val freqDen: Int = 1,
    /** 1 = facile, 2 = moyen, 3 = difficile (pour le jeu, étape 3). */
    val difficulty: Int = 1,
    val position: Int = 0,
    val archived: Boolean = false,
    @ColumnInfo(name = "created_day") val createdDay: Long,
    /** Heure du rappel de l'habitude (minutes depuis minuit), ou null s'il n'y en a pas. */
    @ColumnInfo(name = "reminder_minute") val reminderMinute: Int? = null,
    /**
     * Jours de la semaine où l'habitude est à faire : un bit par jour (lundi = 1, mardi = 2, … dimanche = 64).
     * 0 = pas de jours précis (la fréquence « fois par semaine / par mois » s'applique).
     */
    @ColumnInfo(name = "weekdays", defaultValue = "0") val weekdays: Int = 0,
) {
    val isNumeric: Boolean get() = type == TYPE_NUMERIC
    /**
     * Habitude à éviter (tabac, sucre…). Chaque jour on confirme « j'ai tenu » (valeur 1) ;
     * un écart est noté avec la valeur [RELAPSE], qui ne compte jamais comme « fait ».
     */
    val isAvoid: Boolean get() = type == TYPE_AVOID

    /** Vrai si l'habitude est prévue ce jour-là (toujours vrai sans jours précis). */
    fun isScheduledOn(epochDay: Long): Boolean =
        weekdays == 0 || (weekdays and Weekdays.bit(java.time.LocalDate.ofEpochDay(epochDay).dayOfWeek)) != 0

    companion object {
        const val TYPE_BOOLEAN = 0
        const val TYPE_NUMERIC = 1
        const val TYPE_AVOID = 2
        const val RELAPSE = -1.0
        /** Jour « passé » (pause, vacances, maladie) : ni réussi ni manqué, il ne fait rien perdre. */
        const val SKIP = -2.0
    }
}

/** Une valeur saisie pour une habitude un jour donné (1.0 = fait pour oui/non). */
@Entity(
    tableName = "habit_log",
    primaryKeys = ["habit_id", "day"],
    foreignKeys = [
        ForeignKey(entity = Habit::class, parentColumns = ["id"], childColumns = ["habit_id"], onDelete = ForeignKey.CASCADE),
    ],
    indices = [Index("day")],
)
data class HabitLog(
    @ColumnInfo(name = "habit_id") val habitId: Long,
    val day: Long,
    val value: Double,
)

/** Note du jour attachée à une habitude, comme un petit journal. */
@Entity(
    tableName = "habit_note",
    primaryKeys = ["habit_id", "day"],
    foreignKeys = [
        ForeignKey(entity = Habit::class, parentColumns = ["id"], childColumns = ["habit_id"], onDelete = ForeignKey.CASCADE),
    ],
    indices = [Index("day")],
)
data class HabitNote(
    @ColumnInfo(name = "habit_id") val habitId: Long,
    val day: Long,
    val text: String,
    @ColumnInfo(name = "updated_at") val updatedAt: Long = System.currentTimeMillis(),
) {
    companion object {
        /** Une note reste courte : quelques phrases. */
        const val MAX_LENGTH = 1000
    }
}

/** Nombre de pas d'une journée, mémorisé pour l'historique. */
@Entity(tableName = "daily_steps")
data class DailySteps(
    @PrimaryKey val day: Long,
    val steps: Long,
)

/** Humeur du jour, de 1 (très difficile) à 5 (super), notée le soir. Un seul enregistrement par jour. */
@Entity(tableName = "mood")
data class Mood(
    @PrimaryKey val day: Long,
    val level: Int,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
)

/** Jours de la semaine en masque de bits : lundi = 1 … dimanche = 64. */
object Weekdays {
    const val WORK_DAYS = 0b0011111
    const val WEEKEND = 0b1100000
    const val ALL = 0b1111111

    fun bit(day: java.time.DayOfWeek): Int = 1 shl (day.value - 1)

    fun days(mask: Int): List<java.time.DayOfWeek> = java.time.DayOfWeek.entries.filter { (mask and bit(it)) != 0 }
}
