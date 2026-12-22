package com.krishikanakku.app.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.krishikanakku.app.data.preferences.SettingsDataStore
import com.krishikanakku.app.data.repository.KrishiRepository
import com.krishikanakku.app.util.ExportUtils
import com.krishikanakku.app.util.FormatUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SettingsUiState(
    val rubberRateInput: String = "",
    val pepperRateInput: String = "",
    val coffeeRateInput: String = "",
    val language: String = "ml",
    val darkMode: Boolean = false,
    val message: String? = null
)

class SettingsViewModel(
    private val repository: KrishiRepository,
    private val settingsDataStore: SettingsDataStore
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            settingsDataStore.settingsFlow.collect { settings ->
                _uiState.update { current ->
                    current.copy(
                        rubberRateInput = current.rubberRateInput.ifBlank {
                            if (settings.defaultRubberRate > 0) settings.defaultRubberRate.toString() else ""
                        },
                        pepperRateInput = current.pepperRateInput.ifBlank {
                            if (settings.defaultPepperRate > 0) settings.defaultPepperRate.toString() else ""
                        },
                        coffeeRateInput = current.coffeeRateInput.ifBlank {
                            if (settings.defaultCoffeeRate > 0) settings.defaultCoffeeRate.toString() else ""
                        },
                        language = settings.language,
                        darkMode = settings.darkMode
                    )
                }
            }
        }
    }

    fun onRubberRateChange(v: String) = _uiState.update { it.copy(rubberRateInput = FormatUtils.sanitizeDecimalInput(v), message = null) }
    fun onPepperRateChange(v: String) = _uiState.update { it.copy(pepperRateInput = FormatUtils.sanitizeDecimalInput(v), message = null) }
    fun onCoffeeRateChange(v: String) = _uiState.update { it.copy(coffeeRateInput = FormatUtils.sanitizeDecimalInput(v), message = null) }
    fun onDarkModeToggle(enabled: Boolean) {
        viewModelScope.launch {
            settingsDataStore.setDarkMode(enabled)
        }
    }
    fun clearMessage() = _uiState.update { it.copy(message = null) }

    fun saveDefaultRates() {
        val state = _uiState.value
        val rubber = FormatUtils.parseDoubleOrNull(state.rubberRateInput) ?: 0.0
        val pepper = FormatUtils.parseDoubleOrNull(state.pepperRateInput) ?: 0.0
        val coffee = FormatUtils.parseDoubleOrNull(state.coffeeRateInput) ?: 0.0

        if (rubber < 0.0 || pepper < 0.0 || coffee < 0.0) {
            _uiState.update { it.copy(message = "നിരക്കുകൾ പൂജ്യത്തിൽ കുറവാകരുത്.") }
            return
        }

        viewModelScope.launch {
            settingsDataStore.saveDefaultRates(rubber, pepper, coffee)
            _uiState.update { it.copy(message = "ഡിഫോൾട്ട് നിരക്കുകൾ വിജയകരമായി സേവ് ചെയ്തു.") }
        }
    }

    fun backupData(context: Context) {
        viewModelScope.launch {
            val entries = repository.getAllUnifiedSnapshot()
            if (entries.isEmpty()) {
                _uiState.update { it.copy(message = "ബാക്കപ്പ് ചെയ്യാൻ രേഖകൾ ലഭ്യമല്ല.") }
                return@launch
            }
            val ok = ExportUtils.exportBackupJsonAndShare(context, entries)
            _uiState.update {
                it.copy(
                    message = if (ok) "ഡാറ്റ ബാക്കപ്പ് ഫയൽ തയ്യാറായി." else "ബാക്കപ്പ് ഉണ്ടാക്കുന്നതിൽ പിശക്."
                )
            }
        }
    }
}
