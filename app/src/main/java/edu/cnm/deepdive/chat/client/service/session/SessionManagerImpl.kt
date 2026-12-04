package edu.cnm.deepdive.chat.client.service.session

import android.app.Activity
import edu.cnm.deepdive.chat.client.model.domain.User
import edu.cnm.deepdive.chat.client.service.auth.AuthRepository
import edu.cnm.deepdive.chat.client.service.auth.TokenParser
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class SessionManagerImpl @Inject constructor(
    private val authRepository: AuthRepository,
    private val tokenParser: TokenParser,
) : SessionManager {

    private val sessionMutex = Mutex()
    private val sessionState = MutableStateFlow<SessionState>(SessionState.SignedOut)

    override val state: StateFlow<SessionState> = sessionState.asStateFlow()

    override val currentUser: User?
        get() = (state.value as? SessionState.SignedIn)?.user

    override suspend fun signIn(activity: Activity): User = sessionMutex.withLock {
        val credential = try {
            authRepository.signInQuickly(activity)
        } catch (_: AuthRepository.SignInRequiredException) {
            authRepository.signIn(activity)
        }

        val user = User(
            key = null,
            displayName = tokenParser.extractName(credential.idToken),
            avatar = tokenParser.extractAvatarUrl(credential.idToken),
        )
        sessionState.value = SessionState.SignedIn(user, credential)
        user
    }

    override suspend fun getAuthorizationHeader(activity: Activity): String = sessionMutex.withLock {
        val session = state.value as? SessionState.SignedIn
            ?: throw signInRequired("No active session")

        val credential = if (tokenParser.isExpired(session.credential.idToken)) {
            val refreshed = authRepository.refreshToken(activity, session.credential)
            if (refreshed.subject != session.credential.subject) {
                throw signInRequired("The refreshed credential belongs to a different account")
            }
            if (tokenParser.isExpired(refreshed.idToken)) {
                throw signInRequired("The refreshed credential is unusable")
            }
            sessionState.value = session.copy(credential = refreshed)
            refreshed
        } else {
            session.credential
        }
        "Bearer ${credential.idToken}"
    }

    override suspend fun signOut() = sessionMutex.withLock {
        sessionState.value = SessionState.SignedOut
        authRepository.signout()
    }

    private fun signInRequired(reason: String): AuthRepository.SignInRequiredException =
        AuthRepository.SignInRequiredException("Sign-in required", IllegalStateException(reason))
}
