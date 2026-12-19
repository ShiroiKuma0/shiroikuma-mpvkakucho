package app.marlboroadvance.mpvex.shiroikuma.sk

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.ToggleOn
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
import app.marlboroadvance.mpvex.R
import app.marlboroadvance.mpvex.shiroikuma.sk.m3.Slider

// The rows of the UI page. Every row is only as tall as its content: no minimum height, and the
// set row padding (2 dp) above and below. Rows sit one indent step inside their section, and
// those under a sub-heading one step further, so that what belongs where is seen at once.

/** The page's left edge: where the section headings stand. */
internal val SK_EDGE = 16.dp

/** The indent of a row at [level] (1: in a section, 2: under a sub-heading, 3: deeper). */
internal fun skIndent(level: Int): Dp = SK_EDGE + SkUi.dp(SkSize.INDENT) * level

internal fun labelSp() = SkUi.size(SkSize.LABEL_SIZE).sp
internal fun noteSp() = SkUi.size(SkSize.NOTE_SIZE).sp

/**
 * A row's icon: 1.25 × the label's size and never under 18 dp, in a box as tall as the label's
 * first line, so that it stays beside the label on a row that also has a description.
 */
@Composable
internal fun RowIcon(icon: ImageVector, tint: Color, textSp: Int = SkUi.size(SkSize.LABEL_SIZE)) {
    val density = LocalDensity.current
    val size = with(density) { maxOf((textSp * 1.25f).sp.toDp(), 18.dp) }
    val line = with(density) { (textSp * 1.4f).sp.toDp() }
    Box(Modifier.padding(end = size / 2).size(width = size, height = maxOf(size, line)), contentAlignment = Alignment.Center) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(size))
    }
}

/** The width [RowIcon] takes with its gap: the indent of an explanation under an icon row's label. */
@Composable
internal fun rowIconGutter(): Dp = with(LocalDensity.current) { maxOf((SkUi.size(SkSize.LABEL_SIZE) * 1.25f).sp.toDp(), 18.dp) } * 1.5f

@Composable
private fun RowBox(level: Int, modifier: Modifier = Modifier, find: String? = null, content: @Composable () -> Unit) {
    val pad = SkUi.dp(SkSize.ROW_PADDING)
    Box(modifier.fillMaxWidth().skFound(find).padding(start = skIndent(level), end = SK_EDGE, top = pad, bottom = pad)) { content() }
}

/** A sub-heading inside a section: bold, underlined as wide as its words, one step in. */
@Composable
internal fun SubHeader(title: String, level: Int = 1) {
    Column(Modifier.padding(start = skIndent(level), top = 8.dp, bottom = 3.dp).width(IntrinsicSize.Max)) {
        val size = (SkUi.size(SkSize.HEADING_SIZE) - 3).coerceAtLeast(10).sp
        Text(title, color = SkUi.color(SkRole.TEXT_HEADING), fontSize = size, fontWeight = FontWeight(SkUi.size(SkSize.HEADING_WEIGHT)), maxLines = 1, softWrap = false)
        Box(Modifier.fillMaxWidth().padding(top = 2.dp).height(1.5.dp).background(SkUi.color(SkRole.TEXT_HEADING)))
    }
}

/** A loose note that belongs to no single row: dim gold, no rule. */
@Composable
internal fun RowNote(text: String, level: Int = 1, warn: Boolean = false) {
    RowBox(level) { Text(text, color = SkUi.color(if (warn) SkRole.TEXT_UNSET else SkRole.TEXT_NOTE), fontSize = noteSp()) }
}

/** The explained block: a 2 dp dim-gold rule down the left edge of a row and its description. */
@Composable
private fun Ruled(level: Int, find: String? = null, content: @Composable () -> Unit) {
    RowBox(level, find = find) {
        Row(Modifier.height(IntrinsicSize.Min)) {
            Box(Modifier.width(2.dp).fillMaxHeight().background(SkUi.color(SkRole.ROW_RULE)))
            Spacer(Modifier.width(10.dp))
            Column { content() }
        }
    }
}

/**
 * A row that does something when tapped: an outlined pill as wide as its label, with its
 * explanation beneath in dim gold, aligned with the label. [main] is the main action of its
 * section; [opens] adds the › of a row that leads to a screen, a picker or the browser. [find] is
 * what the page's search knows the row by where that is not its whole title; null keeps it out.
 */
@Composable
internal fun ActionRow(
    title: String,
    icon: ImageVector,
    tint: SkRole = SkRole.ICON_VIEW,
    description: String? = null,
    descriptionWarns: Boolean = false,
    level: Int = 1,
    main: Boolean = false,
    opens: Boolean = false,
    destructive: Boolean = false,
    enabled: Boolean = true,
    find: String? = title,
    onClick: () -> Unit,
) {
    val pill = @Composable {
        Box(Modifier.padding(vertical = 1.dp)) {
            SkPill(title, main = main, opens = opens, icon = icon, iconTint = SkUi.color(if (destructive) SkRole.PILL_DESTRUCTIVE else tint), destructive = destructive, enabled = enabled, onClick = onClick)
        }
    }
    if (description == null) RowBox(level, find = find) { pill() }
    else Ruled(level, find) {
        pill()
        Text(description, color = SkUi.color(if (descriptionWarns) SkRole.TEXT_UNSET else SkRole.TEXT_NOTE), fontSize = noteSp(),
            modifier = Modifier.padding(start = 16.dp + rowIconGutter(), top = 3.dp))
    }
}

/** A switch row: plain, the whole row the touch target, the outlined switch at the right. */
@Composable
internal fun ToggleRow(title: String, checked: Boolean, description: String? = null, level: Int = 1, icon: ImageVector = Icons.Rounded.ToggleOn, tint: SkRole = SkRole.ICON_VIEW, onChange: (Boolean) -> Unit) {
    val row = @Composable {
        Row(Modifier.fillMaxWidth().toggleable(checked, role = Role.Switch, onValueChange = onChange), verticalAlignment = Alignment.CenterVertically) {
            RowIcon(icon, SkUi.color(tint))
            Text(title, color = SkUi.color(SkRole.LIST_PRIMARY), fontSize = labelSp(), fontWeight = if (description != null) FontWeight.Bold else null,
                modifier = Modifier.weight(1f).padding(end = 8.dp))
            SkSwitch(checked, null)
        }
    }
    if (description == null) RowBox(level, find = title) { row() }
    else Ruled(level, title) {
        row()
        Text(description, color = SkUi.color(SkRole.TEXT_NOTE), fontSize = noteSp(), modifier = Modifier.padding(start = rowIconGutter()))
    }
}

/** A value read off the page, not pressed: a label and its value. */
@Composable
internal fun ValueRow(title: String, value: String, level: Int = 1, icon: ImageVector, tint: SkRole = SkRole.ICON_VIEW) {
    RowBox(level, find = title) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            RowIcon(icon, SkUi.color(tint))
            Text(title, color = SkUi.color(SkRole.LIST_PRIMARY), fontSize = labelSp(), modifier = Modifier.weight(1f))
            Text(value, color = SkUi.color(SkRole.LIST_SECONDARY), fontSize = noteSp())
        }
    }
}

/** How a measure reads: "1.25 dp", "16 sp", "100 %", "400". */
internal fun SkSize.format(value: Int): String = when (unit) {
    SkUnit.DP_HUNDREDTHS -> String.format(Locale.ROOT, "%.2f", value / 100f).trimEnd('0').trimEnd('.') + " dp"
    SkUnit.DP -> "$value dp"
    SkUnit.SP -> "$value sp"
    SkUnit.PERCENT -> "$value %"
    SkUnit.WEIGHT -> "$value"
}

/**
 * A slider row for a measure: the label, the live value, a small reset where the value is not the
 * default, and the slider. Frame widths reach 0, which draws no frame at all.
 */
@Composable
internal fun SliderRow(size: SkSize, level: Int = 2) {
    NumberRow(
        stringResource(size.label), SkUi.size(size), size.default, size.min, size.max, size.step, size::format, level,
        icon = if (size.unit == SkUnit.SP || size.unit == SkUnit.WEIGHT || size.unit == SkUnit.PERCENT) Icons.Rounded.FormatSize else Icons.Rounded.Tune,
        onReset = { SkUi.resetSize(size) },
    ) { SkUi.setSize(size, it) }
}

/** A slider row for any whole number between [min] and [max], shown as [text] reads it. */
@Composable
internal fun NumberRow(
    title: String, value: Int, default: Int, min: Int, max: Int, step: Int, text: (Int) -> String, level: Int = 1,
    icon: ImageVector = Icons.Rounded.Tune, tint: SkRole = SkRole.ICON_VIEW, description: String? = null, onReset: () -> Unit, onChange: (Int) -> Unit,
) {
    val row = @Composable {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                RowIcon(icon, SkUi.color(tint))
                Text(title, color = SkUi.color(SkRole.LIST_PRIMARY), fontSize = labelSp(), fontWeight = if (description != null) FontWeight.Bold else null, modifier = Modifier.weight(1f))
                if (value != default) {
                    Icon(Icons.Rounded.RestartAlt, stringResource(R.string.sk_ui_reset_value), tint = SkUi.color(SkRole.ICON_CALL),
                        modifier = Modifier.padding(end = 8.dp).skPillFrame(false, SkUi.color(SkRole.PILL_FRAME), skPillShape()).clip(skPillShape()).clickable(onClick = onReset).size(rowIconGutter() / 1.5f + 6.dp).padding(3.dp))
                }
                Text(text(value), color = SkUi.color(SkRole.TEXT_BODY), fontSize = noteSp())
            }
            Slider(
                value = value.toFloat(),
                onValueChange = { onChange((min + Math.round((it - min) / step) * step).coerceIn(min, max)) },
                valueRange = min.toFloat()..max.toFloat(),
                modifier = Modifier.height(32.dp),
            )
        }
    }
    if (description == null) RowBox(level, find = title) { row() }
    else Ruled(level, title) {
        row()
        Text(description, color = SkUi.color(SkRole.TEXT_NOTE), fontSize = noteSp(), modifier = Modifier.padding(start = rowIconGutter()))
    }
}

/** A colour row: the swatch is the preview, and a tap opens the RGBA picker. */
@Composable
internal fun ColorRow(role: SkRole, level: Int = 2) {
    var picking by remember { mutableStateOf(false) }
    val own = role.group == SkGroup.SECTION_ICONS || role.key.startsWith("icon_")
    RowBox(level, Modifier.clickable { picking = true }, find = stringResource(role.label)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            RowIcon(Icons.Rounded.Palette, if (own) SkUi.color(role) else SkUi.color(SkRole.ICON_VIEW))
            Text(stringResource(role.label), color = SkUi.color(SkRole.LIST_PRIMARY), fontSize = labelSp(), modifier = Modifier.weight(1f).padding(end = 8.dp))
            Text(skHex(SkUi.argb(role)), color = SkUi.color(SkRole.LIST_SECONDARY), fontSize = noteSp(), fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                modifier = Modifier.padding(end = 8.dp))
            SkSwatch(SkUi.color(role), 26.dp)
        }
    }
    if (picking) SkColorDialog(role) { picking = false }
}

/** A font row: the font's name drawn in the font itself, and a tap opens the font picker. */
@Composable
internal fun FontRow(font: SkFont, level: Int = 2) {
    val context = LocalContext.current
    var picking by remember { mutableStateOf(false) }
    val id = SkUi.font(font)
    val revision = SkUi.fontRevision
    val family = remember(id, revision) { SkFonts.family(context, id) }
    RowBox(level, Modifier.clickable { picking = true }, find = stringResource(font.label)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            RowIcon(Icons.Rounded.TextFields, SkUi.color(SkRole.ICON_VIEW))
            Text(stringResource(font.label), color = SkUi.color(SkRole.LIST_PRIMARY), fontSize = labelSp(), modifier = Modifier.weight(1f).padding(end = 8.dp))
            Text(SkFonts.label(context, id), color = SkUi.color(SkRole.TEXT_BODY), fontSize = labelSp(), fontFamily = family, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(" ›", color = SkUi.color(SkRole.TEXT_BODY), fontSize = labelSp())
        }
    }
    if (picking) SkFontDialog(font) { picking = false }
}

/** "#AARRGGBB". */
internal fun skHex(argb: Int): String = String.format(Locale.ROOT, "#%08X", argb)
