package dev.hermeskotlin.designsystem

import androidx.compose.foundation.LocalOverscrollFactory
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.Velocity

/**
 * On a Kompakt, scrolling in [content] is still, as in the stock apps: a list moves with the finger and stops where
 * it is let go (no fling), and doesn't stretch at its ends. Elsewhere [content] is left as it is. Paging with the
 * volume keys or ▲/▼ is a single step and unaffected; animated scrolls already land at once (MotionDurationScale 0).
 */
@Composable
fun StillScrolling(content: @Composable () -> Unit) {
    if (!isEInkDevice) return content()
    CompositionLocalProvider(LocalOverscrollFactory provides null) {
        Box(Modifier.fillMaxSize().nestedScroll(NoFling), propagateMinConstraints = true) { content() }
    }
}

/**
 * The same no-fling rule for content in a window of its own (a sheet), which a nested scroll at the app's root
 * doesn't reach.
 */
fun Modifier.noFling(): Modifier = if (isEInkDevice) nestedScroll(NoFling) else this

/** Takes a fling's whole velocity before the list under it can use it, so nothing coasts on. */
private object NoFling : NestedScrollConnection {
    override suspend fun onPreFling(available: Velocity): Velocity = available
}
