package app.marlboroadvance.mpvex.shiroikuma.sk

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitLongPressOrCancellation
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.boundsInParent
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.zIndex
import app.marlboroadvance.mpvex.R
import kotlin.math.roundToInt

// The filter look of the black-yellow skill: the search field over a list, the share bar of its
// exclusive states, the filter row (what is on as tokens, else the pinned chips; the fold button)
// and the fold-under with one line per group. Every measure and colour is a role of the UI page's
// section "Filters". A screen describes its filters with the classes below; this file draws them.

/** A state of the share bar: every item of the list is in exactly one. */
class SkShare(val key: String, val label: String, val icon: ImageVector, val color: Color, val count: Int)

/** A chip of the fold-under. [key] is unique on its screen; [fixed] chips ("All") never move. */
class SkFilterChip(
    val key: String,
    val label: String,
    val icon: ImageVector,
    val color: Color,
    val on: Boolean,
    val explain: String,
    val count: Int? = null,
    val fixed: Boolean = false,
    val onClick: () -> Unit,
)

/** A line of the fold-under: its heading, in its colour, then its chips. */
class SkFilterGroup(val key: String, val label: String, val icon: ImageVector, val color: Color, val chips: List<SkFilterChip>)

/** What is on, shown in the row: a tap on its ✕ switches it off. */
class SkToken(val key: String, val label: String, val icon: ImageVector, val color: Color, val onClear: () -> Unit)

/**
 * What each screen remembers of its filters: whether the fold-under is open and at which size,
 * which chips are pinned up into the row, and the order of the chips in each group. Kept in the
 * UI page's own file, so that it travels in the UI page's export, and cleared by "Reset filter
 * order" in Maintenance.
 */
object SkFilterStore {
    private const val PREFIX = "flt_"
    private var prefs: SharedPreferences? = null
    var revision by mutableIntStateOf(0)
        private set

    fun init(context: Context) {
        if (prefs == null) prefs = context.applicationContext.getSharedPreferences(SkUi.PREFS, Context.MODE_PRIVATE)
    }

    private fun bump() { revision++ }

    fun isOpen(screen: String) = prefs?.getBoolean("${PREFIX}${screen}_open", false) ?: false
    fun setOpen(screen: String, open: Boolean) { prefs?.edit()?.putBoolean("${PREFIX}${screen}_open", open)?.apply(); bump() }

    fun isWide(screen: String) = prefs?.getBoolean("${PREFIX}${screen}_wide", false) ?: false
    fun setWide(screen: String, wide: Boolean) { prefs?.edit()?.putBoolean("${PREFIX}${screen}_wide", wide)?.apply(); bump() }

    fun pinned(screen: String, default: List<String>): List<String> =
        prefs?.getString("${PREFIX}${screen}_pins", null)?.let { s -> s.split(',').filter { it.isNotEmpty() } } ?: default
    fun setPinned(screen: String, keys: List<String>) { prefs?.edit()?.putString("${PREFIX}${screen}_pins", keys.joinToString(","))?.apply(); bump() }

    fun order(screen: String, group: String): List<String> =
        prefs?.getString("${PREFIX}${screen}_order_$group", null)?.split(',')?.filter { it.isNotEmpty() }.orEmpty()
    fun setOrder(screen: String, group: String, keys: List<String>) { prefs?.edit()?.putString("${PREFIX}${screen}_order_$group", keys.joinToString(","))?.apply(); bump() }

    /** "Reset filter order": pins, orders, open state and size of every screen go back to the defaults. */
    fun resetAll() {
        val p = prefs ?: return
        val e = p.edit()
        p.all.keys.filter { it.startsWith(PREFIX) }.forEach { e.remove(it) }
        e.apply()
        bump()
    }
}

/** Applies a stored order to [chips]: the fixed ones first, as given; known keys in their stored place; new ones at the end. */
private fun ordered(chips: List<SkFilterChip>, stored: List<String>): List<SkFilterChip> {
    val fixed = chips.filter { it.fixed }
    val free = chips.filterNot { it.fixed }
    val byKey = free.associateBy { it.key }
    val known = stored.mapNotNull { byKey[it] }
    return fixed + known + free.filter { it.key !in stored }
}

/** The soft glow of a chosen filter — allowed here and only here. */
private fun Modifier.skGlow(color: Color, on: Boolean, radius: androidx.compose.ui.unit.Dp, corner: androidx.compose.ui.unit.Dp): Modifier =
    if (!on || radius.value <= 0f) this else drawBehind {
        drawIntoCanvas { c ->
            val paint = android.graphics.Paint().apply {
                isAntiAlias = true
                style = android.graphics.Paint.Style.STROKE
                strokeWidth = radius.toPx()
                this.color = color.copy(alpha = 0.55f).toArgb()
                maskFilter = android.graphics.BlurMaskFilter(radius.toPx(), android.graphics.BlurMaskFilter.Blur.NORMAL)
            }
            c.nativeCanvas.drawRoundRect(0f, 0f, size.width, size.height, corner.toPx(), corner.toPx(), paint)
        }
    }

/** A chip or token: an outlined pill in its filter's colour. On = the thick frame, bold text and the glow; never a fill. */
@Composable
private fun FilterPill(
    label: String,
    icon: ImageVector,
    color: Color,
    on: Boolean,
    modifier: Modifier = Modifier,
    count: Int? = null,
    onClose: (() -> Unit)? = null,
) {
    val shape = RoundedCornerShape(50)
    val frame = SkUi.dp(if (on) SkSize.FILTER_ON else SkSize.FILTER_OFF)
    val ink = SkUi.color(SkRole.FILTER_BASE)
    Row(
        modifier.skGlow(color, on, SkUi.dp(SkSize.FILTER_GLOW), 17.dp).clip(shape).background(SkUi.color(SkRole.CHIP_GROUND))
            .then(if (frame.value > 0f) Modifier.border(frame, if (on) color else color.copy(alpha = 0.75f), shape) else Modifier)
            .heightIn(min = 34.dp).padding(start = 10.dp, end = if (onClose != null) 4.dp else 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = color, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(5.dp))
        Text(label, color = ink, fontSize = 14.sp, fontWeight = if (on) FontWeight.Bold else FontWeight.Normal, maxLines = 1)
        if (count != null) {
            Box(Modifier.padding(horizontal = 6.dp).width(1.dp).height(16.dp).background(color))
            Text(count.toString(), color = color, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
        if (onClose != null) {
            Box(Modifier.size(28.dp).clip(CircleShape).clickable(onClick = onClose), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.Close, null, tint = ink, modifier = Modifier.size(16.dp))
            }
        }
    }
}

/** What a held and let-go chip says it does, with the way to the UI page where its look is set. */
@Composable
private fun Explain(chip: SkFilterChip, pinned: Boolean, onPin: () -> Unit, onDismiss: () -> Unit, onOpenUi: (() -> Unit)?) {
    SkDialog(
        onDismiss = onDismiss,
        title = chip.label,
        icon = chip.icon,
        iconTint = chip.color,
        buttons = {
            if (onOpenUi != null) SkPill(stringResource(R.string.sk_flt_ui_page), opens = true) { onDismiss(); onOpenUi() }
            if (!chip.fixed) SkPill(stringResource(if (pinned) R.string.sk_flt_unpin else R.string.sk_flt_pin)) { onPin(); onDismiss() }
            SkPill(stringResource(R.string.sk_ok), main = true, onClick = onDismiss)
        },
    ) {
        Text(chip.explain)
        Spacer(Modifier.height(8.dp))
        Text(stringResource(R.string.sk_flt_drag_note), color = SkUi.color(SkRole.TEXT_NOTE), fontSize = 13.sp)
    }
}

/**
 * A line of chips that can be rearranged: held, a chip vibrates once and follows the finger;
 * let go over another chip, it takes that place. Carried up (or down, [carryDown]) by more than
 * a chip's height, it leaves the line: [onCarry]. Held and let go without moving, it explains
 * itself: [onExplain]. A plain tap: the chip's own action.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ReorderLine(
    chips: List<SkFilterChip>,
    wrap: Boolean,
    carryDown: Boolean,
    showCounts: Boolean,
    onOrder: (List<String>) -> Unit,
    onCarry: (String) -> Unit,
    onExplain: (SkFilterChip) -> Unit,
    scrollTo: String? = null,
) {
    val haptic = LocalHapticFeedback.current
    val bounds = remember { mutableStateMapOf<String, Rect>() }
    var dragging by remember { mutableStateOf<String?>(null) }
    var shift by remember { mutableStateOf(Offset.Zero) }
    val density = LocalDensity.current
    val carryPx = with(density) { 40.dp.toPx() }
    val slopPx = with(density) { 10.dp.toPx() }

    val item: @Composable (SkFilterChip) -> Unit = { chip ->
        val moving = dragging == chip.key
        FilterPill(
            chip.label, chip.icon, chip.color, chip.on,
            count = if (showCounts) chip.count else null,
            modifier = Modifier
                .onGloballyPositioned { bounds[chip.key] = it.boundsInParent() }
                .zIndex(if (moving) 1f else 0f)
                .offset { if (moving) IntOffset(shift.x.roundToInt(), shift.y.roundToInt()) else IntOffset.Zero }
                .alpha(if (moving) 0.85f else 1f)
                .pointerInput(chip.key, chip.on) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val held = awaitLongPressOrCancellation(down.id)
                        if (held == null) {
                            val up = currentEvent.changes.firstOrNull { it.id == down.id }
                            if (up != null && !up.pressed && (up.position - down.position).getDistance() < viewConfiguration.touchSlop) chip.onClick()
                        } else {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            dragging = chip.key
                            shift = Offset.Zero
                            drag(held.id) { change -> shift += change.positionChange(); change.consume() }
                            val moved = shift
                            dragging = null
                            shift = Offset.Zero
                            when {
                                moved.getDistance() < slopPx -> onExplain(chip)
                                chip.fixed -> Unit
                                (!carryDown && moved.y < -carryPx) || (carryDown && moved.y > carryPx) -> onCarry(chip.key)
                                else -> {
                                    val from = bounds[chip.key] ?: return@awaitEachGesture
                                    val at = from.center + moved
                                    val target = chips.filter { !it.fixed && it.key != chip.key }
                                        .firstOrNull { bounds[it.key]?.contains(at) == true } ?: return@awaitEachGesture
                                    val keys = chips.map { it.key }.toMutableList()
                                    keys.remove(chip.key)
                                    val to = keys.indexOf(target.key) + if (at.x > (bounds[target.key]?.center?.x ?: 0f)) 1 else 0
                                    keys.add(to.coerceIn(0, keys.size), chip.key)
                                    onOrder(keys)
                                }
                            }
                        }
                    }
                },
        )
    }
    if (wrap) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) { chips.forEach { item(it) } }
    } else {
        val scroll = rememberScrollState()
        // On opening, each line scrolls to its chosen chip.
        LaunchedEffect(scrollTo, bounds[scrollTo]) {
            bounds[scrollTo]?.let { scroll.animateScrollTo((it.left - 40f).roundToInt().coerceAtLeast(0)) }
        }
        Row(Modifier.horizontalScroll(scroll), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            chips.forEach { item(it) }
        }
    }
}

/** The search field over a list: always shown, with the count and the ✕ that clears every filter. */
@Composable
fun SkFilterSearch(
    query: String,
    onQuery: (String) -> Unit,
    hint: String,
    found: Int,
    total: Int?,
    anyOn: Boolean,
    onClearAll: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(24.dp)
    val ink = SkUi.color(SkRole.FILTER_FIELD)
    Row(
        modifier.fillMaxWidth().clip(shape).background(SkUi.color(SkRole.GROUND))
            .border(skPillWidth(false), SkUi.color(SkRole.FIELD_FRAME), shape).heightIn(min = 46.dp).padding(start = 14.dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Rounded.Search, null, tint = ink, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(10.dp))
        Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            if (query.isEmpty()) Text(hint, color = SkUi.color(SkRole.TEXT_NOTE), fontSize = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            BasicTextField(
                query, onQuery, singleLine = true, modifier = Modifier.fillMaxWidth(),
                textStyle = TextStyle(color = SkUi.color(SkRole.FIELD_TEXT), fontSize = 16.sp),
                cursorBrush = SolidColor(SkUi.color(SkRole.FIELD_CURSOR)),
            )
        }
        if (query.isNotEmpty()) {
            Box(Modifier.size(32.dp).clip(CircleShape).clickable { onQuery("") }, contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.Close, stringResource(R.string.sk_flt_clear_text), tint = SkUi.color(SkRole.TEXT_NOTE), modifier = Modifier.size(18.dp))
            }
        }
        if (anyOn) {
            Box(Modifier.size(32.dp).clip(CircleShape).clickable(onClick = onClearAll), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.Close, stringResource(R.string.sk_flt_clear_all), tint = ink, modifier = Modifier.size(18.dp))
            }
        }
        Text(found.toString(), color = SkUi.color(SkRole.FILTER_COUNT), fontWeight = FontWeight.Bold, fontSize = 16.sp)
        if (total != null) Text(" / $total", color = SkUi.color(SkRole.TEXT_NOTE), fontSize = 14.sp)
        Spacer(Modifier.width(6.dp))
    }
}

/** The share bar: one rounded segment per state, as wide as its share. A tap chooses that state; held, it names it. */
@Composable
private fun ShareBar(shares: List<SkShare>, chosen: String?, onChoose: (String?) -> Unit) {
    val total = shares.sumOf { it.count }.coerceAtLeast(1)
    val height = SkUi.dp(SkSize.FILTER_BAR)
    val dim = SkUi.size(SkSize.FILTER_DIM) / 100f
    var held by remember { mutableStateOf<String?>(null) }
    Row(Modifier.fillMaxWidth().height(height * 3 + 8.dp).padding(horizontal = 4.dp), horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
        shares.forEach { s ->
            val isChosen = chosen == s.key
            Box(
                Modifier.weight((s.count.toFloat() / total).coerceAtLeast(0.06f)).height(height * 3 + 8.dp)
                    .pointerInput(s.key, chosen) {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            val long = awaitLongPressOrCancellation(down.id)
                            if (long == null) {
                                val up = currentEvent.changes.firstOrNull { it.id == down.id }
                                if (up != null && !up.pressed) onChoose(if (isChosen) null else s.key)
                            } else {
                                held = s.key
                                do { val e = awaitPointerEvent() } while (e.changes.any { it.pressed })
                                held = null
                            }
                        }
                    },
                contentAlignment = Alignment.Center,
            ) {
                val h = if (isChosen) height * 2 else height
                Box(
                    Modifier.fillMaxWidth().height(h).skGlow(s.color, isChosen, SkUi.dp(SkSize.FILTER_GLOW), h / 2)
                        .clip(RoundedCornerShape(50)).background(if (chosen == null || isChosen) s.color else s.color.copy(alpha = dim)),
                )
                if (held == s.key) {
                    Popup(alignment = Alignment.TopCenter, offset = IntOffset(0, with(LocalDensity.current) { -44.dp.roundToPx() })) {
                        FilterPill("${s.label}  ${s.count}", s.icon, s.color, on = true)
                    }
                }
            }
        }
    }
}

/**
 * The whole head of a filtered list: search field, share bar (where the list has exclusive
 * states), filter row and fold-under. [screen] keys what is remembered; [defaultPins] are the
 * chips the row shows while nothing is on, until the user pins others.
 */
@Composable
fun SkFilterHead(
    screen: String,
    query: String,
    onQuery: (String) -> Unit,
    hint: String,
    found: Int,
    total: Int?,
    shares: List<SkShare>?,
    chosenShare: String?,
    onChooseShare: (String?) -> Unit,
    groups: List<SkFilterGroup>,
    tokens: List<SkToken>,
    defaultPins: List<String>,
    onClearAll: () -> Unit,
    onOpenUi: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    remember { SkFilterStore.init(context) }
    @Suppress("UNUSED_VARIABLE") val rev = SkFilterStore.revision
    val open = SkFilterStore.isOpen(screen)
    val wide = SkFilterStore.isWide(screen)
    val pins = SkFilterStore.pinned(screen, defaultPins)
    val laid = groups.map { g -> SkFilterGroup(g.key, g.label, g.icon, g.color, ordered(g.chips, SkFilterStore.order(screen, g.key))) }
    val allChips = laid.flatMap { it.chips }.associateBy { it.key }
    var explain by remember { mutableStateOf<SkFilterChip?>(null) }
    val anyOn = tokens.isNotEmpty() || query.isNotEmpty()

    Column(modifier.fillMaxWidth().padding(horizontal = 12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        SkFilterSearch(query, onQuery, hint, found, total, anyOn, onClearAll)
        if (!shares.isNullOrEmpty()) ShareBar(shares, chosenShare, onChooseShare)
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f)) {
                if (tokens.isNotEmpty()) {
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        tokens.forEach { t -> FilterPill(t.label, t.icon, t.color, on = true, onClose = t.onClear) }
                    }
                } else {
                    val pinnedChips = pins.mapNotNull { allChips[it] }.map { c ->
                        // In the row a pinned chip is a thin chip: a tap switches it on.
                        SkFilterChip(c.key, c.label, c.icon, c.color, on = false, explain = c.explain, fixed = false, onClick = c.onClick)
                    }
                    if (pinnedChips.isEmpty()) {
                        Text(stringResource(R.string.sk_flt_nothing_on), color = SkUi.color(SkRole.TEXT_NOTE), fontSize = 13.sp, modifier = Modifier.padding(start = 4.dp))
                    } else {
                        ReorderLine(
                            pinnedChips, wrap = false, carryDown = true, showCounts = false,
                            onOrder = { SkFilterStore.setPinned(screen, it) },
                            onCarry = { k -> SkFilterStore.setPinned(screen, pins - k) },
                            onExplain = { explain = allChips[it.key] },
                        )
                    }
                }
            }
            Spacer(Modifier.width(8.dp))
            FoldButton(open, tokens.size) { SkFilterStore.setOpen(screen, !open) }
        }
        if (open) {
            FoldUnder(
                laid, wide,
                onWide = { SkFilterStore.setWide(screen, !wide) },
                onClear = onClearAll,
                onOrder = { g, keys -> SkFilterStore.setOrder(screen, g, keys) },
                onPin = { k -> if (k !in pins) SkFilterStore.setPinned(screen, pins + k) },
                onExplain = { explain = it },
            )
        }
    }
    explain?.let { c ->
        val pinned = c.key in pins
        Explain(c, pinned, onPin = { SkFilterStore.setPinned(screen, if (pinned) pins - c.key else pins + c.key) }, onDismiss = { explain = null }, onOpenUi = onOpenUi)
    }
}

/** The fold button: a chevron, a thick frame while open, and a badge with the number of things that are on. */
@Composable
private fun FoldButton(open: Boolean, on: Int, onClick: () -> Unit) {
    val base = SkUi.color(SkRole.FILTER_BASE)
    Box(contentAlignment = Alignment.TopEnd) {
        Box(
            Modifier.padding(top = 4.dp, end = 4.dp).size(38.dp).skGlow(base, open, SkUi.dp(SkSize.FILTER_GLOW), 19.dp).clip(CircleShape)
                .background(SkUi.color(SkRole.CHIP_GROUND))
                .border(SkUi.dp(if (open) SkSize.FILTER_ON else SkSize.FILTER_OFF), base, CircleShape).clickable(onClick = onClick),
            contentAlignment = Alignment.Center,
        ) { Icon(if (open) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown, stringResource(R.string.sk_flt_fold), tint = base) }
        if (on > 0) {
            val badge = SkUi.size(SkSize.FILTER_BADGE)
            Box(Modifier.size(badge.dp).clip(CircleShape).background(SkUi.color(SkRole.FILTER_BADGE)), contentAlignment = Alignment.Center) {
                Text(on.toString(), color = SkUi.color(SkRole.FILTER_BADGE_TEXT), fontSize = (badge * 0.61f).sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

/** The fold-under: in place under the row, one line per group, the foot with the size pill, a line of help and Clear. */
@Composable
private fun FoldUnder(
    groups: List<SkFilterGroup>,
    wide: Boolean,
    onWide: () -> Unit,
    onClear: () -> Unit,
    onOrder: (String, List<String>) -> Unit,
    onPin: (String) -> Unit,
    onExplain: (SkFilterChip) -> Unit,
) {
    val shape = RoundedCornerShape(SkUi.dp(SkSize.FILTER_RADIUS))
    Column(
        Modifier.fillMaxWidth().clip(shape).background(SkUi.color(SkRole.GROUND))
            .border(SkUi.dp(SkSize.FILTER_OFF), SkUi.color(SkRole.FILTER_PANEL_FRAME), shape).padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        groups.forEach { g ->
            Row(verticalAlignment = if (wide) Alignment.Top else Alignment.CenterVertically) {
                Row(Modifier.widthIn(min = 96.dp).padding(top = if (wide) 8.dp else 0.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(g.icon, null, tint = g.color, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(g.label, color = g.color, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
                Spacer(Modifier.width(8.dp))
                Box(Modifier.weight(1f)) {
                    ReorderLine(
                        g.chips, wrap = wide, carryDown = false, showCounts = true,
                        onOrder = { keys -> onOrder(g.key, keys) },
                        onCarry = onPin,
                        onExplain = onExplain,
                        scrollTo = g.chips.firstOrNull { it.on }?.key,
                    )
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            FilterPill(
                stringResource(if (wide) R.string.sk_flt_less else R.string.sk_flt_more),
                if (wide) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown, SkUi.color(SkRole.FILTER_BASE), on = false,
                modifier = Modifier.clip(RoundedCornerShape(50)).clickable(onClick = onWide),
            )
            Text(
                stringResource(R.string.sk_flt_help), color = SkUi.color(SkRole.TEXT_NOTE), fontSize = 12.sp, maxLines = 2,
                overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
            )
            FilterPill(
                stringResource(R.string.sk_flt_clear), Icons.Rounded.Close, SkUi.color(SkRole.FILTER_BASE), on = false,
                modifier = Modifier.clip(RoundedCornerShape(50)).clickable(onClick = onClear),
            )
        }
    }
}

/** The UI page's preview of the section "Filters": the field, a bar with one state chosen, a token and a line of chips. */
@Composable
internal fun FiltersPreview() {
    val shape = RoundedCornerShape(10.dp)
    Column(
        Modifier.fillMaxWidth().clip(shape).background(SkUi.color(SkRole.GROUND)).border(1.dp, SkUi.color(SkRole.ROW_RULE), shape).padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        val base = SkUi.color(SkRole.FILTER_BASE)
        val started = SkUi.color(SkRole.FILTER_STARTED)
        SkFilterSearch("", {}, stringResource(R.string.sk_flt_search_videos), 1, 4, anyOn = true, onClearAll = {})
        ShareBar(
            listOf(
                SkShare("u", stringResource(R.string.sk_flt_unplayed), Icons.Rounded.Search, SkUi.color(SkRole.FILTER_UNPLAYED), 2),
                SkShare("s", stringResource(R.string.sk_flt_started), Icons.Rounded.Search, started, 1),
                SkShare("f", stringResource(R.string.sk_flt_finished), Icons.Rounded.Search, SkUi.color(SkRole.FILTER_FINISHED), 1),
            ),
            "s", {},
        )
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            FilterPill(stringResource(R.string.sk_flt_started), Icons.Rounded.KeyboardArrowUp, started, on = true, onClose = {})
            Spacer(Modifier.weight(1f))
            FoldButton(open = true, on = 1) {}
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            FilterPill(stringResource(R.string.sk_flt_all), Icons.Rounded.Search, base, on = false, count = 4)
            FilterPill(stringResource(R.string.sk_flt_started), Icons.Rounded.Search, started, on = true, count = 1)
        }
    }
}
