package dev.hermeskotlin.designsystem.components

import androidx.compose.animation.core.LinearEasing
import dev.hermeskotlin.designsystem.isEInkDevice
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.composeunstyled.theme.Theme
import dev.hermeskotlin.designsystem.accent
import dev.hermeskotlin.designsystem.LocalDesignWords
import dev.hermeskotlin.designsystem.colors

/** The one loader. */
@Composable
fun Spinner(
    modifier: Modifier = Modifier.size(20.dp),
    color: Color = Theme[colors][accent],
) {
    // E Ink steps instead of turning: see [SteppedSpinner].
    if (isEInkDevice) return SteppedSpinner(modifier, color)
    val transition = rememberInfiniteTransition(label = "spinner")
    val rotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Restart),
        label = "rotation",
    )
    val loading = LocalDesignWords.current.loading
    Canvas(modifier.semantics { contentDescription = loading }) {
        val strokeWidth = size.minDimension * 0.12f
        drawArc(
            color = color.copy(alpha = 0.2f),
            startAngle = 0f,
            sweepAngle = 360f,
            useCenter = false,
            style = Stroke(strokeWidth),
        )
        drawArc(
            color = color,
            startAngle = rotation,
            sweepAngle = 90f,
            useCenter = false,
            style = Stroke(strokeWidth, cap = StrokeCap.Round),
        )
    }
}

/**
 * A Kompakt's loader, as the Hermes Kompakt app drew it (Hermes's "pulse" spinner, ◜◠◝◞◡◟): a three-quarter ring
 * that turns 60° once a second, so it shows something is going on at one small partial refresh a second instead
 * of redrawing the panel every frame.
 */
@Composable
private fun SteppedSpinner(modifier: Modifier, color: Color) {
    val loading = LocalDesignWords.current.loading
    var step by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1_000)
            step = (step + 1) % 6
        }
    }
    Canvas(modifier.semantics { contentDescription = loading }) {
        val strokeWidth = size.minDimension * 0.12f
        drawArc(color = color, startAngle = step * 60f - 90f, sweepAngle = 270f, useCenter = false, style = Stroke(strokeWidth, cap = StrokeCap.Round))
    }
}
