package app.marlboroadvance.mpvex.shiroikuma.sk

import android.app.Activity
import android.app.LocaleManager
import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.os.LocaleList
import java.util.Locale
import org.xmlpull.v1.XmlPullParser
import app.marlboroadvance.mpvex.R

/**
 * The app's own language, chosen in the first section of the UI page.
 *
 * The choice is kept in the theme's preferences and applied to every context the app draws from:
 * the application and each activity. From Android 13 the system is told too, so that its own
 * per-app language screen agrees. It is asserted again at every start, because EMUI forgets it
 * over a sideloaded update.
 */
object SkLanguage {
    private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"

    /** The short list in res/xml/locales_config.xml: Japanese and English first. */
    internal fun offered(context: Context): List<String> {
        val tags = mutableListOf<String>()
        val parser = context.resources.getXml(R.xml.locales_config)
        try {
            while (parser.next() != XmlPullParser.END_DOCUMENT) {
                if (parser.eventType == XmlPullParser.START_TAG && parser.name == "locale") {
                    parser.getAttributeValue(ANDROID_NS, "name")?.let(tags::add)
                }
            }
        } finally {
            parser.close()
        }
        return tags
    }

    /** A row of the picker: the tag stored and applied, the language in its own words, its country, the tag shown and the flag. */
    class Entry(val tag: String, val name: String, val country: String, val shownTag: String, val flag: Int)

    fun tag(context: Context): String =
        context.getSharedPreferences(SkUi.PREFS, Context.MODE_PRIVATE).getString(SkUi.LANGUAGE, "").orEmpty()

    /** Japanese, then English: the two pills above the box, which never scroll. */
    fun pinned(context: Context): List<Entry> = offered(context).take(2).map(::entry)

    /** The rows of the box after "System default", by their own name; a language chosen earlier and no longer listed stays a row. */
    fun boxed(context: Context): List<Entry> {
        val tags = offered(context)
        val current = tag(context)
        val rest = tags.drop(2).toMutableList()
        if (current.isNotEmpty() && current !in tags) rest += current
        return rest.map(::entry).sortedBy { it.name.lowercase(Locale.ROOT) }
    }

    /** The language in force in its own words; null for the system's. */
    fun currentName(context: Context): String? = tag(context).takeIf { it.isNotEmpty() }?.let { entry(it).name }

    private fun entry(tag: String): Entry {
        val locale = Locale.forLanguageTag(tag)
        val country = locale.country.ifEmpty { COUNTRY[locale.language].orEmpty() }
        return Entry(
            tag = tag,
            name = locale.getDisplayLanguage(locale).replaceFirstChar { it.titlecase(locale) },
            country = if (country.isEmpty()) "" else Locale.Builder().setRegion(country).build().getDisplayCountry(locale),
            shownTag = if (locale.country.isNotEmpty() || country.isEmpty()) tag else "${locale.language}-$country",
            flag = FLAGS[country] ?: R.drawable.sk_flag_globe,
        )
    }

    /** The main country of each listed language: its flag, its country line and the tag shown. */
    private val COUNTRY = mapOf("ja" to "JP", "en" to "US", "cs" to "CZ")

    /** One bundled image per country of the list; the globe otherwise. Referred to by id, so a resource shrinker keeps them. */
    private val FLAGS = mapOf("JP" to R.drawable.sk_flag_jp, "US" to R.drawable.sk_flag_us, "CZ" to R.drawable.sk_flag_cz)

    /** [base] in the chosen language, or [base] itself when the system's language is wanted. */
    fun wrap(base: Context): Context {
        val tag = tag(base)
        if (tag.isEmpty()) return base
        val configuration = Configuration(base.resources.configuration)
        configuration.setLocale(Locale.forLanguageTag(tag))
        return base.createConfigurationContext(configuration)
    }

    /** The application's context in the language chosen now: for words that are built outside a screen. */
    fun words(context: Context): Context = wrap(context.applicationContext)

    /** Stores [tag] (empty: the system's language) and redraws [activity] in it. */
    fun set(activity: Activity, tag: String) {
        SkUi.init(activity)
        SkUi.language = tag
        tellSystem(activity, tag)
       
        activity.recreate()
    }

    /** At every start: the stored choice again, for a system that forgot it. */
    fun reassert(context: Context) {
        val tag = tag(context)
        if (tag.isNotEmpty()) tellSystem(context, tag)
    }

    /** After an import: whatever the stored choice is now, the system's own included. */
    fun applyStored(context: Context) = tellSystem(context, tag(context))

    private fun tellSystem(context: Context, tag: String) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        val manager = context.getSystemService(LocaleManager::class.java) ?: return
        val wanted = if (tag.isEmpty()) LocaleList.getEmptyLocaleList() else LocaleList.forLanguageTags(tag)
        runCatching { if (manager.applicationLocales != wanted) manager.applicationLocales = wanted }
    }
}
