package com.vangelnum.wishes.core.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction

@Dao
interface KeyLogDao {

    @Query("SELECT * FROM key_logs ORDER BY id DESC")
    suspend fun getAll(): List<KeyLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<KeyLogEntity>)

    @Query("DELETE FROM key_logs")
    suspend fun clear()

    @Transaction
    suspend fun replaceAll(items: List<KeyLogEntity>) {
        clear()
        insertAll(items)
    }
}
