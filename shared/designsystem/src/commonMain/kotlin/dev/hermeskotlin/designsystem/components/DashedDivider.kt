package dev.hermeskotlin.designsystem.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.composeunstyled.theme.Theme
import dev.hermeskotlin.designsystem.colors
import dev.hermeskotlin.designsystem.text

/** The Kompakt's list divider: 1 dp dashed (2 on, 2 off) from [start] to the right edge. */
@Composable
fun DashedDivider(modifier: Modifier = Modifier, start: Dp = 16.dp) {
    val ink = Theme[colors][text]
    Canvas(modifier.fillMaxWidth().padding(start = start).height(1.dp)) {
        drawLine(
            ink,
            Offset(0f, size.height / 2),
            Offset(size.width, size.height / 2),
            strokeWidth = 1.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(2.dp.toPx(), 2.dp.toPx())),
        )
    }
}
