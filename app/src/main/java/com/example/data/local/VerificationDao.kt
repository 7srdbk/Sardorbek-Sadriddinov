package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface VerificationDao {
    @Query("SELECT * FROM verifications ORDER BY createdAtMillis DESC")
    fun observeAll(): Flow<List<VerificationEntity>>

    @Query("SELECT * FROM verifications WHERE id = :id LIMIT 1")
    fun observeById(id: Long): Flow<VerificationEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: VerificationEntity): Long

    @Query("DELETE FROM verifications WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM verifications")
    suspend fun clearAll()
}
