package com.krishikanakku.app.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "monthly_entries")
data class MonthlyEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val monthYear: String, // e.g. "2026-12"
    val date: Long = System.currentTimeMillis(), // Date & Time timestamp
    val cropType: String = "RUBBER", // RUBBER, PEPPER, or COFFEE
    val estateName: String,
    val amount: Double = 0.0,
    val notes: String = "",
    val attachmentPath: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
