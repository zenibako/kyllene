package dev.hermeskotlin.designsystem.components

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * One set of measures for the drawer's lists on a Kompakt, so Chats, Bots and Hub read alike: each section's
 * small capitals stand [SectionGap] below what's above, in a [HeaderHeight] band, inset [Start] from the
 * drawer's edge, as are the rows' dashed lines; rows are at least [RowHeight]. Insets are from the drawer's
 * edge, so a list subtracts its own padding.
 */
object DrawerList {
    val Start: Dp = 16.dp
    val SectionGap: Dp = 16.dp
    val HeaderHeight: Dp = 40.dp
    val RowHeight: Dp = 56.dp

    /** Room between a row and the dashed lines around it, so a selected row's outline never touches one. */
    val RowGap: Dp = 4.dp
}
