package app.marlboroadvance.mpvex.ui.player.controls.components.sheets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.OpenWith
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.ZoomIn
import androidx.compose.ui.unit.sp
import app.marlboroadvance.mpvex.shiroikuma.sk.SkDivider
import app.marlboroadvance.mpvex.shiroikuma.sk.SkPanelHeading
import app.marlboroadvance.mpvex.shiroikuma.sk.SkPill
import app.marlboroadvance.mpvex.shiroikuma.sk.SkRole
import app.marlboroadvance.mpvex.shiroikuma.sk.SkSwitchRow
import app.marlboroadvance.mpvex.shiroikuma.sk.SkUi
import app.marlboroadvance.mpvex.shiroikuma.sk.m3.Button
import app.marlboroadvance.mpvex.shiroikuma.sk.m3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import app.marlboroadvance.mpvex.shiroikuma.sk.m3.OutlinedButton
import app.marlboroadvance.mpvex.shiroikuma.sk.m3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.marlboroadvance.mpvex.R
import app.marlboroadvance.mpvex.preferences.PlayerPreferences
import app.marlboroadvance.mpvex.preferences.preference.collectAsState
import app.marlboroadvance.mpvex.presentation.components.PlayerSheet
import app.marlboroadvance.mpvex.presentation.components.SliderItem
import app.marlboroadvance.mpvex.ui.theme.spacing
import `is`.xyz.mpv.MPVLib
import org.koin.compose.koinInject

@Composable
fun VideoZoomSheet(
  videoZoom: Float,
  onSetVideoZoom: (Float) -> Unit,
  onResetVideoPan: () -> Unit,
  onDismissRequest: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val playerPreferences = koinInject<PlayerPreferences>()
  val defaultZoom by playerPreferences.defaultVideoZoom.collectAsState()
  val panAndZoomEnabled by playerPreferences.panAndZoomEnabled.collectAsState()
  var zoom by remember { mutableFloatStateOf(videoZoom) }

  val currentOnSetVideoZoom by rememberUpdatedState(onSetVideoZoom)

  LaunchedEffect(Unit) {
    val mpvZoom = MPVLib.getPropertyDouble("video-zoom")?.toFloat() ?: videoZoom
    zoom = mpvZoom
  }

  LaunchedEffect(zoom) {
    currentOnSetVideoZoom(zoom)
  }

  PlayerSheet(onDismissRequest = onDismissRequest) {
    ZoomVideoSheet(
      zoom = zoom,
      defaultZoom = defaultZoom,
      panAndZoomEnabled = panAndZoomEnabled,
      onZoomChange = { newZoom -> zoom = newZoom },
      onSetAsDefault = {
        playerPreferences.defaultVideoZoom.set(zoom)
      },
      onReset = {
        zoom = 0f
        playerPreferences.defaultVideoZoom.set(0f)
        onResetVideoPan()
      },
      onPanAndZoomToggle = { enabled ->
        playerPreferences.panAndZoomEnabled.set(enabled)
        if (!enabled) {
          onResetVideoPan()
        }
      },
      modifier = modifier,
    )
  }
}

@Composable
private fun ZoomVideoSheet(
  zoom: Float,
  defaultZoom: Float,
  panAndZoomEnabled: Boolean,
  onZoomChange: (Float) -> Unit,
  onSetAsDefault: () -> Unit,
  onReset: () -> Unit,
  onPanAndZoomToggle: (Boolean) -> Unit,
  modifier: Modifier = Modifier,
) {
  val isDefault = zoom == defaultZoom
  val isZero = zoom == 0f

  Column(
    modifier =
      modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(bottom = 6.dp),
    verticalArrangement = Arrangement.spacedBy(3.dp),
  ) {
    SkPanelHeading(
      title = stringResource(id = R.string.player_sheets_zoom_slider_label),
      icon = Icons.Outlined.ZoomIn,
      tint = SkUi.color(SkRole.ICON_VIEW),
      modifier = Modifier.padding(horizontal = MaterialTheme.spacing.medium),
    )

    // Zoom slider with +/- buttons
    Row(
      modifier =
        Modifier
          .fillMaxWidth()
          .padding(horizontal = MaterialTheme.spacing.medium),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
    ) {
      FilledTonalIconButton(
        onClick = {
          val newZoom = (zoom - 0.01f).coerceAtLeast(-1f)
          onZoomChange(newZoom)
        },
        modifier = Modifier.size(36.dp),
      ) {
        Icon(Icons.Default.Remove, contentDescription = stringResource(R.string.fork_player_zoom_decrease), tint = SkUi.color(SkRole.ICON_BLOCK), modifier = Modifier.size(18.dp))
      }

      SliderItem(
        label = stringResource(id = R.string.player_sheets_zoom_slider_label),
        value = zoom,
        valueText = "%.2fx".format(zoom),
        onChange = onZoomChange,
        max = 3f,
        min = -1f,
        modifier = Modifier.weight(1f),
      )

      FilledTonalIconButton(
        onClick = {
          val newZoom = (zoom + 0.01f).coerceAtMost(3f)
          onZoomChange(newZoom)
        },
        modifier = Modifier.size(36.dp),
      ) {
        Icon(Icons.Default.Add, contentDescription = stringResource(R.string.fork_player_zoom_increase), tint = SkUi.color(SkRole.ICON_CALL), modifier = Modifier.size(18.dp))
      }
    }

    SkDivider(Modifier.padding(horizontal = MaterialTheme.spacing.medium), SkRole.PANEL_CARD_FRAME)

    // Pan & Zoom toggle + action buttons
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .padding(horizontal = MaterialTheme.spacing.medium),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      // Pan & Zoom toggle
      SkSwitchRow(
        on = panAndZoomEnabled,
        onToggle = { onPanAndZoomToggle(!panAndZoomEnabled) },
      ) {
        Icon(Icons.Outlined.OpenWith, null, tint = SkUi.color(SkRole.ICON_CONTACT), modifier = Modifier.size(20.dp))
        Text(
          text = stringResource(R.string.fork_player_pan_and_zoom),
          color = SkUi.color(SkRole.PANEL_TEXT),
          fontSize = 15.sp,
        )
      }

      // Action buttons
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        SkPill(
          label = stringResource(R.string.set_as_default),
          icon = Icons.Outlined.CheckCircle,
          iconTint = SkUi.color(SkRole.ICON_CALL),
          enabled = !isDefault,
          main = true,
          textSize = 14.sp,
          onClick = onSetAsDefault,
        )

        SkPill(
          label = stringResource(R.string.generic_reset),
          icon = Icons.Outlined.RestartAlt,
          iconTint = SkUi.color(SkRole.ICON_DELETE),
          enabled = !isZero,
          textSize = 14.sp,
          onClick = onReset,
        )
      }
    }
  }
}
