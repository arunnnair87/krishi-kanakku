package com.krishikanakku.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForwardIos
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.krishikanakku.app.data.model.CropType
import com.krishikanakku.app.ui.components.CropIconBadge
import com.krishikanakku.app.ui.components.LoadingState
import com.krishikanakku.app.ui.components.cropColor
import com.krishikanakku.app.util.FormatUtils
import com.krishikanakku.app.viewmodel.HomeViewModel

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onOpenCrop: (CropType) -> Unit,
    onOpenMonthly: () -> Unit = {},
    onOpenSettings: () -> Unit = {}
) {
    val state by viewModel.uiState.collectAsState()
    var showCropSelector by remember { mutableStateOf(false) }

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showCropSelector = true },
                icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                text = { Text("പുതിയ എൻട്രി", style = MaterialTheme.typography.titleMedium) },
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 16.dp)
        ) {
            Text(
                text = "കൃഷി കണക്ക്",
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.primary
            )
            TextButton(onClick = onOpenSettings) {
                Icon(
                    imageVector = androidx.compose.material.icons.Icons.Rounded.CloudSync,
                    contentDescription = "സിങ്ക്"
                )
                Spacer(Modifier.width(6.dp))
                Text("ഗൂഗിൾ ഡ്രൈവ് സിങ്ക്")
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = FormatUtils.formatDateMalayalam(System.currentTimeMillis(), includeDay = true),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(20.dp))

            if (state.isLoading) {
                LoadingState()
            } else if (state.errorMessage != null) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = state.errorMessage ?: "",
                        modifier = Modifier.padding(16.dp),
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            } else {
                CropHomeCard(
                    cropType = CropType.RUBBER,
                    subtitle = "ലാറ്റക്സ്, സ്ക്രാപ്പ് കണക്ക്",
                    latestWeight = state.latestRubber?.totalWeight,
                    latestAmount = state.latestRubber?.amount,
                    onClick = { onOpenCrop(CropType.RUBBER) }
                )
                Spacer(Modifier.height(14.dp))

                CropHomeCard(
                    cropType = CropType.PEPPER,
                    subtitle = "പച്ച & ഉണക്കിയ കുരുമുളക്",
                    latestWeight = state.latestPepper?.totalWeight,
                    latestAmount = state.latestPepper?.amount,
                    onClick = { onOpenCrop(CropType.PEPPER) }
                )
                Spacer(Modifier.height(14.dp))

                CropHomeCard(
                    cropType = CropType.COFFEE,
                    subtitle = "പച്ച & ഉണക്കിയ കാപ്പിക്കുരു",
                    latestWeight = state.latestCoffee?.totalWeight,
                    latestAmount = state.latestCoffee?.amount,
                    onClick = { onOpenCrop(CropType.COFFEE) }
                )

                Spacer(Modifier.height(14.dp))

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenMonthly),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = "മാസക്കണക്ക്",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(38.dp)
                        )
                        Spacer(Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "മാസക്കണക്ക് (തോട്ടം തുക)",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "മാസം, തോട്ടത്തിന്റെ പേര്, തുക മാത്രം ചേർക്കുക",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForwardIos,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(Modifier.height(22.dp))

                Text(
                    text = "സംഗ്രഹം",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(Modifier.height(10.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        HomeSummaryRow(
                            label = "ഇന്നത്തെ മൊത്തം തുക",
                            value = FormatUtils.formatIndianCurrency(state.todayTotalAmount)
                        )
                        Spacer(Modifier.height(12.dp))
                        HomeSummaryRow(
                            label = "ഈ മാസത്തെ മൊത്തം തുക",
                            value = FormatUtils.formatIndianCurrency(state.monthTotalAmount)
                        )
                        Spacer(Modifier.height(12.dp))
                        HomeSummaryRow(
                            label = "ആകെ എൻട്രികൾ",
                            value = state.totalEntries.toString()
                        )
                    }
                }

                Spacer(Modifier.height(88.dp))
            }
        }
    }

    if (showCropSelector) {
        AlertDialog(
            onDismissRequest = { showCropSelector = false },
            title = { Text("വിള തിരഞ്ഞെടുക്കുക", style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    CropType.entries.forEach { crop ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    showCropSelector = false
                                    onOpenCrop(crop)
                                },
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CropIconBadge(cropType = crop, sizeDp = 42)
                                Spacer(Modifier.width(12.dp))
                                Text(crop.labelMl, style = MaterialTheme.typography.titleMedium)
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showCropSelector = false }) {
                    Text("റദ്ദാക്കുക")
                }
            }
        )
    }
}

@Composable
private fun CropHomeCard(
    cropType: CropType,
    subtitle: String,
    latestWeight: Double?,
    latestAmount: Double?,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CropIconBadge(cropType = cropType, sizeDp = 60)
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = cropType.labelMl,
                    style = MaterialTheme.typography.headlineSmall,
                    color = cropColor(cropType),
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(6.dp))
                if (latestWeight != null) {
                    val amountText = latestAmount?.let { " | ${FormatUtils.formatIndianCurrency(it)}" } ?: ""
                    Text(
                        text = "അവസാന എൻട്രി: ${FormatUtils.formatIndianNumber(latestWeight)} kg$amountText",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                } else {
                    Text(
                        text = "ഇതുവരെ രേഖകൾ ഇല്ല",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Box(modifier = Modifier.padding(start = 6.dp)) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForwardIos,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun HomeSummaryRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}
