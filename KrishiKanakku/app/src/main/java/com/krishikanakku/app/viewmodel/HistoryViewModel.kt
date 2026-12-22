package com.krishikanakku.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.krishikanakku.app.data.model.CropTotals
import com.krishikanakku.app.data.model.CropType
import com.krishikanakku.app.data.model.UnifiedCropEntry
import com.krishikanakku.app.data.repository.KrishiRepository
import com.krishikanakku.app.util.FormatUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HistoryUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val allEntries: List<UnifiedCropEntry> = emptyList(),
    val filteredEntries: List<UnifiedCropEntry> = emptyList(),
    val selectedCropFilter: CropType? = null,
    val filterStartDate: Long? = null,
    val filterEndDate: Long? = null,
    val totals: CropTotals = CropTotals()
)

class HistoryViewModel(private val repository: KrishiRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(HistoryUiState())
    val uiState: StateFlow<HistoryUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.getAllUnifiedEntries()
                .catch { e ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = "രേഖകൾ ലോഡ് ചെയ്യാനായില്ല: ${e.localizedMessage ?: ""}"
                        )
                    }
                }
                .collect { list ->
                    _uiState.update { state -> applyFilters(state.copy(isLoading = false, allEntries = list, errorMessage = null)) }
                }
        }
    }

    fun onCropFilterSelected(crop: CropType?) {
        _uiState.update { applyFilters(it.copy(selectedCropFilter = crop)) }
    }

    fun onDateFilterSelected(start: Long?, end: Long?) {
        _uiState.update { applyFilters(it.copy(filterStartDate = start, filterEndDate = end)) }
    }

    private fun applyFilters(state: HistoryUiState): HistoryUiState {
        val filtered = state.allEntries.filter { entry ->
            val cropMatch = state.selectedCropFilter == null || entry.cropType == state.selectedCropFilter
            val startMatch = state.filterStartDate == null || entry.date >= FormatUtils.startOfDay(state.filterStartDate)
            val endMatch = state.filterEndDate == null || entry.date <= FormatUtils.endOfDay(state.filterEndDate)
            cropMatch && startMatch && endMatch
        }
        return state.copy(
            filteredEntries = filtered,
            totals = CropTotals(
                count = filtered.size,
                totalWeight = filtered.sumOf { it.totalWeight },
                totalAmount = filtered.sumOf { it.amount ?: 0.0 }
            )
        )
    }
}
