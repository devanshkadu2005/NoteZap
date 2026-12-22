package com.notezap.app.auth

import com.notezap.app.data.PageRepository
import com.notezap.app.data.SubjectRepository
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext

/**
 * Deletes the sign-in account, then the notes on this phone. The account goes first: Firebase can
 * refuse (old log in, no network), and then the notes must still be there. Not cancellable, because
 * losing the user closes the settings screen that started this.
 */
suspend fun deleteAccount(
    userId: String,
    auth: AuthRepository,
    pages: PageRepository,
    subjects: SubjectRepository,
) = withContext(NonCancellable) {
    auth.deleteUser()
    pages.deleteAllForOwner(userId)
    subjects.deleteAllForOwner(userId)
}
