package app.marlboroadvance.mpvex.ui.player.controls.components.sheets

import androidx.compose.ui.res.stringResource
import app.marlboroadvance.mpvex.R
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.AspectRatio
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import app.marlboroadvance.mpvex.shiroikuma.sk.SkActionPill
import app.marlboroadvance.mpvex.shiroikuma.sk.SkChoiceChip
import app.marlboroadvance.mpvex.shiroikuma.sk.SkPanelHeading
import app.marlboroadvance.mpvex.shiroikuma.sk.SkRole
import app.marlboroadvance.mpvex.shiroikuma.sk.SkUi
import app.marlboroadvance.mpvex.shiroikuma.sk.skPillFrame
import app.marlboroadvance.mpvex.shiroikuma.sk.skPillShape
import app.marlboroadvance.mpvex.shiroikuma.sk.m3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.marlboroadvance.mpvex.presentation.components.PlayerSheet
import app.marlboroadvance.mpvex.ui.theme.spacing

data class AspectRatio(
  val label: String,
  val ratio: Double,
  val isCustom: Boolean = false,
)

@Composable
fun AspectRatioSheet(
  currentRatio: Double?,
  customRatios: List<AspectRatio>,
  onSelectRatio: (Double) -> Unit,
  onAddCustomRatio: (String, Double) -> Unit,
  onDeleteCustomRatio: (AspectRatio) -> Unit,
  onDismissRequest: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val presetRatios =
    listOf(
      AspectRatio("Default", -1.0),
      AspectRatio("4:3", 4.0 / 3.0),
      AspectRatio("16:9", 16.0 / 9.0),
      AspectRatio("16:10", 16.0 / 10.0),
      AspectRatio("21:9", 21.0 / 9.0),
      AspectRatio("32:9", 32.0 / 9.0),
      AspectRatio("1:1", 1.0),
      AspectRatio("2.35:1", 2.35),
      AspectRatio("2.39:1", 2.39),
    )

  PlayerSheet(onDismissRequest) {
    Column(
      modifier =
        modifier
          .verticalScroll(rememberScrollState())
          .padding(bottom = 6.dp),
    ) {
      SkPanelHeading(
        title = stringResource(R.string.fork_player_aspect_ratio_title),
        icon = Icons.Outlined.AspectRatio,
        tint = SkUi.color(SkRole.ICON_VIEW),
        modifier = Modifier.padding(horizontal = MaterialTheme.spacing.medium),
      )

      // Preset ratios
      Text(
        text = stringResource(R.string.fork_player_aspect_ratio_presets),
        color = SkUi.color(SkRole.TEXT_NOTE),
        fontSize = 12.sp,
        modifier = Modifier.padding(horizontal = MaterialTheme.spacing.medium, vertical = 2.dp),
      )

      LazyRow(
        modifier = Modifier.padding(horizontal = MaterialTheme.spacing.medium),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        items(presetRatios, key = { it.label }) { ratio ->
          SkChoiceChip(
            label = if (ratio.label == "Default") stringResource(R.string.theme_default) else ratio.label,
            chosen = currentRatio?.let { abs(it - ratio.ratio) < 0.01 } ?: (ratio.ratio == -1.0),
            modifier = Modifier.animateItem(),
            icon = if (ratio.ratio == -1.0) Icons.Outlined.RestartAlt else null,
            tint = SkUi.color(SkRole.ICON_CALL),
            onClick = { onSelectRatio(ratio.ratio) },
          )
        }
      }

      // Custom ratios
      if (customRatios.isNotEmpty()) {
        SkPanelHeading(
          title = stringResource(R.string.pref_gesture_double_tap_custom),
          icon = Icons.Outlined.StarOutline,
          tint = SkUi.color(SkRole.ICON_SHARE),
          modifier = Modifier.padding(horizontal = MaterialTheme.spacing.medium),
          count = customRatios.size,
        )

        LazyRow(
          modifier = Modifier.padding(horizontal = MaterialTheme.spacing.medium),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          items(customRatios, key = { it.label }) { ratio ->
            SkRemovableChip(
              label = if (ratio.label == "Default") stringResource(R.string.theme_default) else ratio.label,
              chosen = currentRatio?.let { abs(it - ratio.ratio) < 0.01 } ?: false,
              onClick = { onSelectRatio(ratio.ratio) },
              onRemove = { onDeleteCustomRatio(ratio) },
              modifier = Modifier.animateItem(),
            )
          }
        }
      }

      // Add custom ratio
      AddCustomRatioRow(
        onAdd = onAddCustomRatio,
      )
    }
  }
}

/** A chip of a custom ratio: chosen = thick frame and bold, never a fill; the red × removes it. */
@Composable
private fun SkRemovableChip(
  label: String,
  chosen: Boolean,
  onClick: () -> Unit,
  onRemove: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val shape = skPillShape()
  Row(
    modifier
      .clip(shape)
      .skPillFrame(chosen, SkUi.color(if (chosen) SkRole.CHIP_ON else SkRole.CHIP_OFF), shape)
      .clickable(role = Role.Tab, onClick = onClick)
      .heightIn(min = 32.dp)
      .padding(start = 12.dp, end = 6.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Icon(Icons.Outlined.StarOutline, null, tint = SkUi.color(SkRole.ICON_SHARE), modifier = Modifier.size(18.dp))
    Spacer(Modifier.width(6.dp))
    Text(
      label,
      color = SkUi.color(SkRole.PANEL_TEXT),
      fontSize = 14.sp,
      fontWeight = if (chosen) FontWeight.Bold else FontWeight.Normal,
      maxLines = 1,
    )
    Spacer(Modifier.width(4.dp))
    Icon(
      Icons.Default.Close,
      contentDescription = stringResource(R.string.remove),
      tint = SkUi.color(SkRole.ICON_DELETE),
      modifier = Modifier.clip(CircleShape).clickable(role = Role.Button, onClick = onRemove).padding(3.dp).size(18.dp),
    )
  }
}

@Composable
private fun AddCustomRatioRow(
  onAdd: (String, Double) -> Unit,
  modifier: Modifier = Modifier,
) {
  var widthText by remember { mutableStateOf("") }
  var heightText by remember { mutableStateOf("") }
  var errorMessage by remember { mutableStateOf<String?>(null) }
  val keyboardController = LocalSoftwareKeyboardController.current

  Column(
    modifier =
      modifier
        .fillMaxWidth()
        .padding(horizontal = MaterialTheme.spacing.medium),
  ) {
    val invalid = stringResource(R.string.sk_sh_aspect_invalid)
    SkPanelHeading(
      title = stringResource(R.string.fork_player_aspect_ratio_add_custom),
      icon = Icons.Default.Add,
      tint = SkUi.color(SkRole.ICON_CALL),
    )

    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
      modifier = Modifier.fillMaxWidth(),
    ) {
      // Width input
      OutlinedTextField(
        value = widthText,
        onValueChange = {
          widthText = it.filter { char -> char.isDigit() || char == '.' }
          errorMessage = null
        },
        label = { Text(stringResource(R.string.width)) },
        isError = errorMessage != null,
        keyboardOptions =
          KeyboardOptions(
            keyboardType = KeyboardType.Decimal,
            imeAction = ImeAction.Next,
          ),
        modifier = Modifier.weight(1f),
        singleLine = true,
      )

      // Colon separator
      Text(
        text = ":",
        color = SkUi.color(SkRole.PANEL_TEXT),
        fontSize = 24.sp,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
        modifier = Modifier.padding(horizontal = MaterialTheme.spacing.extraSmall),
      )

      // Height input
      OutlinedTextField(
        value = heightText,
        onValueChange = {
          heightText = it.filter { char -> char.isDigit() || char == '.' }
          errorMessage = null
        },
        label = { Text(stringResource(R.string.height)) },
        isError = errorMessage != null,
        keyboardOptions =
          KeyboardOptions(
            keyboardType = KeyboardType.Decimal,
            imeAction = ImeAction.Done,
          ),
        keyboardActions =
          KeyboardActions(
            onDone = {
              val result = calculateRatio(widthText, heightText)
              if (result != null) {
                onAdd("$widthText:$heightText", result)
                widthText = ""
                heightText = ""
                keyboardController?.hide()
              } else {
                errorMessage = invalid
              }
            },
          ),
        modifier = Modifier.weight(1f),
        singleLine = true,
      )

      // Add button
      SkActionPill(
        label = null,
        icon = Icons.Default.Add,
        tint = SkUi.color(SkRole.ICON_CALL),
        main = true,
        onClick = {
          val result = calculateRatio(widthText, heightText)
          if (result != null) {
            onAdd("$widthText:$heightText", result)
            widthText = ""
            heightText = ""
            keyboardController?.hide()
          } else {
            errorMessage = invalid
          }
        },
      )
    }

    errorMessage?.let { msg ->
      Text(
        text = msg,
        color = SkUi.color(SkRole.WARNING),
        fontSize = 12.sp,
        modifier = Modifier.padding(start = MaterialTheme.spacing.small, top = 4.dp),
      )
    }
  }
}

private fun calculateRatio(
  widthStr: String,
  heightStr: String,
): Double? {
  if (widthStr.isEmpty() || heightStr.isEmpty()) return null

  return try {
    val width = widthStr.toDouble()
    val height = heightStr.toDouble()
    if (width > 0 && height > 0) width / height else null
  } catch (_: NumberFormatException) {
    null
  }
}

private fun abs(value: Double): Double = if (value < 0) -value else value
