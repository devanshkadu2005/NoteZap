package com.notezap.app.data

import kotlinx.coroutines.flow.Flow
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

interface PageRepository {
    fun observePages(subjectId: String): Flow<List<PageEntity>>

    fun observePagesForOwner(ownerId: String): Flow<List<PageEntity>>

    fun observePage(id: String): Flow<PageEntity?>

    suspend fun createPage(
        ownerId: String,
        subjectId: String,
        title: String,
        ruling: Ruling,
    ): PageEntity

    suspend fun deletePage(id: String)

    /** Really removes the rows, unlike [deletePage], which only hides one. */
    suspend fun deleteAllForOwner(ownerId: String)

    suspend fun setRuling(
        id: String,
        ruling: Ruling,
    )
}

class RoomPageRepository(private val dao: PageDao) : PageRepository {
    override fun observePages(subjectId: String): Flow<List<PageEntity>> = dao.observeForSubject(subjectId)

    override fun observePagesForOwner(ownerId: String): Flow<List<PageEntity>> = dao.observeForOwner(ownerId)

    override fun observePage(id: String): Flow<PageEntity?> = dao.observeById(id)

    @OptIn(ExperimentalUuidApi::class)
    override suspend fun createPage(
        ownerId: String,
        subjectId: String,
        title: String,
        ruling: Ruling,
    ): PageEntity {
        val now = currentTimeMillis()
        val page =
            PageEntity(
                id = Uuid.random().toString(),
                ownerId = ownerId,
                subjectId = subjectId,
                title = title,
                ruling = ruling,
                updatedAt = now,
            )
        dao.upsert(page)
        return page
    }

    override suspend fun deletePage(id: String) {
        dao.softDelete(id, currentTimeMillis())
    }

    override suspend fun deleteAllForOwner(ownerId: String) {
        dao.deleteForOwner(ownerId)
    }

    override suspend fun setRuling(
        id: String,
        ruling: Ruling,
    ) {
        dao.updateRuling(id, ruling, currentTimeMillis())
    }
}
