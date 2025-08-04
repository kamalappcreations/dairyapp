package com.example.dairy_app.di

import android.content.Context
import androidx.room.Room
import com.example.dairy_app.data.local.DairyDatabase
import com.example.dairy_app.data.local.UserDao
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
    fun provideDairyDatabase(@ApplicationContext context: Context): DairyDatabase {
        return Room.databaseBuilder(
            context,
            DairyDatabase::class.java,
            "dairy_database"
        ).build()
    }

    @Provides
    @Singleton
    fun provideUserDao(database: DairyDatabase): UserDao {
        return database.userDao()
    }
} 