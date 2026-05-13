package com.vangelnum.wishes.core.di

import android.content.Context
import androidx.room.Room
import com.vangelnum.wishes.core.db.AppDatabase
import com.vangelnum.wishes.core.db.KeyLogDao
import com.vangelnum.wishes.core.db.WishDao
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
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(context, AppDatabase::class.java, "wishes.db")
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    @Singleton
    fun provideWishDao(database: AppDatabase): WishDao = database.wishDao()

    @Provides
    @Singleton
    fun provideKeyLogDao(database: AppDatabase): KeyLogDao = database.keyLogDao()
}
