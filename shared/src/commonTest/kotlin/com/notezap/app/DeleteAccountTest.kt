package com.notezap.app

import com.notezap.app.auth.AuthRepository
import com.notezap.app.auth.AuthUser
import com.notezap.app.auth.authCatching
import com.notezap.app.auth.deleteAccount
import com.notezap.app.data.PageDao
import com.notezap.app.data.PageEntity
import com.notezap.app.data.RoomPageRepository
import com.notezap.app.data.RoomSubjectRepository
import com.notezap.app.data.Ruling
import com.notezap.app.data.SubjectDao
import com.notezap.app.data.SubjectEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DeleteAccountTest {
    private val deleted = mutableListOf<String>()

    private suspend fun delete(auth: AuthRepository) =
        deleteAccount(
            userId = "u1",
            auth = auth,
            pages = RoomPageRepository(FakePageDao(deleted)),
            subjects = RoomSubjectRepository(FakeSubjectDao(deleted)),
        )

    @Test
    fun deletesTheAccountThenTheNotes() =
        runBlocking {
            delete(FakeAuth { deleted += "account" })
            assertEquals(listOf("account", "pages of u1", "subjects of u1"), deleted)
        }

    @Test
    fun keepsTheNotesWhenFirebaseRefuses() =
        runBlocking {
            val result = authCatching { delete(FakeAuth { error("log in again") }) }
            assertTrue(result.isFailure)
            assertEquals(emptyList(), deleted)
        }
}

private class FakeAuth(private val onDelete: () -> Unit) : AuthRepository {
    override val currentUser: Flow<AuthUser?> = emptyFlow()

    override suspend fun signIn(
        email: String,
        password: String,
    ) = Unit

    override suspend fun signUp(
        email: String,
        password: String,
        displayName: String?,
    ) = Unit

    override suspend fun signInWithGoogleIdToken(idToken: String) = Unit

    override suspend fun signOut() = Unit

    override suspend fun sendPasswordReset(email: String) = Unit

    override suspend fun sendEmailVerification() = Unit

    override suspend fun deleteUser() = onDelete()
}

private class FakePageDao(private val log: MutableList<String>) : PageDao {
    override fun observeForSubject(subjectId: String): Flow<List<PageEntity>> = emptyFlow()

    override fun observeForOwner(ownerId: String): Flow<List<PageEntity>> = emptyFlow()

    override suspend fun getById(id: String): PageEntity? = null

    override fun observeById(id: String): Flow<PageEntity?> = emptyFlow()

    override suspend fun deleteForOwner(ownerId: String) {
        log += "pages of $ownerId"
    }

    override suspend fun upsert(page: PageEntity) = Unit

    override suspend fun softDelete(
        id: String,
        updatedAt: Long,
    ) = Unit

    override suspend fun updateRuling(
        id: String,
        ruling: Ruling,
        updatedAt: Long,
    ) = Unit
}

private class FakeSubjectDao(private val log: MutableList<String>) : SubjectDao {
    override fun observeForOwner(ownerId: String): Flow<List<SubjectEntity>> = emptyFlow()

    override suspend fun getById(id: String): SubjectEntity? = null

    override suspend fun deleteForOwner(ownerId: String) {
        log += "subjects of $ownerId"
    }

    override suspend fun upsert(subject: SubjectEntity) = Unit

    override suspend fun softDelete(
        id: String,
        updatedAt: Long,
    ) = Unit
}
