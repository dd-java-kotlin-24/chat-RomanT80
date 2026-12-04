package edu.cnm.deepdive.chat.client.service.session

import android.app.Activity
import edu.cnm.deepdive.chat.client.model.domain.User
import edu.cnm.deepdive.chat.client.service.auth.AuthRepository
import edu.cnm.deepdive.chat.client.service.auth.TokenParser
import jakarta.inject.Inject
import jakarta.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

@Singleton
class SessionManagerImpl @Inject constructor(
    private val authRepository: AuthRepository,
    private val tokenParser: TokenParser,
) : SessionManager {

    private val sessionMutex = Mutex()
    private val mutableState = MutableStateFlow<SessionState>(SessionState.SignedOut)

    override val state: StateFlow<SessionState> = mutableState.asStateFlow()

    override val currentUser: User?
        get() = (state.value as? SessionState.SignedIn)?.user

    override suspend fun signIn(activity: Activity): User =
        sessionMutex.withLock {
            val credential = try {
                authRepository.signInQuickly(activity)
            } catch (_: AuthRepository.SignInRequiredException) {
                authRepository.signIn(activity)
            }
            val user = User(
                displayName = tokenParser.extractName(credential.idToken),
                avatar = tokenParser.extractAvatarUrl(credential.idToken),
            )
            mutableState.value = SessionState.SignedIn(user, credential)
            user
        }

    override suspend fun getAuthorizationHeader(activity: Activity): String =
        sessionMutex.withLock {
            val session = checkNotNull(state.value as? SessionState.SignedIn) {
                "An active session is required"
            }
            val credential = authRepository.refreshToken(activity, session.credential)
            check(credential.subject == session.credential.subject) {
                "Refreshed credential belongs to a different account"
            }
            mutableState.value = session.copy(credential = credential)
            "Bearer ${credential.idToken}"
        }

    override suspend fun signOut() = sessionMutex.withLock {
        mutableState.value = SessionState.SignedOut
        authRepository.signOut()
    }

}