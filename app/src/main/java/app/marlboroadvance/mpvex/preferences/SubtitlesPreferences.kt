package app.marlboroadvance.mpvex.preferences

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.FormatAlignLeft
import androidx.compose.material.icons.automirrored.filled.FormatAlignRight
import androidx.compose.material.icons.filled.FormatAlignCenter
import androidx.compose.material.icons.filled.FormatAlignJustify
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import app.marlboroadvance.mpvex.preferences.preference.Preference
import app.marlboroadvance.mpvex.preferences.preference.PreferenceStore
import app.marlboroadvance.mpvex.preferences.preference.getEnum
import app.marlboroadvance.mpvex.ui.player.controls.components.panels.SubtitlesBorderStyle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.onStart
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

class SubtitlesPreferences(
  private val preferenceStore: PreferenceStore,
) {
  val preferredLanguages = preferenceStore.getString("sub_preferred_languages")
  val autoloadMatchingSubtitles = preferenceStore.getBoolean("sub_autoload_enabled", true)

  val fontsFolder = preferenceStore.getString("sub_fonts_folder")

  // shiroikuma fork: the look of the subtitles — every value from here to subPos — is kept once
  // for all languages and, for each language that has its own look, once more under
  // "<key>@<language>". [scope] says which of them the values below stand for: "" is the common
  // look. The player sets it from the subtitle track being edited (the primary one, unless the
  // panel is told to edit the secondary), so everything that reads or writes a look value — the
  // panel's cards, the settings screen, the player — works on the right one without knowing
  // about languages. mpv always holds the look of [scope].
  //
  // mpv draws both subtitle tracks in one style. When the two tracks on screen have different
  // looks, the track that is not being edited is therefore hidden in mpv and drawn by the app,
  // from its text, in its own look: that is [overlay].
  /** The languages (ISO 639-1 where there is one) that have a look of their own. */
  val languageLooks = preferenceStore.getStringSet("sub_lang_looks")

  private val scopeState = MutableStateFlow("")
  private val languageState = MutableStateFlow<String?>(null)
  private val primaryState = MutableStateFlow<String?>(null)
  private val secondaryState = MutableStateFlow<String?>(null)
  private val hasSecondaryState = MutableStateFlow(false)
  private val editSecondaryState = MutableStateFlow(false)
  private val overlayState = MutableStateFlow<SubtitleOverlay?>(null)
  private var textTracks = true
  private val scoped = ConcurrentHashMap<String, Preference<*>>()

  /** The look the values stand for and mpv holds: "" for the common one, else its language. */
  val scope: StateFlow<String> = scopeState

  /** The language of the subtitle track being edited, or null. */
  val language: StateFlow<String?> = languageState

  /** The languages of the primary and the secondary track on screen, or null. */
  val primaryLanguage: StateFlow<String?> = primaryState
  val secondaryLanguage: StateFlow<String?> = secondaryState

  /** Whether a secondary track is on screen, and whether the panel edits its look. */
  val hasSecondary: StateFlow<Boolean> = hasSecondaryState
  val editsSecondary: StateFlow<Boolean> = editSecondaryState

  /** The track the app draws itself, or null while mpv draws everything. */
  val overlay: StateFlow<SubtitleOverlay?> = overlayState

  @Suppress("UNCHECKED_CAST")
  private fun <T> at(scope: String, key: String, make: (String) -> Preference<T>): Preference<T> {
    val full = if (scope.isEmpty()) key else "$key@$scope"
    return scoped.getOrPut(full) { make(full) } as Preference<T>
  }

  private fun fontAt(scope: String): Preference<String> = at(scope, "sub_font") { preferenceStore.getString(it, "") }
  val font: Preference<String> get() = fontAt(scopeState.value)
  private fun fontSizeAt(scope: String): Preference<Int> = at(scope, "sub_font_size") { preferenceStore.getInt(it, 55) }
  val fontSize: Preference<Int> get() = fontSizeAt(scopeState.value)
  private fun subScaleAt(scope: String): Preference<Float> = at(scope, "sub_scale") { preferenceStore.getFloat(it, 1f) }
  val subScale: Preference<Float> get() = subScaleAt(scopeState.value)
  private fun borderSizeAt(scope: String): Preference<Int> = at(scope, "sub_border_size") { preferenceStore.getInt(it, 3) }
  val borderSize: Preference<Int> get() = borderSizeAt(scopeState.value)
  private fun boldAt(scope: String): Preference<Boolean> = at(scope, "sub_bold") { preferenceStore.getBoolean(it, false) }
  val bold: Preference<Boolean> get() = boldAt(scopeState.value)
  private fun italicAt(scope: String): Preference<Boolean> = at(scope, "sub_italic") { preferenceStore.getBoolean(it, false) }
  val italic: Preference<Boolean> get() = italicAt(scopeState.value)
  private fun textColorAt(scope: String): Preference<Int> = at(scope, "sub_color_text") { preferenceStore.getInt(it, Color.White.toArgb()) }
  val textColor: Preference<Int> get() = textColorAt(scopeState.value)
  private fun borderColorAt(scope: String): Preference<Int> = at(scope, "sub_color_border") { preferenceStore.getInt(it, Color.Black.toArgb()) }
  val borderColor: Preference<Int> get() = borderColorAt(scopeState.value)
  private fun borderStyleAt(scope: String): Preference<SubtitlesBorderStyle> = at(scope, "sub_border_style") { preferenceStore.getEnum(it, SubtitlesBorderStyle.OutlineAndShadow) }
  val borderStyle: Preference<SubtitlesBorderStyle> get() = borderStyleAt(scopeState.value)
  private fun shadowOffsetAt(scope: String): Preference<Int> = at(scope, "sub_shadow_offset") { preferenceStore.getInt(it, 0) }
  val shadowOffset: Preference<Int> get() = shadowOffsetAt(scopeState.value)
  private fun backgroundColorAt(scope: String): Preference<Int> = at(scope, "sub_color_bg") { preferenceStore.getInt(it, Color.Transparent.toArgb()) }
  val backgroundColor: Preference<Int> get() = backgroundColorAt(scopeState.value)
  private fun justificationAt(scope: String): Preference<SubtitleJustification> = at(scope, "sub_justify") { preferenceStore.getEnum(it, SubtitleJustification.Auto) }
  val justification: Preference<SubtitleJustification> get() = justificationAt(scopeState.value)
  private fun subPosAt(scope: String): Preference<Int> = at(scope, "sub_pos") { preferenceStore.getInt(it, 100) }
  val subPos: Preference<Int> get() = subPosAt(scopeState.value)

  private fun allAt(scope: String): List<Preference<*>> = listOf(fontAt(scope), fontSizeAt(scope), subScaleAt(scope), borderSizeAt(scope), boldAt(scope), italicAt(scope), textColorAt(scope), borderColorAt(scope), borderStyleAt(scope), shadowOffsetAt(scope), backgroundColorAt(scope), justificationAt(scope), subPosAt(scope))

  /** The values of the look kept under [scope]. */
  fun lookOf(scope: String): SubtitleLook = SubtitleLook(fontAt(scope).get(), fontSizeAt(scope).get(), subScaleAt(scope).get(), borderSizeAt(scope).get(), boldAt(scope).get(), italicAt(scope).get(), textColorAt(scope).get(), borderColorAt(scope).get(), borderStyleAt(scope).get(), shadowOffsetAt(scope).get(), backgroundColorAt(scope).get(), justificationAt(scope).get(), subPosAt(scope).get())

  /** The look kept under [scope], again whenever one of its values changes. */
  fun lookChanges(scope: String): Flow<SubtitleLook> =
    allAt(scope).map { it.changes() }.merge().map { lookOf(scope) }.onStart { emit(lookOf(scope)) }

  private fun scopeOf(language: String?) = if (language != null && language in languageLooks.get()) language else ""

  /** Works out the look in use and what the app draws itself. True when either changed. */
  private fun settle(): Boolean {
    if (!hasSecondaryState.value) editSecondaryState.value = false
    val second = editSecondaryState.value
    val primaryScope = scopeOf(primaryState.value)
    val secondaryScope = scopeOf(secondaryState.value)
    val scope = if (second) secondaryScope else primaryScope
    val overlay = if (hasSecondaryState.value && textTracks && primaryScope != secondaryScope) {
      SubtitleOverlay(secondary = !second, scope = if (second) primaryScope else secondaryScope)
    } else {
      null
    }
    languageState.value = if (second) secondaryState.value else primaryState.value
    val changed = scope != scopeState.value || overlay != overlayState.value
    scopeState.value = scope
    overlayState.value = overlay
    return changed
  }

  /**
   * Says which subtitle tracks are on screen: the languages as the tracks give them (null for
   * none), whether there is a secondary track at all, and whether both are text — a picture
   * subtitle has no look and cannot be drawn by the app. True when the look in use changed.
   */
  fun useLookOf(primary: String?, secondary: String? = null, hasSecondary: Boolean = false, text: Boolean = true): Boolean {
    primaryState.value = subtitleLookLanguage(primary)
    secondaryState.value = subtitleLookLanguage(secondary)
    hasSecondaryState.value = hasSecondary
    textTracks = text
    return settle()
  }

  /** Makes the panel edit the look of the secondary track ([on]) or of the primary one. */
  fun editSecondary(on: Boolean): Boolean {
    editSecondaryState.value = on
    return settle()
  }

  /**
   * Gives [language] a look of its own, or takes it away. A new look starts as a copy of the
   * common one; one that was switched off keeps its values and comes back as it was.
   */
  fun setOwnLook(language: String, on: Boolean) {
    if (on) {
      val isNew = preferenceStore.getAll().keys.none { it.endsWith("@$language") }
      if (isNew) {
        val common = allAt("").map { it.get() }
        @Suppress("UNCHECKED_CAST")
        allAt(language).forEachIndexed { i, value -> (value as Preference<Any?>).set(common[i]) }
      }
      languageLooks.set(languageLooks.get() + language)
    } else {
      languageLooks.set(languageLooks.get() - language)
    }
    settle()
  }

  val overrideAssSubs = preferenceStore.getBoolean("sub_override_ass")
  val scaleByWindow = preferenceStore.getBoolean("sub_scale_by_window", true)

  val defaultSubDelay = preferenceStore.getInt("sub_default_delay")
  val defaultSubSpeed = preferenceStore.getFloat("sub_default_speed", 1f)
  
  val pickerPath = preferenceStore.getString("sub_picker_path")
  
  val subtitleSaveFolder = preferenceStore.getString("sub_save_folder", "")
}

/** One look of the subtitles: the values the subtitle settings panel sets. */
data class SubtitleLook(
  val font: String,
  val fontSize: Int,
  val subScale: Float,
  val borderSize: Int,
  val bold: Boolean,
  val italic: Boolean,
  val textColor: Int,
  val borderColor: Int,
  val borderStyle: SubtitlesBorderStyle,
  val shadowOffset: Int,
  val backgroundColor: Int,
  val justification: SubtitleJustification,
  val subPos: Int,
)

/** The subtitle track the app draws itself: the [secondary] one or the primary, in the look kept under [scope]. */
data class SubtitleOverlay(val secondary: Boolean, val scope: String)

enum class SubtitleJustification(
  val value: String,
  val icon: ImageVector,
) {
  Left("left", Icons.AutoMirrored.Default.FormatAlignLeft),
  Center("center", Icons.Default.FormatAlignCenter),
  Right("right", Icons.AutoMirrored.Default.FormatAlignRight),
  Auto("auto", Icons.Default.FormatAlignJustify),
}

// shiroikuma fork: one name per language, whatever the file calls it ("jpn", "ja", "ja-JP", "JPN").
private val iso3ToIso2: Map<String, String> by lazy {
  val map = HashMap<String, String>()
  for (code in Locale.getISOLanguages()) {
    runCatching { Locale.forLanguageTag(code).isO3Language }.getOrNull()?.takeIf { it.isNotEmpty() }?.let { map[it] = code }
  }
  // The bibliographic codes Matroska uses, which Java does not know.
  mapOf(
    "ger" to "de", "fre" to "fr", "chi" to "zh", "cze" to "cs", "dut" to "nl", "gre" to "el", "per" to "fa",
    "rum" to "ro", "slo" to "sk", "ice" to "is", "mac" to "mk", "may" to "ms", "bur" to "my", "tib" to "bo",
    "wel" to "cy", "alb" to "sq", "arm" to "hy", "baq" to "eu", "geo" to "ka", "jp" to "ja",
  ).forEach { (three, two) -> map[three] = two }
  map
}

/** The language a look is kept under: "jpn", "ja-JP" and "JA" are all "ja"; null for none or "und". */
fun subtitleLookLanguage(lang: String?): String? {
  val code = lang?.trim()?.lowercase(Locale.ROOT)?.substringBefore('-')?.substringBefore('_')
    ?.takeIf { it.isNotEmpty() && it != "und" && it.all { c -> c in 'a'..'z' } } ?: return null
  return iso3ToIso2[code] ?: code
}
