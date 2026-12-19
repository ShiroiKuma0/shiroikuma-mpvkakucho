package app.marlboroadvance.mpvex.shiroikuma.cast

import java.io.File
import java.nio.ByteBuffer
import java.nio.channels.FileChannel

// 白い熊 Cast: what the app needs to know of a Matroska file. It finds the track entries and the
// byte offsets of their marks, so that the server can show the TV only the chosen tracks without
// touching the file, and it reads the text subtitle tracks out of the clusters for Chromecast.

/** One TrackEntry: its type (1 video, 2 audio, 0x11 subtitle) and where its marks sit in the file. */
class MkvTrack(
    val number: Long,
    val type: Int,
    val codec: String,
    val codecOff: Long,
    val codecLen: Int,
    /** Offset of the last byte of FlagDefault, or -1 where the element is absent (absent means "default"). */
    val defaultOff: Long,
    val lang: String,
    val name: String,
    val encoded: Boolean,
) {
    val isText get() = !encoded && (codec == "S_TEXT/UTF8" || codec == "S_TEXT/ASS" || codec == "S_TEXT/SSA" || codec == "S_ASS" || codec == "S_SSA" || codec == "S_TEXT/WEBVTT")
    val isAss get() = codec.endsWith("ASS") || codec.endsWith("SSA")
}

class MkvInfo(val tracks: List<MkvTrack>, val timestampScale: Long, val segmentData: Long, val segmentEnd: Long) {
    val audio get() = tracks.filter { it.type == 2 }
    val subtitles get() = tracks.filter { it.type == 0x11 }
}

/** Reads EBML elements by position, through a small window, so that skipping over frames costs one short read. */
internal class Ebml(private val ch: FileChannel) {
    val size: Long = ch.size()
    private val win = ByteBuffer.allocate(512)
    private var winPos = -1L
    private var winLen = 0

    var id = 0L; private set
    var data = 0L; private set
    /** Size of the element's data; -1 when the file says "unknown". */
    var len = 0L; private set

    private fun at(pos: Long): Int {
        if (pos < winPos || pos >= winPos + winLen) {
            win.clear()
            var n = 0
            while (win.hasRemaining()) { val r = ch.read(win, pos + n); if (r <= 0) break; n += r }
            winPos = pos; winLen = n
        }
        val i = pos - winPos
        return if (i < winLen) win.get(i.toInt()).toInt() and 0xFF else -1
    }

    /** Reads the element header at [pos]; false at the end of the file or on bytes that are no header. */
    fun head(pos: Long): Boolean {
        val b0 = at(pos); if (b0 <= 0) return false
        var n = 1; var mask = 0x80
        while (n <= 4 && b0 and mask == 0) { mask = mask shr 1; n++ }
        if (n > 4) return false
        var v = b0.toLong()
        for (i in 1 until n) { val b = at(pos + i); if (b < 0) return false; v = (v shl 8) or b.toLong() }
        id = v
        val s0 = at(pos + n); if (s0 <= 0) return false
        var m = 1; mask = 0x80
        while (m <= 8 && s0 and mask == 0) { mask = mask shr 1; m++ }
        if (m > 8) return false
        var s = (s0 and (mask - 1)).toLong(); var ones = s0 and (mask - 1) == mask - 1
        for (i in 1 until m) { val b = at(pos + n + i); if (b < 0) return false; s = (s shl 8) or b.toLong(); if (b != 0xFF) ones = false }
        data = pos + n + m
        len = if (ones) -1 else s
        return true
    }

    fun uint(pos: Long, n: Long): Long { var v = 0L; for (i in 0 until minOf(n, 8)) v = (v shl 8) or at(pos + i).toLong().and(0xFF); return v }
    fun byte(pos: Long): Int = at(pos)

    fun bytes(pos: Long, n: Int): ByteArray {
        val out = ByteBuffer.allocate(n)
        var got = 0
        while (out.hasRemaining()) { val r = ch.read(out, pos + got); if (r <= 0) break; got += r }
        return if (got == n) out.array() else out.array().copyOf(got)
    }
    fun text(pos: Long, n: Long): String = String(bytes(pos, n.coerceAtMost(4096).toInt()), Charsets.UTF_8).trimEnd('\u0000')
}

object Mkv {
    private const val SEGMENT = 0x18538067L
    private const val INFO = 0x1549A966L
    private const val TRACKS = 0x1654AE6BL
    private const val CLUSTER = 0x1F43B675L
    private val LEVEL1 = setOf(0x114D9B74L, INFO, TRACKS, CLUSTER, 0x1C53BB6BL, 0x1941A469L, 0x1043A770L, 0x1254C367L)

    /** The tracks of the file behind [ch], or null when it is no Matroska file we can read. */
    fun read(ch: FileChannel): MkvInfo? = runCatching {
        val e = Ebml(ch)
        var pos = 0L
        while (e.head(pos)) {
            if (e.id != SEGMENT) { if (e.len < 0) return null; pos = e.data + e.len; continue }
            val segData = e.data
            val segEnd = if (e.len < 0) e.size else minOf(e.size, e.data + e.len)
            var scale = 1_000_000L
            val tracks = ArrayList<MkvTrack>()
            var p = segData
            while (p < segEnd && e.head(p)) {
                val id = e.id; val d = e.data; val l = e.len
                if (id == CLUSTER) break
                if (l < 0) break
                if (id == INFO) {
                    var q = d
                    while (q < d + l && e.head(q)) { if (e.id == 0x2AD7B1L) scale = e.uint(e.data, e.len); q = e.data + e.len }
                } else if (id == TRACKS) {
                    var q = d
                    while (q < d + l && e.head(q)) {
                        val tid = e.id; val td = e.data; val tl = e.len
                        if (tid == 0xAEL) tracks += entry(e, td, td + tl)
                        q = td + tl
                    }
                }
                p = d + l
            }
            return if (tracks.isEmpty()) null else MkvInfo(tracks, scale, segData, segEnd)
        }
        null
    }.getOrNull()

    private fun entry(e: Ebml, start: Long, end: Long): MkvTrack {
        var number = 0L; var type = 0; var codec = ""; var codecOff = -1L; var codecLen = 0; var defOff = -1L
        var lang = "eng"; var bcp = ""; var name = ""; var encoded = false
        var q = start
        while (q < end && e.head(q)) {
            val d = e.data; val l = e.len
            when (e.id) {
                0xD7L -> number = e.uint(d, l)
                0x83L -> type = e.uint(d, l).toInt()
                0x88L -> defOff = d + l - 1
                0x86L -> { codec = e.text(d, l); codecOff = d; codecLen = l.toInt() }
                0x22B59CL -> lang = e.text(d, l)
                0x22B59DL -> bcp = e.text(d, l)
                0x536EL -> name = e.text(d, l)
                0x6D80L -> encoded = true
            }
            q = d + l
        }
        return MkvTrack(number, type, codec, codecOff, codecLen, defOff, bcp.ifEmpty { lang }, name, encoded)
    }

    /**
     * The bytes to overwrite on the way out so that a player sees only the chosen tracks.
     * [audio] and [subtitle] count from 1 among the tracks of their kind, in file order;
     * [audio] 0 leaves the audio as the file has it, [subtitle] 0 hides every subtitle track.
     * A hidden track gets a codec name of the same length that no player knows.
     */
    fun marks(info: MkvInfo, audio: Int, subtitle: Int): Map<Long, Byte> {
        val out = HashMap<Long, Byte>()
        fun hide(t: MkvTrack) { if (t.codecOff >= 0) for (i in 2 until t.codecLen) out[t.codecOff + i] = 'X'.code.toByte() }
        fun choose(t: MkvTrack) { if (t.defaultOff >= 0) out[t.defaultOff] = 1 }
        if (audio in 1..info.audio.size) info.audio.forEachIndexed { i, t -> if (i + 1 == audio) choose(t) else hide(t) }
        info.subtitles.forEachIndexed { i, t -> if (i + 1 == subtitle) choose(t) else hide(t) }
        return out
    }

    private class Cue(val start: Long, var end: Long, val text: String)

    /**
     * Reads every text subtitle track in one pass over the clusters and writes each as WebVTT into
     * [dir]. Returns the files by the track's place among the subtitle tracks (from 1).
     */
    fun subtitles(ch: FileChannel, info: MkvInfo, dir: File, prefix: String, cancelled: () -> Boolean = { false }): Map<Int, File> {
        val wanted = HashMap<Long, Int>()
        info.subtitles.forEachIndexed { i, t -> if (t.isText) wanted[t.number] = i + 1 }
        if (wanted.isEmpty()) return emptyMap()
        val ass = info.subtitles.filter { it.isAss }.map { it.number }.toSet()
        val cues = HashMap<Long, ArrayList<Cue>>()
        val e = Ebml(ch)
        val ms = { t: Long -> t * info.timestampScale / 1_000_000L }

        fun block(d: Long, l: Long, clusterTs: Long, duration: Long) {
            val b0 = e.byte(d); if (b0 < 0) return
            val n = if (b0 and 0x80 != 0) 1 else if (b0 and 0x40 != 0) 2 else return
            val track = if (n == 1) (b0 and 0x7F).toLong() else ((b0 and 0x3F).toLong() shl 8) or e.byte(d + 1).toLong()
            if (track !in wanted) return
            val rel = e.uint(d + n, 2).toInt().toShort().toLong()
            val start = ms(clusterTs + rel)
            val raw = String(e.bytes(d + n + 3, (l - n - 3).coerceIn(0, 65536).toInt()), Charsets.UTF_8)
            val text = clean(raw, track in ass)
            if (text.isNotEmpty()) cues.getOrPut(track) { ArrayList() } += Cue(start, if (duration > 0) start + ms(duration) else -1, text)
        }

        fun cluster(d: Long, end: Long): Long {
            var ts = 0L; var q = d
            while (q < end && e.head(q)) {
                val id = e.id; val dd = e.data; val l = e.len
                if (l < 0 || id in LEVEL1) return q
                when (id) {
                    0xE7L -> ts = e.uint(dd, l)
                    0xA3L -> block(dd, l, ts, 0)
                    0xA0L -> {
                        var bd = -1L; var bl = 0L; var dur = 0L; var r = dd
                        while (r < dd + l && e.head(r)) {
                            if (e.id == 0xA1L) { bd = e.data; bl = e.len } else if (e.id == 0x9BL) dur = e.uint(e.data, e.len)
                            r = e.data + e.len
                        }
                        if (bd >= 0) block(bd, bl, ts, dur)
                    }
                }
                q = dd + l
            }
            return q
        }

        var p = info.segmentData
        while (p < info.segmentEnd && e.head(p)) {
            if (cancelled()) return emptyMap()
            val id = e.id; val d = e.data; val l = e.len
            p = if (id == CLUSTER) cluster(d, if (l < 0) info.segmentEnd else d + l).let { if (l < 0) it else d + l }
            else if (l < 0) break else d + l
        }

        val out = HashMap<Int, File>()
        dir.mkdirs()
        for ((track, list) in cues) {
            list.sortBy { it.start }
            for (i in list.indices) if (list[i].end < 0) {
                val next = list.getOrNull(i + 1)?.start ?: Long.MAX_VALUE
                list[i].end = minOf(list[i].start + 5000, maxOf(next, list[i].start + 300))
            }
            val place = wanted[track] ?: continue
            val f = File(dir, "$prefix-$place.vtt")
            f.bufferedWriter(Charsets.UTF_8).use { w ->
                w.write("WEBVTT\n\n")
                for (c in list) { w.write(stamp(c.start)); w.write(" --> "); w.write(stamp(c.end)); w.write("\n"); w.write(c.text); w.write("\n\n") }
            }
            out[place] = f
        }
        return out
    }

    private fun stamp(ms: Long): String = "%02d:%02d:%02d.%03d".format(ms / 3_600_000, ms / 60_000 % 60, ms / 1000 % 60, ms % 1000)

    private val assTags = Regex("\\{[^}]*\\}")
    private val otherTags = Regex("</?(?!/?[ibu]>)[a-zA-Z][^>]*>")
    private val blankLines = Regex("\\n\\s*\\n+")

    private fun clean(raw: String, ass: Boolean): String {
        var t = raw
        if (ass) {
            val parts = t.split(',', limit = 9)
            if (parts.size < 9) return ""
            t = parts[8]
            if (Regex("\\\\p[1-9]").containsMatchIn(t)) return ""   // a drawing, not words
            t = t.replace("\\N", "\n").replace("\\n", "\n").replace("\\h", " ")
        }
        t = assTags.replace(t, "")
        t = otherTags.replace(t, "")
        t = t.replace("\r", "").replace("-->", "→")
        t = blankLines.replace(t, "\n")
        return t.trim()
    }
}
