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
import com.krishikanakku.app.data.entity.PepperEntry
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
import com.krishikanakku.app.viewmodel.PepperViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PepperScreen(
    viewModel: PepperViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val form = state.form
    val context = LocalContext.current
    var entryToDelete by remember { mutableStateOf<PepperEntry?>(null) }
    var viewingFilePath by remember { mutableStateOf<String?>(null) }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let {
            val savedPath = AttachmentUtils.copyUriToInternalStorage(context, it)
            if (savedPath != null) viewModel.onAttachmentChange(savedPath)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("കുരുമുളക് കണക്ക്", style = MaterialTheme.typography.titleLarge) },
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
                            text = if (form.editingId != null) "കുരുമുളക് രേഖ തിരുത്തുക" else "പുതിയ കുരുമുളക് എൻട്രി",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )

                        DatePickerField(label = "തീയതി", timestamp = form.date, onDateSelected = viewModel::onDateChange)

                        OutlinedTextField(
                            value = form.plotName,
                            onValueChange = viewModel::onPlotNameChange,
                            label = { Text("തോട്ടം / ബ്ലോക്ക്") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        NumericTextField(
                            value = form.freshWeight,
                            onValueChange = viewModel::onFreshWeightChange,
                            label = "പച്ച കുരുമുളക് തൂക്കം (കിലോ)",
                            supportingText = "ആദ്യം പറിച്ച പച്ച തൂക്കം"
                        )

                        NumericTextField(
                            value = form.dryWeight,
                            onValueChange = viewModel::onDryWeightChange,
                            label = "ഉണങ്ങിയതിനു ശേഷമുള്ള തൂക്കം (കിലോ)",
                            supportingText = "അതേ കുരുമുളക് ഉണങ്ങിയപ്പോൾ കിട്ടിയ തൂക്കം"
                        )

                        NumericTextField(
                            value = form.rate,
                            onValueChange = viewModel::onRateChange,
                            label = "ഒരു കിലോയ്ക്കുള്ള നിരക്ക് (₹)",
                            supportingText = "ഉണക്ക കുരുമുളകിന്റെ നിരക്ക്"
                        )

                        NumericTextField(
                            value = form.amount,
                            onValueChange = viewModel::onAmountChange,
                            label = "മൊത്തം തുക (₹)",
                            supportingText = "നേരിട്ട് തുക നൽകാം"
                        )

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

                        form.errorMessage?.let {
                            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                        }
                        form.successMessage?.let {
                            Text(it, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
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
            } else if (state.filteredEntries.isEmpty()) {
                item { EmptyRecordsState() }
            } else {
                items(state.filteredEntries, key = { it.id }) { entry ->
                    SimpleCropEntryCard(
                        date = entry.date,
                        plotName = entry.plotName,
                        freshWeight = entry.freshWeight,
                        dryWeight = entry.dryWeight,
                        rate = entry.rate,
                        amount = entry.amount,
                        notes = entry.notes,
                        attachmentPath = entry.attachmentPath,
                        onViewAttachment = { viewingFilePath = it },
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

    viewingFilePath?.let { path ->
        AttachmentViewerDialog(filePath = path, onDismiss = { viewingFilePath = null })
    }
}

@Composable
fun SimpleCropEntryCard(
    date: Long,
    plotName: String,
    freshWeight: Double,
    dryWeight: Double,
    rate: Double?,
    amount: Double?,
    notes: String,
    attachmentPath: String? = null,
    onViewAttachment: (String) -> Unit = {},
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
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
                    Text(FormatUtils.formatDateMalayalam(date), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    if (plotName.isNotBlank()) {
                        Text(plotName, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                RecordActionRow(onEdit = onEdit, onDelete = onDelete)
            }
            if (freshWeight > 0.0) {
                Text("പച്ച തൂക്കം: ${FormatUtils.formatIndianNumber(freshWeight)} kg", style = MaterialTheme.typography.bodyMedium)
            }
            if (dryWeight > 0.0) {
                Text("ഉണങ്ങിയ തൂക്കം: ${FormatUtils.formatIndianNumber(dryWeight)} kg", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            }
            rate?.let {
                Text("കിലോ നിരക്ക്: ${FormatUtils.formatIndianCurrency(it)}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            amount?.let { amt ->
                Text(
                    text = "മൊത്തം തുക: ${FormatUtils.formatIndianCurrency(amt)}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            if (notes.isNotBlank()) {
                Text(notes, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (!attachmentPath.isNullOrBlank()) {
                TextButton(onClick = { onViewAttachment(attachmentPath) }) {
                    Icon(Icons.Rounded.Visibility, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("ഫയൽ കാണുക")
                }
            }
        }
    }
}
