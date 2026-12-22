package com.notezap.app.page

import com.notezap.app.data.Element
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * Same content as design-reference/Note.dc.html's demo note, as unlaid-out
 * elements (x/y/w all 0 — [LayoutEngine] fills those in) — this is the
 * "hard-coded page JSON" M5 renders, since nothing creates real content
 * until M9's AI pipeline. An empty page offers it as a labelled sample.
 */
object DemoPageContent {
    fun elements(): List<Element> {
        fun el(
            id: String,
            type: String,
            text: String? = null,
            pen: String? = null,
            marker: String? = null,
            latex: String? = null,
            diagram: String? = null,
        ) = Element(
            id = id,
            type = type,
            x = 0f,
            y = 0f,
            w = 0f,
            text = text,
            pen = pen,
            marker = marker,
            latex = latex,
            diagram = diagram,
            updatedAt = 0L,
        )

        val curve =
            CurveDiagram(
                points = listOf(listOf(3f, 85f), listOf(50f, 27f), listOf(97f, 85f)),
                markers = listOf(listOf(15f, 55f), listOf(30f, 28f), listOf(43f, 17f)),
                labels =
                    listOf(
                        DiagramLabel(50f, 10f, "loss vs weight"),
                        DiagramLabel(18f, 32f, "start"),
                        DiagramLabel(50f, 95f, "min!", color = "green"),
                    ),
            )
        val diagramJson = Json.encodeToString(curve)

        return listOf(
            el("demo-heading", "heading", text = "Gradient Descent", pen = "blue"),
            el("demo-formula", "formula", latex = "w = w − lr × grad(L)", marker = "yellow"),
            el("demo-diagram", "diagram", diagram = diagramJson),
            el("demo-caption", "text", text = "step = lr × slope", pen = "green"),
            el("demo-bullet-1", "bullet", text = "lr too big: it overshoots", pen = "red"),
            el("demo-bullet-2", "bullet", text = "lr too small: slow, gets stuck", pen = "charcoal"),
            el("demo-bullet-3", "bullet", text = "batch 32 to 256 is the sweet spot", marker = "sage"),
            el("demo-margin", "text", text = "exam: derive it for MSE", pen = "red"),
            el("demo-sticky", "sticky", text = "Ask: why does Adam converge faster?"),
        )
    }
}
