package app.marlboroadvance.mpvex.preferences

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MultiChoiceSegmentedButtonRow
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import app.marlboroadvance.mpvex.R
import app.marlboroadvance.mpvex.preferences.preference.PreferenceStore
import app.marlboroadvance.mpvex.preferences.preference.getEnum
import app.marlboroadvance.mpvex.ui.theme.AppTheme
import app.marlboroadvance.mpvex.ui.theme.DarkMode
import app.marlboroadvance.mpvex.ui.theme.spacing
import kotlinx.collections.immutable.ImmutableList

class AppearancePreferences(
  preferenceStore: PreferenceStore,
) {
  // shiroikuma fork: the house black-yellow look is ON BY DEFAULT — a fresh install must already
  // be black-and-yellow with no user action. Upstream defaulted to Dynamic (Material You, i.e. the
  // system wallpaper palette), System dark mode and AMOLED off.
  val darkMode = preferenceStore.getEnum("dark_mode", DarkMode.Dark)
  val appTheme = preferenceStore.getEnum("app_theme", AppTheme.Shiroikuma)
  val amoledMode = preferenceStore.getBoolean("amoled_mode", true)
  val unlimitedNameLines = preferenceStore.getBoolean("unlimited_name_lines", false)
  val hidePlayerButtonsBackground = preferenceStore.getBoolean("hide_player_buttons_background", false)
  val showUnplayedOldVideoLabel = preferenceStore.getBoolean("show_unplayed_old_video_label", true)
  val unplayedOldVideoDays = preferenceStore.getInt("unplayed_old_video_days", 7)
  val showNetworkThumbnails = preferenceStore.getBoolean("show_network_thumbnails", false)
  val seekbarStyle = preferenceStore.getEnum("seekbar_style", SeekbarStyle.Thick)

  val topLeftControls =
    preferenceStore.getString(
      "top_left_controls",
      "BACK_ARROW,VIDEO_TITLE",
    )

  val topRightControls =
    preferenceStore.getString(
      "top_right_controls",
      "CURRENT_CHAPTER,DECODER,CAST,AUDIO_TRACK,SUBTITLES,MORE_OPTIONS",
    )

  val bottomRightControls =
    preferenceStore.getString(
      "bottom_right_controls",
      "FRAME_NAVIGATION,VIDEO_ZOOM,PICTURE_IN_PICTURE,ASPECT_RATIO",
    )

  val bottomLeftControls =
    preferenceStore.getString(
      "bottom_left_controls",
      "BACKGROUND_PLAYBACK,LOCK_CONTROLS,SCREEN_ROTATION,PLAYBACK_SPEED,REPEAT_MODE,SHUFFLE,AB_LOOP",
    )

  // shiroikuma fork: upstream also had a `portraitBottomControls` preference — a single strip that
  // was the ONLY customisable region in portrait. Portrait now uses the same four regions above, so
  // the separate preference is gone: whatever you configure applies to both orientations.

  /**
   * shiroikuma fork: a button layout stored before Cast existed gets the Cast button once, left of
   * the audio button. After that the layout is the user's alone: a button taken off stays off.
   */
  private val castButtonAdded = preferenceStore.getBoolean("sk_cast_button_added", false)

  fun addCastButtonOnce() {
    if (castButtonAdded.get()) return
    castButtonAdded.set(true)
    val regions = listOf(topLeftControls, topRightControls, bottomRightControls, bottomLeftControls)
    if (regions.any { region -> region.get().split(',').any { it.trim() == "CAST" } }) return
    val list = topRightControls.get().split(',').map { it.trim() }.filter { it.isNotEmpty() }.toMutableList()
    val at = list.indexOf("AUDIO_TRACK").let { if (it >= 0) it else list.size }
    list.add(at, "CAST")
    topRightControls.set(list.joinToString(","))
  }

  fun parseButtons(
    csv: String,
    usedButtons: MutableSet<PlayerButton>,
  ): List<PlayerButton> =
    csv
      .splitToSequence(',')
      .map { it.trim().uppercase() }
      .mapNotNull { name ->
        try {
          PlayerButton.valueOf(name)
        } catch (_: IllegalArgumentException) {
          null
        }
      }.filter { it != PlayerButton.NONE }
      .filter { usedButtons.add(it) }
      .toList()
}

@Composable
fun MultiChoiceSegmentedButton(
  choices: ImmutableList<String>,
  selectedIndices: ImmutableList<Int>,
  onClick: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  MultiChoiceSegmentedButtonRow(
    modifier =
      modifier
        .fillMaxWidth()
        .padding(MaterialTheme.spacing.medium),
  ) {
    choices.forEachIndexed { index, choice ->
      SegmentedButton(
        checked = selectedIndices.contains(index),
        onCheckedChange = { onClick(index) },
        shape = SegmentedButtonDefaults.itemShape(index = index, count = choices.size),
      ) {
        Text(text = choice)
      }
    }
  }
}
