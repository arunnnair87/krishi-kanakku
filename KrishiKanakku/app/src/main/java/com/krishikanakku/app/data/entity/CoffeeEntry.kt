package com.krishikanakku.app.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "coffee_entries")
data class CoffeeEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val cropType: String = "COFFEE",
    val date: Long,
    val plotName: String = "",
    val freshWeight: Double = 0.0,
    val dryWeight: Double = 0.0,
    val totalWeight: Double = 0.0,
    val rate: Double? = null,
    val amount: Double? = null,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
