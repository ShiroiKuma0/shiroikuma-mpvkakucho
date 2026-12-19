package app.marlboroadvance.mpvex.ui.player.controls.components.sheets

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import app.marlboroadvance.mpvex.shiroikuma.sk.m3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import app.marlboroadvance.mpvex.shiroikuma.sk.m3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.marlboroadvance.mpvex.R
import app.marlboroadvance.mpvex.shiroikuma.TrackLabel
import app.marlboroadvance.mpvex.shiroikuma.sk.SkActionPill
import app.marlboroadvance.mpvex.shiroikuma.sk.SkChoiceChip
import app.marlboroadvance.mpvex.shiroikuma.sk.SkChoicePill
import app.marlboroadvance.mpvex.shiroikuma.sk.SkPanelHeading
import app.marlboroadvance.mpvex.shiroikuma.sk.SkRole
import app.marlboroadvance.mpvex.shiroikuma.sk.SkUi
import app.marlboroadvance.mpvex.preferences.AudioChannels
import app.marlboroadvance.mpvex.preferences.AudioPreferences
import app.marlboroadvance.mpvex.preferences.preference.collectAsState
import app.marlboroadvance.mpvex.ui.player.TrackNode
import app.marlboroadvance.mpvex.ui.theme.spacing
import `is`.xyz.mpv.MPVLib
import kotlinx.collections.immutable.ImmutableList
import org.koin.compose.koinInject

@Composable
fun AudioTracksSheet(
  tracks: ImmutableList<TrackNode>,
  onSelect: (TrackNode) -> Unit,
  onAddAudioTrack: () -> Unit,
  onOpenDelayPanel: () -> Unit,
  onDismissRequest: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val audioPreferences = koinInject<AudioPreferences>()
  val audioChannels by audioPreferences.audioChannels.collectAsState()

  GenericTracksSheet(
    tracks,
    onDismissRequest = onDismissRequest,
    header = {
      AddTrackRow(
        stringResource(R.string.player_sheets_add_ext_audio),
        onAddAudioTrack,
        actions = {
          SkActionPill(stringResource(R.string.sk_trk_delay), Icons.Default.MoreTime, SkUi.color(SkRole.ICON_CONTACT), onClick = onOpenDelayPanel)
        },
      )
      SkPanelHeading(stringResource(R.string.sk_trk_audio_tracks), Icons.Default.MusicNote, SkUi.color(SkRole.PANEL_AUDIO),
        modifier = Modifier.padding(horizontal = 12.dp), count = tracks.size)
    },
    track = {
      AudioTrackRow(
        track = it,
        title = getTrackTitle(it),
        isSelected = it.isSelected,
        onClick = { onSelect(it) },
      )
    },
    footer = {
      Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp).padding(bottom = 12.dp)) {
        SkPanelHeading(stringResource(id = R.string.pref_audio_channels), Icons.Default.SurroundSound, SkUi.color(SkRole.ICON_CALL))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          items(AudioChannels.entries) {
            SkChoiceChip(
              label = stringResource(id = it.title),
              chosen = audioChannels == it,
              icon = when (it) {
                AudioChannels.Auto, AudioChannels.AutoSafe -> Icons.Default.AutoMode
                AudioChannels.Mono -> Icons.Default.LooksOne
                AudioChannels.Stereo -> Icons.Default.LooksTwo
                AudioChannels.ReverseStereo -> Icons.Default.SwapHoriz
              },
              tint = SkUi.color(
                when (it) {
                  AudioChannels.Auto, AudioChannels.AutoSafe -> SkRole.ICON_CALL
                  AudioChannels.Mono -> SkRole.ICON_CONTACT
                  AudioChannels.Stereo -> SkRole.ICON_MESSAGE
                  AudioChannels.ReverseStereo -> SkRole.ICON_SHARE
                },
              ),
              onClick = {
                audioPreferences.audioChannels.set(it)
                if (it == AudioChannels.ReverseStereo) {
                  MPVLib.setPropertyString(AudioChannels.AutoSafe.property, AudioChannels.AutoSafe.value)
                } else {
                  MPVLib.setPropertyString(AudioChannels.ReverseStereo.property, "")
                }
                MPVLib.setPropertyString(it.property, it.value)
              },
            )
          }
        }
      }
    },
    modifier = modifier,
  )
}

@Composable
fun AudioTrackRow(
  title: String,
  isSelected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  track: TrackNode? = null,
) {
  // 白い熊: one of several — a full-width pill, the chosen one thick and bold; language, codec and channels as tags.
  SkChoicePill(
    title = if (track != null) "" else title,
    icon = Icons.Default.MusicNote,
    tint = SkUi.color(SkRole.PANEL_AUDIO),
    chosen = isSelected,
    modifier = modifier.padding(horizontal = 12.dp),
    lead = { if (track != null) TrackLabel(track, isSelected) },
    tags = { if (track != null) app.marlboroadvance.mpvex.shiroikuma.AudioTrackTags(track) },
    onClick = onClick,
  )
}
