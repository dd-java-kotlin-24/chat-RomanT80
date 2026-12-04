package edu.cnm.deepdive.chat.client.service.auth

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import edu.cnm.deepdive.chat.client.service.session.SessionManager
import edu.cnm.deepdive.chat.client.service.session.SessionManagerImpl
import jakarta.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
interface AuthModule {

    @Binds
    @Singleton
    fun bindAuthRepository(implementation: GoggleAuthRepository): AuthRepository

    @Binds
    @Singleton
    fun bindTokenParser(implementation: GoogleTokenParser): TokenParser
}