package app.marlboroadvance.mpvex.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import app.marlboroadvance.mpvex.shiroikuma.sk.m3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.marlboroadvance.mpvex.shiroikuma.sk.LocalSkSliderAccent
import app.marlboroadvance.mpvex.shiroikuma.sk.SkRole
import app.marlboroadvance.mpvex.shiroikuma.sk.SkUi
import app.marlboroadvance.mpvex.ui.theme.spacing

@Composable
fun SliderItem(
  label: String,
  value: Int,
  valueText: String,
  onChange: (Int) -> Unit,
  max: Int,
  modifier: Modifier = Modifier,
  min: Int = 0,
  // shiroikuma fork: the colour of this slider and its value (a colour picker's red, green, blue);
  // null = whatever LocalSkSliderAccent says, else the slider roles.
  accent: Color? = null,
  icon: @Composable () -> Unit = {},
) {
  val haptic = LocalHapticFeedback.current
  SkSliderRow(label, valueText, modifier, accent, icon) {
    Slider(
      value = value.toFloat(),
      onValueChange = {
        val newValue = it.toInt()
        if (newValue != value) {
          onChange(newValue)
          haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
      },
      modifier = Modifier.fillMaxWidth().height(SK_SLIDER_HEIGHT),
      valueRange = min.toFloat()..max.toFloat(),
      steps = max - min,
    )
  }
}

@Composable
fun SliderItem(
  label: String,
  value: Float,
  valueText: String,
  onChange: (Float) -> Unit,
  max: Float,
  modifier: Modifier = Modifier,
  steps: Int = 0,
  min: Float = 0f,
  accent: Color? = null,
  icon: @Composable () -> Unit = {},
) {
  val haptic = LocalHapticFeedback.current
  SkSliderRow(label, valueText, modifier, accent, icon) {
    Slider(
      value = value,
      onValueChange = {
        val newValue = it
        if (newValue != value) {
          onChange(newValue)
          haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
      },
      modifier = Modifier.fillMaxWidth().height(SK_SLIDER_HEIGHT),
      valueRange = min..max,
      steps = steps,
    )
  }
}

/** How tall the thin house slider is: room for its 20 dp thumb, nothing more. */
internal val SK_SLIDER_HEIGHT = 26.dp

/**
 * shiroikuma fork: the house slider row. The coloured icon, the label and the value share ONE line,
 * the thin slider sits directly below, and the row is only as tall as that (3 dp above and below).
 * Upstream gave the label a quarter of the row, so "Font size 76" broke in the middle of a word.
 * An [accent] colours the slider and the value; the icon slot is drawn in the icon role unless the
 * caller tints it itself.
 */
@Composable
internal fun SkSliderRow(
  label: String,
  valueText: String,
  modifier: Modifier,
  accent: Color?,
  icon: @Composable () -> Unit,
  slider: @Composable () -> Unit,
) {
  val sliderAccent = accent ?: LocalSkSliderAccent.current
  CompositionLocalProvider(LocalSkSliderAccent provides sliderAccent) {
    Column(
      modifier = modifier
        .fillMaxWidth()
        .padding(horizontal = 12.dp, vertical = 3.dp),
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        CompositionLocalProvider(LocalContentColor provides SkUi.color(SkRole.ICON_VIEW)) {
          Box(Modifier.sizeIn(maxWidth = 24.dp, maxHeight = 24.dp), contentAlignment = Alignment.Center) { icon() }
        }
        Spacer(Modifier.width(8.dp))
        Text(
          text = label,
          color = SkUi.color(SkRole.PANEL_TEXT),
          fontSize = 14.sp,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f),
        )
        Spacer(Modifier.width(8.dp))
        Text(
          valueText,
          color = sliderAccent ?: SkUi.color(SkRole.PANEL_TEXT),
          fontSize = 14.sp,
          fontWeight = FontWeight.Bold,
          maxLines = 1,
        )
      }
      slider()
    }
  }
}

@Composable
fun VerticalSliderItem(
  label: String,
  value: Int,
  valueText: String,
  onChange: (Int) -> Unit,
  max: Int,
  modifier: Modifier = Modifier,
  min: Int = 0,
  icon: @Composable () -> Unit = {},
) {
  val haptic = LocalHapticFeedback.current

  Column(
    modifier =
      modifier
        .fillMaxHeight()
        .padding(
          horizontal = MaterialTheme.spacing.medium,
          vertical = MaterialTheme.spacing.smaller,
        ),
    verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.larger),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    icon()
    VerticalSlider(
      value = value,
      min = min,
      max = max,
      onValueChange = {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        onChange(it)
      },
      modifier = Modifier.weight(1f),
    )
    Column {
      Text(
        text = label,
        style = MaterialTheme.typography.bodyMedium,
      )
      Text(valueText)
    }
  }
}

@Composable
fun VerticalSlider(
  value: Int,
  min: Int,
  max: Int,
  onValueChange: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  Slider(
    modifier =
      modifier
        .graphicsLayer {
          rotationZ = 270f
          transformOrigin = TransformOrigin(0f, 0f)
        }.layout { measurable, constraints ->
          val placeable =
            measurable.measure(
              Constraints(
                minWidth = constraints.minHeight,
                maxWidth = constraints.maxHeight,
                minHeight = constraints.minWidth,
                maxHeight = constraints.maxWidth,
              ),
            )
          layout(placeable.height, placeable.width) {
            placeable.place(-placeable.width, 0)
          }
        }.width(180.dp)
        .height(50.dp),
    value = value.toFloat(),
    valueRange = min.toFloat()..max.toFloat(),
    onValueChange = { onValueChange(it.toInt()) },
  )
}

@Preview
@Composable
private fun PreviewVerticalSliderItem() {
  VerticalSliderItem(
    "sex",
    1,
    "2",
    {},
    5,
  )
}
