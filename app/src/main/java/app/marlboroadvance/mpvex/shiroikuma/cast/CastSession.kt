package app.marlboroadvance.mpvex.shiroikuma.cast

import android.content.Context
import android.net.Uri
import android.os.ParcelFileDescriptor
import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import app.marlboroadvance.mpvex.R
import app.marlboroadvance.mpvex.preferences.SubtitlesPreferences
import app.marlboroadvance.mpvex.shiroikuma.sk.SkToast
import `is`.xyz.mpv.MPVLib
import org.koin.core.context.GlobalContext
import java.io.File
import java.io.FileInputStream
import java.net.DatagramSocket
import java.net.InetAddress
import java.nio.channels.FileChannel
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicInteger

/**
 * 白い熊 Cast: the one cast of the app — one video on one TV. It owns the file server and the
 * route, keeps the phone's own player paused at the TV's place, and is what the player's controls
 * talk to while a cast runs. Everything that waits on the network runs on [worker]; the state the
 * interface reads is Compose state, written from there.
 */
object CastSession {
    enum class Phase { OFF, CONNECTING, SUBTITLES, LOADING, PLAYING, PAUSED }

    var devices by mutableStateOf<List<CastDevice>>(emptyList()); private set
    var searching by mutableStateOf(false); private set
    var device by mutableStateOf<CastDevice?>(null); private set
    var phase by mutableStateOf(Phase.OFF); private set
    /** The last thing that went wrong, in words; shown in the Cast menu until the next attempt. */
    var problem by mutableStateOf<String?>(null); private set
    var position by mutableStateOf(0.0); private set
    var duration by mutableStateOf(0.0); private set
    var volume by mutableStateOf(-1); private set
    var muted by mutableStateOf(false); private set
    var lastId by mutableStateOf(""); private set

    val active: Boolean get() = device != null
    val paused: Boolean get() = phase != Phase.PLAYING

    private lateinit var app: Context
    private val worker = Executors.newSingleThreadExecutor { Thread(it, "sk-cast").apply { isDaemon = true } }
    private val queued = AtomicInteger(0)
    private var route: CastRoute? = null
    private var server: CastServer? = null
    private var pfd: ParcelFileDescriptor? = null
    private var info: MkvInfo? = null
    private var base = ""
    private var title = ""
    private var size = 0L
    private var mime = "video/x-matroska"
    private var subtitleFiles: Map<Int, File> = emptyMap()
    private var loadedAudio = -1
    private var loadedSubtitle = -1
    @Volatile private var generation = 0
    @Volatile private var volumeHeld = 0L
    private val volumeQueued = java.util.concurrent.atomic.AtomicBoolean(false)

    fun init(context: Context) {
        app = context.applicationContext
        lastId = app.getSharedPreferences("sk_cast", Context.MODE_PRIVATE).getString("last", "").orEmpty()
    }

    private fun run(task: () -> Unit) {
        queued.incrementAndGet()
        worker.execute { try { task() } catch (e: Throwable) { android.util.Log.e("SkCast", "task failed", e) } finally { queued.decrementAndGet() } }
    }

    private fun say(@StringRes text: Int, vararg args: Any) { SkToast.show(app.getString(text, *args), long = true) }

    // ---- finding TVs ----

    fun search() {
        if (searching) return
        searching = true
        val lock = runCatching {
            (app.getSystemService(Context.WIFI_SERVICE) as android.net.wifi.WifiManager).createMulticastLock("sk-cast").apply { setReferenceCounted(false); acquire() }
        }.getOrNull()
        Thread({
            try {
                var dlna: List<CastDevice> = emptyList(); var chrome: List<CastDevice> = emptyList()
                val a = Thread { dlna = runCatching { Dlna.discover() }.getOrDefault(emptyList()) }
                val b = Thread { chrome = runCatching { Chromecast.discover(app) }.getOrDefault(emptyList()) }
                a.start(); b.start(); a.join(); b.join()
                // A TV that did not answer this time stays listed while it is the one being cast to.
                // A player that does not answer cannot say its name; the TV's Chromecast side knows it.
                val named = dlna.map { d -> if (d.answering) d else d.copy(name = chrome.firstOrNull { it.host == d.host }?.name ?: d.host) }
                val now = named.sortedBy { it.name } + chrome
                devices = device?.let { d -> if (now.none { it.kind == d.kind && it.id == d.id }) now + d else now } ?: now
            } finally {
                runCatching { lock?.release() }
                searching = false
            }
        }, "sk-cast-search").apply { isDaemon = true }.start()
    }

    // ---- starting and stopping ----

    fun start(target: CastDevice) {
        val mine = ++generation
        problem = null
        run {
            if (device != null) teardown(stopTv = true, syncLocal = false)
            if (mine != generation) return@run
            device = target; phase = Phase.CONNECTING
            try {
                sourcePath = MPVLib.getPropertyString("path").orEmpty()
                val startAt = MPVLib.getPropertyDouble("time-pos") ?: 0.0
                MPVLib.setPropertyBoolean("pause", true)
                position = startAt; duration = MPVLib.getPropertyDouble("duration") ?: 0.0
                openSource()
                val srv = server ?: throw CastException("local")
                srv.start(fi.iki.elonen.NanoHTTPD.SOCKET_READ_TIMEOUT, true)
                base = "http://${localAddress(target.host)}:${srv.listeningPort}"
                route = if (target.kind == CastKind.DLNA) Dlna.Route(target) else Chromecast.Route(target)
                if (target.kind == CastKind.CHROMECAST) readSubtitles()
                if (mine != generation) return@run
                loadOrOtherAudio(startAt)
                CastService.start(app, target.name); serving = true
                lastId = target.id
                app.getSharedPreferences("sk_cast", Context.MODE_PRIVATE).edit().putString("last", target.id).apply()
                poll(mine)
            } catch (e: Throwable) {
                android.util.Log.e("SkCast", "start failed", e)
                fail(e, target)
            }
        }
    }

    private fun fail(e: Throwable, target: CastDevice) {
        val text = when {
            e is CastException && e.message == "local" -> R.string.sk_cast_err_local
            e is CastException && e.message == "dropped" -> R.string.sk_cast_err_dropped
            e is CastException && (e.message == "LOAD_FAILED" || e.message == "LOAD_CANCELLED" || e.message == "INVALID_REQUEST") -> R.string.sk_cast_err_dropped
            e is CastException && e.message == "timeout" -> R.string.sk_cast_err_timeout
            else -> R.string.sk_cast_err_connect
        }
        teardown(stopTv = true, syncLocal = false)
        problem = app.getString(text, target.name)
        say(text, target.name)
    }

    /** Stops the cast; the phone's player stays paused at the place the TV had reached. */
    fun stop(syncLocal: Boolean = true) {
        if (!active) return
        generation++
        run { teardown(stopTv = true, syncLocal = syncLocal) }
    }

    private fun teardown(stopTv: Boolean, syncLocal: Boolean) {
        val r = route; route = null
        if (r != null) { if (stopTv) runCatching { r.stop() }; runCatching { r.close() } }
        runCatching { server?.stop() }; server = null
        runCatching { pfd?.close() }; pfd = null
        info = null; subtitleFiles = emptyMap(); loadedAudio = -1; loadedSubtitle = -1
        val was = device
        device = null; phase = Phase.OFF
        if (was != null) {
            if (syncLocal && position > 0) runCatching { MPVLib.command("seek", position.toString(), "absolute+exact") }
            if (serving) runCatching { CastService.stop(app) }
            serving = false
        }
    }

    // ---- the file ----

    private fun openSource() {
        val path = MPVLib.getPropertyString("path").orEmpty()
        val file: File = when {
            path.startsWith("/") -> File(path)
            path.startsWith("fd://") -> File("/proc/self/fd/${path.removePrefix("fd://").toIntOrNull() ?: throw CastException("local")}")
            path.startsWith("content://") -> {
                val p = app.contentResolver.openFileDescriptor(Uri.parse(path), "r") ?: throw CastException("local")
                pfd = p
                File("/proc/self/fd/${p.fd}")
            }
            path.startsWith("file://") -> File(Uri.parse(path).path ?: throw CastException("local"))
            else -> throw CastException("local")
        }
        val open: () -> FileChannel = { FileInputStream(file).channel }
        val first = runCatching { open() }.getOrNull() ?: throw CastException("local")
        first.use { ch ->
            size = ch.size()
            if (size <= 0) throw CastException("local")
            info = Mkv.read(ch)
        }
        title = MPVLib.getPropertyString("media-title")?.takeIf { it.isNotBlank() } ?: file.name
        val named = (MPVLib.getPropertyString("filename") ?: title).substringAfterLast('.', "").lowercase()
        val ext = when {
            info != null -> if (named == "webm") "webm" else "mkv"
            named in setOf("mp4", "m4v", "mov", "avi", "ts", "mpg", "mpeg", "wmv", "flv", "webm", "mkv") -> named
            else -> "mp4"
        }
        mime = when (ext) {
            "mkv" -> "video/x-matroska"; "webm" -> "video/webm"; "avi" -> "video/x-msvideo"; "ts" -> "video/mp2t"
            "mpg", "mpeg" -> "video/mpeg"; "mov" -> "video/quicktime"; "wmv" -> "video/x-ms-wmv"; "flv" -> "video/x-flv"
            else -> "video/mp4"
        }
        server = CastServer(open, size, mime, ext)
        this.sourceKey = "${path.hashCode().toUInt().toString(16)}-${size.toString(16)}-${title.hashCode().toUInt().toString(16)}"
        this.opener = open
    }

    private var sourceKey = ""
    private var sourcePath = ""
    private var serving = false
    private var opener: (() -> FileChannel)? = null

    /** The phone's address as the TV sees it: the one the system would send from to reach the TV. */
    private fun localAddress(host: String): String = DatagramSocket().use { s ->
        s.connect(InetAddress.getByName(host), 9)
        s.localAddress.hostAddress ?: throw CastException("connect")
    }

    /** Chromecast is handed the subtitles as files of their own, so the text tracks are read out of the video once. */
    private fun readSubtitles() {
        val i = info ?: return
        if (i.subtitles.none { it.isText }) return
        val dir = File(app.cacheDir, "cast-subtitles")
        val cached = i.subtitles.indices.map { it + 1 }.associateWith { File(dir, "$sourceKey-$it.vtt") }.filter { it.value.isFile }
        val wanted = i.subtitles.withIndex().filter { it.value.isText }.map { it.index + 1 }
        if (cached.keys.containsAll(wanted)) { subtitleFiles = cached; return }
        phase = Phase.SUBTITLES
        dir.listFiles()?.filter { !it.name.startsWith(sourceKey) }?.forEach { it.delete() }   // one video at a time
        val mine = generation
        subtitleFiles = opener!!().use { ch -> Mkv.subtitles(ch, i, dir, sourceKey) { mine != generation } }
    }

    // ---- what the TV is given ----

    private fun mpvTrack(property: String, count: Int): Int {
        val id = runCatching { MPVLib.getPropertyInt(property) }.getOrNull() ?: 0
        return if (id in 1..count) id else 0
    }

    private fun load(at: Double) {
        val r = route ?: return
        val srv = server ?: return
        val d = device ?: return
        phase = Phase.LOADING
        val i = info
        val audio = if (i != null) mpvTrack("aid", i.audio.size) else 0
        val subtitle = if (i != null) mpvTrack("sid", i.subtitles.size) else 0
        if (d.kind == CastKind.DLNA) {
            val url = base + srv.variant(if (i != null) Mkv.marks(i, audio, subtitle) else emptyMap())
            r.load(url, title, size, mime, at, emptyList(), 0, null)
        } else {
            val url = base + srv.variant(if (i != null) Mkv.marks(i, audio, 0) else emptyMap())
            val subs = subtitleFiles.toSortedMap().map { (place, file) ->
                val t = i!!.subtitles[place - 1]
                CastSubtitle(place, base + srv.subtitle(file.name, file), t.lang.ifEmpty { "und" }, t.name.ifEmpty { t.lang })
            }
            if (subtitle > 0 && subtitle !in subtitleFiles) say(R.string.sk_cast_err_picture_subtitles)
            r.load(url, title, size, mime, at, subs, if (subtitle in subtitleFiles) subtitle else 0, look())
        }
        loadedAudio = audio; loadedSubtitle = subtitle
        phase = Phase.PLAYING
    }

    /**
     * Loads the video; when a Chromecast drops it — it does that without a word when it cannot
     * play the sound format — the other audio tracks are tried in turn, and the app says which
     * one plays. The phone's own choice follows, so the audio sheet shows the truth.
     */
    private fun loadOrOtherAudio(at: Double) {
        try { load(at); return } catch (e: CastException) {
            val i = info
            if (e.message != "dropped" || device?.kind != CastKind.CHROMECAST || i == null || i.audio.size < 2) throw e
            val first = mpvTrack("aid", i.audio.size)
            for (n in 1..i.audio.size) {
                if (n == first) continue
                MPVLib.setPropertyInt("aid", n)
                Thread.sleep(200)
                try { load(at) } catch (again: CastException) { if (again.message == "dropped") continue else throw again }
                val t = i.audio[n - 1]
                say(R.string.sk_cast_other_audio, n, t.name.ifEmpty { t.lang })
                return
            }
            if (first > 0) MPVLib.setPropertyInt("aid", first)
            throw e
        }
    }

    private fun look(): CastSubtitleLook? = runCatching {
        val p = GlobalContext.get().get<SubtitlesPreferences>()
        fun hex(argb: Int) = "#%06X%02X".format(argb and 0xFFFFFF, argb ushr 24)
        CastSubtitleLook(hex(p.textColor.get()), hex(p.borderColor.get()), hex(p.backgroundColor.get()), (p.fontSize.get() / 55.0 * 0.9).coerceIn(0.5, 2.0), p.bold.get(), p.italic.get())
    }.getOrNull()

    /**
     * Called after the audio or subtitle track was changed in the player: the TV follows. Its own
     * player and a change of audio need the video set anew, which returns to the same place;
     * a Chromecast changes handed-over subtitles on the spot.
     */
    fun tracksChanged() {
        if (!active) return
        val mine = generation
        run {
            Thread.sleep(200)   // let mpv take the new choice in
            if (mine != generation) return@run
            val i = info ?: return@run
            val d = device ?: return@run
            val r = route ?: return@run
            val audio = mpvTrack("aid", i.audio.size)
            val subtitle = mpvTrack("sid", i.subtitles.size)
            if (audio == loadedAudio && subtitle == loadedSubtitle) return@run
            try {
                if (d.kind == CastKind.CHROMECAST && audio == loadedAudio) {
                    if (subtitle > 0 && subtitle !in subtitleFiles) say(R.string.sk_cast_err_picture_subtitles)
                    r.subtitle(if (subtitle in subtitleFiles) subtitle else 0)
                    loadedSubtitle = subtitle
                } else loadOrOtherAudio(position)
            } catch (e: Throwable) {
                android.util.Log.e("SkCast", "track change failed", e)
                fail(e, d)
            }
        }
    }

    // ---- the remote ----

    fun toggle() { if (phase == Phase.PLAYING) pause() else if (phase == Phase.PAUSED) play() }
    fun play() { val r = route ?: return; if (phase == Phase.PAUSED) phase = Phase.PLAYING; run { runCatching { r.play() } } }
    fun pause() { val r = route ?: return; if (phase == Phase.PLAYING) phase = Phase.PAUSED; run { runCatching { r.pause() } } }

    fun seekTo(sec: Double) {
        val r = route ?: return
        val to = sec.coerceIn(0.0, if (duration > 0) duration else Double.MAX_VALUE)
        position = to; held = System.currentTimeMillis()
        // The seek bar reports every step of a drag; the TV is told once the finger rests.
        pendingSeek?.cancel(false)
        pendingSeek = timer.schedule({ held = System.currentTimeMillis(); run { runCatching { r.seek(to) } } }, 300, java.util.concurrent.TimeUnit.MILLISECONDS)
    }
    fun seekBy(sec: Int) = seekTo(position + sec)

    fun volume(percent: Int) {
        val r = route ?: return
        volume = percent.coerceIn(0, 100); volumeHeld = System.currentTimeMillis()
        // A swipe reports many steps: one send waits at a time, and it takes the newest value.
        if (volumeQueued.compareAndSet(false, true)) run { volumeQueued.set(false); val v = volume; volumeHeld = System.currentTimeMillis(); runCatching { r.volume(v) } }
    }
    fun mute(on: Boolean) {
        val r = route ?: return
        muted = on; volumeHeld = System.currentTimeMillis()
        run { runCatching { r.mute(on) } }
    }

    @Volatile private var held = 0L
    private val timer = Executors.newSingleThreadScheduledExecutor { Thread(it, "sk-cast-timer").apply { isDaemon = true } }
    private var pendingSeek: java.util.concurrent.ScheduledFuture<*>? = null

    /** Asks the TV once a second where it is; ends the cast when the TV has stopped by itself or is gone. */
    private fun poll(mine: Int) {
        Thread({
            var stopped = 0; var failed = 0
            while (mine == generation && device != null) {
                Thread.sleep(1000)
                val r = route ?: break
                if (queued.get() > 0) continue
                if (mine != generation) break
                // One video at a time: when the player moves on to another file, the cast ends.
                if (MPVLib.getPropertyString("path").orEmpty() != sourcePath) { generation++; run { teardown(stopTv = true, syncLocal = false) }; break }
                val s = try { r.status().also { failed = 0 } } catch (e: Throwable) { if (++failed >= 12) { end(mine, R.string.sk_cast_err_lost); break }; continue }
                if (mine != generation) break
                val now = System.currentTimeMillis()
                if (s.duration > 0) duration = s.duration
                if (now - held > 2500 && (s.play == CastPlay.PLAYING || s.play == CastPlay.PAUSED)) position = s.position
                if (now - volumeHeld > 2500) { if (s.volume >= 0) volume = s.volume; muted = s.muted }
                when (s.play) {
                    CastPlay.PLAYING -> { phase = Phase.PLAYING; stopped = 0 }
                    CastPlay.PAUSED -> { phase = Phase.PAUSED; stopped = 0 }
                    CastPlay.LOADING -> { stopped = 0 }
                    CastPlay.STOPPED, CastPlay.GONE -> if (++stopped >= 3) { end(mine, if (s.play == CastPlay.GONE) R.string.sk_cast_err_lost else null); break }
                }
                // The phone's own player is left alone while the cast runs: its picture is covered, and
                // the place to save is taken from here. It is moved to the TV's place once, at the end.
            }
        }, "sk-cast-poll").apply { isDaemon = true }.start()
    }

    private fun end(mine: Int, @StringRes why: Int?) {
        if (mine != generation) return
        generation++
        val name = device?.name.orEmpty()
        run {
            teardown(stopTv = false, syncLocal = true)
            if (why != null) { problem = app.getString(why, name); say(why, name) } else say(R.string.sk_cast_ended, name)
        }
    }
}
