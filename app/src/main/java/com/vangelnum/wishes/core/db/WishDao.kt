package com.vangelnum.wishes.core.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface WishDao {

    @Query("SELECT * FROM my_wishes ORDER BY id DESC")
    fun observeAll(): Flow<List<WishEntity>>

    @Query("SELECT * FROM my_wishes ORDER BY id DESC")
    suspend fun getAll(): List<WishEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<WishEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: WishEntity)

    @Query("DELETE FROM my_wishes")
    suspend fun clear()

    @Query("DELETE FROM my_wishes WHERE id = :id")
    suspend fun deleteById(id: Int)

    @Transaction
    suspend fun replaceAll(items: List<WishEntity>) {
        clear()
        insertAll(items)
    }
}
