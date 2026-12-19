package app.marlboroadvance.mpvex.presentation.components

import android.annotation.SuppressLint
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.Card
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CardElevation
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@SuppressLint("UnrememberedMutableState")
@Composable
fun ExpandableCard(
  isExpanded: Boolean,
  title: @Composable (Boolean) -> Unit,
  onExpand: (Boolean) -> Unit,
  modifier: Modifier = Modifier,
  colors: CardColors = CardDefaults.cardColors(),
  shape: Shape = MaterialTheme.shapes.large,
  // shiroikuma fork: under the house theme the card's frame is the UI page's "Card frame inside a panel".
  border: BorderStroke? = BorderStroke(
    1.dp,
    if (app.marlboroadvance.mpvex.ui.theme.isHouseTheme) app.marlboroadvance.mpvex.shiroikuma.sk.SkUi.color(app.marlboroadvance.mpvex.shiroikuma.sk.SkRole.PANEL_CARD_FRAME)
    else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
  ),
  elevation: CardElevation = CardDefaults.cardElevation(
    defaultElevation = 0.dp,
    pressedElevation = 0.dp,
    focusedElevation = 0.dp,
    hoveredElevation = 0.dp,
    draggedElevation = 0.dp,
    disabledElevation = 0.dp,
  ),
  content: @Composable () -> Unit,
) {
  val rotationState by animateFloatAsState(if (isExpanded) 0f else 180f, label = "card_rotation")
  Card(
    modifier = modifier.animateContentSize(),
    colors = colors,
    shape = shape,
    border = border,
    elevation = elevation,
  ) {
    // shiroikuma fork: a tight heading — the whole line opens and closes the card, the arrow is a
    // small icon rather than a 48 dp button, and the body sits close under it.
    Row(
      modifier =
        Modifier
          .fillMaxWidth()
          .clickable(onClick = { onExpand(!isExpanded) })
          .padding(start = 12.dp, top = 7.dp, end = 8.dp, bottom = if (isExpanded) 3.dp else 7.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      // shiroikuma fork: the title may wrap rather than push the arrow off the card.
      Box(Modifier.weight(1f)) {
        if (app.marlboroadvance.mpvex.ui.theme.isHouseTheme) {
          androidx.compose.runtime.CompositionLocalProvider(
            androidx.compose.material3.LocalContentColor provides app.marlboroadvance.mpvex.shiroikuma.sk.SkUi.color(app.marlboroadvance.mpvex.shiroikuma.sk.SkRole.PANEL_TITLE),
          ) { title(isExpanded) }
        } else {
          title(isExpanded)
        }
      }
      Spacer(Modifier.width(6.dp))
      Icon(
        Icons.Default.ArrowDropDown,
        null,
        tint = if (app.marlboroadvance.mpvex.ui.theme.isHouseTheme) {
          app.marlboroadvance.mpvex.shiroikuma.sk.SkUi.color(app.marlboroadvance.mpvex.shiroikuma.sk.SkRole.PANEL_TITLE)
        } else {
          LocalContentColor.current
        },
        modifier = Modifier.size(26.dp).rotate(rotationState),
      )
    }
    Box(
      Modifier
        .animateContentSize()
        .padding(bottom = if (isExpanded) 6.dp else 0.dp),
    ) {
      if (isExpanded) content()
    }
  }
}

@Composable
@Preview
private fun PreviewExpandableCard() {
  var isExpanded by remember { mutableStateOf(true) }

  ExpandableCard(
    isExpanded,
    title = { Text("Hello World") },
    content = { Text("SPOjao;sjd") },
    onExpand = { isExpanded = it },
  )
}
