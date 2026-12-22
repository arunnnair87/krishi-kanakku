package com.krishikanakku.app.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.krishikanakku.app.data.model.CropType
import com.krishikanakku.app.ui.components.CropIconBadge
import com.krishikanakku.app.ui.components.DateFilterRow
import com.krishikanakku.app.ui.components.EmptyRecordsState
import com.krishikanakku.app.ui.components.LoadingState
import com.krishikanakku.app.ui.components.TotalsSummaryBanner
import com.krishikanakku.app.util.FormatUtils
import com.krishikanakku.app.viewmodel.HistoryViewModel

@Composable
fun HistoryScreen(viewModel: HistoryViewModel) {
    val state by viewModel.uiState.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Spacer(Modifier.height(14.dp))
            Text("എല്ലാ രേഖകളും", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = state.selectedCropFilter == null,
                    onClick = { viewModel.onCropFilterSelected(null) },
                    label = { Text("എല്ലാം") }
                )
                CropType.entries.forEach { crop ->
                    FilterChip(
                        selected = state.selectedCropFilter == crop,
                        onClick = { viewModel.onCropFilterSelected(crop) },
                        label = { Text(crop.labelMl) }
                    )
                }
            }

            DateFilterRow(
                startDate = state.filterStartDate,
                endDate = state.filterEndDate,
                onFilterChange = viewModel::onDateFilterSelected
            )

            TotalsSummaryBanner(totals = state.totals)
        }

        if (state.isLoading) {
            item { LoadingState() }
        } else if (state.errorMessage != null) {
            item {
                Text(state.errorMessage ?: "", color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(16.dp))
            }
        } else if (state.filteredEntries.isEmpty()) {
            item { EmptyRecordsState() }
        } else {
            items(
                items = state.filteredEntries,
                key = { "${it.cropType.name}_${it.id}" }
            ) { entry ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CropIconBadge(cropType = entry.cropType, sizeDp = 46)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${entry.cropType.labelMl} • ${FormatUtils.formatDateMalayalam(entry.date)}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            if (entry.plotName.isNotBlank()) {
                                Text(
                                    text = entry.plotName,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = "തൂക്കം: ${FormatUtils.formatIndianNumber(entry.totalWeight)} kg",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            entry.amount?.let { amt ->
                                Text(
                                    text = FormatUtils.formatIndianCurrency(amt),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(20.dp)) }
    }
}
