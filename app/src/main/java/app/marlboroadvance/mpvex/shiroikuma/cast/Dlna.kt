package app.marlboroadvance.mpvex.shiroikuma.cast

import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.HttpURLConnection
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.SocketTimeoutException
import java.net.URL

/**
 * 白い熊 Cast: the TV's own player, reached as a UPnP/DLNA renderer. Discovery by SSDP every time
 * (the renderer's port changes between its restarts), control by SOAP. Everything here was first
 * proven against the TV from a PC — the comments say what that taught.
 */
object Dlna {
    private const val AVT = "urn:schemas-upnp-org:service:AVTransport:1"
    private const val RC = "urn:schemas-upnp-org:service:RenderingControl:1"

    /** Asks the network for renderers and reads the description of each one that answers. */
    fun discover(waitMs: Int = 3500): List<CastDevice> {
        val locations = LinkedHashMap<String, String>()   // location -> the uuid it was announced under
        runCatching {
            DatagramSocket(null).use { s ->
                s.reuseAddress = true
                s.bind(InetSocketAddress(0))
                s.soTimeout = 500
                val msg = ("M-SEARCH * HTTP/1.1\r\nHOST: 239.255.255.250:1900\r\nMAN: \"ssdp:discover\"\r\nMX: 1\r\nST: $AVT\r\n\r\n").toByteArray()
                val to = InetAddress.getByName("239.255.255.250")
                val end = System.currentTimeMillis() + waitMs
                var sent = 0L
                val buf = ByteArray(4096)
                while (System.currentTimeMillis() < end) {
                    // Asked again every second: a TV waking from standby misses the first question.
                    if (System.currentTimeMillis() - sent > 1000) { runCatching { s.send(DatagramPacket(msg, msg.size, to, 1900)) }; sent = System.currentTimeMillis() }
                    val p = DatagramPacket(buf, buf.size)
                    try { s.receive(p) } catch (_: SocketTimeoutException) { continue }
                    val text = String(p.data, 0, p.length)
                    val usn = Regex("(?im)^usn:\\s*(uuid:[^:\\s]+)").find(text)?.groupValues?.get(1).orEmpty()
                    Regex("(?im)^location:\\s*(\\S+)").find(text)?.groupValues?.get(1)?.let { locations[it] = usn }
                }
            }
        }
        // A TV that has been off keeps announcing its player while the player itself is down and
        // refuses every connection. Such a one is listed as not answering, so that it is not
        // simply missing; restarting the TV brings it back.
        return locations.mapNotNull { (location, usn) ->
            try { describe(location) } catch (e: Exception) {
                val host = runCatching { URL(location).host }.getOrNull()
                if (e is java.net.ConnectException && host != null && usn.isNotEmpty()) CastDevice(CastKind.DLNA, usn, host, host, answering = false) else null
            }
        }.distinctBy { it.id }
    }

    private fun describe(location: String): CastDevice? {
        val xml = http(location, null, null, null) ?: return null
        fun tag(src: String, name: String) = Regex("<$name>\\s*([^<]*?)\\s*</$name>").find(src)?.groupValues?.get(1)
        val udn = tag(xml, "UDN") ?: return null
        val name = tag(xml, "friendlyName")?.let(::unescape) ?: udn
        val base = URL(tag(xml, "URLBase") ?: location)
        fun control(service: String): String {
            val block = Regex("<service>(.*?)</service>", RegexOption.DOT_MATCHES_ALL).findAll(xml).map { it.groupValues[1] }.firstOrNull { it.contains(service) } ?: return ""
            val c = tag(block, "controlURL") ?: return ""
            return URL(base, c).toString()
        }
        val av = control(AVT)
        if (av.isEmpty()) return null
        return CastDevice(CastKind.DLNA, udn, name, base.host, base.port, av, control(RC))
    }

    private fun http(url: String, action: String?, service: String?, body: String?): String? {
        val c = URL(url).openConnection() as HttpURLConnection
        c.connectTimeout = 5000; c.readTimeout = 10000
        return try {
            if (body != null) {
                c.requestMethod = "POST"; c.doOutput = true
                c.setRequestProperty("Content-Type", "text/xml; charset=\"utf-8\"")
                c.setRequestProperty("SOAPACTION", "\"$service#$action\"")
                c.outputStream.use { it.write(body.toByteArray()) }
            }
            val code = c.responseCode
            val text = (if (code in 200..299) c.inputStream else c.errorStream)?.use { it.readBytes().toString(Charsets.UTF_8) }.orEmpty()
            if (code !in 200..299) throw CastException("HTTP $code ${Regex("<errorDescription>([^<]*)").find(text)?.groupValues?.get(1).orEmpty()}".trim())
            text
        } finally { c.disconnect() }
    }

    private fun soap(control: String, service: String, action: String, args: String = ""): String {
        val body = "<?xml version=\"1.0\" encoding=\"utf-8\"?><s:Envelope xmlns:s=\"http://schemas.xmlsoap.org/soap/envelope/\" s:encodingStyle=\"http://schemas.xmlsoap.org/soap/encoding/\"><s:Body>" +
            "<u:$action xmlns:u=\"$service\"><InstanceID>0</InstanceID>$args</u:$action></s:Body></s:Envelope>"
        return http(control, action, service, body).orEmpty()
    }

    private fun escape(s: String) = s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;")
    private fun unescape(s: String) = s.replace("&lt;", "<").replace("&gt;", ">").replace("&quot;", "\"").replace("&apos;", "'").replace("&amp;", "&")
    private fun value(xml: String, name: String) = Regex("<$name[^>]*>([^<]*)").find(xml)?.groupValues?.get(1).orEmpty()
    private fun seconds(t: String): Double {
        val p = t.trim().split(':'); if (p.size != 3) return 0.0
        return (p[0].toDoubleOrNull() ?: 0.0) * 3600 + (p[1].toDoubleOrNull() ?: 0.0) * 60 + (p[2].toDoubleOrNull() ?: 0.0)
    }
    private fun clock(sec: Double): String { val s = sec.toLong().coerceAtLeast(0); return "%d:%02d:%02d".format(s / 3600, s / 60 % 60, s % 60) }

    class Route(private val device: CastDevice) : CastRoute {
        private var volume = -1
        private var muted = false
        private var polls = 0
        @Volatile private var loading = false

        private fun av(action: String, args: String = "") = soap(device.avControl, AVT, action, args)
        private fun state() = value(av("GetTransportInfo"), "CurrentTransportState")
        private fun position(): Pair<Double, Double> { val p = av("GetPositionInfo"); return seconds(value(p, "RelTime")) to seconds(value(p, "TrackDuration")) }

        override fun load(url: String, title: String, size: Long, mime: String, startSec: Double, subtitles: List<CastSubtitle>, active: Int, look: CastSubtitleLook?) {
            loading = true
            try {
                // Stop first and wait for it: a new address set on a playing renderer left it hanging.
                runCatching { av("Stop") }
                waitFor(8_000) { state().let { it == "STOPPED" || it == "NO_MEDIA_PRESENT" } }
                val didl = "<DIDL-Lite xmlns=\"urn:schemas-upnp-org:metadata-1-0/DIDL-Lite/\" xmlns:upnp=\"urn:schemas-upnp-org:metadata-1-0/upnp/\" xmlns:dc=\"http://purl.org/dc/elements/1.1/\">" +
                    "<item id=\"sk-cast\" parentID=\"0\" restricted=\"1\"><upnp:class>object.item.videoItem</upnp:class><dc:title>${escape(title)}</dc:title>" +
                    "<res protocolInfo=\"http-get:*:$mime:${CastServer.DLNA_FEATURES}\" size=\"$size\">${escape(url)}</res></item></DIDL-Lite>"
                av("SetAVTransportURI", "<CurrentURI>${escape(url)}</CurrentURI><CurrentURIMetaData>${escape(didl)}</CurrentURIMetaData>")
                Thread.sleep(700)
                av("Play", "<Speed>1</Speed>")
                // The TV may first ask on its screen whether this phone may connect, and waits for the
                // answer; so this waits long. Seeking before the new video really runs hangs the TV.
                val running = waitFor(120_000) { state() == "PLAYING" && position().let { it.second > 0 && it.first >= 1.0 } }
                if (!running) throw CastException("timeout")
                if (startSec > 3) {
                    av("Seek", "<Unit>REL_TIME</Unit><Target>${clock(startSec)}</Target>")
                    waitFor(20_000) { position().first >= startSec - 1 && state() == "PLAYING" }
                }
            } finally { loading = false }
        }

        private fun waitFor(ms: Long, test: () -> Boolean): Boolean {
            val end = System.currentTimeMillis() + ms
            while (System.currentTimeMillis() < end) {
                if (runCatching(test).getOrDefault(false)) return true
                Thread.sleep(500)
            }
            return false
        }

        override fun play() { av("Play", "<Speed>1</Speed>") }
        override fun pause() { av("Pause") }
        override fun seek(sec: Double) { av("Seek", "<Unit>REL_TIME</Unit><Target>${clock(sec)}</Target>") }
        override fun subtitle(place: Int) = false

        override fun volume(percent: Int) {
            if (device.rcControl.isEmpty()) return
            soap(device.rcControl, RC, "SetVolume", "<Channel>Master</Channel><DesiredVolume>${percent.coerceIn(0, 100)}</DesiredVolume>")
            volume = percent.coerceIn(0, 100)
        }

        override fun mute(on: Boolean) {
            if (device.rcControl.isEmpty()) return
            soap(device.rcControl, RC, "SetMute", "<Channel>Master</Channel><DesiredMute>${if (on) 1 else 0}</DesiredMute>")
            muted = on
        }

        override fun status(): CastStatus {
            val st = state()
            val (pos, dur) = position()
            if (device.rcControl.isNotEmpty() && polls++ % 5 == 0) runCatching {
                volume = value(soap(device.rcControl, RC, "GetVolume", "<Channel>Master</Channel>"), "CurrentVolume").toIntOrNull() ?: volume
                muted = value(soap(device.rcControl, RC, "GetMute", "<Channel>Master</Channel>"), "CurrentMute").let { it == "1" || it.equals("true", true) }
            }
            val play = when {
                loading || st == "TRANSITIONING" -> CastPlay.LOADING
                st == "PLAYING" -> CastPlay.PLAYING
                st == "PAUSED_PLAYBACK" -> CastPlay.PAUSED
                else -> CastPlay.STOPPED
            }
            return CastStatus(play, pos, dur, volume, muted)
        }

        override fun stop() { runCatching { av("Stop") } }
        override fun close() {}
    }
}
