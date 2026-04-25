package com.flowkey.app.di

import android.content.Context
import androidx.room.Room
import com.flowkey.app.data.AppDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext ctx: Context): AppDatabase =
        Room.databaseBuilder(ctx, AppDatabase::class.java, "flowkey.db").build()

    @Provides fun provideAgentEventDao(db: AppDatabase) = db.agentEventDao()
    @Provides fun provideContactProfileDao(db: AppDatabase) = db.contactProfileDao()
    @Provides fun provideAppSessionDao(db: AppDatabase) = db.appSessionDao()
}
