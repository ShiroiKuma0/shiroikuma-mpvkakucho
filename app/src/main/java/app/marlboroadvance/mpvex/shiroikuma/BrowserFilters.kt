package app.marlboroadvance.mpvex.shiroikuma

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DataUsage
import androidx.compose.material.icons.rounded.Done
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.Numbers
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.SortByAlpha
import androidx.compose.material.icons.rounded.Timelapse
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.marlboroadvance.mpvex.R
import app.marlboroadvance.mpvex.domain.media.model.VideoFolder
import app.marlboroadvance.mpvex.preferences.FolderSortType
import app.marlboroadvance.mpvex.preferences.SortOrder
import app.marlboroadvance.mpvex.preferences.VideoSortType
import app.marlboroadvance.mpvex.shiroikuma.sk.SkFilterChip
import app.marlboroadvance.mpvex.shiroikuma.sk.SkFilterGroup
import app.marlboroadvance.mpvex.shiroikuma.sk.SkFilterHead
import app.marlboroadvance.mpvex.shiroikuma.sk.SkFilterSearch
import app.marlboroadvance.mpvex.shiroikuma.sk.SkRole
import app.marlboroadvance.mpvex.shiroikuma.sk.SkShare
import app.marlboroadvance.mpvex.shiroikuma.sk.SkToken
import app.marlboroadvance.mpvex.shiroikuma.sk.SkUi
import app.marlboroadvance.mpvex.ui.browser.videolist.VideoWithPlaybackInfo

// The filter heads of the two browser screens that carry the filter look: the video list of one
// directory (search, share bar of unplayed / started / finished, State and Sort by) and the home
// screen in its directory view (search and Sort by; directories have no exclusive states).
// The tree view of the file system has the same two parts under its own key. The lists that
// can only be narrowed by text — playlists, a playlist's videos, recently played, the network
// connections and a network directory — carry the search field alone: with nothing to choose
// there is no filter row and no fold-under.

/** The three exclusive states of a video. Every video is in exactly one. */
object VideoState {
    const val UNPLAYED = "unplayed"
    const val STARTED = "started"
    const val FINISHED = "finished"

    fun of(v: VideoWithPlaybackInfo): String = when {
        v.isWatched -> FINISHED
        v.timeRemaining != null || (v.progressPercentage ?: 0f) > 0f -> STARTED
        else -> UNPLAYED
    }
}

/** Every word of [query] must occur in [text], case ignored. */
fun skMatches(text: String, query: String): Boolean =
    query.isBlank() || query.trim().split(Regex("\\s+")).all { text.contains(it, ignoreCase = true) }

/** The video list after the search text and the chosen state. */
fun filterVideos(list: List<VideoWithPlaybackInfo>, query: String, state: String?): List<VideoWithPlaybackInfo> =
    list.filter { (state == null || VideoState.of(it) == state) && skMatches(it.video.displayName, query) }

/** The home list after the search text. */
fun filterFolders(list: List<VideoFolder>, query: String): List<VideoFolder> =
    list.filter { skMatches(it.name + " " + it.path, query) }

private fun arrow(order: SortOrder) = if (order.isAscending) " ↑" else " ↓"

/** The head of the video list of one directory. */
@Composable
fun VideoListFilterHead(
    all: List<VideoWithPlaybackInfo>,
    shown: Int,
    query: String,
    onQuery: (String) -> Unit,
    state: String?,
    onState: (String?) -> Unit,
    sortType: VideoSortType,
    sortOrder: SortOrder,
    onSort: (VideoSortType, SortOrder) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val counts = all.groupingBy { VideoState.of(it) }.eachCount()
    val base = SkUi.color(SkRole.FILTER_BASE)
    val states = listOf(
        Triple(VideoState.UNPLAYED, R.string.sk_flt_unplayed, Icons.Rounded.RadioButtonUnchecked) to SkRole.FILTER_UNPLAYED,
        Triple(VideoState.STARTED, R.string.sk_flt_started, Icons.Rounded.Timelapse) to SkRole.FILTER_STARTED,
        Triple(VideoState.FINISHED, R.string.sk_flt_finished, Icons.Rounded.CheckCircle) to SkRole.FILTER_FINISHED,
    )
    val explainState = mapOf(
        VideoState.UNPLAYED to R.string.sk_flt_explain_unplayed,
        VideoState.STARTED to R.string.sk_flt_explain_started,
        VideoState.FINISHED to R.string.sk_flt_explain_finished,
    )
    val shares = states.map { (t, role) -> SkShare(t.first, stringResource(t.second), t.third, SkUi.color(role), counts[t.first] ?: 0) }
    val stateChips = listOf(
        SkFilterChip("all", stringResource(R.string.sk_flt_all), Icons.Rounded.Done, base, state == null, stringResource(R.string.sk_flt_explain_all), all.size, fixed = true) { onState(null) },
    ) + states.map { (t, role) ->
        SkFilterChip(t.first, stringResource(t.second), t.third, SkUi.color(role), state == t.first, stringResource(explainState.getValue(t.first)), counts[t.first] ?: 0) {
            onState(if (state == t.first) null else t.first)
        }
    }
    val sorts = listOf(
        Triple(VideoSortType.Title, R.string.sk_flt_title, Icons.Rounded.SortByAlpha),
        Triple(VideoSortType.Duration, R.string.sk_flt_duration, Icons.Rounded.Timer),
        Triple(VideoSortType.Date, R.string.sk_flt_date, Icons.Rounded.CalendarMonth),
        Triple(VideoSortType.Size, R.string.sk_flt_size, Icons.Rounded.DataUsage),
    )
    val explainSort = stringResource(R.string.sk_flt_explain_sort)
    val sortChips = sorts.map { (type, label, icon) ->
        val on = sortType == type
        SkFilterChip("sort_${type.name}", stringResource(label) + if (on) arrow(sortOrder) else "", icon, base, on, explainSort) {
            onSort(type, if (on) (if (sortOrder.isAscending) SortOrder.Descending else SortOrder.Ascending) else SortOrder.Ascending)
        }
    }
    val tokens = buildList {
        states.firstOrNull { it.first.first == state }?.let { (t, role) ->
            add(SkToken(t.first, context.getString(t.second), t.third, SkUi.color(role)) { onState(null) })
        }
        if (sortType != VideoSortType.Title || sortOrder != SortOrder.Ascending) {
            val (_, label, icon) = sorts.first { it.first == sortType }
            add(SkToken("sort", context.getString(label) + arrow(sortOrder), icon, base) { onSort(VideoSortType.Title, SortOrder.Ascending) })
        }
    }
    SkFilterHead(
        screen = "videos",
        query = query, onQuery = onQuery,
        hint = stringResource(R.string.sk_flt_search_videos),
        found = shown, total = all.size,
        shares = shares, chosenShare = state, onChooseShare = onState,
        groups = listOf(
            SkFilterGroup("state", stringResource(R.string.sk_flt_state), Icons.Rounded.FilterList, base, stateChips),
            SkFilterGroup("sort", stringResource(R.string.sk_flt_sort), Icons.AutoMirrored.Rounded.Sort, base, sortChips),
        ),
        tokens = tokens,
        defaultPins = listOf(VideoState.UNPLAYED, VideoState.STARTED),
        onClearAll = { onQuery(""); onState(null); onSort(VideoSortType.Title, SortOrder.Ascending) },
        onOpenUi = { SkUiActivity.open(context) },
        modifier = modifier,
    )
}

/** The head of the home screen in its directory view: search and Sort by. */
@Composable
fun FolderListFilterHead(
    total: Int,
    shown: Int,
    query: String,
    onQuery: (String) -> Unit,
    sortType: FolderSortType,
    sortOrder: SortOrder,
    onSort: (FolderSortType, SortOrder) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val base = SkUi.color(SkRole.FILTER_BASE)
    val sorts: List<Triple<FolderSortType, Int, ImageVector>> = listOf(
        Triple(FolderSortType.Title, R.string.sk_flt_title, Icons.Rounded.SortByAlpha),
        Triple(FolderSortType.Date, R.string.sk_flt_date, Icons.Rounded.CalendarMonth),
        Triple(FolderSortType.Size, R.string.sk_flt_size, Icons.Rounded.DataUsage),
        Triple(FolderSortType.VideoCount, R.string.sk_flt_count, Icons.Rounded.Numbers),
    )
    val explainSort = stringResource(R.string.sk_flt_explain_sort)
    val sortChips = sorts.map { (type, label, icon) ->
        val on = sortType == type
        SkFilterChip("sort_${type.name}", stringResource(label) + if (on) arrow(sortOrder) else "", icon, base, on, explainSort) {
            onSort(type, if (on) (if (sortOrder.isAscending) SortOrder.Descending else SortOrder.Ascending) else SortOrder.Ascending)
        }
    }
    val tokens = buildList {
        if (sortType != FolderSortType.Title || sortOrder != SortOrder.Ascending) {
            val (_, label, icon) = sorts.first { it.first == sortType }
            add(SkToken("sort", context.getString(label) + arrow(sortOrder), icon, base) { onSort(FolderSortType.Title, SortOrder.Ascending) })
        }
    }
    SkFilterHead(
        screen = "home",
        query = query, onQuery = onQuery,
        hint = stringResource(R.string.sk_flt_search_home),
        found = shown, total = total,
        shares = null, chosenShare = null, onChooseShare = {},
        groups = listOf(SkFilterGroup("sort", stringResource(R.string.sk_flt_sort), Icons.AutoMirrored.Rounded.Sort, base, sortChips)),
        tokens = tokens,
        defaultPins = listOf("sort_${FolderSortType.Date.name}", "sort_${FolderSortType.VideoCount.name}"),
        onClearAll = { onQuery(""); onSort(FolderSortType.Title, SortOrder.Ascending) },
        onOpenUi = { SkUiActivity.open(context) },
        modifier = modifier,
    )
}

/**
 * The head of the tree view of the file system: search (through every directory below) and
 * Sort by. The sort is the one the directory view uses, so the two views stay in step.
 */
@Composable
fun FileSystemFilterHead(
    total: Int,
    shown: Int,
    query: String,
    onQuery: (String) -> Unit,
    hint: String,
    sortType: FolderSortType,
    sortOrder: SortOrder,
    onSort: (FolderSortType, SortOrder) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val base = SkUi.color(SkRole.FILTER_BASE)
    val sorts: List<Triple<FolderSortType, Int, ImageVector>> = listOf(
        Triple(FolderSortType.Title, R.string.sk_flt_title, Icons.Rounded.SortByAlpha),
        Triple(FolderSortType.Date, R.string.sk_flt_date, Icons.Rounded.CalendarMonth),
        Triple(FolderSortType.Size, R.string.sk_flt_size, Icons.Rounded.DataUsage),
    )
    val explainSort = stringResource(R.string.sk_flt_explain_sort)
    val sortChips = sorts.map { (type, label, icon) ->
        val on = sortType == type
        SkFilterChip("sort_${type.name}", stringResource(label) + if (on) arrow(sortOrder) else "", icon, base, on, explainSort) {
            onSort(type, if (on) (if (sortOrder.isAscending) SortOrder.Descending else SortOrder.Ascending) else SortOrder.Ascending)
        }
    }
    val tokens = buildList {
        if (sortType != FolderSortType.Title || sortOrder != SortOrder.Ascending) {
            // A sort chosen in the directory view that this view does not offer still shows as a token.
            val (_, label, icon) = sorts.firstOrNull { it.first == sortType } ?: Triple(sortType, R.string.sk_flt_count, Icons.Rounded.Numbers)
            add(SkToken("sort", context.getString(label) + arrow(sortOrder), icon, base) { onSort(FolderSortType.Title, SortOrder.Ascending) })
        }
    }
    SkFilterHead(
        screen = "files",
        query = query, onQuery = onQuery,
        hint = hint,
        found = shown, total = total,
        shares = null, chosenShare = null, onChooseShare = {},
        groups = listOf(SkFilterGroup("sort", stringResource(R.string.sk_flt_sort), Icons.AutoMirrored.Rounded.Sort, base, sortChips)),
        tokens = tokens,
        defaultPins = listOf("sort_${FolderSortType.Date.name}", "sort_${FolderSortType.Size.name}"),
        onClearAll = { onQuery(""); onSort(FolderSortType.Title, SortOrder.Ascending) },
        onOpenUi = { SkUiActivity.open(context) },
        modifier = modifier,
    )
}

/**
 * The head of a list that can only be narrowed by text: the search field with its count and
 * the ✕ that clears it. Nothing is remembered, as there is nothing to pin, order or fold.
 */
@Composable
fun SearchFilterHead(
    query: String,
    onQuery: (String) -> Unit,
    hint: String,
    shown: Int,
    total: Int,
    modifier: Modifier = Modifier,
) {
    SkFilterSearch(
        query = query, onQuery = onQuery,
        hint = hint,
        found = shown, total = total,
        anyOn = query.isNotEmpty(),
        onClearAll = { onQuery("") },
        modifier = modifier.padding(horizontal = 12.dp),
    )
}
