package app.marlboroadvance.mpvex.shiroikuma.sk

import android.content.Context
import android.content.res.Configuration
import androidx.annotation.StringRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import java.text.Normalizer
import java.util.Locale

// The search of the UI page: a field above the chip index finds any item of the page, in every
// language the app carries at once, and a tap on a hit goes to the item itself, which flashes.
//
// The index is written, not gathered: a folded section draws no rows to gather from. The rows of
// the role, measure and font tables come from those tables ([skGroupRows]); a row written by hand
// is listed beside its section. A row added to a section is added to its list in the same change.

/** A row the search finds: its label, and what else leads to it — its description, its options. */
internal class SkRow(@StringRes val label: Int, val words: List<Int>)

internal fun skRow(@StringRes label: Int, @StringRes vararg words: Int) = SkRow(label, words.toList())

/** The rows [GroupSection] draws for a group, in its order. */
internal fun skGroupRows(group: SkGroup, fonts: List<SkFont> = emptyList()): List<SkRow> =
    fonts.map { skRow(it.label) } + SkRole.entries.filter { it.group == group }.map { skRow(it.label) } + SkSize.entries.filter { it.group == group }.map { skRow(it.label) }

/** What the search is told of a section: its key and title, what else leads to its heading, and its rows. */
internal class SkSearchSection(val key: String, @StringRes val title: Int, val words: List<Int>, val rows: List<SkRow>)

/**
 * A hit: the section, the row in it (null: the section's heading), the text the words were found in
 * where that is not what the hit shows, and its rank: 0 a heading, 1 a row found by its label, 2 the rest.
 */
internal class SkHit(val section: String, @StringRes val title: Int, @StringRes val label: Int?, val note: String?, val rank: Int)

/** Lower case, without Latin diacritics, and wide or half-width forms made the same. */
internal fun skFold(text: String): String =
    Normalizer.normalize(text, Normalizer.Form.NFKD).replace(Regex("[\\u0300-\\u036f]"), "").lowercase(Locale.ROOT)

/** Every heading and row of the page with its words in every language of the app. Built once, off the main thread. */
internal class SkSearchIndex(context: Context, sections: List<SkSearchSection>) {
    private class Text(val raw: String, val folded: String)
    private class Entry(val section: String, val title: Int, val label: Int?, val own: List<Text>, val more: List<Text>)

    private val entries: List<Entry>

    init {
        val app = context.applicationContext
        val languages = SkLanguage.offered(app).map { tag ->
            app.createConfigurationContext(Configuration(app.resources.configuration).apply { setLocale(Locale.forLanguageTag(tag)) }).resources
        }
        fun texts(ids: List<Int>) = ids.flatMap { id -> languages.map { it.getString(id) } }.distinct().map { Text(it, skFold(it)) }
        entries = sections.flatMap { s ->
            listOf(Entry(s.key, s.title, null, texts(listOf(s.title)), texts(s.words))) +
                s.rows.map { r -> Entry(s.key, s.title, r.label, texts(listOf(r.label)), texts(r.words)) }
        }
    }

    /**
     * The hits for [query]: every word of it must stand somewhere in the entry. [shown] gives the text a hit will show, to tell whether the words are seen in it.
     */
    fun search(query: String, shown: (Int) -> String): List<SkHit> {
        val words = skFold(query).split(Regex("\\s+")).filter { it.isNotEmpty() }
        if (words.isEmpty()) return emptyList()
        return entries.mapNotNull { e ->
            val all = e.own + e.more
            if (!words.all { w -> all.any { w in it.folded } }) return@mapNotNull null
            val byLabel = words.all { w -> e.own.any { w in it.folded } }
            val seen = skFold(shown(e.label ?: e.title))
            val note = if (words.all { it in seen }) null else all.firstOrNull { t -> t.folded != seen && words.any { it in t.folded } }?.raw
            SkHit(e.section, e.title, e.label, note, if (e.label == null) 0 else if (byLabel) 1 else 2)
        }
    }
}

/** Where the page is going: the item a hit was tapped for, and where that item says it stands. */
internal class SkJump {
    class Target(val section: String, val text: String)

    var target by mutableStateOf<Target?>(null)
        private set

    /** The item's top in the window, once it is drawn. */
    var top by mutableStateOf<Int?>(null)

    fun go(section: String, text: String) { top = null; target = Target(section, text) }
    fun done(of: Target) { if (target === of) target = null }
}

/** What a section's heading answers to in [SkJump.Target.text]. */
internal const val SK_FOUND_HEADING = "\u0000"

internal val LocalSkJump = staticCompositionLocalOf<SkJump?> { null }
internal val LocalSkSection = compositionLocalOf { "" }

/**
 * Marks an item the search can go to, by the [text] it shows. While it is the one gone to, it says
 * where it stands and flashes long: its ground pulses in the accent colour for about three seconds.
 */
@Composable
internal fun Modifier.skFound(text: String?): Modifier {
    val jump = LocalSkJump.current ?: return this
    val target = jump.target
    if (text == null || target == null || target.text != text || target.section != LocalSkSection.current) return this
    val pulse = remember(target) { Animatable(0f) }
    LaunchedEffect(target) {
        repeat(5) { pulse.animateTo(1f, tween(280)); pulse.animateTo(0f, tween(360)) }
        jump.done(target)
    }
    val ink = SkUi.color(SkRole.ACCENT)
    return onGloballyPositioned { jump.top = it.positionInRoot().y.toInt() }.drawBehind { drawRect(ink, alpha = 0.45f * pulse.value) }
}
