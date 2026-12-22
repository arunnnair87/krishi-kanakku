package com.krishikanakku.app.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.krishikanakku.app.data.entity.CustomItem
import kotlinx.coroutines.flow.Flow

@Dao
interface AdminDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: CustomItem): Long

    @Delete
    suspend fun delete(item: CustomItem)

    @Query("SELECT * FROM custom_items ORDER BY category ASC, name ASC")
    fun getAll(): Flow<List<CustomItem>>

    @Query("SELECT * FROM custom_items WHERE category = :category ORDER BY name ASC")
    fun getByCategory(category: String): Flow<List<CustomItem>>

    @Query("SELECT * FROM custom_items ORDER BY category ASC, name ASC")
    suspend fun getAllSnapshot(): List<CustomItem>
}
