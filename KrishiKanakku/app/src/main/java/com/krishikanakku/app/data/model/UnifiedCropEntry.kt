package com.krishikanakku.app.data.model

data class UnifiedCropEntry(
    val id: Long,
    val cropType: CropType,
    val date: Long,
    val plotName: String,
    val freshWeight: Double,
    val dryWeight: Double,
    val totalWeight: Double,
    val rate: Double?,
    val amount: Double?,
    val notes: String,
    val createdAt: Long,
    val updatedAt: Long,
    // Rubber-specific optional metadata
    val latexVolume: Double? = null,
    val drcPercent: Double? = null,
    val scrapWeight: Double? = null,
    val dryRubberWeight: Double? = null,
    val tappingDays: Int? = null
)
