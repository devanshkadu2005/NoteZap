package com.notezap.app.auth

import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.auth.FirebaseUser
import dev.gitlive.firebase.auth.GoogleAuthProvider
import dev.gitlive.firebase.auth.auth
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FirebaseAuthRepository : AuthRepository {
    private val auth get() = Firebase.auth

    override val currentUser: Flow<AuthUser?> = auth.authStateChanged.map { it?.toAuthUser() }

    override suspend fun signIn(
        email: String,
        password: String,
    ) {
        auth.signInWithEmailAndPassword(email, password)
    }

    override suspend fun signUp(
        email: String,
        password: String,
        displayName: String?,
    ) {
        auth.createUserWithEmailAndPassword(email, password)
        if (!displayName.isNullOrBlank()) {
            auth.currentUser?.updateProfile(displayName = displayName)
        }
        auth.currentUser?.sendEmailVerification()
    }

    override suspend fun signInWithGoogleIdToken(idToken: String) {
        auth.signInWithCredential(GoogleAuthProvider.credential(idToken, null))
    }

    override suspend fun signOut() {
        auth.signOut()
    }

    override suspend fun sendPasswordReset(email: String) {
        auth.sendPasswordResetEmail(email)
    }

    override suspend fun sendEmailVerification() {
        auth.currentUser?.sendEmailVerification()
    }

    override suspend fun deleteUser() {
        checkNotNull(auth.currentUser) { "You are not logged in" }.delete()
    }
}

private fun FirebaseUser.toAuthUser() =
    AuthUser(uid = uid, email = email, displayName = displayName, isEmailVerified = isEmailVerified)
