package app.marlboroadvance.mpvex.shiroikuma.sk

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Process
import android.os.SystemClock
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitLongPressOrCancellation
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.ViewList
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Search
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.style.TextOverflow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.ImportExport
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SmartButton
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.ToggleOn
import androidx.compose.material.icons.rounded.WebAsset
import androidx.compose.material.icons.rounded.CallToAction
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.core.graphics.drawable.toBitmap
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.launch
import app.marlboroadvance.mpvex.BuildConfig
import app.marlboroadvance.mpvex.R

/**
 * A section of the page: its title, icon and colour sit together, so that a heading and its chip
 * cannot drift apart. The colour is one of the seven section-icon roles, by what the section is.
 */
private class PageSection(
    val key: String, val title: Int, val icon: ImageVector, val tint: SkRole, val preview: (@Composable () -> Unit)? = null,
    /** What the search finds here: the rows, and what else leads to the heading. */
    val rows: List<SkRow> = emptyList(), val words: List<Int> = emptyList(),
    val content: @Composable () -> Unit,
)

/**
 * The sections in the stored order. One this build has gained goes to the end of a stored order,
 * except "App language", which goes first: nothing has dragged it anywhere yet.
 */
private fun ordered(sections: List<PageSection>, stored: List<String>): List<PageSection> {
    if (stored.isEmpty()) return sections
    val byKey = sections.associateBy { it.key }
    val known = stored.mapNotNull { byKey[it] }
    val (language, rest) = sections.filter { it !in known }.partition { it.key == "language" }
    return language + known + rest
}

/**
 * 白い熊 時間 UI: the one page that holds every setting of the look. A folding accordion under a
 * draggable chip index; every section starts folded. [onOpenAppSettings] is the app's own
 * settings screen; while the app has none it is null, and the page shows no link to one.
 *
 * The page leaves the system bars to its host: it draws from edge to edge of what it is given.
 */
@Composable
fun SkUiScreen(onBack: () -> Unit, onOpenAppSettings: (() -> Unit)?) {
    val context = LocalContext.current
    SkUi.init(context)
    BackHandler(onBack = onBack)
    val scroll = rememberScrollState()
    val scope = rememberCoroutineScope()
    val headerTops = remember { mutableStateMapOf<String, Int>() }
    var listTop by remember { mutableStateOf(0) }

    // The default order: no two neighbours share a colour.
    val sections = listOf(
        PageSection("language", R.string.sk_ui_sec_language, Icons.Rounded.Language, SkRole.SEC_WORDS, words = listOf(R.string.sk_ui_lang_note, R.string.sk_ui_lang_system)) { LanguageSection() },
        PageSection("foundation", R.string.sk_ui_sec_foundation, Icons.Rounded.Palette, SkRole.SEC_BASE, preview = { FoundationPreview() }, rows = skGroupRows(SkGroup.FOUNDATION)) { GroupSection(SkGroup.FOUNDATION) },
        PageSection("buttons", R.string.sk_ui_sec_buttons, Icons.Rounded.SmartButton, SkRole.SEC_CONTROLS, preview = { ButtonsPreview() }, rows = skGroupRows(SkGroup.BUTTONS)) { GroupSection(SkGroup.BUTTONS) },
        PageSection("text", R.string.sk_ui_sec_text, Icons.Rounded.TextFields, SkRole.SEC_WORDS, preview = { TextPreview() }, rows = skGroupRows(SkGroup.TEXT, listOf(SkFont.TEXT, SkFont.HEADING))) {
            GroupSection(SkGroup.TEXT, listOf(SkFont.TEXT, SkFont.HEADING))
        },
        PageSection("switches", R.string.sk_ui_sec_switches, Icons.Rounded.ToggleOn, SkRole.SEC_CONTROLS, preview = { SwitchesPreview() }, rows = skGroupRows(SkGroup.SWITCHES)) { GroupSection(SkGroup.SWITCHES) },
        PageSection("dialogs", R.string.sk_ui_sec_dialogs, Icons.Rounded.WebAsset, SkRole.SEC_REACH, preview = { DialogPreview() }, rows = skGroupRows(SkGroup.DIALOGS)) { GroupSection(SkGroup.DIALOGS) },
        PageSection("lists", R.string.sk_ui_sec_lists, Icons.AutoMirrored.Rounded.ViewList, SkRole.SEC_FRAME, preview = { ListsPreview() }, rows = skGroupRows(SkGroup.LISTS)) { GroupSection(SkGroup.LISTS) },
        PageSection("menus", R.string.sk_ui_sec_menus, Icons.Rounded.Menu, SkRole.SEC_REACH, preview = { MenuPreview() }, rows = skGroupRows(SkGroup.MENUS)) { GroupSection(SkGroup.MENUS) },
        PageSection("filters", R.string.sk_ui_sec_filters, Icons.Rounded.FilterList, SkRole.SEC_CONTROLS, preview = { FiltersPreview() }, rows = skGroupRows(SkGroup.FILTERS)) { GroupSection(SkGroup.FILTERS) },
        PageSection("bars", R.string.sk_ui_sec_bars, Icons.Rounded.CallToAction, SkRole.SEC_FRAME, preview = { BarsPreview() }, rows = skGroupRows(SkGroup.BARS)) { GroupSection(SkGroup.BARS) },
        PageSection("player", R.string.sk_ui_sec_player, Icons.Rounded.PlayCircle, SkRole.SEC_BASE, preview = { PlayerPreview() }, rows = skGroupRows(SkGroup.PLAYER) + playerTapRows) { PlayerTapRows(); GroupSection(SkGroup.PLAYER) },
        PageSection("panels", R.string.sk_ui_sec_panels, Icons.Rounded.Tune, SkRole.SEC_FRAME, preview = { PanelPreview() }, rows = skGroupRows(SkGroup.PANELS)) { GroupSection(SkGroup.PANELS) },
        PageSection("toasts", R.string.sk_ui_sec_toasts, Icons.Rounded.Notifications, SkRole.SEC_FLASH, preview = { ToastPreview() }, rows = skGroupRows(SkGroup.TOASTS)) { GroupSection(SkGroup.TOASTS) },
        PageSection("section_icons", R.string.sk_ui_sec_section_icons, Icons.Rounded.Category, SkRole.SEC_BASE, preview = { SectionIconsPreview() }, rows = skGroupRows(SkGroup.SECTION_ICONS)) { GroupSection(SkGroup.SECTION_ICONS) },
        PageSection("backup", R.string.sk_ui_sec_backup, Icons.Rounded.ImportExport, SkRole.SEC_REACH, rows = backupRows, words = listOf(R.string.sk_backup_intro)) { BackupSection(onLeave = onBack) },
        PageSection("maintenance", R.string.sk_ui_sec_maintenance, Icons.Rounded.Build, SkRole.SEC_WARN, rows = listOf(
            skRow(R.string.sk_ui_reset_order, R.string.sk_ui_reset_order_note), skRow(R.string.sk_flt_reset_order, R.string.sk_flt_reset_order_note), skRow(R.string.sk_ui_reset_colours, R.string.sk_ui_reset_colours_note),
            skRow(R.string.sk_ui_reset_all, R.string.sk_ui_reset_all_note))) { MaintenanceSection() },
    )
    val inOrder = ordered(sections, SkUi.sectionOrder)

    // The search: the index is read once, off the main thread; a tapped hit is gone to below.
    var query by rememberSaveable { mutableStateOf("") }
    var listing by remember { mutableStateOf(false) }
    val jump = remember { SkJump() }
    val focus = LocalFocusManager.current
    val index by produceState<SkSearchIndex?>(null) {
        val told = sections.map { SkSearchSection(it.key, it.title, it.words, it.rows) }
        value = withContext(Dispatchers.Default) { SkSearchIndex(context, told) }
    }
    val words = LocalContext.current.resources
    val hits = remember(query, index, inOrder.map { it.key }) {
        val place = inOrder.withIndex().associate { it.value.key to it.index }
        index?.search(query) { words.getString(it) }.orEmpty().let { found ->
            // Headings first, then labels, then the rest; within each the order the page has now.
            found.withIndex().sortedWith(compareBy({ it.value.rank }, { place[it.value.section] ?: 0 }, { it.index })).map { it.value }
        }
    }
    var viewTop by remember { mutableStateOf(0) }
    val margin = with(LocalDensity.current) { 96.dp.roundToPx() }
    LaunchedEffect(jump.target) {
        val target = jump.target ?: return@LaunchedEffect
        SkUi.setSectionOpen(target.section, true)
        // The item says where it stands once its section is drawn. One that is not there now — a
        // row shown only at times — leaves the page at its section's heading.
        val seen = withTimeoutOrNull(1500) { snapshotFlow { jump.top }.filterNotNull().first() }
        if (seen == null) { scroll.animateScrollTo(listTop + (headerTops[target.section] ?: 0)); jump.done(target); return@LaunchedEffect }
        // More than once: the unfolded section's preview takes its room above the rows only after the first move.
        repeat(4) {
            val by = (jump.top ?: return@LaunchedEffect) - viewTop - margin
            if (kotlin.math.abs(by) > 4) scroll.animateScrollBy(by.toFloat())
            withFrameNanos { }
            withFrameNanos { }
        }
    }

    CompositionLocalProvider(LocalSkJump provides jump) {
    Column(Modifier.fillMaxSize().background(SkUi.color(SkRole.GROUND))) {
        Row(Modifier.fillMaxWidth().background(SkUi.color(SkRole.BAR_TOP_GROUND)).padding(horizontal = 8.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, stringResource(R.string.sk_back), tint = SkUi.color(SkRole.ICON_BUTTON),
                modifier = Modifier.skIconFrame().clip(CircleShape).clickable(onClick = onBack).padding(10.dp).size(24.dp))
            Spacer(Modifier.width(6.dp))
            Text(stringResource(R.string.sk_ui_title), color = SkUi.color(SkRole.BAR_TOP_TITLE), fontSize = (SkUi.size(SkSize.HEADING_SIZE) + 2).sp,
                fontWeight = FontWeight(SkUi.size(SkSize.HEADING_WEIGHT)))
        }
        // The preview of the open section being worked in stays above the rows, so that every
        // drag of a slider is seen at once. It takes at most the upper half of the screen.
        val screen = with(LocalDensity.current) { LocalConfiguration.current.screenHeightDp.dp.roundToPx() }
        val shown = inOrder.filter { it.preview != null && it.key in SkUi.openSections && headerTops[it.key] != null }
        fun top(s: PageSection) = listTop + (headerTops[s.key] ?: 0) - scroll.value
        fun bottom(s: PageSection) = inOrder.getOrNull(inOrder.indexOf(s) + 1)?.let { n -> headerTops[n.key]?.let { listTop + it - scroll.value } } ?: Int.MAX_VALUE
        val pinned = shown.lastOrNull { top(it) <= screen / 3 && bottom(it) > 0 } ?: shown.firstOrNull { top(it) in 0..(screen * 3 / 4) }
        if (pinned != null) {
            Column(Modifier.fillMaxWidth().heightIn(max = with(LocalDensity.current) { (screen / 2).toDp() }).verticalScroll(rememberScrollState())
                .padding(horizontal = SK_EDGE, vertical = 4.dp)) {
                Text(stringResource(pinned.title) + " — " + stringResource(R.string.sk_ui_sub_preview), color = SkUi.color(SkRole.TEXT_NOTE), fontSize = noteSp(), modifier = Modifier.padding(bottom = 3.dp))
                pinned.preview?.invoke()
            }
            SkDivider()
        }
        Column(Modifier.fillMaxSize().onGloballyPositioned { viewTop = it.positionInRoot().y.toInt() }.verticalScroll(scroll)) {
            // The link to the app's own settings: the first element, the thick pill. Only where there is such a screen.
            if (onOpenAppSettings != null) {
                Box(Modifier.padding(start = SK_EDGE, end = SK_EDGE, top = 2.dp, bottom = 4.dp)) {
                    SkPill(stringResource(R.string.sk_ui_app_settings), main = true, opens = true, icon = Icons.Rounded.Settings, iconTint = SkUi.color(SkRole.ICON_VIEW), onClick = onOpenAppSettings)
                }
            }
            SearchField(query, onChange = { query = it; listing = true }, onFocus = { listing = true })
            if (listing && query.isNotBlank()) {
                Column(Modifier.padding(start = SK_EDGE, end = SK_EDGE, bottom = 6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (hits.isEmpty() && index != null) Text(stringResource(R.string.sk_ui_search_none), color = SkUi.color(SkRole.TEXT_NOTE), fontSize = noteSp())
                    val byKey = inOrder.associateBy { it.key }
                    hits.forEach { hit ->
                        val section = byKey[hit.section] ?: return@forEach
                        val item = hit.label?.let { stringResource(it) }
                        SkPill(
                            if (item == null) stringResource(hit.title) else stringResource(hit.title) + " › " + item,
                            fillWidth = true, opens = true, icon = section.icon, iconTint = SkUi.color(section.tint),
                        ) {
                            focus.clearFocus()
                            listing = false
                            jump.go(hit.section, item ?: SK_FOUND_HEADING)
                        }
                        hit.note?.let {
                            Text(it, color = SkUi.color(SkRole.TEXT_NOTE), fontSize = noteSp(), maxLines = 2, overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(start = 16.dp + rowIconGutter(), bottom = 2.dp))
                        }
                    }
                }
            }
            ChipIndex(
                sections = inOrder,
                onJump = { k ->
                    SkUi.setSectionOpen(k, true)
                    scope.launch { scroll.animateScrollTo(listTop + (headerTops[k] ?: 0)) }
                },
                onReorder = { SkUi.storeSectionOrder(it) },
            )
            AboutBlock()
            Column(Modifier.onGloballyPositioned { listTop = it.positionInParent().y.toInt() }) {
                inOrder.forEach { section ->
                    key(section.key) {
                        CompositionLocalProvider(LocalSkSection provides section.key) {
                            val open = section.key in SkUi.openSections
                            SectionHeader(
                                stringResource(section.title), section.icon, SkUi.color(section.tint), open,
                                Modifier.onGloballyPositioned { headerTops[section.key] = it.positionInParent().y.toInt() }.skFound(SK_FOUND_HEADING),
                            ) { SkUi.setSectionOpen(section.key, !open) }
                            if (open) section.content()
                        }
                    }
                }
            }
            Spacer(Modifier.height(SkUi.dp(SkSize.GROUP_SPACING) * 2 + 24.dp))
        }
    }
    }
}

/**
 * The search field: always there, above the chip index. A magnifier at its left, and a round ✕
 * that empties it once it holds text. [onFocus] brings the hits back when the field is tapped again.
 */
@Composable
private fun SearchField(query: String, onChange: (String) -> Unit, onFocus: () -> Unit) {
    Row(Modifier.padding(start = SK_EDGE, end = SK_EDGE, top = 2.dp, bottom = 6.dp).onFocusChanged { if (it.hasFocus) onFocus() }, verticalAlignment = Alignment.CenterVertically) {
        RowIcon(Icons.Rounded.Search, SkUi.color(SkRole.ICON_VIEW))
        SkTextField(query, onChange, Modifier.weight(1f), singleLine = true, hint = stringResource(R.string.sk_ui_search_hint))
        if (query.isNotEmpty()) {
            Spacer(Modifier.width(6.dp))
            Icon(Icons.Rounded.Close, stringResource(R.string.sk_ui_search_clear), tint = SkUi.color(SkRole.ICON_BUTTON),
                modifier = Modifier.skIconFrame().clip(CircleShape).clickable { onChange("") }.padding(8.dp).size(20.dp))
        }
    }
}

// ---------------------------------------------------------------- the index

/**
 * The index: one small outlined chip per section, each as wide as its icon and label, wrapping.
 * A tap unfolds the section and scrolls to it. A long press lifts the chip into a drag: the chips
 * reorder live under the finger, and the sections follow on drop.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChipIndex(sections: List<PageSection>, onJump: (String) -> Unit, onReorder: (List<String>) -> Unit) {
    val incoming = sections.map { it.key }
    var order by remember { mutableStateOf(incoming) }
    var dragging by remember { mutableStateOf<String?>(null) }
    // All three in root coordinates: the finger, where in the chip it took hold, and the place
    // the lifted chip holds in the grid; the chip is drawn at the finger, away from that place.
    var pointer by remember { mutableStateOf(Offset.Zero) }
    var grab by remember { mutableStateOf(Offset.Zero) }
    var slot by remember { mutableStateOf(Offset.Zero) }
    val bounds = remember { HashMap<String, Rect>() }
    val byKey = sections.associateBy { it.key }
    LaunchedEffect(incoming) { if (dragging == null) order = incoming }

    val textSp = SkUi.size(SkSize.NOTE_SIZE)
    val iconSize = with(LocalDensity.current) { (textSp * 1.25f).sp.toDp() }

    FlowRow(
        Modifier.fillMaxWidth().padding(horizontal = SK_EDGE, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        order.forEach { k ->
            val section = byKey[k] ?: return@forEach
            key(k) {
                val lifted = dragging == k
                // The outer box is the chip's place in the grid and takes the touches; the chip
                // inside it is what floats.
                Box(
                    Modifier.zIndex(if (lifted) 1f else 0f)
                        .onGloballyPositioned {
                            val rect = it.boundsInRoot()
                            bounds[k] = rect
                            if (dragging == k) slot = rect.topLeft
                        }
                        .pointerInput(k) {
                            awaitEachGesture {
                                val down = awaitFirstDown(requireUnconsumed = false)
                                val held = awaitLongPressOrCancellation(down.id)
                                if (held == null) {
                                    // Let go before the long press: a tap, unless the finger
                                    // wandered off (the page scrolled instead).
                                    val up = currentEvent.changes.firstOrNull { it.id == down.id }
                                    if (up != null && !up.pressed && (up.position - down.position).getDistance() < viewConfiguration.touchSlop) onJump(k)
                                } else {
                                    val place = bounds[k]?.topLeft ?: Offset.Zero
                                    slot = place
                                    grab = held.position
                                    pointer = place + held.position
                                    dragging = k
                                    drag(held.id) { change ->
                                        pointer += change.positionChange()
                                        change.consume()
                                        order = reordered(order, k, pointer, bounds)
                                    }
                                    dragging = null
                                    onReorder(order)
                                }
                            }
                        },
                ) {
                    Row(
                        Modifier.graphicsLayer {
                            if (lifted) {
                                translationX = pointer.x - grab.x - slot.x
                                translationY = pointer.y - grab.y - slot.y
                                scaleX = 1.12f
                                scaleY = 1.12f
                            }
                        }.clip(CircleShape).background(SkUi.color(SkRole.GROUND))
                            .border(if (lifted) 3.dp else 1.25.dp, SkUi.color(SkRole.CHIP_FRAME), CircleShape)
                            .padding(horizontal = 9.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(section.icon, null, tint = SkUi.color(section.tint), modifier = Modifier.size(iconSize))
                        Spacer(Modifier.width(iconSize / 3))
                        Text(stringResource(section.title), color = SkUi.color(SkRole.CHIP_TEXT), fontSize = textSp.sp, fontWeight = if (lifted) FontWeight.Bold else null, maxLines = 1)
                    }
                }
            }
        }
    }
}

/**
 * Where the dragged chip belongs once the finger is at [at]. It takes the place of the chip under
 * the finger only when the finger has passed that chip's middle or left the dragged chip's own
 * line: without that, two chips of unequal width swap back and forth under a resting finger.
 */
private fun reordered(order: List<String>, key: String, at: Offset, bounds: Map<String, Rect>): List<String> {
    val own = bounds[key] ?: return order
    val target = order.firstOrNull { it != key && bounds[it]?.contains(at) == true } ?: return order
    val from = order.indexOf(key)
    val to = order.indexOf(target)
    val there = bounds.getValue(target)
    val passed = if (to > from) at.y > own.bottom || at.x >= there.center.x else at.y < own.top || at.x <= there.center.x
    if (!passed) return order
    return order.toMutableList().apply { removeAt(from); add(to, key) }
}

// ---------------------------------------------------------------- headings

/**
 * A section's heading: its icon in the section's colour, the title bold and underlined as wide as
 * its words, and › when folded or ⌄ when open. The divider above it stays, folded or open.
 */
@Composable
private fun SectionHeader(title: String, icon: ImageVector?, tint: Color, open: Boolean, modifier: Modifier = Modifier, leading: (@Composable () -> Unit)? = null, onClick: () -> Unit) {
    val state = stringResource(if (open) R.string.sk_ui_section_open else R.string.sk_ui_section_folded)
    val size = SkUi.size(SkSize.HEADING_SIZE)
    val ink = SkUi.color(SkRole.TEXT_HEADING)
    Column(modifier.fillMaxWidth()) {
        Spacer(Modifier.height(SkUi.dp(SkSize.GROUP_SPACING)))
        SkDivider()
        Row(
            Modifier.fillMaxWidth().clickable(onClick = onClick).semantics { stateDescription = state }.padding(start = SK_EDGE, end = SK_EDGE, top = 8.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leading != null) leading() else if (icon != null) RowIcon(icon, tint, size)
            // Max, not Min: with Min a Japanese title, which may break after every character, shrinks to one.
            Column(Modifier.width(IntrinsicSize.Max)) {
                Text(title, color = ink, fontSize = size.sp, fontWeight = FontWeight(SkUi.size(SkSize.HEADING_WEIGHT)), maxLines = 1, softWrap = false)
                Box(Modifier.fillMaxWidth().padding(top = 2.dp).height(2.5.dp).background(ink))
            }
            Spacer(Modifier.weight(1f))
            Text(if (open) "⌄" else "›", color = ink, fontSize = size.sp, fontWeight = FontWeight.Bold)
        }
    }
}

// ---------------------------------------------------------------- about this app

/**
 * What the app is: a folding block under the index, headed by the app's own icon in its own
 * colours. Not a section: no chip, no place in the order. Read from what is installed and running.
 */
@Composable
private fun AboutBlock() {
    val context = LocalContext.current
    val open = "about" in SkUi.openSections
    val pm = context.packageManager
    val info = remember { runCatching { pm.getPackageInfo(context.packageName, 0) }.getOrNull() }
    val label = remember { runCatching { context.applicationInfo.loadLabel(pm).toString() }.getOrNull() } ?: stringResource(R.string.app_name)
    val icon = remember { runCatching { pm.getApplicationIcon(context.packageName).toBitmap(96, 96).asImageBitmap() }.getOrNull() }
    val size = SkUi.size(SkSize.HEADING_SIZE)
    val iconDp = with(LocalDensity.current) { maxOf((size * 1.25f).sp.toDp(), 18.dp) }
    SectionHeader(
        label, null, SkUi.color(SkRole.TEXT_HEADING), open,
        leading = { if (icon != null) { Image(icon, null, Modifier.size(iconDp)); Spacer(Modifier.width(iconDp / 2)) } },
    ) { SkUi.setSectionOpen("about", !open) }
    if (!open) return

    val stamp = remember { SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ROOT) }
    val startedAt = remember { System.currentTimeMillis() - (SystemClock.elapsedRealtime() - Process.getStartElapsedRealtime()) }
    val rows = buildList {
        add(R.string.sk_about_package to context.packageName)
        add(R.string.sk_about_version to info?.versionName.orEmpty())
        if (info != null) add(R.string.sk_about_version_code to (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) info.longVersionCode else @Suppress("DEPRECATION") info.versionCode.toLong()).toString())
        // The version is our own; upstream's version and the upstream commit the fork stands on
        // ("<date>.<HH-MM>.g<sha>") come from the build.
        val name = "+" + BuildConfig.UPSTREAM_PIN + "+"
        val upstream = BuildConfig.UPSTREAM_VERSION
        if (upstream.isNotEmpty()) add(R.string.sk_about_upstream_version to stringResource(R.string.sk_about_upstream_name) + " " + upstream)
        Regex("""\+(\d{4}-\d{2}-\d{2})\.(\d{2})-(\d{2})\.g([0-9a-f]+)\+""").find(name)?.let { m ->
            val (date, hh, mm, sha) = m.destructured
            add(R.string.sk_about_upstream_commit to stringResource(R.string.sk_about_upstream_commit_value, sha, date, "$hh:$mm"))
        }
        add(R.string.sk_about_build to BuildConfig.FLAVOR + " · " + BuildConfig.BUILD_TYPE)
        if (info != null) {
            add(R.string.sk_about_first_installed to stamp.format(Date(info.firstInstallTime)))
            add(R.string.sk_about_this_installed to stamp.format(Date(info.lastUpdateTime)))
        }
        val minutes = (System.currentTimeMillis() - startedAt) / 60_000
        add(R.string.sk_about_running_since to stamp.format(Date(startedAt)) + " (" +
            stringResource(R.string.sk_about_running_for, (minutes / 1440).toInt(), ((minutes / 60) % 24).toInt(), (minutes % 60).toInt()) + ")")
        add(R.string.sk_about_author to stringResource(R.string.sk_about_author_value))
        add(R.string.sk_about_based_on to stringResource(R.string.sk_about_based_on_value))
        add(R.string.sk_about_licence to stringResource(R.string.sk_about_licence_value))
    }
    Row(Modifier.padding(start = skIndent(1), end = SK_EDGE, top = 2.dp)) {
        // Two columns: the labels as wide as the widest of them, the values behind, selectable.
        Column(Modifier.width(IntrinsicSize.Max)) {
            rows.forEach { (label, _) -> Text(stringResource(label), color = SkUi.color(SkRole.TEXT_NOTE), fontSize = 13.sp, lineHeight = 20.sp, maxLines = 1, softWrap = false) }
        }
        Spacer(Modifier.width(12.dp))
        SelectionContainer {
            Column { rows.forEach { (_, value) -> Text(value, color = SkUi.color(SkRole.TEXT_BODY), fontSize = 14.sp, lineHeight = 20.sp, maxLines = 1, softWrap = false) } }
        }
    }
    val address = stringResource(R.string.sk_about_repository)
    val noBrowser = stringResource(R.string.sk_about_no_browser)
    ActionRow(stringResource(R.string.sk_about_source), Icons.AutoMirrored.Rounded.OpenInNew, description = address, opens = true) {
        try { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(address)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
        catch (_: ActivityNotFoundException) { SkToast.show(noBrowser, long = true) }
    }
}

// ---------------------------------------------------------------- sections

@Composable
private fun LanguageSection() {
    val context = LocalContext.current
    var picking by remember { mutableStateOf(false) }
    val current = SkLanguage.currentName(context) ?: stringResource(R.string.sk_ui_lang_system)
    ActionRow(stringResource(R.string.sk_ui_lang_row, current), Icons.Rounded.Language, SkRole.SEC_WORDS,
        description = stringResource(R.string.sk_ui_lang_note), main = true, opens = true) { picking = true }
    if (picking) SkLanguageDialog { picking = false }
}

/** The rows of one group: its fonts, its colours and its measures, each under a sub-heading and one step further in. */
@Composable
internal fun GroupSection(group: SkGroup, fonts: List<SkFont> = emptyList()) {
    if (fonts.isNotEmpty()) {
        SubHeader(stringResource(R.string.sk_ui_sub_fonts))
        fonts.forEach { FontRow(it) }
    }
    val roles = SkRole.entries.filter { it.group == group }
    if (roles.isNotEmpty()) {
        SubHeader(stringResource(R.string.sk_ui_sub_colours))
        roles.forEach { ColorRow(it) }
    }
    val sizes = SkSize.entries.filter { it.group == group }
    if (sizes.isNotEmpty()) {
        SubHeader(stringResource(R.string.sk_ui_sub_measures))
        sizes.forEach { SliderRow(it) }
    }
}

@Composable
private fun MaintenanceSection() {
    var confirm by remember { mutableStateOf(0) }
    ActionRow(stringResource(R.string.sk_ui_reset_order), Icons.Rounded.RestartAlt, SkRole.ICON_CALL, description = stringResource(R.string.sk_ui_reset_order_note)) { SkUi.resetSectionOrder() }
    ActionRow(stringResource(R.string.sk_flt_reset_order), Icons.Rounded.RestartAlt, SkRole.ICON_CALL, description = stringResource(R.string.sk_flt_reset_order_note)) { SkFilterStore.resetAll() }
    ActionRow(stringResource(R.string.sk_ui_reset_colours), Icons.Rounded.RestartAlt, description = stringResource(R.string.sk_ui_reset_colours_note), destructive = true) { confirm = 1 }
    ActionRow(stringResource(R.string.sk_ui_reset_all), Icons.Rounded.DeleteForever, description = stringResource(R.string.sk_ui_reset_all_note), destructive = true) { confirm = 2 }
    if (confirm != 0) {
        val all = confirm == 2
        SkDialog(
            onDismiss = { confirm = 0 },
            title = stringResource(if (all) R.string.sk_ui_reset_all else R.string.sk_ui_reset_colours),
            icon = Icons.Rounded.RestartAlt, iconTint = SkUi.color(SkRole.PILL_DESTRUCTIVE),
            buttons = {
                SkPill(stringResource(R.string.sk_cancel)) { confirm = 0 }
                SkPill(stringResource(R.string.sk_ui_reset_confirm), main = true, destructive = true) {
                    if (all) SkUi.resetEverything() else SkUi.resetAllColors()
                    confirm = 0
                }
            },
        ) { Text(stringResource(if (all) R.string.sk_ui_reset_all_ask else R.string.sk_ui_reset_colours_ask)) }
    }
}
