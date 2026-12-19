package app.marlboroadvance.mpvex.shiroikuma.sk

import android.content.Context
import android.graphics.Typeface
import android.net.Uri
import android.provider.OpenableColumns
import androidx.compose.ui.text.font.FontFamily
import java.io.File
import app.marlboroadvance.mpvex.R

/**
 * The fonts a font row offers: the system's families, and the font files imported into the app's
 * own "fonts" directory. An id is "" (the system's default), "@serif" and the like, or the name of
 * an imported file.
 */
object SkFonts {
    const val SYSTEM = ""
    const val SANS = "@sans"
    const val SERIF = "@serif"
    const val MONOSPACE = "@monospace"
    const val CURSIVE = "@cursive"

    private val builtIn = listOf(SYSTEM, SANS, SERIF, MONOSPACE, CURSIVE)
    private val extensions = setOf("ttf", "otf", "ttc")

    /** Larger than any font worth importing; a bigger file is refused instead of filling the storage. */
    private const val MAX_BYTES = 40L * 1024 * 1024

    private val cache = HashMap<String, Typeface>()

    fun dir(context: Context): File = File(context.filesDir, "fonts").apply { mkdirs() }

    fun imported(context: Context): List<String> =
        dir(context).listFiles().orEmpty().filter { it.isFile && !it.name.startsWith(".") && it.extension.lowercase() in extensions }.map { it.name }.sorted()

    fun all(context: Context): List<String> = builtIn + imported(context)

    fun isImported(id: String): Boolean = id.isNotEmpty() && !id.startsWith("@")

    fun label(context: Context, id: String): String = when (id) {
        SYSTEM -> context.getString(R.string.sk_font_system)
        SANS -> context.getString(R.string.sk_font_sans)
        SERIF -> context.getString(R.string.sk_font_serif)
        MONOSPACE -> context.getString(R.string.sk_font_monospace)
        CURSIVE -> context.getString(R.string.sk_font_cursive)
        else -> id.substringBeforeLast('.')
    }

    fun typeface(context: Context, id: String): Typeface? = when (id) {
        SYSTEM -> null
        SANS -> Typeface.SANS_SERIF
        SERIF -> Typeface.SERIF
        MONOSPACE -> Typeface.MONOSPACE
        CURSIVE -> Typeface.create("cursive", Typeface.NORMAL)
        else -> synchronized(cache) {
            cache[id] ?: runCatching { Typeface.createFromFile(File(dir(context), id)) }.getOrNull()?.also { cache[id] = it }
        }
    }

    /** The family for [id]; the default one when the file is gone or unreadable. */
    fun family(context: Context, id: String): FontFamily =
        typeface(context, id)?.let { FontFamily(it) } ?: FontFamily.Default

    /** Copies the font at [uri] into the fonts directory. Returns its id, or null when it is not a usable font. */
    fun import(context: Context, uri: Uri): String? = read(context, uri)

    private fun read(context: Context, uri: Uri): String? = runCatching {
        val name = context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
            if (c.moveToFirst()) c.getString(0) else null
        } ?: uri.lastPathSegment?.substringAfterLast('/') ?: return null
        val clean = name.replace(Regex("[^\\p{L}\\p{N}._ -]"), "_").replace(',', '_').trim()
        if (clean.substringAfterLast('.', "").lowercase() !in extensions) return null
        val target = File(dir(context), clean)
        val part = File(dir(context), "$clean.part")
        context.contentResolver.openInputStream(uri)!!.use { input ->
            part.outputStream().use { out ->
                val buffer = ByteArray(64 * 1024)
                var total = 0L
                while (true) {
                    val n = input.read(buffer)
                    if (n < 0) break
                    total += n
                    if (total > MAX_BYTES) { out.close(); part.delete(); return null }
                    out.write(buffer, 0, n)
                }
            }
        }
        // A file that is not a font is found out here, not when a screen tries to draw with it.
        if (runCatching { Typeface.createFromFile(part) }.getOrNull() == null) { part.delete(); return null }
        if (!part.renameTo(target)) { part.delete(); return null }
        synchronized(cache) { cache.remove(clean) }
        clean
    }.getOrNull()

    fun delete(context: Context, id: String) {
        if (!isImported(id)) return
        File(dir(context), id).delete()
        synchronized(cache) { cache.remove(id) }
    }
}
