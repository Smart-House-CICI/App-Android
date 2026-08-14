package com.vald3nir.cici.repository.di

import android.content.Context
import androidx.room.Room
import com.vald3nir.cici.repository.database.AppDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object DatabaseModule {

    @Provides
    @Singleton
    fun bindsAppDatabase(@ApplicationContext appContext: Context): AppDatabase = Room
        .databaseBuilder(appContext, AppDatabase::class.java, "database.db")
        .fallbackToDestructiveMigration(true)
        .build()


    @Provides
    @Singleton
    fun providesRealtimeDao(database: AppDatabase) = database.getRealtimeDao()


    @Provides
    @Singleton
    fun providesWaterDao(database: AppDatabase) = database.getWaterDao()

    @Provides
    @Singleton
    fun providesClimateDao(database: AppDatabase) = database.getClimateDao()

    @Provides
    @Singleton
    fun providesSolarDao(database: AppDatabase) = database.getSolarDao()

    @Provides
    @Singleton
    fun providesEnergyDao(database: AppDatabase) = database.getEnergyDao()

    @Provides
    @Singleton
    fun providesSensorDao(database: AppDatabase) = database.getSensorDao()
}