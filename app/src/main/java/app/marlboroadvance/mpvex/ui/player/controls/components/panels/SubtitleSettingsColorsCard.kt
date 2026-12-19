package app.marlboroadvance.mpvex.ui.player.controls.components.panels

import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Colorize
import androidx.compose.material.icons.filled.FormatColorReset
import androidx.compose.material.icons.filled.Opacity
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.alpha
import androidx.core.graphics.blue
import androidx.core.graphics.green
import androidx.core.graphics.red
import androidx.core.graphics.toColorInt
import app.marlboroadvance.mpvex.R
import app.marlboroadvance.mpvex.preferences.SubtitlesPreferences
import app.marlboroadvance.mpvex.preferences.preference.Preference
import app.marlboroadvance.mpvex.preferences.preference.deleteAndGet
import app.marlboroadvance.mpvex.presentation.components.ExpandableCard
import app.marlboroadvance.mpvex.presentation.components.SliderItem
import app.marlboroadvance.mpvex.shiroikuma.sk.SkActionPill
import app.marlboroadvance.mpvex.shiroikuma.sk.SkRole
import app.marlboroadvance.mpvex.shiroikuma.sk.SkSwatch
import app.marlboroadvance.mpvex.shiroikuma.sk.SkUi
import app.marlboroadvance.mpvex.shiroikuma.sk.skPillFrame
import app.marlboroadvance.mpvex.shiroikuma.sk.skPillShape
import app.marlboroadvance.mpvex.ui.player.controls.CARDS_MAX_WIDTH
import app.marlboroadvance.mpvex.ui.player.controls.panelCardsColors
import `is`.xyz.mpv.MPVLib
import org.koin.compose.koinInject

@Composable
fun SubtitleSettingsColorsCard(modifier: Modifier = Modifier) {
  val preferences = koinInject<SubtitlesPreferences>()
  var isExpanded by remember { mutableStateOf(true) }
  ExpandableCard(
    isExpanded = isExpanded,
    onExpand = { isExpanded = !isExpanded },
    title = {
      SkCardTitle(
        stringResource(R.string.player_sheets_sub_colors_card_title),
        Icons.Default.Palette,
        SkUi.color(SkRole.ICON_SHARE),
      )
    },
    modifier = modifier.widthIn(max = CARDS_MAX_WIDTH),
    colors = panelCardsColors(),
  ) {
    Column {
      var currentColorType by remember { mutableStateOf(SubColorType.Text) }
      var currentColor by remember { mutableIntStateOf(getCurrentMPVColor(currentColorType)) }
      LaunchedEffect(currentColorType) {
        currentColor = getCurrentMPVColor(currentColorType)
      }
      // shiroikuma fork: the three colours are pills, each with a swatch of its present colour; the
      // colour being edited is shown large at the right, and Reset is a red-framed pill. The pills
      // scroll in a row of their own so that Reset is never cut off.
      Row(
        Modifier
          .fillMaxWidth()
          .padding(horizontal = 12.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          Modifier
            .weight(1f)
            .horizontalScroll(rememberScrollState()),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          SubColorType.entries.forEach { type ->
            // The swatch of the colour being edited follows the sliders at once; the others are read from mpv.
            val swatch = if (type == currentColorType) currentColor else getCurrentMPVColor(type)
            SubColorChip(
              label = stringResource(type.titleRes),
              color = Color(swatch),
              chosen = currentColorType == type,
              onClick = { currentColorType = type },
            )
          }
        }
        Spacer(Modifier.width(8.dp))
        SkSwatch(Color(currentColor), size = 30.dp)
        Spacer(Modifier.width(8.dp))
        SkActionPill(
          label = stringResource(R.string.generic_reset),
          icon = Icons.Default.FormatColorReset,
          tint = SkUi.color(SkRole.ICON_DELETE),
          destructive = true,
        ) {
          resetColors(preferences, currentColorType)
          currentColor = getCurrentMPVColor(currentColorType)
        }
      }
      SubtitlesColorPicker(
        currentColor,
        onColorChange = {
          currentColor = it
          currentColorType.preference(preferences).set(it)
          MPVLib.setPropertyString(currentColorType.property, it.toColorHexString())
        },
      )
    }
  }
}

/** One of the three colours (text, outline, background): a chip with a small swatch of its present colour; chosen = thick and bold. */
@Composable
private fun SubColorChip(
  label: String,
  color: Color,
  chosen: Boolean,
  onClick: () -> Unit,
) {
  val shape = skPillShape()
  Row(
    Modifier
      .clip(shape)
      .skPillFrame(chosen, SkUi.color(if (chosen) SkRole.CHIP_ON else SkRole.CHIP_OFF), shape)
      .clickable(role = Role.Tab, onClick = onClick)
      .heightIn(min = 32.dp)
      .padding(start = 8.dp, end = 12.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    SkSwatch(color, size = 16.dp)
    Spacer(Modifier.width(6.dp))
    Text(
      label,
      color = SkUi.color(SkRole.PANEL_TEXT),
      fontSize = 14.sp,
      fontWeight = if (chosen) FontWeight.Bold else FontWeight.Normal,
      maxLines = 1,
    )
  }
}

fun Int.copyAsArgb(
  alpha: Int = this.alpha,
  red: Int = this.red,
  green: Int = this.green,
  blue: Int = this.blue,
) = (alpha shl 24) or (red shl 16) or (green shl 8) or blue

@OptIn(ExperimentalStdlibApi::class)
fun Int.toColorHexString() = "#" + this.toHexString().uppercase()

enum class SubColorType(
  @StringRes val titleRes: Int,
  val property: String,
  val preference: (SubtitlesPreferences) -> Preference<Int>,
) {
  Text(
    R.string.player_sheets_subtitles_color_text,
    "sub-color",
    preference = SubtitlesPreferences::textColor,
  ),
  Border(
    R.string.player_sheets_subtitles_color_border,
    "sub-border-color",
    preference = SubtitlesPreferences::borderColor,
  ),
  Background(
    R.string.player_sheets_subtitles_color_background,
    "sub-back-color",
    preference = SubtitlesPreferences::backgroundColor,
  ),
}

fun resetColors(
  preferences: SubtitlesPreferences,
  type: SubColorType,
) {
  when (type) {
    SubColorType.Text -> {
      MPVLib.setPropertyString("sub-color", preferences.textColor.deleteAndGet().toColorHexString())
    }

    SubColorType.Border -> {
      MPVLib.setPropertyString("sub-border-color", preferences.borderColor.deleteAndGet().toColorHexString())
    }

    SubColorType.Background -> {
      MPVLib.setPropertyString("sub-back-color", preferences.backgroundColor.deleteAndGet().toColorHexString())
    }
  }
}

val getCurrentMPVColor: (SubColorType) -> Int = {
  MPVLib.getPropertyString(it.property)?.uppercase()?.toColorInt() ?: 0xFFFFFFFF.toInt()
}

@Composable
fun SubtitlesColorPicker(
  color: Int,
  onColorChange: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  // shiroikuma fork: each channel's slider and value are drawn in the channel's own colour (the
  // UI page's red, green and blue icon roles); opacity keeps the slider roles. Label and value
  // share one line above the slider — no wide label column any more.
  Column(modifier) {
    SliderItem(
      stringResource(R.string.player_sheets_sub_color_red),
      color.red,
      color.red.toString(),
      onChange = { onColorChange(color.copyAsArgb(red = it)) },
      max = 255,
      accent = SkUi.color(SkRole.ICON_DELETE),
      icon = { SkRowIcon(Icons.Default.Colorize, SkRole.ICON_DELETE) },
    )

    SliderItem(
      stringResource(R.string.player_sheets_sub_color_green),
      color.green,
      color.green.toString(),
      onChange = { onColorChange(color.copyAsArgb(green = it)) },
      max = 255,
      accent = SkUi.color(SkRole.ICON_CALL),
      icon = { SkRowIcon(Icons.Default.Colorize, SkRole.ICON_CALL) },
    )

    SliderItem(
      stringResource(R.string.player_sheets_sub_color_blue),
      color.blue,
      color.blue.toString(),
      onChange = { onColorChange(color.copyAsArgb(blue = it)) },
      max = 255,
      accent = SkUi.color(SkRole.ICON_MESSAGE),
      icon = { SkRowIcon(Icons.Default.Colorize, SkRole.ICON_MESSAGE) },
    )

    SliderItem(
      stringResource(R.string.player_sheets_sub_color_alpha),
      color.alpha,
      color.alpha.toString(),
      onChange = { onColorChange(color.copyAsArgb(alpha = it)) },
      max = 255,
      icon = { SkRowIcon(Icons.Default.Opacity, SkRole.ICON_VIEW) },
    )
  }
}
