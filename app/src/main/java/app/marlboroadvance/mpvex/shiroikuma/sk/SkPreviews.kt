package app.marlboroadvance.mpvex.shiroikuma.sk

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Message
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ViewList
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.ToggleOn
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.WebAsset
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.marlboroadvance.mpvex.R
import app.marlboroadvance.mpvex.shiroikuma.sk.m3.Checkbox
import app.marlboroadvance.mpvex.shiroikuma.sk.m3.FilterChip
import app.marlboroadvance.mpvex.shiroikuma.sk.m3.RadioButton
import app.marlboroadvance.mpvex.shiroikuma.sk.m3.Slider

// The previews of the UI page: each section opens with one, drawn from the same roles, measures
// and fonts as the real thing, so that a slider or a colour is seen changing as it is moved.

/** The frame around a preview: the page's ground inside a thin dim rule, so that a preview reads as a sample. */
@Composable
private fun PreviewFrame(padding: androidx.compose.ui.unit.Dp = 10.dp, content: @Composable () -> Unit) {
    val shape = RoundedCornerShape(10.dp)
    Box(Modifier.fillMaxWidth().clip(shape).background(SkUi.color(SkRole.GROUND)).border(1.dp, SkUi.color(SkRole.ROW_RULE), shape).padding(padding)) { content() }
}

@Composable
private fun family(font: SkFont) = SkUi.fontRevision.let { r -> LocalContext.current.let { c -> remember(SkUi.font(font), r) { SkFonts.family(c, SkUi.font(font)) } } }

@Composable
internal fun FoundationPreview() = PreviewFrame {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(stringResource(R.string.sk_pv_accent_on_ground), color = SkUi.color(SkRole.ACCENT), fontSize = labelSp(), fontWeight = FontWeight.Bold)
        Text(stringResource(R.string.sk_pv_selected), color = SkUi.color(SkRole.SELECTED_TEXT), fontSize = labelSp(),
            modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(SkUi.color(SkRole.SELECTED_GROUND)).padding(horizontal = 10.dp, vertical = 4.dp))
        Text(stringResource(R.string.sk_pv_warning), color = SkUi.color(SkRole.WARNING), fontSize = labelSp())
        Box(Modifier.fillMaxWidth().height(4.dp).clip(CircleShape).background(SkUi.color(SkRole.SELECTED_GROUND))) {
            Box(Modifier.fillMaxWidth(0.6f).fillMaxHeight().background(SkUi.color(SkRole.PROGRESS)))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ButtonsPreview() = PreviewFrame {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SkPill(stringResource(R.string.sk_pv_main), main = true) {}
        SkPill(stringResource(R.string.sk_pv_regular)) {}
        SkPill(stringResource(R.string.sk_pv_opens), opens = true, icon = Icons.Rounded.Settings, iconTint = SkUi.color(SkRole.ICON_VIEW)) {}
        SkPill(stringResource(R.string.sk_pv_delete), destructive = true, icon = Icons.Rounded.Delete) {}
        SkPill(stringResource(R.string.sk_pv_disabled), enabled = false) {}
        Icon(Icons.Rounded.Settings, null, tint = SkUi.color(SkRole.ICON_BUTTON), modifier = Modifier.size(28.dp))
    }
}

@Composable
internal fun TextPreview() = PreviewFrame {
    val scale = SkUi.size(SkSize.TEXT_SCALE) / 100f
    val text = family(SkFont.TEXT)
    val heading = family(SkFont.HEADING)
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(stringResource(R.string.sk_pv_heading), color = SkUi.color(SkRole.TEXT_HEADING), fontFamily = heading,
            fontSize = (SkUi.size(SkSize.HEADING_SIZE) * scale).sp, fontWeight = FontWeight(SkUi.size(SkSize.HEADING_WEIGHT)))
        Text(stringResource(R.string.sk_pv_body), color = SkUi.color(SkRole.TEXT_BODY), fontFamily = text,
            fontSize = (SkUi.size(SkSize.LABEL_SIZE) * scale).sp, fontWeight = FontWeight(SkUi.size(SkSize.TEXT_WEIGHT)))
        Text(stringResource(R.string.sk_pv_note), color = SkUi.color(SkRole.TEXT_NOTE), fontFamily = text, fontSize = (SkUi.size(SkSize.NOTE_SIZE) * scale).sp)
        Text(stringResource(R.string.sk_pv_unset), color = SkUi.color(SkRole.TEXT_UNSET), fontFamily = text, fontSize = (SkUi.size(SkSize.NOTE_SIZE) * scale).sp)
        val shape = RoundedCornerShape(6.dp)
        Text(stringResource(R.string.sk_pv_field), color = SkUi.color(SkRole.FIELD_TEXT), fontFamily = text, fontSize = (SkUi.size(SkSize.LABEL_SIZE) * scale).sp,
            modifier = Modifier.fillMaxWidth().border(1.25.dp, SkUi.color(SkRole.FIELD_FRAME), shape).padding(horizontal = 12.dp, vertical = 8.dp))
    }
}

@Composable
internal fun SwitchesPreview() = PreviewFrame {
    var on by remember { mutableStateOf(true) }
    var at by remember { mutableFloatStateOf(0.6f) }
    Column {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            SkSwitch(on, { on = it })
            SkSwitch(!on, { on = !it })
            Checkbox(checked = on, onCheckedChange = { on = it })
            Checkbox(checked = !on, onCheckedChange = { on = !it })
            RadioButton(selected = on, onClick = { on = true })
            RadioButton(selected = !on, onClick = { on = false })
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = on, onClick = { on = true }, label = { Text(stringResource(R.string.sk_pv_chip_a)) })
            FilterChip(selected = !on, onClick = { on = false }, label = { Text(stringResource(R.string.sk_pv_chip_b)) })
        }
        Slider(value = at, onValueChange = { at = it }, modifier = Modifier.height(32.dp))
    }
}

@Composable
internal fun DialogPreview() = PreviewFrame {
    SkDialogPanel(
        title = stringResource(R.string.sk_pv_dialog_title), icon = Icons.Rounded.WebAsset,
        buttons = {
            SkPill(stringResource(R.string.sk_cancel)) {}
            SkPill(stringResource(R.string.sk_ok), main = true) {}
        },
    ) { Text(stringResource(R.string.sk_pv_dialog_text)) }
}

@Composable
private fun MenuLine(label: String, icon: ImageVector, tint: SkRole, destructive: Boolean = false, opens: Boolean = false) {
    val shape = skPillShape()
    val ink = SkUi.color(if (destructive) SkRole.ICON_DELETE else SkRole.MENU_LABEL)
    val frame = SkUi.dp(SkSize.MENU_FRAME)
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 3.dp).clip(shape)
            .then(if (frame.value > 0f) Modifier.border(frame, if (destructive) ink else SkUi.color(SkRole.MENU_FRAME), shape) else Modifier)
            .padding(horizontal = 14.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = SkUi.color(tint), modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(12.dp))
        Text(label, color = ink, fontSize = labelSp(), modifier = Modifier.weight(1f))
        if (opens) Text("›", color = ink, fontSize = labelSp())
    }
}

@Composable
internal fun MenuPreview() = PreviewFrame {
    var on by remember { mutableStateOf(true) }
    val shape = RoundedCornerShape(12.dp)
    Column(Modifier.fillMaxWidth().clip(shape).background(SkUi.color(SkRole.MENU_GROUND)).border(1.dp, SkUi.color(SkRole.MENU_FRAME), shape).padding(vertical = 5.dp)) {
        MenuLine(stringResource(R.string.sk_role_icon_view), Icons.Rounded.Visibility, SkRole.ICON_VIEW, opens = true)
        MenuLine(stringResource(R.string.sk_role_icon_call), Icons.Rounded.Call, SkRole.ICON_CALL)
        MenuLine(stringResource(R.string.sk_role_icon_message), Icons.AutoMirrored.Rounded.Message, SkRole.ICON_MESSAGE)
        MenuLine(stringResource(R.string.sk_role_icon_contact), Icons.Rounded.Person, SkRole.ICON_CONTACT)
        MenuLine(stringResource(R.string.sk_role_icon_share), Icons.Rounded.Share, SkRole.ICON_SHARE)
        MenuLine(stringResource(R.string.sk_role_icon_block), Icons.Rounded.Block, SkRole.ICON_BLOCK)
        Box(Modifier.padding(horizontal = 8.dp, vertical = 3.dp).fillMaxWidth().height(1.dp).background(SkUi.color(SkRole.MENU_DIVIDER)))
        Row(Modifier.fillMaxWidth().height(36.dp).padding(start = 22.dp, end = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.ToggleOn, null, tint = SkUi.color(SkRole.ICON_VIEW), modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(12.dp))
            Text(stringResource(R.string.sk_pv_toggle), color = SkUi.color(SkRole.MENU_LABEL), fontSize = labelSp(), modifier = Modifier.weight(1f))
            SkSwitch(on, { on = it }, small = true)
        }
        Box(Modifier.padding(horizontal = 8.dp, vertical = 3.dp).fillMaxWidth().height(1.dp).background(SkUi.color(SkRole.MENU_DIVIDER)))
        MenuLine(stringResource(R.string.sk_role_icon_delete), Icons.Rounded.Delete, SkRole.ICON_DELETE, destructive = true)
    }
}

@Composable
internal fun ListsPreview() = PreviewFrame {
    val shape = RoundedCornerShape(SkUi.dp(SkSize.CARD_RADIUS))
    val frame = SkUi.dp(SkSize.CARD_FRAME)
    Column {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(R.string.sk_ui_sec_buttons to SkRole.SEC_CONTROLS, R.string.sk_ui_sec_text to SkRole.SEC_WORDS).forEach { (label, tint) ->
                Row(Modifier.clip(CircleShape).border(1.25.dp, SkUi.color(SkRole.CHIP_FRAME), CircleShape).padding(horizontal = 9.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Palette, null, tint = SkUi.color(tint), modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(5.dp))
                    Text(stringResource(label), color = SkUi.color(SkRole.CHIP_TEXT), fontSize = noteSp(), maxLines = 1)
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Column(
            Modifier.fillMaxWidth().clip(shape).background(SkUi.color(SkRole.CARD_GROUND))
                .then(if (frame.value > 0f) Modifier.border(frame, SkUi.color(SkRole.CARD_FRAME), shape) else Modifier).padding(14.dp),
        ) {
            Text(stringResource(R.string.sk_pv_list_primary), color = SkUi.color(SkRole.LIST_PRIMARY), fontSize = labelSp())
            Text(stringResource(R.string.sk_pv_list_secondary), color = SkUi.color(SkRole.LIST_SECONDARY), fontSize = noteSp())
            SkDivider(Modifier.padding(vertical = 6.dp))
            Row {
                Box(Modifier.width(2.dp).height(34.dp).background(SkUi.color(SkRole.ROW_RULE)))
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(stringResource(R.string.sk_pv_list_primary), color = SkUi.color(SkRole.LIST_PRIMARY), fontSize = labelSp(), fontWeight = FontWeight.Bold)
                    Text(stringResource(R.string.sk_pv_list_secondary), color = SkUi.color(SkRole.LIST_SECONDARY), fontSize = noteSp())
                }
            }
        }
    }
}

/** The system's two bars and a page's title bar between them, each in its own roles. */
@Composable
internal fun BarsPreview() = PreviewFrame(padding = 1.dp) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(9.dp))) {
        Row(Modifier.fillMaxWidth().background(SkUi.color(SkRole.BAR_STATUS)).padding(horizontal = 12.dp, vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("12:34", color = SkUi.color(SkRole.TEXT_NOTE), fontSize = 11.sp, modifier = Modifier.weight(1f))
            Text(stringResource(R.string.sk_role_bar_status), color = SkUi.color(SkRole.TEXT_NOTE), fontSize = 11.sp)
        }
        Row(Modifier.fillMaxWidth().background(SkUi.color(SkRole.BAR_TOP_GROUND)).padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, null, tint = SkUi.color(SkRole.ICON_BUTTON), modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(10.dp))
            Text(stringResource(R.string.sk_pv_bar_title), color = SkUi.color(SkRole.BAR_TOP_TITLE), fontSize = labelSp(), fontWeight = FontWeight.Bold)
        }
        Box(Modifier.fillMaxWidth().height(28.dp).background(SkUi.color(SkRole.GROUND)))
        Box(Modifier.fillMaxWidth().background(SkUi.color(SkRole.BAR_NAVIGATION)).padding(vertical = 6.dp), contentAlignment = Alignment.Center) {
            Box(Modifier.size(72.dp, 4.dp).clip(CircleShape).background(SkUi.color(SkRole.TEXT_NOTE)))
        }
    }
}

/** A toast as it is drawn at the foot of the screen. */
@Composable
internal fun ToastPreview() = PreviewFrame {
    val shape = RoundedCornerShape(18.dp)
    val frame = SkUi.dp(SkSize.TOAST_FRAME)
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Text(stringResource(R.string.sk_pv_toast), color = SkUi.color(SkRole.TOAST_TEXT), fontSize = (SkUi.size(SkSize.NOTE_SIZE) + 1).sp,
            modifier = Modifier.clip(shape).background(SkUi.color(SkRole.TOAST_GROUND))
                .then(if (frame.value > 0f) Modifier.border(frame, SkUi.color(SkRole.TOAST_FRAME), shape) else Modifier)
                .padding(horizontal = 18.dp, vertical = 10.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SectionIconsPreview() = PreviewFrame {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(
            Icons.Rounded.Palette to SkRole.SEC_BASE, Icons.Rounded.ToggleOn to SkRole.SEC_CONTROLS, Icons.Rounded.Language to SkRole.SEC_WORDS,
            Icons.AutoMirrored.Rounded.ViewList to SkRole.SEC_FRAME, Icons.Rounded.Share to SkRole.SEC_REACH, Icons.Rounded.Build to SkRole.SEC_WARN,
            Icons.Rounded.FlashOn to SkRole.SEC_FLASH,
        ).forEach { (icon, role) -> Icon(icon, stringResource(role.label), tint = SkUi.color(role), modifier = Modifier.size(28.dp)) }
    }
}

/** The player's overlay: three round buttons, the time and the seekbar with two chapter marks. */
@Composable
internal fun PlayerPreview() = PreviewFrame {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(SkUi.color(SkRole.PLAYER_DIM).copy(alpha = SkUi.size(SkSize.OVERLAY_DIM) / 100f)).padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(SkUi.dp(SkSize.BUTTON_GAP)), verticalAlignment = Alignment.CenterVertically) {
            listOf(Icons.Rounded.SkipPrevious, Icons.Rounded.PlayArrow, Icons.Rounded.SkipNext).forEach { icon ->
                val frame = SkUi.dp(SkSize.PLAYER_FRAME)
                Box(
                    Modifier.size(SkUi.dp(SkSize.BUTTON_SIZE)).clip(CircleShape).background(SkUi.color(SkRole.PLAYER_BUTTON_GROUND))
                        .then(if (frame.value > 0f) Modifier.border(frame, SkUi.color(SkRole.PLAYER_BUTTON_FRAME), CircleShape) else Modifier),
                    contentAlignment = Alignment.Center,
                ) { Icon(icon, null, tint = SkUi.color(SkRole.PLAYER_ICON), modifier = Modifier.size(SkUi.dp(SkSize.BUTTON_SIZE) * 0.55f)) }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("00:42", color = SkUi.color(SkRole.PLAYER_TEXT), fontSize = labelSp())
            Spacer(Modifier.width(8.dp))
            val h = SkUi.dp(SkSize.SEEK_HEIGHT).coerceAtLeast(2.dp)
            Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(SkUi.dp(SkSize.CHAPTER_MARKER))) {
                listOf(0.35f to SkRole.SEEK_PLAYED, 0.3f to SkRole.SEEK_BUFFERED, 0.35f to SkRole.SEEK_TRACK).forEach { (w, role) ->
                    Box(Modifier.weight(w).height(h).clip(CircleShape).background(SkUi.color(role)))
                }
            }
            Spacer(Modifier.width(8.dp))
            Text("01:30", color = SkUi.color(SkRole.PLAYER_TEXT), fontSize = labelSp())
        }
    }
}

/** A panel of the player: its ground and frame, a title, a card and a slider. */
@Composable
internal fun PanelPreview() = PreviewFrame {
    val shape = RoundedCornerShape(SkUi.dp(SkSize.PANEL_RADIUS))
    val frame = SkUi.dp(SkSize.PANEL_FRAME)
    Column(
        Modifier.fillMaxWidth().clip(shape).background(SkUi.color(SkRole.PANEL_GROUND))
            .then(if (frame.value > 0f) Modifier.border(frame, SkUi.color(SkRole.PANEL_FRAME), shape) else Modifier).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(Modifier.align(Alignment.CenterHorizontally).size(36.dp, 4.dp).clip(CircleShape).background(SkUi.color(SkRole.PANEL_HANDLE)))
        Text(stringResource(R.string.sk_pv_panel_title), color = SkUi.color(SkRole.PANEL_TITLE), fontSize = (SkUi.size(SkSize.HEADING_SIZE)).sp)
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).border(1.dp, SkUi.color(SkRole.PANEL_CARD_FRAME), RoundedCornerShape(12.dp)).padding(8.dp)) {
            Text(stringResource(R.string.sk_pv_panel_text), color = SkUi.color(SkRole.PANEL_TEXT), fontSize = labelSp())
            Slider(value = 0.6f, onValueChange = {}, modifier = Modifier.height(28.dp))
        }
    }
}
