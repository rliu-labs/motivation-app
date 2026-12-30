/*
 * Sentier — appli de motivation personnelle.
 * Copyright (C) 2026 Les auteurs de Sentier
 * Licence GPL-3.0 ou ultérieure, voir le fichier LICENSE.
 */
package app.sentier.data

import app.sentier.domain.tr
import android.content.ContentValues
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.util.AtomicFile
import androidx.room.withTransaction
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.io.File
import java.time.Instant
import kotlin.random.Random

/** Une sauvegarde lue et vérifiée, prête à être restaurée. */
class BackupFile internal constructor(
    internal val json: JSONObject,
    /** Date de la sauvegarde (millisecondes), si connue. */
    val createdAt: Long?,
    val tasks: Int,
    val habits: Int,
    val events: Int,
)

/** Une sauvegarde illisible ou incompatible, avec un message à montrer tel quel. */
class BackupException(message: String) : Exception(message)

/**
 * Rassemble toutes les données en JSON, et les restaure. Le JSON ne sort jamais tel quel de l'appli :
 * il est d'abord chiffré par [BackupCrypto].
 */
class BackupRepository(
    private val db: AppDatabase,
    private val settings: Settings,
    pendingFile: File = File(settings.noBackupDir, "restauration-en-cours"),
) {
    /** Réglages d'une restauration en cours, le temps que la base soit remplacée (voir [restore]). */
    private val pending = AtomicFile(pendingFile)

    /** Toutes les données, en JSON. */
    suspend fun export(now: Long = System.currentTimeMillis()): String {
        val tables = JSONObject()
        db.withTransaction {
            val sql = db.openHelper.readableDatabase
            for (table in TABLES) {
                val rows = JSONArray()
                sql.query("SELECT * FROM `$table`").use { c ->
                    while (c.moveToNext()) rows.put(rowOf(c))
                }
                tables.put(table, rows)
            }
        }
        return JSONObject()
            .put("format", FORMAT)
            .put("schema", SCHEMA)
            .put("created_at", now)
            .put("created_at_text", Instant.ofEpochMilli(now).toString())
            .put("settings", settings.exportJson())
            .put("tables", tables)
            .toString(1)
    }

    /** Lit et vérifie une sauvegarde, sans rien modifier. */
    fun read(text: String): BackupFile {
        if (text.length > MAX_CHARS) throw BackupException(tr("Ce fichier est trop gros pour être une sauvegarde de Défi du Jour.", "This file is too big to be a Défi du Jour backup."))
        val json = try {
            JSONObject(text)
        } catch (e: JSONException) {
            throw BackupException(tr("Ce fichier n'est pas une sauvegarde de Défi du Jour.", "This file is not a Défi du Jour backup."))
        }
        if (json.optString("format") != FORMAT) throw BackupException(tr("Ce fichier n'est pas une sauvegarde de Défi du Jour.", "This file is not a Défi du Jour backup."))
        val schema = json.optInt("schema", -1)
        if (schema > SCHEMA) throw BackupException(tr("Cette sauvegarde vient d'une version plus récente de Défi du Jour. Mets l'appli à jour, puis réessaie.", "This backup comes from a newer version of Défi du Jour. Update the app, then try again."))
        if (schema < MIN_SCHEMA) throw BackupException(tr("Cette sauvegarde vient d'une version trop ancienne de Défi du Jour.", "This backup comes from a version of Défi du Jour that is too old."))
        val tables = json.optJSONObject("tables") ?: throw BackupException(tr("Cette sauvegarde est incomplète.", "This backup is incomplete."))
        if (REQUIRED_TABLES.any { tables.optJSONArray(it) == null }) throw BackupException(tr("Cette sauvegarde est incomplète.", "This backup is incomplete."))
        return BackupFile(
            json = json,
            createdAt = json.optLong("created_at", 0L).takeIf { it > 0 },
            tasks = tables.getJSONArray("task").length(),
            habits = tables.getJSONArray("habit").length(),
            events = tables.getJSONArray("game_event").length(),
        )
    }

    /**
     * Remplace toutes les données par celles de la sauvegarde. Tout ou rien : en cas d'erreur, rien ne change.
     *
     * La base et les réglages sont deux fichiers distincts. Pour qu'une coupure entre les deux ne laisse pas
     * un mélange, les réglages sont d'abord notés à part avec un numéro, que la transaction inscrit aussi dans
     * la base. Au prochain lancement, [finishInterrupted] sait ainsi si la base a été remplacée ou non.
     */
    suspend fun restore(file: BackupFile) = withContext(NonCancellable) {
        val tables = file.json.getJSONObject("tables")
        val token = Random.nextInt(1, Int.MAX_VALUE)
        val newSettings = file.json.optJSONObject("settings")
        try {
            writePending(JSONObject().put("token", token).put("settings", newSettings ?: JSONObject.NULL))
        } catch (e: Exception) {
            throw BackupException(tr("La restauration n'a pas pu commencer : rien n'a été modifié.", "The restore could not start: nothing was changed."))
        }
        try {
            db.withTransaction {
                val sql = db.openHelper.writableDatabase
                // Les liens (sous-tâches, listes, valeurs des habitudes) ne sont vérifiés qu'à la fin.
                sql.execSQL("PRAGMA defer_foreign_keys = ON")
                for (table in TABLES.reversed()) sql.execSQL("DELETE FROM `$table`")
                for (table in TABLES) {
                    val columns = columnsOf(table)
                    // Une table ajoutée après la sauvegarde (les notes, par exemple) reste vide.
                    val rows = tables.optJSONArray(table) ?: JSONArray()
                    for (i in 0 until rows.length()) {
                        val row = rows.optJSONObject(i) ?: throw BackupException(tr("Cette sauvegarde est abîmée.", "This backup is damaged."))
                        sql.insert(table, SQLiteDatabase.CONFLICT_ABORT, valuesOf(row, columns))
                    }
                }
                // Sauvegarde d'avant l'historique : on le reconstitue depuis les achats du journal.
                if (tables.optJSONArray("reward_purchase") == null) AppDatabase.backfillPurchases(sql)
                sql.execSQL("PRAGMA application_id = $token")
            }
        } catch (e: BackupException) {
            pending.delete()
            throw e
        } catch (e: Exception) {
            pending.delete()
            throw BackupException(tr("Cette sauvegarde est abîmée : rien n'a été modifié.", "This backup is damaged: nothing was changed."))
        }
        try {
            newSettings?.let { settings.importJson(it) }
            pending.delete()
        } catch (e: Exception) {
            throw BackupException(tr("Tes données sont restaurées. Ferme puis rouvre l'appli pour finir de restaurer les réglages.", "Your data is restored. Close and reopen the app to finish restoring the settings."))
        }
    }

    /** Vrai si l'appli s'est arrêtée pendant une restauration. */
    val wasInterrupted: Boolean get() = pending.baseFile.exists()

    /** Au lancement : termine une restauration interrompue, ou l'oublie si la base n'avait pas encore été remplacée. */
    suspend fun finishInterrupted() {
        if (!wasInterrupted) return
        val saved = runCatching { JSONObject(String(pending.readFully(), Charsets.UTF_8)) }.getOrNull()
        val token = db.openHelper.readableDatabase.query("PRAGMA application_id").use { c -> if (c.moveToFirst()) c.getInt(0) else 0 }
        if (saved != null && saved.optInt("token") == token) saved.optJSONObject("settings")?.let { settings.importJson(it) }
        pending.delete()
    }

    private fun writePending(content: JSONObject) {
        val out = pending.startWrite()
        try {
            out.write(content.toString().toByteArray(Charsets.UTF_8))
            pending.finishWrite(out)
        } catch (e: Exception) {
            pending.failWrite(out)
            throw e
        }
    }

    private fun columnsOf(table: String): Set<String> {
        val names = mutableSetOf<String>()
        db.openHelper.readableDatabase.query("PRAGMA table_info(`$table`)").use { c ->
            val nameIndex = c.getColumnIndexOrThrow("name")
            while (c.moveToNext()) names += c.getString(nameIndex)
        }
        return names
    }

    companion object {
        const val FORMAT = "sentier-sauvegarde"

        /** Version du schéma de la base (voir AppDatabase). */
        const val SCHEMA = 8

        /** Plus ancienne version encore lisible : les colonnes ajoutées depuis gardent leur valeur par défaut. */
        const val MIN_SCHEMA = 3

        /** Une sauvegarde de plusieurs années tient en quelques Mo ; au-delà, ce n'est pas une sauvegarde. */
        const val MAX_CHARS = 30_000_000

        /** Tables sauvegardées, les tables liées après celles dont elles dépendent. */
        val TABLES = listOf("task_list", "task", "habit", "habit_log", "habit_note", "mood", "daily_steps", "game_event", "reward", "reward_purchase")

        /** Tables présentes dans toute sauvegarde lisible (les notes n'existent que depuis le schéma 5, les achats depuis le 7, l'humeur depuis le 8). */
        private val REQUIRED_TABLES = TABLES - "habit_note" - "reward_purchase" - "mood"

        private fun rowOf(c: Cursor): JSONObject {
            val o = JSONObject()
            for (i in 0 until c.columnCount) {
                val name = c.getColumnName(i)
                when (c.getType(i)) {
                    Cursor.FIELD_TYPE_NULL -> o.put(name, JSONObject.NULL)
                    Cursor.FIELD_TYPE_INTEGER -> o.put(name, c.getLong(i))
                    Cursor.FIELD_TYPE_FLOAT -> o.put(name, c.getDouble(i))
                    Cursor.FIELD_TYPE_STRING -> o.put(name, c.getString(i))
                    else -> Unit // Aucune donnée binaire dans la base.
                }
            }
            return o
        }

        /** Seules les colonnes qui existent vraiment sont reprises : un nom inconnu est ignoré. */
        private fun valuesOf(row: JSONObject, columns: Set<String>): ContentValues {
            val values = ContentValues()
            for (name in row.keys()) {
                if (name !in columns) continue
                when (val v = row.get(name)) {
                    JSONObject.NULL -> values.putNull(name)
                    is Int -> values.put(name, v.toLong())
                    is Long -> values.put(name, v)
                    is Double -> values.put(name, v)
                    is Float -> values.put(name, v.toDouble())
                    is Boolean -> values.put(name, if (v) 1L else 0L)
                    is String -> values.put(name, v)
                    is Number -> values.put(name, v.toDouble())
                    else -> throw BackupException(tr("Cette sauvegarde est abîmée.", "This backup is damaged."))
                }
            }
            return values
        }
    }
}
