package com.krishikanakku.app.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Visibility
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
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.krishikanakku.app.data.entity.RubberEntry
import com.krishikanakku.app.ui.components.AttachmentPickerRow
import com.krishikanakku.app.ui.components.AttachmentViewerDialog
import com.krishikanakku.app.ui.components.DateFilterRow
import com.krishikanakku.app.ui.components.DatePickerField
import com.krishikanakku.app.ui.components.DeleteConfirmationDialog
import com.krishikanakku.app.ui.components.EmptyRecordsState
import com.krishikanakku.app.ui.components.LoadingState
import com.krishikanakku.app.ui.components.NumericTextField
import com.krishikanakku.app.ui.components.RecordActionRow
import com.krishikanakku.app.ui.components.TotalsSummaryBanner
import com.krishikanakku.app.util.AttachmentUtils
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
    val context = LocalContext.current
    var entryToDelete by remember { mutableStateOf<RubberEntry?>(null) }
    var viewingFilePath by remember { mutableStateOf<String?>(null) }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let {
            val savedPath = AttachmentUtils.copyUriToInternalStorage(context, it)
            if (savedPath != null) {
                viewModel.onAttachmentChange(savedPath)
            }
        }
    }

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
                            label = "തീയതി & സമയം (${FormatUtils.formatDateTimeReceipt(form.date)})",
                            timestamp = form.date,
                            onDateSelected = viewModel::onDateChange
                        )

                        OutlinedTextField(
                            value = form.customerName,
                            onValueChange = viewModel::onCustomerNameChange,
                            label = { Text("തോട്ടം / ബ്ലോക്ക് പേര്") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            NumericTextField(
                                value = form.grossWeight,
                                onValueChange = viewModel::onGrossWeightChange,
                                label = "ഗ്രോസ് തൂക്കം (kg)",
                                modifier = Modifier.weight(1f)
                            )
                            NumericTextField(
                                value = form.barrelWeight,
                                onValueChange = viewModel::onBarrelWeightChange,
                                label = "ബാരൽ തൂക്കം (kg)",
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            NumericTextField(
                                value = form.drcPercent,
                                onValueChange = viewModel::onDrcChange,
                                label = "DRC (%)",
                                modifier = Modifier.weight(1f)
                            )
                            NumericTextField(
                                value = form.rate,
                                onValueChange = viewModel::onRateChange,
                                label = "നിരക്ക് (₹/kg)",
                                modifier = Modifier.weight(1f)
                            )
                        }

                        // Simple inline calculated summary (no paper receipt card at top)
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("ലാറ്റക്സ് തൂക്കം:", style = MaterialTheme.typography.bodyMedium)
                                    Text("${FormatUtils.formatCleanNumber(form.latexWeight)} kg", fontWeight = FontWeight.SemiBold)
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("ഡ്രൈ റബ്ബർ തൂക്കം:", style = MaterialTheme.typography.bodyMedium)
                                    Text("${FormatUtils.formatCleanNumber(form.dryWeight, 1)} kg", fontWeight = FontWeight.SemiBold)
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("മൊത്തം തുക:", style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = FormatUtils.formatIndianCurrencyClean(form.totalAmount),
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }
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

                        AttachmentPickerRow(
                            attachmentPath = form.attachmentPath,
                            onPickFile = { filePickerLauncher.launch(arrayOf("image/*", "application/pdf", "*/*")) },
                            onRemove = { viewModel.onAttachmentChange(null) },
                            onView = { viewingFilePath = it }
                        )

                        form.errorMessage?.let { msg ->
                            Text(msg, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                        }
                        form.successMessage?.let { msg ->
                            Text(msg, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = viewModel::saveEntry,
                                modifier = Modifier.weight(1f).height(52.dp),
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

            item { TotalsSummaryBanner(totals = state.totals) }

            item {
                Text("സേവ് ചെയ്ത രേഖകൾ", style = MaterialTheme.typography.titleLarge)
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
                DateFilterRow(state.filterStartDate, state.filterEndDate, viewModel::onDateFilterChange)
            }

            if (state.isLoading) {
                item { LoadingState() }
            } else if (state.loadError != null) {
                item { Text(state.loadError ?: "", color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(16.dp)) }
            } else if (state.filteredEntries.isEmpty()) {
                item { EmptyRecordsState() }
            } else {
                items(state.filteredEntries, key = { it.id }) { entry ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(FormatUtils.formatDateTimeMalayalam(entry.date), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    if (entry.plotName.isNotBlank()) {
                                        Text(entry.plotName, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                RecordActionRow(
                                    onEdit = { viewModel.startEditing(entry) },
                                    onDelete = { entryToDelete = entry }
                                )
                            }
                            Text(
                                text = "ഗ്രോസ്: ${FormatUtils.formatCleanNumber(entry.grossWeight)} kg | ബാരൽ: ${FormatUtils.formatCleanNumber(entry.barrelWeight)} kg | ലാറ്റക്സ്: ${FormatUtils.formatCleanNumber(entry.latexVolume)} kg",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = "DRC: ${FormatUtils.formatCleanNumber(entry.drcPercent)}% | ഡ്രൈ റബ്ബർ: ${FormatUtils.formatCleanNumber(entry.dryRubberWeight, 1)} kg",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            entry.amount?.let { amt ->
                                Text(
                                    text = "മൊത്തം തുക: ${FormatUtils.formatIndianCurrencyClean(amt)}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            if (entry.notes.isNotBlank()) {
                                Text(entry.notes, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (!entry.attachmentPath.isNullOrBlank()) {
                                TextButton(onClick = { viewingFilePath = entry.attachmentPath }) {
                                    Icon(Icons.Rounded.Visibility, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("ഫയൽ കാണുക")
                                }
                            }
                        }
                    }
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

    viewingFilePath?.let { path ->
        AttachmentViewerDialog(filePath = path, onDismiss = { viewingFilePath = null })
    }
}
