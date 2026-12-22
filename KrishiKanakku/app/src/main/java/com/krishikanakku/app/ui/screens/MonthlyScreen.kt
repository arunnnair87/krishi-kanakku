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
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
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
import com.krishikanakku.app.data.entity.MonthlyEntry
import com.krishikanakku.app.data.model.CropType
import com.krishikanakku.app.ui.components.AttachmentPickerRow
import com.krishikanakku.app.ui.components.AttachmentViewerDialog
import com.krishikanakku.app.ui.components.CropIconBadge
import com.krishikanakku.app.ui.components.DatePickerField
import com.krishikanakku.app.ui.components.DeleteConfirmationDialog
import com.krishikanakku.app.ui.components.EmptyRecordsState
import com.krishikanakku.app.ui.components.LoadingState
import com.krishikanakku.app.ui.components.NumericTextField
import com.krishikanakku.app.ui.components.RecordActionRow
import com.krishikanakku.app.util.AttachmentUtils
import com.krishikanakku.app.util.FormatUtils
import com.krishikanakku.app.viewmodel.MonthlyViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MonthlyScreen(
    viewModel: MonthlyViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val form = state.form
    val context = LocalContext.current
    var entryToDelete by remember { mutableStateOf<MonthlyEntry?>(null) }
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
                title = { Text("തോട്ടം തുക / മാസക്കണക്ക്", style = MaterialTheme.typography.titleLarge) },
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
                            text = if (form.editingId != null) "രേഖ തിരുത്തുക" else "പുതിയ തോട്ടം / മാസക്കണക്ക്",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Text("വിള തിരഞ്ഞെടുക്കുക", style = MaterialTheme.typography.labelLarge)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            CropType.entries.forEach { crop ->
                                FilterChip(
                                    selected = form.cropType == crop,
                                    onClick = { viewModel.onCropTypeChange(crop) },
                                    label = { Text(crop.labelMl) }
                                )
                            }
                        }

                        DatePickerField(
                            label = "തീയതി & സമയം (${FormatUtils.formatDateTimeReceipt(form.date)})",
                            timestamp = form.date,
                            onDateSelected = viewModel::onDateChange
                        )

                        OutlinedTextField(
                            value = form.estateName,
                            onValueChange = viewModel::onEstateNameChange,
                            label = { Text("തോട്ടത്തിന്റെ പേര്") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        NumericTextField(
                            value = form.amount,
                            onValueChange = viewModel::onAmountChange,
                            label = "തോട്ടത്തിലെ തുക (₹)"
                        )

                        OutlinedTextField(
                            value = form.notes,
                            onValueChange = viewModel::onNotesChange,
                            label = { Text("കുറിപ്പ് (നിർബന്ധമില്ല)") },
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

            // Per-crop totals card!
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("വിള തിരിച്ച് ആകെ തുക", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("റബ്ബർ:")
                            Text(FormatUtils.formatIndianCurrency(state.rubberTotal), fontWeight = FontWeight.Bold)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("കുരുമുളക്:")
                            Text(FormatUtils.formatIndianCurrency(state.pepperTotal), fontWeight = FontWeight.Bold)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("കാപ്പി:")
                            Text(FormatUtils.formatIndianCurrency(state.coffeeTotal), fontWeight = FontWeight.Bold)
                        }
                        Row(modifier = Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("ആകെ (${state.entries.size} രേഖ)", fontWeight = FontWeight.Bold)
                            Text(FormatUtils.formatIndianCurrency(state.totalAmount), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            item { Text("സേവ് ചെയ്ത രേഖകൾ", style = MaterialTheme.typography.titleLarge) }

            if (state.isLoading) {
                item { LoadingState() }
            } else if (state.entries.isEmpty()) {
                item { EmptyRecordsState() }
            } else {
                items(state.entries, key = { it.id }) { entry ->
                    val crop = CropType.fromName(entry.cropType)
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
                                Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                                    CropIconBadge(cropType = crop, sizeDp = 40)
                                    Spacer(Modifier.width(10.dp))
                                    Column {
                                        Text("${crop.labelMl} • ${entry.estateName}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text(FormatUtils.formatDateTimeMalayalam(entry.date), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                RecordActionRow(
                                    onEdit = { viewModel.startEditing(entry) },
                                    onDelete = { entryToDelete = entry }
                                )
                            }
                            Text(
                                text = "തുക: ${FormatUtils.formatIndianCurrency(entry.amount)}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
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
