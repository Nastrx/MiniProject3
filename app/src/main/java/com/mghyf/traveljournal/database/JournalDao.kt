package com.mghyf.traveljournal.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import androidx.room.OnConflictStrategy
import kotlinx.coroutines.flow.Flow

@Dao
interface JournalDao {
    @Query("SELECT * FROM journal WHERE userEmail = :email ORDER BY updatedAt DESC")
    fun getByUser(email: String): Flow<List<JournalEntity>>

    @Insert
    suspend fun insert(item: JournalEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(items: List<JournalEntity>)

    @Update
    suspend fun update(item: JournalEntity)

    @Delete
    suspend fun delete(item: JournalEntity)
}
