package com.notezap.app.data

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface SubjectDao {
    @Query("SELECT * FROM subjects WHERE ownerId = :ownerId AND deleted = 0 ORDER BY `order` ASC")
    fun observeForOwner(ownerId: String): Flow<List<SubjectEntity>>

    @Query("SELECT * FROM subjects WHERE id = :id")
    suspend fun getById(id: String): SubjectEntity?

    @Query("DELETE FROM subjects WHERE ownerId = :ownerId")
    suspend fun deleteForOwner(ownerId: String)

    @Upsert
    suspend fun upsert(subject: SubjectEntity)

    @Query("UPDATE subjects SET deleted = 1, updatedAt = :updatedAt WHERE id = :id")
    suspend fun softDelete(
        id: String,
        updatedAt: Long,
    )
}
