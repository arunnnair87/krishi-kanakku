package com.krishikanakku.app.ui.screens

import android.content.Intent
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.krishikanakku.app.ui.components.NumericTextField
import com.krishikanakku.app.util.FormatUtils
import com.krishikanakku.app.viewmodel.SettingsViewModel

@Composable
fun SettingsScreen(viewModel: SettingsViewModel, onOpenAdmin: () -> Unit = {}) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    val folderPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        uri?.let {
            try {
                context.contentResolver.takePersistableUriPermission(
                    it,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                )
            } catch (_: Exception) {
                // Continue even if provider grants temporary access
            }
            viewModel.saveSyncFolder(it)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("ക്രമീകരണങ്ങൾ", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)

        // Admin Module Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("അഡ്മിൻ / മാസ്റ്റർ ലിസ്റ്റ്", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("പുതിയ തോട്ടങ്ങൾ, വ്യാപാരികൾ, വിഭാഗങ്ങൾ (മൊഡ്യൂളുകൾ) എന്നിവ ഇവിടെ ചേർക്കാം.", style = MaterialTheme.typography.bodyMedium)
                Button(onClick = onOpenAdmin, modifier = Modifier.fillMaxWidth().height(48.dp), shape = RoundedCornerShape(14.dp)) {
                    Text("അഡ്മിൻ പാനൽ തുറക്കുക")
                }
            }
        }

        // Google Drive Folder Sync Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("ഗൂഗിൾ ഡ്രൈവ് സിങ്ക്", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    text = if (state.syncFolderUri != null) {
                        "ഫോൾഡർ കണക്റ്റ് ചെയ്തിട്ടുണ്ട്. ഡാറ്റ സേവ് ചെയ്യാനും തിരിച്ച് ലോഡ് ചെയ്യാനും 'സിങ്ക് ചെയ്യുക' ക്ലിക്ക് ചെയ്യുക."
                    } else {
                        "ഡാറ്റ സുരക്ഷിതമായി സേവ് ചെയ്യാനും വീണ്ടും ലോഡ് ചെയ്യാനും ഒരു ഗൂഗിൾ ഡ്രൈവ് / ബാക്കപ്പ് ഫോൾഡർ തിരഞ്ഞെടുക്കുക."
                    },
                    style = MaterialTheme.typography.bodyMedium
                )
                if (state.lastSyncTime > 0L) {
                    Text(
                        text = "അവസാന സിങ്ക്: ${FormatUtils.formatDateMalayalam(state.lastSyncTime)}",
                        style = MaterialTheme.typography.labelMedium
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = { folderPickerLauncher.launch(null) },
                        modifier = Modifier.weight(1f).height(50.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.FolderOpen, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("ഫോൾഡർ")
                    }
                    Button(
                        onClick = { viewModel.syncNow(context) },
                        enabled = !state.isSyncing,
                        modifier = Modifier.weight(1f).height(50.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.CloudSync, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(if (state.isSyncing) "സിങ്ക്..." else "സിങ്ക് ചെയ്യുക")
                    }
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("ഡിഫോൾട്ട് നിരക്കുകൾ (₹ / കിലോ)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                NumericTextField(value = state.rubberRateInput, onValueChange = viewModel::onRubberRateChange, label = "റബ്ബർ നിരക്ക് (₹)")
                NumericTextField(value = state.pepperRateInput, onValueChange = viewModel::onPepperRateChange, label = "കുരുമുളക് നിരക്ക് (₹)")
                NumericTextField(value = state.coffeeRateInput, onValueChange = viewModel::onCoffeeRateChange, label = "കാപ്പി നിരക്ക് (₹)")
                Button(
                    onClick = viewModel::saveDefaultRates,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("നിരക്കുകൾ സേവ് ചെയ്യുക")
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("ഡാർക്ക് മോഡ്", style = MaterialTheme.typography.titleMedium)
                        Text("കണ്ണുകൾക്ക് സുഖകരമായ ഇരുണ്ട തീം", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(checked = state.darkMode, onCheckedChange = viewModel::onDarkModeToggle)
                }
                Column {
                    Text("ഭാഷ", style = MaterialTheme.typography.titleMedium)
                    Text("മലയാളം (ഡിഫോൾട്ട്)", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("ഡാറ്റ സുരക്ഷ", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                OutlinedButton(
                    onClick = { viewModel.backupData(context) },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.Backup, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("ഡാറ്റ ബാക്കപ്പ് (JSON ഷെയർ)")
                }
            }
        }

        state.message?.let { msg ->
            Text(
                text = msg,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("കൃഷി കണക്ക് (പതിപ്പ് 1.0.0)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "റബ്ബർ, കുരുമുളക്, കാപ്പി, മാസക്കണക്ക് എന്നിവ സൂക്ഷിക്കാനുള്ള ഓഫ്‌ലൈൻ ആപ്പ്. ഗൂഗിൾ ഡ്രൈവ് സിങ്ക് സപ്പോർട്ടോടെ.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}
