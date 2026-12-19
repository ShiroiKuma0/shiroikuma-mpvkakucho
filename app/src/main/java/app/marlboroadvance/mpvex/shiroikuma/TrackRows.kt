package app.marlboroadvance.mpvex.shiroikuma

import android.net.Uri
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.marlboroadvance.mpvex.shiroikuma.sk.SkRole
import app.marlboroadvance.mpvex.shiroikuma.sk.SkTag
import app.marlboroadvance.mpvex.shiroikuma.sk.SkUi
import app.marlboroadvance.mpvex.shiroikuma.sk.skChannels
import app.marlboroadvance.mpvex.shiroikuma.sk.skLangTag
import app.marlboroadvance.mpvex.ui.player.TrackNode
import java.util.Locale

// How a track reads in the house track sheets: a language tag in its colour, the number, and a
// name — the track's own title, else its language in the app's language, else the file name.

/** The language of [lang] in the app's own language ("jpn" → "日本語"), or null. */
@Composable
fun trackLanguageName(lang: String?): String? {
    val code = lang?.trim()?.takeIf { it.isNotEmpty() && it != "und" } ?: return null
    val locale = LocalConfiguration.current.locales[0]
    val name = runCatching { Locale.forLanguageTag(code).getDisplayLanguage(locale) }.getOrNull()
    return name?.takeIf { it.isNotBlank() && !it.equals(code, ignoreCase = true) }
}

/** The name of a track without its number: title (with its language before it), else language, else file name. */
@Composable
fun trackName(track: TrackNode): String {
    if (track.external == true && track.externalFilename != null) return Uri.decode(track.externalFilename).substringAfterLast('/')
    val language = trackLanguageName(track.lang)
    val title = track.title?.takeIf { it.isNotBlank() }
    return when {
        title != null && language != null && !title.contains(language) -> "$language — $title"
        title != null -> title
        language != null -> language
        else -> track.lang ?: ""
    }
}

/** The leading part of a track row: language tag, "#n", the name. */
@Composable
fun RowScope.TrackLabel(track: TrackNode, on: Boolean) {
    skLangTag(track.lang)?.let { (short, color) -> SkTag(short, color); Spacer(Modifier.width(8.dp)) }
    Text("#${track.id}", color = SkUi.color(if (on) SkRole.PANEL_TEXT else SkRole.TEXT_NOTE), fontSize = 14.sp,
        fontWeight = if (on) FontWeight.Bold else FontWeight.Normal)
    Spacer(Modifier.width(8.dp))
    Text(trackName(track), color = SkUi.color(SkRole.PANEL_TEXT), fontSize = 15.sp, fontWeight = if (on) FontWeight.Bold else FontWeight.Normal,
        maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
}

/** The tags at the right of an audio track: codec and channel layout. */
@Composable
fun AudioTrackTags(track: TrackNode) {
    track.codec?.takeIf { it.isNotBlank() }?.let { SkTag(it.uppercase(), SkUi.color(SkRole.PANEL_TAG_CODEC)) }
    skChannels(track.demuxChannelCount ?: track.audioChannels)?.let { SkTag(it, SkUi.color(SkRole.PANEL_TAG_CHANNELS)) }
}
