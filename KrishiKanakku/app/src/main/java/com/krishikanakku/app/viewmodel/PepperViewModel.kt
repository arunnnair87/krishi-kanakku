package com.krishikanakku.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.krishikanakku.app.data.entity.PepperEntry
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

data class SimpleCropFormState(
    val editingId: Long? = null,
    val editingCreatedAt: Long? = null,
    val date: Long = System.currentTimeMillis(),
    val plotName: String = "",
    val freshWeight: String = "",
    val dryWeight: String = "",
    val rate: String = "",
    val amount: String = "", // Directly editable manual total amount
    val notes: String = "",
    val attachmentPath: String? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

data class PepperUiState(
    val isLoading: Boolean = true,
    val loadError: String? = null,
    val form: SimpleCropFormState = SimpleCropFormState(),
    val allEntries: List<PepperEntry> = emptyList(),
    val filteredEntries: List<PepperEntry> = emptyList(),
    val totals: CropTotals = CropTotals(),
    val searchQuery: String = "",
    val filterStartDate: Long? = null,
    val filterEndDate: Long? = null
)

class PepperViewModel(
    private val repository: KrishiRepository,
    private val settingsDataStore: SettingsDataStore
) : ViewModel() {

    private val _uiState = MutableStateFlow(PepperUiState())
    val uiState: StateFlow<PepperUiState> = _uiState.asStateFlow()

    init {
        loadDefaultRate()
        observeEntries()
    }

    private fun loadDefaultRate() {
        viewModelScope.launch {
            val rate = settingsDataStore.settingsFlow.first().defaultPepperRate
            if (rate > 0.0 && _uiState.value.form.rate.isBlank()) {
                _uiState.update { state ->
                    state.copy(form = state.form.copy(rate = FormatUtils.formatCleanNumber(rate, 2).replace(",", "")))
                }
            }
        }
    }

    private fun observeEntries() {
        viewModelScope.launch {
            repository.getAllPepper()
                .catch { e ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            loadError = "കുരുമുളക് രേഖകൾ ലോഡ് ചെയ്യാനായില്ല: ${e.localizedMessage ?: ""}"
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

    private fun applyFilters(state: PepperUiState): PepperUiState {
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
                totalWeight = filtered.sumOf { if (it.dryWeight > 0) it.dryWeight else it.freshWeight },
                totalAmount = filtered.sumOf { it.amount ?: 0.0 }
            )
        )
    }

    fun onDateChange(date: Long) = _uiState.update { it.copy(form = it.form.copy(date = date, errorMessage = null, successMessage = null)) }
    fun onPlotNameChange(v: String) = _uiState.update { it.copy(form = it.form.copy(plotName = v, errorMessage = null, successMessage = null)) }
    fun onFreshWeightChange(v: String) = _uiState.update { it.copy(form = it.form.copy(freshWeight = FormatUtils.sanitizeDecimalInput(v), errorMessage = null, successMessage = null)) }
    fun onDryWeightChange(v: String) = _uiState.update { it.copy(form = it.form.copy(dryWeight = FormatUtils.sanitizeDecimalInput(v), errorMessage = null, successMessage = null)) }
    fun onRateChange(v: String) = _uiState.update { it.copy(form = it.form.copy(rate = FormatUtils.sanitizeDecimalInput(v), errorMessage = null, successMessage = null)) }
    fun onAmountChange(v: String) = _uiState.update { it.copy(form = it.form.copy(amount = FormatUtils.sanitizeDecimalInput(v), errorMessage = null, successMessage = null)) }
    fun onNotesChange(v: String) = _uiState.update { it.copy(form = it.form.copy(notes = v)) }
    fun onAttachmentChange(path: String?) = _uiState.update { it.copy(form = it.form.copy(attachmentPath = path)) }
    fun onSearchQueryChange(q: String) = _uiState.update { applyFilters(it.copy(searchQuery = q)) }
    fun onDateFilterChange(start: Long?, end: Long?) = _uiState.update {
        applyFilters(it.copy(filterStartDate = start, filterEndDate = end))
    }

    fun startEditing(entry: PepperEntry) {
        _uiState.update {
            it.copy(
                form = SimpleCropFormState(
                    editingId = entry.id,
                    editingCreatedAt = entry.createdAt,
                    date = entry.date,
                    plotName = entry.plotName,
                    freshWeight = if (entry.freshWeight > 0) FormatUtils.formatCleanNumber(entry.freshWeight, 2).replace(",", "") else "",
                    dryWeight = if (entry.dryWeight > 0) FormatUtils.formatCleanNumber(entry.dryWeight, 2).replace(",", "") else "",
                    rate = entry.rate?.let { r -> FormatUtils.formatCleanNumber(r, 2).replace(",", "") } ?: "",
                    amount = entry.amount?.let { a -> FormatUtils.formatCleanNumber(a, 2).replace(",", "") } ?: "",
                    notes = entry.notes,
                    attachmentPath = entry.attachmentPath
                )
            )
        }
    }

    fun clearForm() {
        viewModelScope.launch {
            val rate = settingsDataStore.settingsFlow.first().defaultPepperRate
            val rateStr = if (rate > 0.0) FormatUtils.formatCleanNumber(rate, 2).replace(",", "") else ""
            _uiState.update { it.copy(form = SimpleCropFormState(rate = rateStr)) }
        }
    }

    fun saveEntry() {
        val form = _uiState.value.form
        val fresh = FormatUtils.parseDoubleOrNull(form.freshWeight) ?: 0.0
        val dry = FormatUtils.parseDoubleOrNull(form.dryWeight) ?: 0.0
        val rate = FormatUtils.parseDoubleOrNull(form.rate)
        val amount = FormatUtils.parseDoubleOrNull(form.amount)

        if (form.date <= 0L) {
            setError("ദയവായി ശരിയായ തീയതി തിരഞ്ഞെടുക്കുക.")
            return
        }
        if (fresh <= 0.0 && dry <= 0.0) {
            setError("പച്ച അല്ലെങ്കിൽ ഉണക്കിയ കുരുമുളക് തൂക്കം നൽകുക.")
            return
        }
        if (rate != null && rate < 0.0) {
            setError("നിരക്ക് പൂജ്യത്തിൽ കുറവാകരുത്.")
            return
        }
        if (amount != null && amount < 0.0) {
            setError("തുക പൂജ്യത്തിൽ കുറവാകരുത്.")
            return
        }

        val now = System.currentTimeMillis()
        val entry = PepperEntry(
            id = form.editingId ?: 0L,
            cropType = "PEPPER",
            date = form.date,
            plotName = form.plotName.trim(),
            freshWeight = fresh,
            dryWeight = dry,
            totalWeight = if (dry > 0.0) dry else fresh,
            rate = rate,
            amount = amount,
            notes = form.notes.trim(),
            createdAt = form.editingCreatedAt ?: now,
            updatedAt = now,
            attachmentPath = form.attachmentPath
        )

        viewModelScope.launch {
            try {
                if (form.editingId != null) {
                    repository.updatePepper(entry)
                } else {
                    repository.insertPepper(entry)
                }
                val defaultRate = settingsDataStore.settingsFlow.first().defaultPepperRate
                val rateStr = if (defaultRate > 0.0) FormatUtils.formatCleanNumber(defaultRate, 2).replace(",", "") else ""
                _uiState.update {
                    it.copy(
                        form = SimpleCropFormState(
                            rate = rateStr,
                            successMessage = if (form.editingId != null) "രേഖ അപ്ഡേറ്റ് ചെയ്തു" else "രേഖ വിജയകരമായി സേവ് ചെയ്തു"
                        )
                    )
                }
            } catch (e: Exception) {
                setError("സേവ് ചെയ്യുന്നതിൽ പിശക്: ${e.localizedMessage ?: ""}")
            }
        }
    }

    fun deleteEntry(entry: PepperEntry) {
        viewModelScope.launch {
            try {
                repository.deletePepper(entry)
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
