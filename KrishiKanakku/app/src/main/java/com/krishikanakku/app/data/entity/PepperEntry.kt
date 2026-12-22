package com.krishikanakku.app.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pepper_entries")
data class PepperEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val cropType: String = "PEPPER",
    val date: Long,
    val plotName: String = "",
    val freshWeight: Double = 0.0, // Green pepper harvested
    val dryWeight: Double = 0.0,   // Dried weight of that SAME pepper
    val totalWeight: Double = 0.0, // Equals dryWeight (or freshWeight if not yet dried)
    val rate: Double? = null,
    val amount: Double? = null,    // Manually entered final amount
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val attachmentPath: String? = null
)
