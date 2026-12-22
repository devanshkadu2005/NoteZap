package com.notezap.app.data

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface PageDao {
    @Query("SELECT * FROM pages WHERE subjectId = :subjectId AND deleted = 0 ORDER BY updatedAt DESC")
    fun observeForSubject(subjectId: String): Flow<List<PageEntity>>

    @Query("SELECT * FROM pages WHERE ownerId = :ownerId AND deleted = 0")
    fun observeForOwner(ownerId: String): Flow<List<PageEntity>>

    @Query("SELECT * FROM pages WHERE id = :id")
    suspend fun getById(id: String): PageEntity?

    @Query("SELECT * FROM pages WHERE id = :id")
    fun observeById(id: String): Flow<PageEntity?>

    @Query("DELETE FROM pages WHERE ownerId = :ownerId")
    suspend fun deleteForOwner(ownerId: String)

    @Upsert
    suspend fun upsert(page: PageEntity)

    @Query("UPDATE pages SET deleted = 1, updatedAt = :updatedAt WHERE id = :id")
    suspend fun softDelete(
        id: String,
        updatedAt: Long,
    )

    @Query("UPDATE pages SET ruling = :ruling, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateRuling(
        id: String,
        ruling: Ruling,
        updatedAt: Long,
    )
}
