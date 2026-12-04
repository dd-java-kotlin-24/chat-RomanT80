package edu.cnm.deepdive.chat.client.service.auth

import android.app.Activity
import android.content.Context
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import dagger.hilt.android.qualifiers.ApplicationContext
import edu.cnm.deepdive.chat.client.R
import edu.cnm.deepdive.chat.client.model.auth.AuthCredential
import jakarta.inject.Inject
import jakarta.inject.Singleton
import kotlinx.coroutines.CancellationException

@Singleton
class GoggleAuthRepository @Inject constructor(
    @ApplicationContext context: Context,
    private val tokenParser: TokenParser,
) : AuthRepository {

    private val credentialManager = CredentialManager.create(context)
    private val clientID = context.getString(R.string.client_id)

    override suspend fun signInQuickly(activity: Activity): AuthCredential =
        attemptSignIn(activity, true, true)

    override suspend fun signIn(activity: Activity): AuthCredential =
        attemptSignIn(activity, false, false)

    override suspend fun refreshToken(
        activity: Activity,
        credential: AuthCredential
    ): AuthCredential {
   return if(!tokenParser.isExpired(credential.idToken)) {
       credential

   } else {
       attemptSignIn(activity, filter = true, autoSelect = true)

   }
    }

    override suspend fun signOut() {
        credentialManager.clearCredentialState(ClearCredentialStateRequest())
    }

    private suspend fun attemptSignIn(
        activity: Activity,
        filter: Boolean,
        autoSelect: Boolean,
    ): AuthCredential {
        val googleIdOption  = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(filter)
            .setAutoSelectEnabled(autoSelect)
            .setServerClientId(clientID)
            .build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()
        return try {
            val result = credentialManager.getCredential(activity, request)
            if (
                result.credential is CustomCredential
                && result.credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                GoogleIdTokenCredential.createFrom(result.credential.data).toAuthCredential()
            } else {
            throw IllegalStateException("Credential is not a Google ID token credential")
            }

        } catch (e: CancellationException) {
            throw e

        } catch (e: NoCredentialException) {
            throw AuthRepository.SignInRequiredException("Sign-in required", e)

        }

    }

    private fun GoogleIdTokenCredential.toAuthCredential(): AuthCredential =
        AuthCredential(idToken = idToken, subject = tokenParser.extractSubject(idToken))
}