package app.marlboroadvance.mpvex.ui.player.controls.components.panels

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Brightness6
import androidx.compose.material.icons.filled.Contrast
import androidx.compose.material.icons.filled.Deblur
import androidx.compose.material.icons.filled.Exposure
import androidx.compose.material.icons.filled.InvertColors
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import app.marlboroadvance.mpvex.preferences.DecoderPreferences
import app.marlboroadvance.mpvex.preferences.preference.collectAsState
import app.marlboroadvance.mpvex.preferences.preference.deleteAndGet
import app.marlboroadvance.mpvex.presentation.components.ExpandableCard
import app.marlboroadvance.mpvex.presentation.components.SliderItem
import app.marlboroadvance.mpvex.shiroikuma.sk.SkActionPill
import app.marlboroadvance.mpvex.shiroikuma.sk.SkRole
import app.marlboroadvance.mpvex.shiroikuma.sk.SkUi
import app.marlboroadvance.mpvex.ui.player.VideoFilters
import app.marlboroadvance.mpvex.ui.player.controls.CARDS_MAX_WIDTH
import app.marlboroadvance.mpvex.ui.player.controls.panelCardsColors
import `is`.xyz.mpv.MPVLib
import org.koin.compose.koinInject

@Composable
fun VideoSettingsFiltersCard(modifier: Modifier = Modifier) {
  val decoderPreferences = koinInject<DecoderPreferences>()
  var isExpanded by remember { mutableStateOf(true) }

  ExpandableCard(
    isExpanded = isExpanded,
    onExpand = { isExpanded = !isExpanded },
    title = {
      SkCardTitle(
        stringResource(R.string.player_sheets_filters_title),
        Icons.Default.Tune,
        SkUi.color(SkRole.ICON_CONTACT),
      )
    },
    colors = panelCardsColors(),
    modifier = modifier.widthIn(max = CARDS_MAX_WIDTH),
  ) {
    // shiroikuma fork: Reset is a red-framed pill at the right, every filter a house slider row
    // with an icon coloured by what it changes, and the warning a small note with its icon.
    Column {
      Row(
        Modifier
          .fillMaxWidth()
          .padding(horizontal = 12.dp, vertical = 3.dp),
        horizontalArrangement = Arrangement.End,
      ) {
        SkActionPill(
          label = stringResource(id = R.string.generic_reset),
          icon = Icons.Default.RestartAlt,
          tint = SkUi.color(SkRole.ICON_DELETE),
          destructive = true,
        ) {
          VideoFilters.entries.forEach {
            MPVLib.setPropertyInt(it.mpvProperty, it.preference(decoderPreferences).deleteAndGet())
          }
        }
      }

      VideoFilters.entries.forEach { filter ->
        val value by filter.preference(decoderPreferences).collectAsState()
        SliderItem(
          label = stringResource(filter.titleRes),
          value = value,
          valueText = value.toString(),
          onChange = {
            filter.preference(decoderPreferences).set(it)
            MPVLib.setPropertyInt(filter.mpvProperty, it)
          },
          max = filter.max,
          min = filter.min,
          icon = {
            when (filter) {
              VideoFilters.BRIGHTNESS -> SkRowIcon(Icons.Default.Brightness6, SkRole.ICON_VIEW)
              VideoFilters.SATURATION -> SkRowIcon(Icons.Default.InvertColors, SkRole.ICON_BLOCK)
              VideoFilters.CONTRAST -> SkRowIcon(Icons.Default.Contrast, SkRole.ICON_CONTACT)
              VideoFilters.GAMMA -> SkRowIcon(Icons.Default.Exposure, SkRole.ICON_SHARE)
              VideoFilters.HUE -> SkRowIcon(Icons.Default.Palette, SkRole.ICON_CALL)
              VideoFilters.SHARPNESS -> SkRowIcon(Icons.Default.Deblur, SkRole.ICON_MESSAGE)
            }
          },
        )
      }

      if (!decoderPreferences.gpuNext.get()) {
        Row(
          Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp),
          verticalAlignment = Alignment.Top,
        ) {
          SkRowIcon(Icons.Default.WarningAmber, SkRole.ICON_SHARE)
          Spacer(Modifier.width(8.dp))
          Text(
            text = stringResource(id = R.string.player_sheets_filters_warning),
            color = SkUi.color(SkRole.TEXT_NOTE),
            fontSize = 12.sp,
          )
        }
      }
    }
  }
}
