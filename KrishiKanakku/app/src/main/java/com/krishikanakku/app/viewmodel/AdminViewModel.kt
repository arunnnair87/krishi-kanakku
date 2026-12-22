package com.krishikanakku.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.krishikanakku.app.data.entity.AdminCategory
import com.krishikanakku.app.data.entity.CustomItem
import com.krishikanakku.app.data.repository.KrishiRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AdminUiState(
    val selectedCategory: AdminCategory = AdminCategory.PLOT,
    val nameInput: String = "",
    val detailsInput: String = "",
    val items: List<CustomItem> = emptyList(),
    val message: String? = null,
    val isLoading: Boolean = true
)

class AdminViewModel(private val repository: KrishiRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminUiState())
    val uiState: StateFlow<AdminUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.getAllCustomItems()
                .catch { e ->
                    _uiState.update { it.copy(isLoading = false, message = "ലോഡ് ചെയ്യാനായില്ല: ${e.localizedMessage ?: ""}") }
                }
                .collect { list ->
                    _uiState.update { it.copy(isLoading = false, items = list) }
                }
        }
    }

    fun selectCategory(category: AdminCategory) = _uiState.update { it.copy(selectedCategory = category, message = null) }
    fun onNameChange(v: String) = _uiState.update { it.copy(nameInput = v, message = null) }
    fun onDetailsChange(v: String) = _uiState.update { it.copy(detailsInput = v, message = null) }

    fun addItem() {
        val state = _uiState.value
        val name = state.nameInput.trim()
        if (name.isBlank()) {
            _uiState.update { it.copy(message = "ദയവായി പേര് നൽകുക.") }
            return
        }
        viewModelScope.launch {
            repository.insertCustomItem(
                CustomItem(
                    category = state.selectedCategory.name,
                    name = name,
                    details = state.detailsInput.trim()
                )
            )
            _uiState.update {
                it.copy(
                    nameInput = "",
                    detailsInput = "",
                    message = "${state.selectedCategory.labelMl} ചേർത്തു."
                )
            }
        }
    }

    fun deleteItem(item: CustomItem) {
        viewModelScope.launch {
            repository.deleteCustomItem(item)
            _uiState.update { it.copy(message = "ഒഴിവാക്കി.") }
        }
    }
}
