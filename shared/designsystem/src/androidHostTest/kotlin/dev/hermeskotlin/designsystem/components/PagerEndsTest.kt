package dev.hermeskotlin.designsystem.components

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class PagerEndsTest {
    @Test
    fun aListThatCannotScrollShowsNoPager() {
        assertNull(pagerEnds(reverse = false, canScrollForward = false, canScrollBackward = false))
        assertNull(pagerEnds(reverse = true, canScrollForward = false, canScrollBackward = false))
    }

    @Test
    fun aListThatCanStillScrollThroughItsPaddingKeepsDown() {
        // Every item is in view, but the bottom padding is still below: the list can scroll forward.
        assertEquals(false to true, pagerEnds(reverse = false, canScrollForward = true, canScrollBackward = false))
    }

    @Test
    fun aReversedListPagesUpWhenItScrollsForward() {
        // A chat, newest at the bottom: forward is toward older messages, up the screen.
        assertEquals(true to false, pagerEnds(reverse = true, canScrollForward = true, canScrollBackward = false))
        assertEquals(true to true, pagerEnds(reverse = true, canScrollForward = true, canScrollBackward = true))
    }
}

class PageDistanceTest {
    @Test
    fun aPageCoversOnlyTheReadablePart() {
        // 500 px of list with 150 px under the floating message box: a page moves 85% of the 350 px left.
        assertEquals(297.5f, pageDistance(viewport = 500, before = 0, after = 150))
        assertEquals(425f, pageDistance(viewport = 500, before = 0, after = 0))
    }

    @Test
    fun aMostlyCoveredListStillMoves() {
        assertEquals(125f * 0.85f, pageDistance(viewport = 500, before = 0, after = 480))
    }
}
