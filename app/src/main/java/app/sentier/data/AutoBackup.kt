/*
 * Sentier — appli de motivation personnelle.
 * Copyright (C) 2026 Les auteurs de Sentier
 * Licence GPL-3.0 ou ultérieure, voir le fichier LICENSE.
 */
package app.sentier.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.DocumentsContract
import android.provider.DocumentsContract.Document
import androidx.core.content.FileProvider
import androidx.work.BackoffPolicy
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import app.sentier.SentierApplication
import app.sentier.domain.tr
import app.sentier.notify.Notifier
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.time.DayOfWeek
import java.time.Duration
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters
import java.util.concurrent.TimeUnit

/**
 * Copie de nuit : toutes les données, chiffrées sur le téléphone, dans Documents/Défi du Jour.
 * Les trois dernières sont gardées. L'accès passe par le sélecteur de dossiers d'Android (aucune
 * permission de stockage), donc les fichiers restent après une désinstallation.
 */
object AutoBackup {
    private const val WORK = "sauvegarde-nuit"
    private const val WORK_CATCH_UP = "sauvegarde-rattrapage"
    private const val WORK_REMINDER = "sauvegarde-rappel-envoi"
    /** Ancienne copie hebdomadaire, qui n'était pas chiffrée. */
    private const val WORK_OLD = "sauvegarde-auto"
    private const val OLD_PREFIX = "sentier-auto-"

    const val FOLDER = "Défi du Jour"
    const val PREFIX = "defi-du-jour-"
    const val EXTENSION = ".ddj"
    /** Fichier en cours d'écriture : renommé une fois relu et vérifié. */
    private const val PARTIAL = ".partiel"
    const val KEEP = 3
    const val MIME = "application/octet-stream"
    private val STAMP = DateTimeFormatter.ofPattern("yyyy-MM-dd-HHmmss")
    private val NAME = Regex("""defi-du-jour-(\d{4}-\d{2}-\d{2})-\d{6}\.ddj""")
    private const val NIGHT_HOUR = 2L
    private const val REMINDER_HOUR = 11L
    /** Au-delà, une nuit a été manquée : on rattrape à l'ouverture de l'appli. */
    private const val LATE_MS = 36 * 3_600_000L

    /** Une seule copie à la fois (copie de nuit et bouton « Sauvegarder maintenant »). */
    private val mutex = Mutex()

    fun fileName(at: LocalDateTime): String = PREFIX + STAMP.format(at) + EXTENSION

    /** Fichiers à effacer : on garde la dernière copie de chacun des [KEEP] derniers jours. Les autres fichiers ne sont jamais touchés. */
    fun toDelete(names: Collection<String>): List<String> {
        val ours = names.filter { NAME.matches(it) }.sortedDescending()
        val kept = ours.distinctBy { NAME.matchEntire(it)!!.groupValues[1] }.take(KEEP).toSet()
        return ours.filter { it !in kept }
    }

    fun nextNight(now: LocalDateTime): LocalDateTime {
        val at = now.toLocalDate().atStartOfDay().plusHours(NIGHT_HOUR)
        return if (at.isAfter(now)) at else at.plusDays(1)
    }

    /** Prochain dimanche à 11 h. */
    fun nextReminder(now: LocalDateTime): LocalDateTime {
        val at = now.toLocalDate().with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY)).atStartOfDay().plusHours(REMINDER_HOUR)
        return if (at.isAfter(now)) at else at.plusWeeks(1)
    }

    fun schedule(context: Context, on: Boolean, policy: ExistingPeriodicWorkPolicy = ExistingPeriodicWorkPolicy.CANCEL_AND_REENQUEUE) {
        val wm = WorkManager.getInstance(context)
        wm.cancelUniqueWork(WORK_OLD)
        if (!on) {
            wm.cancelUniqueWork(WORK)
            wm.cancelUniqueWork(WORK_CATCH_UP)
            wm.cancelUniqueWork(WORK_REMINDER)
            return
        }
        val now = LocalDateTime.now()
        wm.enqueueUniquePeriodicWork(
            WORK, policy,
            PeriodicWorkRequestBuilder<AutoBackupWorker>(1, TimeUnit.DAYS)
                .setInitialDelay(Duration.between(now, nextNight(now)))
                .setBackoffCriteria(BackoffPolicy.LINEAR, 20, TimeUnit.MINUTES)
                .build(),
        )
        wm.enqueueUniquePeriodicWork(
            WORK_REMINDER, policy,
            PeriodicWorkRequestBuilder<SendReminderWorker>(7, TimeUnit.DAYS)
                .setInitialDelay(Duration.between(now, nextReminder(now)))
                .build(),
        )
    }

    /** À l'ouverture de l'appli : s'assure que la copie de nuit est programmée, et rattrape une nuit manquée. */
    suspend fun ensureScheduled(app: SentierApplication, now: Long = System.currentTimeMillis()) {
        clearShared(app)
        val s = app.settings.currentAutoBackup()
        if (!s.on || s.folder == null) return
        schedule(app, true, ExistingPeriodicWorkPolicy.KEEP)
        if (now - (s.lastAt ?: 0L) > LATE_MS) {
            WorkManager.getInstance(app).enqueueUniqueWork(
                WORK_CATCH_UP, ExistingWorkPolicy.KEEP, OneTimeWorkRequestBuilder<AutoBackupWorker>().build(),
            )
        }
    }

    /** Garde l'accès au dossier choisi, même après un redémarrage. */
    fun keepAccess(context: Context, folder: Uri) {
        context.contentResolver.takePersistableUriPermission(
            folder, Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION,
        )
    }

    /** Vrai si l'appli peut encore écrire dans le dossier choisi. */
    fun hasAccess(context: Context, folder: Uri): Boolean =
        context.contentResolver.persistedUriPermissions.any { it.uri == folder && it.isWritePermission } && folderName(context, folder) != null

    /** Nom lisible du dossier choisi, ou null s'il n'est plus accessible. */
    fun folderName(context: Context, folder: Uri): String? = runCatching {
        context.contentResolver.query(root(folder), arrayOf(Document.COLUMN_DISPLAY_NAME), null, null, null)?.use { c ->
            if (c.moveToFirst()) c.getString(0) else null
        }
    }.getOrNull()

    /** Nombre d'anciennes copies automatiques non chiffrées encore présentes dans le dossier choisi. */
    fun oldClearCopies(context: Context, folder: Uri): Int = runCatching {
        children(context, folder, root(folder)).count { it.name.startsWith(OLD_PREFIX) && it.name.endsWith(".json") }
    }.getOrDefault(0)

    /** Écrit une copie chiffrée maintenant. Renvoie un message d'erreur, ou null si tout s'est bien passé. */
    suspend fun run(app: SentierApplication): String? = mutex.withLock {
        val folder = app.settings.currentAutoBackup().folder?.let(Uri::parse)
            ?: return@withLock tr("Choisis d'abord un dossier.", "Choose a folder first.")
        val error = try {
            withContext(Dispatchers.IO) {
                val key = app.backupKeys.load() ?: throw BackupException(noKey())
                write(app, folder, fileName(LocalDateTime.now()), BackupCrypto.encrypt(app.backup.export(), key))
            }
            null
        } catch (e: CancellationException) {
            throw e
        } catch (e: BackupException) {
            e.message
        } catch (e: SecurityException) {
            tr("Défi du Jour n'a plus accès au dossier choisi : choisis-le à nouveau.", "Défi du Jour no longer has access to the chosen folder: choose it again.")
        } catch (e: Exception) {
            tr("La copie n'a pas pu être écrite dans le dossier choisi.", "The copy could not be written to the chosen folder.")
        }
        app.settings.setAutoBackupResult(if (error == null) System.currentTimeMillis() else null, error)
        if (error == null) Notifier.cancel(app, Notifier.ID_BACKUP_FAILED)
        error
    }

    private fun noKey() = tr("Choisis un mot de passe dans Paramètres > Sauvegarde pour chiffrer tes copies.", "Choose a password in Settings > Backup to encrypt your copies.")

    /** Prépare une copie chiffrée à envoyer avec le partage d'Android, et renvoie son adresse. */
    suspend fun prepareShare(app: SentierApplication): Uri = withContext(Dispatchers.IO) {
        val key = app.backupKeys.load() ?: throw BackupException(noKey())
        clearShared(app, keepRecent = false)
        val file = File(sharedDir(app).apply { mkdirs() }, fileName(LocalDateTime.now()))
        file.writeBytes(BackupCrypto.encrypt(app.backup.export(), key))
        FileProvider.getUriForFile(app, app.packageName + ".partage", file)
    }

    private fun sharedDir(context: Context) = File(context.cacheDir, "partage")

    /** Efface les copies préparées pour un envoi. Une copie récente peut être encore en cours d'envoi. */
    private fun clearShared(context: Context, keepRecent: Boolean = true) {
        val limit = System.currentTimeMillis() - 24 * 3_600_000L
        sharedDir(context).listFiles()?.forEach { if (!keepRecent || it.lastModified() < limit) it.delete() }
    }

    private class Child(val name: String, val uri: Uri, val isFolder: Boolean)

    private fun root(folder: Uri): Uri = DocumentsContract.buildDocumentUriUsingTree(folder, DocumentsContract.getTreeDocumentId(folder))

    private fun children(context: Context, tree: Uri, parent: Uri): List<Child> {
        val uri = DocumentsContract.buildChildDocumentsUriUsingTree(tree, DocumentsContract.getDocumentId(parent))
        val columns = arrayOf(Document.COLUMN_DOCUMENT_ID, Document.COLUMN_DISPLAY_NAME, Document.COLUMN_MIME_TYPE)
        val cursor = context.contentResolver.query(uri, columns, null, null, null) ?: throw IllegalStateException("dossier illisible")
        return cursor.use { c ->
            buildList {
                while (c.moveToNext()) {
                    add(Child(c.getString(1).orEmpty(), DocumentsContract.buildDocumentUriUsingTree(tree, c.getString(0)), c.getString(2) == Document.MIME_TYPE_DIR))
                }
            }
        }
    }

    /** Le dossier « Défi du Jour » dans celui qui a été choisi (ou lui-même s'il porte déjà ce nom). */
    private fun ownFolder(context: Context, tree: Uri): Uri {
        val root = root(tree)
        if (folderName(context, tree) == FOLDER) return root
        return children(context, tree, root).firstOrNull { it.isFolder && it.name == FOLDER }?.uri
            ?: DocumentsContract.createDocument(context.contentResolver, root, Document.MIME_TYPE_DIR, FOLDER)
            ?: throw IllegalStateException("création du dossier impossible")
    }

    /**
     * Écrit sous un nom provisoire, relit pour vérifier, puis donne le nom définitif. Les anciennes copies
     * ne sont effacées qu'après : une écriture ratée ne fait jamais perdre une bonne copie.
     */
    private fun write(context: Context, tree: Uri, name: String, data: ByteArray) {
        val resolver = context.contentResolver
        val parent = ownFolder(context, tree)
        for (old in children(context, tree, parent)) {
            if (old.name.startsWith(PREFIX) && old.name.endsWith(PARTIAL)) runCatching { DocumentsContract.deleteDocument(resolver, old.uri) }
        }
        val target = DocumentsContract.createDocument(resolver, parent, MIME, name + PARTIAL) ?: throw IllegalStateException("création impossible")
        try {
            (resolver.openOutputStream(target, "wt") ?: throw IllegalStateException("écriture impossible")).use { it.write(data) }
            val written = resolver.openInputStream(target)?.use { it.readBytes() }
            check(written != null && written.contentEquals(data)) { "relecture différente" }
            DocumentsContract.renameDocument(resolver, target, name)
        } catch (e: Exception) {
            runCatching { DocumentsContract.deleteDocument(resolver, target) }
            throw e
        }
        val now = children(context, tree, parent)
        val extra = toDelete(now.map { it.name }).toSet()
        for (old in now) if (old.name in extra) runCatching { DocumentsContract.deleteDocument(resolver, old.uri) }
    }
}

/** La copie de nuit. Réessaie deux fois avant de prévenir d'un échec. */
class AutoBackupWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val app = applicationContext as SentierApplication
        val s = app.settings.currentAutoBackup()
        if (!s.on || s.folder == null) return Result.success()
        val error = AutoBackup.run(app) ?: return Result.success()
        // Sans mot de passe, réessayer ne sert à rien.
        if (app.backupKeys.exists && runAttemptCount < 2) return Result.retry()
        Notifier.showBackupFailed(app, error)
        return Result.success()
    }
}

/** Chaque dimanche : rappelle d'envoyer une copie hors du téléphone. */
class SendReminderWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val app = applicationContext as SentierApplication
        if (app.settings.currentAutoBackup().on) Notifier.showBackupSend(app)
        return Result.success()
    }
}
