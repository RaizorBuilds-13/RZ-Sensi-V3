package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TabletAndroid
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.device.DeviceCatalog
import com.example.domain.model.ChipsetTier
import com.example.domain.model.DeviceSpec
import com.example.domain.model.FormFactor
import com.example.domain.model.SpecVerification
import com.example.ui.theme.LocalRzColors
import com.example.ui.theme.SectionHeader
import com.example.ui.theme.StatusBadge
import com.example.ui.theme.TacticalCard
import com.example.ui.viewmodel.RzUiState

@Composable
fun DeviceDatabaseScreen(
    state: RzUiState,
    onSelectDevice: (DeviceSpec) -> Unit,
    onRefreshDetection: () -> Unit,
    onAddCustomDevice: (
        brand: String,
        modelName: String,
        modelCode: String,
        formFactor: FormFactor,
        chipset: String,
        chipsetTier: ChipsetTier,
        widthPx: Int,
        heightPx: Int,
        displayInches: Double,
        refreshHz: Int,
        touchSamplingHz: Int?,
        ramGb: Int,
        storageGb: Int,
        defaultMinWidthDp: Int,
        isVerified: Boolean
    ) -> Unit,
    onDeleteCustomDevice: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val rzColors = LocalRzColors.current
    val primary = MaterialTheme.colorScheme.primary

    var query by remember { mutableStateOf("") }
    var selectedBrand by remember { mutableStateOf<String?>(null) }
    var selectedFormFactor by remember { mutableStateOf<FormFactor?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }

    val brands = remember(state.allDevices) {
        state.allDevices.map { it.brand }.distinct().sorted()
    }
    val filteredDevices = remember(state.allDevices, query, selectedBrand, selectedFormFactor) {
        DeviceCatalog.searchDevices(
            allDevices = state.allDevices,
            query = query,
            brandFilter = selectedBrand,
            formFactorFilter = selectedFormFactor
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 920.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SectionHeader(
                    title = "Global Device Database",
                    subtitle = "${state.allDevices.size} devices across ${brands.size} brands",
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = { showAddDialog = true },
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("add_custom_device_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = primary)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Custom")
                }
            }
        }

        // Smart Device Detection Card
        state.telemetry?.let { t ->
            item {
                TacticalCard(highlighted = true) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "SMART HARDWARE DETECTION",
                                style = MaterialTheme.typography.labelSmall,
                                color = primary
                            )
                            Text(
                                text = "${t.manufacturer} ${t.model} (Android ${t.androidVersion})",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${t.widthPx}x${t.heightPx} • ${t.refreshRateHz}Hz • ${t.smallestWidthDp}dp min-width • ${t.totalRamMb}MB RAM",
                                style = MaterialTheme.typography.bodySmall,
                                color = rzColors.subtleText
                            )
                        }
                        IconButton(onClick = onRefreshDetection) {
                            Icon(Icons.Filled.Refresh, contentDescription = "Re-detect device", tint = primary)
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = t.matchConfidenceNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = rzColors.subtleText
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Note: Android does not expose raw touchscreen polling Hz or exact commercial SoC names uniformly—verify or pick your exact model below if needed.",
                        style = MaterialTheme.typography.labelSmall,
                        color = rzColors.cautionAmber
                    )
                }
            }
        }

        // Search & Filters
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Search brand, model, code (e.g. SM-X216B, Honor X5b)") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("device_search_input")
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = selectedFormFactor == null,
                    onClick = { selectedFormFactor = null },
                    label = { Text("All") }
                )
                FilterChip(
                    selected = selectedFormFactor == FormFactor.PHONE,
                    onClick = { selectedFormFactor = FormFactor.PHONE },
                    label = { Text("Phones") }
                )
                FilterChip(
                    selected = selectedFormFactor == FormFactor.TABLET,
                    onClick = { selectedFormFactor = FormFactor.TABLET },
                    label = { Text("Tablets") }
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedBrand == null,
                    onClick = { selectedBrand = null },
                    label = { Text("All Brands") }
                )
                brands.forEach { brand ->
                    FilterChip(
                        selected = selectedBrand == brand,
                        onClick = { selectedBrand = if (selectedBrand == brand) null else brand },
                        label = { Text(brand) }
                    )
                }
            }
        }

        if (filteredDevices.isEmpty()) {
            item {
                TacticalCard {
                    Text(
                        text = "No matching device in catalog.",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Tap '+ Custom' above to register your device specs offline with honest estimated/unknown labels.",
                        style = MaterialTheme.typography.bodySmall,
                        color = rzColors.subtleText
                    )
                }
            }
        } else {
            items(filteredDevices, key = { it.id }) { device ->
                val isActive = state.activeDevice.id == device.id
                DeviceSpecCard(
                    device = device,
                    isActive = isActive,
                    onSelect = { onSelectDevice(device) },
                    onDelete = if (device.isCustom) {
                        { onDeleteCustomDevice(device.id) }
                    } else null
                )
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }

    if (showAddDialog) {
        AddCustomDeviceDialog(
            onDismiss = { showAddDialog = false },
            onSave = { brand, model, code, form, chipset, tier, w, h, inches, hz, ts, ram, storage, dp, verified ->
                onAddCustomDevice(brand, model, code, form, chipset, tier, w, h, inches, hz, ts, ram, storage, dp, verified)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun DeviceSpecCard(
    device: DeviceSpec,
    isActive: Boolean,
    onSelect: () -> Unit,
    onDelete: (() -> Unit)?
) {
    val rzColors = LocalRzColors.current
    val primary = MaterialTheme.colorScheme.primary
    val badgeColor = when (device.verification) {
        SpecVerification.VERIFIED -> rzColors.verifiedGreen
        SpecVerification.ESTIMATED -> rzColors.cautionAmber
        SpecVerification.UNKNOWN -> rzColors.subtleText
    }

    TacticalCard(highlighted = isActive, onClick = onSelect) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = if (device.formFactor == FormFactor.TABLET) {
                        Icons.Filled.TabletAndroid
                    } else {
                        Icons.Filled.PhoneAndroid
                    },
                    contentDescription = null,
                    tint = if (isActive) primary else rzColors.subtleText,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = device.displayTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = device.chipset,
                        style = MaterialTheme.typography.bodySmall,
                        color = rzColors.subtleText
                    )
                }
            }
            StatusBadge(text = device.verification.label.uppercase(), color = badgeColor)
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "${device.displaySizeInches}\" • ${device.resolutionLabel} • ${device.refreshRateHz}Hz • ${device.ramStorageLabel}",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = "Touch: ${device.touchSamplingLabel} • Base DPI: ${device.defaultMinWidthDp}dp • ${device.regionalNotes}",
            style = MaterialTheme.typography.bodySmall,
            color = rzColors.subtleText
        )

        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isActive) {
                StatusBadge(text = "ACTIVE DEVICE", color = primary, icon = Icons.Filled.Check)
            } else {
                OutlinedButton(
                    onClick = onSelect,
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("Use Device")
                }
            }
            if (onDelete != null) {
                IconButton(onClick = onDelete) {
                    Icon(
                        Icons.Filled.Delete,
                        contentDescription = "Delete custom device",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
private fun AddCustomDeviceDialog(
    onDismiss: () -> Unit,
    onSave: (
        brand: String,
        modelName: String,
        modelCode: String,
        formFactor: FormFactor,
        chipset: String,
        chipsetTier: ChipsetTier,
        widthPx: Int,
        heightPx: Int,
        displayInches: Double,
        refreshHz: Int,
        touchSamplingHz: Int?,
        ramGb: Int,
        storageGb: Int,
        defaultMinWidthDp: Int,
        isVerified: Boolean
    ) -> Unit
) {
    var brand by remember { mutableStateOf("") }
    var model by remember { mutableStateOf("") }
    var modelCode by remember { mutableStateOf("") }
    var formFactor by remember { mutableStateOf(FormFactor.PHONE) }
    var chipset by remember { mutableStateOf("") }
    var tier by remember { mutableStateOf(ChipsetTier.MIDRANGE) }
    var widthPx by remember { mutableStateOf("1080") }
    var heightPx by remember { mutableStateOf("2400") }
    var inches by remember { mutableStateOf("6.67") }
    var refreshHz by remember { mutableStateOf("90") }
    var touchHz by remember { mutableStateOf("") }
    var ramGb by remember { mutableStateOf("8") }
    var storageGb by remember { mutableStateOf("128") }
    var minWidthDp by remember { mutableStateOf("360") }
    var isEstimatedKnown by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Custom Device") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = brand,
                    onValueChange = { brand = it },
                    label = { Text("Brand *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = model,
                    onValueChange = { model = it },
                    label = { Text("Model Name *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = modelCode,
                    onValueChange = { modelCode = it },
                    label = { Text("Model Code (Optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FormFactor.entries.forEach { ff ->
                        FilterChip(
                            selected = formFactor == ff,
                            onClick = {
                                formFactor = ff
                                if (ff == FormFactor.TABLET && minWidthDp == "360") minWidthDp = "600"
                            },
                            label = { Text(ff.label) }
                        )
                    }
                }
                OutlinedTextField(
                    value = chipset,
                    onValueChange = { chipset = it },
                    label = { Text("Chipset (or leave blank for Unknown)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ChipsetTier.entries.forEach { t ->
                        FilterChip(selected = tier == t, onClick = { tier = t }, label = { Text(t.label) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = widthPx,
                        onValueChange = { widthPx = it.filter { c -> c.isDigit() } },
                        label = { Text("Width px") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = heightPx,
                        onValueChange = { heightPx = it.filter { c -> c.isDigit() } },
                        label = { Text("Height px") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = inches,
                        onValueChange = { inches = it },
                        label = { Text("Screen (in)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = refreshHz,
                        onValueChange = { refreshHz = it.filter { c -> c.isDigit() } },
                        label = { Text("Refresh Hz") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = touchHz,
                        onValueChange = { touchHz = it.filter { c -> c.isDigit() } },
                        label = { Text("Touch Hz (Blank=Unknown)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = minWidthDp,
                        onValueChange = { minWidthDp = it.filter { c -> c.isDigit() } },
                        label = { Text("Base DPI dp") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = ramGb,
                        onValueChange = { ramGb = it.filter { c -> c.isDigit() } },
                        label = { Text("RAM GB") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = storageGb,
                        onValueChange = { storageGb = it.filter { c -> c.isDigit() } },
                        label = { Text("Storage GB") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Specs verified from OEM sheet", style = MaterialTheme.typography.bodySmall)
                    Switch(checked = isEstimatedKnown, onCheckedChange = { isEstimatedKnown = it })
                }
            }
        },
        confirmButton = {
            Button(
                enabled = brand.isNotBlank() && model.isNotBlank(),
                onClick = {
                    onSave(
                        brand,
                        model,
                        modelCode,
                        formFactor,
                        chipset,
                        tier,
                        widthPx.toIntOrNull() ?: 1080,
                        heightPx.toIntOrNull() ?: 2400,
                        inches.toDoubleOrNull() ?: 6.67,
                        refreshHz.toIntOrNull() ?: 90,
                        touchHz.toIntOrNull(),
                        ramGb.toIntOrNull() ?: 8,
                        storageGb.toIntOrNull() ?: 128,
                        minWidthDp.toIntOrNull() ?: 360,
                        isEstimatedKnown
                    )
                }
            ) {
                Text("Save Device")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
