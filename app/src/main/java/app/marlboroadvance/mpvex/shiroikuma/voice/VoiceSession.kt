package app.marlboroadvance.mpvex.shiroikuma.voice

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.ParcelFileDescriptor
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import app.marlboroadvance.mpvex.R
import `is`.xyz.mpv.MPVLib
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.util.Locale

// 白い熊 音声覚書 (2026-12-22): a file without a picture gets an interface of its own — the controls
// stay, the player does not close at the end — and a panel in which 白い熊 kxkb transcribes the
// recording and 白い熊 corrects it word by word. Every correction goes to kxkb at once and teaches
// it; kxkb owns the text, this side never rebuilds it.
//
// The contracts: sister-app-contract-kxkb-voice-transcribe.md and sister-app-contract-run-task.md
// (section 3) in ~/git/shiroikuma-jiyusagyoban/docs/.

/** The one transcription of the file in the player: its state for the panel, kxkb's door, and the playing of words. */
object VoiceSession {
    /** Yes / no only. PlayerActivity is exported, so the intent never names the task that gets the text. */
    const val EXTRA_REPLY = "shiroikuma.mpvkakucho.extra.TRANSCRIPT_REPLY"

    private val KXKB: Uri = Uri.parse("content://shiroikuma.kxkb.automation")
    private val JIYU: Uri = Uri.parse("content://shiroikuma.jiyusagyoban.automation")
    private const val TASK = "音声覚書 転写更新 -- [20][877]"
    private const val PROJECT = "音声覚書"
    // 白い熊 kxkb from this version code on only LOOKS when asked with `find_only` (section 9 of the
    // contract). An older one ignores the extra and decodes — so it is never sent to one.
    private const val KXKB_FIND_ONLY = 640423L
    // … and from this one on it decodes a file once more when asked with `again` (section 10).
    private const val KXKB_AGAIN = 640424L

    // A word's times are estimates — spread over its phrase by the words' lengths, off by a few
    // hundred ms — so a tap plays from a little before the word, and “Replay” loops it with as much
    // room before and after. Nothing stops at a word.
    // A phrase's times are exact.
    private const val LEAD_MS = 300

    class Word(
        val id: String, val text: String, val recognized: String, val mark: String, val alternatives: List<String>,
        val piece: Int, val startMs: Int, val endMs: Int, val timing: String,
    ) {
        val doubtful get() = mark == "low_confidence" || mark == "unknown_word"
        val corrected get() = mark == "replaced" || mark == "corrected"
    }

    class Piece(val startMs: Int, val endMs: Int)
    /** A language kxkb can decode in, named in that language. */
    class Lang(val code: String, val name: String)
    class Status(val text: String, val error: Boolean)
    enum class Phase { IDLE, DECODING, READY }

    /** The file in the player has no picture (a cover does not count). */
    var audio by mutableStateOf(false); private set
    var phase by mutableStateOf(Phase.IDLE); private set
    var progress by mutableStateOf(0); private set
    var words by mutableStateOf<List<Word>>(emptyList()); private set
    var pieces by mutableStateOf<List<Piece>>(emptyList()); private set
    var utterance by mutableStateOf<String?>(null); private set
    var busy by mutableStateOf(false); private set
    /** The language the text was decoded in, as a code; how sure kxkb was where it detected it; and what it offers. */
    var language by mutableStateOf<String?>(null); private set
    var confidence by mutableStateOf<Float?>(null); private set
    var languages by mutableStateOf<List<Lang>>(emptyList()); private set
    /** 白い熊 has gone through the memo in kxkb. */
    var reviewed by mutableStateOf(false); private set
    /** Decoding the memo again would lose something: a word corrected or replaced here, or a review. */
    val loses get() = reviewed || words.any { it.corrected }
    /** The kxkb on this phone can decode a file once more. */
    var mayAgain by mutableStateOf(false); private set
    var status by mutableStateOf<Status?>(null); private set

    /** The word the playhead is in. */
    var lit by mutableStateOf<String?>(null); private set
    /** The word that loops (“Replay”). */
    var looping by mutableStateOf<String?>(null); private set
    /** “Replay”: a tap on a word loops it until it is tapped again. */
    var replay by mutableStateOf(false); private set
    /** The word opened for correction. */
    var open by mutableStateOf<String?>(null)


    private var text = ""
    private var revision = 0
    private var file: String? = null      // what mpv plays; a new one ends the transcription shown
    private var path: String? = null      // a real path, for kxkb and for the task
    private var uri: Uri? = null          // otherwise: what the file is opened from
    /** The caller asked for the text: the file is a memo opened from Emacs, and “Save” files it there. */
    var reply by mutableStateOf(false); private set
    /** Rises with every file loaded; the panel asks kxkb for a memo's words when it changes. */
    var loaded by mutableStateOf(0); private set
    private var stopAt: Double? = null    // seconds; playback halts when the playhead passes it
    private var stopFrom = 0.0            // … once it has been seen inside the span that starts here
    private var stopArmed = false

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var work: Job? = null
    private var ticker: Job? = null

    // ---- the file ---------------------------------------------------------------------------

    /** After mpv has loaded a file: is it sound alone, and where does it come from. */
    fun fileLoaded(intent: Intent?) {
        val count = MPVLib.getPropertyInt("track-list/count") ?: 0
        var sound = false
        var picture = false
        for (i in 0 until count) {
            when (MPVLib.getPropertyString("track-list/$i/type")) {
                "audio" -> sound = true
                "video" -> if (MPVLib.getPropertyBoolean("track-list/$i/albumart") != true) picture = true
            }
        }
        val now = MPVLib.getPropertyString("path")
        if (now != file) forget()
        file = now
        path = when {
            now == null -> null
            now.startsWith("/") -> now
            now.startsWith("file://") -> Uri.parse(now).path
            else -> null
        }
        uri = intent?.data
        if (path == null && uri?.scheme == "file") path = uri?.path
        reply = intent?.getBooleanExtra(EXTRA_REPLY, false) == true
        audio = sound && !picture
        loaded++
        // Words are a fraction of a second long: every seek lands exactly, at any length of file.
        if (audio) MPVLib.setPropertyString("hr-seek", "yes")
    }

    /** The player closes. */
    fun leave() {
        forget()
        audio = false
        file = null
    }

    private fun forget() {
        if (looping != null) runCatching { clearLoop() }
        work?.cancel(); work = null
        ticker?.cancel(); ticker = null
        phase = Phase.IDLE; progress = 0; words = emptyList(); pieces = emptyList(); utterance = null
        busy = false; status = null; lit = null; open = null; stopAt = null; text = ""; revision = 0
        language = null; confidence = null; languages = emptyList(); reviewed = false
    }

    // ---- kxkb -------------------------------------------------------------------------------

    private fun call(context: Context, door: Uri, method: String, extras: Bundle): Bundle? =
        try { context.contentResolver.call(door, method, null, extras) } catch (e: Exception) { null }

    private fun say(context: Context, result: String?) {
        val id = when {
            result == null -> R.string.sk_voice_err_unavailable
            result.startsWith("ERR:locked") -> R.string.sk_voice_err_locked
            result.startsWith("ERR:no_model") -> R.string.sk_voice_err_no_model
            result.startsWith("ERR:unreadable") -> R.string.sk_voice_err_unreadable
            result.startsWith("ERR:format") -> R.string.sk_voice_err_format
            result.startsWith("ERR:stale") -> R.string.sk_voice_err_stale
            result.startsWith("ERR:not_done") -> R.string.sk_voice_err_not_done
            result.startsWith("ERR:not_adjacent") -> R.string.sk_voice_err_not_adjacent
            result.startsWith("ERR:bad_text") -> R.string.sk_voice_err_bad_text
            result.startsWith("ERR:unknown_word") -> R.string.sk_voice_err_unknown_word
            result.startsWith("ERR:unknown_op") -> R.string.sk_voice_err_unknown_op
            else -> 0
        }
        status = Status(if (id != 0) context.getString(id) else context.getString(R.string.sk_voice_err_other, result), true)
    }

    private fun ok(bundle: Bundle?) = bundle?.getString("result")?.startsWith("OK") == true

    /** Takes the text and the words as kxkb gives them; they are never put together here. */
    private fun take(bundle: Bundle) {
        revision = bundle.getInt("revision", revision)
        text = bundle.getString("text") ?: text
        bundle.getString("words")?.let { words = parseWords(it) }
        bundle.getString("pieces")?.let { json ->
            val array = JSONArray(json)
            pieces = List(array.length()) { i -> array.getJSONObject(i).let { Piece(it.optInt("start_ms"), it.optInt("end_ms")) } }
        }
        bundle.getString("language")?.takeIf { it.isNotEmpty() && it != "auto" }?.let { language = it }
        if (bundle.containsKey("reviewed")) reviewed = bundle.getBoolean("reviewed")
        confidence = if (bundle.containsKey("language_confidence")) bundle.getFloat("language_confidence") else null
        bundle.getString("languages")?.let { json ->
            runCatching {
                val array = JSONArray(json)
                languages = List(array.length()) { i -> array.getJSONObject(i).let { Lang(it.optString("code"), it.optString("name")) } }
            }
        }
        if (open != null && words.none { it.id == open }) open = null
        if (looping != null && words.none { it.id == looping }) clearLoop()
    }

    private fun parseWords(json: String): List<Word> {
        val array = JSONArray(json)
        return List(array.length()) { i ->
            val o = array.getJSONObject(i)
            val alternatives = o.optJSONArray("alternatives")
            Word(
                id = o.getString("id"), text = o.optString("text"), recognized = o.optString("recognized"), mark = o.optString("mark", "none"),
                alternatives = if (alternatives == null) emptyList() else List(alternatives.length()) { alternatives.getString(it) },
                piece = o.optInt("piece"), startMs = o.optInt("start_ms"), endMs = o.optInt("end_ms"), timing = o.optString("timing", "estimated"),
            )
        }
    }

    private fun kxkbCode(app: Context): Long = runCatching {
        val info = app.packageManager.getPackageInfo("shiroikuma.kxkb", 0)
        if (android.os.Build.VERSION.SDK_INT >= 28) info.longVersionCode else @Suppress("DEPRECATION") info.versionCode.toLong()
    }.getOrDefault(0L)

    /**
     * After a file has loaded: is it transcribed already? Only asks — nothing is decoded, nothing
     * kept —, so it is asked about every sound file. Silent where there is nothing, or where kxkb
     * is too old to only look.
     */
    fun find(context: Context) {
        if (kxkbCode(context.applicationContext) >= KXKB_FIND_ONLY) transcribe(context, findOnly = true)
    }

    /** `voice_transcribe` for the file in the player — by its path, or by a descriptor — with [more]. A file that cannot be handed over answers `no_file`. */
    private suspend fun start(app: Context, more: Bundle.() -> Unit): Bundle? = withContext(Dispatchers.IO) {
        val extras = Bundle()
        var descriptor: ParcelFileDescriptor? = null
        try {
            val real = path
            if (real != null) extras.putString("path", real)
            else {
                descriptor = uri?.let { runCatching { app.contentResolver.openFileDescriptor(it, "r") }.getOrNull() }
                    ?: return@withContext Bundle().apply { putString("result", "no_file") }
                extras.putParcelable("fd", descriptor)
            }
            (path ?: uri?.lastPathSegment)?.substringAfterLast('/')?.let { extras.putString("name", it) }
            extras.more()
            call(app, KXKB, "voice_transcribe", extras)
        } finally {
            runCatching { descriptor?.close() }
        }
    }

    /** Waits for the words of [id], showing the progress. */
    private suspend fun await(app: Context, id: String) {
        utterance = id
        phase = Phase.DECODING
        busy = false
        while (scope.isActive) {
            val now = withContext(Dispatchers.IO) { call(app, KXKB, "voice_status", Bundle().apply { putString("utterance", id) }) }
            if (!ok(now)) { say(app, now?.getString("result")); phase = Phase.IDLE; return }
            when (now!!.getString("state")) {
                "done" -> { take(now); phase = Phase.READY; follow(); return }
                "failed" -> {
                    // kxkb says why, in its own words, where it knows.
                    val why = now.getString("error")?.trim().orEmpty()
                    status = Status(
                        when {
                            why.isEmpty() -> app.getString(R.string.sk_voice_err_failed)
                            why == "format" -> app.getString(R.string.sk_voice_err_format)
                            else -> app.getString(R.string.sk_voice_err_failed_with, why)
                        }, true,
                    )
                    phase = Phase.IDLE; return
                }
                else -> progress = now.getInt("progress", 0)
            }
            delay(1000)
        }
    }

    /** “Transcribe”: starts the decoding in kxkb, or finds the utterance of this file again, and waits for the words. */
    fun transcribe(context: Context, findOnly: Boolean = false) {
        if (busy || phase != Phase.IDLE) return
        val app = context.applicationContext
        busy = true; status = null
        mayAgain = kxkbCode(app) >= KXKB_AGAIN
        work = scope.launch {
            val started = start(app) { if (findOnly) putBoolean("find_only", true) }
            val id = started?.getString("utterance")
            // Only looking: no transcription, or no answer, leaves the panel as it is — no error for a piece of music.
            if (findOnly && (!ok(started) || id == null)) { busy = false; return@launch }
            if (started?.getString("result") == "no_file") {
                status = Status(app.getString(R.string.sk_voice_err_no_file), true); busy = false; return@launch
            }
            if (!ok(started) || id == null) { say(app, started?.getString("result")); busy = false; return@launch }
            await(app, id)
        }
    }

    /**
     * “Transcribe again”: kxkb decodes the file once more — in [code], or in the language it detects
     * where [code] is null. The memo's words and corrections are gone with it (the panel has said
     * so); the ids are new, so everything shown is dropped and read again.
     */
    fun again(context: Context, code: String?) {
        if (busy || phase != Phase.READY || !mayAgain) return
        val app = context.applicationContext
        busy = true; status = null
        work = scope.launch {
            val started = start(app) { putBoolean("again", true); if (code != null) putString("language", code) }
            val id = started?.getString("utterance")
            if (started?.getString("result") == "no_file") {
                status = Status(app.getString(R.string.sk_voice_err_no_file), true); busy = false; return@launch
            }
            if (!ok(started) || id == null) { say(app, started?.getString("result")); busy = false; return@launch }
            ticker?.cancel(); ticker = null
            if (looping != null) clearLoop()
            words = emptyList(); pieces = emptyList(); open = null; lit = null; stopAt = null; text = ""; progress = 0
            language = null; confidence = null; reviewed = false
            await(app, id)
        }
    }

    /** One operation of the contract's section 3 on the words; the answer replaces everything shown. */
    fun correct(context: Context, op: String, fill: Bundle.() -> Unit) {
        val id = utterance ?: return
        if (busy) return
        val app = context.applicationContext
        busy = true; status = null
        scope.launch {
            val extras = Bundle().apply { putString("utterance", id); putInt("revision", revision); putString("op", op); fill() }
            val answer = withContext(Dispatchers.IO) { call(app, KXKB, "voice_correct", extras) }
            val result = answer?.getString("result")
            when {
                ok(answer) -> { take(answer!!); open = null }
                // A refusal may still bring the text as it stands now (stale, not_done, not_adjacent, bad_text, unknown_word).
                else -> { if (answer?.containsKey("words") == true) take(answer); say(app, result) }
            }
            busy = false
        }
    }

    /** “Save”: the remaining words are accepted in kxkb, and — where the caller asked — the text goes to 自由作業盤's one task. */
    fun save(context: Context) {
        val id = utterance ?: return
        if (busy) return
        val app = context.applicationContext
        busy = true; status = null
        scope.launch {
            val accepted = withContext(Dispatchers.IO) { call(app, KXKB, "voice_accept", Bundle().apply { putString("utterance", id) }) }
            if (!ok(accepted)) { say(app, accepted?.getString("result")); busy = false; return@launch }
            take(accepted!!)
            // A recording with no speech: there is no transcription to file.
            if (text.isBlank()) { status = Status(app.getString(R.string.sk_voice_no_speech), false); busy = false; return@launch }
            if (!reply) { status = Status(app.getString(R.string.sk_voice_saved), false); busy = false; return@launch }
            val at = java.text.SimpleDateFormat("HH:mm", Locale.ROOT).format(java.util.Date())
            val extras = Bundle().apply {
                putString("task", TASK); putString("project", PROJECT)
                putString("audio", path ?: uri?.toString() ?: ""); putString("text", text)
            }
            val result = withContext(Dispatchers.IO) { call(app, JIYU, "run_task", extras) }?.getString("result")
            status = when {
                result?.startsWith("OK:running") == true -> Status(app.getString(R.string.sk_voice_sent, at), false)
                result?.startsWith("OK") == true -> Status(app.getString(R.string.sk_voice_saved_emacs, at), false)
                else -> Status(app.getString(R.string.sk_voice_err_task, result ?: "—"), true)
            }
            busy = false
        }
    }

    // ---- playing ----------------------------------------------------------------------------

    /** Lights the word under the playhead, and halts playback where “stop at word” asked for it. */
    private fun follow() {
        ticker?.cancel()
        ticker = scope.launch(Dispatchers.Default) {
            while (isActive) {
                val at = MPVLib.getPropertyDouble("time-pos")
                if (at != null) {
                    val ms = (at * 1000).toInt()
                    lit = words.firstOrNull { ms >= it.startMs && ms < it.endMs }?.id
                    val halt = stopAt
                    if (halt != null) {
                        // A seek takes a moment: until it has landed the playhead still shows the old
                        // place, which may lie behind the end of the phrase. So the stop counts only
                        // once the playhead has been seen inside the phrase.
                        if (!stopArmed) { if (at >= stopFrom - 0.05 && at < halt) stopArmed = true }
                        else if (at >= halt) {
                            stopAt = null
                            MPVLib.setPropertyBoolean("pause", true)
                        }
                    }
                }
                delay(20)
            }
        }
    }

    private fun seek(seconds: Double) = MPVLib.command("seek", String.format(Locale.ROOT, "%.3f", seconds), "absolute+exact")

    private fun clearLoop() {
        looping = null
        MPVLib.setPropertyString("ab-loop-a", "no")
        MPVLib.setPropertyString("ab-loop-b", "no")
    }

    /**
     * A tap on a word: plays from it — from a little before it, its time being an estimate — and goes
     * on. With “Replay” on it loops, from a little before the word to a little after it, until the
     * word is tapped again.
     */
    fun playWord(word: Word, play: () -> Unit) {
        stopAt = null
        if (looping == word.id) { clearLoop(); return }
        if (looping != null) clearLoop()
        val from = (word.startMs - LEAD_MS).coerceAtLeast(0) / 1000.0
        if (replay) {
            MPVLib.setPropertyDouble("ab-loop-a", from)
            MPVLib.setPropertyDouble("ab-loop-b", (word.endMs + LEAD_MS) / 1000.0)
            looping = word.id
        }
        seek(from)
        play()
    }

    fun switchReplay(on: Boolean) { replay = on; if (!on && looping != null) clearLoop() }

    /** “Replay phrase”: the phrase under the playhead from its start to its end, where it halts — its times are exact. */
    fun playPiece(play: () -> Unit) {
        val ms = ((MPVLib.getPropertyDouble("time-pos") ?: 0.0) * 1000).toInt()
        val piece = pieces.firstOrNull { ms >= it.startMs && ms < it.endMs } ?: pieces.lastOrNull { ms >= it.startMs } ?: pieces.firstOrNull() ?: return
        if (looping != null) clearLoop()
        val from = piece.startMs.coerceAtLeast(0) / 1000.0
        stopArmed = false; stopFrom = from; stopAt = piece.endMs / 1000.0
        seek(from)
        play()
    }

    /** The playhead in ms, as the proposed boundary of a split or an insertion. */
    fun playheadMs(): Int? = MPVLib.getPropertyDouble("time-pos")?.let { (it * 1000).toInt() }
}
