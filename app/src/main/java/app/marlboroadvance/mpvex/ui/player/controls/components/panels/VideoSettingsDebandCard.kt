package app.marlboroadvance.mpvex.ui.player.controls.components.panels

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BlurOn
import androidx.compose.material.icons.filled.Gradient
import androidx.compose.material.icons.filled.Grain
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.NotInterested
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Tune
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.dp
import app.marlboroadvance.mpvex.R
import app.marlboroadvance.mpvex.preferences.DecoderPreferences
import app.marlboroadvance.mpvex.preferences.preference.collectAsState
import app.marlboroadvance.mpvex.preferences.preference.deleteAndGet
import app.marlboroadvance.mpvex.presentation.components.ExpandableCard
import app.marlboroadvance.mpvex.presentation.components.SliderItem
import app.marlboroadvance.mpvex.shiroikuma.sk.SkActionPill
import app.marlboroadvance.mpvex.shiroikuma.sk.SkChoiceChip
import app.marlboroadvance.mpvex.shiroikuma.sk.SkRole
import app.marlboroadvance.mpvex.shiroikuma.sk.SkUi
import app.marlboroadvance.mpvex.ui.player.DebandSettings
import app.marlboroadvance.mpvex.ui.player.Debanding
import app.marlboroadvance.mpvex.ui.player.controls.CARDS_MAX_WIDTH
import app.marlboroadvance.mpvex.ui.player.controls.panelCardsColors
import `is`.xyz.mpv.MPVLib
import org.koin.compose.koinInject

@Composable
fun VideoSettingsDebandCard(modifier: Modifier = Modifier) {
  val decoderPreferences = koinInject<DecoderPreferences>()
  val deband by decoderPreferences.debanding.collectAsState()
  var isExpanded by remember { mutableStateOf(true) }

  ExpandableCard(
    isExpanded,
    title = {
      SkCardTitle(
        stringResource(R.string.player_sheets_deband_title),
        Icons.Default.Gradient,
        SkUi.color(SkRole.ICON_MESSAGE),
      )
    },
    onExpand = { isExpanded = !isExpanded },
    modifier.widthIn(max = CARDS_MAX_WIDTH),
    colors = panelCardsColors(),
  ) {
    // shiroikuma fork: the three modes are the house choice chips, each with its icon and name
    // (chosen = thick frame and bold), Reset a red-framed pill, every setting a house slider row.
    Column {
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
          Debanding.entries.forEach {
            SkChoiceChip(
              label = stringResource(it.titleRes),
              chosen = deband == it,
              icon = when (it) {
                Debanding.None -> Icons.Default.NotInterested
                Debanding.CPU -> Icons.Default.Memory
                Debanding.GPU -> ImageVector.vectorResource(R.drawable.expansion_card)
              },
              tint = SkUi.color(
                when (it) {
                  Debanding.None -> SkRole.ICON_DELETE
                  Debanding.CPU -> SkRole.ICON_CALL
                  Debanding.GPU -> SkRole.ICON_SHARE
                },
              ),
            ) {
              decoderPreferences.debanding.set(it)
              when (it) {
                Debanding.None -> {
                  MPVLib.setOptionString("deband", "no")
                  MPVLib.command("vf", "remove", "@deband")
                }
                Debanding.CPU -> {
                  MPVLib.setOptionString("deband", "no")
                  MPVLib.command("vf", "add", "@deband:gradfun=radius=12")
                }
                Debanding.GPU -> {
                  MPVLib.setOptionString("deband", "yes")
                  MPVLib.command("vf", "remove", "@deband")
                }
              }
            }
          }
        }
        Spacer(Modifier.width(8.dp))
        SkActionPill(
          label = stringResource(R.string.generic_reset),
          icon = ImageVector.vectorResource(R.drawable.reset_iso_24px),
          tint = SkUi.color(SkRole.ICON_DELETE),
          destructive = true,
        ) {
          decoderPreferences.debanding.set(Debanding.None)
          MPVLib.setOptionString("deband", "no")
          MPVLib.command("vf", "remove", "@deband")
          DebandSettings.entries.forEach {
            MPVLib.setPropertyInt(it.mpvProperty, it.preference(decoderPreferences).deleteAndGet())
          }
        }
      }

      DebandSettings.entries.forEach { debandSettings ->
        val value by debandSettings.preference(decoderPreferences).collectAsState()
        SliderItem(
          label = stringResource(debandSettings.titleRes),
          value = value,
          valueText = value.toString(),
          onChange = {
            debandSettings.preference(decoderPreferences).set(it)
            MPVLib.setPropertyInt(debandSettings.mpvProperty, it)
          },
          min = debandSettings.start,
          max = debandSettings.end,
          icon = {
            when (debandSettings) {
              DebandSettings.Iterations -> SkRowIcon(Icons.Default.Repeat, SkRole.ICON_CALL)
              DebandSettings.Threshold -> SkRowIcon(Icons.Default.Tune, SkRole.ICON_SHARE)
              DebandSettings.Range -> SkRowIcon(Icons.Default.BlurOn, SkRole.ICON_CONTACT)
              DebandSettings.Grain -> SkRowIcon(Icons.Default.Grain, SkRole.ICON_BLOCK)
            }
          },
        )
      }
    }
  }
}
