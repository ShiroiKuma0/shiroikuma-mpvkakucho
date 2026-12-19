package app.marlboroadvance.mpvex.shiroikuma.cast

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.Cast
import androidx.compose.material.icons.rounded.CastConnected
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.StopCircle
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.marlboroadvance.mpvex.R
import app.marlboroadvance.mpvex.presentation.components.PlayerSheet
import app.marlboroadvance.mpvex.shiroikuma.sk.SkActionPill
import app.marlboroadvance.mpvex.shiroikuma.sk.SkChoicePill
import app.marlboroadvance.mpvex.shiroikuma.sk.SkDivider
import app.marlboroadvance.mpvex.shiroikuma.sk.SkPanelHeading
import app.marlboroadvance.mpvex.shiroikuma.sk.SkRole
import app.marlboroadvance.mpvex.shiroikuma.sk.SkSwitchRow
import app.marlboroadvance.mpvex.shiroikuma.sk.SkTag
import app.marlboroadvance.mpvex.shiroikuma.sk.SkUi
import app.marlboroadvance.mpvex.shiroikuma.sk.m3.Slider

/**
 * 白い熊 Cast: the Cast menu of the player. Not casting, it lists the TVs found — those reached
 * through their own player first, the Chromecast ones under a divider, each group with a note
 * behind its "i". Casting, it is the TV's remote: stop, volume, mute, and the way to another TV.
 */
@Composable
fun CastSheet(onDismissRequest: () -> Unit) {
    val device = CastSession.device
    var choosing by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { CastSession.search() }

    PlayerSheet(onDismissRequest) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 12.dp).padding(bottom = 10.dp)) {
            SkPanelHeading(
                stringResource(R.string.sk_cast_title), if (device != null) Icons.Rounded.CastConnected else Icons.Rounded.Cast, SkUi.color(SkRole.ICON_CALL),
                trailing = {
                    if (device == null || choosing) SkActionPill(
                        stringResource(if (CastSession.searching) R.string.sk_cast_searching else R.string.sk_cast_search_again),
                        Icons.Rounded.Refresh, SkUi.color(SkRole.ICON_CALL), onClick = { CastSession.search() },
                    )
                },
            )
            CastSession.problem?.let { CastProblem(it) }
            if (device != null) Remote(device, choosing) { choosing = !choosing }
            if (device == null || choosing) Devices { CastSession.start(it); choosing = false }
        }
    }
}

/** What went wrong: the words in the panel's text colour, the warning in the frame and the sign — red letters on black read badly. */
@Composable
private fun CastProblem(text: String) {
    val shape = RoundedCornerShape(14.dp)
    Row(
        Modifier.fillMaxWidth().padding(vertical = 6.dp).border(1.5.dp, SkUi.color(SkRole.WARNING), shape).padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Icon(Icons.Rounded.WarningAmber, null, tint = SkUi.color(SkRole.WARNING), modifier = Modifier.size(24.dp))
        Spacer(Modifier.width(10.dp))
        Text(text, color = SkUi.color(SkRole.PANEL_TEXT), fontSize = 16.sp)
    }
}

@Composable
private fun Remote(device: CastDevice, choosing: Boolean, onChoose: () -> Unit) {
    val phase = CastSession.phase
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 2.dp, bottom = 6.dp)) {
        Column(Modifier.weight(1f)) {
            Text(stringResource(R.string.sk_cast_casting_to, device.name), color = SkUi.color(SkRole.PANEL_TEXT), fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Text(
                stringResource(
                    when (phase) {
                        CastSession.Phase.CONNECTING -> R.string.sk_cast_phase_connecting
                        CastSession.Phase.SUBTITLES -> R.string.sk_cast_phase_subtitles
                        CastSession.Phase.LOADING -> R.string.sk_cast_phase_loading
                        CastSession.Phase.PAUSED -> R.string.sk_cast_phase_paused
                        else -> R.string.sk_cast_phase_playing
                    },
                ),
                color = SkUi.color(SkRole.TEXT_NOTE), fontSize = 15.sp,
            )
        }
        SkTag(stringResource(if (device.kind == CastKind.DLNA) R.string.sk_cast_tag_own else R.string.sk_cast_tag_chromecast), SkUi.color(SkRole.PANEL_TAG_CODEC))
    }
    SkActionPill(stringResource(R.string.sk_cast_stop), Icons.Rounded.StopCircle, SkUi.color(SkRole.ICON_DELETE), destructive = true, main = true, onClick = { CastSession.stop() })
    val volume = CastSession.volume
    if (volume >= 0) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 8.dp)) {
            Icon(Icons.AutoMirrored.Rounded.VolumeUp, null, tint = SkUi.color(SkRole.ICON_VIEW), modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.sk_cast_volume), color = SkUi.color(SkRole.PANEL_TEXT), fontSize = 15.sp)
            Slider(value = volume.toFloat(), onValueChange = { CastSession.volume(Math.round(it)) }, valueRange = 0f..100f, modifier = Modifier.weight(1f).padding(horizontal = 8.dp).height(34.dp))
            Text("$volume", color = SkUi.color(SkRole.PANEL_TEXT), fontSize = 15.sp, fontFamily = FontFamily.Monospace, modifier = Modifier.width(44.dp))
        }
        SkSwitchRow(CastSession.muted, { CastSession.mute(!CastSession.muted) }) {
            Icon(Icons.AutoMirrored.Rounded.VolumeOff, null, tint = SkUi.color(SkRole.ICON_BLOCK), modifier = Modifier.size(20.dp))
            Text(stringResource(R.string.sk_cast_mute), color = SkUi.color(SkRole.PANEL_TEXT), fontSize = 15.sp)
        }
    }
    Spacer(Modifier.height(6.dp))
    SkActionPill(stringResource(if (choosing) R.string.sk_cast_other_hide else R.string.sk_cast_other), Icons.Rounded.Tv, SkUi.color(SkRole.ICON_CALL), onClick = onChoose)
}

@Composable
private fun Devices(onPick: (CastDevice) -> Unit) {
    val all = CastSession.devices
    val own = all.filter { it.kind == CastKind.DLNA }
    val chromecast = all.filter { it.kind == CastKind.CHROMECAST }
    if (all.isEmpty()) {
        Text(
            stringResource(if (CastSession.searching) R.string.sk_cast_searching_note else R.string.sk_cast_none),
            color = SkUi.color(SkRole.TEXT_NOTE), fontSize = 15.sp, modifier = Modifier.padding(vertical = 4.dp),
        )
        return
    }
    if (own.isNotEmpty()) Group(R.string.sk_cast_group_own, R.string.sk_cast_group_own_note, own, Icons.Rounded.Tv, onPick)
    if (own.isNotEmpty() && chromecast.isNotEmpty()) SkDivider(Modifier.padding(vertical = 8.dp), SkRole.PANEL_CARD_FRAME)
    if (chromecast.isNotEmpty()) Group(R.string.sk_cast_group_chromecast, R.string.sk_cast_group_chromecast_note, chromecast, Icons.Rounded.Cast, onPick)
}

@Composable
private fun Group(title: Int, note: Int, devices: List<CastDevice>, icon: androidx.compose.ui.graphics.vector.ImageVector, onPick: (CastDevice) -> Unit) {
    var explained by remember { mutableStateOf(false) }
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(top = 4.dp)) {
        Text(stringResource(title), color = SkUi.color(SkRole.PANEL_TITLE), fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
        Icon(
            Icons.Outlined.Info, stringResource(R.string.sk_cast_about_route), tint = SkUi.color(SkRole.ICON_CONTACT),
            modifier = Modifier.clip(CircleShape).clickable(role = Role.Button) { explained = !explained }.padding(6.dp).size(22.dp),
        )
    }
    if (explained) Text(stringResource(note), color = SkUi.color(SkRole.TEXT_NOTE), fontSize = 14.sp, modifier = Modifier.padding(bottom = 2.dp))
    val current = CastSession.device
    for (d in devices) {
        if (!d.answering) {
            // Announced by the TV, but its player refuses the connection: shown dimmed, with what to do.
            val note = stringResource(R.string.sk_cast_not_answering)
            SkChoicePill(
                title = d.name, icon = icon, tint = SkUi.color(SkRole.ICON_CALL), chosen = false, sub = d.host, description = note,
                modifier = Modifier.alpha(0.5f), onClick = { app.marlboroadvance.mpvex.shiroikuma.sk.SkToast.show(note, long = true) },
            )
            continue
        }
        SkChoicePill(
            title = d.name, icon = icon, tint = SkUi.color(SkRole.ICON_CALL),
            chosen = current?.kind == d.kind && current.id == d.id,
            sub = d.host,
            tags = { if (d.id == CastSession.lastId && current == null) SkTag(stringResource(R.string.sk_cast_tag_last), SkUi.color(SkRole.PANEL_TAG_LANG)) },
            onClick = { onPick(d) },
        )
    }
}
