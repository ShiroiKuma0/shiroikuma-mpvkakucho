package app.marlboroadvance.mpvex.shiroikuma.sk

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

/**
 * The app's own toast. The system's cannot be drawn in the roles (from Android 11 it shows its own
 * grey box), so a brief message is drawn by [SkToastHost] inside the app's window instead.
 */
object SkToast {
    internal class Message(val text: String, val long: Boolean)

    internal var message by mutableStateOf<Message?>(null)

    fun show(text: String, long: Boolean = false) { message = Message(text, long) }
}

/** Draws the message of [SkToast] at the foot of the screen, in the toast's roles. Placed once, over the app's content. */
@Composable
fun SkToastHost(modifier: Modifier = Modifier) {
    val message = SkToast.message ?: return
    LaunchedEffect(message) {
        delay(if (message.long) 3500L else 2000L)
        if (SkToast.message === message) SkToast.message = null
    }
    val shape = RoundedCornerShape(18.dp)
    val frame = SkUi.dp(SkSize.TOAST_FRAME)
    Box(modifier.fillMaxSize().padding(start = 24.dp, end = 24.dp, bottom = 56.dp), contentAlignment = Alignment.BottomCenter) {
        Text(
            message.text, color = SkUi.color(SkRole.TOAST_TEXT), fontSize = (SkUi.size(SkSize.NOTE_SIZE) + 1).sp, textAlign = TextAlign.Center,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }.clip(shape).background(SkUi.color(SkRole.TOAST_GROUND))
                .then(if (frame.value > 0f) Modifier.border(frame, SkUi.color(SkRole.TOAST_FRAME), shape) else Modifier)
                .padding(horizontal = 18.dp, vertical = 10.dp),
        )
    }
}
