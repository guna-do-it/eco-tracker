package com.example.ui.screens.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AdminPage
import com.example.data.EmissionReading
import com.example.data.PollutionAlert
import com.example.data.SampleFleetData
import com.example.data.SystemSettings
import com.example.data.TimeRange
import com.example.data.UserProfile
import com.example.data.Vehicle
import com.example.ui.components.DonutSlice
import com.example.ui.components.EcoCard
import com.example.ui.components.EmissionDonutChart
import com.example.ui.components.EmissionTrendLineChart
import com.example.ui.components.FuelTypeChipBadge
import com.example.ui.components.KpiStatCard
import com.example.ui.components.MiniProgressRow
import com.example.ui.components.SimulatedBadge
import com.example.ui.components.StatusPill
import com.example.ui.theme.EcoCritical
import com.example.ui.theme.EcoEmerald
import com.example.ui.theme.EcoForestGreen
import com.example.ui.theme.EcoNavy
import com.example.ui.theme.EcoNormal
import com.example.ui.theme.EcoWarning
import com.example.ui.theme.FuelDieselColor
import com.example.ui.theme.FuelEvColor
import com.example.ui.theme.FuelGasColor
import com.example.ui.theme.FuelPetrolColor

@Composable
fun AdminDashboardPage(
    vehicles: List<Vehicle>,
    users: List<UserProfile>,
    readings: List<EmissionReading>,
    alerts: List<PollutionAlert>,
    settings: SystemSettings,
    usingSampleData: Boolean,
    onSeedSampleFleet: () -> Unit,
    onNavigate: (AdminPage) -> Unit,
) {
    var selectedRange by remember { mutableStateOf(TimeRange.DAY) }

    val activeDevices = vehicles.count { it.deviceStatus == "online" }
    val warningDevices = vehicles.count { it.deviceStatus == "warning" }
    val offlineDevices = vehicles.count { it.deviceStatus == "offline" }
    val criticalAlerts = alerts.count { !it.resolved && it.severity == "critical" }
    val compliantCount = vehicles.count { it.lastStatus == "normal" }
    val compliancePct = if (vehicles.isNotEmpty()) ((compliantCount * 100) / vehicles.size) else 0

    val evCount = vehicles.count { it.fuelType == "EV" }
    val petrolCount = vehicles.count { it.fuelType == "Petrol" }
    val dieselCount = vehicles.count { it.fuelType == "Diesel" }
    val gasCount = vehicles.count { it.fuelType == "Gas" }

    val trendPoints = remember(selectedRange, readings) {
        val matching = readings.filter { it.periodTag == selectedRange.tag }
        if (matching.size >= 3) matching.reversed().takeLast(7).map { it.label to it.co2 }
        else when (selectedRange) {
            TimeRange.DAY -> SampleFleetData.sampleDayTrend
            TimeRange.WEEK -> SampleFleetData.sampleWeekTrend
            TimeRange.MONTH -> SampleFleetData.sampleMonthTrend
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Explicit Data Source Banner (Never disguise sample data as live backend!)
        if (usingSampleData) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFFE0F2FE),
                    border = BorderStroke(1.dp, Color(0xFF7DD3FC)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Sample Fleet Preview Data Active",
                                style = MaterialTheme.typography.titleSmall,
                                color = Color(0xFF0C4A6E),
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "Firestore has no fleet records yet. Seed sample Telangana vehicles to persist live backend data.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF075985)
                            )
                        }
                        Button(
                            onClick = onSeedSampleFleet,
                            colors = ButtonDefaults.buttonColors(containerColor = EcoForestGreen),
                            modifier = Modifier.padding(start = 8.dp).testTag("admin_seed_fleet_button")
                        ) {
                            Text("Seed DB", maxLines = 1)
                        }
                    }
                }
            }
        }

        // Six Statistic Cards (3 rows x 2 cols on compact; crisp & scannable)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    KpiStatCard(
                        title = "Total Registered Vehicles",
                        value = "${vehicles.size}",
                        subtitle = "$evCount EV",
                        icon = Icons.Rounded.DirectionsCar,
                        accentColor = EcoForestGreen,
                        modifier = Modifier.weight(1f)
                    )
                    KpiStatCard(
                        title = "Total Registered Users",
                        value = "${users.size}",
                        subtitle = "${users.count { it.status == "active" }} Active",
                        icon = Icons.Rounded.Group,
                        accentColor = EcoNavy,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    KpiStatCard(
                        title = "Active Monitoring Devices",
                        value = "$activeDevices",
                        subtitle = "$warningDevices Warn",
                        icon = Icons.Rounded.Sensors,
                        accentColor = EcoEmerald,
                        modifier = Modifier.weight(1f)
                    )
                    KpiStatCard(
                        title = "Total Pollution Readings",
                        value = "${readings.size}",
                        subtitle = if (usingSampleData) "Preview" else "Live",
                        icon = Icons.Rounded.Assessment,
                        accentColor = Color(0xFF0284C7),
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    KpiStatCard(
                        title = "Critical Pollution Alerts",
                        value = "$criticalAlerts",
                        subtitle = "${alerts.count { !it.resolved }} Open",
                        icon = Icons.Rounded.Warning,
                        accentColor = EcoCritical,
                        modifier = Modifier.weight(1f)
                    )
                    KpiStatCard(
                        title = "Fleet Compliance Rate",
                        value = "$compliancePct%",
                        subtitle = "${settings.co2Limit.toInt()} g/km",
                        icon = Icons.Rounded.VerifiedUser,
                        accentColor = EcoForestGreen,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Pollution Trends Line Chart
        item {
            EcoCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Pollution Trends (CO₂)", style = MaterialTheme.typography.titleLarge, color = EcoNavy)
                            SimulatedBadge(label = if (usingSampleData) "Sample Preview Telemetry" else "Simulated OBD-II Readings")
                        }
                    }
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        TimeRange.entries.forEachIndexed { idx, range ->
                            SegmentedButton(
                                selected = selectedRange == range,
                                onClick = { selectedRange = range },
                                shape = SegmentedButtonDefaults.itemShape(idx, TimeRange.entries.size)
                            ) { Text(range.label) }
                        }
                    }
                    EmissionTrendLineChart(
                        points = trendPoints,
                        limitValue = settings.co2Limit,
                        unit = "g/km"
                    )
                }
            }
        }

        // Fuel Type Distribution Chart
        item {
            EcoCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Vehicle Fuel Type Distribution", style = MaterialTheme.typography.titleLarge, color = EcoNavy)
                    EmissionDonutChart(
                        slices = listOf(
                            DonutSlice("EV", evCount.toFloat(), FuelEvColor, "$evCount"),
                            DonutSlice("Petrol", petrolCount.toFloat(), FuelPetrolColor, "$petrolCount"),
                            DonutSlice("Diesel", dieselCount.toFloat(), FuelDieselColor, "$dieselCount"),
                            DonutSlice("Gas", gasCount.toFloat(), FuelGasColor, "$gasCount"),
                        ),
                        centerValue = "${vehicles.size}",
                        centerLabel = "Vehicles"
                    )
                }
            }
        }

        // System Device Status
        item {
            EcoCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("System Device Status", style = MaterialTheme.typography.titleLarge, color = EcoNavy)
                    MiniProgressRow("Online & Verified", activeDevices, vehicles.size, EcoNormal)
                    MiniProgressRow("Warning / Pending Sync", warningDevices, vehicles.size, EcoWarning)
                    MiniProgressRow("Offline", offlineDevices, vehicles.size, EcoCritical)
                }
            }
        }

        // Recent Pollution Alerts Table
        item {
            EcoCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Recent Pollution Alerts", style = MaterialTheme.typography.titleLarge, color = EcoNavy)
                        TextButton(onClick = { onNavigate(AdminPage.ALERTS) }) { Text("View All") }
                    }
                    alerts.take(4).forEachIndexed { idx, alert ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(alert.regNumber, style = MaterialTheme.typography.labelLarge, color = EcoNavy)
                                Text(
                                    "${alert.pollutant}: ${"%.1f".format(alert.measuredValue)} (limit ${"%.0f".format(alert.thresholdValue)})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            StatusPill(status = if (alert.resolved) "resolved" else alert.severity)
                        }
                        if (idx < alerts.take(4).lastIndex) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        }
                    }
                }
            }
        }

        // Recently Registered Vehicles Table
        item {
            EcoCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Recently Registered Vehicles", style = MaterialTheme.typography.titleLarge, color = EcoNavy)
                        TextButton(onClick = { onNavigate(AdminPage.VEHICLES) }) { Text("Manage") }
                    }
                    vehicles.take(5).forEachIndexed { idx, v ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(v.regNumber, style = MaterialTheme.typography.labelLarge, color = EcoNavy)
                                Text(
                                    "${v.manufacturer} ${v.model} • ${v.ownerName}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                FuelTypeChipBadge(v.fuelType)
                                StatusPill(v.lastStatus)
                            }
                        }
                        if (idx < vehicles.take(5).lastIndex) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}
