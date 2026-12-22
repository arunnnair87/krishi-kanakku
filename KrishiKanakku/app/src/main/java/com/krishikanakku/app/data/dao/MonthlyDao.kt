package com.krishikanakku.app.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.krishikanakku.app.data.entity.MonthlyEntry
import kotlinx.coroutines.flow.Flow

@Dao
interface MonthlyDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: MonthlyEntry): Long

    @Update
    suspend fun update(entry: MonthlyEntry)

    @Delete
    suspend fun delete(entry: MonthlyEntry)

    @Query("SELECT * FROM monthly_entries ORDER BY monthYear DESC, createdAt DESC")
    fun getAll(): Flow<List<MonthlyEntry>>

    @Query("SELECT * FROM monthly_entries ORDER BY monthYear DESC, createdAt DESC")
    suspend fun getAllSnapshot(): List<MonthlyEntry>
}
