package com.krishikanakku.app.data.repository

import com.krishikanakku.app.data.dao.AdminDao
import com.krishikanakku.app.data.dao.CoffeeDao
import com.krishikanakku.app.data.dao.MonthlyDao
import com.krishikanakku.app.data.dao.PepperDao
import com.krishikanakku.app.data.dao.RubberDao
import com.krishikanakku.app.data.entity.CoffeeEntry
import com.krishikanakku.app.data.entity.CustomItem
import com.krishikanakku.app.data.entity.MonthlyEntry
import com.krishikanakku.app.data.entity.PepperEntry
import com.krishikanakku.app.data.entity.RubberEntry
import com.krishikanakku.app.data.model.CropTotals
import com.krishikanakku.app.data.model.CropType
import com.krishikanakku.app.data.model.UnifiedCropEntry
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class KrishiRepository(
    private val rubberDao: RubberDao,
    private val pepperDao: PepperDao,
    private val coffeeDao: CoffeeDao,
    private val monthlyDao: MonthlyDao,
    private val adminDao: AdminDao
) {
    fun getAllRubber(): Flow<List<RubberEntry>> = rubberDao.getAllByCrop(CropType.RUBBER.name)
    fun getRubberByDateRange(start: Long, end: Long): Flow<List<RubberEntry>> = rubberDao.getByDateRange(start, end)
    fun getRubberTotals(): Flow<CropTotals> = rubberDao.getTotals()
    suspend fun getAllRubberSnapshot(): List<RubberEntry> = rubberDao.getAllSnapshot()
    suspend fun insertRubber(entry: RubberEntry): Long = rubberDao.insert(entry)
    suspend fun updateRubber(entry: RubberEntry) = rubberDao.update(entry)
    suspend fun deleteRubber(entry: RubberEntry) = rubberDao.delete(entry)

    fun getAllPepper(): Flow<List<PepperEntry>> = pepperDao.getAllByCrop(CropType.PEPPER.name)
    fun getPepperByDateRange(start: Long, end: Long): Flow<List<PepperEntry>> = pepperDao.getByDateRange(start, end)
    fun getPepperTotals(): Flow<CropTotals> = pepperDao.getTotals()
    suspend fun getAllPepperSnapshot(): List<PepperEntry> = pepperDao.getAllSnapshot()
    suspend fun insertPepper(entry: PepperEntry): Long = pepperDao.insert(entry)
    suspend fun updatePepper(entry: PepperEntry) = pepperDao.update(entry)
    suspend fun deletePepper(entry: PepperEntry) = pepperDao.delete(entry)

    fun getAllCoffee(): Flow<List<CoffeeEntry>> = coffeeDao.getAllByCrop(CropType.COFFEE.name)
    fun getCoffeeByDateRange(start: Long, end: Long): Flow<List<CoffeeEntry>> = coffeeDao.getByDateRange(start, end)
    fun getCoffeeTotals(): Flow<CropTotals> = coffeeDao.getTotals()
    suspend fun getAllCoffeeSnapshot(): List<CoffeeEntry> = coffeeDao.getAllSnapshot()
    suspend fun insertCoffee(entry: CoffeeEntry): Long = coffeeDao.insert(entry)
    suspend fun updateCoffee(entry: CoffeeEntry) = coffeeDao.update(entry)
    suspend fun deleteCoffee(entry: CoffeeEntry) = coffeeDao.delete(entry)

    fun getAllMonthly(): Flow<List<MonthlyEntry>> = monthlyDao.getAll()
    suspend fun getAllMonthlySnapshot(): List<MonthlyEntry> = monthlyDao.getAllSnapshot()
    suspend fun insertMonthly(entry: MonthlyEntry): Long = monthlyDao.insert(entry)
    suspend fun updateMonthly(entry: MonthlyEntry) = monthlyDao.update(entry)
    suspend fun deleteMonthly(entry: MonthlyEntry) = monthlyDao.delete(entry)

    // Admin master items (Plots, Merchants, Custom Modules)
    fun getAllCustomItems(): Flow<List<CustomItem>> = adminDao.getAll()
    fun getCustomItemsByCategory(category: String): Flow<List<CustomItem>> = adminDao.getByCategory(category)
    suspend fun getAllCustomItemsSnapshot(): List<CustomItem> = adminDao.getAllSnapshot()
    suspend fun insertCustomItem(item: CustomItem): Long = adminDao.insert(item)
    suspend fun deleteCustomItem(item: CustomItem) = adminDao.delete(item)

    /**
     * Combined stream of ALL entries including Monthly/Estate entries mapped
     * to their selected CropType (RUBBER / PEPPER / COFFEE), so crop totals
     * on Reports, History, and Home are always accurate.
     */
    fun getAllUnifiedEntries(): Flow<List<UnifiedCropEntry>> {
        return combine(
            getAllRubber(),
            getAllPepper(),
            getAllCoffee(),
            getAllMonthly()
        ) { rubberList, pepperList, coffeeList, monthlyList ->
            val combined = mutableListOf<UnifiedCropEntry>()
            rubberList.forEach { combined.add(it.toUnified()) }
            pepperList.forEach { combined.add(it.toUnified()) }
            coffeeList.forEach { combined.add(it.toUnified()) }
            monthlyList.forEach { combined.add(it.toUnified()) }
            combined.sortedWith(compareByDescending<UnifiedCropEntry> { it.date }.thenByDescending { it.createdAt })
        }
    }

    suspend fun getAllUnifiedSnapshot(): List<UnifiedCropEntry> {
        val list = mutableListOf<UnifiedCropEntry>()
        rubberDao.getAllSnapshot().forEach { list.add(it.toUnified()) }
        pepperDao.getAllSnapshot().forEach { list.add(it.toUnified()) }
        coffeeDao.getAllSnapshot().forEach { list.add(it.toUnified()) }
        monthlyDao.getAllSnapshot().forEach { list.add(it.toUnified()) }
        return list.sortedWith(compareByDescending<UnifiedCropEntry> { it.date }.thenByDescending { it.createdAt })
    }

    private fun RubberEntry.toUnified() = UnifiedCropEntry(
        id = id,
        cropType = CropType.RUBBER,
        date = date,
        plotName = plotName,
        freshWeight = freshWeight,
        dryWeight = dryWeight,
        totalWeight = totalWeight,
        rate = rate,
        amount = amount,
        notes = notes,
        createdAt = createdAt,
        updatedAt = updatedAt,
        latexVolume = latexVolume,
        drcPercent = drcPercent,
        scrapWeight = scrapWeight,
        dryRubberWeight = dryRubberWeight,
        tappingDays = tappingDays,
        attachmentPath = attachmentPath
    )

    private fun PepperEntry.toUnified() = UnifiedCropEntry(
        id = id,
        cropType = CropType.PEPPER,
        date = date,
        plotName = plotName,
        freshWeight = freshWeight,
        dryWeight = dryWeight,
        totalWeight = totalWeight,
        rate = rate,
        amount = amount,
        notes = notes,
        createdAt = createdAt,
        updatedAt = updatedAt,
        attachmentPath = attachmentPath
    )

    private fun CoffeeEntry.toUnified() = UnifiedCropEntry(
        id = id,
        cropType = CropType.COFFEE,
        date = date,
        plotName = plotName,
        freshWeight = freshWeight,
        dryWeight = dryWeight,
        totalWeight = totalWeight,
        rate = rate,
        amount = amount,
        notes = notes,
        createdAt = createdAt,
        updatedAt = updatedAt,
        attachmentPath = attachmentPath
    )

    private fun MonthlyEntry.toUnified() = UnifiedCropEntry(
        id = 1_000_000L + id, // Avoid key collision in LazyColumn with crop tables
        cropType = CropType.fromName(cropType),
        date = date,
        plotName = "${estateName} (${monthYear})",
        freshWeight = 0.0,
        dryWeight = 0.0,
        totalWeight = 0.0,
        rate = null,
        amount = amount,
        notes = notes,
        createdAt = createdAt,
        updatedAt = updatedAt,
        attachmentPath = attachmentPath
    )
}
