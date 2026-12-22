package com.krishikanakku.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.krishikanakku.app.data.entity.MonthlyEntry
import com.krishikanakku.app.data.model.CropType
import com.krishikanakku.app.data.repository.KrishiRepository
import com.krishikanakku.app.util.FormatUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class MonthlyFormState(
    val editingId: Long? = null,
    val editingCreatedAt: Long? = null,
    val date: Long = System.currentTimeMillis(), // Date & Time
    val monthYear: String = SimpleDateFormat("yyyy-MM", Locale.US).format(Date()),
    val cropType: CropType = CropType.RUBBER,
    val estateName: String = "",
    val amount: String = "",
    val notes: String = "",
    val attachmentPath: String? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

data class MonthlyUiState(
    val isLoading: Boolean = true,
    val loadError: String? = null,
    val form: MonthlyFormState = MonthlyFormState(),
    val entries: List<MonthlyEntry> = emptyList(),
    val rubberTotal: Double = 0.0,
    val pepperTotal: Double = 0.0,
    val coffeeTotal: Double = 0.0,
    val totalAmount: Double = 0.0
)

class MonthlyViewModel(private val repository: KrishiRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(MonthlyUiState())
    val uiState: StateFlow<MonthlyUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.getAllMonthly()
                .catch { e ->
                    _uiState.update {
                        it.copy(isLoading = false, loadError = "മാസക്കണക്ക് ലോഡ് ചെയ്യാനായില്ല: ${e.localizedMessage ?: ""}")
                    }
                }
                .collect { list ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            loadError = null,
                            entries = list,
                            rubberTotal = list.filter { e -> CropType.fromName(e.cropType) == CropType.RUBBER }.sumOf { e -> e.amount },
                            pepperTotal = list.filter { e -> CropType.fromName(e.cropType) == CropType.PEPPER }.sumOf { e -> e.amount },
                            coffeeTotal = list.filter { e -> CropType.fromName(e.cropType) == CropType.COFFEE }.sumOf { e -> e.amount },
                            totalAmount = list.sumOf { e -> e.amount }
                        )
                    }
                }
        }
    }

    fun onDateChange(dateMillis: Long) = _uiState.update {
        val monthStr = SimpleDateFormat("yyyy-MM", Locale.US).format(Date(dateMillis))
        it.copy(form = it.form.copy(date = dateMillis, monthYear = monthStr, errorMessage = null, successMessage = null))
    }

    fun onCropTypeChange(crop: CropType) = _uiState.update {
        it.copy(form = it.form.copy(cropType = crop, errorMessage = null, successMessage = null))
    }

    fun onEstateNameChange(v: String) = _uiState.update {
        it.copy(form = it.form.copy(estateName = v, errorMessage = null, successMessage = null))
    }

    fun onAmountChange(v: String) = _uiState.update {
        it.copy(form = it.form.copy(amount = FormatUtils.sanitizeDecimalInput(v), errorMessage = null, successMessage = null))
    }

    fun onNotesChange(v: String) = _uiState.update {
        it.copy(form = it.form.copy(notes = v))
    }

    fun onAttachmentChange(path: String?) = _uiState.update {
        it.copy(form = it.form.copy(attachmentPath = path))
    }

    fun startEditing(entry: MonthlyEntry) {
        _uiState.update {
            it.copy(
                form = MonthlyFormState(
                    editingId = entry.id,
                    editingCreatedAt = entry.createdAt,
                    date = entry.date,
                    monthYear = entry.monthYear,
                    cropType = CropType.fromName(entry.cropType),
                    estateName = entry.estateName,
                    amount = FormatUtils.formatCleanNumber(entry.amount, 2).replace(",", ""),
                    notes = entry.notes,
                    attachmentPath = entry.attachmentPath
                )
            )
        }
    }

    fun clearForm() = _uiState.update { it.copy(form = MonthlyFormState()) }

    fun saveEntry() {
        val form = _uiState.value.form
        val amount = FormatUtils.parseDoubleOrNull(form.amount) ?: 0.0

        if (form.estateName.isBlank()) {
            _uiState.update { it.copy(form = it.form.copy(errorMessage = "ദയവായി തോട്ടത്തിന്റെ പേര് നൽകുക.")) }
            return
        }
        if (amount <= 0.0) {
            _uiState.update { it.copy(form = it.form.copy(errorMessage = "തുക പൂജ്യത്തിൽ കൂടുതലായിരിക്കണം.")) }
            return
        }

        val now = System.currentTimeMillis()
        val entry = MonthlyEntry(
            id = form.editingId ?: 0L,
            monthYear = form.monthYear,
            date = form.date,
            cropType = form.cropType.name,
            estateName = form.estateName.trim(),
            amount = amount,
            notes = form.notes.trim(),
            attachmentPath = form.attachmentPath,
            createdAt = form.editingCreatedAt ?: now,
            updatedAt = now
        )

        viewModelScope.launch {
            try {
                if (form.editingId != null) repository.updateMonthly(entry)
                else repository.insertMonthly(entry)
                _uiState.update {
                    it.copy(
                        form = MonthlyFormState(
                            cropType = form.cropType,
                            successMessage = if (form.editingId != null) "രേഖ അപ്ഡേറ്റ് ചെയ്തു" else "${form.cropType.labelMl} തുക സേവ് ചെയ്തു"
                        )
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(form = it.form.copy(errorMessage = "സേവ് ചെയ്യുന്നതിൽ പിശക്: ${e.localizedMessage ?: ""}")) }
            }
        }
    }

    fun deleteEntry(entry: MonthlyEntry) {
        viewModelScope.launch {
            repository.deleteMonthly(entry)
            if (_uiState.value.form.editingId == entry.id) clearForm()
        }
    }
}
