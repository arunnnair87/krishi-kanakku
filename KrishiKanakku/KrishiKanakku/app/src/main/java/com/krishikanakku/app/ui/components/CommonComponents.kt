package com.krishikanakku.app.ui.components

import android.app.DatePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Grain
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.krishikanakku.app.data.model.CropTotals
import com.krishikanakku.app.data.model.CropType
import com.krishikanakku.app.ui.theme.CoffeeColor
import com.krishikanakku.app.ui.theme.PepperColor
import com.krishikanakku.app.ui.theme.RubberColor
import com.krishikanakku.app.util.FormatUtils
import java.util.Calendar

fun cropColor(cropType: CropType): Color = when (cropType) {
    CropType.RUBBER -> RubberColor
    CropType.PEPPER -> PepperColor
    CropType.COFFEE -> CoffeeColor
}

fun cropIcon(cropType: CropType): ImageVector = when (cropType) {
    CropType.RUBBER -> Icons.Rounded.WaterDrop
    CropType.PEPPER -> Icons.Rounded.Grain
    CropType.COFFEE -> Icons.Rounded.Coffee
}

@Composable
fun CropIconBadge(
    cropType: CropType,
    sizeDp: Int = 48
) {
    val tint = cropColor(cropType)
    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(tint.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = cropIcon(cropType),
            contentDescription = cropType.labelMl,
            tint = tint,
            modifier = Modifier.size((sizeDp * 0.56f).dp)
        )
    }
}

@Composable
fun DatePickerField(
    label: String,
    timestamp: Long,
    onDateSelected: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val openPicker = {
        val cal = Calendar.getInstance().apply { timeInMillis = timestamp }
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                val picked = Calendar.getInstance().apply {
                    set(year, month, dayOfMonth, 12, 0, 0)
                    set(Calendar.MILLISECOND, 0)
                }.timeInMillis
                onDateSelected(picked)
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    OutlinedTextField(
        value = FormatUtils.formatDateMalayalam(timestamp),
        onValueChange = {},
        readOnly = true,
        label = { Text(label) },
        trailingIcon = {
            IconButton(onClick = openPicker) {
                Icon(Icons.Rounded.CalendarMonth, contentDescription = "തീയതി തിരഞ്ഞെടുക്കുക")
            }
        },
        modifier = modifier
            .fillMaxWidth()
            .clickable { openPicker() },
        enabled = false,
        shape = RoundedCornerShape(14.dp),
        colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
            disabledTextColor = MaterialTheme.colorScheme.onSurface,
            disabledBorderColor = MaterialTheme.colorScheme.outline,
            disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
            disabledTrailingIconColor = MaterialTheme.colorScheme.primary
        )
    )
}

@Composable
fun NumericTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    isDecimal: Boolean = true,
    readOnly: Boolean = false,
    supportingText: String? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        readOnly = readOnly,
        singleLine = true,
        keyboardOptions = KeyboardOptions(
            keyboardType = if (isDecimal) KeyboardType.Decimal else KeyboardType.Number
        ),
        supportingText = supportingText?.let { { Text(it) } },
        shape = RoundedCornerShape(14.dp),
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
fun TotalsSummaryBanner(
    totals: CropTotals,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            SummaryMetric(
                label = "ആകെ എൻട്രികൾ",
                value = totals.count.toString(),
                modifier = Modifier.weight(1f)
            )
            SummaryMetric(
                label = "മൊത്തം തൂക്കം",
                value = "${FormatUtils.formatIndianNumber(totals.totalWeight)} kg",
                modifier = Modifier.weight(1.2f)
            )
            SummaryMetric(
                label = "മൊത്തം തുക",
                value = FormatUtils.formatIndianCurrency(totals.totalAmount),
                modifier = Modifier.weight(1.4f),
                alignEnd = true
            )
        }
    }
}

@Composable
private fun SummaryMetric(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    alignEnd: Boolean = false
) {
    Column(
        modifier = modifier,
        horizontalAlignment = if (alignEnd) Alignment.End else Alignment.Start
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}

@Composable
fun EmptyRecordsState(
    message: String = "ഇതുവരെ രേഖകൾ ഇല്ല",
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 36.dp, horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Rounded.Inbox,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
            modifier = Modifier.size(56.dp)
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun LoadingState(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator()
    }
}

@Composable
fun DeleteConfirmationDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "രേഖ ഡിലീറ്റ് ചെയ്യണോ?",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Text(
                text = "ഈ രേഖ ഡിലീറ്റ് ചെയ്യണോ? ഈ പ്രവൃത്തി തിരിച്ചെടുക്കാൻ കഴിയില്ല.",
                style = MaterialTheme.typography.bodyLarge
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) {
                Text("ഡിലീറ്റ് ചെയ്യുക")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("റദ്ദാക്കുക")
            }
        }
    )
}

@Composable
fun RecordActionRow(
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Row(horizontalArrangement = Arrangement.End) {
        IconButton(onClick = onEdit, modifier = Modifier.size(48.dp)) {
            Icon(
                imageVector = Icons.Rounded.Edit,
                contentDescription = "തിരുത്തുക",
                tint = MaterialTheme.colorScheme.primary
            )
        }
        Spacer(Modifier.width(4.dp))
        IconButton(onClick = onDelete, modifier = Modifier.size(48.dp)) {
            Icon(
                imageVector = Icons.Rounded.Delete,
                contentDescription = "ഡിലീറ്റ് ചെയ്യുക",
                tint = MaterialTheme.colorScheme.error
            )
        }
    }
}

@Composable
fun DateFilterRow(
    startDate: Long?,
    endDate: Long?,
    onFilterChange: (Long?, Long?) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    fun openPicker(initial: Long?, onPicked: (Long) -> Unit) {
        val cal = Calendar.getInstance().apply { timeInMillis = initial ?: System.currentTimeMillis() }
        DatePickerDialog(
            context,
            { _, year, month, day ->
                val picked = Calendar.getInstance().apply {
                    set(year, month, day, 12, 0, 0)
                    set(Calendar.MILLISECOND, 0)
                }.timeInMillis
                onPicked(picked)
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TextButton(
            onClick = { openPicker(startDate) { onFilterChange(it, endDate) } },
            modifier = Modifier.weight(1f)
        ) {
            Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(4.dp))
            Text(startDate?.let { FormatUtils.formatDateShort(it) } ?: "മുതൽ തീയതി")
        }
        TextButton(
            onClick = { openPicker(endDate) { onFilterChange(startDate, it) } },
            modifier = Modifier.weight(1f)
        ) {
            Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(4.dp))
            Text(endDate?.let { FormatUtils.formatDateShort(it) } ?: "വരെ തീയതി")
        }
        if (startDate != null || endDate != null) {
            TextButton(onClick = { onFilterChange(null, null) }) {
                Text("ക്ലിയർ")
            }
        }
    }
}

@Composable
fun AttachmentPickerRow(
    attachmentPath: String?,
    onPickFile: () -> Unit,
    onRemove: () -> Unit,
    onView: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (attachmentPath.isNullOrBlank()) "ഫോട്ടോ / ഫയൽ അറ്റാച്ച് ചെയ്യാം" else "ഫയൽ അറ്റാച്ച് ചെയ്തിട്ടുണ്ട്",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = onPickFile) {
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Rounded.AttachFile,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(if (attachmentPath.isNullOrBlank()) "തിരഞ്ഞെടുക്കുക" else "മാറ്റുക")
                }
            }
            if (!attachmentPath.isNullOrBlank()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TextButton(onClick = { onView(attachmentPath) }) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Rounded.Visibility,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("ഫയൽ കാണുക")
                    }
                    TextButton(onClick = onRemove) {
                        Text("ഒഴിവാക്കുക", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}

@Composable
fun AttachmentViewerDialog(
    filePath: String,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val isImage = com.krishikanakku.app.util.AttachmentUtils.isImageFile(filePath)
    val bitmap = androidx.compose.runtime.remember(filePath) {
        if (isImage) {
            try {
                android.graphics.BitmapFactory.decodeFile(filePath)
            } catch (_: Exception) {
                null
            }
        } else null
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("അറ്റാച്ച് ചെയ്ത ഫയൽ", style = MaterialTheme.typography.titleLarge) },
        text = {
            if (bitmap != null) {
                androidx.compose.foundation.Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = "Attached Photo",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(340.dp)
                        .clip(RoundedCornerShape(12.dp)),
                    contentScale = androidx.compose.ui.layout.ContentScale.Fit
                )
            } else {
                Text(
                    text = "ഫയൽ: ${java.io.File(filePath).name}\nപുറത്തുള്ള ആപ്പിൽ തുറക്കാൻ താഴെ ക്ലിക്ക് ചെയ്യുക.",
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                com.krishikanakku.app.util.AttachmentUtils.openAttachmentExternally(context, filePath)
            }) {
                Text("മറ്റൊരു ആപ്പിൽ തുറക്കുക")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("അടയ്ക്കുക")
            }
        }
    )
}
