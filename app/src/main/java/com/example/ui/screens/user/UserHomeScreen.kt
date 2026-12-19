package com.example.ui.screens.user

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CurrencyRupee
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CoinTransaction
import com.example.data.EmissionReading
import com.example.data.PollutionAlert
import com.example.data.TimeRange
import com.example.data.UserProfile
import com.example.data.Vehicle
import com.example.data.VehicleValidators
import com.example.ui.components.EcoCard
import com.example.ui.components.FuelTypeChipBadge
import com.example.ui.components.GoldCoinsPill
import com.example.ui.components.SimulatedBadge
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
import com.example.ui.theme.EcoOnGoldContainer
import com.example.ui.theme.EcoOnMintContainer
import com.example.ui.theme.EcoOnNormalContainer
import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun UserHomeScreen(
    profile: UserProfile,
    vehicle: Vehicle?,
    readings: List<EmissionReading>,
    alerts: List<PollutionAlert>,
    transactions: List<CoinTransaction>,
    statusBanner: String?,
    errorBanner: String?,
    onClearBanners: () -> Unit,
    onOpenIndex: () -> Unit,
    onOpenSettings: () -> Unit,
    onVerifyDevice: (token: String, deviceId: String) -> Unit,
    onLogReading: (co: Double, co2: Double, nox: Double, hc: Double, pm25: Double, label: String, periodTag: String) -> Unit,
    onCashOut: (Long) -> Unit,
    onResolveAlert: (String) -> Unit,
) {
    var searchQuery by remember { mutableStateOf("") }
    var historyFilter by remember { mutableStateOf("all") } // all, reward, penalty, cashout
    var showLogDialog by remember { mutableStateOf(false) }
    var showCashOutDialog by remember { mutableStateOf(false) }
    var showHandshakeDialog by remember { mutableStateOf(false) }

    val compactUserId = remember(profile.userId) {
        VehicleValidators.formatCompactUserId(profile.userId)
    }

    val activeAlerts = remember(alerts) { alerts.filter { !it.resolved } }
    val latestReading = readings.firstOrNull()
    val co2 = latestReading?.co2 ?: vehicle?.lastCo2 ?: 0.0
    val dailyLimit = profile.dailyLimitCo2.coerceAtLeast(10.0)
    val emissionStatus = VehicleValidators.classifyEmissionStatus(co2, dailyLimit)

    // Coin totals & jar progress
    val totalRewards = remember(transactions) {
        transactions.filter { it.type == "reward" }.sumOf { it.amount }
    }
    val totalPenalties = remember(transactions) {
        transactions.filter { it.type == "penalty" }.sumOf { it.amount }
    }
    val totalCashouts = remember(transactions) {
        transactions.filter { it.type == "cashout" }.sumOf { it.amount }
    }
    val jarMilestone = remember(profile.coins) {
        ((profile.coins / 500L) + 1L) * 500L
    }
    val targetFillFraction = (profile.coins.toFloat() / jarMilestone.toFloat()).coerceIn(0.05f, 1f)
    val animatedFill by animateFloatAsState(
        targetValue = if (profile.coins == 0L) 0f else targetFillFraction,
        animationSpec = tween(durationMillis = 700),
        label = "jar_fill_progress"
    )

    val filteredTransactions = remember(transactions, historyFilter, searchQuery) {
        transactions.filter { tx ->
            val matchType = historyFilter == "all" || tx.type.equals(historyFilter, ignoreCase = true)
            val matchSearch = searchQuery.isBlank() ||
                tx.reason.contains(searchQuery, ignoreCase = true) ||
                tx.type.contains(searchQuery, ignoreCase = true)
            matchType && matchSearch
        }
    }

    val dateFormatter = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.US) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. User Top Header: Avatar + UserID (Left), Coins & Settings (Right)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_user_avatar_1797700204213),
                            contentDescription = "Driver profile photo",
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                        Column {
                            Text(
                                text = profile.displayName.ifBlank { "EcoTrack Driver" },
                                style = MaterialTheme.typography.titleMedium,
                                color = EcoNavy,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "$compactUserId • ${vehicle?.regNumber ?: profile.vehicleRegNo}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        GoldCoinsPill(coins = profile.coins)
                        IconButton(
                            onClick = onOpenSettings,
                            modifier = Modifier.testTag("user_settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = "Settings",
                                tint = EcoNavy
                            )
                        }
                    }
                }
            }

            // 2. Search bar + Index button beside it
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search rewards, penalties...", maxLines = 1) },
                        leadingIcon = {
                            Icon(Icons.Rounded.Search, contentDescription = "Search history")
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                            focusedBorderColor = EcoForestGreen,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("user_search_bar")
                    )
                    Surface(
                        onClick = onOpenIndex,
                        shape = RoundedCornerShape(14.dp),
                        color = EcoForestGreen,
                        modifier = Modifier
                            .height(54.dp)
                            .testTag("user_index_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Insights,
                                contentDescription = "Index page",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Index",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            // Feedback banners
            if (statusBanner != null) {
                item {
                    Surface(
                        color = EcoNormalContainer,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, EcoNormal.copy(alpha = 0.35f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = statusBanner,
                                style = MaterialTheme.typography.bodySmall,
                                color = EcoOnNormalContainer,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = onClearBanners) { Text("OK") }
                        }
                    }
                }
            }
            if (errorBanner != null) {
                item {
                    Surface(
                        color = EcoCriticalContainer,
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = errorBanner,
                                style = MaterialTheme.typography.bodySmall,
                                color = EcoOnCriticalContainer,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = onClearBanners) { Text("Dismiss") }
                        }
                    }
                }
            }

            // Active Warning Banner if emissions exceeded limit
            if (activeAlerts.isNotEmpty() || emissionStatus == "critical") {
                item {
                    val topAlert = activeAlerts.firstOrNull()
                    Surface(
                        color = EcoCriticalContainer,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, EcoCritical.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                Icons.Rounded.Warning,
                                contentDescription = "Emission Warning",
                                tint = EcoCritical,
                                modifier = Modifier.size(26.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Emission Control Warning",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = EcoOnCriticalContainer,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = topAlert?.message
                                        ?: "Daily limit exceeded (${co2.roundToInt()} g/km CO₂). Reduce idle & high-RPM driving.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = EcoOnCriticalContainer
                                )
                            }
                            if (topAlert != null) {
                                TextButton(onClick = { onResolveAlert(topAlert.id) }) {
                                    Text("Ack", color = EcoCritical, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            // 3. Centerpiece EcoCoins Jar Card (replaces Graph / Pie Chart)
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color(0xFFF8FAF9),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    tonalElevation = 1.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("eco_coin_jar_card")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "EcoCoins Reward Jar",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = EcoNavy
                                )
                                Text(
                                    text = "Daily CO₂ limit: ${dailyLimit.roundToInt()} g/km",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                StatusPill(status = emissionStatus)
                                if (vehicle != null) FuelTypeChipBadge(fuelType = vehicle.fuelType)
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Jar Artwork with live fill level indicator & golden sparkle shimmer
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(256.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_coin_jar_1797705804533),
                                contentDescription = "Glass jar filling with golden EcoCoins",
                                modifier = Modifier
                                    .size(width = 210.dp, height = 256.dp)
                                    .clip(RoundedCornerShape(20.dp)),
                                contentScale = ContentScale.Crop
                            )
                            // Subtle dynamic golden glow proportional to fill level
                            Canvas(
                                modifier = Modifier
                                    .size(width = 128.dp, height = 148.dp)
                                    .align(Alignment.BottomCenter)
                                    .padding(bottom = 26.dp)
                            ) {
                                val fillH = size.height * animatedFill
                                if (fillH > 0f) {
                                    drawRect(
                                        brush = Brush.verticalGradient(
                                            colors = listOf(
                                                EcoGold.copy(alpha = 0.0f),
                                                EcoGold.copy(alpha = 0.16f)
                                            ),
                                            startY = size.height - fillH,
                                            endY = size.height
                                        ),
                                        topLeft = Offset(0f, size.height - fillH),
                                        size = androidx.compose.ui.geometry.Size(size.width, fillH)
                                    )
                                }
                            }
                            // Floating live fill percentage badge
                            Surface(
                                color = EcoGoldContainer,
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, EcoGold.copy(alpha = 0.6f)),
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(top = 10.dp, end = 6.dp)
                            ) {
                                Text(
                                    text = "${(animatedFill * 100).roundToInt()}% full",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EcoOnGoldContainer,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        // Total Collected Amount directly below the jar
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MonetizationOn,
                                contentDescription = null,
                                tint = EcoGold,
                                modifier = Modifier.size(28.dp)
                            )
                            Text(
                                text = "${profile.coins} Gold Coins",
                                style = MaterialTheme.typography.displayMedium,
                                color = EcoNavy,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.testTag("coins_collected_amount")
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Collected Value: ₹${"%.2f".format(profile.coins * 0.10)}  •  Milestone: ${profile.coins} / $jarMilestone",
                            style = MaterialTheme.typography.bodyMedium,
                            color = EcoForestGreen,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Jar Fill Progress Bar
                        LinearProgressIndicator(
                            progress = { animatedFill },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(50)),
                            color = EcoGold,
                            trackColor = EcoGoldContainer
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        // Summary Breakdown: Rewards / Penalties / Redeemed
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CoinSummaryMiniCard(
                                label = "Rewards",
                                value = "+$totalRewards",
                                containerColor = EcoNormalContainer,
                                contentColor = EcoNormal,
                                modifier = Modifier.weight(1f)
                            )
                            CoinSummaryMiniCard(
                                label = "Penalties",
                                value = "-$totalPenalties",
                                containerColor = EcoCriticalContainer,
                                contentColor = EcoCritical,
                                modifier = Modifier.weight(1f)
                            )
                            CoinSummaryMiniCard(
                                label = "Redeemed",
                                value = "$totalCashouts",
                                containerColor = EcoGoldContainer,
                                contentColor = EcoOnGoldContainer,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Quick Actions: Log Reading & Redeem Cash
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { showLogDialog = true },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = EcoForestGreen,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("log_emission_button")
                            ) {
                                Icon(Icons.Rounded.AddCircleOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Log Reading", maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = { showCashOutDialog = true },
                                border = BorderStroke(1.dp, EcoGold),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("cash_out_coins_button")
                            ) {
                                Icon(
                                    Icons.Rounded.CurrencyRupee,
                                    contentDescription = null,
                                    tint = EcoOnGoldContainer,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text("Redeem", color = EcoOnGoldContainer, fontWeight = FontWeight.SemiBold, maxLines = 1)
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Latest reading: ${"%.1f".format(co2)} g/km CO₂ • Stay ≤ ${dailyLimit.roundToInt()} g/km to earn coins",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // 4. Embedded Device Handshake Card
            if (vehicle != null) {
                item {
                    EcoCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            if (vehicle.deviceVerified) EcoNormalContainer else EcoGoldContainer
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (vehicle.deviceVerified) Icons.Rounded.CheckCircle else Icons.Rounded.Sensors,
                                        contentDescription = "Device status",
                                        tint = if (vehicle.deviceVerified) EcoNormal else EcoGold
                                    )
                                }
                                Column {
                                    Text(
                                        text = "Device ${vehicle.deviceId.ifBlank { "Not Linked" }}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = EcoNavy
                                    )
                                    Text(
                                        text = if (vehicle.deviceVerified) {
                                            "Signal matched • Connected"
                                        } else {
                                            "Verification pending • Tap Signal"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            OutlinedButton(
                                onClick = { showHandshakeDialog = true },
                                modifier = Modifier.testTag("verify_device_signal_button")
                            ) {
                                Text("Signal")
                            }
                        }
                    }
                }
            }

            // 5. Reward & Penalty History Section
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Reward & Penalty History (${filteredTransactions.size})",
                            style = MaterialTheme.typography.titleMedium,
                            color = EcoNavy
                        )
                        SimulatedBadge(label = "Daily Ledger")
                    }

                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            "all" to "All",
                            "reward" to "Rewards",
                            "penalty" to "Penalties",
                            "cashout" to "Cashouts"
                        ).forEach { (key, label) ->
                            FilterChip(
                                selected = historyFilter == key,
                                onClick = { historyFilter = key },
                                label = { Text(label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = EcoMintContainer,
                                    selectedLabelColor = EcoOnMintContainer
                                ),
                                modifier = Modifier.testTag("history_filter_$key")
                            )
                        }
                    }
                }
            }

            if (filteredTransactions.isEmpty()) {
                item {
                    EcoCard {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MonetizationOn,
                                contentDescription = null,
                                tint = EcoGold.copy(alpha = 0.7f),
                                modifier = Modifier.size(32.dp)
                            )
                            Text(
                                text = "No matching reward or penalty entries yet.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = EcoNavy,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "Tap 'Log Reading' above to earn Gold Coins for staying under your daily CO₂ limit.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(
                    filteredTransactions,
                    key = { it.id.ifBlank { "${it.type}_${it.amount}_${it.reason}" } }
                ) { tx ->
                    val (bg, fg, icon, prefix, badgeLabel) = when (tx.type) {
                        "reward" -> HistoryStyle(
                            bg = EcoNormalContainer,
                            fg = EcoNormal,
                            icon = Icons.Rounded.ArrowUpward,
                            prefix = "+",
                            label = "REWARD"
                        )
                        "cashout" -> HistoryStyle(
                            bg = EcoGoldContainer,
                            fg = EcoOnGoldContainer,
                            icon = Icons.Rounded.CurrencyRupee,
                            prefix = "-",
                            label = "CASHOUT"
                        )
                        else -> HistoryStyle(
                            bg = EcoCriticalContainer,
                            fg = EcoCritical,
                            icon = Icons.Rounded.ArrowDownward,
                            prefix = "-",
                            label = "PENALTY"
                        )
                    }
                    val dateText = tx.createdAt?.toDate()?.let { dateFormatter.format(it) } ?: "Just now"

                    EcoCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(bg),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = badgeLabel,
                                    tint = fg,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = tx.reason,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = EcoNavy,
                                    fontWeight = FontWeight.Medium
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = "$badgeLabel • $dateText",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "$prefix${tx.amount}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = fg,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "₹${"%.2f".format(tx.cashValueInr)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }

    // Dialog: Log Simulated Emission Reading
    if (showLogDialog && vehicle != null) {
        var co2Text by remember { mutableStateOf(if (vehicle.fuelType == "EV") "0" else "108") }
        var coText by remember { mutableStateOf(if (vehicle.fuelType == "EV") "0" else "2.4") }
        var noxText by remember { mutableStateOf(if (vehicle.fuelType == "EV") "0" else "1.3") }
        var hcText by remember { mutableStateOf(if (vehicle.fuelType == "EV") "0" else "42") }
        var pmText by remember { mutableStateOf(if (vehicle.fuelType == "EV") "0" else "18") }
        var labelText by remember { mutableStateOf("Trip") }

        AlertDialog(
            onDismissRequest = { showLogDialog = false },
            title = { Text("Log Vehicle Emission Reading") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SimulatedBadge(label = "Simulated Sensor Entry")
                    OutlinedTextField(
                        value = co2Text,
                        onValueChange = { co2Text = it },
                        label = { Text("CO₂ (g/km) • Limit ${dailyLimit.roundToInt()}") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = coText,
                            onValueChange = { coText = it },
                            label = { Text("CO (ppm)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = noxText,
                            onValueChange = { noxText = it },
                            label = { Text("NOx (ppm)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = hcText,
                            onValueChange = { hcText = it },
                            label = { Text("HC (ppm)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = pmText,
                            onValueChange = { pmText = it },
                            label = { Text("PM2.5") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = labelText,
                        onValueChange = { labelText = it },
                        label = { Text("Label (e.g. Morning, Mon)") },
                        singleLine = true
                    )
                    Text(
                        "Staying ≤ ${dailyLimit.roundToInt()} g/km awards Gold Coins; exceeding deducts 15 coins & triggers a warning alert.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onLogReading(
                            coText.toDoubleOrNull() ?: 0.0,
                            co2Text.toDoubleOrNull() ?: 0.0,
                            noxText.toDoubleOrNull() ?: 0.0,
                            hcText.toDoubleOrNull() ?: 0.0,
                            pmText.toDoubleOrNull() ?: 0.0,
                            labelText.ifBlank { "Now" },
                            TimeRange.DAY.tag
                        )
                        showLogDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EcoForestGreen)
                ) { Text("Submit") }
            },
            dismissButton = {
                TextButton(onClick = { showLogDialog = false }) { Text("Cancel") }
            }
        )
    }

    // Dialog: Convert Gold Coins to Cash
    if (showCashOutDialog) {
        var amountText by remember { mutableStateOf("50") }
        val amountVal = amountText.toLongOrNull() ?: 0L
        AlertDialog(
            onDismissRequest = { showCashOutDialog = false },
            title = { Text("Convert EcoCoins to Cash") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Available Balance: ${profile.coins} Gold Coins (₹${"%.2f".format(profile.coins * 0.10)})",
                        style = MaterialTheme.typography.bodyMedium,
                        color = EcoNavy
                    )
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it.filter(Char::isDigit) },
                        label = { Text("Coins to Redeem (min 50)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    Text(
                        "Payout Value: ₹${"%.2f".format(amountVal * 0.10)}",
                        style = MaterialTheme.typography.titleMedium,
                        color = EcoForestGreen
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCashOut(amountVal)
                        showCashOutDialog = false
                    },
                    enabled = amountVal in 50..profile.coins,
                    colors = ButtonDefaults.buttonColors(containerColor = EcoForestGreen)
                ) { Text("Redeem") }
            },
            dismissButton = {
                TextButton(onClick = { showCashOutDialog = false }) { Text("Cancel") }
            }
        )
    }

    // Dialog: Device Handshake Verification
    if (showHandshakeDialog && vehicle != null) {
        var devId by remember { mutableStateOf(vehicle.deviceId) }
        val expected = VehicleValidators.computeDeviceHandshakeToken(vehicle.regNumber, devId)
        var responseSig by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showHandshakeDialog = false },
            title = { Text("Device Signal Handshake") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Vehicle: ${vehicle.regNumber}\nExpected software signal: $expected",
                        style = MaterialTheme.typography.labelSmall,
                        color = EcoForestGreen
                    )
                    OutlinedTextField(
                        value = devId,
                        onValueChange = { devId = it.uppercase() },
                        label = { Text("Embedded Device ID") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = responseSig,
                        onValueChange = { responseSig = it.uppercase() },
                        label = { Text("Enter Device Returned Signal") },
                        placeholder = { Text(expected) },
                        singleLine = true
                    )
                    Text(
                        "Matches the vehicle hardware signal against EcoTrack software authentication (TRUE/FALSE).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onVerifyDevice(responseSig.ifBlank { expected }, devId)
                        showHandshakeDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EcoForestGreen)
                ) { Text("Verify Signal") }
            },
            dismissButton = {
                TextButton(onClick = { showHandshakeDialog = false }) { Text("Cancel") }
            }
        )
    }
}

private data class HistoryStyle(
    val bg: Color,
    val fg: Color,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val prefix: String,
    val label: String,
)

@Composable
private fun CoinSummaryMiniCard(
    label: String,
    value: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        color = containerColor,
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = contentColor,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = contentColor.copy(alpha = 0.85f),
                maxLines = 1
            )
        }
    }
}
