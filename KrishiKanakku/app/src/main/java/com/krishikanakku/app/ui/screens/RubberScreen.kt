package com.krishikanakku.app.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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

private val ReceiptPaperBg = Color(0xFFF7F6F2)
private val ReceiptPaperBorder = Color(0xFFD9D4C5)
private val ReceiptInkBlue = Color(0xFF1A237E)
private val ReceiptInkMuted = Color(0xFF283593)
private val HandwritingFont = FontFamily.Cursive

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
                title = { Text("റബ്ബർ ലാറ്റക്സ് രസീത്", style = MaterialTheme.typography.titleLarge) },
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                RubberReceiptSlipCard(
                    customerName = form.customerName.ifBlank { "റബ്ബർ രസീത്" },
                    dateText = FormatUtils.formatDateTimeReceipt(form.date),
                    grossWeight = FormatUtils.parseDoubleOrNull(form.grossWeight),
                    tareWeight = FormatUtils.parseDoubleOrNull(form.tareWeight),
                    latexWeight = form.latexWeight,
                    drcPercent = FormatUtils.parseDoubleOrNull(form.drcPercent),
                    dryWeight = form.dryWeight,
                    rate = FormatUtils.parseDoubleOrNull(form.rate),
                    totalAmount = form.totalAmount
                )
            }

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
                            text = if (form.editingId != null) "രസീത് തിരുത്തുക" else "വിവരങ്ങൾ നൽകുക",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )

                        OutlinedTextField(
                            value = form.customerName,
                            onValueChange = viewModel::onCustomerNameChange,
                            label = { Text("തോട്ടം / ബ്ലോക്ക് പേര്") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        DatePickerField(
                            label = "തീയതി & സമയം (${FormatUtils.formatDateTimeReceipt(form.date)})",
                            timestamp = form.date,
                            onDateSelected = viewModel::onDateChange
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            NumericTextField(
                                value = form.grossWeight,
                                onValueChange = viewModel::onGrossWeightChange,
                                label = "ഗ്രോസ് തൂക്കം (kg)",
                                modifier = Modifier.weight(1f)
                            )
                            NumericTextField(
                                value = form.tareWeight,
                                onValueChange = viewModel::onTareWeightChange,
                                label = "ടയർ / പാത്രം (kg)",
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

                        OutlinedTextField(
                            value = form.notes,
                            onValueChange = viewModel::onNotesChange,
                            label = { Text("കുറിപ്പ് (നിർബന്ധമില്ല)") },
                            minLines = 1,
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
                Text("സേവ് ചെയ്ത രസീതുകൾ", style = MaterialTheme.typography.titleLarge)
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
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        RubberReceiptSlipCard(
                            customerName = entry.plotName.ifBlank { "—" },
                            dateText = FormatUtils.formatDateReceipt(entry.date),
                            grossWeight = entry.grossWeight,
                            tareWeight = entry.tareWeight,
                            latexWeight = entry.latexVolume,
                            drcPercent = entry.drcPercent,
                            dryWeight = entry.dryRubberWeight,
                            rate = entry.rate,
                            totalAmount = entry.amount ?: 0.0,
                            notes = entry.notes
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (!entry.attachmentPath.isNullOrBlank()) {
                                TextButton(onClick = { viewingFilePath = entry.attachmentPath }) {
                                    Icon(Icons.Rounded.Visibility, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("ഫയൽ കാണുക")
                                }
                            } else {
                                Spacer(Modifier.width(1.dp))
                            }
                            RecordActionRow(
                                onEdit = { viewModel.startEditing(entry) },
                                onDelete = { entryToDelete = entry }
                            )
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

@Composable
fun RubberReceiptSlipCard(
    customerName: String,
    dateText: String,
    grossWeight: Double?,
    tareWeight: Double?,
    latexWeight: Double,
    drcPercent: Double?,
    dryWeight: Double,
    rate: Double?,
    totalAmount: Double,
    notes: String = ""
) {
    val grossStr = grossWeight?.let { FormatUtils.formatCleanNumber(it) } ?: "0"
    val tareStr = tareWeight?.let { FormatUtils.formatCleanNumber(it) } ?: "0"
    val latexStr = FormatUtils.formatCleanNumber(latexWeight)
    val drcStr = drcPercent?.let { FormatUtils.formatCleanNumber(it) } ?: "0"
    val dryStr = FormatUtils.formatCleanNumber(dryWeight, maxDecimals = 1)
    val rateStr = rate?.let { FormatUtils.formatCleanNumber(it, maxDecimals = 2) } ?: "0"
    val totalStr = FormatUtils.formatIndianCurrencyClean(totalAmount)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = ReceiptPaperBg),
        border = BorderStroke(1.dp, ReceiptPaperBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = customerName,
                    fontFamily = HandwritingFont,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold,
                    color = ReceiptInkBlue,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = dateText,
                    fontFamily = HandwritingFont,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = ReceiptInkBlue
                )
            }

            HorizontalDivider(color = ReceiptInkBlue.copy(alpha = 0.25f), thickness = 1.dp)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(0.9f), horizontalAlignment = Alignment.End) {
                    Text("$grossStr -", fontFamily = HandwritingFont, fontSize = 23.sp, fontWeight = FontWeight.SemiBold, color = ReceiptInkBlue)
                    Text(tareStr, fontFamily = HandwritingFont, fontSize = 23.sp, fontWeight = FontWeight.SemiBold, color = ReceiptInkBlue, modifier = Modifier.padding(end = 10.dp))
                    Text("──────────", fontFamily = FontFamily.Monospace, fontSize = 14.sp, color = ReceiptInkBlue)
                    Text(latexStr, fontFamily = HandwritingFont, fontSize = 25.sp, fontWeight = FontWeight.Bold, color = ReceiptInkBlue, modifier = Modifier.padding(end = 10.dp))
                }
                Spacer(Modifier.padding(horizontal = 12.dp))
                Column(modifier = Modifier.weight(1.3f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Latex wt - $latexStr kg", fontFamily = HandwritingFont, fontSize = 20.sp, color = ReceiptInkMuted)
                    Text("DRC - $drcStr%", fontFamily = HandwritingFont, fontSize = 20.sp, color = ReceiptInkMuted)
                    Text("Dry wt - $dryStr kg", fontFamily = HandwritingFont, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = ReceiptInkBlue)
                }
            }

            HorizontalDivider(color = ReceiptInkBlue.copy(alpha = 0.25f), thickness = 1.dp)

            Text(
                text = "Rs $rateStr/- × $dryStr = $totalStr",
                fontFamily = HandwritingFont,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = ReceiptInkBlue,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            if (notes.isNotBlank()) {
                Text("Note: $notes", fontFamily = HandwritingFont, fontSize = 16.sp, color = ReceiptInkMuted.copy(alpha = 0.85f))
            }
        }
    }
}
