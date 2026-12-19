package com.example.ui.screens.admin

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SortByAlpha
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.EmissionReading
import com.example.data.FuelCategory
import com.example.data.SystemSettings
import com.example.data.Vehicle
import com.example.data.VehicleValidators
import com.example.ui.components.EcoCard
import com.example.ui.components.EmissionMetricTile
import com.example.ui.components.EmissionTrendLineChart
import com.example.ui.components.FuelTypeChipBadge
import com.example.ui.components.SimulatedBadge
import com.example.ui.components.StatusPill
import com.example.ui.theme.ChartCo
import com.example.ui.theme.ChartCo2
import com.example.ui.theme.ChartHc
import com.example.ui.theme.ChartNox
import com.example.ui.theme.ChartPm25
import com.example.ui.theme.EcoCritical
import com.example.ui.theme.EcoForestGreen
import com.example.ui.theme.EcoNavy
import kotlin.math.ceil

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminVehiclesPage(
    vehicles: List<Vehicle>,
    usingSampleData: Boolean,
    onAddVehicle: (String, String, String, String, String, Int, String, String, Double) -> Unit,
    onUpdateVehicle: (Vehicle, String, String, String, String, Int, String) -> Unit,
    onDeleteVehicle: (String) -> Unit,
    onSeedSampleFleet: () -> Unit,
) {
    var search by remember { mutableStateOf("") }
    var fuelFilter by remember { mutableStateOf("All") }
    var sortByCo2Desc by remember { mutableStateOf(false) }
    var page by remember { mutableIntStateOf(0) }
    val pageSize = 4

    var showAddDialog by remember { mutableStateOf(false) }
    var editingVehicle by remember { mutableStateOf<Vehicle?>(null) }

    val filtered = remember(vehicles, search, fuelFilter, sortByCo2Desc) {
        val base = vehicles.filter { v ->
            val matchFuel = fuelFilter == "All" || v.fuelType.equals(fuelFilter, ignoreCase = true)
            val matchSearch = search.isBlank() ||
                v.regNumber.contains(search, ignoreCase = true) ||
                v.ownerName.contains(search, ignoreCase = true) ||
                v.model.contains(search, ignoreCase = true) ||
                v.deviceId.contains(search, ignoreCase = true)
            matchFuel && matchSearch
        }
        if (sortByCo2Desc) base.sortedByDescending { it.lastCo2 } else base.sortedBy { it.regNumber }
    }
    val totalPages = ceil(filtered.size / pageSize.toDouble()).toInt().coerceAtLeast(1)
    val safePage = page.coerceIn(0, totalPages - 1)
    val pageItems = filtered.drop(safePage * pageSize).take(pageSize)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Registered Fleet (${filtered.size})", style = MaterialTheme.typography.titleLarge, color = EcoNavy)
                    if (usingSampleData) SimulatedBadge("Sample Preview — Seed DB to edit")
                }
                Button(
                    onClick = { showAddDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = EcoForestGreen),
                    modifier = Modifier.testTag("admin_add_vehicle_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text("Add")
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it; page = 0 },
                    placeholder = { Text("Search plate, owner, device...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = { sortByCo2Desc = !sortByCo2Desc }) {
                    Icon(Icons.Rounded.SortByAlpha, contentDescription = "Toggle sort order", tint = EcoNavy)
                }
            }
        }

        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("All", "EV", "Petrol", "Diesel", "Gas").forEach { ft ->
                    FilterChip(
                        selected = fuelFilter == ft,
                        onClick = { fuelFilter = ft; page = 0 },
                        label = { Text(ft) }
                    )
                }
            }
        }

        if (usingSampleData) {
            item {
                OutlinedButton(onClick = onSeedSampleFleet, modifier = Modifier.fillMaxWidth()) {
                    Text("Persist Sample Fleet to Firestore")
                }
            }
        }

        items(pageItems, key = { it.id.ifBlank { it.regNumber } }) { v ->
            EcoCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(v.regNumber, style = MaterialTheme.typography.titleMedium, color = EcoNavy, fontWeight = FontWeight.Bold)
                            Text("${v.manufacturer} ${v.model} (${v.manufacturingYear})", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        StatusPill(v.lastStatus)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Owner: ${v.ownerName}", style = MaterialTheme.typography.bodySmall, color = EcoNavy)
                            Text("Device: ${v.deviceId} • ${v.deviceStatus.uppercase()}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            FuelTypeChipBadge(v.fuelType)
                            Text("${"%.1f".format(v.lastCo2)} g/km", style = MaterialTheme.typography.labelSmall, color = EcoNavy)
                        }
                    }
                    if (!usingSampleData && v.id.isNotBlank()) {
                        Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                            IconButton(onClick = { editingVehicle = v }) {
                                Icon(Icons.Rounded.Edit, contentDescription = "Edit vehicle", tint = EcoForestGreen)
                            }
                            IconButton(onClick = { onDeleteVehicle(v.id) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Delete vehicle", tint = EcoCritical)
                            }
                        }
                    }
                }
            }
        }

        // Pagination footer
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = { if (safePage > 0) page = safePage - 1 },
                    enabled = safePage > 0
                ) { Text("Prev") }
                Text("Page ${safePage + 1} of $totalPages", style = MaterialTheme.typography.labelMedium, color = EcoNavy)
                OutlinedButton(
                    onClick = { if (safePage < totalPages - 1) page = safePage + 1 },
                    enabled = safePage < totalPages - 1
                ) { Text("Next") }
            }
        }
    }

    if (showAddDialog || editingVehicle != null) {
        val editing = editingVehicle
        var ownerName by remember(editing) { mutableStateOf(editing?.ownerName ?: "") }
        var regNo by remember(editing) { mutableStateOf(editing?.regNumber ?: "") }
        var make by remember(editing) { mutableStateOf(editing?.manufacturer ?: "Tata Motors") }
        var model by remember(editing) { mutableStateOf(editing?.model ?: "Nexon") }
        var year by remember(editing) { mutableStateOf((editing?.manufacturingYear ?: 2024L).toString()) }
        var fuel by remember(editing) { mutableStateOf(editing?.fuelType ?: "Petrol") }
        var devId by remember(editing) { mutableStateOf(editing?.deviceId ?: "ECU-TG-1001") }
        var co2Text by remember(editing) { mutableStateOf((editing?.lastCo2 ?: 98.0).toString()) }

        AlertDialog(
            onDismissRequest = { showAddDialog = false; editingVehicle = null },
            title = { Text(if (editing == null) "Register New Vehicle" else "Edit Vehicle") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (editing == null) {
                        OutlinedTextField(value = ownerName, onValueChange = { ownerName = it }, label = { Text("Owner Name") }, singleLine = true)
                    }
                    OutlinedTextField(
                        value = regNo,
                        onValueChange = { regNo = it.uppercase() },
                        label = { Text("Reg No. (TG 16 ET 9208)") },
                        isError = regNo.isNotEmpty() && !VehicleValidators.isValidRegNo(regNo),
                        singleLine = true
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = make, onValueChange = { make = it }, label = { Text("Make") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = model, onValueChange = { model = it }, label = { Text("Model") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FuelCategory.entries.forEach { cat ->
                            FilterChip(selected = fuel == cat.label, onClick = { fuel = cat.label }, label = { Text(cat.label) })
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = year, onValueChange = { year = it.filter(Char::isDigit).take(4) }, label = { Text("Year") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = devId, onValueChange = { devId = it.uppercase() }, label = { Text("Device ID") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    if (editing == null) {
                        OutlinedTextField(value = co2Text, onValueChange = { co2Text = it }, label = { Text("Initial CO₂ (g/km)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (editing == null) {
                            onAddVehicle(ownerName, regNo, make, model, fuel, year.toIntOrNull() ?: 2024, devId, "online", co2Text.toDoubleOrNull() ?: 0.0)
                        } else {
                            onUpdateVehicle(editing, regNo, make, model, fuel, year.toIntOrNull() ?: 2024, devId)
                        }
                        showAddDialog = false
                        editingVehicle = null
                    },
                    enabled = VehicleValidators.isValidRegNo(regNo),
                    colors = ButtonDefaults.buttonColors(containerColor = EcoForestGreen)
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false; editingVehicle = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun AdminPollutionMonitoringPage(
    vehicles: List<Vehicle>,
    readings: List<EmissionReading>,
    settings: SystemSettings,
    usingSampleData: Boolean,
) {
    var selectedPlate by remember { mutableStateOf("All") }
    val plates = remember(vehicles) { listOf("All") + vehicles.map { it.regNumber }.distinct() }
    val filteredReadings = remember(readings, selectedPlate) {
        if (selectedPlate == "All") readings else readings.filter { it.regNumber == selectedPlate }
    }

    val avgCo2 = if (filteredReadings.isNotEmpty()) filteredReadings.map { it.co2 }.average() else 0.0
    val avgCo = if (filteredReadings.isNotEmpty()) filteredReadings.map { it.co }.average() else 0.0
    val avgNox = if (filteredReadings.isNotEmpty()) filteredReadings.map { it.nox }.average() else 0.0
    val avgHc = if (filteredReadings.isNotEmpty()) filteredReadings.map { it.hc }.average() else 0.0
    val avgPm = if (filteredReadings.isNotEmpty()) filteredReadings.map { it.pm25 }.average() else 0.0

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Pollutant Sensor Telemetry", style = MaterialTheme.typography.titleLarge, color = EcoNavy)
                SimulatedBadge(if (usingSampleData) "Sample Preview" else "Simulated OBD-II")
            }
        }

        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                plates.forEach { plate ->
                    FilterChip(
                        selected = selectedPlate == plate,
                        onClick = { selectedPlate = plate },
                        label = { Text(plate) }
                    )
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                EmissionMetricTile("CO₂", "${"%.1f".format(avgCo2)} g/km", "${settings.co2Limit.toInt()}", ChartCo2, Modifier.weight(1f))
                EmissionMetricTile("CO", "${"%.2f".format(avgCo)} ppm", "${settings.coLimit}", ChartCo, Modifier.weight(1f))
                EmissionMetricTile("NOx", "${"%.2f".format(avgNox)} ppm", "${settings.noxLimit}", ChartNox, Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                EmissionMetricTile("HC", "${"%.1f".format(avgHc)} ppm", "${settings.hcLimit.toInt()}", ChartHc, Modifier.weight(1f))
                EmissionMetricTile("PM2.5", "${"%.1f".format(avgPm)} µg/m³", "${settings.pm25Limit.toInt()}", ChartPm25, Modifier.weight(1f))
            }
        }

        item {
            EcoCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Readings Trend", style = MaterialTheme.typography.titleMedium, color = EcoNavy)
                    EmissionTrendLineChart(
                        points = filteredReadings.take(7).reversed().map { it.label.ifBlank { it.regNumber.takeLast(4) } to it.co2 },
                        limitValue = settings.co2Limit,
                        unit = "g/km"
                    )
                }
            }
        }

        items(filteredReadings, key = { it.id.ifBlank { "${it.regNumber}_${it.label}_${it.co2}" } }) { r ->
            EcoCard {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(r.regNumber, style = MaterialTheme.typography.titleSmall, color = EcoNavy, fontWeight = FontWeight.Bold)
                            FuelTypeChipBadge(r.fuelType)
                        }
                        StatusPill(r.status)
                    }
                    Text(
                        "CO₂: ${"%.1f".format(r.co2)} g/km  •  CO: ${"%.1f".format(r.co)} ppm  •  NOx: ${"%.1f".format(r.nox)} ppm  •  HC: ${"%.0f".format(r.hc)} ppm  •  PM2.5: ${"%.1f".format(r.pm25)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
