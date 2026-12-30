/*
 * Sentier — appli de motivation personnelle.
 * Copyright (C) 2026 Les auteurs de Sentier
 * Licence GPL-3.0 ou ultérieure, voir le fichier LICENSE.
 */
package app.sentier.ui.settings

import android.app.Activity
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Switch
import app.sentier.domain.TodayBlock
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import app.sentier.data.ThemeMode
import app.sentier.domain.AppIcons
import app.sentier.domain.AppLanguage
import app.sentier.domain.AppLogo
import app.sentier.domain.IconStyle
import app.sentier.domain.tr
import app.sentier.ui.common.AppIconPreview
import app.sentier.ui.common.AppIconSetting
import app.sentier.ui.common.AppLocale
import app.sentier.ui.common.SectionHeader
import app.sentier.ui.progress.ProgressViewModel

/** Nom d'une langue, chacune écrite dans sa propre langue. */
private fun languageLabel(l: AppLanguage): String = when (l) {
    AppLanguage.SYSTEM -> tr("Comme le téléphone", "Same as the phone")
    AppLanguage.FR -> "Français"
    AppLanguage.EN -> "English"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onOpenReminders: () -> Unit,
    onOpenBackup: () -> Unit,
    onOpenCredits: () -> Unit,
    vm: ProgressViewModel = viewModel(factory = ProgressViewModel.Factory),
) {
    val state by vm.state.collectAsStateWithLifecycle()
    val theme by vm.theme.collectAsStateWithLifecycle()
    val language by vm.language.collectAsStateWithLifecycle()
    val activity = LocalContext.current as? Activity
    val context = LocalContext.current
    var choosingTheme by remember { mutableStateOf(false) }
    var choosingLanguage by remember { mutableStateOf(false) }
    var choosingIcon by remember { mutableStateOf(false) }
    var choosingBlocks by remember { mutableStateOf(false) }
    val hiddenBlocks by vm.hiddenBlocks.collectAsStateWithLifecycle()
    var appIcon by remember { mutableStateOf(AppIconSetting.current(context)) }
    val today = remember { java.time.LocalDate.now() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(tr("Paramètres", "Settings")) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = tr("Retour", "Back"))
                    }
                },
            )
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState())) {
            SectionHeader(tr("Notifications", "Notifications"))
            ListItem(
                headlineContent = { Text(tr("Rappels", "Reminders")) },
                supportingContent = { Text(tr("Matin, soir, tâches en retard, pénalités", "Morning, evening, overdue tasks, penalties")) },
                leadingContent = { Icon(Icons.Filled.Notifications, contentDescription = null) },
                trailingContent = { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null) },
                modifier = Modifier.clickable(onClick = onOpenReminders).padding(horizontal = 4.dp),
            )
            SectionHeader(tr("Apparence", "Appearance"))
            ListItem(
                headlineContent = { Text(tr("Thème", "Theme")) },
                supportingContent = { Text(theme.label) },
                leadingContent = { Icon(Icons.Filled.DarkMode, contentDescription = null) },
                trailingContent = { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null) },
                modifier = Modifier.clickable { choosingTheme = true }.padding(horizontal = 4.dp),
            )
            ListItem(
                headlineContent = { Text(tr("Langue", "Language")) },
                supportingContent = { Text(languageLabel(language)) },
                leadingContent = { Icon(Icons.Filled.Language, contentDescription = null) },
                trailingContent = { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null) },
                modifier = Modifier.clickable { choosingLanguage = true }.padding(horizontal = 4.dp),
            )
            ListItem(
                headlineContent = { Text(tr("Icône et nom de l'appli", "App icon and name")) },
                supportingContent = { Text(stringResource(AppIconSetting.labelRes(appIcon.first)) + " · " + AppIcons.styleName(appIcon.second)) },
                leadingContent = { AppIconPreview(appIcon.first, appIcon.second, 32.dp) },
                trailingContent = { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null) },
                modifier = Modifier.clickable { choosingIcon = true }.padding(horizontal = 4.dp),
            )
            ListItem(
                headlineContent = { Text(tr("Blocs d'« Aujourd'hui »", "“Today” blocks")) },
                supportingContent = { Text(tr("Choisis ce qui s'affiche", "Choose what is shown")) },
                leadingContent = { Icon(Icons.Filled.Dashboard, contentDescription = null) },
                trailingContent = { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null) },
                modifier = Modifier.clickable { choosingBlocks = true }.padding(horizontal = 4.dp),
            )
            SectionHeader(tr("Données", "Data"))
            ListItem(
                headlineContent = { Text(tr("Sauvegarde", "Backup")) },
                supportingContent = { Text(tr("Copie chiffrée chaque nuit, envoi et restauration", "Encrypted nightly copy, sending and restoring")) },
                leadingContent = { Icon(Icons.Filled.Backup, contentDescription = null) },
                trailingContent = { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null) },
                modifier = Modifier.clickable(onClick = onOpenBackup).padding(horizontal = 4.dp),
            )
            SectionHeader(tr("À propos", "About"))
            ListItem(
                headlineContent = { Text(tr("Crédits et licence", "Credits and license")) },
                supportingContent = { Text(tr("Logiciel libre, GPL-3.0", "Free software, GPL-3.0")) },
                leadingContent = { Icon(Icons.Filled.Info, contentDescription = null) },
                trailingContent = { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null) },
                modifier = Modifier.clickable(onClick = onOpenCredits).padding(horizontal = 4.dp),
            )
            Spacer(Modifier.height(16.dp))
        }
    }

    if (choosingTheme) {
        AlertDialog(
            onDismissRequest = { choosingTheme = false },
            title = { Text(tr("Thème", "Theme")) },
            text = {
                Column(Modifier.selectableGroup()) {
                    for (mode in ThemeMode.entries) {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .selectable(selected = mode == theme, role = Role.RadioButton, onClick = {
                                    vm.setTheme(mode)
                                    choosingTheme = false
                                })
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(selected = mode == theme, onClick = null)
                            Text(mode.label, modifier = Modifier.padding(start = 12.dp))
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { choosingTheme = false }) { Text(tr("Fermer", "Close")) } },
        )
    }

    if (choosingBlocks) {
        AlertDialog(
            onDismissRequest = { choosingBlocks = false },
            title = { Text(tr("Blocs affichés", "Shown blocks")) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    for (block in TodayBlock.entries) {
                        val on = block.id !in hiddenBlocks
                        Row(
                            Modifier.fillMaxWidth().toggleable(value = on, role = Role.Switch, onValueChange = { vm.setBlockHidden(block.id, !it) }).padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(block.label, Modifier.weight(1f))
                            Switch(checked = on, onCheckedChange = null)
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { choosingBlocks = false }) { Text(tr("Fermer", "Close")) } },
        )
    }

    if (choosingIcon) {
        val level = state.level.level
        AlertDialog(
            onDismissRequest = { choosingIcon = false },
            title = { Text(tr("Icône et nom de l'appli", "App icon and name")) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    Text(tr("Logo", "Logo"), style = MaterialTheme.typography.labelLarge)
                    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        for (l in AppLogo.entries) {
                            Column(
                                Modifier.selectable(selected = l == appIcon.first, role = Role.RadioButton, onClick = {
                                    AppIconSetting.set(context, l, appIcon.second)
                                    appIcon = l to appIcon.second
                                }),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                AppIconPreview(
                                    l, appIcon.second, 48.dp,
                                    Modifier.then(if (l == appIcon.first) Modifier.border(3.dp, MaterialTheme.colorScheme.primary, CircleShape) else Modifier),
                                )
                                Text(stringResource(AppIconSetting.labelRes(l)), style = MaterialTheme.typography.labelSmall, maxLines = 1)
                            }
                        }
                    }
                    Text(tr("Habillage", "Style"), style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = 8.dp))
                    Column(Modifier.selectableGroup()) {
                        for (st in IconStyle.entries) {
                            val available = AppIcons.isAvailable(st, level, today)
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .selectable(selected = st == appIcon.second, enabled = available, role = Role.RadioButton, onClick = {
                                        AppIconSetting.set(context, appIcon.first, st)
                                        appIcon = appIcon.first to st
                                    })
                                    .padding(vertical = 6.dp)
                                    .alpha(if (available) 1f else 0.45f),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                RadioButton(selected = st == appIcon.second, onClick = null, enabled = available)
                                AppIconPreview(appIcon.first, st, 40.dp, Modifier.padding(start = 12.dp))
                                Column(Modifier.padding(start = 12.dp)) {
                                    Text(AppIcons.styleName(st))
                                    if (!available) {
                                        Text(
                                            AppIcons.lockedHint(st),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }
                    }
                    Text(
                        tr("Les paliers se débloquent avec ton niveau (tu es niveau $level). Les saisons sont ouvertes à tous, pendant quelques semaines autour de la fête. Ton lanceur peut mettre quelques secondes à actualiser l'icône ; tes données ne changent pas.",
                            "Tiers unlock with your level (you are level $level). Seasons are open to everyone for a few weeks around the holiday. Your launcher may take a few seconds to refresh the icon; your data stays the same."),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
            },
            confirmButton = { TextButton(onClick = { choosingIcon = false }) { Text(tr("Fermer", "Close")) } },
        )
    }

    if (choosingLanguage) {
        AlertDialog(
            onDismissRequest = { choosingLanguage = false },
            title = { Text(tr("Langue", "Language")) },
            text = {
                Column(Modifier.selectableGroup()) {
                    for (l in AppLanguage.entries) {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .selectable(selected = l == language, role = Role.RadioButton, onClick = {
                                    choosingLanguage = false
                                    vm.setLanguage(l) { activity?.let { AppLocale.restart(it) } }
                                })
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(selected = l == language, onClick = null)
                            Text(languageLabel(l), modifier = Modifier.padding(start = 12.dp))
                        }
                    }
                    Text(
                        tr("L'appli redémarre pour changer de langue. Tes données ne changent pas.",
                            "The app restarts to change language. Your data stays the same."),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
            },
            confirmButton = { TextButton(onClick = { choosingLanguage = false }) { Text(tr("Fermer", "Close")) } },
        )
    }
}
