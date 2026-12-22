package com.krishikanakku.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.krishikanakku.app.data.entity.CoffeeEntry
import com.krishikanakku.app.data.entity.PepperEntry
import com.krishikanakku.app.data.entity.RubberEntry
import com.krishikanakku.app.data.model.CropType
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
    val rubberTotalAmount: Double = 0.0,
    val pepperTotalAmount: Double = 0.0,
    val coffeeTotalAmount: Double = 0.0,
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
                repository.getAllCoffee(),
                repository.getAllMonthly()
            ) { rubberList, pepperList, coffeeList, monthlyList ->
                val monthlyRubber = monthlyList.filter { CropType.fromName(it.cropType) == CropType.RUBBER }
                val monthlyPepper = monthlyList.filter { CropType.fromName(it.cropType) == CropType.PEPPER }
                val monthlyCoffee = monthlyList.filter { CropType.fromName(it.cropType) == CropType.COFFEE }

                val todayAmount =
                    rubberList.filter { it.date in todayStart..todayEnd }.sumOf { it.amount ?: 0.0 } +
                        pepperList.filter { it.date in todayStart..todayEnd }.sumOf { it.amount ?: 0.0 } +
                        coffeeList.filter { it.date in todayStart..todayEnd }.sumOf { it.amount ?: 0.0 } +
                        monthlyList.filter { it.date in todayStart..todayEnd }.sumOf { it.amount }

                val monthAmount =
                    rubberList.filter { it.date in monthStart..monthEnd }.sumOf { it.amount ?: 0.0 } +
                        pepperList.filter { it.date in monthStart..monthEnd }.sumOf { it.amount ?: 0.0 } +
                        coffeeList.filter { it.date in monthStart..monthEnd }.sumOf { it.amount ?: 0.0 } +
                        monthlyList.filter { it.date in monthStart..monthEnd }.sumOf { it.amount }

                HomeUiState(
                    isLoading = false,
                    errorMessage = null,
                    latestRubber = rubberList.firstOrNull(),
                    latestPepper = pepperList.firstOrNull(),
                    latestCoffee = coffeeList.firstOrNull(),
                    rubberTotalAmount = rubberList.sumOf { it.amount ?: 0.0 } + monthlyRubber.sumOf { it.amount },
                    pepperTotalAmount = pepperList.sumOf { it.amount ?: 0.0 } + monthlyPepper.sumOf { it.amount },
                    coffeeTotalAmount = coffeeList.sumOf { it.amount ?: 0.0 } + monthlyCoffee.sumOf { it.amount },
                    todayTotalAmount = todayAmount,
                    monthTotalAmount = monthAmount,
                    totalEntries = rubberList.size + pepperList.size + coffeeList.size + monthlyList.size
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
