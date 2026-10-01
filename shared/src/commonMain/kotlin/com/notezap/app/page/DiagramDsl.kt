package com.notezap.app.page

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/**
 * Only `curve` is modeled with real shape (it's the one design-reference/Note.dc.html
 * actually demonstrates). `flow`/`axes`/`table` render as a labeled placeholder box
 * until something (M9's AI) actually emits them — see docs/BRIEF.md §5's note DSL.
 */
@Serializable
data class CurveDiagram(
    val kind: String = "curve",
    /** Points in local diagram-unit space (0..100 on both axes), smoothed into a curve. */
    val points: List<List<Float>> = emptyList(),
    val markers: List<List<Float>> = emptyList(),
    val labels: List<DiagramLabel> = emptyList(),
)

@Serializable
data class DiagramLabel(val x: Float, val y: Float, val text: String, val color: String? = null)

fun parseCurveDiagram(json: String): CurveDiagram? =
    try {
        Json.decodeFromString<CurveDiagram>(json).takeIf { it.kind == "curve" }
    } catch (e: Exception) {
        null
    }

fun diagramKind(json: String): String =
    try {
        Json.parseToJsonElement(json).jsonObject["kind"]?.jsonPrimitive?.content ?: "diagram"
    } catch (e: Exception) {
        "diagram"
    }
