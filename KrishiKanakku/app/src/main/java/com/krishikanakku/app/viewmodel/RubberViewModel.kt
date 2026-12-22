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
import java.util.Locale
import kotlin.math.roundToInt

data class RubberFormState(
    val editingId: Long? = null,
    val editingCreatedAt: Long? = null,
    val customerName: String = "",
    val date: Long = System.currentTimeMillis(),
    val grossWeight: String = "",
    val tareWeight: String = "",
    val drcPercent: String = "",
    val rate: String = "",
    val notes: String = "",
    val attachmentPath: String? = null,
    // Live calculated values
    val latexWeight: Double = 0.0,
    val dryWeight: Double = 0.0,
    val totalAmount: Double = 0.0,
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
            val defaultRate = settingsDataStore.settingsFlow.first().defaultRubberRate
            if (defaultRate > 0.0 && _uiState.value.form.rate.isBlank()) {
                _uiState.update { state ->
                    val rateStr = if (defaultRate % 1.0 == 0.0) {
                        defaultRate.toInt().toString()
                    } else {
                        String.format(Locale.US, "%.2f", defaultRate)
                    }
                    state.copy(form = recalculate(state.form.copy(rate = rateStr)))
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
                        applyFilters(state.copy(isLoading = false, loadError = null, allEntries = entries))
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
            totalWeight = filtered.sumOf { it.dryRubberWeight },
            totalAmount = filtered.sumOf { it.amount ?: 0.0 }
        )
        return state.copy(filteredEntries = filtered, totals = totals)
    }

    private fun recalculate(form: RubberFormState): RubberFormState {
        val gross = FormatUtils.parseDoubleOrNull(form.grossWeight) ?: 0.0
        val tare = FormatUtils.parseDoubleOrNull(form.tareWeight) ?: 0.0
        val drc = FormatUtils.parseDoubleOrNull(form.drcPercent) ?: 0.0
        val rate = FormatUtils.parseDoubleOrNull(form.rate) ?: 0.0

        val latex = (gross - tare).coerceAtLeast(0.0)
        // Round Dry Weight to 1 decimal place: e.g. (209 * 29) / 100 = 60.61 -> 60.6
        val dryRaw = (latex * drc) / 100.0
        val dryRounded = (dryRaw * 10.0).roundToInt() / 10.0
        val amount = dryRounded * rate

        return form.copy(
            latexWeight = latex,
            dryWeight = dryRounded,
            totalAmount = amount,
            errorMessage = null,
            successMessage = null
        )
    }

    fun onCustomerNameChange(value: String) = _uiState.update {
        it.copy(form = it.form.copy(customerName = value, errorMessage = null, successMessage = null))
    }

    fun onDateChange(date: Long) = _uiState.update {
        it.copy(form = it.form.copy(date = date, errorMessage = null, successMessage = null))
    }

    fun onGrossWeightChange(value: String) = _uiState.update {
        it.copy(form = recalculate(it.form.copy(grossWeight = FormatUtils.sanitizeDecimalInput(value))))
    }

    fun onTareWeightChange(value: String) = _uiState.update {
        it.copy(form = recalculate(it.form.copy(tareWeight = FormatUtils.sanitizeDecimalInput(value))))
    }

    fun onDrcChange(value: String) = _uiState.update {
        it.copy(form = recalculate(it.form.copy(drcPercent = FormatUtils.sanitizeDecimalInput(value))))
    }

    fun onRateChange(value: String) = _uiState.update {
        it.copy(form = recalculate(it.form.copy(rate = FormatUtils.sanitizeDecimalInput(value))))
    }

    fun onAttachmentChange(path: String?) = _uiState.update { it.copy(form = it.form.copy(attachmentPath = path)) }

    fun onNotesChange(value: String) = _uiState.update {
        it.copy(form = it.form.copy(notes = value))
    }

    fun onSearchQueryChange(query: String) = _uiState.update {
        applyFilters(it.copy(searchQuery = query))
    }

    fun onDateFilterChange(start: Long?, end: Long?) = _uiState.update {
        applyFilters(it.copy(filterStartDate = start, filterEndDate = end))
    }

    fun startEditing(entry: RubberEntry) {
        val grossStr = if (entry.grossWeight > 0) FormatUtils.formatCleanNumber(entry.grossWeight).replace(",", "") else ""
        val tareStr = if (entry.tareWeight > 0) FormatUtils.formatCleanNumber(entry.tareWeight).replace(",", "") else ""
        val drcStr = if (entry.drcPercent > 0) FormatUtils.formatCleanNumber(entry.drcPercent).replace(",", "") else ""
        val rateStr = entry.rate?.let { FormatUtils.formatCleanNumber(it, 2).replace(",", "") } ?: ""

        val form = recalculate(
            RubberFormState(
                editingId = entry.id,
                editingCreatedAt = entry.createdAt,
                customerName = entry.plotName,
                date = entry.date,
                grossWeight = grossStr,
                tareWeight = tareStr,
                drcPercent = drcStr,
                rate = rateStr,
                notes = entry.notes,
                attachmentPath = entry.attachmentPath
            )
        )
        _uiState.update { it.copy(form = form) }
    }

    fun clearForm() {
        viewModelScope.launch {
            val defaultRate = settingsDataStore.settingsFlow.first().defaultRubberRate
            val rateStr = if (defaultRate > 0.0) {
                FormatUtils.formatCleanNumber(defaultRate, 2).replace(",", "")
            } else ""
            _uiState.update { it.copy(form = RubberFormState(rate = rateStr)) }
        }
    }

    fun saveEntry() {
        val form = _uiState.value.form
        val gross = FormatUtils.parseDoubleOrNull(form.grossWeight) ?: 0.0
        val tare = FormatUtils.parseDoubleOrNull(form.tareWeight) ?: 0.0
        val drc = FormatUtils.parseDoubleOrNull(form.drcPercent) ?: 0.0
        val rate = FormatUtils.parseDoubleOrNull(form.rate)

        if (form.customerName.isBlank()) {
            setError("ദയവായി പേര് / കസ്റ്റമർ പേര് നൽകുക.")
            return
        }
        if (form.date <= 0L) {
            setError("ദയവായി ശരിയായ തീയതി തിരഞ്ഞെടുക്കുക.")
            return
        }
        if (gross <= 0.0) {
            setError("ഗ്രോസ് തൂക്കം പൂജ്യത്തിൽ കൂടുതലായിരിക്കണം.")
            return
        }
        if (tare < 0.0 || tare >= gross) {
            setError("ടയർ (പാത്ര) തൂക്കം ഗ്രോസ് തൂക്കത്തിൽ കുറവായിരിക്കണം.")
            return
        }
        if (drc <= 0.0 || drc > 100.0) {
            setError("DRC ശതമാനം 0-ൽ കൂടുതൽ 100 വരെ മാത്രം നൽകുക.")
            return
        }
        if (rate != null && rate < 0.0) {
            setError("നിരക്ക് പൂജ്യത്തിൽ കുറവാകരുത്.")
            return
        }

        val latex = gross - tare
        val dryRounded = ((latex * drc) / 100.0 * 10.0).roundToInt() / 10.0
        val amount = rate?.let { dryRounded * it }
        val now = System.currentTimeMillis()

        val entry = RubberEntry(
            id = form.editingId ?: 0L,
            cropType = "RUBBER",
            date = form.date,
            plotName = form.customerName.trim(),
            freshWeight = latex,
            dryWeight = dryRounded,
            totalWeight = dryRounded,
            rate = rate,
            amount = amount,
            notes = form.notes.trim(),
            createdAt = form.editingCreatedAt ?: now,
            updatedAt = now,
            grossWeight = gross,
            tareWeight = tare,
            latexVolume = latex,
            drcPercent = drc,
            scrapWeight = 0.0,
            dryRubberWeight = dryRounded,
            tappingDays = 1,
            attachmentPath = form.attachmentPath
        )

        viewModelScope.launch {
            try {
                if (form.editingId != null) {
                    repository.updateRubber(entry)
                } else {
                    repository.insertRubber(entry)
                }
                val defaultRate = settingsDataStore.settingsFlow.first().defaultRubberRate
                val rateStr = if (defaultRate > 0.0) {
                    FormatUtils.formatCleanNumber(defaultRate, 2).replace(",", "")
                } else ""
                _uiState.update {
                    it.copy(
                        form = RubberFormState(
                            rate = rateStr,
                            successMessage = if (form.editingId != null) "രസീത് അപ്ഡേറ്റ് ചെയ്തു" else "രസീത് വിജയകരമായി സേവ് ചെയ്തു"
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
