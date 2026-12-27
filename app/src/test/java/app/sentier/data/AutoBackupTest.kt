package app.sentier.data

import android.Manifest
import android.app.Application
import android.app.NotificationManager
import android.content.Context
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.work.ListenableWorker
import androidx.work.testing.TestListenableWorkerBuilder
import androidx.work.testing.WorkManagerTestInitHelper
import app.sentier.SentierApplication
import app.sentier.notify.Notifier
import app.sentier.notify.ReminderMessage
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.io.File
import java.time.LocalDateTime

@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class AutoBackupTest {
    private val app: SentierApplication = ApplicationProvider.getApplicationContext()
    private val light = KdfParams(memoryKib = 64, iterations = 1, parallelism = 1)

    /** Robolectric n'a pas d'Android Keystore : le vrai est vérifié sur l'émulateur. */
    private val fakeWrapper = object : KeyWrapper {
        override fun wrap(secret: ByteArray) = secret.map { (it.toInt() xor 0x5A).toByte() }.toByteArray()
        override fun unwrap(wrapped: ByteArray) = wrap(wrapped)
    }

    @Test
    fun fileNamesAreDatedAndSortable() {
        assertEquals("defi-du-jour-2026-12-27-020105.ddj", AutoBackup.fileName(LocalDateTime.of(2026, 12, 27, 2, 1, 5)))
    }

    @Test
    fun keepsTheLastCopyOfTheLastThreeDays() {
        val names = listOf(
            "defi-du-jour-2026-12-23-020000.ddj",
            "defi-du-jour-2026-12-24-020000.ddj",
            "defi-du-jour-2026-12-25-020000.ddj",
            // Plusieurs copies à la main le même jour ne chassent pas celles des nuits d'avant.
            "defi-du-jour-2026-12-26-020000.ddj",
            "defi-du-jour-2026-12-26-181500.ddj",
            "defi-du-jour-2026-12-26-181501.ddj",
        )
        // Les fichiers qui ne viennent pas de l'appli ne sont jamais effacés.
        val others = listOf("photo.jpg", "sentier-auto-2026-11-27.json", "defi-du-jour-notes.ddj", "defi-du-jour-2020-01-01-020000.ddj.txt")
        assertEquals(
            setOf(
                "defi-du-jour-2026-12-23-020000.ddj", "defi-du-jour-2026-12-26-020000.ddj", "defi-du-jour-2026-12-26-181500.ddj",
            ),
            AutoBackup.toDelete(names + others).toSet(),
        )
    }

    @Test
    fun nextNightAndNextSunday() {
        assertEquals(LocalDateTime.of(2026, 12, 28, 2, 0), AutoBackup.nextNight(LocalDateTime.of(2026, 12, 27, 2, 0)))
        assertEquals(LocalDateTime.of(2026, 12, 27, 2, 0), AutoBackup.nextNight(LocalDateTime.of(2026, 12, 27, 1, 59)))
        // Le 27 décembre 2026 est un dimanche.
        assertEquals(LocalDateTime.of(2026, 12, 27, 11, 0), AutoBackup.nextReminder(LocalDateTime.of(2026, 12, 27, 10, 0)))
        assertEquals(LocalDateTime.of(2027, 1, 3, 11, 0), AutoBackup.nextReminder(LocalDateTime.of(2026, 12, 27, 11, 0)))
    }

    @Test
    fun theKeyIsKeptWithoutThePassword() {
        val vault = BackupKeyVault(app, fakeWrapper)
        assertNull(vault.load())
        val key = BackupCrypto.newKey("un mot de passe long", light)
        vault.save(key)
        val loaded = vault.load()!!
        assertEquals("abc", BackupCrypto.decrypt(BackupCrypto.encrypt("abc", loaded), "un mot de passe long"))
        val stored = File(app.noBackupFilesDir, "cle-sauvegarde").readBytes()
        assertFalse(String(stored, Charsets.ISO_8859_1).contains("mot de passe"))
        // Téléphone qui ne peut plus ouvrir la clé : pas de plantage, pas de clé.
        val broken = object : KeyWrapper by fakeWrapper {
            override fun unwrap(wrapped: ByteArray): ByteArray = throw IllegalStateException()
        }
        assertNull(BackupKeyVault(app, broken).load())
        File(app.noBackupFilesDir, "cle-sauvegarde").delete()
        Unit
    }

    /** Mise à jour depuis la 0.46 avec la copie hebdomadaire allumée : rien n'est écrit en clair, l'appli prévient. */
    @Test
    fun withoutAPasswordNothingIsWrittenAndTheUserIsTold() = runBlocking {
        WorkManagerTestInitHelper.initializeTestWorkManager(app)
        shadowOf(app as Application).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        app.settings.setAutoBackup(true, Uri.parse("content://com.android.externalstorage.documents/tree/primary%3ADocuments").toString())
        val worker = TestListenableWorkerBuilder<AutoBackupWorker>(app as Context).build()
        assertEquals(ListenableWorker.Result.success(), worker.doWork())
        assertTrue(app.settings.currentAutoBackup().error!!.contains("mot de passe"))
        assertNull(app.settings.currentAutoBackup().lastAt)

        val manager = app.getSystemService(NotificationManager::class.java)
        fun shown(id: Int) = manager.activeNotifications.any { it.id == id }
        assertTrue(shown(Notifier.ID_BACKUP_FAILED))
        // Le rappel du matin efface les anciens rappels, pas cette alerte.
        Notifier.showTest(app, "essai", "essai")
        Notifier.showMorning(app, ReminderMessage("Bonjour", "2 tâches", emptyList()))
        assertTrue(shown(Notifier.ID_BACKUP_FAILED))
        assertFalse(shown(Notifier.ID_TEST))

        TestListenableWorkerBuilder<SendReminderWorker>(app as Context).build().doWork()
        assertTrue(shown(Notifier.ID_BACKUP_SEND))
        app.settings.setAutoBackup(false, null)
        assertNotNull(app.settings.currentAutoBackup().folder)
        Unit
    }
}
