package app.marlboroadvance.mpvex.shiroikuma.sk.m3

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import app.marlboroadvance.mpvex.shiroikuma.sk.SK_DISABLED
import app.marlboroadvance.mpvex.shiroikuma.sk.SkRole
import app.marlboroadvance.mpvex.shiroikuma.sk.SkUi
import app.marlboroadvance.mpvex.shiroikuma.sk.skPillWidth

// Material's filled and tonal icon buttons, under their own names: a round outlined pill with the
// icon inside, never a filled disc. A toggle icon button shows its state by the frame — thick and
// bright when on, thin and dim when off — so that it reads like a chip, not like a switch.

@Composable
private fun RoundPill(
    onClick: () -> Unit, modifier: Modifier, enabled: Boolean, main: Boolean, dim: Boolean,
    interactionSource: MutableInteractionSource?, role: Role, content: @Composable () -> Unit,
) {
    val source = interactionSource ?: remember { MutableInteractionSource() }
    val ink = SkUi.color(if (dim) SkRole.CHIP_OFF else SkRole.ICON_BUTTON)
    Box(
        modifier.size(40.dp).alpha(if (enabled) 1f else SK_DISABLED).clip(CircleShape)
            .background(SkUi.color(SkRole.PILL_GROUND))
            .border(skPillWidth(main), if (dim) ink else SkUi.color(SkRole.PILL_FRAME), CircleShape)
            .clickable(interactionSource = source, indication = ripple(), enabled = enabled, role = role, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { CompositionLocalProvider(LocalContentColor provides ink) { content() } }
}

@Composable
fun FilledIconButton(
    onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, shape: Shape? = null, colors: Any? = null,
    interactionSource: MutableInteractionSource? = null, content: @Composable () -> Unit,
) = RoundPill(onClick, modifier, enabled, main = false, dim = false, interactionSource, Role.Button, content)

@Composable
fun FilledTonalIconButton(
    onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, shape: Shape? = null, colors: Any? = null,
    interactionSource: MutableInteractionSource? = null, content: @Composable () -> Unit,
) = RoundPill(onClick, modifier, enabled, main = false, dim = false, interactionSource, Role.Button, content)

@Composable
fun OutlinedIconButton(
    onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, shape: Shape? = null, colors: Any? = null,
    border: Any? = null, interactionSource: MutableInteractionSource? = null, content: @Composable () -> Unit,
) = RoundPill(onClick, modifier, enabled, main = false, dim = false, interactionSource, Role.Button, content)

@Composable
fun IconToggleButton(
    checked: Boolean, onCheckedChange: (Boolean) -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true,
    colors: Any? = null, interactionSource: MutableInteractionSource? = null, content: @Composable () -> Unit,
) = RoundPill({ onCheckedChange(!checked) }, modifier, enabled, main = checked, dim = !checked, interactionSource, Role.Checkbox, content)
