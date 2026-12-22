package app.marlboroadvance.mpvex.shiroikuma.voice

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PlatformImeOptions
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.marlboroadvance.mpvex.R
import app.marlboroadvance.mpvex.shiroikuma.sk.SkPill
import app.marlboroadvance.mpvex.shiroikuma.sk.SkRole
import app.marlboroadvance.mpvex.shiroikuma.sk.SkSize
import app.marlboroadvance.mpvex.shiroikuma.sk.SkSwitch
import app.marlboroadvance.mpvex.shiroikuma.sk.SkUi
import app.marlboroadvance.mpvex.shiroikuma.sk.skPillShape
import app.marlboroadvance.mpvex.shiroikuma.sk.skPillWidth
import app.marlboroadvance.mpvex.ui.player.Panels
import app.marlboroadvance.mpvex.ui.player.PlayerViewModel
import app.marlboroadvance.mpvex.ui.player.Sheets

// 白い熊 音声覚書: the panel a file without a picture gets in place of the picture — “Transcribe”,
// the text as words, and the correction of a word. It fills what the controls leave free: under the
// row of buttons at the top, over the play button and the seek bar. One layout for every width; on
// the three-panel screen the correction stands beside the words, otherwise above them, so that the
// keyboard never covers it.

private val CLEAR_TOP = 64.dp       // the row of buttons at the top
private val CLEAR_BOTTOM = 150.dp   // the seek bar, the play button and the rows of buttons over it
private val WIDE = 840.dp           // from here the correction is a column at the right

@Composable
fun VoicePanel(viewModel: PlayerViewModel) {
    if (!VoiceSession.audio) return
    val sheet by viewModel.sheetShown.collectAsState()
    val side by viewModel.panelShown.collectAsState()
    val locked by viewModel.areControlsLocked.collectAsState()
    if (sheet != Sheets.None || side != Panels.None || locked) return

    val keyboard = WindowInsets.ime.asPaddingValues().calculateBottomPadding()
    val shape = RoundedCornerShape(22.dp)
    BoxWithConstraints(Modifier.fillMaxSize().padding(start = 16.dp, end = 16.dp, top = CLEAR_TOP, bottom = maxOf(CLEAR_BOTTOM, keyboard + 8.dp))) {
        val wide = maxWidth >= WIDE
        Column(
            Modifier.fillMaxSize().clip(shape).background(SkUi.color(SkRole.PANEL_GROUND)).border(1.25.dp, SkUi.color(SkRole.PANEL_FRAME), shape)
                // The player's gestures (double tap, the brightness and volume swipes) are off over the panel.
                .pointerInput(Unit) { detectTapGestures { } }
                .padding(horizontal = 12.dp, vertical = 8.dp),
        ) {
            Head(viewModel)
            VoiceSession.status?.let {
                Text(it.text, color = SkUi.color(if (it.error) SkRole.WARNING else SkRole.TEXT_NOTE), fontSize = SkUi.size(SkSize.NOTE_SIZE).sp, modifier = Modifier.padding(top = 4.dp))
            }
            Spacer(Modifier.height(8.dp))
            val word = VoiceSession.words.firstOrNull { it.id == VoiceSession.open }
            if (wide) {
                Row(Modifier.fillMaxSize()) {
                    Words(viewModel, Modifier.weight(2f).fillMaxHeight())
                    if (word != null) {
                        Spacer(Modifier.width(12.dp))
                        key(word.id) { Correction(word, Modifier.weight(1f).fillMaxHeight().verticalScroll(rememberScrollState())) }
                    }
                }
            } else {
                if (word != null) {
                    key(word.id) { Correction(word, Modifier.fillMaxWidth().weight(1.4f, fill = false).verticalScroll(rememberScrollState())) }
                    Spacer(Modifier.height(8.dp))
                }
                Words(viewModel, Modifier.fillMaxWidth().weight(1f))
            }
        }
    }
}

/** “Transcribe” — “Save” once there is a text —, “Replay piece” and the two switches. Scrolls sideways where it is narrow. */
@Composable
private fun Head(viewModel: PlayerViewModel) {
    val context = LocalContext.current
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        when (VoiceSession.phase) {
            VoiceSession.Phase.IDLE -> SkPill(stringResource(R.string.sk_voice_transcribe), main = true, icon = Icons.Rounded.GraphicEq, enabled = !VoiceSession.busy) { VoiceSession.transcribe(context) }
            VoiceSession.Phase.DECODING -> SkPill(stringResource(R.string.sk_voice_transcribing, VoiceSession.progress), main = true, icon = Icons.Rounded.GraphicEq, enabled = false) { }
            VoiceSession.Phase.READY -> {
                SkPill(stringResource(R.string.sk_voice_save), main = true, icon = Icons.Rounded.Check, enabled = !VoiceSession.busy) { VoiceSession.save(context) }
                SkPill(stringResource(R.string.sk_voice_replay_piece), icon = Icons.Rounded.Replay) { VoiceSession.playPiece { viewModel.unpause() } }
            }
        }
        Switch(stringResource(R.string.sk_voice_stop_at_word), VoiceSession.stopAtWord) { VoiceSession.switchStop(it) }
        Switch(stringResource(R.string.sk_voice_replay), VoiceSession.replay) { VoiceSession.switchReplay(it) }
    }
}

@Composable
private fun Switch(label: String, on: Boolean, set: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        SkSwitch(on, set, small = true)
        Spacer(Modifier.width(6.dp))
        Text(label, color = SkUi.color(SkRole.PANEL_TEXT), fontSize = SkUi.size(SkSize.LABEL_SIZE).sp, maxLines = 1)
    }
}

/** The text as words. A tap plays from the word; a long press opens it for correction. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Words(viewModel: PlayerViewModel, modifier: Modifier) {
    if (VoiceSession.words.isEmpty()) {
        Text(stringResource(R.string.sk_voice_hint), color = SkUi.color(SkRole.TEXT_NOTE), fontSize = SkUi.size(SkSize.LABEL_SIZE).sp, modifier = modifier)
        return
    }
    FlowRow(modifier.verticalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        VoiceSession.words.forEach { word ->
            key(word.id) {
                Chip(
                    word, lit = word.id == VoiceSession.lit, looping = word.id == VoiceSession.looping, open = word.id == VoiceSession.open,
                    onTap = { VoiceSession.playWord(word) { viewModel.unpause() } },
                    onHold = { VoiceSession.open = word.id },
                )
            }
        }
    }
}

/**
 * A word. Never filled: a thin frame for a known word, a dashed dim one for a doubtful word, the
 * thick frame and bold for the word being played; a word 白い熊 has corrected is underlined.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun Chip(word: VoiceSession.Word, lit: Boolean, looping: Boolean, open: Boolean, onTap: () -> Unit, onHold: () -> Unit) {
    val shape = skPillShape()
    val strong = lit || looping || open
    val frame = SkUi.color(SkRole.PILL_FRAME)
    val dim = SkUi.color(SkRole.SWITCH_OFF)
    val width = skPillWidth(strong)
    val view = remember { BringIntoViewRequester() }
    LaunchedEffect(lit) { if (lit) runCatching { view.bringIntoView() } }
    val outline = when {
        strong || !word.doubtful -> Modifier.border(width, frame, shape)
        else -> Modifier.drawBehind {
            val stroke = width.toPx()
            drawRoundRect(
                dim, topLeft = Offset(stroke / 2, stroke / 2), size = Size(size.width - stroke, size.height - stroke),
                cornerRadius = CornerRadius(size.height / 2), style = Stroke(stroke, pathEffect = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 4.dp.toPx()))),
            )
        }
    }
    Text(
        (if (looping) "↻ " else "") + word.text,
        color = SkUi.color(if (word.doubtful && !strong) SkRole.SWITCH_OFF else SkRole.PILL_TEXT),
        fontSize = (SkUi.size(SkSize.LABEL_SIZE) + 2).sp, fontWeight = if (strong) FontWeight.Bold else FontWeight.Normal,
        textDecoration = if (word.corrected) TextDecoration.Underline else null,
        modifier = Modifier.bringIntoViewRequester(view).clip(shape).background(SkUi.color(SkRole.PILL_GROUND)).then(outline)
            .combinedClickable(role = Role.Button, onLongClick = onHold, onClick = onTap).padding(horizontal = 12.dp, vertical = 6.dp),
    )
}

/** One word, opened: kxkb's alternatives as pills, a field for anything else, and the five operations. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Correction(word: VoiceSession.Word, modifier: Modifier) {
    val context = LocalContext.current
    val words = VoiceSession.words
    val at = words.indexOfFirst { it.id == word.id }
    val next = words.getOrNull(at + 1)
    val before = words.getOrNull(at - 1)
    var written by remember { mutableStateOf(word.text) }
    val free = !VoiceSession.busy
    val shape = RoundedCornerShape(16.dp)

    // What is written, with single spaces; a split needs exactly two words.
    fun text(two: Boolean): String? {
        val clean = written.trim().replace(Regex("\\s+"), " ")
        return if (clean.isEmpty() || (two && clean.count { it == ' ' } != 1)) null else clean
    }

    Column(modifier.clip(shape).border(SkUi.dp(SkSize.PILL_REGULAR), SkUi.color(SkRole.PANEL_FRAME), shape).padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(word.text, color = SkUi.color(SkRole.PANEL_TEXT), fontSize = 24.sp, fontWeight = FontWeight.Bold)
        if (word.recognized.isNotEmpty() && word.recognized != word.text) {
            Text(stringResource(R.string.sk_voice_recognized, word.recognized), color = SkUi.color(SkRole.TEXT_NOTE), fontSize = SkUi.size(SkSize.NOTE_SIZE).sp)
        }
        if (word.alternatives.isNotEmpty()) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                word.alternatives.forEach { other ->
                    SkPill(other, enabled = free) { VoiceSession.correct(context, "replace") { putString("word", word.id); putString("text", other) } }
                }
            }
        }
        // The field names its word to kxkb, which may show the alternatives on its candidate bar.
        val field = RoundedCornerShape(10.dp)
        Box(Modifier.fillMaxWidth().border(SkUi.dp(SkSize.PILL_REGULAR), SkUi.color(SkRole.FIELD_FRAME), field).padding(horizontal = 12.dp, vertical = 10.dp)) {
            if (written.isEmpty()) Text(stringResource(R.string.sk_voice_field_hint), color = SkUi.color(SkRole.TEXT_NOTE), fontSize = SkUi.size(SkSize.LABEL_SIZE).sp)
            BasicTextField(
                written, { written = it }, Modifier.fillMaxWidth(), singleLine = true,
                textStyle = TextStyle(color = SkUi.color(SkRole.FIELD_TEXT), fontSize = SkUi.size(SkSize.LABEL_SIZE).sp),
                cursorBrush = SolidColor(SkUi.color(SkRole.FIELD_CURSOR)),
                keyboardOptions = KeyboardOptions(platformImeOptions = PlatformImeOptions("shiroikuma.kxkb.voice=${VoiceSession.utterance}:${word.id}")),
            )
        }
        Text(stringResource(R.string.sk_voice_field_note), color = SkUi.color(SkRole.TEXT_NOTE), fontSize = SkUi.size(SkSize.NOTE_SIZE).sp)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            SkPill(stringResource(R.string.sk_voice_op_replace), main = true, enabled = free && written.isNotBlank()) {
                VoiceSession.correct(context, "replace") { putString("word", word.id); putString("text", written.trim()) }
            }
            SkPill(stringResource(R.string.sk_voice_op_accept), enabled = free) { VoiceSession.correct(context, "accept") { putString("word", word.id) } }
            SkPill(stringResource(R.string.sk_voice_op_split), enabled = free && text(true) != null) {
                val two = text(true) ?: return@SkPill
                val head = VoiceSession.playheadMs()
                VoiceSession.correct(context, "split") {
                    putString("word", word.id); putString("text", two)
                    if (head != null && head > word.startMs && head < word.endMs) putInt("boundary_ms", head)
                }
            }
            SkPill(stringResource(R.string.sk_voice_op_merge), enabled = free && next != null) {
                VoiceSession.correct(context, "merge") { putStringArray("words", arrayOf(word.id, next!!.id)) }
            }
            SkPill(stringResource(R.string.sk_voice_op_insert_before), enabled = free && written.isNotBlank()) {
                val new = text(false) ?: return@SkPill
                val head = VoiceSession.playheadMs()
                VoiceSession.correct(context, "insert") { before?.let { putString("after", it.id) }; putString("text", new); head?.let { putInt("boundary_ms", it) } }
            }
            SkPill(stringResource(R.string.sk_voice_op_insert_after), enabled = free && written.isNotBlank()) {
                val new = text(false) ?: return@SkPill
                val head = VoiceSession.playheadMs()
                VoiceSession.correct(context, "insert") { putString("after", word.id); putString("text", new); head?.let { putInt("boundary_ms", it) } }
            }
            SkPill(stringResource(R.string.sk_voice_op_delete), destructive = true, enabled = free) { VoiceSession.correct(context, "delete") { putString("word", word.id) } }
            SkPill(stringResource(R.string.sk_voice_op_close)) { VoiceSession.open = null }
        }
    }
}
