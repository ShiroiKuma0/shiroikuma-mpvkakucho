package app.marlboroadvance.mpvex.ui.player.controls.components.panels

import android.annotation.SuppressLint
import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.BorderColor
import androidx.compose.material.icons.filled.BorderStyle
import androidx.compose.material.icons.filled.FormatBold
import androidx.compose.material.icons.filled.FormatClear
import androidx.compose.material.icons.filled.FormatColorText
import androidx.compose.material.icons.filled.FormatItalic
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Rectangle
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.marlboroadvance.mpvex.R
import app.marlboroadvance.mpvex.preferences.SubtitleJustification
import app.marlboroadvance.mpvex.preferences.SubtitlesPreferences
import app.marlboroadvance.mpvex.preferences.preference.deleteAndGet
import app.marlboroadvance.mpvex.presentation.components.ExpandableCard
import app.marlboroadvance.mpvex.presentation.components.SliderItem
import app.marlboroadvance.mpvex.shiroikuma.sk.SkActionPill
import app.marlboroadvance.mpvex.shiroikuma.sk.SkRole
import app.marlboroadvance.mpvex.shiroikuma.sk.SkRoundToggle
import app.marlboroadvance.mpvex.shiroikuma.sk.SkUi
import app.marlboroadvance.mpvex.shiroikuma.sk.m3.DropdownMenu
import app.marlboroadvance.mpvex.shiroikuma.sk.m3.DropdownMenuItem
import app.marlboroadvance.mpvex.shiroikuma.sk.skPillFrame
import app.marlboroadvance.mpvex.shiroikuma.sk.skPillShape
import app.marlboroadvance.mpvex.ui.player.controls.CARDS_MAX_WIDTH
import app.marlboroadvance.mpvex.ui.player.controls.panelCardsColors
import com.github.k1rakishou.fsaf.FileManager
import com.yubyf.truetypeparser.TTFFile
import `is`.xyz.mpv.MPVLib
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.koin.compose.koinInject

@SuppressLint("MutableCollectionMutableState")
@Composable
fun SubtitleSettingsTypographyCard(modifier: Modifier = Modifier) {
  val context = LocalContext.current
  val preferences = koinInject<SubtitlesPreferences>()
  val fileManager = koinInject<FileManager>()
  var isExpanded by remember { mutableStateOf(true) }
  val fonts by remember { mutableStateOf(mutableListOf<String>("Default")) }
  var fontsLoadingIndicator: (@Composable () -> Unit)? by remember {
    val indicator: (@Composable () -> Unit) = {
      CircularProgressIndicator(Modifier.size(32.dp))
    }
    mutableStateOf(indicator)
  }
  LaunchedEffect(Unit) {
    withContext(Dispatchers.IO) {
      val fontsDir = fileManager.fromPath(context.filesDir.path + "/fonts")
      if (fileManager.exists(fontsDir)) {
        fonts.addAll(
          fileManager
            .listFiles(fontsDir)
            .filter { fileManager.isFile(it) && fileManager.getName(it).lowercase().matches(".*\\.[ot]tf$".toRegex()) }
            .mapNotNull {
              runCatching {
                TTFFile.open(fileManager.getInputStream(it) ?: return@mapNotNull null).families.values.first()
              }.getOrNull()
            }.distinct()
        )
      }
      fontsLoadingIndicator = null
    }
  }

  ExpandableCard(
    isExpanded = isExpanded,
    onExpand = { isExpanded = !isExpanded },
    title = {
      SkCardTitle(
        stringResource(R.string.player_sheets_sub_typography_card_title),
        Icons.Default.FormatColorText,
        SkUi.color(SkRole.ICON_BLOCK),
      )
    },
    modifier = modifier.widthIn(max = CARDS_MAX_WIDTH),
    colors = panelCardsColors(),
  ) {
    Column {
      val isBold by MPVLib.propBoolean["sub-bold"].collectAsState()
      val isItalic by MPVLib.propBoolean["sub-italic"].collectAsState()
      val mpvJustify by MPVLib.propString["sub-justify"].collectAsState()
      val justify by remember {
        derivedStateOf { SubtitleJustification.entries.first { it.value == mpvJustify } }
      }
      val font by MPVLib.propString["sub-font"].collectAsState()
      val fontSize by MPVLib.propInt["sub-font-size"].collectAsState()
      val mpvBorderStyle by MPVLib.propString["sub-border-style"].collectAsState()
      val borderStyle by remember {
        derivedStateOf { SubtitlesBorderStyle.entries.first { it.value == mpvBorderStyle } }
      }
      val borderSize by MPVLib.propInt["sub-outline-size"].collectAsState()
      val shadowOffset by MPVLib.propInt["sub-shadow-offset"].collectAsState()
      // shiroikuma fork: the toggles scroll in a row of their own and Reset stays pinned at the end.
      // Upstream scrolled the whole row, where the spacer's weight does nothing, so Reset was cut off.
      // The toggles are the house round toggles (thick frame while on), Reset a red-framed pill.
      Row(
        Modifier
          .fillMaxWidth()
          .padding(horizontal = 12.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          Modifier
            .weight(1f)
            .horizontalScroll(rememberScrollState()),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          SkRoundToggle(
            on = isBold == true,
            icon = Icons.Default.FormatBold,
            contentDescription = stringResource(R.string.sk_pn_bold),
            tint = SkUi.color(SkRole.ICON_SHARE),
          ) {
            val on = isBold != true
            preferences.bold.set(on)
            MPVLib.setPropertyBoolean("sub-bold", on)
          }
          SkRoundToggle(
            on = isItalic == true,
            icon = Icons.Default.FormatItalic,
            contentDescription = stringResource(R.string.sk_pn_italic),
            tint = SkUi.color(SkRole.ICON_SHARE),
          ) {
            val on = isItalic != true
            preferences.italic.set(on)
            MPVLib.setPropertyBoolean("sub-italic", on)
          }
          Spacer(Modifier.width(4.dp))
          SubtitleJustification.entries.minus(SubtitleJustification.Auto).forEach { justification ->
            SkRoundToggle(
              on = justify == justification,
              icon = justification.icon,
              contentDescription = stringResource(
                when (justification) {
                  SubtitleJustification.Left -> R.string.sk_pn_align_left
                  SubtitleJustification.Right -> R.string.sk_pn_align_right
                  else -> R.string.sk_pn_align_center
                },
              ),
              tint = SkUi.color(SkRole.ICON_CONTACT),
            ) {
              val on = justify != justification
              MPVLib.setPropertyBoolean("sub-ass-justify", on)
              if (on) {
                preferences.justification.set(justification)
                MPVLib.setPropertyString("sub-justify", justification.value)
              } else {
                preferences.justification.set(SubtitleJustification.Auto)
                MPVLib.setPropertyString("sub-justify", SubtitleJustification.Auto.value)
              }
            }
          }
        }
        Spacer(Modifier.width(8.dp))
        SkActionPill(
          label = stringResource(R.string.generic_reset),
          icon = Icons.Default.FormatClear,
          tint = SkUi.color(SkRole.ICON_DELETE),
          destructive = true,
        ) { resetTypography(preferences) }
      }
      // shiroikuma fork: the font is chosen in a dialog that offers mpv's default, the standard
      // forms the phone has (sans serif, serif, monospace, Japanese Gothic and Mincho …), every
      // imported font, and "Import a font…". Upstream offered only a drop-down of imported files.
      app.marlboroadvance.mpvex.shiroikuma.SubtitleFontRow(
        current = font.orEmpty(),
        onChoose = { family ->
          preferences.font.set(family)
          // libass reads sub-fonts-dir when it starts: setting it again makes a new file count at once.
          MPVLib.setPropertyString("sub-fonts-dir", "${context.filesDir.path}/fonts/")
          MPVLib.setPropertyString("sub-font", family)
          MPVLib.setPropertyString("secondary-sub-font", family)
        },
        modifier = Modifier.padding(horizontal = 12.dp),
      )
      SliderItem(
        label = stringResource(R.string.player_sheets_sub_typography_font_size),
        max = 100,
        min = 1,
        value = fontSize ?: preferences.fontSize.get(),
        valueText = fontSize.toString(),
        onChange = {
          preferences.fontSize.set(it)
          MPVLib.setPropertyInt("sub-font-size", it)
        },
      ) {
        SkRowIcon(Icons.Default.FormatSize, SkRole.ICON_CONTACT)
      }
      // shiroikuma fork: the outline style is one compact line with a drop-down pill, not a big
      // two-line preference row.
      SkBorderStyleRow(
        current = borderStyle,
        onChoose = {
          preferences.borderStyle.set(it)
          MPVLib.setPropertyString("sub-border-style", it.value)
        },
      )
      SliderItem(
        stringResource(R.string.player_sheets_sub_typography_border_size),
        value = borderSize ?: preferences.borderSize.get(),
        valueText = (borderSize ?: preferences.borderSize.get()).toString(),
        onChange = {
          preferences.borderSize.set(it)
          MPVLib.setPropertyInt("sub-outline-size", it)
        },
        max = 20,
        icon = { SkRowIcon(Icons.Default.BorderColor, SkRole.ICON_SHARE) },
      )
      SliderItem(
        stringResource(R.string.player_sheets_subtitles_shadow_offset),
        value = shadowOffset ?: preferences.shadowOffset.get(),
        valueText = (shadowOffset ?: preferences.shadowOffset.get()).toString(),
        onChange = {
          preferences.shadowOffset.set(it)
          MPVLib.setPropertyInt("sub-shadow-offset", it)
        },
        max = 100,
        icon = { SkRowIcon(painterResource(R.drawable.sharp_shadow_24), SkRole.ICON_MESSAGE) },
      )
    }
  }
}

/** The outline style: icon and label, then the chosen style as a pill that drops down the choices. */
@Composable
private fun SkBorderStyleRow(
  current: SubtitlesBorderStyle,
  onChoose: (SubtitlesBorderStyle) -> Unit,
) {
  var open by remember { mutableStateOf(false) }
  Row(
    Modifier
      .fillMaxWidth()
      .padding(horizontal = 12.dp, vertical = 3.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    SkRowIcon(Icons.Default.BorderStyle, SkRole.ICON_SHARE)
    Spacer(Modifier.width(8.dp))
    Text(
      stringResource(R.string.player_sheets_subtitles_border_style),
      color = SkUi.color(SkRole.PANEL_TEXT),
      fontSize = 14.sp,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.weight(1f),
    )
    Spacer(Modifier.width(8.dp))
    Box {
      val shape = skPillShape()
      Row(
        Modifier
          .clip(shape)
          .skPillFrame(false, SkUi.color(SkRole.PILL_FRAME), shape)
          .clickable { open = true }
          .padding(start = 12.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          stringResource(current.titleRes),
          color = SkUi.color(SkRole.PILL_TEXT),
          fontSize = 14.sp,
          fontWeight = FontWeight.Bold,
          maxLines = 1,
        )
        Icon(Icons.Default.ArrowDropDown, null, tint = SkUi.color(SkRole.PILL_TEXT), modifier = Modifier.size(22.dp))
      }
      DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
        SubtitlesBorderStyle.entries.forEach { style ->
          DropdownMenuItem(
            text = {
              Text(
                stringResource(style.titleRes),
                fontWeight = if (style == current) FontWeight.Bold else FontWeight.Normal,
              )
            },
            onClick = {
              open = false
              onChoose(style)
            },
            leadingIcon = {
              Icon(
                if (style == SubtitlesBorderStyle.OpaqueBox) Icons.Default.Rectangle else Icons.Default.BorderStyle,
                null,
                tint = SkUi.color(SkRole.ICON_SHARE),
              )
            },
          )
        }
      }
    }
  }
}

fun resetTypography(preferences: SubtitlesPreferences) {
  MPVLib.setPropertyBoolean("sub-bold", preferences.bold.deleteAndGet())
  MPVLib.setPropertyBoolean("sub-italic", preferences.italic.deleteAndGet())
  MPVLib.setPropertyBoolean("sub-ass-justify", false)
  MPVLib.setPropertyString("sub-justify", preferences.justification.deleteAndGet().value)
  MPVLib.setPropertyString("sub-font", preferences.font.deleteAndGet())
  MPVLib.setPropertyString("secondary-sub-font", preferences.font.get())
  MPVLib.setPropertyInt("sub-font-size", preferences.fontSize.deleteAndGet())
  MPVLib.setPropertyInt("sub-border-size", preferences.borderSize.deleteAndGet())
  MPVLib.setPropertyInt("sub-shadow-offset", preferences.shadowOffset.deleteAndGet())
  MPVLib.setPropertyString("sub-border-style", preferences.borderStyle.deleteAndGet().value)
}

enum class SubtitlesBorderStyle(
  val value: String,
  @StringRes val titleRes: Int,
) {
  OutlineAndShadow("outline-and-shadow", R.string.player_sheets_subtitles_border_style_outline_and_shadow),
  OpaqueBox("opaque-box", R.string.player_sheets_subtitles_border_style_opaque_box),
}
