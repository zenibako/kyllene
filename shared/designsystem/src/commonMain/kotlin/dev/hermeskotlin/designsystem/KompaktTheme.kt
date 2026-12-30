package dev.hermeskotlin.designsystem

import androidx.compose.animation.core.snap
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.composeunstyled.theme.ColorScheme
import com.composeunstyled.theme.buildThemeV2

/**
 * The Mudita Kompakt's E Ink look (MMD), as its stock apps draw it: black on white with no grey and no colour,
 * Lato with Black (900) titles and labels over Medium (500) content, 12 dp button corners, no motion. Used in
 * place of [HermesTheme] on a Kompakt ([isEInkDevice]); every role keeps its meaning, only the values change, so
 * screens need no edits. Hierarchy that the other themes show with grey steps shows here by weight and outline.
 */
val Kompakt = ColorScheme("kompakt")

private val Ink = Color.Black
private val Paper = Color.White

// No colour in the styles, as in HermesTheme: text takes its surface's content colour, so a label on a filled
// black button comes out white instead of black on black.
private val kompaktText = TextStyle(fontFamily = Lato, textDirection = TextDirection.Content)

private fun kompaktStyle(size: Int, line: Int, weight: FontWeight) =
    kompaktText.copy(fontSize = size.sp, lineHeight = line.sp, fontWeight = weight)

/** Every color role in black or white; "soft" tints and grey steps become plain white, strokes black. */
internal fun kompaktColors() = mapOf(
    background to Paper,
    surface to Paper,
    surface2 to Paper,
    surface3 to Paper,
    well to Paper,
    thumb to Ink,
    surfaceElevated to Paper,
    input to Paper,
    sidebar to Paper,
    // Your own messages: white with the 2 dp black outline the stock Messages app draws.
    userBubble to Paper,
    userBubbleStroke to Ink,
    onUserBubble to Ink,
    text to Ink,
    textSecondary to Ink,
    textTertiary to Ink,
    textMuted to Ink,
    accent to Ink,
    onAccent to Paper,
    accentText to Ink,
    accentSoft to Paper,
    inverse to Ink,
    onInverse to Paper,
    stroke to Ink,
    strokeStrong to Ink,
    danger to Ink,
    success to Ink,
    warning to Ink,
    dangerSoft to Paper,
    successSoft to Paper,
    warningSoft to Paper,
)

/** The Kompakt theme. Its one color scheme is [Kompakt]; light and dark settings don't apply on E Ink. */
val KompaktTheme = buildThemeV2 {
    name = "KompaktTheme"
    // No transitions: every change on E Ink is one redraw.
    colorSchemeTransitionSpec = snap()

    properties[radii] = mapOf(
        radiusXSmall to 4.dp,
        radiusSmall to 8.dp,
        radiusMedium to 12.dp,
        radiusLarge to 12.dp,
        radiusXLarge to 12.dp,
        radiusFull to 999.dp,
    )

    // The stock scale: 25 sp Black bar titles, 23 sp Black row titles, 21 sp Medium rows and labels in Black,
    // 18 sp Medium messages and metadata (kompakt-eink-ui).
    properties[typography] = mapOf(
        display to kompaktStyle(36, 40, FontWeight.Black),
        title to kompaktStyle(25, 28, FontWeight.Black),
        heading to kompaktStyle(23, 25, FontWeight.Black),
        body to kompaktStyle(18, 22, FontWeight.Medium),
        bodySmall to kompaktStyle(18, 22, FontWeight.Medium),
        label to kompaktStyle(18, 22, FontWeight.Black),
        caption to kompaktStyle(15, 18, FontWeight.Medium),
        code to TextStyle(fontFamily = GeistMono, fontSize = 15.sp, lineHeight = 20.sp, textDirection = TextDirection.Ltr),
        eyebrow to kompaktStyle(18, 22, FontWeight.Black),
        wordmark to kompaktStyle(56, 52, FontWeight.Black),
    )

    colorScheme(Kompakt) {
        properties[colors] = kompaktColors()
        defaultContentColor = Ink
        // No pressed or hover tint (a tint is a grey flash on the panel); the focus ring stays black.
        defaultIndication = rememberHoverIndication(Color.Transparent, Ink)
        defaultTextSelectionColors = TextSelectionColors(Ink, Ink.copy(alpha = 0.3f))
    }

    defaultTextStyle = kompaktStyle(18, 22, FontWeight.Medium)
}

/** Whether this is an E Ink phone that should get [KompaktTheme] (a Mudita Kompakt). */
expect val isEInkDevice: Boolean

/**
 * The theme to draw in: [KompaktTheme] on a Kompakt, else [hermesTheme] in [accent] and the [fontFamily] picked in
 * Settings. The Kompakt look is always Lato.
 */
@Composable
fun appTheme(accent: AccentPalette, fontFamily: String?) = if (isEInkDevice) KompaktTheme else hermesTheme(accent, fontFamily)

/** The color scheme for [appTheme]: [Kompakt] on a Kompakt, else [scheme] (light, dark or pure black). */
fun appScheme(scheme: ColorScheme): ColorScheme = if (isEInkDevice) Kompakt else scheme
