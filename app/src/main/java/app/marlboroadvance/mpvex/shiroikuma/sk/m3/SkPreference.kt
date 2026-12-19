package app.marlboroadvance.mpvex.shiroikuma.sk.m3

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import app.marlboroadvance.mpvex.shiroikuma.sk.SkSwitch
import me.zhanghai.compose.preference.Preference

/**
 * The preference library's switch row, with the theme's outlined switch in place of Material's
 * filled one. Same name and parameters, so a settings screen switches over by its import alone;
 * the whole row toggles, as before.
 */
@Composable
fun SwitchPreference(
    value: Boolean,
    onValueChange: (Boolean) -> Unit,
    title: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: @Composable (() -> Unit)? = null,
    summary: @Composable (() -> Unit)? = null,
) = Preference(
    title = title,
    modifier = modifier,
    enabled = enabled,
    icon = icon,
    summary = summary,
    widgetContainer = { SkSwitch(value, null, enabled = enabled) },
    onClick = { onValueChange(!value) },
)
