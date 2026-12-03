package edu.cnm.deepdive.chat.client.service.session

import android.app.Activity
import edu.cnm.deepdive.chat.client.model.domain.User
import kotlinx.coroutines.flow.StateFlow

/**
 * Coordinates authentication session state and token-backed access to authenticated services.
 */

interface SessionManager {

    /**
     * Emits the current signed-in  or signed-out session snapshot
     */

    val state: StateFlow<SessionState>

    /**
     * The currently signed-in user, if any.
     */
    val currentUser: User?

    /**
     * Establishes a session using silent sign-in when possible, falling back to
     * interactive sign-in when necessary.
     *
     * @return the signed-in user. associated with the session.
     */

    suspend fun signIn(activity: Activity): User

    /**
     * Returns a valid bearer authorization token for the current session.
     *
     * @param activity Activity instance used to launch sign-in flow, if necessary.
     * @return bearer authorization token.
     */
    suspend fun getAuthorizationHeader(activity: Activity): String

    /**
     * Terminates the current session.
     */
    suspend fun signOut()
}