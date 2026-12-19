@file:Suppress("ktlint:standard:no-wildcard-imports")

package app.marlboroadvance.mpvex.ui.player.controls.components.panels

import app.marlboroadvance.mpvex.shiroikuma.sk.SkRole
import app.marlboroadvance.mpvex.shiroikuma.sk.SkSize
import app.marlboroadvance.mpvex.shiroikuma.sk.SkUi
import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import app.marlboroadvance.mpvex.ui.player.controls.panelCardsColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp

import kotlin.math.roundToInt

/**
 * A draggable panel with an optional fixed header and scrollable content.
 * 
 * @param modifier Modifier for the panel
 * @param header Optional composable for the fixed header that stays constant during scroll
 * @param content The scrollable content of the panel
 */
@Composable
fun DraggablePanel(
    modifier: Modifier = Modifier,
    header: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit
) {
    var offsetX by remember { mutableFloatStateOf(0f) }
    var panelWidth by remember { mutableIntStateOf(0) }

    val configuration = LocalConfiguration.current
    val isPortrait = configuration.orientation == Configuration.ORIENTATION_PORTRAIT
    
    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = if (isPortrait) Alignment.Center else Alignment.CenterEnd
    ) {
        val density = LocalDensity.current
        val parentWidthPx = with(density) { maxWidth.toPx() }
        
        // Calculate bounds for horizontal drag
        // Panel is aligned to CenterEnd (Right), so offset 0 is the default rightmost position.
        val freeSpace = (parentWidthPx - panelWidth).coerceAtLeast(0f)
        val maxOffset = 0f
        val minOffset = -freeSpace

        // shiroikuma fork: a panel grows to the whole screen when it has that much to show. Upstream
        // capped it at half the height and 380 dp wide in portrait, so the subtitle settings showed
        // three rows at a time (portrait parity: no portrait-only limits).
        val panelMaxHeight = maxHeight
        val panelMaxWidth = if (isPortrait) maxWidth else maxOf(420.dp, maxWidth * 0.5f)

        val colors = panelCardsColors()
        // shiroikuma fork: the panel's frame and roundness are the UI page's "Player panels" knobs.
        val house = app.marlboroadvance.mpvex.ui.theme.isHouseTheme
        val panelShape = if (house) RoundedCornerShape(SkUi.dp(SkSize.PANEL_RADIUS)) else MaterialTheme.shapes.extraLarge
        val frame = SkUi.dp(SkSize.PANEL_FRAME)
        Surface(
            modifier = Modifier
                .offset { IntOffset(offsetX.roundToInt(), 0) }
                .onSizeChanged { panelWidth = it.width }
                .widthIn(max = panelMaxWidth)
                .heightIn(max = panelMaxHeight),
            shape = panelShape,
            color = colors.containerColor,
            contentColor = colors.contentColor,
            tonalElevation = 0.dp,
            border = if (house && frame.value > 0f) androidx.compose.foundation.BorderStroke(frame, SkUi.color(SkRole.PANEL_FRAME)) else null,
        ) {
            Column {
                 // Drag Handle & Indicator
                 Box(
                     modifier = Modifier
                         .fillMaxWidth()
                         .height(18.dp) // Good touch target size
                         .pointerInput(maxOffset, minOffset) {
                             detectDragGestures { change, dragAmount ->
                                 change.consume()
                                 val newOffset = offsetX + dragAmount.x
                                 offsetX = newOffset.coerceIn(minOffset, maxOffset)
                             }
                         },
                     contentAlignment = Alignment.Center
                 ) {
                     Box(
                         modifier = Modifier
                             .width(32.dp)
                             .height(4.dp)
                             .background(
                                 color = if (house) SkUi.color(SkRole.PANEL_HANDLE) else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                                 shape = RoundedCornerShape(2.dp)
                             )
                     )
                 }
                
                // Fixed header (if provided) - stays constant
                if (header != null) {
                    header()
                }
                
                // Scrollable content
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    content()
                }
            }
        }
    }
}
