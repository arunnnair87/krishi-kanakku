package com.krishikanakku.app.util

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.krishikanakku.app.data.model.UnifiedCropEntry
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ExportUtils {

    private fun getExportsDir(context: Context): File {
        val dir = File(context.cacheDir, "exports")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    private fun escapeCsv(value: String): String {
        val clean = value.replace("\"", "\"\"")
        return "\"$clean\""
    }

    fun exportToCsvAndShare(context: Context, entries: List<UnifiedCropEntry>): Boolean {
        return try {
            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val file = File(getExportsDir(context), "krishi_kanakku_report_$timestamp.csv")
            val sb = StringBuilder()
            // UTF-8 BOM for proper Malayalam display in Excel
            sb.append('\uFEFF')
            sb.appendLine("വിള,തീയതി,തോട്ടം,പച്ച തൂക്കം (kg),ഉണങ്ങിയ തൂക്കം (kg),ലാറ്റക്സ് (L),DRC (%),സ്ക്രാപ്പ് (kg),ടാപ്പിംഗ് ദിവസങ്ങൾ,മൊത്തം തൂക്കം (kg),നിരക്ക് (₹),തുക (₹),കുറിപ്പ്")

            entries.forEach { entry ->
                sb.appendLine(
                    listOf(
                        escapeCsv(entry.cropType.labelMl),
                        escapeCsv(FormatUtils.formatDateShort(entry.date)),
                        escapeCsv(entry.plotName),
                        entry.freshWeight.toString(),
                        entry.dryWeight.toString(),
                        entry.latexVolume?.toString() ?: "",
                        entry.drcPercent?.toString() ?: "",
                        entry.scrapWeight?.toString() ?: "",
                        entry.tappingDays?.toString() ?: "",
                        entry.totalWeight.toString(),
                        entry.rate?.toString() ?: "",
                        entry.amount?.toString() ?: "",
                        escapeCsv(entry.notes)
                    ).joinToString(",")
                )
            }

            file.writeText(sb.toString(), Charsets.UTF_8)
            shareFile(context, file, "text/csv", "കൃഷി കണക്ക് CSV റിപ്പോർട്ട്")
            true
        } catch (_: Exception) {
            false
        }
    }

    fun exportBackupJsonAndShare(context: Context, entries: List<UnifiedCropEntry>): Boolean {
        return try {
            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val file = File(getExportsDir(context), "krishi_kanakku_backup_$timestamp.json")

            val root = JSONObject()
            root.put("app", "കൃഷി കണക്ക്")
            root.put("exportedAt", System.currentTimeMillis())
            root.put("count", entries.size)

            val array = JSONArray()
            entries.forEach { entry ->
                val obj = JSONObject().apply {
                    put("id", entry.id)
                    put("cropType", entry.cropType.name)
                    put("date", entry.date)
                    put("plotName", entry.plotName)
                    put("freshWeight", entry.freshWeight)
                    put("dryWeight", entry.dryWeight)
                    put("totalWeight", entry.totalWeight)
                    put("rate", entry.rate ?: JSONObject.NULL)
                    put("amount", entry.amount ?: JSONObject.NULL)
                    put("notes", entry.notes)
                    put("createdAt", entry.createdAt)
                    put("updatedAt", entry.updatedAt)
                    entry.latexVolume?.let { put("latexVolume", it) }
                    entry.drcPercent?.let { put("drcPercent", it) }
                    entry.scrapWeight?.let { put("scrapWeight", it) }
                    entry.dryRubberWeight?.let { put("dryRubberWeight", it) }
                    entry.tappingDays?.let { put("tappingDays", it) }
                }
                array.put(obj)
            }
            root.put("entries", array)

            file.writeText(root.toString(2), Charsets.UTF_8)
            shareFile(context, file, "application/json", "കൃഷി കണക്ക് ഡാറ്റ ബാക്കപ്പ്")
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun shareFile(context: Context, file: File, mimeType: String, title: String) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, title)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(intent, title).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }
}
