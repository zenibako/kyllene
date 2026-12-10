package dev.hermeskotlin.designsystem.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import dev.hermeskotlin.designsystem.VolumePaging
import dev.hermeskotlin.designsystem.isEInkDevice
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

// Off a Kompakt, Android has no scrollbars (touch scrolling shows where you are). On a Kompakt each list gets the
// stock apps' pager: ▲ and ▼ at the ends of a pill scrollbar, and volume up and down page it too (VolumePaging).

@Composable
actual fun VerticalScrollbar(state: ScrollState, modifier: Modifier) {
    if (!isEInkDevice) return
    val scope = rememberCoroutineScope()
    val thumb by remember(state) {
        derivedStateOf {
            val max = state.maxValue
            val view = state.viewportSize
            if (max <= 0 || max == Int.MAX_VALUE || view <= 0) null else {
                val total = (max + view).toFloat()
                Thumb(state.value / total, view / total, state.value > 0, state.value < max)
            }
        }
    }
    KompaktPager(modifier, thumb) { direction ->
        scope.launch {
        state.scroll {
            scrollBy(direction * state.viewportSize * PAGE)
            withFrameNanos { }
        }
    }
    }
}

@Composable
actual fun VerticalScrollbar(state: LazyListState, modifier: Modifier) {
    if (!isEInkDevice) return
    val scope = rememberCoroutineScope()
    val thumb by remember(state) { derivedStateOf { state.thumb() } }
    KompaktPager(modifier, thumb) { direction -> scope.pageBy(state, direction) }
}

@Composable
actual fun HorizontalScrollbar(state: ScrollState, modifier: Modifier) = Unit

/** Where the thumb sits, as fractions of the track, and whether there is more above and below. */
private class Thumb(val start: Float, val length: Float, val canUp: Boolean, val canDown: Boolean)

private const val PAGE = 0.85f

private fun LazyListState.thumb(): Thumb? {
    val info = layoutInfo
    val items = info.visibleItemsInfo
    val total = info.totalItemsCount
    if (items.isEmpty() || total == 0) return null
    val first = items.first()
    val last = items.last()
    // Fractions of items cut off at each end, so the thumb moves smoothly within an item.
    // Whether there is more to see comes from the list itself, so content padding (a chat's inset under the
    // composer, a list's footer) still counts. The items only place the thumb.
    val ends = pagerEnds(info.reverseLayout, canScrollForward, canScrollBackward) ?: return null
    val above = first.index + (info.viewportStartOffset - first.offset).coerceAtLeast(0) / first.size.coerceAtLeast(1).toFloat()
    val below = (total - 1 - last.index) + (last.offset + last.size - info.viewportEndOffset).coerceAtLeast(0) / last.size.coerceAtLeast(1).toFloat()
    val shown = (total - above - below).coerceAtLeast(0.5f)
    val length = (shown / total).coerceIn(0.08f, 1f)
    val start = (above / total).coerceIn(0f, 1f - length)
    // A reversed list (a chat, newest at the bottom) counts its items from the bottom.
    val top = if (info.reverseLayout) 1f - start - length else start
    return Thumb(top, length, ends.first, ends.second)
}

/** How far one page moves: [PAGE] of the part of a [viewport] its content padding leaves readable. */
internal fun pageDistance(viewport: Int, before: Int, after: Int): Float =
    (viewport - before - after).coerceAtLeast(viewport / 4) * PAGE

/**
 * Whether ▲ and ▼ have somewhere to go, from which ways the list can scroll; null when it can't scroll at all.
 * A reversed list's forward is up the screen.
 */
internal fun pagerEnds(reverse: Boolean, canScrollForward: Boolean, canScrollBackward: Boolean): Pair<Boolean, Boolean>? {
    if (!canScrollForward && !canScrollBackward) return null
    return if (reverse) canScrollForward to canScrollBackward else canScrollBackward to canScrollForward
}

private fun CoroutineScope.pageBy(state: LazyListState, direction: Int) = launch {
    val info = state.layoutInfo
    // Only what's readable: content padding (a chat's room under the floating message box) is covered.
    val view = pageDistance(info.viewportEndOffset - info.viewportStartOffset, info.beforeContentPadding, info.afterContentPadding)
    // In a reversed list a positive scroll moves toward the top of the screen.
    // Held as one scroll over the next frames, so a list that follows its end (a chat) sees the reader move away
    // while the scroll is still in progress rather than pulling the view back down after it.
    state.scroll {
        scrollBy(if (info.reverseLayout) -direction * view else direction * view)
        withFrameNanos { }
        withFrameNanos { }
    }
}

/** ▲, the pill track with its thumb, ▼; nothing while everything fits. Registers with [VolumePaging]. */
@Composable
private fun KompaktPager(modifier: Modifier, thumb: Thumb?, page: (Int) -> Unit) {
    val onPaged = LocalScrollbarPaging.current
    val current by rememberUpdatedState { direction: Int -> onPaged(); page(direction) }
    val pager = remember { VolumePaging.Pager { current(it) } }
    DisposableEffect(pager) {
        VolumePaging.add(pager)
        onDispose { VolumePaging.remove(pager) }
    }
    val visible = thumb != null
    // On screen: laid out with some of it inside the window (a closed drawer's list is clipped to nothing).
    val onScreen = remember { booleanArrayOf(false) }
    SideEffect { VolumePaging.shown(pager, visible && onScreen[0]) }
    Box(
        modifier.onGloballyPositioned {
            val bounds = it.boundsInWindow()
            onScreen[0] = bounds.width > 0f && bounds.height > 0f
            VolumePaging.shown(pager, visible && onScreen[0])
        },
    ) {
        if (thumb == null) return@Box
        Column(
            Modifier.align(Alignment.TopEnd).fillMaxHeight().width(ARROW_TARGET).padding(vertical = 2.dp).clearAndSetSemantics {},
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Arrow(up = true, enabled = thumb.canUp) { current(-1) }
            BoxWithConstraints(Modifier.weight(1f).width(TRACK).padding(vertical = 4.dp)) {
                val shape = RoundedCornerShape(TRACK / 2)
                Box(Modifier.matchParentSize().background(Color.White, shape).border(1.dp, Color.Black, shape))
                Box(
                    Modifier
                        .offset(y = maxHeight * thumb.start)
                        .fillMaxWidth()
                        .height(maxHeight * thumb.length)
                        .background(Color.Black, shape),
                )
            }
            Arrow(up = false, enabled = thumb.canDown) { current(1) }
        }
    }
}

@Composable
private fun Arrow(up: Boolean, enabled: Boolean, onClick: () -> Unit) {
    val ink = if (enabled) Color.Black else Color.Black.copy(alpha = 0.3f)
    Box(
        Modifier.size(ARROW_TARGET).clickable(remember { MutableInteractionSource() }, indication = null, enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.size(14.dp, 10.dp).background(Color.White)) {
            val path = Path().apply {
                if (up) {
                    moveTo(size.width / 2, 0f); lineTo(size.width, size.height); lineTo(0f, size.height)
                } else {
                    moveTo(0f, 0f); lineTo(size.width, 0f); lineTo(size.width / 2, size.height)
                }
                close()
            }
            drawPath(path, ink)
        }
    }
}

private val ARROW_TARGET = 32.dp
private val TRACK = 8.dp
