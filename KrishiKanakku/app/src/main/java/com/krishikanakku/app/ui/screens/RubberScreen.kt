package com.krishikanakku.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.krishikanakku.app.data.entity.RubberEntry
import com.krishikanakku.app.ui.components.DateFilterRow
import com.krishikanakku.app.ui.components.DatePickerField
import com.krishikanakku.app.ui.components.DeleteConfirmationDialog
import com.krishikanakku.app.ui.components.EmptyRecordsState
import com.krishikanakku.app.ui.components.LoadingState
import com.krishikanakku.app.ui.components.NumericTextField
import com.krishikanakku.app.ui.components.RecordActionRow
import com.krishikanakku.app.ui.components.TotalsSummaryBanner
import com.krishikanakku.app.util.FormatUtils
import com.krishikanakku.app.viewmodel.RubberViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RubberScreen(
    viewModel: RubberViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val form = state.form
    var entryToDelete by remember { mutableStateOf<RubberEntry?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("റബ്ബർ കണക്ക്", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "തിരികെ")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = if (form.editingId != null) "റബ്ബർ രേഖ തിരുത്തുക" else "പുതിയ റബ്ബർ എൻട്രി",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )

                        DatePickerField(
                            label = "തീയതി",
                            timestamp = form.date,
                            onDateSelected = viewModel::onDateChange
                        )

                        OutlinedTextField(
                            value = form.plotName,
                            onValueChange = viewModel::onPlotNameChange,
                            label = { Text("തോട്ടം / ബ്ലോക്ക് പേര്") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        NumericTextField(
                            value = form.tappingDays,
                            onValueChange = viewModel::onTappingDaysChange,
                            label = "ടാപ്പിംഗ് ദിവസങ്ങൾ",
                            isDecimal = false
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            NumericTextField(
                                value = form.latexVolume,
                                onValueChange = viewModel::onLatexChange,
                                label = "ലാറ്റക്സ് (ലിറ്റർ)",
                                modifier = Modifier.weight(1f)
                            )
                            NumericTextField(
                                value = form.drcPercent,
                                onValueChange = viewModel::onDrcChange,
                                label = "DRC (%)",
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            NumericTextField(
                                value = form.scrapWeight,
                                onValueChange = viewModel::onScrapChange,
                                label = "സ്ക്രാപ്പ് (കിലോ)",
                                modifier = Modifier.weight(1f)
                            )
                            NumericTextField(
                                value = form.dryRubberWeight,
                                onValueChange = viewModel::onDryRubberManualChange,
                                label = "ഡ്രൈ റബ്ബർ (കിലോ)",
                                supportingText = "മാനുവലായി തിരുത്താം",
                                modifier = Modifier.weight(1f)
                            )
                        }

                        NumericTextField(
                            value = form.rate,
                            onValueChange = viewModel::onRateChange,
                            label = "കിലോയ്ക്കുള്ള നിരക്ക് (₹)"
                        )

                        // Calculated total readout
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("മൊത്തം തുക", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = form.calculatedAmount?.let { FormatUtils.formatIndianCurrency(it) } ?: "—",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }

                        OutlinedTextField(
                            value = form.notes,
                            onValueChange = viewModel::onNotesChange,
                            label = { Text("കുറിപ്പ്") },
                            minLines = 2,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        form.errorMessage?.let { msg ->
                            Text(
                                text = msg,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        form.successMessage?.let { msg ->
                            Text(
                                text = msg,
                                color = MaterialTheme.colorScheme.primary,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = viewModel::saveEntry,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text(if (form.editingId != null) "അപ്ഡേറ്റ് ചെയ്യുക" else "സേവ് ചെയ്യുക")
                            }
                            OutlinedButton(
                                onClick = viewModel::clearForm,
                                modifier = Modifier.height(52.dp),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text("ക്ലിയർ")
                            }
                        }
                    }
                }
            }

            item {
                Spacer(Modifier.height(4.dp))
                TotalsSummaryBanner(totals = state.totals)
            }

            item {
                Text(
                    text = "സേവ് ചെയ്ത രേഖകൾ",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(top = 6.dp)
                )
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = viewModel::onSearchQueryChange,
                    label = { Text("തോട്ടം അല്ലെങ്കിൽ കുറിപ്പ് തിരയുക…") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                DateFilterRow(
                    startDate = state.filterStartDate,
                    endDate = state.filterEndDate,
                    onFilterChange = viewModel::onDateFilterChange
                )
            }

            if (state.isLoading) {
                item { LoadingState() }
            } else if (state.loadError != null) {
                item {
                    Text(
                        text = state.loadError ?: "",
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else if (state.filteredEntries.isEmpty()) {
                item { EmptyRecordsState() }
            } else {
                items(state.filteredEntries, key = { it.id }) { entry ->
                    RubberEntryCard(
                        entry = entry,
                        onEdit = { viewModel.startEditing(entry) },
                        onDelete = { entryToDelete = entry }
                    )
                }
            }

            item { Spacer(Modifier.height(24.dp)) }
        }
    }

    entryToDelete?.let { target ->
        DeleteConfirmationDialog(
            onConfirm = {
                viewModel.deleteEntry(target)
                entryToDelete = null
            },
            onDismiss = { entryToDelete = null }
        )
    }
}

@Composable
private fun RubberEntryCard(
    entry: RubberEntry,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = FormatUtils.formatDateMalayalam(entry.date),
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
                }
                RecordActionRow(onEdit = onEdit, onDelete = onDelete)
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = "ഡ്രൈ റബ്ബർ: ${FormatUtils.formatIndianNumber(entry.dryRubberWeight)} kg | സ്ക്രാപ്പ്: ${FormatUtils.formatIndianNumber(entry.scrapWeight)} kg | ആകെ: ${FormatUtils.formatIndianNumber(entry.totalWeight)} kg",
                style = MaterialTheme.typography.bodyMedium
            )
            if (entry.latexVolume > 0.0 || entry.drcPercent > 0.0) {
                Text(
                    text = "ലാറ്റക്സ്: ${FormatUtils.formatIndianNumber(entry.latexVolume)} L | DRC: ${FormatUtils.formatIndianNumber(entry.drcPercent)}% | ടാപ്പിംഗ്: ${entry.tappingDays} ദിവസം",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            entry.amount?.let { amt ->
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "തുക: ${FormatUtils.formatIndianCurrency(amt)}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            if (entry.notes.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = entry.notes,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
