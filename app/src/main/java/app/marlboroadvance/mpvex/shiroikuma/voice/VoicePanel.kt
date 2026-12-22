package app.marlboroadvance.mpvex.shiroikuma.voice

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QuestionMark
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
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
import app.marlboroadvance.mpvex.shiroikuma.sk.SkChoiceChip
import app.marlboroadvance.mpvex.shiroikuma.sk.SkDialog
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
// row of buttons at the top, over the play button and the seek bar. From top to bottom: the heading,
// the text as running words, and under a line the legend, the switches, the named actions and what
// became of the text. One layout for every width; on
// the three-panel screen the correction stands beside the words, otherwise above them, so that the
// keyboard never covers it.

private val CLEAR_TOP = 64.dp       // the row of buttons at the top
private val CLEAR_BOTTOM = 164.dp   // the seek bar, the play button and the rows of buttons over it, and room above the play button
private val WIDE = 840.dp           // from here the correction is a column at the right

@Composable
fun VoicePanel(viewModel: PlayerViewModel) {
    if (!VoiceSession.audio) return
    val context = LocalContext.current
    // A memo opened from Emacs is transcribed already: its words are asked for at once. Any other
    // sound file is only asked about (a kxkb that can only look), and otherwise waits for
    // “Transcribe” — a piece of music is not handed to kxkb for decoding unasked.
    LaunchedEffect(VoiceSession.loaded) { if (VoiceSession.reply) VoiceSession.transcribe(context) else VoiceSession.find(context) }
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
                .padding(horizontal = 14.dp, vertical = 10.dp),
        ) {
            Title()
            Spacer(Modifier.height(8.dp))
            val word = VoiceSession.words.firstOrNull { it.id == VoiceSession.open }
            if (wide) {
                Row(Modifier.fillMaxWidth().weight(1f)) {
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
            Foot(viewModel, short = word != null)
        }
    }
}

private val has get() = VoiceSession.phase == VoiceSession.Phase.READY && VoiceSession.words.isNotEmpty()

/** The heading — underlined as wide as its own text — and, once there is a text, how many words it has and how they stand. */
@Composable
private fun Title() {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Rounded.GraphicEq, null, tint = SkUi.color(SkRole.ICON_CONTACT), modifier = Modifier.size(26.dp))
        Spacer(Modifier.width(8.dp))
        Column(Modifier.width(IntrinsicSize.Max)) {
            Text(stringResource(R.string.sk_voice_title), color = SkUi.color(SkRole.PANEL_TEXT), fontSize = (SkUi.size(SkSize.LABEL_SIZE) + 3).sp, fontWeight = FontWeight.Bold, maxLines = 1)
            Box(Modifier.fillMaxWidth().height(2.dp).background(SkUi.color(SkRole.PANEL_TEXT)))
        }
        Spacer(Modifier.weight(1f))
        if (has) {
            val words = VoiceSession.words
            Text(
                stringResource(R.string.sk_voice_counts, words.size, words.count { it.corrected }, words.count { it.doubtful }),
                color = SkUi.color(SkRole.TEXT_NOTE), fontSize = SkUi.size(SkSize.NOTE_SIZE).sp, maxLines = 1,
            )
        }
    }
}

/** The transcription as a running text. A tap plays from the word; a long press opens it for correction. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Words(viewModel: PlayerViewModel, modifier: Modifier) {
    if (VoiceSession.words.isEmpty()) {
        // No words: being asked for, being decoded, decoded with no speech in it — or not transcribed yet.
        val line = when {
            VoiceSession.phase == VoiceSession.Phase.READY -> R.string.sk_voice_no_speech
            VoiceSession.phase == VoiceSession.Phase.DECODING || VoiceSession.busy -> R.string.sk_voice_loading
            else -> R.string.sk_voice_hint
        }
        Text(stringResource(line), color = SkUi.color(SkRole.TEXT_NOTE), fontSize = SkUi.size(SkSize.LABEL_SIZE).sp, modifier = modifier)
        return
    }
    FlowRow(modifier.verticalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(2.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        VoiceSession.words.forEach { word ->
            key(word.id) {
                WordText(
                    word, lit = word.id == VoiceSession.lit, looping = word.id == VoiceSession.looping, open = word.id == VoiceSession.open,
                    onTap = { VoiceSession.playWord(word) { viewModel.unpause() } },
                    onHold = { VoiceSession.open = word.id },
                )
            }
        }
    }
}

/**
 * A word of the text. The one being played (or looping, or open) stands in the thick pill frame; a
 * word 白い熊 has corrected is green and underlined; a doubtful one is orange over a dashed line.
 * The weight of the letters never changes, so the lines do not move while the text is played.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun WordText(word: VoiceSession.Word, lit: Boolean, looping: Boolean, open: Boolean, onTap: () -> Unit, onHold: () -> Unit) {
    val shape = skPillShape()
    val strong = lit || looping || open
    val ink = SkUi.color(when { word.corrected -> SkRole.ICON_CALL; word.doubtful -> SkRole.ICON_SHARE; else -> SkRole.PANEL_TEXT })
    val view = remember { BringIntoViewRequester() }
    LaunchedEffect(lit) { if (lit) runCatching { view.bringIntoView() } }
    Text(
        (if (looping) "↻ " else "") + word.text, color = ink, fontSize = (SkUi.size(SkSize.LABEL_SIZE) + 6).sp,
        modifier = Modifier.bringIntoViewRequester(view).clip(shape)
            .border(skPillWidth(true), if (strong) SkUi.color(SkRole.PILL_FRAME) else Color.Transparent, shape)
            .drawBehind {
                if (!word.corrected && !word.doubtful) return@drawBehind
                val y = size.height - 6.dp.toPx()
                drawLine(
                    ink, Offset(10.dp.toPx(), y), Offset(size.width - 10.dp.toPx(), y), strokeWidth = 2.dp.toPx(),
                    pathEffect = if (word.doubtful) PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 4.dp.toPx())) else null,
                )
            }
            .combinedClickable(role = Role.Button, onLongClick = onHold, onClick = onTap).padding(horizontal = 10.dp, vertical = 7.dp),
    )
}

/**
 * Under the text: what the marks mean, the “Replay” switch, the actions with their names, and what
 * became of the text. With a word open ([short]) the legend and the note give their room to it.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Foot(viewModel: PlayerViewModel, short: Boolean) {
    val context = LocalContext.current
    var asking by remember { mutableStateOf(false) }
    if (asking) Again(onClose = { asking = false })
    Column(Modifier.fillMaxWidth().padding(top = 6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(SkUi.color(SkRole.PANEL_FRAME)))
        if (has && !short) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Mark(Icons.Rounded.PlayArrow, SkRole.PANEL_TEXT, R.string.sk_voice_legend_playing)
                Mark(Icons.Rounded.Edit, SkRole.ICON_CALL, R.string.sk_voice_legend_corrected)
                Mark(Icons.Rounded.QuestionMark, SkRole.ICON_SHARE, R.string.sk_voice_legend_doubtful)
                Mark(null, SkRole.TEXT_NOTE, R.string.sk_voice_legend_taps)
            }
        }
        if (has) Switch(stringResource(R.string.sk_voice_replay), VoiceSession.replay) { VoiceSession.switchReplay(it) }
        // Never a row that scrolls sideways: a pill in one loses its label.
        FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            when (VoiceSession.phase) {
                VoiceSession.Phase.IDLE -> SkPill(stringResource(R.string.sk_voice_transcribe), main = true, icon = Icons.Rounded.GraphicEq, iconTint = SkUi.color(SkRole.ICON_CONTACT), enabled = !VoiceSession.busy) { VoiceSession.transcribe(context) }
                VoiceSession.Phase.DECODING -> SkPill(stringResource(R.string.sk_voice_transcribing, VoiceSession.progress), main = true, icon = Icons.Rounded.GraphicEq, iconTint = SkUi.color(SkRole.ICON_CONTACT), enabled = false) { }
                VoiceSession.Phase.READY -> {
                  if (has) {
                    SkPill(
                        stringResource(if (VoiceSession.reply) R.string.sk_voice_save_emacs else R.string.sk_voice_confirm_kxkb),
                        main = true, icon = Icons.Rounded.Check, iconTint = SkUi.color(SkRole.ICON_CALL), enabled = !VoiceSession.busy,
                    ) { VoiceSession.save(context) }
                    SkPill(stringResource(R.string.sk_voice_replay_piece), icon = Icons.Rounded.Replay, iconTint = SkUi.color(SkRole.ICON_CONTACT)) { VoiceSession.playPiece { viewModel.unpause() } }
                  }
                  Language { asking = true }
                }
            }
        }
        val status = VoiceSession.status
        if (status != null) {
            val ink = SkUi.color(if (status.error) SkRole.WARNING else SkRole.ICON_CALL)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(if (status.error) Icons.Rounded.ErrorOutline else Icons.Rounded.Check, null, tint = ink, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(6.dp))
                Text(status.text, color = ink, fontSize = SkUi.size(SkSize.LABEL_SIZE).sp, fontWeight = FontWeight.Bold)
            }
        } else if (has && !short) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, tint = SkUi.color(SkRole.ICON_SHARE), modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    stringResource(if (VoiceSession.reply) R.string.sk_voice_goes_emacs else R.string.sk_voice_goes_kxkb),
                    color = SkUi.color(SkRole.TEXT_NOTE), fontSize = SkUi.size(SkSize.NOTE_SIZE).sp,
                )
            }
        }
    }
}

/**
 * The language the memo was decoded in, named in that language. Where kxkb detected it and was not
 * sure — under 60 % — it stands in orange with a question mark and the share. On a kxkb that can
 * decode again it is a pill that opens the choice; on an older one it is only read.
 */
@Composable
private fun Language(open: () -> Unit) {
    val code = VoiceSession.language ?: return
    val name = VoiceSession.languages.firstOrNull { it.code == code }?.name?.takeIf { it.isNotBlank() } ?: code
    val sure = VoiceSession.confidence
    val doubt = sure != null && sure < 0.60f
    val label = if (doubt) stringResource(R.string.sk_voice_language_unsure, name, (sure!! * 100).toInt()) else name
    val orange = SkUi.color(SkRole.ICON_SHARE)
    if (VoiceSession.mayAgain) {
        SkPill(label, icon = Icons.Rounded.Language, iconTint = if (doubt) orange else SkUi.color(SkRole.ICON_CONTACT), opens = true, tone = if (doubt) orange else null, enabled = !VoiceSession.busy, onClick = open)
    } else {
        Row(Modifier.heightIn(min = 40.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Language, null, tint = if (doubt) orange else SkUi.color(SkRole.ICON_CONTACT), modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(6.dp))
            Text(label, color = if (doubt) orange else SkUi.color(SkRole.PANEL_TEXT), fontSize = SkUi.size(SkSize.LABEL_SIZE).sp, maxLines = 1)
        }
    }
}

// The lighter red of 削除 in Emacs: what destroys is red, thin, and never the preferred button.
private val AGAIN_RED = Color(0xFFFF6A5E)

/**
 * “Transcribe again”: the languages kxkb offers, or detection; the warning that the memo's own
 * corrections are lost; and the two buttons — “Cancel” is the main one and stands right-most,
 * the one that destroys is red and thin at its left.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Again(onClose: () -> Unit) {
    val context = LocalContext.current
    val now = VoiceSession.language
    var pick by remember { mutableStateOf(now?.takeIf { code -> VoiceSession.languages.any { it.code == code } }) }
    SkDialog(
        onDismiss = onClose, title = stringResource(R.string.sk_voice_again_title), icon = Icons.Rounded.Language, iconTint = SkUi.color(SkRole.ICON_CONTACT), wide = true,
        buttons = {
            SkPill(stringResource(R.string.sk_voice_again_title), icon = Icons.Rounded.Replay, tone = AGAIN_RED) { onClose(); VoiceSession.again(context, pick) }
            SkPill(stringResource(R.string.sk_cancel), main = true, onClick = onClose)
        },
    ) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SkChoiceChip(stringResource(R.string.sk_voice_again_detect), chosen = pick == null, icon = Icons.Rounded.GraphicEq, tint = SkUi.color(SkRole.ICON_CONTACT)) { pick = null }
            VoiceSession.languages.forEach { language ->
                SkChoiceChip(language.name.ifBlank { language.code }, chosen = pick == language.code) { pick = language.code }
            }
        }
        Spacer(Modifier.height(14.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Warning, null, tint = SkUi.color(SkRole.WARNING), modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.sk_voice_again_warning), color = SkUi.color(SkRole.WARNING), fontSize = SkUi.size(SkSize.LABEL_SIZE).sp)
        }
    }
}

/** One entry of the legend: the mark in its colour, and what it means. */
@Composable
private fun Mark(icon: androidx.compose.ui.graphics.vector.ImageVector?, role: SkRole, label: Int) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (icon != null) {
            Icon(icon, null, tint = SkUi.color(role), modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
        }
        Text(stringResource(label), color = SkUi.color(role), fontSize = SkUi.size(SkSize.NOTE_SIZE).sp, maxLines = 1)
    }
}

@Composable
private fun Switch(label: String, on: Boolean, set: (Boolean) -> Unit) {
    // The whole row is the target — the label too — and it is at least 52 dp high, with room at its sides.
    Row(
        Modifier.clip(skPillShape()).clickable(role = Role.Switch) { set(!on) }.heightIn(min = 52.dp).padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SkSwitch(on, null)
        Spacer(Modifier.width(10.dp))
        Text(label, color = SkUi.color(SkRole.PANEL_TEXT), fontSize = (SkUi.size(SkSize.LABEL_SIZE) + 1).sp, maxLines = 1)
    }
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
        // What kxkb gives as the word's time, and its phrase's: an estimate is not sharp, and this line says so.
        val piece = VoiceSession.pieces.getOrNull(word.piece)
        fun s(ms: Int) = String.format(java.util.Locale.ROOT, "%.2f", ms / 1000.0)
        val timing = stringResource(when (word.timing) { "exact" -> R.string.sk_voice_timing_exact; "set" -> R.string.sk_voice_timing_set; else -> R.string.sk_voice_timing_estimated })
        Text(
            if (piece != null) stringResource(R.string.sk_voice_times, s(word.startMs), s(word.endMs), timing, s(piece.startMs), s(piece.endMs))
            else stringResource(R.string.sk_voice_times_word, s(word.startMs), s(word.endMs), timing),
            color = SkUi.color(SkRole.TEXT_NOTE), fontSize = SkUi.size(SkSize.NOTE_SIZE).sp,
        )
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
