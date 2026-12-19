package app.marlboroadvance.mpvex.ui.player.controls.components.panels

import androidx.compose.ui.res.stringResource
import app.marlboroadvance.mpvex.R
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import app.marlboroadvance.mpvex.shiroikuma.sk.SkChoiceChip
import app.marlboroadvance.mpvex.shiroikuma.sk.SkRole
import app.marlboroadvance.mpvex.shiroikuma.sk.SkUi
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.marlboroadvance.mpvex.preferences.DecoderPreferences
import app.marlboroadvance.mpvex.preferences.preference.collectAsState
import app.marlboroadvance.mpvex.presentation.components.ExpandableCard
import app.marlboroadvance.mpvex.ui.player.FilterPreset
import app.marlboroadvance.mpvex.ui.player.controls.CARDS_MAX_WIDTH
import app.marlboroadvance.mpvex.ui.player.controls.panelCardsColors
import `is`.xyz.mpv.MPVLib
import org.koin.compose.koinInject

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VideoSettingsFilterPresetsCard(modifier: Modifier = Modifier) {
  val decoderPreferences = koinInject<DecoderPreferences>()
  var isExpanded by remember { mutableStateOf(true) }

  // Collect current filter values
  val brightness by decoderPreferences.brightnessFilter.collectAsState()
  val saturation by decoderPreferences.saturationFilter.collectAsState()
  val contrast by decoderPreferences.contrastFilter.collectAsState()
  val gamma by decoderPreferences.gammaFilter.collectAsState()
  val hue by decoderPreferences.hueFilter.collectAsState()
  val sharpness by decoderPreferences.sharpnessFilter.collectAsState()

  // Find matching preset based on current filter values
  val currentPreset = FilterPreset.entries.find { preset ->
    preset.brightness == brightness &&
      preset.saturation == saturation &&
      preset.contrast == contrast &&
      preset.gamma == gamma &&
      preset.hue == hue &&
      preset.sharpness == sharpness
  } ?: FilterPreset.NONE.takeIf {
    brightness == 0 && saturation == 0 && contrast == 0 && gamma == 0 && hue == 0 && sharpness == 0
  }

  ExpandableCard(
    isExpanded = isExpanded,
    onExpand = { isExpanded = !isExpanded },
    title = {
      SkCardTitle(
        stringResource(R.string.filter_presets),
        Icons.Default.AutoAwesome,
        SkUi.color(SkRole.ICON_VIEW),
      )
    },
    colors = panelCardsColors(),
    modifier = modifier.widthIn(max = CARDS_MAX_WIDTH),
  ) {
    // shiroikuma fork: the presets are the house choice chips (chosen = thick frame and bold), tight.
    Column(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 3.dp),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        FilterPreset.entries.forEach { preset ->
          SkChoiceChip(
            label = stringResource(preset.forkTitleRes()),
            chosen = currentPreset == preset,
          ) {
            // Apply preset values to all filters
            decoderPreferences.brightnessFilter.set(preset.brightness)
            decoderPreferences.saturationFilter.set(preset.saturation)
            decoderPreferences.contrastFilter.set(preset.contrast)
            decoderPreferences.gammaFilter.set(preset.gamma)
            decoderPreferences.hueFilter.set(preset.hue)
            decoderPreferences.sharpnessFilter.set(preset.sharpness)

            // Apply to MPV
            MPVLib.setPropertyInt("brightness", preset.brightness)
            MPVLib.setPropertyInt("saturation", preset.saturation)
            MPVLib.setPropertyInt("contrast", preset.contrast)
            MPVLib.setPropertyInt("gamma", preset.gamma)
            MPVLib.setPropertyInt("hue", preset.hue)
            MPVLib.setPropertyInt("sharpen", preset.sharpness)
          }
        }
      }

      // Show description for selected preset
      currentPreset?.let { preset ->
        if (preset.description.isNotEmpty()) {
          Text(
            text = stringResource(preset.forkDescriptionRes()),
            color = SkUi.color(SkRole.TEXT_NOTE),
            fontSize = 12.sp,
            modifier = Modifier.padding(top = 2.dp),
          )
        }
      }
    }
  }
}

// shiroikuma fork: the preset names and descriptions are shown from resources, so they are translated.
private fun FilterPreset.forkTitleRes(): Int =
  when (this) {
    FilterPreset.NONE -> R.string.fork_player_filter_preset_none
    FilterPreset.VIVID -> R.string.fork_player_filter_preset_vivid
    FilterPreset.WARM_TONE -> R.string.fork_player_filter_preset_warm_tone
    FilterPreset.COOL_TONE -> R.string.fork_player_filter_preset_cool_tone
    FilterPreset.SOFT_PASTEL -> R.string.fork_player_filter_preset_soft_pastel
    FilterPreset.CINEMATIC -> R.string.fork_player_filter_preset_cinematic
    FilterPreset.DRAMATIC -> R.string.fork_player_filter_preset_dramatic
    FilterPreset.NIGHT_MODE -> R.string.fork_player_filter_preset_night_mode
    FilterPreset.NOSTALGIC -> R.string.fork_player_filter_preset_nostalgic
    FilterPreset.GHIBLI_STYLE -> R.string.fork_player_filter_preset_ghibli_style
    FilterPreset.NEON_POP -> R.string.fork_player_filter_preset_neon_pop
    FilterPreset.DEEP_BLACK -> R.string.fork_player_filter_preset_deep_black
  }

private fun FilterPreset.forkDescriptionRes(): Int =
  when (this) {
    FilterPreset.NONE -> R.string.fork_player_filter_preset_none_desc
    FilterPreset.VIVID -> R.string.fork_player_filter_preset_vivid_desc
    FilterPreset.WARM_TONE -> R.string.fork_player_filter_preset_warm_tone_desc
    FilterPreset.COOL_TONE -> R.string.fork_player_filter_preset_cool_tone_desc
    FilterPreset.SOFT_PASTEL -> R.string.fork_player_filter_preset_soft_pastel_desc
    FilterPreset.CINEMATIC -> R.string.fork_player_filter_preset_cinematic_desc
    FilterPreset.DRAMATIC -> R.string.fork_player_filter_preset_dramatic_desc
    FilterPreset.NIGHT_MODE -> R.string.fork_player_filter_preset_night_mode_desc
    FilterPreset.NOSTALGIC -> R.string.fork_player_filter_preset_nostalgic_desc
    FilterPreset.GHIBLI_STYLE -> R.string.fork_player_filter_preset_ghibli_style_desc
    FilterPreset.NEON_POP -> R.string.fork_player_filter_preset_neon_pop_desc
    FilterPreset.DEEP_BLACK -> R.string.fork_player_filter_preset_deep_black_desc
  }
