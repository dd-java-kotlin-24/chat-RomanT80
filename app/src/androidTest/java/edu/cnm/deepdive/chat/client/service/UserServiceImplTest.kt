package edu.cnm.deepdive.chat.client.service

import android.app.Activity
import androidx.test.platform.app.InstrumentationRegistry
import edu.cnm.deepdive.chat.client.model.domain.User
import edu.cnm.deepdive.chat.client.service.session.SessionManager
import edu.cnm.deepdive.chat.client.service.session.SessionState
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.util.concurrent.CompletableFuture
import java.util.concurrent.ExecutionException
import java.util.concurrent.TimeUnit.SECONDS

class UserServiceImplTest {

    @Test
    fun signInReturnsSessionUser() {
        lateinit var activity: Activity
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            activity = Activity()
        }
        val user = User(displayName = "Test User")
        val service = UserServiceImpl(FakeSessionManager(onSignIn = {
            assertSame(activity, it)
            user
        }))

        assertSame(user, service.signIn(activity).get(5, SECONDS))
    }

    @Test
    fun signOutCompletesAfterSessionCleanup() {
        val cleanup = CompletableFuture<Unit>()
        val service = UserServiceImpl(FakeSessionManager(onSignOut = {
            cleanup.complete(Unit)
        }))

        assertNull(service.signOut().get(5, SECONDS))
        assertTrue(cleanup.isDone)
    }

    @Test
    fun signOutFailureCompletesFutureExceptionally() {
        val failure = IllegalStateException("Cleanup failed")
        val service = UserServiceImpl(FakeSessionManager(onSignOut = { throw failure }))

        val exception = assertThrows(ExecutionException::class.java) {
            service.signOut().get(5, SECONDS)
        }
        assertSame(failure, exception.cause)
    }

    @Test
    fun cancellingFutureCancelsSessionOperation() {
        val started = CompletableFuture<Unit>()
        val stopped = CompletableFuture<Unit>()
        val service = UserServiceImpl(FakeSessionManager(onSignOut = {
            try {
                started.complete(Unit)
                awaitCancellation()
            } finally {
                stopped.complete(Unit)
            }
        }))

        val future = service.signOut()
        started.get(5, SECONDS)
        assertTrue(future.cancel(false))
        stopped.get(5, SECONDS)
    }

    private class FakeSessionManager(
        private val onSignIn: suspend (Activity) -> User = { error("Unexpected sign-in") },
        private val onSignOut: suspend () -> Unit = { error("Unexpected sign-out") },
    ) : SessionManager {

        override val state = MutableStateFlow<SessionState>(SessionState.SignedOut)
        override val currentUser: User? = null

        override suspend fun signIn(activity: Activity): User = onSignIn(activity)

        override suspend fun signOut() = onSignOut()

        override suspend fun getAuthorizationHeader(activity: Activity): String =
            error("Unexpected token request")

    }

}
