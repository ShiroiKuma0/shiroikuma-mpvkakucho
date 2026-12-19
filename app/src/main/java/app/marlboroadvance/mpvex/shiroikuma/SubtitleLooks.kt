package app.marlboroadvance.mpvex.shiroikuma

import android.graphics.Typeface
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import app.marlboroadvance.mpvex.R
import app.marlboroadvance.mpvex.preferences.SubtitleJustification
import app.marlboroadvance.mpvex.preferences.SubtitleLook
import app.marlboroadvance.mpvex.preferences.SubtitlesPreferences
import app.marlboroadvance.mpvex.shiroikuma.sk.SkChoiceChip
import app.marlboroadvance.mpvex.shiroikuma.sk.SkFonts
import app.marlboroadvance.mpvex.shiroikuma.sk.SkRole
import app.marlboroadvance.mpvex.shiroikuma.sk.SkSwitchRow
import app.marlboroadvance.mpvex.shiroikuma.sk.SkTag
import app.marlboroadvance.mpvex.shiroikuma.sk.SkUi
import app.marlboroadvance.mpvex.shiroikuma.sk.skLangTag
import app.marlboroadvance.mpvex.ui.player.controls.components.panels.SubtitlesBorderStyle
import app.marlboroadvance.mpvex.ui.player.controls.components.panels.toColorHexString
import `is`.xyz.mpv.MPVLib
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.koin.compose.koinInject
import java.util.Locale

// The look of the subtitles per language. SubtitlesPreferences keeps one look for all languages
// and one more for each language that asked for its own; these are the things built on it —
// sending the look in use to mpv, the head of the subtitle settings panel that says which look
// is being edited, and the layer that draws a second look.
//
// mpv draws the primary and the secondary subtitles in one style. So when the two tracks on
// screen have different looks, mpv draws the one being edited — its values are the ones mpv
// holds, and the panel's cards change them live — and the app draws the other one itself, from
// its text.

/** Sends the look now in use to mpv, and hides in mpv the track the app draws itself. */
fun applySubtitleLook(preferences: SubtitlesPreferences) {
    MPVLib.setPropertyString("sub-font", preferences.font.get())
    MPVLib.setPropertyString("secondary-sub-font", preferences.font.get())
    MPVLib.setPropertyInt("sub-font-size", preferences.fontSize.get())
    MPVLib.setPropertyBoolean("sub-bold", preferences.bold.get())
    MPVLib.setPropertyBoolean("sub-italic", preferences.italic.get())
    MPVLib.setPropertyString("sub-justify", preferences.justification.get().value)
    MPVLib.setPropertyString("sub-border-style", preferences.borderStyle.get().value)
    MPVLib.setPropertyInt("sub-outline-size", preferences.borderSize.get())
    MPVLib.setPropertyInt("sub-shadow-offset", preferences.shadowOffset.get())
    MPVLib.setPropertyString("sub-color", preferences.textColor.get().toColorHexString())
    MPVLib.setPropertyString("sub-border-color", preferences.borderColor.get().toColorHexString())
    MPVLib.setPropertyString("sub-back-color", preferences.backgroundColor.get().toColorHexString())
    MPVLib.setPropertyFloat("sub-scale", preferences.subScale.get())
    MPVLib.setPropertyInt("sub-pos", preferences.subPos.get())
    val overlay = preferences.overlay.value
    MPVLib.setPropertyBoolean("sub-visibility", overlay == null || overlay.secondary)
    MPVLib.setPropertyBoolean("secondary-sub-visibility", overlay == null || !overlay.secondary)
}

/**
 * The head of the subtitle settings panel and its cards. With two tracks on screen, two chips
 * choose whose look the panel edits. A switch gives the language of that track a look of its
 * own; while it is on, every card below edits that look, and the common look stays as it was.
 * [cards] is built anew whenever the look changes, so each card shows the values it now edits.
 */
@Composable
fun SubtitleLookScope(cards: @Composable () -> Unit) {
    val preferences = koinInject<SubtitlesPreferences>()
    val scope by preferences.scope.collectAsState()
    val language by preferences.language.collectAsState()
    val hasSecondary by preferences.hasSecondary.collectAsState()
    val second by preferences.editsSecondary.collectAsState()
    val primary by preferences.primaryLanguage.collectAsState()
    val secondary by preferences.secondaryLanguage.collectAsState()
    // The panel always opens on the primary track, and leaves mpv with the primary look.
    DisposableEffect(Unit) {
        onDispose { if (preferences.editSecondary(false)) runCatching { applySubtitleLook(preferences) } }
    }
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        if (hasSecondary) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(start = 4.dp)) {
                TrackChip(stringResource(R.string.sk_trk_primary), primary, !second) {
                    if (preferences.editSecondary(false)) runCatching { applySubtitleLook(preferences) }
                }
                TrackChip(stringResource(R.string.sk_trk_secondary), secondary, second) {
                    if (preferences.editSecondary(true)) runCatching { applySubtitleLook(preferences) }
                }
            }
        }
        language?.let { lang ->
            val own = scope == lang
            SkSwitchRow(on = own, onToggle = {
                preferences.setOwnLook(lang, !own)
                runCatching { applySubtitleLook(preferences) }
            }) { SubtitleLookLabel(lang, own) }
        }
        key(scope, second) { cards() }
    }
}

@Composable
private fun TrackChip(role: String, language: String?, chosen: Boolean, onClick: () -> Unit) {
    val tag = skLangTag(language)
    SkChoiceChip(
        label = if (tag != null) "$role · ${tag.first}" else role, chosen = chosen,
        tint = tag?.second ?: SkUi.color(SkRole.ICON_VIEW), onClick = onClick,
    )
}

@Composable
private fun RowScope.SubtitleLookLabel(language: String, own: Boolean) {
    skLangTag(language)?.let { (short, color) -> SkTag(short, color) }
    val locale = LocalConfiguration.current.locales[0]
    val name = runCatching { Locale.forLanguageTag(language).getDisplayLanguage(locale) }.getOrNull()
        ?.takeIf { it.isNotBlank() } ?: language
    Column(Modifier.weight(1f)) {
        Text(
            stringResource(R.string.sk_sublook_own, name), color = SkUi.color(SkRole.PANEL_TEXT), fontSize = 15.sp,
            fontWeight = if (own) FontWeight.Bold else FontWeight.Normal, maxLines = 1, overflow = TextOverflow.Ellipsis,
        )
        Text(
            if (own) stringResource(R.string.sk_sublook_own_on, name) else stringResource(R.string.sk_sublook_own_off),
            color = SkUi.color(SkRole.TEXT_NOTE), fontSize = 12.sp,
        )
    }
}

/** The font file behind a family name set as `sub-font`: one of the standard forms, or an imported font. */
private fun subtitleTypeface(context: android.content.Context, family: String): Typeface? {
    if (family.isBlank()) return null
    SubtitleFonts.formOf(family)?.let { form -> SubtitleFonts.resolve(form)?.first?.let { return SubtitleFonts.typeface(it) } }
    val file = SkFonts.dir(context).listFiles()
        ?.firstOrNull { !it.name.startsWith(".") && SubtitleFonts.family(context, it.name) == family } ?: return null
    return SubtitleFonts.typeface(file)
}

/**
 * The subtitle track the app draws itself, over the video and under the controls: the text mpv
 * gives for it, in the look of its language. mpv measures a look on a screen 720 units high, and
 * so does this. A secondary track stands at the top, as mpv puts it; a primary one at the bottom,
 * raised as its look's position says.
 */
@Composable
fun SubtitleOverlayLayer(modifier: Modifier = Modifier) {
    val preferences = koinInject<SubtitlesPreferences>()
    val overlay by preferences.overlay.collectAsState()
    val drawn = overlay ?: return
    val look by remember(drawn.scope) { preferences.lookChanges(drawn.scope) }.collectAsState(preferences.lookOf(drawn.scope))
    val text by produceState("", drawn.secondary) {
        val property = if (drawn.secondary) "secondary-sub-text" else "sub-text"
        while (true) {
            value = runCatching { MPVLib.getPropertyString(property) }.getOrNull().orEmpty().trim()
            delay(40)
        }
    }
    val context = LocalContext.current
    val face by produceState<Typeface?>(null, look.font) {
        value = withContext(Dispatchers.IO) { subtitleTypeface(context, look.font) }
    }
    if (text.isEmpty()) return
    BoxWithConstraints(modifier.fillMaxSize()) {
        val unit = constraints.maxHeight / 720f
        val density = LocalDensity.current
        val margin = with(density) { (22 * unit).toDp() }
        val raise = if (drawn.secondary) 0.dp else with(density) { (constraints.maxHeight * (100 - look.subPos).coerceIn(0, 100) / 100f).toDp() }
        Box(
            Modifier
                .align(if (drawn.secondary) Alignment.TopCenter else Alignment.BottomCenter)
                .padding(horizontal = margin, vertical = margin)
                .offset(y = -raise),
        ) { SubtitleText(text, look, face, unit) }
    }
}

/** One subtitle in [look]: the outline and shadow under the letters, on the look's background. */
@Composable
private fun SubtitleText(text: String, look: SubtitleLook, face: Typeface?, unit: Float) {
    val density = LocalDensity.current
    val scale = unit * look.subScale
    val border = Color(look.borderColor)
    val boxed = look.borderStyle == SubtitlesBorderStyle.OpaqueBox
    val base = TextStyle(
        fontSize = with(density) { (look.fontSize * scale).toSp() },
        fontFamily = face?.let { FontFamily(it) },
        fontWeight = if (look.bold) FontWeight.Bold else FontWeight.Normal,
        fontStyle = if (look.italic) FontStyle.Italic else FontStyle.Normal,
        textAlign = when (look.justification) {
            SubtitleJustification.Left -> TextAlign.Left
            SubtitleJustification.Right -> TextAlign.Right
            else -> TextAlign.Center
        },
    )
    val ground = when {
        boxed -> border
        Color(look.backgroundColor).alpha > 0f -> Color(look.backgroundColor)
        else -> Color.Transparent
    }
    val pad = with(density) { (if (ground.alpha > 0f) look.borderSize.coerceAtLeast(2) * scale else 0f).toDp() }
    Box(Modifier.background(ground).padding(horizontal = pad, vertical = pad / 2)) {
        if (!boxed && (look.borderSize > 0 || look.shadowOffset > 0)) {
            val shadow = look.shadowOffset * scale
            Text(
                text,
                style = base.copy(
                    color = border,
                    drawStyle = Stroke(width = look.borderSize * scale * 2f, join = StrokeJoin.Round),
                    shadow = if (shadow > 0f) Shadow(Color.Black, Offset(shadow, shadow), 0.01f) else null,
                ),
            )
        }
        Text(text, style = base.copy(color = Color(look.textColor)))
    }
}
