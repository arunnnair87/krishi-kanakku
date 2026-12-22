package com.krishikanakku.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.krishikanakku.app.data.preferences.SettingsDataStore
import com.krishikanakku.app.data.repository.KrishiRepository

class KrishiViewModelFactory(
    private val repository: KrishiRepository,
    private val settingsDataStore: SettingsDataStore
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(HomeViewModel::class.java) -> HomeViewModel(repository) as T
            modelClass.isAssignableFrom(RubberViewModel::class.java) -> RubberViewModel(repository, settingsDataStore) as T
            modelClass.isAssignableFrom(PepperViewModel::class.java) -> PepperViewModel(repository, settingsDataStore) as T
            modelClass.isAssignableFrom(CoffeeViewModel::class.java) -> CoffeeViewModel(repository, settingsDataStore) as T
            modelClass.isAssignableFrom(HistoryViewModel::class.java) -> HistoryViewModel(repository) as T
            modelClass.isAssignableFrom(ReportsViewModel::class.java) -> ReportsViewModel(repository) as T
            modelClass.isAssignableFrom(SettingsViewModel::class.java) -> SettingsViewModel(repository, settingsDataStore) as T
            modelClass.isAssignableFrom(MonthlyViewModel::class.java) -> MonthlyViewModel(repository) as T
            modelClass.isAssignableFrom(AdminViewModel::class.java) -> AdminViewModel(repository) as T
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
