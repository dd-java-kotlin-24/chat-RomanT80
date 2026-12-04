package edu.cnm.deepdive.chat.client.viewmodel

import android.app.Activity
import androidx.test.platform.app.InstrumentationRegistry
import edu.cnm.deepdive.chat.client.model.domain.User
import edu.cnm.deepdive.chat.client.service.UserService
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test
import java.util.concurrent.CompletableFuture
import java.util.concurrent.CompletionException
import java.util.concurrent.FutureTask

class UserViewModelTest {

    @Test
    fun signInClearsPreviousErrorAndPublishesUser() = onMainThread {
        val service = FakeUserService()
        val viewModel = UserViewModel(service)
        val activity = Activity()
        val failure = IllegalStateException("Sign-in failed")
        val user = User(displayName = "Test User")

        viewModel.signIn(activity)
        service.signInResult.completeExceptionally(CompletionException(failure))
        assertSame(failure, viewModel.throwable.value)
        assertNull(viewModel.user.value)

        service.signInResult = CompletableFuture()
        viewModel.signIn(activity)
        assertNull(viewModel.throwable.value)
        service.signInResult.complete(user)
        assertSame(user, viewModel.user.value)
    }

    @Test
    fun successfulSignOutClearsUserOnCompletion() = onMainThread {
        val service = FakeUserService()
        val viewModel = UserViewModel(service)
        val user = User(displayName = "Test User")

        viewModel.signIn(Activity())
        service.signInResult.complete(user)
        viewModel.signOut()
        assertSame(user, viewModel.user.value)

        service.signOutResult.complete(null)
        assertNull(viewModel.user.value)
        assertNull(viewModel.throwable.value)
    }

    @Test
    fun failedSignOutClearsPreviousErrorThenClearsUserAndPublishesFailure() = onMainThread {
        val service = FakeUserService()
        val viewModel = UserViewModel(service)
        val activity = Activity()
        val user = User(displayName = "Test User")
        val signInFailure = IllegalStateException("Sign-in failed")
        val signOutFailure = IllegalStateException("Sign-out failed")

        viewModel.signIn(activity)
        service.signInResult.complete(user)
        service.signInResult = CompletableFuture()
        viewModel.signIn(activity)
        service.signInResult.completeExceptionally(signInFailure)
        assertSame(signInFailure, viewModel.throwable.value)
        assertSame(user, viewModel.user.value)

        viewModel.signOut()
        assertNull(viewModel.throwable.value)
        service.signOutResult.completeExceptionally(signOutFailure)
        assertNull(viewModel.user.value)
        assertSame(signOutFailure, viewModel.throwable.value)
    }

    private fun onMainThread(action: () -> Unit) {
        val task = FutureTask<Unit> { action() }
        InstrumentationRegistry.getInstrumentation().runOnMainSync(task)
        task.get()
    }

    private class FakeUserService : UserService {

        var signInResult = CompletableFuture<User>()
        val signOutResult = CompletableFuture<Void?>()

        override fun signIn(activity: Activity): CompletableFuture<User> = signInResult

        override fun signOut(): CompletableFuture<Void?> = signOutResult

    }

}