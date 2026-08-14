package com.vald3nir.cici.repository.di

import android.content.Context
import com.vald3nir.cici.BuildConfig
import com.vald3nir.cici.repository.api.ApiService
import com.vald3nir.toolkit.core.services.rest.NetworkingSetup
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object NetworkModule {

    @Provides
    @Singleton
    fun provideApiService(@ApplicationContext context: Context): ApiService = NetworkingSetup.provideApiService(
        context = context,
        baseURL = BuildConfig.BASE_API,
        enableCurl = true
    )
}