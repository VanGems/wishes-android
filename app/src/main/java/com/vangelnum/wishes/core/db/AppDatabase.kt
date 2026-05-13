package com.vangelnum.wishes.core.db

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [WishEntity::class, KeyLogEntity::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun wishDao(): WishDao
    abstract fun keyLogDao(): KeyLogDao
}
