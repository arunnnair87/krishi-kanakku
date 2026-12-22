package com.krishikanakku.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.krishikanakku.app.data.entity.CoffeeEntry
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

data class CoffeeUiState(
    val isLoading: Boolean = true,
    val loadError: String? = null,
    val form: SimpleCropFormState = SimpleCropFormState(),
    val allEntries: List<CoffeeEntry> = emptyList(),
    val filteredEntries: List<CoffeeEntry> = emptyList(),
    val totals: CropTotals = CropTotals(),
    val searchQuery: String = "",
    val filterStartDate: Long? = null,
    val filterEndDate: Long? = null
)

class CoffeeViewModel(
    private val repository: KrishiRepository,
    private val settingsDataStore: SettingsDataStore
) : ViewModel() {

    private val _uiState = MutableStateFlow(CoffeeUiState())
    val uiState: StateFlow<CoffeeUiState> = _uiState.asStateFlow()

    init {
        loadDefaultRate()
        observeEntries()
    }

    private fun loadDefaultRate() {
        viewModelScope.launch {
            val rate = settingsDataStore.settingsFlow.first().defaultCoffeeRate
            if (rate > 0.0 && _uiState.value.form.rate.isBlank()) {
                _uiState.update { state ->
                    state.copy(form = state.form.copy(rate = String.format(java.util.Locale.US, "%.2f", rate)))
                }
            }
        }
    }

    private fun observeEntries() {
        viewModelScope.launch {
            repository.getAllCoffee()
                .catch { e ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            loadError = "കാപ്പി രേഖകൾ ലോഡ് ചെയ്യാനായില്ല: ${e.localizedMessage ?: ""}"
                        )
                    }
                }
                .collect { entries ->
                    _uiState.update { state ->
                        applyFilters(state.copy(isLoading = false, loadError = null, allEntries = entries))
                    }
                }
        }
    }

    private fun applyFilters(state: CoffeeUiState): CoffeeUiState {
        val query = state.searchQuery.trim().lowercase()
        val filtered = state.allEntries.filter { entry ->
            val matchesQuery = query.isEmpty() ||
                entry.plotName.lowercase().contains(query) ||
                entry.notes.lowercase().contains(query)
            val matchesStart = state.filterStartDate == null || entry.date >= FormatUtils.startOfDay(state.filterStartDate)
            val matchesEnd = state.filterEndDate == null || entry.date <= FormatUtils.endOfDay(state.filterEndDate)
            matchesQuery && matchesStart && matchesEnd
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

    private fun recalculate(form: SimpleCropFormState): SimpleCropFormState {
        val fresh = FormatUtils.parseDoubleOrNull(form.freshWeight) ?: 0.0
        val dry = FormatUtils.parseDoubleOrNull(form.dryWeight) ?: 0.0
        val total = fresh + dry
        val rate = FormatUtils.parseDoubleOrNull(form.rate)
        val amount = if (rate != null && rate >= 0.0 && total > 0.0) total * rate else null
        return form.copy(
            calculatedTotalWeight = total,
            calculatedAmount = amount,
            errorMessage = null,
            successMessage = null
        )
    }

    fun onDateChange(date: Long) = _uiState.update { it.copy(form = it.form.copy(date = date, errorMessage = null)) }
    fun onPlotNameChange(v: String) = _uiState.update { it.copy(form = it.form.copy(plotName = v, errorMessage = null)) }
    fun onFreshWeightChange(v: String) = _uiState.update {
        it.copy(form = recalculate(it.form.copy(freshWeight = FormatUtils.sanitizeDecimalInput(v))))
    }
    fun onDryWeightChange(v: String) = _uiState.update {
        it.copy(form = recalculate(it.form.copy(dryWeight = FormatUtils.sanitizeDecimalInput(v))))
    }
    fun onRateChange(v: String) = _uiState.update {
        it.copy(form = recalculate(it.form.copy(rate = FormatUtils.sanitizeDecimalInput(v))))
    }
    fun onNotesChange(v: String) = _uiState.update { it.copy(form = it.form.copy(notes = v)) }
    fun onSearchQueryChange(q: String) = _uiState.update { applyFilters(it.copy(searchQuery = q)) }
    fun onDateFilterChange(start: Long?, end: Long?) = _uiState.update {
        applyFilters(it.copy(filterStartDate = start, filterEndDate = end))
    }

    fun startEditing(entry: CoffeeEntry) {
        val form = SimpleCropFormState(
            editingId = entry.id,
            editingCreatedAt = entry.createdAt,
            date = entry.date,
            plotName = entry.plotName,
            freshWeight = if (entry.freshWeight > 0) entry.freshWeight.toString() else "",
            dryWeight = if (entry.dryWeight > 0) entry.dryWeight.toString() else "",
            rate = entry.rate?.toString() ?: "",
            notes = entry.notes,
            calculatedTotalWeight = entry.totalWeight,
            calculatedAmount = entry.amount
        )
        _uiState.update { it.copy(form = form) }
    }

    fun clearForm() {
        viewModelScope.launch {
            val rate = settingsDataStore.settingsFlow.first().defaultCoffeeRate
            val rateStr = if (rate > 0.0) String.format(java.util.Locale.US, "%.2f", rate) else ""
            _uiState.update { it.copy(form = SimpleCropFormState(rate = rateStr)) }
        }
    }

    fun dismissMessages() = _uiState.update { it.copy(form = it.form.copy(errorMessage = null, successMessage = null)) }

    fun saveEntry() {
        val form = _uiState.value.form
        val fresh = FormatUtils.parseDoubleOrNull(form.freshWeight) ?: 0.0
        val dry = FormatUtils.parseDoubleOrNull(form.dryWeight) ?: 0.0
        val total = fresh + dry
        val rate = FormatUtils.parseDoubleOrNull(form.rate)

        if (form.date <= 0L) {
            setError("ദയവായി ശരിയായ തീയതി തിരഞ്ഞെടുക്കുക.")
            return
        }
        if (total <= 0.0) {
            setError("തൂക്കം പൂജ്യത്തിൽ കൂടുതലായിരിക്കണം.")
            return
        }
        if (rate != null && rate < 0.0) {
            setError("നിരക്ക് പൂജ്യത്തിൽ കുറവാകരുത്.")
            return
        }

        val now = System.currentTimeMillis()
        val entry = CoffeeEntry(
            id = form.editingId ?: 0L,
            cropType = "COFFEE",
            date = form.date,
            plotName = form.plotName.trim(),
            freshWeight = fresh,
            dryWeight = dry,
            totalWeight = total,
            rate = rate,
            amount = rate?.let { total * it },
            notes = form.notes.trim(),
            createdAt = form.editingCreatedAt ?: now,
            updatedAt = now
        )

        viewModelScope.launch {
            try {
                if (form.editingId != null) {
                    repository.updateCoffee(entry)
                } else {
                    repository.insertCoffee(entry)
                }
                val defaultRate = settingsDataStore.settingsFlow.first().defaultCoffeeRate
                val rateStr = if (defaultRate > 0.0) String.format(java.util.Locale.US, "%.2f", defaultRate) else ""
                _uiState.update {
                    it.copy(
                        form = SimpleCropFormState(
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

    fun deleteEntry(entry: CoffeeEntry) {
        viewModelScope.launch {
            try {
                repository.deleteCoffee(entry)
                if (_uiState.value.form.editingId == entry.id) clearForm()
            } catch (e: Exception) {
                setError("ഡിലീറ്റ് ചെയ്യുന്നതിൽ പിശക്: ${e.localizedMessage ?: ""}")
            }
        }
    }

    private fun setError(message: String) {
        _uiState.update { it.copy(form = it.form.copy(errorMessage = message, successMessage = null)) }
    }
}
