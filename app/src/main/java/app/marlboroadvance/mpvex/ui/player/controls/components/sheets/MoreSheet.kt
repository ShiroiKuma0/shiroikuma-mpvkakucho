package app.marlboroadvance.mpvex.ui.player.controls.components.sheets

import android.text.format.DateUtils
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.HighQuality
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.QueryStats
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import app.marlboroadvance.mpvex.shiroikuma.sk.SK_DISABLED
import app.marlboroadvance.mpvex.shiroikuma.sk.SkActionPill
import app.marlboroadvance.mpvex.shiroikuma.sk.SkChoiceChip
import app.marlboroadvance.mpvex.shiroikuma.sk.SkPanelHeading
import app.marlboroadvance.mpvex.shiroikuma.sk.SkRole
import app.marlboroadvance.mpvex.shiroikuma.sk.SkSize
import app.marlboroadvance.mpvex.shiroikuma.sk.SkUi
import app.marlboroadvance.mpvex.shiroikuma.sk.skPillFrame
import app.marlboroadvance.mpvex.shiroikuma.sk.skPillShape
import app.marlboroadvance.mpvex.shiroikuma.sk.m3.AlertDialog
import app.marlboroadvance.mpvex.shiroikuma.sk.m3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import app.marlboroadvance.mpvex.shiroikuma.sk.m3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import app.marlboroadvance.mpvex.shiroikuma.sk.m3.TextButton
import androidx.compose.material3.TimeInput
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import app.marlboroadvance.mpvex.R
import app.marlboroadvance.mpvex.domain.anime4k.Anime4KManager
import app.marlboroadvance.mpvex.preferences.AdvancedPreferences
import app.marlboroadvance.mpvex.preferences.DecoderPreferences
import app.marlboroadvance.mpvex.preferences.preference.collectAsState
import app.marlboroadvance.mpvex.presentation.components.PlayerSheet
import app.marlboroadvance.mpvex.ui.theme.spacing
import `is`.xyz.mpv.MPVLib
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

@OptIn(ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
fun MoreSheet(
  remainingTime: Int,
  onStartTimer: (Int) -> Unit,
  onDismissRequest: () -> Unit,
  onEnterFiltersPanel: () -> Unit,
  onAnime4KChanged: () -> Unit = {},
  modifier: Modifier = Modifier,
) {
  val advancedPreferences = koinInject<AdvancedPreferences>()
  val decoderPreferences = koinInject<DecoderPreferences>()
  val anime4kManager = koinInject<Anime4KManager>()
  val statisticsPage by advancedPreferences.enabledStatisticsPage.collectAsState()
  
  val enableAnime4K by decoderPreferences.enableAnime4K.collectAsState()
  val anime4kMode by decoderPreferences.anime4kMode.collectAsState()
  val anime4kQuality by decoderPreferences.anime4kQuality.collectAsState()
  val gpuNext by decoderPreferences.gpuNext.collectAsState()
  val useVulkan by decoderPreferences.useVulkan.collectAsState()
  
  val context = LocalContext.current
val scope = rememberCoroutineScope()

  PlayerSheet(
    onDismissRequest,
    modifier,
  ) {
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .padding(start = MaterialTheme.spacing.medium, end = MaterialTheme.spacing.medium, bottom = 8.dp)
          .verticalScroll(rememberScrollState()),
      verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
      SkPanelHeading(
        title = stringResource(id = R.string.player_sheets_more_title),
        icon = Icons.Outlined.MoreVert,
        tint = SkUi.color(SkRole.ICON_VIEW),
      )

      var isSleepTimerDialogShown by remember { mutableStateOf(false) }
      SkMenuPill(
        label =
          if (remainingTime == 0) {
            stringResource(R.string.timer_title)
          } else {
            stringResource(
              R.string.timer_remaining,
              DateUtils.formatElapsedTime(remainingTime.toLong()),
            )
          },
        icon = Icons.Outlined.Timer,
        tint = SkUi.color(SkRole.ICON_MESSAGE),
        main = remainingTime != 0,
        onClick = { isSleepTimerDialogShown = true },
      )
      if (isSleepTimerDialogShown) {
        TimePickerDialog(
          remainingTime = remainingTime,
          onDismissRequest = { isSleepTimerDialogShown = false },
          onTimeSelect = onStartTimer,
        )
      }
      SkMenuPill(
        label = stringResource(id = R.string.player_sheets_filters_title),
        icon = Icons.Default.Tune,
        tint = SkUi.color(SkRole.ICON_SHARE),
        onClick = onEnterFiltersPanel,
      )

      SkPanelHeading(
        title = stringResource(R.string.player_sheets_stats_page_title),
        icon = Icons.Outlined.QueryStats,
        tint = SkUi.color(SkRole.ICON_CONTACT),
      )
      LazyRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        items(6) { page ->
          SkChoiceChip(
            label =
              stringResource(
                if (page == 0) R.string.player_sheets_tracks_off else R.string.player_sheets_stats_page_chip,
                page,
              ),
            chosen = statisticsPage == page,
            icon = if (page == 0) Icons.Outlined.VisibilityOff else null,
            tint = SkUi.color(SkRole.ICON_BLOCK),
            onClick = {
              if ((page == 0) xor (statisticsPage == 0)) MPVLib.command("script-binding", "stats/display-stats-toggle")
              if (page != 0) MPVLib.command("script-binding", "stats/display-page-$page")
              advancedPreferences.enabledStatisticsPage.set(page)
            },
          )
        }
      }

      // Shaders Controls
      if (enableAnime4K && (!gpuNext || useVulkan)) {
        // Auto-detect resolution to disable for 4K+
        val width = MPVLib.getPropertyInt("video-params/w") ?: 0
        val height = MPVLib.getPropertyInt("video-params/h") ?: 0
        val isHighRes = width >= 3840 || height >= 2160

        // Presets (Mode) - Now on Top
        SkPanelHeading(
          title = stringResource(R.string.anime4k_mode_title),
          icon = Icons.Outlined.AutoAwesome,
          tint = SkUi.color(SkRole.ICON_SHARE),
        )
        
        if (isHighRes) {
            Text(
                text = stringResource(R.string.fork_player_anime4k_not_available_high_res),
                color = SkUi.color(SkRole.WARNING),
                fontSize = 12.sp,
                modifier = Modifier.padding(bottom = 2.dp)
            )
        }

        LazyRow(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          items(Anime4KManager.Mode.entries) { mode ->
            val enabled = !isHighRes
            SkChoiceChip(
              label = stringResource(mode.titleRes),
              chosen = anime4kMode == mode.name,
              modifier = Modifier.alpha(if (enabled) 1f else SK_DISABLED),
              onClick = {
                if (!enabled) return@SkChoiceChip
                decoderPreferences.anime4kMode.set(mode.name)
                
                // Apply shaders immediately (runtime change)
                scope.launch(Dispatchers.IO) {
                  runCatching {
                    val qualityStr = decoderPreferences.anime4kQuality.get()
                    val quality = try {
                      Anime4KManager.Quality.valueOf(qualityStr)
                    } catch (e: IllegalArgumentException) {
                      Anime4KManager.Quality.BALANCED
                    }
                    val currentMode = try {
                        Anime4KManager.Mode.valueOf(mode.name)
                    } catch (e: IllegalArgumentException) {
                        Anime4KManager.Mode.OFF
                    }

                    val shaderChain = anime4kManager.getShaderChain(currentMode, quality)

                    // Use setPropertyString for runtime changes
                    MPVLib.setPropertyString("glsl-shaders", if (shaderChain.isNotEmpty()) shaderChain else "")
                    onAnime4KChanged()
                  }
                }
              }
            )
          }
        }

        SkPanelHeading(
          title = stringResource(R.string.anime4k_quality_title),
          icon = Icons.Outlined.HighQuality,
          tint = SkUi.color(SkRole.ICON_MESSAGE),
        )
        LazyRow(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          items(Anime4KManager.Quality.entries) { quality ->
            val enabled = anime4kMode != "OFF" && !isHighRes
            SkChoiceChip(
              label = stringResource(quality.titleRes),
              chosen = anime4kQuality == quality.name,
              modifier = Modifier.alpha(if (enabled) 1f else SK_DISABLED),
              onClick = {
                if (!enabled) return@SkChoiceChip
                decoderPreferences.anime4kQuality.set(quality.name)

                // Apply shaders immediately (runtime change)
                scope.launch(Dispatchers.IO) {
                  runCatching {
                    val modeStr = decoderPreferences.anime4kMode.get()
                    val modeEnum = try {
                      Anime4KManager.Mode.valueOf(modeStr)
                    } catch (e: IllegalArgumentException) {
                      Anime4KManager.Mode.OFF
                    }
                    val currentQuality = try {
                        Anime4KManager.Quality.valueOf(quality.name)
                    } catch (e: IllegalArgumentException) {
                        Anime4KManager.Quality.BALANCED
                    }

                    val shaderChain = anime4kManager.getShaderChain(modeEnum, currentQuality)

                    // Use setPropertyString for runtime changes
                    MPVLib.setPropertyString("glsl-shaders", if (shaderChain.isNotEmpty()) shaderChain else "")
                    onAnime4KChanged()
                  }
                }
              }
            )
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TimePickerDialog(
  onDismissRequest: () -> Unit,
  onTimeSelect: (Int) -> Unit,
  modifier: Modifier = Modifier,
  remainingTime: Int = 0,
) {
  Dialog(
    onDismissRequest = onDismissRequest,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    val frame = SkUi.dp(SkSize.DIALOG_FRAME)
    Surface(
      shape = RoundedCornerShape(SkUi.size(SkSize.DIALOG_RADIUS).dp),
      color = SkUi.color(SkRole.DIALOG_GROUND),
      border = if (frame.value > 0f) BorderStroke(frame, SkUi.color(SkRole.DIALOG_FRAME)) else null,
      modifier = modifier
          .width(360.dp) // Fixed wide width to fit presets
          .padding(MaterialTheme.spacing.medium),
    ) {
      Column(
        modifier =
          Modifier
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        // Header
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            SkPanelHeading(
              title = stringResource(R.string.timer_title), // "Sleep Timer"
              icon = Icons.Outlined.Timer,
              tint = SkUi.color(SkRole.ICON_MESSAGE),
            )
            Text(
              text = stringResource(R.string.timer_picker_enter_timer),
              color = SkUi.color(SkRole.DIALOG_TEXT),
              fontSize = 15.sp,
            )
        }

        val state =
          rememberTimePickerState(
            remainingTime / 3600,
            (remainingTime % 3600) / 60,
            is24Hour = true,
          )

        TimeInput(state = state)
        
        // Quick Presets
        Column(
            horizontalAlignment = Alignment.Start,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                stringResource(R.string.fork_player_sleep_timer_quick_presets),
                color = SkUi.color(SkRole.TEXT_NOTE),
                fontSize = 12.sp,
                modifier = Modifier.padding(bottom = 4.dp)
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                val presets = listOf(15, 30, 45, 60)
                presets.forEach { minutes ->
                    SkChoiceChip(
                        label = stringResource(R.string.fork_player_sleep_timer_preset_minutes, minutes),
                        chosen = false,
                        icon = Icons.Outlined.Timer,
                        tint = SkUi.color(SkRole.ICON_MESSAGE),
                        onClick = {
                            onTimeSelect(minutes * 60)
                            onDismissRequest()
                        },
                    )
                }
            }
        }

        // Actions
        Row(
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.fillMaxWidth(),
        ) {
          SkActionPill(
            label = stringResource(id = R.string.generic_reset),
            icon = Icons.Outlined.RestartAlt,
            tint = SkUi.color(SkRole.ICON_DELETE),
            onClick = {
              onTimeSelect(0)
              onDismissRequest()
            },
          )
          Spacer(Modifier.weight(1f))
          Row(
              horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            SkActionPill(
              label = stringResource(id = R.string.generic_cancel),
              icon = Icons.Outlined.Close,
              tint = SkUi.color(SkRole.ICON_BLOCK),
              onClick = onDismissRequest,
            )
            SkActionPill(
              label = stringResource(id = R.string.generic_ok),
              icon = Icons.Outlined.Check,
              tint = SkUi.color(SkRole.ICON_CALL),
              main = true,
              onClick = {
                onTimeSelect(state.hour * 3600 + state.minute * 60)
                onDismissRequest()
              },
            )
          }
        }
      }
    }
  }
  }

/** A full-width action row of the ⋮ menu: an outlined pill with its coloured icon and the › of a row that opens something. */
@Composable
private fun SkMenuPill(
  label: String,
  icon: ImageVector,
  tint: Color,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  main: Boolean = false,
) {
  val shape = skPillShape()
  Row(
    modifier
      .fillMaxWidth()
      .clip(shape)
      .skPillFrame(main, SkUi.color(SkRole.PILL_FRAME), shape)
      .clickable(role = Role.Button, onClick = onClick)
      .heightIn(min = 36.dp)
      .padding(start = 12.dp, end = 10.dp, top = 5.dp, bottom = 5.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Icon(icon, null, tint = tint, modifier = Modifier.size(22.dp))
    Spacer(Modifier.width(10.dp))
    Text(
      label,
      color = SkUi.color(SkRole.PILL_TEXT),
      fontSize = 15.sp,
      fontWeight = if (main) FontWeight.Bold else FontWeight.Normal,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.weight(1f),
    )
    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = SkUi.color(SkRole.PILL_TEXT), modifier = Modifier.size(20.dp))
  }
}
