package app.marlboroadvance.mpvex.shiroikuma.sk

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.VerticalAlignBottom
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import app.marlboroadvance.mpvex.R
import app.marlboroadvance.mpvex.preferences.GesturePreferences
import app.marlboroadvance.mpvex.preferences.preference.collectAsState
import org.koin.compose.koinInject

/** What the search finds of the tap settings in the section "Player". */
internal val playerTapRows: List<SkRow> = listOf(
    skRow(R.string.sk_tap_controls, R.string.sk_tap_controls_note),
    skRow(R.string.sk_tap_playback, R.string.sk_tap_playback_note),
    skRow(R.string.sk_tap_zone, R.string.sk_tap_zone_note),
)

/** What a single tap on the video does: show the controls, pause and resume, or both. */
@Composable
internal fun PlayerTapRows() {
    val prefs = koinInject<GesturePreferences>()
    val controls by prefs.tapShowsControls.collectAsState()
    val playback by prefs.tapTogglesPlayback.collectAsState()
    SubHeader(stringResource(R.string.sk_tap_heading))
    ToggleRow(stringResource(R.string.sk_tap_controls), controls, stringResource(R.string.sk_tap_controls_note), level = 2, icon = Icons.Rounded.TouchApp) {
        prefs.tapShowsControls.set(it)
    }
    ToggleRow(stringResource(R.string.sk_tap_playback), playback, stringResource(R.string.sk_tap_playback_note), level = 2, icon = Icons.Rounded.PlayCircle, tint = SkRole.ICON_CALL) {
        prefs.tapTogglesPlayback.set(it)
    }
    val zone by prefs.tapControlsOnlyZone.collectAsState()
    val off = stringResource(R.string.sk_tap_zone_off)
    NumberRow(
        stringResource(R.string.sk_tap_zone), zone, 20, 0, 50, 5, { if (it == 0) off else "$it %" }, level = 2,
        icon = Icons.Rounded.VerticalAlignBottom, tint = SkRole.ICON_CONTACT, description = stringResource(R.string.sk_tap_zone_note),
        onReset = { prefs.tapControlsOnlyZone.set(20) },
    ) { prefs.tapControlsOnlyZone.set(it) }
}
