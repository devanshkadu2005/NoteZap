package com.notezap.app.page

import com.notezap.app.data.Element
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class LayoutEngineTest {
    private fun textElement(
        id: String,
        type: String = "text",
        text: String = "hello",
    ) = Element(id = id, type = type, x = 0f, y = 0f, w = 0f, text = text, updatedAt = 0L)

    @Test
    fun layoutIsDeterministicAcrossRuns() {
        val elements = DemoPageContent.elements()
        val first = LayoutEngine.layout(elements)
        val second = LayoutEngine.layout(elements)
        assertEquals(first, second, "same input must produce identical positions every time (§8.3)")
    }

    @Test
    fun secondStickyIsPushedClearOfTheFirst() {
        // Two stickies both float to the same right-margin x; the collision-avoidance
        // loop must push the second one down rather than let them land on top of each other.
        val laidOut =
            LayoutEngine.layout(
                listOf(
                    textElement("sticky-1", type = "sticky", text = "one"),
                    textElement("sticky-2", type = "sticky", text = "two"),
                ),
            )
        val (first, second) = laidOut
        assertEquals(first.x, second.x, "both stickies float to the same margin")
        assertTrue(second.y > first.y, "second sticky must be pushed below the first, not overlapping it")
    }

    @Test
    fun flowElementsAreOrderedTopToBottom() {
        val laidOut = LayoutEngine.layout(listOf(textElement("a"), textElement("b"), textElement("c")))
        assertTrue(laidOut[0].y < laidOut[1].y)
        assertTrue(laidOut[1].y < laidOut[2].y)
    }

    @Test
    fun baselinesSnapToTheLineGrid() {
        val laidOut = LayoutEngine.layout(listOf(textElement("a"), textElement("b")))
        laidOut.forEach { element ->
            val remainder = element.y % PageGeometry.LINE_PITCH
            assertTrue(
                remainder < 0.001f || remainder > PageGeometry.LINE_PITCH - 0.001f,
                "y=${element.y} is not on the ${PageGeometry.LINE_PITCH}-unit grid",
            )
        }
    }

    @Test
    fun stickyNotesFloatToTheRightMargin() {
        val laidOut = LayoutEngine.layout(listOf(textElement("sticky-1", type = "sticky", text = "note")))
        val sticky = laidOut.first()
        assertEquals(PageGeometry.PAGE_WIDTH - PageGeometry.MARGIN - sticky.w, sticky.x)
    }

    @Test
    fun rotationStaysWithinExpectedRangePerType() {
        val laidOut = LayoutEngine.layout(DemoPageContent.elements())
        laidOut.forEach { element ->
            when (element.type) {
                "diagram", "checkbox", "image" -> assertEquals(0f, element.rotation)
                "sticky" -> assertTrue(element.rotation in -6f..6f)
                else -> assertTrue(element.rotation in -1.5f..1.5f)
            }
        }
    }
}
