package app.marlboroadvance.mpvex.shiroikuma.sk

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// A menu shows at a glance which lines can be pressed: every action is a full-width outlined pill
// with its icon inside, coloured by what the row does; a toggle is a plain row with the switch.

/** The frame around a menu: the menu-frame role at its set width; none at 0. */
@Composable
fun skMenuBorder(): BorderStroke? {
    val width = SkUi.dp(SkSize.MENU_FRAME)
    return if (width.value <= 0f) null else BorderStroke(width, SkUi.color(SkRole.MENU_FRAME))
}

/** A popup menu in the menu's roles. Its rows are [SkMenuItem], [SkMenuToggle], [SkMenuHeader] and [SkMenuDivider]. */
@Composable
fun SkMenu(expanded: Boolean, onDismiss: () -> Unit, modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    DropdownMenu(
        expanded = expanded, onDismissRequest = onDismiss, modifier = modifier,
        shape = RoundedCornerShape(12.dp), containerColor = SkUi.color(SkRole.MENU_GROUND),
        tonalElevation = 0.dp, shadowElevation = 0.dp, border = skMenuBorder(), content = content,
    )
}

/**
 * An action of a menu: a regular pill across the menu's width, 8 dp from its sides and 3 dp from
 * its neighbours, the icon in the colour of [tint]. [opens] adds the › of a row that leads to a
 * screen, a dialog or a submenu; a [destructive] row lends its red to frame, icon and label.
 */
@Composable
fun SkMenuItem(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    tint: SkRole = SkRole.ICON_VIEW,
    opens: Boolean = false,
    destructive: Boolean = false,
    enabled: Boolean = true,
) {
    val shape = skPillShape()
    val ink = SkUi.color(if (destructive) SkRole.ICON_DELETE else SkRole.MENU_LABEL)
    val frame = SkUi.dp(SkSize.MENU_FRAME)
    Row(
        modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 3.dp).alpha(if (enabled) 1f else SK_DISABLED).clip(shape)
            .then(if (frame.value > 0f) Modifier.border(frame, if (destructive) ink else SkUi.color(SkRole.MENU_FRAME), shape) else Modifier)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .heightIn(min = 42.dp).padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // The icon's place is kept on a row without one, so that the labels of a menu share one edge.
        Box(Modifier.size(22.dp)) { if (icon != null) Icon(icon, null, tint = SkUi.color(if (destructive) SkRole.ICON_DELETE else tint), modifier = Modifier.size(22.dp)) }
        Spacer(Modifier.width(12.dp))
        Text(label, color = ink, fontSize = SkUi.size(SkSize.LABEL_SIZE).sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
        if (opens) Text("›", color = ink, fontSize = SkUi.size(SkSize.LABEL_SIZE).sp, modifier = Modifier.padding(start = 8.dp))
    }
}

/** A setting of a menu that is on or off: plain, 36 dp, lined up with the pills' contents, the switch at their right edge. */
@Composable
fun SkMenuToggle(
    label: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    tint: SkRole = SkRole.ICON_VIEW,
    enabled: Boolean = true,
) {
    Row(
        modifier.fillMaxWidth().alpha(if (enabled) 1f else SK_DISABLED)
            .toggleable(checked, enabled = enabled, role = Role.Switch, onValueChange = onChange)
            .height(36.dp).padding(start = 22.dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(22.dp)) { if (icon != null) Icon(icon, null, tint = SkUi.color(tint), modifier = Modifier.size(22.dp)) }
        Spacer(Modifier.width(12.dp))
        Text(label, color = SkUi.color(SkRole.MENU_LABEL), fontSize = SkUi.size(SkSize.LABEL_SIZE).sp, maxLines = 1, overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).padding(end = 8.dp))
        SkSwitch(checked, null, small = true)
    }
}

/** The line a menu opens with — a name, a count, a time: plain text, unframed. */
@Composable
fun SkMenuHeader(text: String, modifier: Modifier = Modifier) {
    Text(text, color = SkUi.color(SkRole.MENU_LABEL), fontSize = SkUi.size(SkSize.NOTE_SIZE).sp, maxLines = 1, overflow = TextOverflow.Ellipsis,
        modifier = modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 6.dp))
}

/** The line between two groups of a menu: 1 dp in the menu-divider role, its ends on the pills' edges. */
@Composable
fun SkMenuDivider(modifier: Modifier = Modifier) {
    Box(modifier.padding(horizontal = 8.dp, vertical = 3.dp).fillMaxWidth().height(1.dp).background(SkUi.color(SkRole.MENU_DIVIDER)))
}
