package com.krishikanakku.app.util

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

object FormatUtils {

    private val indianLocale = Locale("en", "IN")

    private val mlMonths = arrayOf(
        "ജനുവരി", "ഫെബ്രുവരി", "മാർച്ച്", "ഏപ്രിൽ", "മേയ്", "ജൂൺ",
        "ജൂലൈ", "ഓഗസ്റ്റ്", "സെപ്റ്റംബർ", "ഒക്ടോബർ", "നവംബർ", "ഡിസംബർ"
    )

    private val mlDays = arrayOf(
        "ഞായർ", "തിങ്കൾ", "ചൊവ്വ", "ബുധൻ", "വ്യാഴം", "വെള്ളി", "ശനി"
    )

    fun formatIndianNumber(value: Double?, decimals: Int = 2): String {
        val safeValue = value ?: 0.0
        val symbols = DecimalFormatSymbols(indianLocale)
        val pattern = if (decimals > 0) {
            "#,##,##0." + "0".repeat(decimals)
        } else {
            "#,##,##0"
        }
        return try {
            DecimalFormat(pattern, symbols).format(safeValue)
        } catch (_: Exception) {
            String.format(indianLocale, "%.${decimals}f", safeValue)
        }
    }

    /** Formats e.g. 232.0 -> "232", 60.6 -> "60.6" */
    fun formatCleanNumber(value: Double?, maxDecimals: Int = 1): String {
        val safe = value ?: 0.0
        val rounded = if (maxDecimals == 1) (safe * 10.0).roundToInt() / 10.0 else safe
        return if (rounded % 1.0 == 0.0) {
            formatIndianNumber(rounded, 0)
        } else {
            formatIndianNumber(rounded, maxDecimals)
        }
    }

    fun formatIndianCurrency(value: Double?): String {
        return "₹ ${formatIndianNumber(value ?: 0.0, 2)}"
    }

    /** Formats ₹ 13,938 without .00 when whole number */
    fun formatIndianCurrencyClean(value: Double?): String {
        val safe = value ?: 0.0
        return if (safe % 1.0 == 0.0) {
            "₹${formatIndianNumber(safe, 0)}"
        } else {
            "₹${formatIndianNumber(safe, 2)}"
        }
    }

    fun formatDateMalayalam(timestamp: Long, includeDay: Boolean = false): String {
        val cal = Calendar.getInstance().apply { timeInMillis = timestamp }
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val month = mlMonths[cal.get(Calendar.MONTH).coerceIn(0, 11)]
        val year = cal.get(Calendar.YEAR)
        return if (includeDay) {
            val dayName = mlDays[(cal.get(Calendar.DAY_OF_WEEK) - 1).coerceIn(0, 6)]
            "$day $month $year, $dayName"
        } else {
            "$day $month $year"
        }
    }

    fun formatDateShort(timestamp: Long): String {
        return SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(timestamp))
    }

    fun formatDateReceipt(timestamp: Long): String {
        return SimpleDateFormat("dd/MM/yy", Locale.getDefault()).format(Date(timestamp))
    }

    fun formatDateTimeMalayalam(timestamp: Long): String {
        val time = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(timestamp))
        return "${formatDateMalayalam(timestamp)}, $time"
    }

    fun formatDateTimeReceipt(timestamp: Long): String {
        return SimpleDateFormat("dd/MM/yy hh:mm a", Locale.getDefault()).format(Date(timestamp))
    }

    fun startOfDay(timestamp: Long): Long {
        return Calendar.getInstance().apply {
            timeInMillis = timestamp
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    fun endOfDay(timestamp: Long): Long {
        return Calendar.getInstance().apply {
            timeInMillis = timestamp
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }.timeInMillis
    }

    fun getTodayRange(): Pair<Long, Long> {
        val now = System.currentTimeMillis()
        return startOfDay(now) to endOfDay(now)
    }

    fun getThisMonthRange(): Pair<Long, Long> {
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_MONTH, 1)
        val start = startOfDay(cal.timeInMillis)
        cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH))
        val end = endOfDay(cal.timeInMillis)
        return start to end
    }

    fun getLastMonthRange(): Pair<Long, Long> {
        val cal = Calendar.getInstance()
        cal.add(Calendar.MONTH, -1)
        cal.set(Calendar.DAY_OF_MONTH, 1)
        val start = startOfDay(cal.timeInMillis)
        cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH))
        val end = endOfDay(cal.timeInMillis)
        return start to end
    }

    fun getThisYearRange(): Pair<Long, Long> {
        val cal = Calendar.getInstance()
        cal.set(Calendar.MONTH, Calendar.JANUARY)
        cal.set(Calendar.DAY_OF_MONTH, 1)
        val start = startOfDay(cal.timeInMillis)
        cal.set(Calendar.MONTH, Calendar.DECEMBER)
        cal.set(Calendar.DAY_OF_MONTH, 31)
        val end = endOfDay(cal.timeInMillis)
        return start to end
    }

    fun sanitizeDecimalInput(input: String): String {
        val filtered = input.filter { it.isDigit() || it == '.' }
        val dotIndex = filtered.indexOf('.')
        return if (dotIndex == -1) {
            filtered
        } else {
            val beforeDot = filtered.substring(0, dotIndex + 1)
            val afterDot = filtered.substring(dotIndex + 1).replace(".", "")
            beforeDot + afterDot
        }
    }

    fun sanitizeIntInput(input: String): String {
        return input.filter { it.isDigit() }
    }

    fun parseDoubleOrNull(text: String): Double? {
        if (text.isBlank()) return null
        return text.trim().toDoubleOrNull()
    }
}
