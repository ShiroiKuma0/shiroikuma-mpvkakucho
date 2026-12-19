package app.marlboroadvance.mpvex.shiroikuma

import android.content.Context
import android.graphics.Typeface
import android.system.Os
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.FontDownload
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.marlboroadvance.mpvex.R
import app.marlboroadvance.mpvex.shiroikuma.sk.SkDialog
import app.marlboroadvance.mpvex.shiroikuma.sk.SkDivider
import app.marlboroadvance.mpvex.shiroikuma.sk.SkFonts
import app.marlboroadvance.mpvex.shiroikuma.sk.SkPill
import app.marlboroadvance.mpvex.shiroikuma.sk.SkRole
import app.marlboroadvance.mpvex.shiroikuma.sk.SkUi
import app.marlboroadvance.mpvex.shiroikuma.sk.skPillFrame
import app.marlboroadvance.mpvex.shiroikuma.sk.skPillShape
import app.marlboroadvance.mpvex.shiroikuma.sk.SkToast
import app.marlboroadvance.mpvex.shiroikuma.sk.m3.RadioButton
import com.yubyf.truetypeparser.TTFFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/**
 * The fonts a subtitle can be set in. mpv's `sub-font` takes a font's FAMILY NAME, and libass looks
 * for it among the files of `sub-fonts-dir` — the app's "fonts" directory, which is also where the
 * 白い熊 mpv拡張 UI page keeps the fonts imported there, so one import serves both pages.
 *
 * The standard forms are the phone's own fonts. They are linked into that directory under a hidden
 * name (a leading "."), so that they cost no space, stay out of the UI page's list of imported
 * fonts and are never carried in a backup.
 */
object SubtitleFonts {
    /** A standard form: the system files that can stand for it, first found wins, each with its family name. */
    enum class Form(val id: String, @StringRes val label: Int, val candidates: List<Pair<String, String>>) {
        SANS("sans", R.string.sk_subfont_sans, listOf(
            "Roboto-Regular.ttf" to "Roboto", "RobotoStatic-Regular.ttf" to "Roboto",
            "NotoSans-Regular.ttf" to "Noto Sans", "DroidSans.ttf" to "Droid Sans",
        )),
        SERIF("serif", R.string.sk_subfont_serif, listOf(
            "NotoSerif-Regular.ttf" to "Noto Serif", "DroidSerif-Regular.ttf" to "Droid Serif",
        )),
        MONO("mono", R.string.sk_subfont_mono, listOf(
            "DroidSansMono.ttf" to "Droid Sans Mono", "RobotoMono-Regular.ttf" to "Roboto Mono", "CutiveMono.ttf" to "Cutive Mono",
        )),
        HAND("hand", R.string.sk_subfont_hand, listOf(
            "DancingScript-Regular.ttf" to "Dancing Script", "ComingSoon.ttf" to "Coming Soon",
        )),
        GOTHIC("gothic", R.string.sk_subfont_gothic, listOf(
            "NotoSansCJK-Regular.ttc" to "Noto Sans CJK JP", "NotoSansJP-Regular.otf" to "Noto Sans JP",
        )),
        MINCHO("mincho", R.string.sk_subfont_mincho, listOf(
            "NotoSerifCJK-Regular.ttc" to "Noto Serif CJK JP", "NotoSerifJP-Regular.otf" to "Noto Serif JP",
        )),
    }

    private val systemDir = File("/system/fonts")

    /** The system file and family name standing for [form] on this phone, or null when it has none. */
    fun resolve(form: Form): Pair<File, String>? =
        form.candidates.firstNotNullOfOrNull { (name, family) -> File(systemDir, name).takeIf { it.canRead() }?.let { it to family } }

    /** Makes [form] reachable for libass and returns the family name to set, or null when the phone lacks it. */
    fun link(context: Context, form: Form): String? {
        val (source, family) = resolve(form) ?: return null
        val link = File(SkFonts.dir(context), ".sk-form-${form.id}.${source.extension}")
        if (!link.exists()) {
            runCatching { Os.symlink(source.path, link.path) }.onFailure { runCatching { source.copyTo(link, overwrite = true) } }
        }
        return family
    }

    /** The family name inside an imported font file, or the file's own name when it cannot be read. */
    fun family(context: Context, fileName: String): String =
        runCatching { File(SkFonts.dir(context), fileName).inputStream().use { TTFFile.open(it).families.values.first() } }.getOrNull()
            ?: fileName.substringBeforeLast('.')

    /** The name a set family is shown by: its form's name when it is one of the forms. */
    fun formOf(family: String): Form? = Form.entries.firstOrNull { f -> f.candidates.any { it.second == family } }

    fun typeface(file: File): Typeface? = runCatching { Typeface.createFromFile(file) }.getOrNull()
}

/**
 * The font row of the subtitle panel: the font in use, in its own face, and › to choose another.
 * [onChoose] receives the family name to set ("" for mpv's default).
 */
@Composable
fun SubtitleFontRow(current: String, onChoose: (String) -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var open by remember { mutableStateOf(false) }
    val form = SubtitleFonts.formOf(current)
    val label = when {
        current.isEmpty() -> stringResource(R.string.sk_subfont_default)
        form != null -> stringResource(form.label)
        else -> current
    }
    // One tight pill line: coloured icon, "Font", the chosen font in bold at the right, and the › of a row that opens something.
    val shape = skPillShape()
    Row(
        modifier.fillMaxWidth().padding(vertical = 3.dp).clip(shape)
            .skPillFrame(false, SkUi.color(SkRole.PILL_FRAME), shape)
            .clickable { open = true }.padding(horizontal = 12.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(Icons.Rounded.FontDownload, null, tint = SkUi.color(SkRole.ICON_BLOCK), modifier = Modifier.size(20.dp))
        Text(stringResource(R.string.player_sheets_sub_typography_font), fontSize = 14.sp, color = SkUi.color(SkRole.PANEL_TEXT), maxLines = 1)
        Text(
            label, maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 14.sp, fontWeight = FontWeight.Bold,
            color = SkUi.color(SkRole.PANEL_TEXT), textAlign = TextAlign.End, modifier = Modifier.weight(1f),
        )
        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = SkUi.color(SkRole.PILL_TEXT), modifier = Modifier.size(20.dp))
    }
    if (open) SubtitleFontDialog(current, onDismiss = { open = false }) { family -> onChoose(family); open = false }
}

/** The chooser: mpv's default, the standard forms the phone has, the imported fonts, and "Import a font…". */
@Composable
private fun SubtitleFontDialog(current: String, onDismiss: () -> Unit, onChoose: (String) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var refresh by remember { mutableIntStateOf(0) }
    val forms by produceState<List<Triple<SubtitleFonts.Form, Pair<File, String>?, Typeface?>>>(emptyList()) {
        value = withContext(Dispatchers.IO) {
            SubtitleFonts.Form.entries.map { f -> val r = SubtitleFonts.resolve(f); Triple(f, r, r?.let { SubtitleFonts.typeface(it.first) }) }
        }
    }
    val imported by produceState<List<Triple<String, String, Typeface?>>>(emptyList(), refresh) {
        value = withContext(Dispatchers.IO) {
            SkFonts.imported(context).map { name ->
                Triple(name, SubtitleFonts.family(context, name), SubtitleFonts.typeface(File(SkFonts.dir(context), name)))
            }
        }
    }
    val failed = stringResource(R.string.sk_subfont_import_failed)
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val name = withContext(Dispatchers.IO) { SkFonts.import(context, uri) }
            if (name == null) {
                SkToast.show(failed)
            } else {
                SkUi.fontsChanged()
                refresh++
                onChoose(withContext(Dispatchers.IO) { SubtitleFonts.family(context, name) })
            }
        }
    }

    SkDialog(
        onDismiss = onDismiss,
        title = stringResource(R.string.sk_subfont_title),
        icon = Icons.Rounded.FontDownload,
        iconTint = SkUi.color(SkRole.ICON_VIEW),
        buttons = {
            SkPill(stringResource(R.string.sk_cancel), onClick = onDismiss)
            SkPill(stringResource(R.string.sk_subfont_import), main = true, opens = true) {
                picker.launch(arrayOf("font/ttf", "font/otf", "font/collection", "application/x-font-ttf", "application/x-font-otf", "application/octet-stream", "*/*"))
            }
        },
    ) {
        FontLine(stringResource(R.string.sk_subfont_default), null, null, selected = current.isEmpty()) { onChoose("") }
        Heading(stringResource(R.string.sk_subfont_forms))
        forms.forEach { (form, found, face) ->
            if (found == null) {
                FontLine(stringResource(form.label), stringResource(R.string.sk_subfont_missing), null, selected = false, enabled = false) {}
            } else {
                FontLine(stringResource(form.label), found.second, face, selected = current == found.second) {
                    scope.launch { withContext(Dispatchers.IO) { SubtitleFonts.link(context, form) }?.let(onChoose) }
                }
            }
        }
        Heading(stringResource(R.string.sk_subfont_imported))
        if (imported.isEmpty()) {
            Text(stringResource(R.string.sk_subfont_none_imported), color = SkUi.color(SkRole.TEXT_NOTE), fontSize = 13.sp)
        }
        imported.forEach { (file, family, face) ->
            FontLine(family, file, face, selected = current == family) { onChoose(family) }
        }
    }
}

@Composable
private fun Heading(text: String) {
    SkDivider(Modifier.padding(top = 8.dp, bottom = 4.dp))
    Text(text, color = SkUi.color(SkRole.DIALOG_TITLE), fontWeight = FontWeight.Bold, fontSize = 14.sp)
    Spacer(Modifier.height(2.dp))
}

/** One choice: a selection mark, the name in the font's own face, and a dim note under it. */
@Composable
private fun FontLine(name: String, note: String?, face: Typeface?, selected: Boolean, enabled: Boolean = true, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).clickable(enabled = enabled, onClick = onClick).padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = if (enabled) onClick else null, enabled = enabled)
        Column(Modifier.weight(1f)) {
            Text(
                name + if (face != null) "  " + stringResource(R.string.sk_subfont_sample) else "",
                fontFamily = face?.let { FontFamily(it) }, fontSize = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis,
                color = SkUi.color(if (enabled) SkRole.DIALOG_TEXT else SkRole.TEXT_NOTE),
            )
            if (note != null) Text(note, color = SkUi.color(SkRole.TEXT_NOTE), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
