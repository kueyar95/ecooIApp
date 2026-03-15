package com.ecooia.core.database.di

import android.content.Context
import androidx.room.Room
import com.ecooia.core.database.EcooiaDatabase
import com.ecooia.core.database.dao.UserDao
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
    fun provideDatabase(@ApplicationContext context: Context): EcooiaDatabase =
        Room.databaseBuilder(
            context,
            EcooiaDatabase::class.java,
            "ecooia.db"
        ).build()

    @Provides
    fun provideUserDao(database: EcooiaDatabase): UserDao = database.userDao()
}
