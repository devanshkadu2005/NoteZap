package com.notezap.app.page

/** Page coordinates are in these fixed logical units (docs/BRIEF.md §5) — same on phone and tablet. */
object PageGeometry {
    const val PAGE_WIDTH = 1000f
    const val LINE_PITCH = 32f
    const val MARGIN = 28f
    const val CONTENT_WIDTH = PAGE_WIDTH - 2 * MARGIN

    /** Rounds up to the next ruled line so text baselines snap to the grid (§8.3). */
    fun snapToLine(y: Float): Float {
        val lines = kotlin.math.ceil(y / LINE_PITCH)
        return lines * LINE_PITCH
    }
}
