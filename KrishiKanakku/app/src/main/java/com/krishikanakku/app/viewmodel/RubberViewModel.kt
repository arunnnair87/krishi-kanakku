package com.krishikanakku.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.krishikanakku.app.data.entity.RubberEntry
import com.krishikanakku.app.data.model.CropTotals
import com.krishikanakku.app.data.preferences.SettingsDataStore
import com.krishikanakku.app.data.repository.KrishiRepository
import com.krishikanakku.app.util.FormatUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RubberFormState(
    val editingId: Long? = null,
    val editingCreatedAt: Long? = null,
    val date: Long = System.currentTimeMillis(),
    val plotName: String = "",
    val tappingDays: String = "1",
    val latexVolume: String = "",
    val drcPercent: String = "",
    val scrapWeight: String = "",
    val dryRubberWeight: String = "",
    val isDryRubberManuallyEdited: Boolean = false,
    val rate: String = "",
    val notes: String = "",
    val calculatedAmount: Double? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

data class RubberUiState(
    val isLoading: Boolean = true,
    val loadError: String? = null,
    val form: RubberFormState = RubberFormState(),
    val allEntries: List<RubberEntry> = emptyList(),
    val filteredEntries: List<RubberEntry> = emptyList(),
    val totals: CropTotals = CropTotals(),
    val searchQuery: String = "",
    val filterStartDate: Long? = null,
    val filterEndDate: Long? = null
)

class RubberViewModel(
    private val repository: KrishiRepository,
    private val settingsDataStore: SettingsDataStore
) : ViewModel() {

    private val _uiState = MutableStateFlow(RubberUiState())
    val uiState: StateFlow<RubberUiState> = _uiState.asStateFlow()

    init {
        loadDefaultRate()
        observeEntries()
    }

    private fun loadDefaultRate() {
        viewModelScope.launch {
            val settings = settingsDataStore.settingsFlow.first()
            if (settings.defaultRubberRate > 0.0 && _uiState.value.form.rate.isBlank()) {
                _uiState.update { state ->
                    state.copy(
                        form = state.form.copy(
                            rate = FormatUtils.formatIndianNumber(settings.defaultRubberRate, 2).replace(",", "")
                        )
                    )
                }
            }
        }
    }

    private fun observeEntries() {
        viewModelScope.launch {
            repository.getAllRubber()
                .catch { e ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            loadError = "റബ്ബർ രേഖകൾ ലോഡ് ചെയ്യാനായില്ല: ${e.localizedMessage ?: ""}"
                        )
                    }
                }
                .collect { entries ->
                    _uiState.update { state ->
                        val updated = state.copy(isLoading = false, loadError = null, allEntries = entries)
                        applyFilters(updated)
                    }
                }
        }
    }

    private fun applyFilters(state: RubberUiState): RubberUiState {
        val query = state.searchQuery.trim().lowercase()
        val filtered = state.allEntries.filter { entry ->
            val matchesQuery = query.isEmpty() ||
                entry.plotName.lowercase().contains(query) ||
                entry.notes.lowercase().contains(query)
            val matchesStart = state.filterStartDate == null || entry.date >= FormatUtils.startOfDay(state.filterStartDate)
            val matchesEnd = state.filterEndDate == null || entry.date <= FormatUtils.endOfDay(state.filterEndDate)
            matchesQuery && matchesStart && matchesEnd
        }
        val totals = CropTotals(
            count = filtered.size,
            totalWeight = filtered.sumOf { it.totalWeight },
            totalAmount = filtered.sumOf { it.amount ?: 0.0 }
        )
        return state.copy(filteredEntries = filtered, totals = totals)
    }

    private fun recalculate(form: RubberFormState, forceAutoDryRubber: Boolean = false): RubberFormState {
        val latex = FormatUtils.parseDoubleOrNull(form.latexVolume) ?: 0.0
        val drc = FormatUtils.parseDoubleOrNull(form.drcPercent) ?: 0.0
        val scrap = FormatUtils.parseDoubleOrNull(form.scrapWeight) ?: 0.0
        val rate = FormatUtils.parseDoubleOrNull(form.rate)

        val dryRubberText = if (forceAutoDryRubber || !form.isDryRubberManuallyEdited) {
            if (latex > 0.0 && drc > 0.0) {
                val computedDry = latex * drc / 100.0
                String.format(java.util.Locale.US, "%.2f", computedDry)
            } else {
                ""
            }
        } else {
            form.dryRubberWeight
        }

        val dryRubberVal = FormatUtils.parseDoubleOrNull(dryRubberText) ?: 0.0
        val totalWeight = dryRubberVal + scrap
        val amount = if (rate != null && rate >= 0.0 && totalWeight > 0.0) {
            totalWeight * rate
        } else {
            null
        }

        return form.copy(
            dryRubberWeight = dryRubberText,
            calculatedAmount = amount,
            errorMessage = null,
            successMessage = null
        )
    }

    fun onDateChange(date: Long) = _uiState.update { it.copy(form = it.form.copy(date = date, errorMessage = null)) }
    fun onPlotNameChange(value: String) = _uiState.update { it.copy(form = it.form.copy(plotName = value, errorMessage = null)) }
    fun onTappingDaysChange(value: String) = _uiState.update {
        it.copy(form = it.form.copy(tappingDays = FormatUtils.sanitizeIntInput(value), errorMessage = null))
    }
    fun onLatexChange(value: String) = _uiState.update { state ->
        val updated = state.form.copy(
            latexVolume = FormatUtils.sanitizeDecimalInput(value),
            isDryRubberManuallyEdited = false
        )
        state.copy(form = recalculate(updated, forceAutoDryRubber = true))
    }
    fun onDrcChange(value: String) = _uiState.update { state ->
        val updated = state.form.copy(
            drcPercent = FormatUtils.sanitizeDecimalInput(value),
            isDryRubberManuallyEdited = false
        )
        state.copy(form = recalculate(updated, forceAutoDryRubber = true))
    }
    fun onScrapChange(value: String) = _uiState.update { state ->
        val updated = state.form.copy(scrapWeight = FormatUtils.sanitizeDecimalInput(value))
        state.copy(form = recalculate(updated))
    }
    fun onDryRubberManualChange(value: String) = _uiState.update { state ->
        val updated = state.form.copy(
            dryRubberWeight = FormatUtils.sanitizeDecimalInput(value),
            isDryRubberManuallyEdited = true
        )
        state.copy(form = recalculate(updated))
    }
    fun onRateChange(value: String) = _uiState.update { state ->
        val updated = state.form.copy(rate = FormatUtils.sanitizeDecimalInput(value))
        state.copy(form = recalculate(updated))
    }
    fun onNotesChange(value: String) = _uiState.update { it.copy(form = it.form.copy(notes = value)) }

    fun onSearchQueryChange(query: String) = _uiState.update { applyFilters(it.copy(searchQuery = query)) }
    fun onDateFilterChange(start: Long?, end: Long?) = _uiState.update {
        applyFilters(it.copy(filterStartDate = start, filterEndDate = end))
    }

    fun startEditing(entry: RubberEntry) {
        val form = RubberFormState(
            editingId = entry.id,
            editingCreatedAt = entry.createdAt,
            date = entry.date,
            plotName = entry.plotName,
            tappingDays = entry.tappingDays.toString(),
            latexVolume = if (entry.latexVolume > 0) entry.latexVolume.toString() else "",
            drcPercent = if (entry.drcPercent > 0) entry.drcPercent.toString() else "",
            scrapWeight = if (entry.scrapWeight > 0) entry.scrapWeight.toString() else "",
            dryRubberWeight = if (entry.dryRubberWeight > 0) entry.dryRubberWeight.toString() else "",
            isDryRubberManuallyEdited = true,
            rate = entry.rate?.toString() ?: "",
            notes = entry.notes,
            calculatedAmount = entry.amount
        )
        _uiState.update { it.copy(form = form) }
    }

    fun clearForm() {
        viewModelScope.launch {
            val defaultRate = settingsDataStore.settingsFlow.first().defaultRubberRate
            val rateStr = if (defaultRate > 0.0) String.format(java.util.Locale.US, "%.2f", defaultRate) else ""
            _uiState.update { it.copy(form = RubberFormState(rate = rateStr)) }
        }
    }

    fun dismissMessages() = _uiState.update { it.copy(form = it.form.copy(errorMessage = null, successMessage = null)) }

    fun saveEntry() {
        val form = _uiState.value.form
        val latex = FormatUtils.parseDoubleOrNull(form.latexVolume) ?: 0.0
        val drc = FormatUtils.parseDoubleOrNull(form.drcPercent) ?: 0.0
        val scrap = FormatUtils.parseDoubleOrNull(form.scrapWeight) ?: 0.0
        val dryRubber = FormatUtils.parseDoubleOrNull(form.dryRubberWeight) ?: 0.0
        val tappingDays = form.tappingDays.toIntOrNull() ?: 1
        val rate = FormatUtils.parseDoubleOrNull(form.rate)

        // Validation
        if (form.date <= 0L) {
            setError("ദയവായി ശരിയായ തീയതി തിരഞ്ഞെടുക്കുക.")
            return
        }
        if (form.drcPercent.isNotBlank() && (drc < 0.0 || drc > 100.0)) {
            setError("DRC ശതമാനം 0 മുതൽ 100 വരെ മാത്രമേ പാടുള്ളൂ.")
            return
        }
        val totalWeight = dryRubber + scrap
        if (totalWeight <= 0.0) {
            setError("ഡ്രൈ റബ്ബർ അല്ലെങ്കിൽ സ്ക്രാപ്പ് തൂക്കം പൂജ്യത്തിൽ കൂടുതലായിരിക്കണം.")
            return
        }
        if (rate != null && rate < 0.0) {
            setError("നിരക്ക് പൂജ്യത്തിൽ കുറവാകരുത്.")
            return
        }

        val amount = if (rate != null) totalWeight * rate else null
        val now = System.currentTimeMillis()
        val entry = RubberEntry(
            id = form.editingId ?: 0L,
            cropType = "RUBBER",
            date = form.date,
            plotName = form.plotName.trim(),
            freshWeight = latex,
            dryWeight = dryRubber,
            totalWeight = totalWeight,
            rate = rate,
            amount = amount,
            notes = form.notes.trim(),
            createdAt = form.editingCreatedAt ?: now,
            updatedAt = now,
            latexVolume = latex,
            drcPercent = drc,
            scrapWeight = scrap,
            dryRubberWeight = dryRubber,
            tappingDays = tappingDays.coerceAtLeast(1)
        )

        viewModelScope.launch {
            try {
                if (form.editingId != null) {
                    repository.updateRubber(entry)
                } else {
                    repository.insertRubber(entry)
                }
                val defaultRate = settingsDataStore.settingsFlow.first().defaultRubberRate
                val rateStr = if (defaultRate > 0.0) String.format(java.util.Locale.US, "%.2f", defaultRate) else ""
                _uiState.update {
                    it.copy(
                        form = RubberFormState(
                            rate = rateStr,
                            successMessage = if (form.editingId != null) "രേഖ വിജയകരമായി അപ്ഡേറ്റ് ചെയ്തു" else "രേഖ വിജയകരമായി സേവ് ചെയ്തു"
                        )
                    )
                }
            } catch (e: Exception) {
                setError("സേവ് ചെയ്യുന്നതിൽ പിശക്: ${e.localizedMessage ?: ""}")
            }
        }
    }

    fun deleteEntry(entry: RubberEntry) {
        viewModelScope.launch {
            try {
                repository.deleteRubber(entry)
                if (_uiState.value.form.editingId == entry.id) {
                    clearForm()
                }
            } catch (e: Exception) {
                setError("ഡിലീറ്റ് ചെയ്യുന്നതിൽ പിശക്: ${e.localizedMessage ?: ""}")
            }
        }
    }

    private fun setError(message: String) {
        _uiState.update { it.copy(form = it.form.copy(errorMessage = message, successMessage = null)) }
    }
}
