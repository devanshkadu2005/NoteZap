package com.notezap.app.data

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "subjects")
data class SubjectEntity(
    @PrimaryKey val id: String,
    val ownerId: String,
    val name: String,
    val colorToken: String,
    val icon: String,
    val order: Long,
    val updatedAt: Long,
    val deleted: Boolean = false,
)
