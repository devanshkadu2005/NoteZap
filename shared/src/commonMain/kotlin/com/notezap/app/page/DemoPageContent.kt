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

        // A bowl-shaped loss curve. y grows downwards, so the minimum is the largest y.
        val valley =
            (0..16).map { i ->
                val x = i / 16f
                listOf(4f + 92f * x, 14f + 280f * x * (1f - x))
            }
        val curve =
            CurveDiagram(
                points = valley,
                // Steps from "start" towards the bottom, each point on the curve.
                markers = listOf(valley[2], valley[4], valley[6]),
                labels =
                    listOf(
                        DiagramLabel(50f, 6f, "loss vs weight"),
                        DiagramLabel(24f, 28f, "start"),
                        DiagramLabel(50f, 87f, "min!", color = "green"),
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
