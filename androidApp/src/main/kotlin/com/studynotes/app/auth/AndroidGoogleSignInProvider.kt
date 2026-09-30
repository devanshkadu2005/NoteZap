package com.studynotes.app.auth

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.studynotes.app.R

/**
 * Google Sign-In via Android's Credential Manager. The server client ID is
 * the OAuth web client Google Services generates into R.string from the
 * `oauth_client` (client_type 3) entry in google-services.json.
 */
class AndroidGoogleSignInProvider(private val context: Context) : GoogleSignInProvider {
    override suspend fun signIn(): String {
        val credentialManager = CredentialManager.create(context)
        val googleIdOption =
            GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(context.getString(R.string.default_web_client_id))
                .build()
        val request = GetCredentialRequest.Builder().addCredentialOption(googleIdOption).build()
        val result = credentialManager.getCredential(context = context, request = request)
        val credential = GoogleIdTokenCredential.createFrom(result.credential.data)
        return credential.idToken
    }
}
