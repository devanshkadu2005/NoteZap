package com.notezap.app.data

import androidx.room3.Entity
import androidx.room3.PrimaryKey
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * Room's `@TypeConverters` mechanism fails KSP resolution in this Room3 3.0.3 +
 * KSP 2.3.12 + Kotlin 2.4.20 + AGP 9 combination (reproduced with a minimal
 * converter, independent of what it converts — a tooling bug, not specific to
 * these types). Complex fields are stored as raw JSON strings instead, encoded
 * and decoded explicitly at the repository boundary. `Ruling` stays a real enum
 * column since Room3's built-in enum conversion works without `@TypeConverters`.
 */
@Entity(tableName = "pages")
data class PageEntity(
    @PrimaryKey val id: String,
    val ownerId: String,
    val subjectId: String,
    val title: String,
    val ruling: Ruling,
    val elementsJson: String = "[]",
    val schemaVersion: Int = 1,
    val sourceJson: String? = null,
    val provenanceJson: String? = null,
    val updatedAt: Long,
    val deleted: Boolean = false,
)

fun List<Element>.toJson(): String = Json.encodeToString(this)

fun String.toElements(): List<Element> = Json.decodeFromString(this)

fun SourceMeta.toJson(): String = Json.encodeToString(this)

fun String.toSourceMeta(): SourceMeta = Json.decodeFromString(this)

fun Provenance.toJson(): String = Json.encodeToString(this)

fun String.toProvenance(): Provenance = Json.decodeFromString(this)
