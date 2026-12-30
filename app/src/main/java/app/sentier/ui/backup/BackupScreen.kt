/*
 * Sentier — appli de motivation personnelle.
 * Copyright (C) 2026 Les auteurs de Sentier
 * Licence GPL-3.0 ou ultérieure, voir le fichier LICENSE.
 */
package app.sentier.ui.backup

import android.Manifest
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.DocumentsContract
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.SecureFlagPolicy
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import app.sentier.data.AutoBackup
import app.sentier.data.BackupCrypto
import app.sentier.domain.Lang
import app.sentier.domain.tr
import app.sentier.notify.Notifier
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private const val PROTON_DRIVE = "me.proton.android.drive"

/** Ouvre les sélecteurs directement sur le dossier Documents. */
private val documents: Uri = DocumentsContract.buildDocumentUri("com.android.externalstorage.documents", "primary:Documents")

private class OpenBackupFile : ActivityResultContracts.OpenDocument() {
    override fun createIntent(context: Context, input: Array<String>): Intent =
        super.createIntent(context, input).putExtra(DocumentsContract.EXTRA_INITIAL_URI, documents)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BackupScreen(onBack: () -> Unit, vm: BackupViewModel = viewModel(factory = BackupViewModel.Factory)) {
    val context = LocalContext.current
    val state by vm.state.collectAsStateWithLifecycle()
    val auto by vm.auto.collectAsStateWithLifecycle()
    var choosingPassword by remember { mutableStateOf(false) }
    val filePicker = rememberLauncherForActivityResult(OpenBackupFile()) { uri -> uri?.let(vm::open) }
    val folderPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri -> uri?.let(vm::chooseFolder) }
    // Sans cette autorisation, Android bloque l'alerte d'échec et le rappel du dimanche. Demandée une fois la copie en place.
    var canPost by remember { mutableStateOf(Notifier.canPost(context)) }
    val notifications = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { canPost = Notifier.canPost(context) }
    val running = auto.settings.on && auto.hasKey
    LaunchedEffect(running) {
        if (running && !canPost && Build.VERSION.SDK_INT >= 33) notifications.launch(Manifest.permission.POST_NOTIFICATIONS)
    }

    // Le résultat s'affiche en haut : on y remonte pour qu'il soit vu, même depuis « Restaurer » en bas de page.
    val scroll = rememberScrollState()
    LaunchedEffect(state.message, state.busy) {
        if (state.message != null || state.busy) scroll.animateScrollTo(0)
    }
    LaunchedEffect(state.needFolder) {
        if (state.needFolder) {
            vm.folderAsked()
            folderPicker.launch(documents)
        }
    }
    LaunchedEffect(state.share) {
        state.share?.let {
            vm.shareOpened()
            send(context, it)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(tr("Sauvegarde", "Backup")) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, tr("Retour", "Back")) } },
            )
        },
    ) { padding ->
        Column(
            Modifier.padding(padding).fillMaxSize().verticalScroll(scroll).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (state.busy) LinearProgressIndicator(Modifier.fillMaxWidth())
            state.message?.let {
                Text(
                    it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (state.error) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                )
            }

            Section(tr("Copie de nuit", "Nightly copy"), trailing = {
                Switch(
                    checked = running,
                    onCheckedChange = { on ->
                        if (!on) {
                            vm.turnOff()
                        } else {
                            if (auto.hasKey) vm.turnOn() else choosingPassword = true
                        }
                    },
                    enabled = !state.busy,
                    modifier = Modifier.semantics { contentDescription = tr("Copie de nuit", "Nightly copy") },
                )
            }) {
                Text(
                    tr(
                        "Chaque nuit, toutes tes données sont chiffrées avec ton mot de passe puis copiées dans Documents/${AutoBackup.FOLDER}. Les ${AutoBackup.KEEP} dernières copies sont gardées, même si tu désinstalles l'appli.",
                        "Every night, all your data is encrypted with your password then copied to Documents/${AutoBackup.FOLDER}. The last ${AutoBackup.KEEP} copies are kept, even if you uninstall the app.",
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                )
                if (auto.settings.on) {
                    val where = auto.folderName
                    Text(
                        when (where) {
                            null -> tr("Dossier inaccessible : choisis-le à nouveau.", "Folder not accessible: choose it again.")
                            AutoBackup.FOLDER -> tr("Dossier : $where", "Folder: $where")
                            else -> tr("Dossier : $where/${AutoBackup.FOLDER}", "Folder: $where/${AutoBackup.FOLDER}")
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (where == null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                    )
                }
                Text(
                    auto.settings.lastAt?.let { tr("Dernière copie réussie : ", "Last successful copy: ") + formatDate(it) }
                        ?: tr("Aucune copie réussie pour l'instant.", "No successful copy yet."),
                    style = MaterialTheme.typography.bodyMedium,
                )
                auto.settings.error?.let {
                    Text(tr("Dernier essai en échec : ", "Last attempt failed: ") + it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
                }
                if (running && !canPost) {
                    Text(
                        tr("Notifications bloquées : ni alerte d'échec, ni rappel du dimanche. Autorise-les dans les réglages Android.", "Notifications are blocked: you won't be told about a failure, nor on Sundays. Allow them in Android settings."),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
                if (running) {
                    OutlinedButton(onClick = vm::backUpNow, enabled = !state.busy) { Text(tr("Sauvegarder maintenant", "Back up now")) }
                    TextButton(onClick = { folderPicker.launch(documents) }, enabled = !state.busy) { Text(tr("Changer de dossier", "Change folder")) }
                }
                if (auto.hasKey) {
                    TextButton(onClick = { choosingPassword = true }, enabled = !state.busy) { Text(tr("Changer de mot de passe", "Change password")) }
                }
            }

            if (auto.clearCopies > 0) {
                Section(tr("Anciennes copies non chiffrées", "Old unencrypted copies")) {
                    Text(
                        tr(
                            "Il reste ${auto.clearCopies} copies lisibles par tous dans ton dossier « ${auto.folderName} » (fichiers sentier-auto-….json). Une fois ta première copie chiffrée faite, supprime-les avec l'appli Fichiers.",
                            "${auto.clearCopies} copies anyone can read are still in your “${auto.folderName}” folder (sentier-auto-….json files). Once your first encrypted copy is done, delete them with the Files app.",
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }

            Section(tr("Hors du téléphone", "Off the phone")) {
                Text(
                    tr(
                        "En cas de perte ou de vol, seule une copie rangée ailleurs te sauvera. Tu confirmes toi-même l'envoi dans Proton Drive. Un rappel arrive chaque dimanche.",
                        "If your phone is lost or stolen, only a copy kept elsewhere will save you. You confirm the upload yourself in Proton Drive. A reminder comes every Sunday.",
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                )
                Button(onClick = vm::prepareShare, enabled = !state.busy && auto.hasKey) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(tr("Envoyer vers Proton Drive", "Send to Proton Drive"))
                }
                if (!auto.hasKey) {
                    Text(tr("Active d'abord la copie de nuit pour choisir ton mot de passe.", "Turn on the nightly copy first to choose your password."), style = MaterialTheme.typography.bodySmall)
                }
            }

            Section(tr("Restaurer", "Restore")) {
                Text(
                    tr(
                        "Remplace toutes les données actuelles par celles d'une copie. Tu choisis le fichier, tu tapes son mot de passe, puis tu confirmes.",
                        "Replaces all current data with a copy's. You choose the file, type its password, then confirm.",
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                )
                OutlinedButton(onClick = { filePicker.launch(arrayOf("*/*")) }, enabled = !state.busy) {
                    Icon(Icons.Filled.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(tr("Restaurer une copie", "Restore a copy"))
                }
            }

            Row(verticalAlignment = Alignment.Top) {
                Icon(
                    Icons.Filled.Lock,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp).padding(top = 2.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    tr("Le chiffrement se fait sur ton téléphone. Ton mot de passe n'est jamais enregistré : sans lui, une copie est irrécupérable.", "Encryption happens on your phone. Your password is never stored: without it, a copy cannot be recovered."),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }

    if (choosingPassword) {
        NewPasswordDialog(
            changing = auto.hasKey,
            onDismiss = { choosingPassword = false },
            onChosen = {
                choosingPassword = false
                vm.setPassword(it)
            },
        )
    }
    state.locked?.let { UnlockDialog(it.error, state.busy, onDismiss = vm::cancelRestore, onPassword = vm::unlock) }
    state.pending?.let { file ->
        val date = file.createdAt?.let(::formatDate)
        AlertDialog(
            onDismissRequest = vm::cancelRestore,
            title = { Text(tr("Remplacer toutes tes données ?", "Replace all your data?")) },
            text = {
                Text(
                    (date?.let { tr("Copie du $it : ", "Copy from $it: ") } ?: tr("Cette copie contient ", "This copy contains ")) +
                        tr("${file.tasks} tâches, ${file.habits} habitudes et ${file.events} actions dans l'historique du jeu. ", "${file.tasks} tasks, ${file.habits} habits and ${file.events} actions in the game history. ") +
                        tr("Toutes les données actuelles de l'appli seront effacées et remplacées. C'est définitif.", "All the app's current data will be erased and replaced. This cannot be undone."),
                )
            },
            confirmButton = { TextButton(onClick = vm::confirmRestore) { Text(tr("Tout remplacer", "Replace everything")) } },
            dismissButton = { TextButton(onClick = vm::cancelRestore) { Text(tr("Annuler", "Cancel")) } },
        )
    }
}

@Composable
private fun Section(title: String, trailing: @Composable () -> Unit = {}, content: @Composable ColumnScope.() -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                trailing()
            }
            content()
        }
    }
}

/** Les écrans de mot de passe n'apparaissent ni dans les captures d'écran, ni dans la liste des applis récentes. */
private val secret = DialogProperties(securePolicy = SecureFlagPolicy.SecureOn)

@Composable
private fun NewPasswordDialog(changing: Boolean, onDismiss: () -> Unit, onChosen: (String) -> Unit) {
    // « remember » et pas « rememberSaveable » : le mot de passe ne doit pas être écrit dans l'état de l'écran.
    var password by remember { mutableStateOf("") }
    var again by remember { mutableStateOf("") }
    var understood by remember { mutableStateOf(false) }
    val longEnough = password.length >= BackupCrypto.MIN_PASSWORD
    AlertDialog(
        onDismissRequest = onDismiss,
        properties = secret,
        title = { Text(if (changing) tr("Changer de mot de passe", "Change password") else tr("Choisis un mot de passe", "Choose a password")) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    tr("Sans ce mot de passe, tes copies sont irrécupérables : personne ne peut le retrouver. Note-le dans ton gestionnaire de mots de passe.", "Without this password, your copies cannot be recovered: nobody can find it for you. Save it in your password manager."),
                    color = MaterialTheme.colorScheme.error,
                )
                if (changing) Text(tr("Les copies déjà faites gardent l'ancien mot de passe.", "Existing copies keep the old password."))
                PasswordField(
                    password, { password = it }, tr("Mot de passe", "Password"), "motDePasse",
                    hint = tr("${BackupCrypto.MIN_PASSWORD} caractères au moins", "At least ${BackupCrypto.MIN_PASSWORD} characters"),
                    error = password.isNotEmpty() && !longEnough,
                )
                PasswordField(
                    again, { again = it }, tr("Encore une fois", "Once more"), "motDePasse2",
                    hint = if (again.isNotEmpty() && again != password) tr("Les deux ne sont pas identiques", "The two do not match") else null,
                    error = again.isNotEmpty() && again != password,
                )
                Row(
                    Modifier.fillMaxWidth().toggleable(understood, role = Role.Checkbox, onValueChange = { understood = it }),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(checked = understood, onCheckedChange = null, modifier = Modifier.padding(end = 8.dp))
                    Text(tr("J'ai noté mon mot de passe", "I have saved my password"))
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onChosen(password) }, enabled = BackupCrypto.canUse(password, again, understood)) { Text(tr("Valider", "Confirm")) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(tr("Annuler", "Cancel")) } },
    )
}

@Composable
private fun UnlockDialog(error: String?, busy: Boolean, onDismiss: () -> Unit, onPassword: (String) -> Unit) {
    var password by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = { if (!busy) onDismiss() },
        properties = secret,
        title = { Text(tr("Mot de passe de cette copie", "This copy's password")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(tr("Celui que tu avais choisi quand cette copie a été faite.", "The one you had chosen when this copy was made."))
                PasswordField(password, { password = it }, tr("Mot de passe", "Password"), "motDePasse", hint = error, error = error != null)
                if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
            }
        },
        confirmButton = { TextButton(onClick = { onPassword(password) }, enabled = !busy && password.isNotEmpty()) { Text(tr("Ouvrir", "Open")) } },
        dismissButton = { TextButton(onClick = onDismiss, enabled = !busy) { Text(tr("Annuler", "Cancel")) } },
    )
}

@Composable
private fun PasswordField(value: String, onChange: (String) -> Unit, label: String, tag: String, hint: String?, error: Boolean) {
    var shown by remember { mutableStateOf(false) }
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        supportingText = hint?.let { { Text(it) } },
        isError = error,
        singleLine = true,
        visualTransformation = if (shown) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        trailingIcon = {
            IconButton(onClick = { shown = !shown }) {
                Icon(
                    if (shown) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                    if (shown) tr("Cacher le mot de passe", "Hide password") else tr("Montrer le mot de passe", "Show password"),
                )
            }
        },
        modifier = Modifier.fillMaxWidth().testTag(tag),
    )
}

/** Ouvre Proton Drive avec la copie chiffrée, ou le partage d'Android si Proton Drive n'est pas installé. */
private fun send(context: Context, uri: Uri) {
    val intent = Intent(Intent.ACTION_SEND)
        .setType(AutoBackup.MIME)
        .putExtra(Intent.EXTRA_STREAM, uri)
        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    intent.clipData = ClipData.newRawUri(null, uri)
    val direct = Intent(intent).setPackage(PROTON_DRIVE)
    runCatching {
        if (direct.resolveActivity(context.packageManager) != null) {
            context.startActivity(direct)
        } else {
            context.startActivity(Intent.createChooser(intent, tr("Envoyer la copie chiffrée", "Send the encrypted copy")))
        }
    }
}

private fun formatDate(millis: Long): String =
    DateTimeFormatter.ofPattern(tr("d MMMM yyyy 'à' HH:mm", "d MMMM yyyy 'at' HH:mm"), Lang.locale).format(Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()))
