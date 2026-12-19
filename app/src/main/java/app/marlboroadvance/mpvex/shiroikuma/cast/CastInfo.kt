package app.marlboroadvance.mpvex.shiroikuma.cast

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.Audiotrack
import androidx.compose.material.icons.rounded.CastConnected
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.marlboroadvance.mpvex.R
import app.marlboroadvance.mpvex.shiroikuma.sk.SkDivider
import app.marlboroadvance.mpvex.shiroikuma.sk.skChannels
import app.marlboroadvance.mpvex.shiroikuma.sk.skLangTag
import app.marlboroadvance.mpvex.shiroikuma.trackName
import app.marlboroadvance.mpvex.shiroikuma.sk.SkRole
import app.marlboroadvance.mpvex.shiroikuma.sk.SkTag
import app.marlboroadvance.mpvex.shiroikuma.sk.SkUi
import app.marlboroadvance.mpvex.ui.player.PlayerViewModel
import app.marlboroadvance.mpvex.ui.player.Sheets
import app.marlboroadvance.mpvex.ui.player.TrackNode

// 白い熊 Cast: what the phone shows in place of the video while a cast runs (白い熊, 2026-12-19:
// no picture and no subtitles on the phone, only the interface; "some nice color info of what's
// playing"). Two layers: the black cover goes under the controls, the info over their empty middle.

/** Black over the phone's own picture and subtitles while a cast runs. Takes no touches. */
@Composable
fun CastCover() {
    if (!CastSession.active) return
    Box(Modifier.fillMaxSize().background(SkUi.color(SkRole.GROUND)))
}

private fun clock(sec: Double): String {
    val s = sec.toLong().coerceAtLeast(0)
    return if (s >= 3600) "%d:%02d:%02d".format(s / 3600, s / 60 % 60, s % 60) else "%d:%02d".format(s / 60, s % 60)
}

private val TAG = 16.sp   // the tags of the info, larger than in a sheet's row

/** A track as the track sheets show it: the language tag in its colour, the name, the technical tags. */
@Composable
private fun RowScope.TrackValue(track: TrackNode, size: TextUnit, audio: Boolean) {
    skLangTag(track.lang)?.let { (short, color) -> SkTag(short, color, fontSize = TAG); Spacer(Modifier.width(8.dp)) }
    Text(trackName(track).ifEmpty { "#${track.id}" }, color = SkUi.color(SkRole.PANEL_TEXT), fontSize = size, lineHeight = size * 1.15f, fontWeight = FontWeight.Bold,
        maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
    Spacer(Modifier.width(8.dp))
    track.codec?.takeIf { it.isNotBlank() }?.let { SkTag(it.uppercase(), SkUi.color(SkRole.PANEL_TAG_CODEC), fontSize = TAG); Spacer(Modifier.width(6.dp)) }
    if (audio) skChannels(track.demuxChannelCount ?: track.audioChannels)?.let { SkTag(it, SkUi.color(SkRole.PANEL_TAG_CHANNELS), fontSize = TAG) }
}

@Composable
private fun RowScope.PlainValue(text: String, size: TextUnit) {
    Text(text, color = SkUi.color(SkRole.PANEL_TEXT), fontSize = size, lineHeight = size * 1.15f, fontWeight = FontWeight.Bold, maxLines = 1,
        overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
}

/** The TV's place in large digits, and a card saying what it plays; the card's rows open their sheets. */
@Composable
fun CastInfo(viewModel: PlayerViewModel) {
    val device = CastSession.device ?: return
    val audio by viewModel.audioTracks.collectAsState()
    val subtitles by viewModel.subtitleTracks.collectAsState()
    val sheet by viewModel.sheetShown.collectAsState()
    if (sheet != Sheets.None) return
    val open: (Sheets) -> Unit = { viewModel.sheetShown.value = it }

    val time: @Composable () -> Unit = {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(clock(CastSession.position), color = SkUi.color(SkRole.PANEL_TEXT), fontSize = 64.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            Text(
                stringResource(R.string.sk_cast_info_of, clock(CastSession.duration), device.name),
                color = SkUi.color(SkRole.TEXT_NOTE), fontSize = 20.sp, textAlign = TextAlign.Center, maxLines = 2,
            )
        }
    }
    // compact: one line per row, for a screen that is short between the play button and the seek bar.
    // The card never grows over the controls: where even that is too tall, it scrolls in its place.
    val card: @Composable (Boolean) -> Unit = { compact ->
        val shape = RoundedCornerShape(22.dp)
        Column(
            Modifier.widthIn(max = 520.dp).fillMaxWidth().clip(shape).background(SkUi.color(SkRole.PANEL_GROUND))
                .border(1.25.dp, SkUi.color(SkRole.PANEL_FRAME), shape).verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = if (compact) 4.dp else 6.dp),
        ) {
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable(role = Role.Button) { open(Sheets.Cast) }.padding(vertical = 1.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.CastConnected, null, tint = SkUi.color(SkRole.ICON_CALL), modifier = Modifier.size(if (compact) 28.dp else 34.dp))
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    if (!compact) Text(stringResource(R.string.sk_cast_info_to), color = SkUi.color(SkRole.TEXT_NOTE), fontSize = 17.sp, lineHeight = 19.sp)
                    Text(device.name, color = SkUi.color(SkRole.PANEL_TEXT), fontSize = if (compact) 24.sp else 26.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                SkTag(stringResource(if (device.kind == CastKind.DLNA) R.string.sk_cast_tag_own else R.string.sk_cast_tag_chromecast), SkUi.color(SkRole.PANEL_TAG_CODEC), fontSize = TAG)
            }
            SkDivider(Modifier.padding(vertical = if (compact) 2.dp else 3.dp), SkRole.PANEL_CARD_FRAME)
            val size = if (compact) 22.sp else 24.sp
            val playing = audio.firstOrNull { it.isSelected }
            val shown = subtitles.firstOrNull { it.isSelected }
            val state = stringResource(
                when (CastSession.phase) {
                    CastSession.Phase.CONNECTING -> R.string.sk_cast_phase_connecting
                    CastSession.Phase.SUBTITLES -> R.string.sk_cast_phase_subtitles
                    CastSession.Phase.LOADING -> R.string.sk_cast_phase_loading
                    CastSession.Phase.PAUSED -> R.string.sk_cast_phase_paused
                    else -> R.string.sk_cast_phase_playing
                },
            )
            val asFile = stringResource(R.string.sk_cast_info_as_file)
            val none = stringResource(R.string.sk_cast_info_none)
            val look = stringResource(if (device.kind == CastKind.DLNA) R.string.sk_cast_info_look_tv else R.string.sk_cast_info_look_app)
            InfoRow(compact, Icons.Rounded.PlayCircle, SkUi.color(SkRole.ICON_CALL), stringResource(R.string.sk_cast_info_state), { open(Sheets.Cast) }) { PlainValue(state, size) }
            InfoRow(compact, Icons.Rounded.Audiotrack, SkUi.color(SkRole.ICON_MESSAGE), stringResource(R.string.sk_cast_info_audio), { open(Sheets.AudioTracks) }) {
                if (playing != null) TrackValue(playing, size, audio = true) else PlainValue(asFile, size)
            }
            InfoRow(compact, Icons.Rounded.Subtitles, SkUi.color(SkRole.ICON_CONTACT), stringResource(R.string.sk_cast_info_subtitles), { open(Sheets.SubtitleTracks) }) {
                if (shown != null) TrackValue(shown, size, audio = false) else PlainValue(none, size)
            }
            InfoRow(compact, Icons.Outlined.Info, SkUi.color(SkRole.ICON_SHARE), stringResource(R.string.sk_cast_info_look), null) { PlainValue(look, size) }
        }
    }

    // The play button stands in the middle of the screen in both orientations, the buttons at the
    // top and the seek bar with its buttons at the bottom: the info keeps clear of all three.
    BoxWithConstraints(Modifier.fillMaxSize()) {
        if (maxHeight > maxWidth) {
            // Upright: the time above the play button, the card below it.
            val room = maxHeight / 2 - CLEAR_MIDDLE - CLEAR_BOTTOM
            Column(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
                Box(Modifier.weight(1f).fillMaxWidth().padding(bottom = CLEAR_MIDDLE), contentAlignment = Alignment.BottomCenter) { time() }
                Box(Modifier.weight(1f).fillMaxWidth().padding(top = CLEAR_MIDDLE, bottom = CLEAR_BOTTOM), contentAlignment = Alignment.TopCenter) { card(room < CARD_FULL) }
            }
        } else {
            // On its side: the time at the left of the play button, the card at its right.
            val room = maxHeight - CLEAR_TOP - CLEAR_BOTTOM
            Row(Modifier.fillMaxSize().padding(start = 24.dp, end = 24.dp, top = CLEAR_TOP, bottom = CLEAR_BOTTOM), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { time() }
                Spacer(Modifier.width(CLEAR_MIDDLE * 2))
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { card(room < CARD_FULL) }
            }
        }
    }
}

private val CLEAR_TOP = 64.dp       // the row of buttons at the top
private val CLEAR_MIDDLE = 64.dp    // half the play button, and a gap
private val CLEAR_BOTTOM = 140.dp   // the seek bar and the row of buttons under it
private val CARD_FULL = 300.dp      // what the card needs with two lines per row

@Composable
private fun InfoRow(compact: Boolean, icon: ImageVector, tint: Color, label: String, onClick: (() -> Unit)?, value: @Composable RowScope.() -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
            .padding(vertical = if (compact) 0.dp else 1.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(if (compact) 26.dp else 32.dp))
        Spacer(Modifier.width(12.dp))
        if (compact) {
            Text(label, color = SkUi.color(SkRole.TEXT_NOTE), fontSize = 17.sp, lineHeight = 26.sp, maxLines = 1)
            Spacer(Modifier.width(10.dp))
            Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, content = value)
        } else {
            Column(Modifier.weight(1f)) {
                Text(label, color = SkUi.color(SkRole.TEXT_NOTE), fontSize = 17.sp, lineHeight = 19.sp)
                Row(verticalAlignment = Alignment.CenterVertically, content = value)
            }
        }
        if (onClick != null) Text("›", color = SkUi.color(SkRole.PANEL_TEXT), fontSize = 26.sp, lineHeight = 26.sp)
    }
}
