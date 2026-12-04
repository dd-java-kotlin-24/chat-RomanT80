package edu.cnm.deepdive.chat.client.viewmodel

import android.app.Activity
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import edu.cnm.deepdive.chat.client.model.domain.User
import edu.cnm.deepdive.chat.client.service.UserService
import jakarta.inject.Inject
import kotlinx.coroutines.launch
import java.util.concurrent.CompletionException

@HiltViewModel
class UserViewModel @Inject constructor(private val userService: UserService) : ViewModel() {

    val user: LiveData<User?>
        field: MutableLiveData<User?> = MutableLiveData(null)
    val throwable: LiveData<Throwable?>
        field: MutableLiveData<Throwable?> = MutableLiveData(null)

    /**
     * Initiates sign-in process declared by [UserService]. If successful, the resulting
     * [User] is published via [user]; otherwise, any [Throwable] is logged and published via
     * [throwable].
     *
     * @param activity host activity required by authentication provider.
     */
    fun signIn(activity: Activity) {
        viewModelScope.launch {
            throwable.value = null
            userService.signIn(activity).whenComplete { signedInUser, failure ->
                viewModelScope.launch {
                    if (failure == null) {
                        user.value = signedInUser
                    } else {
                        postThrowable(failure)
                    }
                }
            }
        }
    }

    /**
     * Initiates sign-out process declared by [UserService]. On completion (successful or not),
     * [user] will hold a value of `null`; any [Throwable] will be logged and exposed via
     * [throwable].
     */
    fun signOut() {
        viewModelScope.launch {
            throwable.value = null
            userService.signOut().whenComplete { _, failure ->
                viewModelScope.launch {
                    user.value = null
                    if (failure != null) {
                        postThrowable(failure)
                    }
                }
            }
        }
    }

    /**
     * Uses [Log.e][android.util.Log] to log [throwable], and then exposes [throwable] via the
     * [throwable] property.
     *
     * @param throwable [Throwable] produced by a sign-in or sign-out operation.
     */
    private fun postThrowable(throwable: Throwable): Void? {
        val failure = (throwable as? CompletionException)?.cause ?: throwable
        Log.e("UserViewModel", "Authentication operation failed", failure)
        this.throwable.value = failure
        return null
    }

}