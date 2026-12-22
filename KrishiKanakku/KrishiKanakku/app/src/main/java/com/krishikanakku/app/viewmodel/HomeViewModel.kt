package com.krishikanakku.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.krishikanakku.app.data.entity.CoffeeEntry
import com.krishikanakku.app.data.entity.PepperEntry
import com.krishikanakku.app.data.entity.RubberEntry
import com.krishikanakku.app.data.repository.KrishiRepository
import com.krishikanakku.app.util.FormatUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

data class HomeUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val latestRubber: RubberEntry? = null,
    val latestPepper: PepperEntry? = null,
    val latestCoffee: CoffeeEntry? = null,
    val todayTotalAmount: Double = 0.0,
    val monthTotalAmount: Double = 0.0,
    val totalEntries: Int = 0
)

class HomeViewModel(private val repository: KrishiRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadHomeData()
    }

    private fun loadHomeData() {
        viewModelScope.launch {
            val (todayStart, todayEnd) = FormatUtils.getTodayRange()
            val (monthStart, monthEnd) = FormatUtils.getThisMonthRange()

            combine(
                repository.getAllRubber(),
                repository.getAllPepper(),
                repository.getAllCoffee()
            ) { rubberList, pepperList, coffeeList ->
                val todayRubber = rubberList.filter { it.date in todayStart..todayEnd }.sumOf { it.amount ?: 0.0 }
                val todayPepper = pepperList.filter { it.date in todayStart..todayEnd }.sumOf { it.amount ?: 0.0 }
                val todayCoffee = coffeeList.filter { it.date in todayStart..todayEnd }.sumOf { it.amount ?: 0.0 }

                val monthRubber = rubberList.filter { it.date in monthStart..monthEnd }.sumOf { it.amount ?: 0.0 }
                val monthPepper = pepperList.filter { it.date in monthStart..monthEnd }.sumOf { it.amount ?: 0.0 }
                val monthCoffee = coffeeList.filter { it.date in monthStart..monthEnd }.sumOf { it.amount ?: 0.0 }

                HomeUiState(
                    isLoading = false,
                    errorMessage = null,
                    latestRubber = rubberList.firstOrNull(),
                    latestPepper = pepperList.firstOrNull(),
                    latestCoffee = coffeeList.firstOrNull(),
                    todayTotalAmount = todayRubber + todayPepper + todayCoffee,
                    monthTotalAmount = monthRubber + monthPepper + monthCoffee,
                    totalEntries = rubberList.size + pepperList.size + coffeeList.size
                )
            }
                .catch { e ->
                    _uiState.value = HomeUiState(
                        isLoading = false,
                        errorMessage = "ഡാറ്റ ലോഡ് ചെയ്യുന്നതിൽ പിശക്: ${e.localizedMessage ?: "അജ്ഞാത പിശക്"}"
                    )
                }
                .collect { state ->
                    _uiState.value = state
                }
        }
    }
}
