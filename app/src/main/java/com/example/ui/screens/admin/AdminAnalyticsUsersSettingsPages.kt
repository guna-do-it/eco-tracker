package com.example.ui.screens.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.EmissionReading
import com.example.data.SystemSettings
import com.example.data.TimeRange
import com.example.data.UserProfile
import com.example.data.Vehicle
import com.example.ui.components.ComparisonBarChart
import com.example.ui.components.EcoCard
import com.example.ui.components.FuelTypeChipBadge
import com.example.ui.components.GoldCoinsPill
import com.example.ui.components.SimulatedBadge
import com.example.ui.components.StatusPill
import com.example.ui.theme.EcoCritical
import com.example.ui.theme.EcoForestGreen
import com.example.ui.theme.EcoNavy
import com.example.ui.theme.FuelDieselColor
import com.example.ui.theme.FuelEvColor
import com.example.ui.theme.FuelGasColor
import com.example.ui.theme.FuelPetrolColor
import com.example.util.ReportExporter

@Composable
fun AdminAnalyticsReportsPage(
    vehicles: List<Vehicle>,
    readings: List<EmissionReading>,
    settings: SystemSettings,
    usingSampleData: Boolean,
    onFeedback: (String) -> Unit,
) {
    val context = LocalContext.current
    var selectedRange by remember { mutableStateOf(TimeRange.WEEK) }

    val fuelAverages = remember(vehicles) {
        listOf(
            Triple("EV", vehicles.filter { it.fuelType == "EV" }.map { it.lastCo2 }.average().takeIf { !it.isNaN() } ?: 0.0, FuelEvColor),
            Triple("Gas/CNG", vehicles.filter { it.fuelType == "Gas" }.map { it.lastCo2 }.average().takeIf { !it.isNaN() } ?: 0.0, FuelGasColor),
            Triple("Petrol", vehicles.filter { it.fuelType == "Petrol" }.map { it.lastCo2 }.average().takeIf { !it.isNaN() } ?: 0.0, FuelPetrolColor),
            Triple("Diesel", vehicles.filter { it.fuelType == "Diesel" }.map { it.lastCo2 }.average().takeIf { !it.isNaN() } ?: 0.0, FuelDieselColor),
        )
    }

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
                Text("Analytics & Reports", style = MaterialTheme.typography.titleLarge, color = EcoNavy)
                if (usingSampleData) SimulatedBadge("Sample Preview")
            }
        }

        item {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                TimeRange.entries.forEachIndexed { idx, range ->
                    SegmentedButton(
                        selected = selectedRange == range,
                        onClick = { selectedRange = range },
                        shape = SegmentedButtonDefaults.itemShape(idx, TimeRange.entries.size)
                    ) { Text(range.label) }
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = {
                        ReportExporter.exportPdfAndShare(context, vehicles, readings, usingSampleData)
                            .onSuccess { onFeedback("Exported PDF report: $it") }
                            .onFailure { onFeedback("PDF export failed: ${it.localizedMessage}") }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EcoForestGreen),
                    modifier = Modifier.weight(1f).height(50.dp).testTag("export_pdf_button")
                ) {
                    Icon(Icons.Rounded.PictureAsPdf, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Export PDF")
                }
                OutlinedButton(
                    onClick = {
                        ReportExporter.exportCsvAndShare(context, vehicles, readings, usingSampleData)
                            .onSuccess { onFeedback("Exported CSV report: $it") }
                            .onFailure { onFeedback("CSV export failed: ${it.localizedMessage}") }
                    },
                    modifier = Modifier.weight(1f).height(50.dp).testTag("export_csv_button")
                ) {
                    Icon(Icons.Rounded.Description, contentDescription = null, tint = EcoNavy)
                    Spacer(Modifier.width(6.dp))
                    Text("Export CSV", color = EcoNavy)
                }
            }
        }

        item {
            EcoCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Fuel-Type Average CO₂ Comparison", style = MaterialTheme.typography.titleMedium, color = EcoNavy)
                    ComparisonBarChart(bars = fuelAverages, unit = "g/km")
                }
            }
        }

        item {
            EcoCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Vehicle-Wise Pollution Report (${selectedRange.label})", style = MaterialTheme.typography.titleMedium, color = EcoNavy)
                    vehicles.sortedByDescending { it.lastCo2 }.forEach { v ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${v.regNumber} • ${v.model}", style = MaterialTheme.typography.labelLarge, color = EcoNavy)
                                Text("Target ≤ ${settings.co2Limit.toInt()} g/km", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                FuelTypeChipBadge(v.fuelType)
                                Text("${"%.1f".format(v.lastCo2)} g/km", style = MaterialTheme.typography.labelSmall, color = EcoNavy)
                                StatusPill(v.lastStatus)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminUsersPage(
    users: List<UserProfile>,
    usingSampleData: Boolean,
    onToggleUserStatus: (String, String) -> Unit,
) {
    var query by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf("All") }

    val filtered = remember(users, query, statusFilter) {
        users.filter { u ->
            val matchStatus = statusFilter == "All" || u.status.equals(statusFilter, ignoreCase = true)
            val matchQuery = query.isBlank() ||
                u.displayName.contains(query, ignoreCase = true) ||
                u.email.contains(query, ignoreCase = true) ||
                u.vehicleRegNo.contains(query, ignoreCase = true)
            matchStatus && matchQuery
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Registered Users (${filtered.size})", style = MaterialTheme.typography.titleLarge, color = EcoNavy)
                if (usingSampleData) SimulatedBadge("Sample Preview")
            }
        }

        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search name, email, vehicle plate...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("All", "Active", "Suspended").forEach { st ->
                    FilterChip(selected = statusFilter == st, onClick = { statusFilter = st }, label = { Text(st) })
                }
            }
        }

        items(filtered, key = { it.id.ifBlank { it.email } }) { u ->
            EcoCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(u.displayName, style = MaterialTheme.typography.titleMedium, color = EcoNavy, fontWeight = FontWeight.Bold)
                            Text(u.email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        StatusPill(u.status)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Vehicle: ${u.vehicleRegNo.ifBlank { "Unlinked" }}", style = MaterialTheme.typography.labelSmall, color = EcoNavy)
                            Text("Role: ${u.role.uppercase()} • Phone: ${u.phone.ifBlank { "-" }}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        GoldCoinsPill(coins = u.coins)
                    }
                    if (!usingSampleData && u.userId.isNotBlank() && u.role != "admin") {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            val nextStatus = if (u.status == "active") "suspended" else "active"
                            OutlinedButton(onClick = { onToggleUserStatus(u.userId, nextStatus) }) {
                                Text(if (u.status == "active") "Suspend Account" else "Reactivate Account")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminSystemSettingsPage(
    adminProfile: UserProfile,
    settings: SystemSettings,
    onSaveSettings: (SystemSettings) -> Unit,
    onOpenDriverView: () -> Unit,
    onSignOut: () -> Unit,
) {
    var co2 by remember(settings.co2Limit) { mutableStateOf(settings.co2Limit.toString()) }
    var co by remember(settings.coLimit) { mutableStateOf(settings.coLimit.toString()) }
    var nox by remember(settings.noxLimit) { mutableStateOf(settings.noxLimit.toString()) }
    var hc by remember(settings.hcLimit) { mutableStateOf(settings.hcLimit.toString()) }
    var pm25 by remember(settings.pm25Limit) { mutableStateOf(settings.pm25Limit.toString()) }
    var pollingSec by remember(settings.pollingIntervalSec) { mutableStateOf(settings.pollingIntervalSec.toString()) }
    var strictHandshake by remember(settings.strictHandshake) { mutableStateOf(settings.strictHandshake) }
    var criticalNotifications by remember(settings.criticalNotifications) { mutableStateOf(settings.criticalNotifications) }
    var dailyDigest by remember(settings.dailyDigest) { mutableStateOf(settings.dailyDigest) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            EcoCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Administrator Profile", style = MaterialTheme.typography.titleMedium, color = EcoNavy)
                    Text(adminProfile.displayName.ifBlank { "Administrator" }, style = MaterialTheme.typography.titleLarge, color = EcoForestGreen)
                    Text(adminProfile.email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.Security, contentDescription = null, tint = EcoNavy)
                        Text(
                            "Password & MFA managed via Google Sign-In.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item {
            EcoCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Global Pollution Thresholds", style = MaterialTheme.typography.titleMedium, color = EcoNavy)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = co2, onValueChange = { co2 = it }, label = { Text("CO₂ (g/km)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = co, onValueChange = { co = it }, label = { Text("CO (ppm)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = nox, onValueChange = { nox = it }, label = { Text("NOx (ppm)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = hc, onValueChange = { hc = it }, label = { Text("HC (ppm)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = pm25, onValueChange = { pm25 = it }, label = { Text("PM2.5 (µg/m³)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = pollingSec, onValueChange = { pollingSec = it.filter(Char::isDigit) }, label = { Text("Poll Secs") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        item {
            EcoCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Notifications & Sensor Rules", style = MaterialTheme.typography.titleMedium, color = EcoNavy)
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Strict Device Handshake", style = MaterialTheme.typography.bodyMedium, color = EcoNavy)
                            Text("Require matched signal before accepting telemetry", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(checked = strictHandshake, onCheckedChange = { strictHandshake = it })
                    }
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Critical Alert Notifications", style = MaterialTheme.typography.bodyMedium, color = EcoNavy)
                        Switch(checked = criticalNotifications, onCheckedChange = { criticalNotifications = it })
                    }
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Daily Emissions Digest", style = MaterialTheme.typography.bodyMedium, color = EcoNavy)
                        Switch(checked = dailyDigest, onCheckedChange = { dailyDigest = it })
                    }

                    Spacer(Modifier.height(4.dp))
                    Button(
                        onClick = {
                            onSaveSettings(
                                SystemSettings(
                                    co2Limit = co2.toDoubleOrNull() ?: 120.0,
                                    coLimit = co.toDoubleOrNull() ?: 4.5,
                                    noxLimit = nox.toDoubleOrNull() ?: 2.0,
                                    hcLimit = hc.toDoubleOrNull() ?: 100.0,
                                    pm25Limit = pm25.toDoubleOrNull() ?: 35.0,
                                    pollingIntervalSec = pollingSec.toLongOrNull() ?: 5L,
                                    strictHandshake = strictHandshake,
                                    criticalNotifications = criticalNotifications,
                                    dailyDigest = dailyDigest
                                )
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EcoForestGreen),
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("save_system_settings_button")
                    ) {
                        Text("Save System Configuration")
                    }
                }
            }
        }

        item {
            OutlinedButton(
                onClick = onOpenDriverView,
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Icon(Icons.Rounded.DirectionsCar, contentDescription = null, tint = EcoNavy)
                Spacer(Modifier.width(8.dp))
                Text("Preview Driver View", color = EcoNavy)
            }
        }
        item {
            OutlinedButton(
                onClick = onSignOut,
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = EcoCritical)
                Spacer(Modifier.width(8.dp))
                Text("Sign Out", color = EcoCritical)
            }
        }
    }
}
