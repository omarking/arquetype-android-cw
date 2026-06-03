package com.codeway.core.database.di

import android.content.Context
import androidx.room.Room
import com.codeway.core.database.CodewayDatabase
import com.codeway.core.database.dao.UserDao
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
    fun provideDatabase(
        @ApplicationContext context: Context
    ): CodewayDatabase = Room.databaseBuilder(
        context,
        CodewayDatabase::class.java,
        CodewayDatabase.DATABASE_NAME
    )
        .fallbackToDestructiveMigration()
        .build()

    @Provides
    @Singleton
    fun provideUserDao(database: CodewayDatabase): UserDao = database.userDao()
}
