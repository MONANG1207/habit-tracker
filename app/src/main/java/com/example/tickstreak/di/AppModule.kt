package com.example.tickstreak.di

import android.content.Context
import androidx.room.Room
import com.example.tickstreak.data.local.TickStreakDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): TickStreakDatabase {
        return Room.databaseBuilder(
            context,
            TickStreakDatabase::class.java,
            "tickstreak.db",
        ).build()
    }
}
