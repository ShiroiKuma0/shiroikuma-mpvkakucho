package app.marlboroadvance.mpvex.shiroikuma.cast

/** Which way a device is reached: the TV's own player (UPnP/DLNA), or its Chromecast side. */
enum class CastKind { DLNA, CHROMECAST }

/** A device found on the network. [id] stays the same across restarts of the device; its address may not. */
data class CastDevice(
    val kind: CastKind,
    val id: String,
    val name: String,
    val host: String,
    val port: Int = 0,
    val avControl: String = "",
    val rcControl: String = "",
    /** False for a TV whose own player announces itself but refuses the connection: listed, not usable. */
    val answering: Boolean = true,
)

/** A subtitle track handed to the TV as a file of its own (Chromecast only). */
class CastSubtitle(val place: Int, val url: String, val lang: String, val name: String)

/** How handed-over subtitles are drawn (Chromecast only): colours as #RRGGBBAA. */
class CastSubtitleLook(val text: String, val edge: String, val ground: String, val scale: Double, val bold: Boolean, val italic: Boolean)

enum class CastPlay { LOADING, PLAYING, PAUSED, STOPPED, GONE }

class CastStatus(val play: CastPlay, val position: Double, val duration: Double, val volume: Int, val muted: Boolean)

class CastException(message: String) : Exception(message)

/** One connection to a TV. Every call blocks, and is made off the main thread. */
interface CastRoute {
    /** Starts [url] at [startSec] and returns once the TV really plays it there. */
    fun load(url: String, title: String, size: Long, mime: String, startSec: Double, subtitles: List<CastSubtitle>, active: Int, look: CastSubtitleLook?)
    fun play()
    fun pause()
    fun seek(sec: Double)
    /** Chooses a handed-over subtitle (0 = none) without reloading; false where the route cannot. */
    fun subtitle(place: Int): Boolean
    fun volume(percent: Int)
    fun mute(on: Boolean)
    fun status(): CastStatus
    fun stop()
    fun close()
}
