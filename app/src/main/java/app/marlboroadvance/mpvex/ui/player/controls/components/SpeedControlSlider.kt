package app.marlboroadvance.mpvex.ui.player.controls.components

import androidx.compose.ui.res.stringResource
import app.marlboroadvance.mpvex.R
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.marlboroadvance.mpvex.shiroikuma.sk.SkRole
import app.marlboroadvance.mpvex.shiroikuma.sk.SkUi
import app.marlboroadvance.mpvex.ui.theme.spacing
import kotlinx.coroutines.delay

/**
 * A compact speed control display that shows available speed options (0.25x to 4x)
 * with an indicator showing the current speed. Styled to match the zoom overlay.
 *
 * @param currentSpeed The current playback speed (0.25f to 4.0f)
 * @param modifier Optional modifier for the container
 */
@Composable
fun SpeedControlSlider(
  currentSpeed: Float,
  modifier: Modifier = Modifier,
) {
  // Speed presets from 0.25x to 4x
  val speedPresets = listOf(0.25f, 0.5f, 1.0f, 1.5f, 2.0f, 2.5f, 3.0f, 4.0f)
  
  // Find the index of current speed in presets
  val currentIndex = speedPresets.indexOfFirst { 
    kotlin.math.abs(it - currentSpeed) < 0.05f 
  }.coerceIn(0, speedPresets.size - 1)
  
  val primaryColor = SkUi.color(SkRole.SLIDER_ACTIVE)
  val onSurfaceColor = SkUi.color(SkRole.PANEL_TEXT)
  val trackColor = SkUi.color(SkRole.SLIDER_TRACK)
  // Use a Surface with less rounded corners instead of CircleShape
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = SkUi.color(SkRole.PANEL_GROUND),
    contentColor = SkUi.color(SkRole.PANEL_TEXT),
    tonalElevation = 0.dp,
    shadowElevation = 0.dp,
    border = BorderStroke(1.25.dp, SkUi.color(SkRole.PANEL_FRAME)),
    modifier = modifier.animateContentSize(),
  ) {
    Box(
      modifier = Modifier.padding(
        vertical = 5.dp,
        horizontal = 12.dp,
      ),
      contentAlignment = Alignment.Center,
    ) {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp),
      ) {
            // Speed labels - compact version
            Row(
              modifier = Modifier.width(280.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              speedPresets.forEach { speed ->
                val isCurrentSpeed = kotlin.math.abs(currentSpeed - speed) < 0.05f
                Text(
                  text = "${speed.format()}x",
                  fontSize = if (isCurrentSpeed) 13.sp else 10.sp,
                  fontWeight = if (isCurrentSpeed) FontWeight.Bold else FontWeight.Normal,
                  color = if (isCurrentSpeed) {
                    primaryColor
                  } else {
                    onSurfaceColor.copy(alpha = 0.7f)
                  },
                )
              }
            }
            
            // Compact slider track
            Canvas(
              modifier = Modifier
                .width(280.dp)
                .height(3.dp),
            ) {
              val trackWidth = size.width
              val trackHeight = 3.dp.toPx()
              val centerY = size.height / 2
              val segmentWidth = trackWidth / (speedPresets.size - 1)
              
              // Background track
              drawLine(
                color = trackColor,
                start = Offset(0f, centerY),
                end = Offset(trackWidth, centerY),
                strokeWidth = trackHeight,
                cap = StrokeCap.Round,
              )
              
              // Progress track (filled portion up to current speed)
              val progressX = currentIndex * segmentWidth
              drawLine(
                color = primaryColor,
                start = Offset(0f, centerY),
                end = Offset(progressX, centerY),
                strokeWidth = trackHeight,
                cap = StrokeCap.Round,
              )
              
              // Draw tick marks for each speed preset
              speedPresets.forEachIndexed { index, _ ->
                val tickX = index * segmentWidth
                drawCircle(
                  color = if (index <= currentIndex) {
                    primaryColor
                  } else {
                    onSurfaceColor.copy(alpha = 0.7f)
                  },
                  radius = 2.5.dp.toPx(),
                  center = Offset(tickX, centerY),
                )
              }
            }
        
        // Current speed display
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.Center,
        ) {
          Icon(
            imageVector = Icons.Filled.FastForward,
            contentDescription = null,
            tint = SkUi.color(SkRole.ICON_CALL),
            modifier = Modifier.size(16.dp),
          )
          Text(
            text = stringResource(R.string.fork_player_speed_playing, currentSpeed.format()),
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.bodyLarge,
            color = SkUi.color(SkRole.PANEL_TITLE),
            modifier = Modifier.padding(start = 4.dp),
          )
        }
      }
    }
  }
}

/**
 * A compact speed indicator that shows just the icon and speed value.
 * Used when dynamic speed overlay is collapsed or disabled.
 *
 * @param currentSpeed The current playback speed
 * @param modifier Optional modifier for the container
 */
@Composable
fun CompactSpeedIndicator(
  currentSpeed: Float,
  modifier: Modifier = Modifier,
) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.Center,
    modifier = modifier
      .background(
        color = SkUi.color(SkRole.PANEL_GROUND),
        shape = RoundedCornerShape(100.dp)
      )
      .border(
        BorderStroke(1.25.dp, SkUi.color(SkRole.PANEL_FRAME)),
        shape = RoundedCornerShape(100.dp)
      )
      .padding(horizontal = 12.dp, vertical = 5.dp)
  ) {
    Icon(
      imageVector = Icons.Filled.FastForward,
      contentDescription = null,
      modifier = Modifier.size(16.dp),
      tint = SkUi.color(SkRole.ICON_CALL),
    )
    Text(
      text = "${currentSpeed.format()}x",
      fontSize = 14.sp,
      fontWeight = FontWeight.Bold,
      style = MaterialTheme.typography.bodyLarge,
      modifier = Modifier.padding(start = 4.dp),
      color = SkUi.color(SkRole.PANEL_TITLE),
    )
  }
}

/**
 * Format float speed value to display with minimal decimal places
 */
private fun Float.format(): String {
  return when {
    this % 1.0f == 0.0f -> this.toInt().toString()
    else -> String.format("%.2f", this).trimEnd('0').trimEnd('.')
  }
}
