package com.example.ui.screens.user

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.CurrencyRupee
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.ManageAccounts
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CoinTransaction
import com.example.data.FuelCategory
import com.example.data.PollutionAlert
import com.example.data.UserProfile
import com.example.data.Vehicle
import com.example.data.VehicleValidators
import com.example.ui.components.EcoCard
import com.example.ui.components.GoldCoinsPill
import com.example.ui.components.StatusPill
import com.example.ui.theme.EcoCritical
import com.example.ui.theme.EcoCriticalContainer
import com.example.ui.theme.EcoForestGreen
import com.example.ui.theme.EcoGold
import com.example.ui.theme.EcoGoldContainer
import com.example.ui.theme.EcoMintContainer
import com.example.ui.theme.EcoNavy
import com.example.ui.theme.EcoNormal
import com.example.ui.theme.EcoNormalContainer
import com.example.ui.theme.EcoOnCriticalContainer
import com.example.ui.theme.EcoOnMintContainer
import com.example.ui.theme.EcoOnNormalContainer
import kotlin.math.roundToInt

@Composable
fun UserIndexScreen(
    profile: UserProfile,
    transactions: List<CoinTransaction>,
    alerts: List<PollutionAlert>,
    onBack: () -> Unit,
    onResolveAlert: (String) -> Unit,
) {
    BackHandler(onBack = onBack)

    val complianceScore = remember(alerts) {
        val unresolved = alerts.count { !it.resolved }
        (100 - unresolved * 14).coerceIn(20, 100)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("index_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = EcoNavy)
                }
                Text(
                    "Eco Index & Rewards",
                    style = MaterialTheme.typography.headlineMedium,
                    color = EcoNavy,
                    modifier = Modifier.weight(1f)
                )
                GoldCoinsPill(coins = profile.coins)
                Spacer(Modifier.width(8.dp))
            }

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = EcoForestGreen,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                "Green Compliance Index",
                                style = MaterialTheme.typography.labelLarge,
                                color = EcoMintContainer
                            )
                            Text(
                                "$complianceScore / 100",
                                style = MaterialTheme.typography.displayLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "Daily CO₂ Limit: ${profile.dailyLimitCo2.roundToInt()} g/km • Wallet value ₹${"%.2f".format(profile.coins * 0.10)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }
                }

                item {
                    Text("Coin Ledger (Rewards, Penalties & Cashouts)", style = MaterialTheme.typography.titleMedium, color = EcoNavy)
                }

                if (transactions.isEmpty()) {
                    item {
                        EcoCard {
                            Text(
                                "No coin transactions yet. Log an emission reading within your daily limit to earn Gold Coins.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    items(transactions, key = { it.id.ifBlank { "${it.type}_${it.amount}_${it.reason}" } }) { tx ->
                        val (bg, fg, icon) = when (tx.type) {
                            "reward" -> Triple(EcoNormalContainer, EcoNormal, Icons.Rounded.ArrowUpward)
                            "cashout" -> Triple(EcoGoldContainer, EcoGold, Icons.Rounded.CurrencyRupee)
                            else -> Triple(EcoCriticalContainer, EcoCritical, Icons.Rounded.ArrowDownward)
                        }
                        EcoCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(bg),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(icon, contentDescription = tx.type, tint = fg, modifier = Modifier.size(20.dp))
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(tx.reason, style = MaterialTheme.typography.bodyMedium, color = EcoNavy)
                                    Text(
                                        tx.type.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = "${if (tx.type == "reward") "+" else "-"}${tx.amount}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = fg,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                item {
                    Text("Emission Alerts (${alerts.size})", style = MaterialTheme.typography.titleMedium, color = EcoNavy)
                }

                if (alerts.isEmpty()) {
                    item {
                        EcoCard {
                            Text(
                                "All clear! No emission threshold warnings recorded.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = EcoNormal
                            )
                        }
                    }
                } else {
                    items(alerts, key = { it.id.ifBlank { "${it.regNumber}_${it.pollutant}" } }) { alert ->
                        EcoCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        StatusPill(status = alert.severity)
                                        Text(alert.pollutant, style = MaterialTheme.typography.labelSmall, color = EcoNavy)
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(alert.message, style = MaterialTheme.typography.bodySmall, color = EcoNavy)
                                }
                                if (!alert.resolved) {
                                    OutlinedButton(onClick = { onResolveAlert(alert.id) }) { Text("Resolve") }
                                } else {
                                    StatusPill(status = "resolved")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun UserSettingsScreen(
    profile: UserProfile,
    vehicle: Vehicle?,
    isVerifiedAdmin: Boolean,
    statusBanner: String?,
    errorBanner: String?,
    onBack: () -> Unit,
    onSaveProfile: (name: String, phone: String, dailyLimit: Double, alertsEnabled: Boolean) -> Unit,
    onSaveVehicle: (vehicle: Vehicle, regNo: String, make: String, model: String, fuel: String, year: Int, deviceId: String) -> Unit,
    onOpenAdminConsole: () -> Unit,
    onSignOut: () -> Unit,
) {
    BackHandler(onBack = onBack)

    var selectedTab by remember { mutableIntStateOf(0) } // 0=Profile, 1=Vehicle, 2=Account

    var name by remember(profile.displayName) { mutableStateOf(profile.displayName) }
    var phone by remember(profile.phone) { mutableStateOf(profile.phone) }
    var dailyLimit by remember(profile.dailyLimitCo2) { mutableStateOf(profile.dailyLimitCo2.roundToInt().toString()) }
    var alertsEnabled by remember(profile.alertsEnabled) { mutableStateOf(profile.alertsEnabled) }

    var regNo by remember(vehicle?.regNumber) { mutableStateOf(vehicle?.regNumber ?: profile.vehicleRegNo) }
    var make by remember(vehicle?.manufacturer) { mutableStateOf(vehicle?.manufacturer ?: "") }
    var model by remember(vehicle?.model) { mutableStateOf(vehicle?.model ?: "") }
    var fuel by remember(vehicle?.fuelType) { mutableStateOf(vehicle?.fuelType ?: "Petrol") }
    var year by remember(vehicle?.manufacturingYear) { mutableStateOf((vehicle?.manufacturingYear ?: 2024L).toString()) }
    var deviceId by remember(vehicle?.deviceId) { mutableStateOf(vehicle?.deviceId ?: "") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("settings_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = EcoNavy)
                }
                Text("Settings", style = MaterialTheme.typography.headlineMedium, color = EcoNavy)
            }

            TabRow(selectedTabIndex = selectedTab, contentColor = EcoForestGreen) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Profile") },
                    icon = { Icon(Icons.Rounded.Person, contentDescription = null, modifier = Modifier.size(18.dp)) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Vehicle") },
                    icon = { Icon(Icons.Rounded.DirectionsCar, contentDescription = null, modifier = Modifier.size(18.dp)) }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("Account") },
                    icon = { Icon(Icons.Rounded.ManageAccounts, contentDescription = null, modifier = Modifier.size(18.dp)) }
                )
            }

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (statusBanner != null) {
                    item {
                        Surface(color = EcoNormalContainer, shape = RoundedCornerShape(12.dp)) {
                            Text(statusBanner, style = MaterialTheme.typography.bodySmall, color = EcoOnNormalContainer, modifier = Modifier.fillMaxWidth().padding(12.dp))
                        }
                    }
                }
                if (errorBanner != null) {
                    item {
                        Surface(color = EcoCriticalContainer, shape = RoundedCornerShape(12.dp)) {
                            Text(errorBanner, style = MaterialTheme.typography.bodySmall, color = EcoOnCriticalContainer, modifier = Modifier.fillMaxWidth().padding(12.dp))
                        }
                    }
                }

                when (selectedTab) {
                    0 -> item {
                        EcoCard {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.img_user_avatar_1797700204213),
                                        contentDescription = "Profile avatar",
                                        modifier = Modifier.size(60.dp).clip(CircleShape),
                                        contentScale = ContentScale.Crop
                                    )
                                    Column {
                                        Text(profile.displayName, style = MaterialTheme.typography.titleLarge, color = EcoNavy)
                                        Text(profile.email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                OutlinedTextField(
                                    value = name,
                                    onValueChange = { name = it },
                                    label = { Text("Full Name") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = phone,
                                    onValueChange = { phone = it },
                                    label = { Text("Phone Number") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Button(
                                    onClick = { onSaveProfile(name, phone, dailyLimit.toDoubleOrNull() ?: 120.0, alertsEnabled) },
                                    colors = ButtonDefaults.buttonColors(containerColor = EcoForestGreen),
                                    modifier = Modifier.fillMaxWidth().height(50.dp)
                                ) {
                                    Text("Save Profile Settings")
                                }
                            }
                        }
                    }

                    1 -> item {
                        EcoCard {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text("Vehicle Configuration", style = MaterialTheme.typography.titleMedium, color = EcoNavy)
                                OutlinedTextField(
                                    value = regNo,
                                    onValueChange = { regNo = it.uppercase() },
                                    label = { Text("Registration Number (e.g. TG 16 ET 9208)") },
                                    isError = regNo.isNotEmpty() && !VehicleValidators.isValidRegNo(regNo),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = make,
                                        onValueChange = { make = it },
                                        label = { Text("Manufacturer") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedTextField(
                                        value = model,
                                        onValueChange = { model = it },
                                        label = { Text("Model") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                OutlinedTextField(
                                    value = year,
                                    onValueChange = { year = it.filter(Char::isDigit).take(4) },
                                    label = { Text("Manufacturing Year") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    FuelCategory.entries.forEach { cat ->
                                        FilterChip(
                                            selected = fuel == cat.label,
                                            onClick = { fuel = cat.label },
                                            label = { Text(cat.label) }
                                        )
                                    }
                                }
                                OutlinedTextField(
                                    value = deviceId,
                                    onValueChange = { deviceId = it.uppercase() },
                                    label = { Text("Embedded Monitoring Device ID") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Button(
                                    onClick = {
                                        if (vehicle != null) {
                                            onSaveVehicle(vehicle, regNo, make, model, fuel, year.toIntOrNull() ?: 2024, deviceId)
                                        }
                                    },
                                    enabled = vehicle != null && VehicleValidators.isValidRegNo(regNo),
                                    colors = ButtonDefaults.buttonColors(containerColor = EcoForestGreen),
                                    modifier = Modifier.fillMaxWidth().height(50.dp)
                                ) {
                                    Text("Save Vehicle Settings")
                                }
                            }
                        }
                    }

                    2 -> item {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            EcoCard {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Text("Daily Challenge & Notifications", style = MaterialTheme.typography.titleMedium, color = EcoNavy)
                                    OutlinedTextField(
                                        value = dailyLimit,
                                        onValueChange = { dailyLimit = it.filter(Char::isDigit) },
                                        label = { Text("Daily CO₂ Limit Target (g/km)") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("Threshold Warning Alerts", style = MaterialTheme.typography.bodyMedium, color = EcoNavy)
                                            Text("Warn when vehicle exceeds limit", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        Switch(checked = alertsEnabled, onCheckedChange = { alertsEnabled = it })
                                    }
                                    Button(
                                        onClick = { onSaveProfile(name, phone, dailyLimit.toDoubleOrNull() ?: 120.0, alertsEnabled) },
                                        colors = ButtonDefaults.buttonColors(containerColor = EcoForestGreen),
                                        modifier = Modifier.fillMaxWidth().height(48.dp)
                                    ) {
                                        Text("Save Preferences")
                                    }
                                }
                            }

                            // Strictly hidden from standard drivers; shown ONLY for verified administrators
                            if (isVerifiedAdmin) {
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = EcoNavy,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, tint = EcoMintContainer)
                                            Column {
                                                Text("Admin Console", style = MaterialTheme.typography.titleSmall, color = Color.White)
                                                Text("Verified administrator", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.72f))
                                            }
                                        }
                                        Button(
                                            onClick = onOpenAdminConsole,
                                            colors = ButtonDefaults.buttonColors(containerColor = EcoForestGreen),
                                            modifier = Modifier.testTag("switch_to_admin_button")
                                        ) { Text("Open") }
                                    }
                                }
                            }

                            OutlinedButton(
                                onClick = onSignOut,
                                border = BorderStroke(1.dp, EcoCritical),
                                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("sign_out_button")
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = EcoCritical)
                                Spacer(Modifier.width(8.dp))
                                Text("Sign Out", color = EcoCritical, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
    }
}
