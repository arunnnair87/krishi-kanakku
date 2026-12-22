package com.krishikanakku.app.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "rubber_entries")
data class RubberEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val cropType: String = "RUBBER",
    val date: Long,
    val plotName: String = "",
    val freshWeight: Double = 0.0,
    val dryWeight: Double = 0.0,
    val totalWeight: Double = 0.0,
    val rate: Double? = null,
    val amount: Double? = null,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val grossWeight: Double = 0.0,
    val barrelWeight: Double = 0.0, // Barrel Weight (formerly Tare Weight)
    val latexVolume: Double = 0.0,
    val drcPercent: Double = 0.0,
    val scrapWeight: Double = 0.0,
    val dryRubberWeight: Double = 0.0,
    val tappingDays: Int = 1,
    val attachmentPath: String? = null
)
