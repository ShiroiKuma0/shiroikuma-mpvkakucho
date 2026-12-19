package app.marlboroadvance.mpvex.ui.player.controls.components.sheets

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.marlboroadvance.mpvex.R
import app.marlboroadvance.mpvex.shiroikuma.TrackLabel
import app.marlboroadvance.mpvex.shiroikuma.sk.SkActionPill
import app.marlboroadvance.mpvex.shiroikuma.sk.SkPanelHeading
import app.marlboroadvance.mpvex.shiroikuma.sk.SkRole
import app.marlboroadvance.mpvex.shiroikuma.sk.SkSwitchRow
import app.marlboroadvance.mpvex.shiroikuma.sk.SkTag
import app.marlboroadvance.mpvex.shiroikuma.sk.SkUi
import app.marlboroadvance.mpvex.ui.player.TrackNode
import app.marlboroadvance.mpvex.ui.theme.spacing
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList

sealed class SubtitleItem {
  data class Track(val node: TrackNode) : SubtitleItem()
  data class Header(val title: String, val count: Int = 0, val external: Boolean = false) : SubtitleItem()
  object Divider : SubtitleItem()
}

@Composable
fun SubtitlesSheet(
  tracks: ImmutableList<TrackNode>,
  onToggleSubtitle: (Int) -> Unit,
  isSubtitleSelected: (Int) -> Boolean,
  onAddSubtitle: () -> Unit,
  onOpenSubtitleSettings: () -> Unit,
  onOpenSubtitleDelay: () -> Unit,
  onRemoveSubtitle: (Int) -> Unit,
  onDismissRequest: () -> Unit,
  modifier: Modifier = Modifier
) {
  val embeddedHeader = stringResource(R.string.fork_player_subtitles_embedded)
  val localHeader = stringResource(R.string.fork_player_subtitles_local)
  val externalHeader = stringResource(R.string.fork_player_subtitles_external)
  val items = remember(tracks, embeddedHeader, localHeader, externalHeader) {
    val list = mutableListOf<SubtitleItem>()
    
    // Internal/Local tracks section
    val internal = tracks.filter { it.external != true }
    val external = tracks.filter { it.external == true }
    
    if (internal.isNotEmpty() || external.isNotEmpty()) {
        list.add(SubtitleItem.Header(if (internal.isNotEmpty()) embeddedHeader else localHeader, if (internal.isNotEmpty()) internal.size else external.size, internal.isEmpty()))
        list.addAll(internal.map { SubtitleItem.Track(it) })
        if (internal.isNotEmpty() && external.isNotEmpty()) {
          list.add(SubtitleItem.Header(externalHeader, external.size, true))
        }
        list.addAll(external.map { SubtitleItem.Track(it) })
    }

    list.toImmutableList()
  }

  GenericTracksSheet(
    tracks = items,
    onDismissRequest = onDismissRequest,
    header = {
      AddTrackRow(
        stringResource(R.string.player_sheets_add_ext_sub),
        onAddSubtitle,
        actions = {
          SkActionPill(stringResource(R.string.sk_trk_look), Icons.Default.Palette, SkUi.color(SkRole.ICON_SHARE), onClick = onOpenSubtitleSettings)
          SkActionPill(stringResource(R.string.sk_trk_delay), Icons.Default.MoreTime, SkUi.color(SkRole.ICON_CONTACT), onClick = onOpenSubtitleDelay)
        },
      )
    },
    track = { item ->
      when (item) {
        is SubtitleItem.Track -> {
          val track = item.node
          val secondary = `is`.xyz.mpv.MPVLib.getPropertyString("secondary-sid")?.toIntOrNull()
          val primary = `is`.xyz.mpv.MPVLib.getPropertyString("sid")?.toIntOrNull()
          SubtitleTrackRow(
            track = track,
            role = when (track.id) { primary -> 1; secondary -> 2; else -> 0 },
            title = getTrackTitle(track),
            isSelected = isSubtitleSelected(track.id),
            isExternal = track.external == true,
            onToggle = { onToggleSubtitle(track.id) },
            onRemove = { onRemoveSubtitle(track.id) },
          )
        }
        is SubtitleItem.Header -> {
          SkPanelHeading(
            item.title,
            if (item.external) Icons.Default.NoteAdd else Icons.Default.Subtitles,
            SkUi.color(if (item.external) SkRole.ICON_CALL else SkRole.PANEL_SUBTITLES),
            modifier = Modifier.padding(horizontal = 12.dp),
            count = item.count,
          )
        }
        SubtitleItem.Divider -> {
            HorizontalDivider(
              modifier = Modifier.padding(horizontal = MaterialTheme.spacing.medium, vertical = MaterialTheme.spacing.small),
              color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            )
        }
      }
    },
    footer = {
      Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))
    },
    modifier = modifier,
  )
}

@Composable
fun SubtitleTrackRow(
  title: String,
  isSelected: Boolean,
  isExternal: Boolean,
  onToggle: () -> Unit,
  onRemove: () -> Unit,
  modifier: Modifier = Modifier,
  track: TrackNode? = null,
  role: Int = 0,
) {
  // 白い熊: a switch row — any number of subtitle tracks can be on; the language tag in its colour,
  // 主 / 副 for the primary and the secondary track, a red × to remove an external file.
  SkSwitchRow(
    on = isSelected,
    onToggle = onToggle,
    modifier = modifier.padding(horizontal = 12.dp),
    trailing = {
      if (isSelected && role != 0) {
        SkTag(stringResource(if (role == 1) R.string.sk_trk_primary else R.string.sk_trk_secondary), SkUi.color(if (role == 1) SkRole.PANEL_TEXT else SkRole.ICON_SHARE))
        Spacer(Modifier.width(6.dp))
      }
      if (isExternal) {
        Box(Modifier.size(32.dp).clickable(onClick = onRemove), contentAlignment = Alignment.Center) {
          Icon(Icons.Default.Close, stringResource(R.string.sk_trk_remove), tint = SkUi.color(SkRole.ICON_DELETE), modifier = Modifier.size(20.dp))
        }
      }
    },
  ) {
    if (track != null) TrackLabel(track, isSelected)
    else Text(title, color = SkUi.color(SkRole.PANEL_TEXT), fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal)
  }
}
