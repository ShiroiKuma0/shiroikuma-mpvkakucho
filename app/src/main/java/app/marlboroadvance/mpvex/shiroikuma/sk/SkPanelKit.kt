package app.marlboroadvance.mpvex.shiroikuma.sk

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

// The house kit of the player's panels and sheets: a heading with its coloured icon, the small
// action pills of a panel's top row, tags, choice pills (one of several, the chosen one thick and
// bold) and switch rows (any number on). Rows are only as tall as their content; every colour is
// a role of the UI page, so nothing here is hard-coded.

/** A colour for every slider below it: the red, green and blue of a colour picker. Null = the slider roles. */
val LocalSkSliderAccent = compositionLocalOf<Color?> { null }

/** A section heading inside a panel: hairline above, coloured icon, bold underlined title, an optional count. */
@Composable
fun SkPanelHeading(title: String, icon: ImageVector, tint: Color, modifier: Modifier = Modifier, count: Int? = null, trailing: @Composable RowScope.() -> Unit = {}) {
    Column(modifier.fillMaxWidth().padding(top = 10.dp, bottom = 4.dp)) {
        SkDivider(Modifier.padding(bottom = 6.dp), SkRole.PANEL_CARD_FRAME)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = tint, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Column(Modifier.width(IntrinsicSize.Max)) {
                Text(
                    if (count != null) "$title  $count" else title,
                    color = SkUi.color(SkRole.PANEL_TITLE), fontWeight = FontWeight.Bold, fontSize = SkUi.size(SkSize.LABEL_SIZE).sp, maxLines = 1,
                )
                Box(Modifier.fillMaxWidth().height(1.5.dp).background(SkUi.color(SkRole.PANEL_TITLE)))
            }
            Spacer(Modifier.weight(1f))
            trailing()
        }
    }
}

/** A small outlined pill with its coloured icon: the actions in a panel's top row. [label] null = icon only. */
@Composable
fun SkActionPill(label: String?, icon: ImageVector, tint: Color, modifier: Modifier = Modifier, destructive: Boolean = false, main: Boolean = false, onClick: () -> Unit) {
    val shape = skPillShape()
    val frame = SkUi.color(if (destructive) SkRole.PILL_DESTRUCTIVE else SkRole.PILL_FRAME)
    Row(
        modifier.clip(shape).skPillFrame(main, frame, shape).clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = 34.dp).padding(start = 10.dp, end = if (label == null) 10.dp else 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, label, tint = tint, modifier = Modifier.size(20.dp))
        if (label != null) {
            Spacer(Modifier.width(7.dp))
            Text(label, color = SkUi.color(if (destructive) SkRole.PILL_DESTRUCTIVE else SkRole.PILL_TEXT), fontSize = 15.sp,
                fontWeight = if (main) FontWeight.Bold else FontWeight.Normal, maxLines = 1)
        }
    }
}

/**
 * The text of everything inside a sheet or a panel, scaled by one measure (白い熊, 2026-12-19: the
 * sheets' fonts were too small). Every sheet and panel passes through here, so their own sizes
 * stay as written and grow together.
 */
@Composable
fun SkPanelScale(content: @Composable () -> Unit) {
    val density = androidx.compose.ui.platform.LocalDensity.current
    val scale = SkUi.size(SkSize.PANEL_TEXT_SCALE) / 100f
    // Lines stand close: a text that names only its size would otherwise keep the wide line
    // height of the theme's body style, which reads as double spacing under small type.
    androidx.compose.runtime.CompositionLocalProvider(
        androidx.compose.ui.platform.LocalDensity provides androidx.compose.ui.unit.Density(density.density, density.fontScale * scale),
        androidx.compose.material3.LocalTextStyle provides androidx.compose.material3.LocalTextStyle.current.copy(lineHeight = 1.2.em),
        content = content,
    )
}

/**
 * A small outlined tag: a language, a codec, a channel layout. Read, never pressed. The words are
 * in the panel's text colour and only the frame carries [color]: thin coloured letters on black —
 * the blues and the red above all — were hard to read (白い熊, 2026-12-19).
 */
@Composable
fun SkTag(text: String, color: Color, modifier: Modifier = Modifier, fontSize: androidx.compose.ui.unit.TextUnit = 13.sp) {
    Text(
        text, color = SkUi.color(SkRole.PANEL_TEXT), fontSize = fontSize, fontWeight = FontWeight.Bold, maxLines = 1,
        modifier = modifier.border(1.25.dp, color, RoundedCornerShape(5.dp)).padding(horizontal = 5.dp, vertical = 1.dp),
    )
}

/**
 * One of several choices, as a full-width pill: its coloured icon, the title, an optional small
 * [sub] after it (a technical value) and a [description] line below; [tags] at the right. The
 * chosen one has the thick frame and bold text — never a fill, never a radio button.
 */
@Composable
fun SkChoicePill(
    title: String,
    icon: ImageVector,
    tint: Color,
    chosen: Boolean,
    modifier: Modifier = Modifier,
    sub: String? = null,
    description: String? = null,
    lead: @Composable RowScope.() -> Unit = {},
    tags: @Composable RowScope.() -> Unit = {},
    onClick: () -> Unit,
) {
    val shape = if (description != null) RoundedCornerShape(24.dp) else skPillShape()
    Row(
        modifier.fillMaxWidth().padding(vertical = 3.dp).clip(shape)
            .skPillFrame(chosen, SkUi.color(SkRole.PILL_FRAME), shape)
            .clickable(role = Role.RadioButton, onClick = onClick)
            .heightIn(min = 36.dp).padding(start = 12.dp, end = 12.dp, top = 5.dp, bottom = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(10.dp))
        lead()
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(title, color = SkUi.color(SkRole.PANEL_TEXT), fontSize = 15.sp, fontWeight = if (chosen) FontWeight.Bold else FontWeight.Normal,
                    maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                if (sub != null) {
                    Spacer(Modifier.width(6.dp))
                    Text(sub, color = SkUi.color(SkRole.SWITCH_OFF), fontSize = 13.sp, maxLines = 1)
                }
            }
            if (description != null) Text(description, color = SkUi.color(SkRole.TEXT_NOTE), fontSize = 14.sp)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) { tags() }
    }
}

/** A compact chip of a row of choices (channel mode, aspect, speed presets): coloured icon inside, chosen = thick and bold. */
@Composable
fun SkChoiceChip(label: String, chosen: Boolean, modifier: Modifier = Modifier, icon: ImageVector? = null, tint: Color = SkUi.color(SkRole.ICON_VIEW), onClick: () -> Unit) {
    val shape = skPillShape()
    Row(
        modifier.clip(shape).skPillFrame(chosen, SkUi.color(if (chosen) SkRole.CHIP_ON else SkRole.CHIP_OFF), shape)
            .clickable(role = Role.Tab, onClick = onClick).heightIn(min = 32.dp).padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) { Icon(icon, null, tint = tint, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)) }
        Text(label, color = SkUi.color(SkRole.PANEL_TEXT), fontSize = 14.sp, fontWeight = if (chosen) FontWeight.Bold else FontWeight.Normal, maxLines = 1)
    }
}

/** A row that is on or off — any number of them: the outlined switch, then [content]; a rule at the left while on. */
@Composable
fun SkSwitchRow(on: Boolean, onToggle: () -> Unit, modifier: Modifier = Modifier, trailing: @Composable RowScope.() -> Unit = {}, content: @Composable RowScope.() -> Unit) {
    Row(
        modifier.fillMaxWidth().clickable(role = Role.Switch, onClick = onToggle).height(IntrinsicSize.Min),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.width(3.dp).height(26.dp).background(if (on) SkUi.color(SkRole.SWITCH_ON) else Color.Transparent))
        Spacer(Modifier.width(8.dp))
        SkSwitch(on, null, small = true)
        Spacer(Modifier.width(10.dp))
        Row(Modifier.weight(1f).padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) { content() }
        trailing()
    }
}

/** A round icon toggle (bold, italic, alignment …): thick frame while on. */
@Composable
fun SkRoundToggle(on: Boolean, icon: ImageVector, contentDescription: String?, modifier: Modifier = Modifier, tint: Color = SkUi.color(SkRole.ICON_BUTTON), onClick: () -> Unit) {
    Box(
        modifier.size(38.dp).clip(CircleShape).skPillFrame(on, SkUi.color(if (on) SkRole.CHIP_ON else SkRole.CHIP_OFF), CircleShape)
            .clickable(role = Role.Checkbox, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { Icon(icon, contentDescription, tint = tint, modifier = Modifier.size(22.dp)) }
}

/** The colour of a language tag and its short form: Japanese, English, any other. */
@Composable
fun skLangTag(lang: String?): Pair<String, Color>? {
    val l = lang?.trim()?.lowercase()?.takeIf { it.isNotEmpty() } ?: return null
    val short = when (l) {
        "jpn", "ja", "jp" -> "JA"; "eng", "en" -> "EN"; "cze", "ces", "cs" -> "CS"; "ger", "deu", "de" -> "DE"
        "fre", "fra", "fr" -> "FR"; "spa", "es" -> "ES"; "ita", "it" -> "IT"; "chi", "zho", "zh" -> "ZH"
        "kor", "ko" -> "KO"; "rus", "ru" -> "RU"; "por", "pt" -> "PT"; "und" -> "?"
        else -> l.take(3).uppercase()
    }
    val role = when (short) { "JA" -> SkRole.PANEL_TAG_JA; "EN" -> SkRole.PANEL_TAG_EN; else -> SkRole.PANEL_TAG_LANG }
    return short to SkUi.color(role)
}

/** A channel layout as people say it: 1 → "1.0", 2 → "2.0", 6 → "5.1", 8 → "7.1". */
fun skChannels(count: Long?): String? = when (count) {
    null, 0L -> null; 1L -> "1.0"; 2L -> "2.0"; 3L -> "2.1"; 6L -> "5.1"; 7L -> "6.1"; 8L -> "7.1"; else -> "${count}ch"
}
