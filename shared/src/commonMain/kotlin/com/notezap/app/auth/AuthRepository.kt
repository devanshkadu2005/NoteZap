package com.notezap.app.auth

import kotlinx.coroutines.flow.Flow

/**
 * Firebase Auth behind an interface per docs/BRIEF.md section 3 ("Backend: ...
 * behind interfaces"), so the rest of the app never touches GitLive's API
 * directly. Calls throw on failure — callers catch and show `e.message`.
 */
interface AuthRepository {
    val currentUser: Flow<AuthUser?>

    suspend fun signIn(
        email: String,
        password: String,
    )

    suspend fun signUp(
        email: String,
        password: String,
        displayName: String? = null,
    )

    suspend fun signInWithGoogleIdToken(idToken: String)

    suspend fun signOut()

    suspend fun sendPasswordReset(email: String)

    suspend fun sendEmailVerification()

    /** Fails if the last log in was too long ago; the user then has to log in again first. */
    suspend fun deleteUser()
}

/** Android's Credential Manager (or iOS's native flow, once that resumes) gets the ID token; this signs it in to Firebase. */
interface GoogleSignInProvider {
    suspend fun signIn(): String
}
