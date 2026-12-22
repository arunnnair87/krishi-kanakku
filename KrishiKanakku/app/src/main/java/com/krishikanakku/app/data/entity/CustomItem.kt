package com.krishikanakku.app.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class AdminCategory(val labelMl: String) {
    PLOT("തോട്ടം / ബ്ലോക്ക്"),
    MERCHANT("വ്യാപാരി / മർച്ചന്റ്"),
    MODULE("വിഭാഗം / മൊഡ്യൂൾ")
}

@Entity(tableName = "custom_items")
data class CustomItem(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val category: String, // PLOT, MERCHANT, MODULE
    val name: String,
    val details: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
