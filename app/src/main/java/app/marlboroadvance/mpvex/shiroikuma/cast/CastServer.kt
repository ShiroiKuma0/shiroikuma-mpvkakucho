package app.marlboroadvance.mpvex.shiroikuma.cast

import fi.iki.elonen.NanoHTTPD
import java.io.ByteArrayInputStream
import java.io.File
import java.io.InputStream
import java.nio.ByteBuffer
import java.nio.channels.FileChannel
import java.security.SecureRandom
import java.util.concurrent.ConcurrentHashMap

/**
 * 白い熊 Cast: hands the video to the TV over the local network. Byte ranges are served straight
 * from the file; a "variant" is the same file with a few bytes overwritten on the way out (the
 * track marks of [Mkv.marks]), so the TV sees only the chosen tracks while the file stays as it is.
 * Every address carries a random token, so nothing else on the network can guess it.
 */
class CastServer(
    private val open: () -> FileChannel,
    private val size: Long,
    val mime: String,
    private val extension: String,
) : NanoHTTPD(0) {
    private val token = ByteArray(12).also { SecureRandom().nextBytes(it) }.joinToString("") { "%02x".format(it) }
    private val variants = ConcurrentHashMap<Int, Map<Long, Byte>>()
    private val files = ConcurrentHashMap<String, File>()
    private var next = 0

    /** Registers a set of marks and returns the path of the video as seen through them. */
    @Synchronized
    fun variant(marks: Map<Long, Byte>): String {
        val n = ++next
        variants[n] = marks
        return "/$token/v$n.$extension"
    }

    /** Registers a subtitle file and returns its path. */
    fun subtitle(name: String, file: File): String {
        files[name] = file
        return "/$token/s/$name"
    }

    override fun serve(session: IHTTPSession): Response {
        if (session.method == Method.OPTIONS) {
            return cors(newFixedLengthResponse(Response.Status.NO_CONTENT, MIME_PLAINTEXT, "")).also {
                it.addHeader("Access-Control-Allow-Methods", "GET, HEAD, OPTIONS")
                it.addHeader("Access-Control-Allow-Headers", "Range, Content-Type")
            }
        }
        val path = session.uri.substringBefore('?')
        if (!path.startsWith("/$token/")) return notFound()
        val rest = path.removePrefix("/$token/")
        if (rest.startsWith("s/")) {
            val f = files[rest.removePrefix("s/")] ?: return notFound()
            if (!f.isFile) return notFound()
            return cors(newFixedLengthResponse(Response.Status.OK, "text/vtt; charset=utf-8", f.inputStream(), f.length()))
        }
        val n = Regex("v(\\d+)\\.[A-Za-z0-9]+").matchEntire(rest)?.groupValues?.get(1)?.toIntOrNull() ?: return notFound()
        val marks = variants[n] ?: return notFound()

        var start = 0L; var end = size - 1; var status: Response.IStatus = Response.Status.OK
        val range = Regex("bytes=(\\d*)-(\\d*)").find(session.headers["range"].orEmpty())
        if (range != null && (range.groupValues[1].isNotEmpty() || range.groupValues[2].isNotEmpty())) {
            val a = range.groupValues[1]; val b = range.groupValues[2]
            if (a.isNotEmpty()) { start = a.toLong(); end = if (b.isNotEmpty()) b.toLong() else size - 1 }
            else start = maxOf(0, size - b.toLong())
            end = minOf(end, size - 1)
            status = Response.Status.PARTIAL_CONTENT
            if (start > end) {
                return cors(newFixedLengthResponse(Response.Status.RANGE_NOT_SATISFIABLE, MIME_PLAINTEXT, "")).also { it.addHeader("Content-Range", "bytes */$size") }
            }
        }
        val length = end - start + 1
        val body: InputStream = if (session.method == Method.HEAD) ByteArrayInputStream(ByteArray(0)) else RangeStream(open(), start, end + 1, marks)
        val r = newFixedLengthResponse(status, mime, body, length)
        if (session.method == Method.HEAD) r.addHeader("Content-Length", length.toString())
        r.addHeader("Accept-Ranges", "bytes")
        if (status == Response.Status.PARTIAL_CONTENT) r.addHeader("Content-Range", "bytes $start-$end/$size")
        r.addHeader("transferMode.dlna.org", "Streaming")
        r.addHeader("contentFeatures.dlna.org", DLNA_FEATURES)
        return cors(r)
    }

    private fun cors(r: Response): Response {
        r.addHeader("Access-Control-Allow-Origin", "*")
        r.addHeader("Access-Control-Expose-Headers", "Content-Length, Content-Range, Accept-Ranges")
        return r
    }

    private fun notFound() = newFixedLengthResponse(Response.Status.NOT_FOUND, MIME_PLAINTEXT, "")

    /** The bytes [pos, end) of the file, with the marks laid over them. */
    private class RangeStream(private val ch: FileChannel, private var pos: Long, private val end: Long, private val marks: Map<Long, Byte>) : InputStream() {
        private val lo = marks.keys.minOrNull() ?: Long.MAX_VALUE
        private val hi = marks.keys.maxOrNull() ?: Long.MIN_VALUE
        private val one = ByteArray(1)
        override fun read(): Int = if (read(one, 0, 1) < 0) -1 else one[0].toInt() and 0xFF
        override fun read(b: ByteArray, off: Int, len: Int): Int {
            if (pos >= end) return -1
            if (len == 0) return 0
            val n = minOf(len.toLong(), end - pos).toInt()
            val r = ch.read(ByteBuffer.wrap(b, off, n), pos)
            if (r <= 0) return -1
            if (pos <= hi && pos + r > lo) for ((o, v) in marks) if (o >= pos && o < pos + r) b[off + (o - pos).toInt()] = v
            pos += r
            return r
        }
        override fun available(): Int = minOf(end - pos, Int.MAX_VALUE.toLong()).toInt()
        override fun close() { runCatching { ch.close() } }
    }

    companion object {
        const val DLNA_FEATURES = "DLNA.ORG_OP=01;DLNA.ORG_FLAGS=01700000000000000000000000000000"
    }
}
