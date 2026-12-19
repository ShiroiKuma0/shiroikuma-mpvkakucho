package app.marlboroadvance.mpvex.shiroikuma.sk

import android.content.Context
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.ImportExport
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.documentfile.provider.DocumentFile
import app.marlboroadvance.mpvex.BuildConfig
import app.marlboroadvance.mpvex.R
import app.marlboroadvance.mpvex.database.MpvExDatabase
import app.marlboroadvance.mpvex.shiroikuma.AutomationAuth
import app.marlboroadvance.mpvex.shiroikuma.ShiroikumaBackup
import app.marlboroadvance.mpvex.shiroikuma.sk.m3.Checkbox
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.koin.compose.koinInject

/** Import cap for the settings ZIP (fonts ride along, so above a JSON-only cap). */
private const val IMPORT_MAX_BYTES = 128 * 1024 * 1024

/** What the search finds in the section "Export / Import". */
internal val backupRows: List<SkRow> = listOf(
    skRow(R.string.sk_backup_dir, R.string.sk_backup_dir_unset),
    skRow(R.string.sk_backup_open, R.string.sk_backup_open_note),
    skRow(R.string.sk_auto_enabled, R.string.sk_auto_enabled_note),
    skRow(R.string.sk_auto_token_use, R.string.sk_auto_token_use_note),
    skRow(R.string.sk_auto_token_copy),
    skRow(R.string.sk_auto_token_regenerate),
)

/** The name a category of the backup is shown by. */
@Composable
private fun catLabel(cat: ShiroikumaBackup.Cat): String = stringResource(
    when (cat) {
        ShiroikumaBackup.Cat.UI -> R.string.sk_backup_cat_ui
        ShiroikumaBackup.Cat.UI_FONTS -> R.string.sk_backup_cat_fonts
        ShiroikumaBackup.Cat.SETTINGS -> R.string.sk_backup_cat_settings
        ShiroikumaBackup.Cat.PLAYLISTS -> R.string.sk_backup_cat_playlists
        ShiroikumaBackup.Cat.HISTORY -> R.string.sk_backup_cat_history
        ShiroikumaBackup.Cat.NETWORK -> R.string.sk_backup_cat_network
    },
)

/**
 * Export / Import, and the automation that drives it from the sister apps. Automation lives here,
 * below the export rows: it is a backup feature, so it is found where backup lives — never a
 * section, page or dialog of its own. [onLeave] closes the page after a finished export.
 */
@Composable
internal fun BackupSection(onLeave: () -> Unit) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var panel by remember { mutableStateOf(false) }
    var refresh by remember { mutableIntStateOf(0) }
    var automationEnabled by remember { mutableStateOf(AutomationAuth.enabled(context)) }
    var requireToken by remember { mutableStateOf(AutomationAuth.requireToken(context)) }
    var token by remember { mutableStateOf(AutomationAuth.token(context)) }
    var confirmRegenerate by remember { mutableStateOf(false) }

    val status by produceState<Pair<String?, ShiroikumaBackup.LatestExport?>>(null to null, refresh) {
        value = withContext(Dispatchers.IO) { ShiroikumaBackup.dirLabel(context) to ShiroikumaBackup.latestExport(context) }
    }
    val dirPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) { ShiroikumaBackup.setDirUri(context, uri); refresh++ }
    }

    RowNote(stringResource(R.string.sk_backup_intro))
    val (dirName, latest) = status
    ActionRow(
        stringResource(R.string.sk_backup_dir), Icons.Rounded.Folder, SkRole.ICON_SHARE,
        description = dirName ?: stringResource(R.string.sk_backup_dir_unset), descriptionWarns = dirName == null, opens = true,
    ) { dirPicker.launch(ShiroikumaBackup.dirUri(context)) }
    RowNote(
        when {
            dirName == null -> stringResource(R.string.sk_backup_none_set)
            latest == null -> stringResource(R.string.sk_backup_none_yet)
            else -> stringResource(R.string.sk_backup_latest, latest.timestampText, ShiroikumaBackup.humanSize(latest.sizeBytes))
        },
        warn = dirName == null,
    )
    ActionRow(
        stringResource(R.string.sk_backup_open), Icons.Rounded.ImportExport, SkRole.ICON_SHARE,
        description = stringResource(R.string.sk_backup_open_note), main = true, opens = true,
    ) { panel = true }

    SubHeader(stringResource(R.string.sk_auto_heading))
    ToggleRow(stringResource(R.string.sk_auto_enabled), automationEnabled, stringResource(R.string.sk_auto_enabled_note), level = 2, icon = Icons.Rounded.SmartToy, tint = SkRole.ICON_CALL) {
        automationEnabled = it
        AutomationAuth.setEnabled(context, it)
    }
    ToggleRow(stringResource(R.string.sk_auto_token_use), requireToken, stringResource(R.string.sk_auto_token_use_note), level = 2, icon = Icons.Rounded.Lock, tint = SkRole.ICON_BLOCK) {
        requireToken = it
        AutomationAuth.setRequireToken(context, it)
    }
    // Shown only while a token is asked for: a secret under an off switch invites pasting it where it does nothing.
    if (requireToken) {
        val copied = stringResource(R.string.sk_auto_token_copied)
        ActionRow(
            stringResource(R.string.sk_auto_token_copy), Icons.Rounded.ContentCopy, SkRole.ICON_SHARE, level = 2,
            description = "${token.take(8)}…${token.takeLast(8)}",
        ) {
            clipboard.setText(AnnotatedString(token))
            SkToast.show(copied)
        }
        ActionRow(stringResource(R.string.sk_auto_token_regenerate), Icons.Rounded.Key, level = 2, destructive = true) { confirmRegenerate = true }
    }

    if (confirmRegenerate) {
        val done = stringResource(R.string.sk_auto_token_regenerated)
        SkDialog(
            onDismiss = { confirmRegenerate = false },
            title = stringResource(R.string.sk_auto_token_regenerate), icon = Icons.Rounded.RestartAlt, iconTint = SkUi.color(SkRole.PILL_DESTRUCTIVE),
            buttons = {
                SkPill(stringResource(R.string.sk_cancel)) { confirmRegenerate = false }
                SkPill(stringResource(R.string.sk_auto_token_regenerate_confirm), main = true, destructive = true) {
                    token = AutomationAuth.regenerateToken(context)
                    confirmRegenerate = false
                    SkToast.show(done, long = true)
                }
            },
        ) { Text(stringResource(R.string.sk_auto_token_regenerate_ask)) }
    }

    if (panel) {
        ExportImportPanel(
            onDismiss = { panel = false },
            onCloseChain = { panel = false; onLeave() },
            onDirChanged = { refresh++ },
        )
    }
}

private sealed interface EximInfo {
    data class ExportDone(val summary: String, val file: String) : EximInfo
    data class ImportDone(val restored: List<Pair<ShiroikumaBackup.Cat, Int?>>) : EximInfo
    data class Failure(val message: String) : EximInfo
}

/**
 * The Export / Import panel: the directory, the newest export there, the categories, and
 * Cancel · Import · Export. Success (an export acknowledged, or "Later" after an import) closes
 * the info dialog, the panel and the UI page; a failure closes only the info dialog.
 */
@Composable
private fun ExportImportPanel(onDismiss: () -> Unit, onCloseChain: () -> Unit, onDirChanged: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val db = koinInject<MpvExDatabase>()
    var refresh by remember { mutableIntStateOf(0) }
    var busy by remember { mutableStateOf(false) }
    var info by remember { mutableStateOf<EximInfo?>(null) }
    val selected = remember {
        mutableStateMapOf<ShiroikumaBackup.Cat, Boolean>().apply { ShiroikumaBackup.Cat.entries.forEach { put(it, it.defaultOn) } }
    }
    val status by produceState<Pair<String?, ShiroikumaBackup.LatestExport?>>(null to null, refresh) {
        value = withContext(Dispatchers.IO) { ShiroikumaBackup.dirLabel(context) to ShiroikumaBackup.latestExport(context) }
    }
    val unknown = stringResource(R.string.sk_backup_unknown_error)
    val cancelled = stringResource(R.string.sk_backup_export_cancelled)
    val exportFailed = stringResource(R.string.sk_backup_export_failed)
    val importFailed = stringResource(R.string.sk_backup_import_failed)
    val unreadable = stringResource(R.string.sk_backup_unreadable)
    val noneChosen = stringResource(R.string.sk_backup_none_chosen)

    fun selectedCats(): Set<ShiroikumaBackup.Cat> = selected.filterValues { it }.keys

    fun runExport(displayName: String, discard: () -> Unit = {}, open: () -> java.io.OutputStream?) {
        scope.launch {
            busy = true
            runCatching {
                withContext(Dispatchers.IO) {
                    ShiroikumaBackup.beginRun()
                    try {
                        val out = open() ?: error(unreadable)
                        out.use { ShiroikumaBackup.export(context, db, BuildConfig.VERSION_NAME, selectedCats(), it) }
                    } finally {
                        ShiroikumaBackup.endRun()
                    }
                }
            }.onSuccess { summary ->
                refresh++
                onDirChanged()
                info = EximInfo.ExportDone(summary, displayName)
            }.onFailure { failure ->
                withContext(Dispatchers.IO) { runCatching { discard() } }
                info = EximInfo.Failure(
                    if (failure is ShiroikumaBackup.ExportCancelled) cancelled else exportFailed.format(failure.message ?: unknown),
                )
            }
            busy = false
        }
    }

    val dirPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) { ShiroikumaBackup.setDirUri(context, uri); refresh++; onDirChanged() }
    }
    // No directory set: a save-as picker, so that a one-off export still works.
    val saveAs = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/zip")) { uri ->
        if (uri != null) {
            runExport(uri.lastPathSegment ?: "export", discard = { DocumentFile.fromSingleUri(context, uri)?.delete() }) {
                context.contentResolver.openOutputStream(uri)
            }
        }
    }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            busy = true
            runCatching {
                withContext(Dispatchers.IO) {
                    val bytes = context.contentResolver.openInputStream(uri)?.use { input ->
                        input.readBytes().also { require(it.size <= IMPORT_MAX_BYTES) { "archive too large" } }
                    } ?: error(unreadable)
                    ShiroikumaBackup.import(context, db, bytes, selectedCats())
                }
            }.onSuccess { info = EximInfo.ImportDone(it.restored) }
                .onFailure { info = EximInfo.Failure(importFailed.format(it.message ?: unknown)) }
            busy = false
        }
    }

    fun onExport() {
        if (selectedCats().isEmpty()) { info = EximInfo.Failure(noneChosen); return }
        val dir = ShiroikumaBackup.exportDir(context)
        val name = ShiroikumaBackup.exportFileName()
        if (dir == null) {
            saveAs.launch(name)
        } else {
            var created: DocumentFile? = null
            runExport(name, discard = { created?.delete() }) {
                val file = dir.createFile("application/zip", name) ?: error(unreadable)
                created = file
                context.contentResolver.openOutputStream(file.uri)
            }
        }
    }

    SkDialog(
        onDismiss = { if (!busy) onDismiss() },
        title = stringResource(R.string.sk_backup_panel_title),
        icon = Icons.Rounded.ImportExport,
        iconTint = SkUi.color(SkRole.ICON_SHARE),
        wide = true,
        buttons = {
            SkPill(stringResource(R.string.sk_cancel), enabled = !busy, onClick = onDismiss)
            SkPill(stringResource(R.string.sk_backup_import), enabled = !busy) {
                importLauncher.launch(arrayOf("application/zip", "application/octet-stream", "*/*"))
            }
            SkPill(stringResource(R.string.sk_backup_export), main = true, enabled = !busy, onClick = ::onExport)
        },
    ) {
        Text(stringResource(R.string.sk_backup_panel_intro), color = SkUi.color(SkRole.TEXT_NOTE), fontSize = noteSp())
        Spacer(Modifier.height(10.dp))
        val (dirName, latest) = status
        val shape = RoundedCornerShape(10.dp)
        Column(
            Modifier.fillMaxWidth().clip(shape).border(skPillWidth(true), SkUi.color(if (dirName == null) SkRole.TEXT_UNSET else SkRole.DIALOG_FRAME), shape)
                .clickable(enabled = !busy) { dirPicker.launch(ShiroikumaBackup.dirUri(context)) }.padding(12.dp),
        ) {
            Text(stringResource(R.string.sk_backup_dir), color = SkUi.color(SkRole.TEXT_NOTE), fontSize = noteSp())
            Text(
                dirName ?: stringResource(R.string.sk_backup_dir_unset), fontWeight = FontWeight.Bold, fontSize = labelSp(),
                color = SkUi.color(if (dirName == null) SkRole.TEXT_UNSET else SkRole.DIALOG_TEXT),
            )
        }
        Text(
            when {
                dirName == null -> stringResource(R.string.sk_backup_none_set)
                latest == null -> stringResource(R.string.sk_backup_none_yet)
                else -> stringResource(R.string.sk_backup_latest, latest.timestampText, ShiroikumaBackup.humanSize(latest.sizeBytes))
            },
            color = SkUi.color(if (dirName == null) SkRole.TEXT_UNSET else SkRole.TEXT_NOTE), fontSize = noteSp(),
            modifier = Modifier.padding(top = 6.dp),
        )
        SkDivider(Modifier.padding(vertical = 10.dp))
        val all = ShiroikumaBackup.Cat.entries.all { selected[it] == true }
        CheckRow(stringResource(R.string.sk_backup_select_all), all, bold = true, level = 0) { checked ->
            ShiroikumaBackup.Cat.entries.forEach { selected[it] = checked }
        }
        ShiroikumaBackup.Cat.topLevel.forEach { cat ->
            CheckRow(catLabel(cat), selected[cat] == true, level = 0) { checked ->
                selected[cat] = checked
                ShiroikumaBackup.Cat.childrenOf(cat).forEach { selected[it] = checked }
            }
            ShiroikumaBackup.Cat.childrenOf(cat).forEach { child ->
                CheckRow(catLabel(child), selected[child] == true, level = 1) { selected[child] = it }
            }
        }
    }

    when (val current = info) {
        is EximInfo.ExportDone -> SkDialog(
            onDismiss = {},
            title = stringResource(R.string.sk_backup_export_done),
            icon = Icons.Rounded.ImportExport, iconTint = SkUi.color(SkRole.ICON_CALL),
            buttons = { SkPill(stringResource(R.string.sk_ok), main = true) { info = null; onCloseChain() } },
        ) { Text(stringResource(R.string.sk_backup_export_done_body, current.file)) }

        is EximInfo.ImportDone -> SkDialog(
            onDismiss = {},
            title = stringResource(R.string.sk_backup_import_done),
            icon = Icons.Rounded.ImportExport, iconTint = SkUi.color(SkRole.ICON_CALL),
            buttons = {
                SkPill(stringResource(R.string.sk_backup_later)) { info = null; onCloseChain() }
                SkPill(stringResource(R.string.sk_backup_restart), main = true) { restartApp(context) }
            },
        ) {
            if (current.restored.isEmpty()) {
                Text(stringResource(R.string.sk_backup_import_nothing))
            } else {
                Text(stringResource(R.string.sk_backup_import_restored))
                Spacer(Modifier.height(6.dp))
                current.restored.forEach { (cat, count) ->
                    val label = catLabel(cat)
                    Text(
                        when {
                            count == null -> "• $label"
                            cat == ShiroikumaBackup.Cat.UI_FONTS -> "• " + stringResource(R.string.sk_backup_restored_files, label, count)
                            else -> "• " + stringResource(R.string.sk_backup_restored_rows, label, count)
                        },
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(stringResource(R.string.sk_backup_import_restart_note), color = SkUi.color(SkRole.TEXT_NOTE), fontSize = noteSp())
            }
        }

        is EximInfo.Failure -> SkDialog(
            onDismiss = { info = null },
            title = stringResource(R.string.sk_backup_panel_title),
            warns = true,
            buttons = { SkPill(stringResource(R.string.sk_ok), main = true) { info = null } },
        ) { Text(current.message) }

        null -> Unit
    }
}

/** A category of the panel: a selection mark and its name. */
@Composable
private fun CheckRow(label: String, checked: Boolean, bold: Boolean = false, level: Int, onChecked: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable { onChecked(!checked) }.padding(start = (level * 24).dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(checked = checked, onCheckedChange = onChecked)
        Text(label, color = SkUi.color(SkRole.DIALOG_TEXT), fontSize = labelSp(), fontWeight = if (bold) FontWeight.Bold else null)
    }
}

/** Relaunch the launcher activity as a fresh task, then end this process. */
private fun restartApp(context: Context) {
    val launch = context.packageManager.getLaunchIntentForPackage(context.packageName) ?: return
    context.startActivity(Intent.makeRestartActivityTask(launch.component))
    Runtime.getRuntime().exit(0)
}
