package dev.hermeskotlin.designsystem

import androidx.compose.ui.text.font.FontFamily

/** Geist at 400, 500 and 600: the only weights the design uses. */
internal expect val Geist: FontFamily

/** Geist Mono at 400 and 500, for commands, paths, durations and token counts. */
internal expect val GeistMono: FontFamily

/**
 * Lato at 400, 500 (Lato SemiBold, as the Mudita Kompakt's stock apps draw their "Medium"), 700 and 900, for the
 * Kompakt E Ink look (KompaktTheme.kt). License: LATO-OFL.txt.
 */
internal expect val Lato: FontFamily
