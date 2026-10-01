package com.notezap.app.page

import com.notezap.app.data.Element
import kotlin.math.ceil

data class LayoutRect(val x: Float, val y: Float, val w: Float, val h: Float) {
    fun overlaps(other: LayoutRect): Boolean =
        x < other.x + other.w && x + w > other.x && y < other.y + other.h && y + h > other.y
}

/**
 * Estimated height for wrapping text, shared by [LayoutEngine.sizeFor] and the renderer's
 * own height guess (`PageCanvas.renderHeight`) so a long wrapped bullet/caption reserves
 * the same vertical space in both places — otherwise the canvas under-estimates how tall
 * the page background and ruled lines need to be. Character-count estimate, not real font
 * metrics; acceptable until M6 needs pixel-exact reflow.
 */
fun estimatedTextHeight(text: String?): Float {
    val charsPerLine = (PageGeometry.CONTENT_WIDTH / 11f).toInt().coerceAtLeast(10)
    val textLength = (text?.length ?: 0).coerceAtLeast(1)
    val lineCount = ceil(textLength / charsPerLine.toFloat()).toInt().coerceAtLeast(1)
    return lineCount * 36f
}

/**
 * Turns an element list (no valid x/y/w yet — the AI never emits coordinates, §8.2)
 * into positioned elements: top-to-bottom flow, baselines snapped to the 32-unit
 * ruled-line grid, small deterministic rotation so the page reads as handwritten
 * without jumping between re-layouts (§8.3). Pure and platform-independent on
 * purpose — no Compose/text-measurement dependency — so it's unit-testable without
 * a rendering environment; see [[project-paparazzi-kmp-broken]] for why that matters
 * here.
 */
object LayoutEngine {
    fun layout(elements: List<Element>): List<Element> {
        var cursorY = PageGeometry.MARGIN
        val placed = mutableListOf<LayoutRect>()
        val result = mutableListOf<Element>()

        for (element in elements) {
            val (w, h) = sizeFor(element)
            val x =
                if (element.type == "sticky") {
                    PageGeometry.PAGE_WIDTH - PageGeometry.MARGIN - w
                } else {
                    PageGeometry.MARGIN
                }
            var y = PageGeometry.snapToLine(cursorY)
            var rect = LayoutRect(x, y, w, h)
            while (placed.any { it.overlaps(rect) }) {
                y += PageGeometry.LINE_PITCH
                rect = rect.copy(y = y)
            }
            placed += rect

            result += element.copy(x = x, y = y, w = w, rotation = rotationFor(element))

            if (element.type != "sticky") {
                cursorY = y + h
            }
        }
        return result
    }

    private fun sizeFor(element: Element): Pair<Float, Float> =
        when (element.type) {
            "heading" -> PageGeometry.CONTENT_WIDTH to 64f
            "formula" -> PageGeometry.CONTENT_WIDTH to 64f
            "checkbox" -> PageGeometry.CONTENT_WIDTH to 40f
            "sticky" -> 220f to 140f
            "diagram" -> PageGeometry.CONTENT_WIDTH to 280f
            "image" -> PageGeometry.CONTENT_WIDTH to 240f
            else -> PageGeometry.CONTENT_WIDTH to estimatedTextHeight(element.text)
        }

    private fun rotationFor(element: Element): Float =
        when (element.type) {
            "sticky" -> seededSigned("${element.id}:rot") * 6f
            "diagram", "checkbox", "image" -> 0f
            else -> seededSigned("${element.id}:rot") * 1.5f
        }
}
