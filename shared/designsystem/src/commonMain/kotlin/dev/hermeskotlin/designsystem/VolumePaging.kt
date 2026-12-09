package dev.hermeskotlin.designsystem

/**
 * Volume up and down page the scrollable view on screen, as on a Kompakt, whose lists page rather than fling.
 * Each scrollbar registers a [Pager] while shown; the one that came into view last gets the keys, so an opened
 * drawer or sheet pages before the chat under it. With none in view the keys change the volume as usual.
 */
object VolumePaging {
    class Pager(val page: (direction: Int) -> Unit) {
        internal var shownSince = 0L
    }

    private val pagers = mutableListOf<Pager>()
    private var clock = 0L

    fun add(pager: Pager) {
        pagers += pager
    }

    fun remove(pager: Pager) {
        pagers.remove(pager)
    }

    /** Whether [pager] is on screen now; one coming into view goes to the front. */
    fun shown(pager: Pager, visible: Boolean) {
        pager.shownSince = when {
            !visible -> 0L
            pager.shownSince == 0L -> ++clock
            else -> pager.shownSince
        }
    }

    fun hasPager(): Boolean = pagers.any { it.shownSince > 0L }

    /** Pages the front view by [direction] (-1 up, 1 down); false when nothing is in view, so the volume changes. */
    fun page(direction: Int): Boolean {
        val front = pagers.filter { it.shownSince > 0L }.maxByOrNull { it.shownSince } ?: return false
        front.page(direction)
        return true
    }
}
