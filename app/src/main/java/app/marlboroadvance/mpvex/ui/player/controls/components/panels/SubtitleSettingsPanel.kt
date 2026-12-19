package app.marlboroadvance.mpvex.ui.player.controls.components.panels

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.marlboroadvance.mpvex.R
import app.marlboroadvance.mpvex.shiroikuma.SubtitleLookScope
import app.marlboroadvance.mpvex.shiroikuma.sk.SkActionPill
import app.marlboroadvance.mpvex.shiroikuma.sk.SkRole
import app.marlboroadvance.mpvex.shiroikuma.sk.SkSize
import app.marlboroadvance.mpvex.shiroikuma.sk.SkUi

@Composable
fun SubtitleSettingsPanel(
  onDismissRequest: () -> Unit,
  modifier: Modifier = Modifier,
) {
  DraggablePanel(
    modifier = modifier,
    header = {
      SkPanelTitleBar(
        title = stringResource(R.string.player_sheets_subtitles_settings_title),
        icon = Icons.Default.Subtitles,
        tint = SkUi.color(SkRole.PANEL_SUBTITLES),
        onClose = onDismissRequest,
      )
    },
  ) {
    // shiroikuma fork: a language can have a look of its own; the cards edit the look in use.
    Box(Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
      SubtitleLookScope {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          SubtitleSettingsTypographyCard()
          SubtitleSettingsColorsCard()
          SubtitlesMiscellaneousCard()
        }
      }
    }
  }
}

// shiroikuma fork: the house pieces every player panel shares — the title bar, a card's heading,
// and the small coloured icon of a row. Every colour is a role of the UI page.

/** A panel's fixed title bar: coloured icon, bold title, and a round close pill at the right. */
@Composable
internal fun SkPanelTitleBar(
  title: String,
  icon: ImageVector,
  tint: Color,
  onClose: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    modifier = modifier
      .fillMaxWidth()
      .padding(start = 14.dp, end = 10.dp, top = 0.dp, bottom = 4.dp),
  ) {
    Icon(icon, null, tint = tint, modifier = Modifier.size(24.dp))
    Spacer(Modifier.width(10.dp))
    Text(
      title,
      color = SkUi.color(SkRole.PANEL_TITLE),
      fontWeight = FontWeight.Bold,
      fontSize = (SkUi.size(SkSize.LABEL_SIZE) + 3).sp,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.weight(1f),
    )
    SkActionPill(
      label = null,
      icon = Icons.Default.Close,
      tint = SkUi.color(SkRole.ICON_VIEW),
      onClick = onClose,
    )
  }
}

/** The heading of a card in a panel: a coloured icon, then the bold title underlined only as wide as itself. */
@Composable
internal fun SkCardTitle(
  title: String,
  icon: ImageVector,
  tint: Color,
  modifier: Modifier = Modifier,
) {
  Row(modifier, verticalAlignment = Alignment.CenterVertically) {
    Icon(icon, null, tint = tint, modifier = Modifier.size(22.dp))
    Spacer(Modifier.width(8.dp))
    Column(Modifier.width(IntrinsicSize.Max)) {
      Text(
        title,
        color = SkUi.color(SkRole.PANEL_TITLE),
        fontWeight = FontWeight.Bold,
        fontSize = SkUi.size(SkSize.LABEL_SIZE).sp,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Box(Modifier.fillMaxWidth().height(1.5.dp).background(SkUi.color(SkRole.PANEL_TITLE)))
    }
  }
}

/** The small icon at the head of a row, in the colour of what the row is about. */
@Composable
internal fun SkRowIcon(icon: ImageVector, role: SkRole) {
  Icon(icon, null, tint = SkUi.color(role), modifier = Modifier.size(20.dp))
}

/** The same, for an icon that is a drawable resource. */
@Composable
internal fun SkRowIcon(painter: Painter, role: SkRole) {
  Icon(painter, null, tint = SkUi.color(role), modifier = Modifier.size(20.dp))
}
