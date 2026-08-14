package com.vald3nir.cici.repository.di

import com.vald3nir.toolkit.auth.domain.AuthenticatedUserDTO
import com.vald3nir.toolkit.auth.repository.AuthenticatedUserRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAuthenticatedUserRepository(impl: AuthenticatedUserRepositoryImpl): AuthenticatedUserRepository
}

internal class AuthenticatedUserRepositoryImpl @Inject constructor() : AuthenticatedUserRepository {

    override suspend fun updateAuthenticatedUser(authenticatedUser: AuthenticatedUserDTO?) = Unit

    override fun loadAuthenticatedUser(): Flow<AuthenticatedUserDTO> = flowOf(AuthenticatedUserDTO())

    override suspend fun logout() = Unit
}