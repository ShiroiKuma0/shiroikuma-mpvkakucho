package app.marlboroadvance.mpvex.ui.player.controls.components.sheets

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoMode
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.DeveloperBoard
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.marlboroadvance.mpvex.R
import app.marlboroadvance.mpvex.shiroikuma.sk.SkChoicePill
import app.marlboroadvance.mpvex.shiroikuma.sk.SkPanelHeading
import app.marlboroadvance.mpvex.shiroikuma.sk.SkRole
import app.marlboroadvance.mpvex.shiroikuma.sk.SkUi
import app.marlboroadvance.mpvex.ui.player.Decoder
import kotlinx.collections.immutable.toImmutableList

@Composable
fun DecodersSheet(
  selectedDecoder: Decoder,
  onSelect: (Decoder) -> Unit,
  onDismissRequest: () -> Unit,
) {
  // 白い熊: each decoder a pill with its coloured icon, its mpv value small, and one line saying what it does.
  GenericTracksSheet(
    Decoder.entries.minusElement(Decoder.Auto).toImmutableList(),
    header = {
      SkPanelHeading(stringResource(R.string.sk_dec_heading), Icons.Rounded.Videocam, SkUi.color(SkRole.ICON_SHARE), modifier = Modifier.padding(horizontal = 12.dp))
    },
    track = {
      val (title, description) = when (it) {
        Decoder.AutoCopy, Decoder.Auto -> R.string.sk_dec_auto to R.string.sk_dec_auto_note
        Decoder.SW -> R.string.sk_dec_sw to R.string.sk_dec_sw_note
        Decoder.HW -> R.string.sk_dec_hw to R.string.sk_dec_hw_note
        Decoder.HWPlus -> R.string.sk_dec_hwplus to R.string.sk_dec_hwplus_note
      }
      SkChoicePill(
        title = stringResource(title),
        sub = it.value,
        description = stringResource(description),
        icon = when (it) {
          Decoder.AutoCopy, Decoder.Auto -> Icons.Rounded.AutoMode
          Decoder.SW -> Icons.Rounded.Memory
          Decoder.HW -> Icons.Rounded.DeveloperBoard
          Decoder.HWPlus -> Icons.Rounded.Bolt
        },
        tint = SkUi.color(
          when (it) {
            Decoder.AutoCopy, Decoder.Auto -> SkRole.ICON_CALL
            Decoder.SW -> SkRole.ICON_SHARE
            Decoder.HW -> SkRole.ICON_CONTACT
            Decoder.HWPlus -> SkRole.ICON_MESSAGE
          },
        ),
        chosen = selectedDecoder == it,
        modifier = Modifier.padding(horizontal = 12.dp),
        onClick = { onSelect(it) },
      )
    },
    footer = { androidx.compose.foundation.layout.Spacer(Modifier.padding(bottom = 8.dp)) },
    onDismissRequest = onDismissRequest,
  )
}
