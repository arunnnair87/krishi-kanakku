package com.krishikanakku.app.util

import android.content.Context
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import com.krishikanakku.app.data.entity.CoffeeEntry
import com.krishikanakku.app.data.entity.MonthlyEntry
import com.krishikanakku.app.data.entity.PepperEntry
import com.krishikanakku.app.data.entity.RubberEntry
import com.krishikanakku.app.data.repository.KrishiRepository
import org.json.JSONArray
import org.json.JSONObject

data class SyncResult(
    val success: Boolean,
    val messageMl: String,
    val restoredCount: Int = 0,
    val totalSyncedCount: Int = 0
)

object DriveSyncManager {

    private const val SYNC_FILE_NAME = "krishi_kanakku_sync.json"

    /**
     * Two-way sync with the user-selected folder (e.g. a Google Drive folder in Android's file picker):
     * 1. Reads existing krishi_kanakku_sync.json if present and restores any missing entries locally.
     * 2. Merges local + remote entries (deduplicated by createdAt + crop/date) and writes the updated JSON back.
     */
    suspend fun syncWithFolder(
        context: Context,
        folderUri: Uri,
        repository: KrishiRepository
    ): SyncResult {
        return try {
            val treeDir = DocumentFile.fromTreeUri(context, folderUri)
                ?: return SyncResult(false, "തിരഞ്ഞെടുത്ത ഫോൾഡർ തുറക്കാനായില്ല.")

            val existingFile = treeDir.findFile(SYNC_FILE_NAME)
            var restoredCount = 0

            // Step 1: Load existing local entries
            val localRubber = repository.getAllRubberSnapshot()
            val localPepper = repository.getAllPepperSnapshot()
            val localCoffee = repository.getAllCoffeeSnapshot()
            val localMonthly = repository.getAllMonthlySnapshot()

            val localRubberKeys = localRubber.map { "${it.createdAt}_${it.date}" }.toMutableSet()
            val localPepperKeys = localPepper.map { "${it.createdAt}_${it.date}" }.toMutableSet()
            val localCoffeeKeys = localCoffee.map { "${it.createdAt}_${it.date}" }.toMutableSet()
            val localMonthlyKeys = localMonthly.map { "${it.createdAt}_${it.monthYear}" }.toMutableSet()

            // Step 2: Restore missing entries from Drive file if it exists
            if (existingFile != null && existingFile.exists()) {
                val jsonText = context.contentResolver.openInputStream(existingFile.uri)
                    ?.bufferedReader(Charsets.UTF_8)
                    ?.use { it.readText() }

                if (!jsonText.isNullOrBlank()) {
                    val root = JSONObject(jsonText)

                    root.optJSONArray("rubber")?.let { arr ->
                        for (i in 0 until arr.length()) {
                            val o = arr.getJSONObject(i)
                            val key = "${o.optLong("createdAt")}_${o.optLong("date")}"
                            if (localRubberKeys.add(key)) {
                                repository.insertRubber(
                                    RubberEntry(
                                        date = o.optLong("date"),
                                        plotName = o.optString("plotName"),
                                        freshWeight = o.optDouble("freshWeight", 0.0),
                                        dryWeight = o.optDouble("dryWeight", 0.0),
                                        totalWeight = o.optDouble("totalWeight", 0.0),
                                        rate = if (o.isNull("rate")) null else o.optDouble("rate"),
                                        amount = if (o.isNull("amount")) null else o.optDouble("amount"),
                                        notes = o.optString("notes"),
                                        createdAt = o.optLong("createdAt", System.currentTimeMillis()),
                                        updatedAt = o.optLong("updatedAt", System.currentTimeMillis()),
                                        grossWeight = o.optDouble("grossWeight", 0.0),
                                        barrelWeight = o.optDouble("barrelWeight", 0.0),
                                        latexVolume = o.optDouble("latexVolume", 0.0),
                                        drcPercent = o.optDouble("drcPercent", 0.0),
                                        scrapWeight = o.optDouble("scrapWeight", 0.0),
                                        dryRubberWeight = o.optDouble("dryRubberWeight", 0.0),
                                        tappingDays = o.optInt("tappingDays", 1)
                                    )
                                )
                                restoredCount++
                            }
                        }
                    }

                    root.optJSONArray("pepper")?.let { arr ->
                        for (i in 0 until arr.length()) {
                            val o = arr.getJSONObject(i)
                            val key = "${o.optLong("createdAt")}_${o.optLong("date")}"
                            if (localPepperKeys.add(key)) {
                                repository.insertPepper(
                                    PepperEntry(
                                        date = o.optLong("date"),
                                        plotName = o.optString("plotName"),
                                        freshWeight = o.optDouble("freshWeight", 0.0),
                                        dryWeight = o.optDouble("dryWeight", 0.0),
                                        totalWeight = o.optDouble("totalWeight", 0.0),
                                        rate = if (o.isNull("rate")) null else o.optDouble("rate"),
                                        amount = if (o.isNull("amount")) null else o.optDouble("amount"),
                                        notes = o.optString("notes"),
                                        createdAt = o.optLong("createdAt", System.currentTimeMillis()),
                                        updatedAt = o.optLong("updatedAt", System.currentTimeMillis())
                                    )
                                )
                                restoredCount++
                            }
                        }
                    }

                    root.optJSONArray("coffee")?.let { arr ->
                        for (i in 0 until arr.length()) {
                            val o = arr.getJSONObject(i)
                            val key = "${o.optLong("createdAt")}_${o.optLong("date")}"
                            if (localCoffeeKeys.add(key)) {
                                repository.insertCoffee(
                                    CoffeeEntry(
                                        date = o.optLong("date"),
                                        plotName = o.optString("plotName"),
                                        freshWeight = o.optDouble("freshWeight", 0.0),
                                        dryWeight = o.optDouble("dryWeight", 0.0),
                                        totalWeight = o.optDouble("totalWeight", 0.0),
                                        rate = if (o.isNull("rate")) null else o.optDouble("rate"),
                                        amount = if (o.isNull("amount")) null else o.optDouble("amount"),
                                        notes = o.optString("notes"),
                                        createdAt = o.optLong("createdAt", System.currentTimeMillis()),
                                        updatedAt = o.optLong("updatedAt", System.currentTimeMillis())
                                    )
                                )
                                restoredCount++
                            }
                        }
                    }

                    root.optJSONArray("monthly")?.let { arr ->
                        for (i in 0 until arr.length()) {
                            val o = arr.getJSONObject(i)
                            val key = "${o.optLong("createdAt")}_${o.optString("monthYear")}"
                            if (localMonthlyKeys.add(key)) {
                                repository.insertMonthly(
                                    MonthlyEntry(
                                        monthYear = o.optString("monthYear"),
                                        date = o.optLong("date", o.optLong("createdAt", System.currentTimeMillis())),
                                        cropType = o.optString("cropType", "RUBBER"),
                                        estateName = o.optString("estateName"),
                                        amount = o.optDouble("amount", 0.0),
                                        notes = o.optString("notes"),
                                        createdAt = o.optLong("createdAt", System.currentTimeMillis()),
                                        updatedAt = o.optLong("updatedAt", System.currentTimeMillis())
                                    )
                                )
                                restoredCount++
                            }
                        }
                    }
                }
            }

            // Step 3: Re-read full merged dataset and write back to Drive folder
            val allRubber = repository.getAllRubberSnapshot()
            val allPepper = repository.getAllPepperSnapshot()
            val allCoffee = repository.getAllCoffeeSnapshot()
            val allMonthly = repository.getAllMonthlySnapshot()

            val outRoot = JSONObject().apply {
                put("app", "കൃഷി കണക്ക്")
                put("syncedAt", System.currentTimeMillis())
                put("rubber", JSONArray().apply {
                    allRubber.forEach { e ->
                        put(JSONObject().apply {
                            put("date", e.date)
                            put("plotName", e.plotName)
                            put("freshWeight", e.freshWeight)
                            put("dryWeight", e.dryWeight)
                            put("totalWeight", e.totalWeight)
                            put("rate", e.rate ?: JSONObject.NULL)
                            put("amount", e.amount ?: JSONObject.NULL)
                            put("notes", e.notes)
                            put("createdAt", e.createdAt)
                            put("updatedAt", e.updatedAt)
                            put("grossWeight", e.grossWeight)
                            put("barrelWeight", e.barrelWeight)
                            put("latexVolume", e.latexVolume)
                            put("drcPercent", e.drcPercent)
                            put("scrapWeight", e.scrapWeight)
                            put("dryRubberWeight", e.dryRubberWeight)
                            put("tappingDays", e.tappingDays)
                        })
                    }
                })
                put("pepper", JSONArray().apply {
                    allPepper.forEach { e ->
                        put(JSONObject().apply {
                            put("date", e.date)
                            put("plotName", e.plotName)
                            put("freshWeight", e.freshWeight)
                            put("dryWeight", e.dryWeight)
                            put("totalWeight", e.totalWeight)
                            put("rate", e.rate ?: JSONObject.NULL)
                            put("amount", e.amount ?: JSONObject.NULL)
                            put("notes", e.notes)
                            put("createdAt", e.createdAt)
                            put("updatedAt", e.updatedAt)
                        })
                    }
                })
                put("coffee", JSONArray().apply {
                    allCoffee.forEach { e ->
                        put(JSONObject().apply {
                            put("date", e.date)
                            put("plotName", e.plotName)
                            put("freshWeight", e.freshWeight)
                            put("dryWeight", e.dryWeight)
                            put("totalWeight", e.totalWeight)
                            put("rate", e.rate ?: JSONObject.NULL)
                            put("amount", e.amount ?: JSONObject.NULL)
                            put("notes", e.notes)
                            put("createdAt", e.createdAt)
                            put("updatedAt", e.updatedAt)
                        })
                    }
                })
                put("monthly", JSONArray().apply {
                    allMonthly.forEach { e ->
                        put(JSONObject().apply {
                            put("monthYear", e.monthYear)
                            put("date", e.date)
                            put("cropType", e.cropType)
                            put("estateName", e.estateName)
                            put("amount", e.amount)
                            put("notes", e.notes)
                            put("createdAt", e.createdAt)
                            put("updatedAt", e.updatedAt)
                        })
                    }
                })
            }

            val targetFile = existingFile ?: treeDir.createFile("application/json", SYNC_FILE_NAME)
                ?: return SyncResult(false, "ഫോൾഡറിൽ സിങ്ക് ഫയൽ ഉണ്ടാക്കാനായില്ല.")

            context.contentResolver.openOutputStream(targetFile.uri, "wt")?.use { out ->
                out.write(outRoot.toString(2).toByteArray(Charsets.UTF_8))
                out.flush()
            } ?: return SyncResult(false, "സിങ്ക് ഫയലിലേക്ക് എഴുതാനായില്ല.")

            val total = allRubber.size + allPepper.size + allCoffee.size + allMonthly.size
            val msg = if (restoredCount > 0) {
                "സിങ്ക് പൂർത്തിയായി! $restoredCount പുതിയ രേഖകൾ ഡ്രൈവിൽ നിന്ന് ലഭിച്ചു (ആകെ $total രേഖകൾ)."
            } else {
                "സിങ്ക് പൂർത്തിയായി! $total രേഖകൾ ഡ്രൈവ് ഫോൾഡറിൽ സുരക്ഷിതമാണ്."
            }
            SyncResult(true, msg, restoredCount = restoredCount, totalSyncedCount = total)
        } catch (e: Exception) {
            SyncResult(false, "സിങ്ക് പരാജയപ്പെട്ടു: ${e.localizedMessage ?: "അജ്ഞാത പിശക്"}")
        }
    }
}
