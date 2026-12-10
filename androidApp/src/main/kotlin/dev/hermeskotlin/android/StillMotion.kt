package dev.hermeskotlin.android

import androidx.compose.runtime.CompositionContext
import androidx.compose.runtime.Recomposer
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.platform.AndroidUiDispatcher
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import dev.hermeskotlin.designsystem.isEInkDevice
import kotlinx.coroutines.launch

/**
 * On a Kompakt, a recomposer whose animations take no time (MotionDurationScale 0, as with the system's
 * "animations off"): sheets, screens, fades and scrolls land in one redraw instead of a slide the E Ink panel
 * smears across many. Null elsewhere, which keeps the window's own. For every Compose window the app shows: the
 * activity, and the assistant panel over other apps.
 */
internal fun LifecycleOwner.stillRecomposer(): CompositionContext? {
    if (!isEInkDevice) return null
    val context = AndroidUiDispatcher.CurrentThread + StillMotion
    val recomposer = Recomposer(context)
    lifecycleScope.launch(context) {
        try {
            recomposer.runRecomposeAndApplyChanges()
        } finally {
            recomposer.cancel()
        }
    }
    return recomposer
}

/** Every animation done at once. */
private object StillMotion : MotionDurationScale {
    override val scaleFactor = 0f
}
