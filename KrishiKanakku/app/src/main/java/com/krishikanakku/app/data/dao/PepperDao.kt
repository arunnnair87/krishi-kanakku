package com.krishikanakku.app.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.krishikanakku.app.data.entity.PepperEntry
import com.krishikanakku.app.data.model.CropTotals
import kotlinx.coroutines.flow.Flow

@Dao
interface PepperDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: PepperEntry): Long

    @Update
    suspend fun update(entry: PepperEntry)

    @Delete
    suspend fun delete(entry: PepperEntry)

    @Query("SELECT * FROM pepper_entries WHERE cropType = :cropType ORDER BY date DESC, createdAt DESC")
    fun getAllByCrop(cropType: String = "PEPPER"): Flow<List<PepperEntry>>

    @Query("SELECT * FROM pepper_entries WHERE date BETWEEN :startDate AND :endDate ORDER BY date DESC, createdAt DESC")
    fun getByDateRange(startDate: Long, endDate: Long): Flow<List<PepperEntry>>

    @Query("SELECT COUNT(*) as count, COALESCE(SUM(totalWeight), 0.0) as totalWeight, COALESCE(SUM(amount), 0.0) as totalAmount FROM pepper_entries")
    fun getTotals(): Flow<CropTotals>

    @Query("SELECT COUNT(*) as count, COALESCE(SUM(totalWeight), 0.0) as totalWeight, COALESCE(SUM(amount), 0.0) as totalAmount FROM pepper_entries WHERE date BETWEEN :startDate AND :endDate")
    fun getTotalsInRange(startDate: Long, endDate: Long): Flow<CropTotals>

    @Query("SELECT * FROM pepper_entries ORDER BY date DESC, createdAt DESC")
    suspend fun getAllSnapshot(): List<PepperEntry>
}
