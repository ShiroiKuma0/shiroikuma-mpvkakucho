@file:Suppress("ktlint:standard:no-wildcard-imports")

package app.marlboroadvance.mpvex.ui.player.controls.components.panels

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Timer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import app.marlboroadvance.mpvex.R
import app.marlboroadvance.mpvex.preferences.AudioPreferences
import app.marlboroadvance.mpvex.shiroikuma.sk.SkRole
import app.marlboroadvance.mpvex.shiroikuma.sk.SkUi
import `is`.xyz.mpv.MPVLib
import org.koin.compose.koinInject
import kotlin.math.roundToInt

@Composable
fun AudioDelayPanel(
  onDismissRequest: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val preferences = koinInject<AudioPreferences>()
  
  DraggablePanel(
    modifier = modifier,
    header = {
      AudioDelayCardTitle(onClose = onDismissRequest)
    }
  ) {
    val delay by MPVLib.propDouble["audio-delay"].collectAsState()
    val delayFloat by remember { derivedStateOf { (delay ?: 0.0).toFloat() } }

    DelayCard(
      delay = delayFloat,
      onDelayChange = {
        val delayInSeconds = it.toDouble()
        MPVLib.setPropertyDouble("audio-delay", delayInSeconds)
      },
      onApply = { preferences.defaultAudioDelay.set((delayFloat * 1000).roundToInt()) },
      onReset = { MPVLib.setPropertyDouble("audio-delay", 0.0) },
      delayType = DelayType.Audio,
    )
  }
}

// Ensure the AudioDelayPanel also uses the content version as DraggablePanel wraps it
@Composable
fun DelayCard(
    delay: Float,
    onDelayChange: (Float) -> Unit,
    onApply: () -> Unit,
    onReset: () -> Unit,
    delayType: DelayType,
) {
    DelayCardContent(
        delay = delay,
        onDelayChange = onDelayChange,
        onApply = onApply,
        onReset = onReset,
        delayType = delayType
    )
}

@Composable
fun AudioDelayCardTitle(
  onClose: () -> Unit,
  modifier: Modifier = Modifier,
) {
  // shiroikuma fork: the house title bar — coloured icon, bold title, round close pill.
  SkPanelTitleBar(
    title = stringResource(R.string.player_sheets_audio_delay_card_title),
    icon = Icons.Default.Timer,
    tint = SkUi.color(SkRole.PANEL_AUDIO),
    onClose = onClose,
    modifier = modifier,
  )
}
