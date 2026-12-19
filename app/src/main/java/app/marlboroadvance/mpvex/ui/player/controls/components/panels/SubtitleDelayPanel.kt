package app.marlboroadvance.mpvex.ui.player.controls.components.panels

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Hearing
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.marlboroadvance.mpvex.R
import app.marlboroadvance.mpvex.preferences.SubtitlesPreferences
import app.marlboroadvance.mpvex.presentation.components.OutlinedNumericChooser
import app.marlboroadvance.mpvex.shiroikuma.sk.SkPill
import app.marlboroadvance.mpvex.shiroikuma.sk.SkRole
import app.marlboroadvance.mpvex.shiroikuma.sk.SkUi
import `is`.xyz.mpv.MPVLib
import kotlinx.coroutines.delay
import org.koin.compose.koinInject
import kotlin.math.roundToInt

@Composable
fun SubtitleDelayPanel(
  onDismissRequest: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val preferences = koinInject<SubtitlesPreferences>()

  DraggablePanel(
    modifier = modifier,
    header = {
      SubtitleDelayTitle(onClose = onDismissRequest)
    }
  ) {
    val delay by MPVLib.propDouble["sub-delay"].collectAsState()
    val delayFloat by remember { derivedStateOf { (delay ?: 0.0).toFloat() } }
    val speed by MPVLib.propDouble["sub-speed"].collectAsState()
    val speedFloat by remember { derivedStateOf { (speed ?: 1.0).toFloat() } }
    
    // We unwrap the card content here because DraggablePanel already provides the card
    SubtitleDelayCardContent(
      delay = delayFloat,
      onDelayChange = {
        MPVLib.setPropertyDouble("sub-delay", it.toDouble())
      },
      speed = speedFloat,
      onSpeedChange = { MPVLib.setPropertyDouble("sub-speed", it.toDouble()) },
      onApply = {
        preferences.defaultSubDelay.set((delayFloat * 1000).roundToInt())
        val currentSpeed = speed ?: 1.0
        if (currentSpeed in 0.1..10.0) preferences.defaultSubSpeed.set(currentSpeed.toFloat())
      },
      onReset = {
        MPVLib.setPropertyDouble("sub-delay", preferences.defaultSubDelay.get() / 1000.0)
        MPVLib.setPropertyDouble("sub-speed", preferences.defaultSubSpeed.get().toDouble())
      },
    )
  }
}

// Extracted content to avoid nested cards since DraggablePanel has a Card
@Composable
private fun SubtitleDelayCardContent(
  delay: Float,
  onDelayChange: (Float) -> Unit,
  speed: Float,
  onSpeedChange: (Float) -> Unit,
  onApply: () -> Unit,
  onReset: () -> Unit,
) {
    DelayCardContent(
      delay = delay,
      onDelayChange = onDelayChange,
      onApply = onApply,
      onReset = onReset,
      delayType = DelayType.Subtitle,
      extraSettings = {
        OutlinedNumericChooser(
          label = { Text(stringResource(R.string.player_sheets_sub_delay_card_speed)) },
          value = speed,
          onChange = onSpeedChange,
          max = 10f,
          step = 0.01f,
          min = 0.1f,
          increaseIcon = Icons.Filled.Add,
          decreaseIcon = Icons.Filled.Remove,
          valueFormatter = { "%.2f".format(it) }
        )
      }
    )
}

@Suppress("LambdaParameterInRestartableEffect") 
@Composable
fun DelayCardContent( // Renamed from DelayCard and removed the Card wrapper
  delay: Float,
  onDelayChange: (Float) -> Unit,
  onApply: () -> Unit,
  onReset: () -> Unit,
  delayType: DelayType,
  extraSettings: @Composable ColumnScope.() -> Unit = {},
) {
    // Note: verticalScroll is now handled by DraggablePanel
    Column(
       Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
       verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
       OutlinedNumericChooser(
         label = { Text(stringResource(R.string.player_sheets_sub_delay_card_delay)) },
         value = delay,
         onChange = onDelayChange,
         step = 0.1f,
         min = Float.NEGATIVE_INFINITY,
         max = Float.POSITIVE_INFINITY,
         suffix = { Text("s") },
         increaseIcon = Icons.Filled.Add,
         decreaseIcon = Icons.Filled.Remove,
         valueFormatter = { "%.1f".format(it) }
       )
       Column(
         modifier = Modifier.animateContentSize(),
       ) { extraSettings() }
       // true (heard -> spotted), false (spotted -> heard)
       var isDirectionPositive by remember { mutableStateOf<Boolean?>(null) }
       Row(
         horizontalArrangement = Arrangement.spacedBy(8.dp),
         verticalAlignment = Alignment.CenterVertically,
       ) {
         var timerStart by remember { mutableStateOf<Long?>(null) }
         var finalDelay by remember { mutableStateOf(delay) }
         LaunchedEffect(isDirectionPositive) {
           if (isDirectionPositive == null) {
             onDelayChange(finalDelay)
             return@LaunchedEffect
           }
           finalDelay = delay
           val startTime = System.currentTimeMillis()
           timerStart = startTime
           val startingDelay: Float = finalDelay
           while (isDirectionPositive != null && timerStart != null) {
             val elapsed = System.currentTimeMillis() - startTime
             val direction = isDirectionPositive ?: break
             finalDelay = startingDelay + (if (direction) elapsed / 1000f else -elapsed / 1000f)
             // Arbitrary delay of 20ms
             delay(20)
           }
         }
         // shiroikuma fork: the two timing buttons are house pills with their coloured icons.
         SkPill(
           label = stringResource(
             if (delayType == DelayType.Audio) {
               R.string.player_sheets_sub_delay_audio_sound_heard
             } else {
               R.string.player_sheets_sub_delay_subtitle_voice_heard
             },
           ),
           modifier = Modifier.weight(1f),
           icon = Icons.Default.Hearing,
           iconTint = SkUi.color(SkRole.ICON_CALL),
           enabled = isDirectionPositive != (delayType == DelayType.Audio),
           fillWidth = true,
           textSize = 14.sp,
           onClick = {
             isDirectionPositive = if (isDirectionPositive == null) delayType == DelayType.Audio else null
           },
         )
         SkPill(
           label = stringResource(
             if (delayType == DelayType.Audio) {
               R.string.player_sheets_sub_delay_sound_sound_spotted
             } else {
               R.string.player_sheets_sub_delay_subtitle_text_seen
             },
           ),
           modifier = Modifier.weight(1f),
           icon = Icons.Default.Visibility,
           iconTint = SkUi.color(SkRole.ICON_CONTACT),
           enabled = isDirectionPositive != (delayType == DelayType.Subtitle),
           fillWidth = true,
           textSize = 14.sp,
           onClick = {
             isDirectionPositive = if (isDirectionPositive == null) delayType != DelayType.Audio else null
           },
         )
       }
       Row(
         horizontalArrangement = Arrangement.spacedBy(8.dp),
         verticalAlignment = Alignment.CenterVertically,
       ) {
         SkPill(
           label = stringResource(R.string.player_sheets_delay_set_as_default),
           modifier = Modifier.weight(1f),
           main = true,
           icon = Icons.Default.Save,
           iconTint = SkUi.color(SkRole.ICON_CALL),
           enabled = isDirectionPositive == null,
           fillWidth = true,
           textSize = 14.sp,
           onClick = onApply,
         )
         SkPill(
           label = stringResource(R.string.generic_reset),
           icon = Icons.Default.Refresh,
           iconTint = SkUi.color(SkRole.ICON_DELETE),
           destructive = true,
           enabled = isDirectionPositive == null,
           textSize = 14.sp,
           onClick = onReset,
         )
       }
    }
}

@Composable
fun SubtitleDelayTitle(
  onClose: () -> Unit,
  modifier: Modifier = Modifier,
) {
  SkPanelTitleBar(
    title = stringResource(R.string.player_sheets_sub_delay_card_title),
    icon = Icons.Default.Timer,
    tint = SkUi.color(SkRole.PANEL_SUBTITLES),
    onClose = onClose,
    modifier = modifier,
  )
}

enum class DelayType {
  Audio,
  Subtitle,
}
