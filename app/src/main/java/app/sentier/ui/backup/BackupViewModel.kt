/*
 * Sentier — appli de motivation personnelle.
 * Copyright (C) 2026 Les auteurs de Sentier
 * Licence GPL-3.0 ou ultérieure, voir le fichier LICENSE.
 */
package app.sentier.ui.backup

import app.sentier.domain.tr
import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import app.sentier.SentierApplication
import app.sentier.data.AutoBackup
import app.sentier.data.AutoBackupSettings
import app.sentier.data.BackupCrypto
import app.sentier.data.BackupException
import app.sentier.data.BackupFile
import app.sentier.notify.HabitReminders
import app.sentier.notify.TaskReminders
import app.sentier.notify.Reminders
import app.sentier.ui.common.app
import app.sentier.widget.Widgets
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class AutoBackupUi(
    val settings: AutoBackupSettings = AutoBackupSettings(),
    val folderName: String? = null,
    /** Un mot de passe a été choisi, et ce téléphone peut encore s'en servir pour la copie de nuit. */
    val hasKey: Boolean = false,
    /** Anciennes copies non chiffrées encore présentes dans le dossier. */
    val clearCopies: Int = 0,
)

/** Fichier chiffré choisi pour une restauration, en attente du mot de passe. */
class LockedFile(val bytes: ByteArray, val error: String? = null)

data class BackupUiState(
    val busy: Boolean = false,
    /** Le mot de passe est prêt : il reste à choisir le dossier. */
    val needFolder: Boolean = false,
    /** Copie chiffrée prête à être envoyée. */
    val share: Uri? = null,
    val locked: LockedFile? = null,
    /** Sauvegarde lue, en attente de confirmation avant de remplacer les données. */
    val pending: BackupFile? = null,
    /** Résultat de la dernière opération, à afficher. */
    val message: String? = null,
    val error: Boolean = false,
)

class BackupViewModel(private val sentier: SentierApplication) : AndroidViewModel(sentier) {
    private val _state = MutableStateFlow(BackupUiState())
    val state: StateFlow<BackupUiState> = _state

    /** Change quand la clé change : elle n'est pas dans les réglages. */
    private val keyChanges = MutableStateFlow(0)

    val auto: StateFlow<AutoBackupUi> = combine(sentier.settings.autoBackup, keyChanges) { s, _ ->
        withContext(Dispatchers.IO) {
            val folder = s.folder?.let(Uri::parse)
            AutoBackupUi(
                settings = s,
                folderName = folder?.let { AutoBackup.folderName(sentier, it) },
                hasKey = sentier.backupKeys.load() != null,
                clearCopies = folder?.let { AutoBackup.oldClearCopies(sentier, it) } ?: 0,
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AutoBackupUi())

    /** Calcule et range la clé de ce mot de passe, puis démarre la copie de nuit. Le mot de passe n'est pas gardé. */
    fun setPassword(password: String) = viewModelScope.launch {
        if (password.length < BackupCrypto.MIN_PASSWORD) return@launch
        _state.value = BackupUiState(busy = true)
        val saved = runCatching { withContext(Dispatchers.Default) { sentier.backupKeys.save(BackupCrypto.newKey(password)) } }
        if (saved.isFailure) {
            _state.value = BackupUiState(message = tr("Ce téléphone n'a pas pu protéger la clé. Rien n'a été changé.", "This phone could not protect the key. Nothing was changed."), error = true)
            return@launch
        }
        keyChanges.update { it + 1 }
        turnOn()
    }

    /** Démarre la copie de nuit, ou demande d'abord le dossier s'il manque ou n'est plus accessible. */
    fun turnOn() = viewModelScope.launch {
        val folder = sentier.settings.currentAutoBackup().folder?.let(Uri::parse)
        val ok = folder != null && withContext(Dispatchers.IO) { AutoBackup.hasAccess(sentier, folder) }
        if (ok) start(null) else _state.value = BackupUiState(needFolder = true)
    }

    fun folderAsked() = _state.update { it.copy(needFolder = false) }

    fun chooseFolder(folder: Uri) = viewModelScope.launch {
        if (runCatching { AutoBackup.keepAccess(sentier, folder) }.isFailure) {
            _state.value = BackupUiState(message = tr("Défi du Jour ne peut pas écrire dans ce dossier. Choisis-en un autre.", "Défi du Jour can't write to this folder. Choose another one."), error = true)
            return@launch
        }
        start(folder.toString())
    }

    private suspend fun start(folder: String?) {
        sentier.settings.setAutoBackup(true, folder)
        runCatching { AutoBackup.schedule(sentier, true) }
        copyNow()
    }

    fun turnOff() = viewModelScope.launch {
        sentier.settings.setAutoBackup(false, null)
        runCatching { AutoBackup.schedule(sentier, false) }
        _state.value = BackupUiState(message = tr("Copie de nuit arrêtée. Les copies déjà faites restent dans ton dossier.", "Nightly copy stopped. Existing copies stay in your folder."))
    }

    fun backUpNow() = viewModelScope.launch { copyNow() }

    private suspend fun copyNow() {
        _state.value = BackupUiState(busy = true)
        val error = AutoBackup.run(sentier)
        _state.value = if (error == null) {
            BackupUiState(message = tr("Copie chiffrée enregistrée.", "Encrypted copy saved."))
        } else {
            BackupUiState(message = error, error = true)
        }
    }

    fun prepareShare() = viewModelScope.launch {
        _state.value = BackupUiState(busy = true)
        _state.value = try {
            BackupUiState(share = AutoBackup.prepareShare(sentier))
        } catch (e: BackupException) {
            BackupUiState(message = e.message, error = true)
        } catch (e: Exception) {
            BackupUiState(message = tr("La copie à envoyer n'a pas pu être préparée.", "The copy to send could not be prepared."), error = true)
        }
    }

    fun shareOpened() = _state.update { it.copy(share = null) }

    /** Lit le fichier choisi. Rien n'est modifié : il faut encore le mot de passe, puis une confirmation. */
    fun open(uri: Uri) = viewModelScope.launch {
        _state.value = BackupUiState(busy = true)
        _state.value = try {
            val bytes = withContext(Dispatchers.IO) {
                sentier.contentResolver.openInputStream(uri)?.use { it.readNBytesCompat(MAX_BYTES + 1) }
            } ?: throw BackupException(tr("Impossible de lire ce fichier.", "Could not read this file."))
            when {
                bytes.size > MAX_BYTES -> throw BackupException(tr("Ce fichier est trop gros pour être une sauvegarde de Défi du Jour.", "This file is too big to be a Défi du Jour backup."))
                BackupCrypto.isEncrypted(bytes) -> BackupUiState(locked = LockedFile(bytes))
                // Fichier d'avant la 0.47 : un JSON en clair, toujours restaurable.
                else -> BackupUiState(pending = withContext(Dispatchers.Default) { sentier.backup.read(String(bytes, Charsets.UTF_8)) })
            }
        } catch (e: BackupException) {
            BackupUiState(message = e.message, error = true)
        } catch (e: Exception) {
            BackupUiState(message = tr("Impossible de lire ce fichier.", "Could not read this file."), error = true)
        }
    }

    fun unlock(password: String) {
        val file = _state.value.locked ?: return
        if (_state.value.busy) return
        viewModelScope.launch {
            _state.value = BackupUiState(busy = true, locked = LockedFile(file.bytes))
            _state.value = try {
                BackupUiState(pending = withContext(Dispatchers.Default) { sentier.backup.read(BackupCrypto.decrypt(file.bytes, password)) })
            } catch (e: BackupException) {
                BackupUiState(locked = LockedFile(file.bytes, e.message))
            }
        }
    }

    fun confirmRestore() {
        val file = _state.value.pending ?: return
        viewModelScope.launch {
            _state.value = BackupUiState(busy = true)
            _state.value = try {
                sentier.backup.restore(file)
                runCatching { Reminders.apply(sentier, sentier.settings.currentReminders()) }
                runCatching { HabitReminders.rescheduleAll(sentier) }
                runCatching { TaskReminders.rescheduleAll(sentier) }
                if (Widgets.anyPlaced(sentier)) runCatching { Widgets.updateAll(sentier) }
                BackupUiState(message = tr("Données restaurées : ${file.tasks} tâches, ${file.habits} habitudes et tout ton historique.", "Data restored: ${file.tasks} tasks, ${file.habits} habits and all your history."))
            } catch (e: BackupException) {
                BackupUiState(message = e.message, error = true)
            }
        }
    }

    fun cancelRestore() {
        _state.value = BackupUiState()
    }

    companion object {
        private const val MAX_BYTES = 30_000_000

        val Factory = viewModelFactory { initializer { BackupViewModel(app()) } }
    }
}

/** Lit au plus [limit] octets (InputStream.readNBytes n'existe qu'à partir d'Android 13). */
private fun java.io.InputStream.readNBytesCompat(limit: Int): ByteArray {
    val out = java.io.ByteArrayOutputStream()
    val buffer = ByteArray(64 * 1024)
    while (out.size() < limit) {
        val n = read(buffer, 0, minOf(buffer.size, limit - out.size()))
        if (n < 0) break
        out.write(buffer, 0, n)
    }
    return out.toByteArray()
}
