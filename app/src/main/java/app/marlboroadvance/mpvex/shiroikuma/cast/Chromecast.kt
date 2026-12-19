package app.marlboroadvance.mpvex.shiroikuma.cast

import android.content.Context
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.OutputStream
import java.net.InetSocketAddress
import java.security.SecureRandom
import java.security.cert.X509Certificate
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLSocket
import javax.net.ssl.X509TrustManager

/**
 * 白い熊 Cast: the Chromecast side of a TV, spoken to directly — a TLS connection to port 8009
 * carrying length-prefixed protobuf frames with JSON inside. No Google library is involved.
 * The receiver is Google's "Default Media Receiver", which plays an address it is given and
 * draws handed-over WebVTT subtitles in the look it is told.
 */
object Chromecast {
    private const val APP = "CC1AD845"
    private const val NS_CONN = "urn:x-cast:com.google.cast.tp.connection"
    private const val NS_HB = "urn:x-cast:com.google.cast.tp.heartbeat"
    private const val NS_RECV = "urn:x-cast:com.google.cast.receiver"
    private const val NS_MEDIA = "urn:x-cast:com.google.cast.media"

    /** Listens for Chromecast devices for [waitMs] and returns those that could be resolved. */
    fun discover(context: Context, waitMs: Long = 3500): List<CastDevice> {
        val nsd = context.getSystemService(Context.NSD_SERVICE) as? NsdManager ?: return emptyList()
        val found = ConcurrentLinkedQueue<NsdServiceInfo>()
        val out = ConcurrentHashMap<String, CastDevice>()
        val listener = object : NsdManager.DiscoveryListener {
            override fun onDiscoveryStarted(type: String) {}
            override fun onDiscoveryStopped(type: String) {}
            override fun onStartDiscoveryFailed(type: String, code: Int) {}
            override fun onStopDiscoveryFailed(type: String, code: Int) {}
            override fun onServiceFound(info: NsdServiceInfo) { found += info }
            override fun onServiceLost(info: NsdServiceInfo) {}
        }
        val started = runCatching { nsd.discoverServices("_googlecast._tcp", NsdManager.PROTOCOL_DNS_SD, listener) }.isSuccess
        if (!started) return emptyList()
        val end = System.currentTimeMillis() + waitMs
        val seen = HashSet<String>()
        try {
            // The system resolves one service at a time, so they are taken in turn.
            while (System.currentTimeMillis() < end) {
                val info = found.poll()
                if (info == null) { Thread.sleep(100); continue }
                if (!seen.add(info.serviceName)) continue
                val done = LinkedBlockingQueue<Boolean>()
                @Suppress("DEPRECATION")
                runCatching {
                    nsd.resolveService(info, object : NsdManager.ResolveListener {
                        override fun onResolveFailed(i: NsdServiceInfo, code: Int) { done.offer(false) }
                        override fun onServiceResolved(i: NsdServiceInfo) {
                            @Suppress("DEPRECATION")
                            val host = i.host?.hostAddress
                            if (host != null) {
                                val txt = i.attributes
                                val name = txt["fn"]?.let { String(it, Charsets.UTF_8) }?.takeIf { it.isNotBlank() } ?: i.serviceName
                                val id = txt["id"]?.let { String(it, Charsets.UTF_8) }?.takeIf { it.isNotBlank() } ?: i.serviceName
                                out[id] = CastDevice(CastKind.CHROMECAST, id, name, host, if (i.port > 0) i.port else 8009)
                            }
                            done.offer(true)
                        }
                    })
                }.onFailure { done.offer(false) }
                done.poll(2500, TimeUnit.MILLISECONDS)
            }
        } finally {
            runCatching { nsd.stopServiceDiscovery(listener) }
        }
        return out.values.sortedBy { it.name }
    }

    // ---- the wire: protobuf "CastMessage", written and read by hand ----

    private fun varint(o: OutputStream, value: Int) { var n = value; while (true) { val b = n and 0x7F; n = n ushr 7; o.write(if (n != 0) b or 0x80 else b); if (n == 0) return } }
    private fun field(o: OutputStream, num: Int, s: String) { val b = s.toByteArray(Charsets.UTF_8); varint(o, num shl 3 or 2); varint(o, b.size); o.write(b) }

    private fun frame(src: String, dst: String, ns: String, payload: String): ByteArray {
        val m = ByteArrayOutputStream()
        varint(m, 1 shl 3); varint(m, 0)          // protocol_version = CASTV2_1_0
        field(m, 2, src); field(m, 3, dst); field(m, 4, ns)
        varint(m, 5 shl 3); varint(m, 0)          // payload_type = STRING
        field(m, 6, payload)
        val body = m.toByteArray()
        return byteArrayOf((body.size ushr 24).toByte(), (body.size ushr 16).toByte(), (body.size ushr 8).toByte(), body.size.toByte()) + body
    }

    private class Message(val src: String, val ns: String, val json: JSONObject)

    private fun parse(buf: ByteArray): Message {
        val f = HashMap<Int, ByteArray>()
        var i = 0
        fun rv(): Int { var n = 0; var sh = 0; while (i < buf.size) { val b = buf[i++].toInt() and 0xFF; n = n or ((b and 0x7F) shl sh); sh += 7; if (b and 0x80 == 0) break }; return n }
        while (i < buf.size) {
            val key = rv(); val num = key ushr 3
            when (key and 7) {
                0 -> rv()
                2 -> { val l = rv(); if (l < 0 || i + l > buf.size) break; f[num] = buf.copyOfRange(i, i + l); i += l }
                else -> break
            }
        }
        fun s(n: Int) = f[n]?.toString(Charsets.UTF_8).orEmpty()
        return Message(s(2), s(4), runCatching { JSONObject(s(6)) }.getOrDefault(JSONObject()))
    }

    class Route(private val device: CastDevice) : CastRoute {
        private val socket: SSLSocket
        private val out: OutputStream
        private val closed = AtomicBoolean(false)
        private val ids = AtomicInteger(0)
        private val waiting = ConcurrentHashMap<Int, LinkedBlockingQueue<JSONObject>>()
        private var transport = ""
        private var session = ""
        @Volatile private var mediaSession = -1
        @Volatile private var media: JSONObject? = null
        @Volatile private var mediaSeen = false
        @Volatile private var volume = -1
        @Volatile private var muted = false
        @Volatile private var loading = false

        init {
            // A Chromecast presents a certificate of its own device; there is nothing to check it against.
            val trustAll = object : X509TrustManager {
                override fun checkClientTrusted(c: Array<out X509Certificate>?, a: String?) {}
                override fun checkServerTrusted(c: Array<out X509Certificate>?, a: String?) {}
                override fun getAcceptedIssuers(): Array<X509Certificate> = arrayOf()
            }
            val ctx = SSLContext.getInstance("TLS").apply { init(null, arrayOf(trustAll), SecureRandom()) }
            val raw = java.net.Socket()
            raw.connect(InetSocketAddress(device.host, device.port), 6000)
            socket = ctx.socketFactory.createSocket(raw, device.host, device.port, true) as SSLSocket
            socket.startHandshake()
            out = socket.outputStream
            Thread({ readLoop() }, "sk-cast-read").apply { isDaemon = true }.start()
            Thread({ while (!closed.get()) { runCatching { send("receiver-0", NS_HB, JSONObject().put("type", "PING")) }; Thread.sleep(5000) } }, "sk-cast-ping").apply { isDaemon = true }.start()
            send("receiver-0", NS_CONN, JSONObject().put("type", "CONNECT"))
            launch()
        }

        private fun send(dst: String, ns: String, obj: JSONObject) {
            val bytes = frame("sender-0", dst, ns, obj.toString())
            synchronized(out) { out.write(bytes); out.flush() }
        }

        private fun readLoop() {
            try {
                val inp = DataInputStream(socket.inputStream)
                while (!closed.get()) {
                    val len = inp.readInt()
                    if (len <= 0 || len > 4 shl 20) break
                    val buf = ByteArray(len); inp.readFully(buf)
                    val m = parse(buf); val j = m.json; val type = j.optString("type")
                    when {
                        m.ns == NS_HB && type == "PING" -> runCatching { send(m.src, NS_HB, JSONObject().put("type", "PONG")) }
                        type == "RECEIVER_STATUS" -> receiver(j.optJSONObject("status"))
                        type == "MEDIA_STATUS" -> {
                            val first = j.optJSONArray("status")?.optJSONObject(0)
                            // A partial status keeps what the last full one said about the media.
                            if (first != null) { if (!first.has("media")) media?.optJSONObject("media")?.let { first.put("media", it) }; mediaSession = first.optInt("mediaSessionId", mediaSession) }
                            media = first; mediaSeen = true
                        }
                        type == "CLOSE" && m.src == transport -> { media = null; mediaSeen = true }
                    }
                    waiting[j.optInt("requestId", 0)]?.offer(j)
                }
            } catch (_: Exception) {
            } finally { closed.set(true) }
        }

        private fun receiver(status: JSONObject?) {
            status ?: return
            status.optJSONObject("volume")?.let { v ->
                if (v.has("level")) volume = (v.optDouble("level", 0.0) * 100).toInt().coerceIn(0, 100)
                muted = v.optBoolean("muted", muted)
            }
        }

        private fun request(dst: String, ns: String, obj: JSONObject, waitMs: Long = 10_000): JSONObject? {
            if (closed.get()) throw CastException("closed")
            val id = ids.incrementAndGet()
            val q = LinkedBlockingQueue<JSONObject>()
            waiting[id] = q
            return try { send(dst, ns, obj.put("requestId", id)); q.poll(waitMs, TimeUnit.MILLISECONDS) } finally { waiting.remove(id) }
        }

        private fun app(status: JSONObject?): JSONObject? {
            val apps = status?.optJSONObject("status")?.optJSONArray("applications") ?: return null
            for (i in 0 until apps.length()) apps.optJSONObject(i)?.let { if (it.optString("appId") == APP) return it }
            return null
        }

        private fun launch() {
            var a = app(request("receiver-0", NS_RECV, JSONObject().put("type", "GET_STATUS")))
            if (a == null) {
                val r = request("receiver-0", NS_RECV, JSONObject().put("type", "LAUNCH").put("appId", APP), 20_000)
                a = app(r)
                var tries = 0
                while (a == null && tries++ < 20) { Thread.sleep(500); a = app(request("receiver-0", NS_RECV, JSONObject().put("type", "GET_STATUS"))) }
            }
            if (a == null) throw CastException("launch")
            transport = a.optString("transportId"); session = a.optString("sessionId")
            send(transport, NS_CONN, JSONObject().put("type", "CONNECT"))
        }

        private fun mediaRequest(obj: JSONObject, waitMs: Long = 10_000): JSONObject? = request(transport, NS_MEDIA, obj.put("mediaSessionId", mediaSession), waitMs)

        override fun load(url: String, title: String, size: Long, mime: String, startSec: Double, subtitles: List<CastSubtitle>, active: Int, look: CastSubtitleLook?) {
            loading = true
            try {
                val m = JSONObject().put("contentId", url).put("contentType", mime).put("streamType", "BUFFERED")
                    .put("metadata", JSONObject().put("metadataType", 0).put("title", title))
                if (subtitles.isNotEmpty()) {
                    val tracks = JSONArray()
                    for (s in subtitles) tracks.put(JSONObject().put("trackId", s.place).put("type", "TEXT").put("trackContentId", s.url).put("trackContentType", "text/vtt")
                        .put("subtype", "SUBTITLES").put("language", s.lang).put("name", s.name))
                    m.put("tracks", tracks)
                    if (look != null) m.put("textTrackStyle", style(look))
                }
                val req = JSONObject().put("type", "LOAD").put("media", m).put("autoplay", true).put("currentTime", startSec)
                if (subtitles.isNotEmpty()) req.put("activeTrackIds", JSONArray().apply { if (active > 0) put(active) })
                media = null; mediaSeen = false
                val r = request(transport, NS_MEDIA, req, 40_000) ?: throw CastException("timeout")
                if (r.optString("type") != "MEDIA_STATUS") throw CastException(r.optString("type"))
                // The receiver accepts a video it cannot play and drops it a moment later, without a
                // word: so it is watched for a few seconds before the load counts as done.
                val end = System.currentTimeMillis() + 15_000
                var good = 0
                while (System.currentTimeMillis() < end) {
                    Thread.sleep(500)
                    val now = media
                    if (mediaSeen && now == null) throw CastException("dropped")
                    val state = now?.optString("playerState")
                    if (now != null && state == "IDLE" && now.optString("idleReason").let { it == "ERROR" || it == "CANCELLED" }) throw CastException("dropped")
                    if (state == "PLAYING" && now.optDouble("currentTime", 0.0) > startSec + 0.5) { if (++good >= 4) return } else if (state != "PLAYING") good = 0
                }
                if (media == null) throw CastException("dropped")
            } finally { loading = false }
        }

        private fun style(l: CastSubtitleLook) = JSONObject()
            .put("foregroundColor", l.text).put("backgroundColor", l.ground).put("windowType", "NONE")
            .put("edgeType", "OUTLINE").put("edgeColor", l.edge).put("fontScale", l.scale).put("fontGenericFamily", "SANS_SERIF")
            .put("fontStyle", if (l.bold && l.italic) "BOLD_ITALIC" else if (l.bold) "BOLD" else if (l.italic) "ITALIC" else "NORMAL")

        override fun play() { mediaRequest(JSONObject().put("type", "PLAY")) }
        override fun pause() { mediaRequest(JSONObject().put("type", "PAUSE")) }
        override fun seek(sec: Double) { mediaRequest(JSONObject().put("type", "SEEK").put("currentTime", sec)) }
        override fun subtitle(place: Int): Boolean {
            val r = mediaRequest(JSONObject().put("type", "EDIT_TRACKS_INFO").put("activeTrackIds", JSONArray().apply { if (place > 0) put(place) }))
            return r?.optString("type") == "MEDIA_STATUS"
        }
        override fun volume(percent: Int) {
            request("receiver-0", NS_RECV, JSONObject().put("type", "SET_VOLUME").put("volume", JSONObject().put("level", percent.coerceIn(0, 100) / 100.0)))
            volume = percent.coerceIn(0, 100)
        }
        override fun mute(on: Boolean) {
            request("receiver-0", NS_RECV, JSONObject().put("type", "SET_VOLUME").put("volume", JSONObject().put("muted", on)))
            muted = on
        }

        override fun status(): CastStatus {
            if (closed.get()) return CastStatus(CastPlay.GONE, 0.0, 0.0, volume, muted)
            if (!loading) request(transport, NS_MEDIA, JSONObject().put("type", "GET_STATUS"), 4000)
            val m = media
            val play = when {
                loading -> CastPlay.LOADING
                m == null -> CastPlay.STOPPED
                else -> when (m.optString("playerState")) {
                    "PLAYING" -> CastPlay.PLAYING
                    "PAUSED" -> CastPlay.PAUSED
                    "BUFFERING", "LOADING" -> CastPlay.LOADING
                    else -> CastPlay.STOPPED
                }
            }
            return CastStatus(play, m?.optDouble("currentTime", 0.0) ?: 0.0, m?.optJSONObject("media")?.optDouble("duration", 0.0) ?: 0.0, volume, muted)
        }

        override fun stop() {
            runCatching { if (media != null) mediaRequest(JSONObject().put("type", "STOP"), 3000) }
            runCatching { if (session.isNotEmpty()) request("receiver-0", NS_RECV, JSONObject().put("type", "STOP").put("sessionId", session), 3000) }
        }

        override fun close() { closed.set(true); runCatching { socket.close() } }
    }
}
