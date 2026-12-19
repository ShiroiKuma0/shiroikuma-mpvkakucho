package app.marlboroadvance.mpvex.ui.player.controls.components.panels

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AlignVerticalCenter
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.EditOff
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.marlboroadvance.mpvex.R
import app.marlboroadvance.mpvex.preferences.SubtitlesPreferences
import app.marlboroadvance.mpvex.preferences.preference.deleteAndGet
import app.marlboroadvance.mpvex.presentation.components.ExpandableCard
import app.marlboroadvance.mpvex.presentation.components.SliderItem
import app.marlboroadvance.mpvex.shiroikuma.sk.SkActionPill
import app.marlboroadvance.mpvex.shiroikuma.sk.SkRole
import app.marlboroadvance.mpvex.shiroikuma.sk.SkSwitchRow
import app.marlboroadvance.mpvex.shiroikuma.sk.SkUi
import app.marlboroadvance.mpvex.ui.player.controls.CARDS_MAX_WIDTH
import app.marlboroadvance.mpvex.ui.player.controls.components.sheets.toFixed
import app.marlboroadvance.mpvex.ui.player.controls.panelCardsColors
import `is`.xyz.mpv.MPVLib
import org.koin.compose.koinInject

@Composable
fun SubtitlesMiscellaneousCard(modifier: Modifier = Modifier) {
  val preferences = koinInject<SubtitlesPreferences>()
  var isExpanded by remember { mutableStateOf(true) }
  ExpandableCard(
    isExpanded,
    title = {
      SkCardTitle(
        stringResource(R.string.player_sheets_sub_misc_card_title),
        Icons.Default.Tune,
        SkUi.color(SkRole.ICON_CONTACT),
      )
    },
    onExpand = { isExpanded = !isExpanded },
    modifier.widthIn(max = CARDS_MAX_WIDTH),
    colors = panelCardsColors(),
  ) {
    // shiroikuma fork: the two switches are the house switch rows (outlined switch, coloured icon,
    // tight), the sliders the house slider rows, and Reset a red-framed pill.
    Column {
      var overrideAssSubs by remember {
        mutableStateOf(MPVLib.getPropertyString("sub-ass-override") == "force")
      }
      val setOverride: (Boolean) -> Unit = {
        overrideAssSubs = it
        preferences.overrideAssSubs.set(it)
        MPVLib.setPropertyString("sub-ass-override", if (it) "force" else "scale")
        MPVLib.setPropertyString("secondary-sub-ass-override", if (it) "force" else "scale")
      }
      SkSwitchRow(
        on = overrideAssSubs,
        onToggle = { setOverride(!overrideAssSubs) },
        modifier = Modifier.padding(end = 12.dp),
      ) {
        SkRowIcon(Icons.Default.EditNote, SkRole.ICON_BLOCK)
        Text(
          stringResource(R.string.player_sheets_sub_override_ass),
          color = SkUi.color(SkRole.PANEL_TEXT),
          fontSize = 14.sp,
        )
      }
      var scaleByWindow by remember {
        mutableStateOf(MPVLib.getPropertyString("sub-scale-by-window") == "yes")
      }
      val setScaleByWindow: (Boolean) -> Unit = {
        scaleByWindow = it
        preferences.scaleByWindow.set(it)
        val value = if (it) "yes" else "no"
        MPVLib.setPropertyString("sub-scale-by-window", value)
        MPVLib.setPropertyString("sub-use-margins", value)
      }
      SkSwitchRow(
        on = scaleByWindow,
        onToggle = { setScaleByWindow(!scaleByWindow) },
        modifier = Modifier.padding(end = 12.dp),
      ) {
        SkRowIcon(Icons.Default.AspectRatio, SkRole.ICON_SHARE)
        Column(Modifier.weight(1f)) {
          Text(
            stringResource(R.string.player_sheets_sub_scale_by_window),
            color = SkUi.color(SkRole.PANEL_TEXT),
            fontSize = 14.sp,
          )
          Text(
            stringResource(R.string.player_sheets_sub_scale_by_window_summary),
            color = SkUi.color(SkRole.TEXT_NOTE),
            fontSize = 12.sp,
          )
        }
      }
      val subScale by MPVLib.propFloat["sub-scale"].collectAsState()
      val subPos by MPVLib.propInt["sub-pos"].collectAsState()
      SliderItem(
        label = stringResource(R.string.player_sheets_sub_scale),
        value = subScale ?: preferences.subScale.get(),
        valueText = (subScale ?: preferences.subScale.get()).toFixed(2).toString(),
        onChange = {
          preferences.subScale.set(it)
          MPVLib.setPropertyFloat("sub-scale", it)
        },
        max = 5f,
        icon = { SkRowIcon(Icons.Default.FormatSize, SkRole.ICON_CONTACT) },
      )
      SliderItem(
        label = stringResource(R.string.player_sheets_sub_position),
        value = subPos ?: preferences.subPos.get(),
        valueText = (subPos ?: preferences.subPos.get()).toString(),
        onChange = {
          preferences.subPos.set(it)
          MPVLib.setPropertyInt("sub-pos", it)
        },
        max = 150,
        icon = { SkRowIcon(Icons.Default.AlignVerticalCenter, SkRole.ICON_MESSAGE) },
      )
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 3.dp),
        horizontalArrangement = Arrangement.End,
      ) {
        SkActionPill(
          label = stringResource(R.string.generic_reset),
          icon = Icons.Default.EditOff,
          tint = SkUi.color(SkRole.ICON_DELETE),
          destructive = true,
        ) {
          preferences.subPos.deleteAndGet().let {
            MPVLib.setPropertyInt("sub-pos", it)
          }
          preferences.subScale.deleteAndGet().let {
            MPVLib.setPropertyFloat("sub-scale", it)
          }
          val defaultOverride = preferences.overrideAssSubs.deleteAndGet()
          overrideAssSubs = defaultOverride
          MPVLib.setPropertyString("sub-ass-override", if (defaultOverride) "force" else "scale")
          MPVLib.setPropertyString("secondary-sub-ass-override", if (defaultOverride) "force" else "scale")
          val defaultScaleByWindow = preferences.scaleByWindow.deleteAndGet()
          scaleByWindow = defaultScaleByWindow
          val scaleValue = if (defaultScaleByWindow) "yes" else "no"
          MPVLib.setPropertyString("sub-scale-by-window", scaleValue)
          MPVLib.setPropertyString("sub-use-margins", scaleValue)
        }
      }
    }
  }
}
