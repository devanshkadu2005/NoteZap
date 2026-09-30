package com.notezap.app.data

import kotlinx.coroutines.flow.Flow
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

interface SubjectRepository {
    fun observeSubjects(ownerId: String): Flow<List<SubjectEntity>>

    suspend fun createSubject(
        ownerId: String,
        name: String,
        colorToken: String,
        icon: String,
    ): SubjectEntity

    suspend fun deleteSubject(id: String)
}

class RoomSubjectRepository(private val dao: SubjectDao) : SubjectRepository {
    override fun observeSubjects(ownerId: String): Flow<List<SubjectEntity>> = dao.observeForOwner(ownerId)

    @OptIn(ExperimentalUuidApi::class)
    override suspend fun createSubject(
        ownerId: String,
        name: String,
        colorToken: String,
        icon: String,
    ): SubjectEntity {
        val now = currentTimeMillis()
        val subject =
            SubjectEntity(
                id = Uuid.random().toString(),
                ownerId = ownerId,
                name = name,
                colorToken = colorToken,
                icon = icon,
                order = now,
                updatedAt = now,
            )
        dao.upsert(subject)
        return subject
    }

    override suspend fun deleteSubject(id: String) {
        dao.softDelete(id, currentTimeMillis())
    }
}
