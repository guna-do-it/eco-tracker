package com.example.ui.screens.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.PollutionAlert
import com.example.data.Vehicle
import com.example.ui.components.EcoCard
import com.example.ui.components.FuelTypeChipBadge
import com.example.ui.components.SimulatedBadge
import com.example.ui.components.StatusPill
import com.example.ui.theme.EcoCritical
import com.example.ui.theme.EcoForestGreen
import com.example.ui.theme.EcoNavy
import com.example.ui.theme.EcoNormal
import com.example.ui.theme.EcoWarning
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun AdminLiveTrackingPage(
    vehicles: List<Vehicle>,
    usingSampleData: Boolean,
) {
    var selectedVehicle by remember(vehicles) { mutableStateOf(vehicles.firstOrNull()) }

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
                Column {
                    Text("Fleet Map Tracking", style = MaterialTheme.typography.titleLarge, color = EcoNavy)
                    Text("Hyderabad / Telangana Corridor", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                SimulatedBadge(if (usingSampleData) "Simulated GPS (Preview)" else "Simulated GPS Coordinates")
            }
        }

        // Interactive Stylized Map Canvas
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(290.dp)
            ) {
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_map_hyderabad_1797700202428),
                        contentDescription = "Interactive fleet tracking map background",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )

                    val mapW = constraints.maxWidth.toFloat()
                    val mapH = constraints.maxHeight.toFloat()

                    vehicles.forEachIndexed { idx, v ->
                        val normX = ((v.lng - 78.32) / 0.28).coerceIn(0.08, 0.90).toFloat()
                        val normY = (1.0 - ((v.lat - 17.33) / 0.20)).coerceIn(0.12, 0.86).toFloat()
                        val pinColor = when {
                            v.lastStatus == "critical" -> EcoCritical
                            v.lastStatus == "warning" -> EcoWarning
                            v.fuelType == "EV" -> EcoForestGreen
                            else -> EcoNormal
                        }
                        val isSelected = selectedVehicle?.id == v.id && selectedVehicle?.regNumber == v.regNumber

                        Box(
                            modifier = Modifier
                                .offset {
                                    IntOffset(
                                        x = (normX * mapW).roundToInt() - 24,
                                        y = (normY * mapH).roundToInt() - 24
                                    )
                                }
                                .size(48.dp)
                                .clickable { selectedVehicle = v },
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = if (isSelected) EcoNavy else pinColor,
                                border = BorderStroke(2.5.dp, Color.White),
                                shadowElevation = if (isSelected) 6.dp else 2.dp,
                                modifier = Modifier.size(if (isSelected) 34.dp else 28.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.DirectionsCar,
                                        contentDescription = "Vehicle ${v.regNumber}",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Selected vehicle detail card
        selectedVehicle?.let { v ->
            val updatedStr = v.updatedAt?.toDate()?.let {
                SimpleDateFormat("HH:mm:ss • dd MMM", Locale.US).format(it)
            } ?: "Just now (preview)"
            item {
                EcoCard {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = EcoForestGreen)
                                Column {
                                    Text(v.regNumber, style = MaterialTheme.typography.titleMedium, color = EcoNavy, fontWeight = FontWeight.Bold)
                                    Text("${v.manufacturer} ${v.model} • ${v.ownerName}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            StatusPill(v.deviceStatus)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("CO₂: ${"%.1f".format(v.lastCo2)} g/km", style = MaterialTheme.typography.labelLarge, color = EcoNavy)
                            FuelTypeChipBadge(v.fuelType)
                        }
                        Text(
                            "Coords: ${"%.4f".format(v.lat)}, ${"%.4f".format(v.lng)}  •  Updated: $updatedStr",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // List of monitored vehicles
        items(vehicles, key = { it.id.ifBlank { it.regNumber } }) { v ->
            Surface(
                onClick = { selectedVehicle = v },
                shape = RoundedCornerShape(14.dp),
                color = if (selectedVehicle?.regNumber == v.regNumber) EcoForestGreen.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    width = if (selectedVehicle?.regNumber == v.regNumber) 1.5.dp else 1.dp,
                    color = if (selectedVehicle?.regNumber == v.regNumber) EcoForestGreen else MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(v.regNumber, style = MaterialTheme.typography.labelLarge, color = EcoNavy)
                        Text("Device ${v.deviceId}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        StatusPill(v.deviceStatus)
                        StatusPill(v.lastStatus)
                    }
                }
            }
        }
    }
}

@Composable
fun AdminAlertsPage(
    alerts: List<PollutionAlert>,
    usingSampleData: Boolean,
    onToggleResolved: (String, Boolean) -> Unit,
) {
    var statusFilter by remember { mutableStateOf("All") } // All, Unresolved, Resolved
    var severityFilter by remember { mutableStateOf("All") } // All, Critical, Warning

    val filtered = remember(alerts, statusFilter, severityFilter) {
        alerts.filter { a ->
            val matchStatus = when (statusFilter) {
                "Unresolved" -> !a.resolved
                "Resolved" -> a.resolved
                else -> true
            }
            val matchSeverity = severityFilter == "All" || a.severity.equals(severityFilter, ignoreCase = true)
            matchStatus && matchSeverity
        }
    }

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
                Text("Alerts Management (${filtered.size})", style = MaterialTheme.typography.titleLarge, color = EcoNavy)
                if (usingSampleData) SimulatedBadge("Sample Preview")
            }
        }

        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("All", "Unresolved", "Resolved").forEach { st ->
                    FilterChip(selected = statusFilter == st, onClick = { statusFilter = st }, label = { Text(st) })
                }
                listOf("Critical", "Warning").forEach { sev ->
                    FilterChip(
                        selected = severityFilter == sev,
                        onClick = { severityFilter = if (severityFilter == sev) "All" else sev },
                        label = { Text(sev) }
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                EcoCard {
                    Text("No alerts match your current filter.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else {
            items(filtered, key = { it.id.ifBlank { "${it.regNumber}_${it.pollutant}_${it.measuredValue}" } }) { alert ->
                val timeStr = alert.createdAt?.toDate()?.let {
                    SimpleDateFormat("dd MMM, HH:mm", Locale.US).format(it)
                } ?: "Preview timestamp"
                EcoCard {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                StatusPill(alert.severity)
                                StatusPill(if (alert.resolved) "resolved" else "unresolved")
                            }
                            Text(timeStr, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(
                            "${alert.regNumber} • ${alert.pollutant}: ${"%.1f".format(alert.measuredValue)} vs ${"%.0f".format(alert.thresholdValue)} threshold",
                            style = MaterialTheme.typography.titleSmall,
                            color = EcoNavy,
                            fontWeight = FontWeight.Bold
                        )
                        Text(alert.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (!usingSampleData && alert.id.isNotBlank()) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                if (!alert.resolved) {
                                    Button(
                                        onClick = { onToggleResolved(alert.id, true) },
                                        colors = ButtonDefaults.buttonColors(containerColor = EcoForestGreen)
                                    ) {
                                        Icon(Icons.Rounded.CheckCircle, contentDescription = null)
                                        Text("  Mark Resolved")
                                    }
                                } else {
                                    OutlinedButton(onClick = { onToggleResolved(alert.id, false) }) {
                                        Icon(Icons.Rounded.Refresh, contentDescription = null)
                                        Text("  Reopen")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
