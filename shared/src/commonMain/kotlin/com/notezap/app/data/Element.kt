package com.notezap.app.data

import kotlinx.serialization.Serializable

/** Matches docs/BRIEF.md section 5. Nothing populates this until M5 (renderer) / M9 (AI). */
@Serializable
data class Element(
    val id: String,
    val type: String,
    val x: Float,
    val y: Float,
    val w: Float,
    val rotation: Float = 0f,
    val pen: String? = null,
    val marker: String? = null,
    val text: String? = null,
    val latex: String? = null,
    // ponytail: raw JSON, not the full curve/flow/axes/table DSL — nothing renders
    // diagrams until M5/M9, so the polymorphic shape isn't worth modeling yet.
    val diagram: String? = null,
    val src: SourceRef? = null,
    val added: Boolean = false,
    val flagged: Boolean = false,
    val updatedAt: Long,
    val updatedBy: String? = null,
)

@Serializable
data class SourceRef(
    val unit: String,
    val index: Int,
    val span: String? = null,
)

@Serializable
data class SourceMeta(
    val kind: String,
    val fileHash: String,
    val fileName: String,
    val pageOrSlideCount: Int,
)

@Serializable
data class Provenance(
    val provider: String,
    val model: String,
    val promptVersion: String,
    val generatedAt: Long,
)

enum class Ruling { LINED, BLANK }
