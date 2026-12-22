package com.krishikanakku.app.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.krishikanakku.app.data.model.CropTotals
import com.krishikanakku.app.data.model.CropType
import com.krishikanakku.app.data.model.UnifiedCropEntry
import com.krishikanakku.app.data.repository.KrishiRepository
import com.krishikanakku.app.util.ExportUtils
import com.krishikanakku.app.util.FormatUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar

enum class ReportPeriod(val labelMl: String) {
    THIS_MONTH("ഈ മാസം"),
    LAST_MONTH("കഴിഞ്ഞ മാസം"),
    THIS_YEAR("ഈ വർഷം")
}

data class CropReportRow(
    val cropType: CropType,
    val totalWeight: Double,
    val totalAmount: Double,
    val count: Int
)

data class MonthlyChartPoint(
    val monthIndex: Int, // 0..11
    val label: String,
    val amount: Double
)

data class ReportsUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val exportMessage: String? = null,
    val selectedPeriod: ReportPeriod = ReportPeriod.THIS_MONTH,
    val thisMonthTotals: CropTotals = CropTotals(),
    val lastMonthTotals: CropTotals = CropTotals(),
    val thisYearTotals: CropTotals = CropTotals(),
    val cropBreakdown: List<CropReportRow> = emptyList(),
    val monthlySeries: List<MonthlyChartPoint> = emptyList(),
    val allEntries: List<UnifiedCropEntry> = emptyList()
)

class ReportsViewModel(private val repository: KrishiRepository) : ViewModel() {

    private val monthLabels = listOf("ജ", "ഫെ", "മാ", "ഏ", "മേ", "ജൂ", "ജൂലൈ", "ഓ", "സെ", "ഒ", "ന", "ഡി")

    private val _uiState = MutableStateFlow(ReportsUiState())
    val uiState: StateFlow<ReportsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.getAllUnifiedEntries()
                .catch { e ->
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = "റിപ്പോർട്ട് ലോഡ് ചെയ്യാനായില്ല: ${e.localizedMessage ?: ""}")
                    }
                }
                .collect { entries ->
                    _uiState.update { state -> computeReports(state.copy(isLoading = false, allEntries = entries, errorMessage = null)) }
                }
        }
    }

    fun selectPeriod(period: ReportPeriod) {
        _uiState.update { computeReports(it.copy(selectedPeriod = period)) }
    }

    fun exportCsv(context: Context) {
        val entries = _uiState.value.allEntries
        if (entries.isEmpty()) {
            _uiState.update { it.copy(exportMessage = "എക്സ്പോർട്ട് ചെയ്യാൻ രേഖകൾ ലഭ്യമല്ല.") }
            return
        }
        val ok = ExportUtils.exportToCsvAndShare(context, entries)
        _uiState.update {
            it.copy(exportMessage = if (ok) "CSV റിപ്പോർട്ട് തയ്യാറായി." else "CSV എക്സ്പോർട്ട് ചെയ്യുന്നതിൽ പിശക്.")
        }
    }

    private fun computeReports(state: ReportsUiState): ReportsUiState {
        val thisMonthRange = FormatUtils.getThisMonthRange()
        val lastMonthRange = FormatUtils.getLastMonthRange()
        val thisYearRange = FormatUtils.getThisYearRange()

        val thisMonthEntries = state.allEntries.filter { it.date in thisMonthRange.first..thisMonthRange.second }
        val lastMonthEntries = state.allEntries.filter { it.date in lastMonthRange.first..lastMonthRange.second }
        val thisYearEntries = state.allEntries.filter { it.date in thisYearRange.first..thisYearRange.second }

        val periodEntries = when (state.selectedPeriod) {
            ReportPeriod.THIS_MONTH -> thisMonthEntries
            ReportPeriod.LAST_MONTH -> lastMonthEntries
            ReportPeriod.THIS_YEAR -> thisYearEntries
        }

        val breakdown = CropType.entries.map { crop ->
            val list = periodEntries.filter { it.cropType == crop }
            CropReportRow(
                cropType = crop,
                totalWeight = list.sumOf { it.totalWeight },
                totalAmount = list.sumOf { it.amount ?: 0.0 },
                count = list.size
            )
        }

        // 12-month bar chart data for current year
        val monthlySums = DoubleArray(12)
        val cal = Calendar.getInstance()
        thisYearEntries.forEach { entry ->
            cal.timeInMillis = entry.date
            val m = cal.get(Calendar.MONTH).coerceIn(0, 11)
            monthlySums[m] += entry.amount ?: 0.0
        }
        val monthlySeries = (0..11).map { idx ->
            MonthlyChartPoint(idx, monthLabels[idx], monthlySums[idx])
        }

        return state.copy(
            thisMonthTotals = thisMonthEntries.toTotals(),
            lastMonthTotals = lastMonthEntries.toTotals(),
            thisYearTotals = thisYearEntries.toTotals(),
            cropBreakdown = breakdown,
            monthlySeries = monthlySeries
        )
    }

    private fun List<UnifiedCropEntry>.toTotals() = CropTotals(
        count = size,
        totalWeight = sumOf { it.totalWeight },
        totalAmount = sumOf { it.amount ?: 0.0 }
    )
}
