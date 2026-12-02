package edu.cnm.deepdive.chat.client.service.auth

import android.app.Activity
import edu.cnm.deepdive.chat.client.model.auth.AuthCredential

class GoggleAuthRepository : AuthRepository {
    override suspend fun signInQuickly(activity: Activity): AuthCredential {
        TODO("Not yet implemented")
    }

    override suspend fun signIn(activity: Activity): AuthCredential {
        TODO("Not yet implemented")
    }

    override suspend fun refreshToken(
        activity: Activity,
        credential: AuthCredential
    ): AuthCredential {
        TODO("Not yet implemented")
    }

    override suspend fun signout() {
        TODO("Not yet implemented")
    }
}