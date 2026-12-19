package com.example.ui.screens.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AdminPage
import com.example.data.EmissionReading
import com.example.data.PollutionAlert
import com.example.data.SampleFleetData
import com.example.data.SystemSettings
import com.example.data.UserProfile
import com.example.data.Vehicle
import com.example.ui.components.EcoTrackLogoMark
import com.example.ui.theme.EcoCritical
import com.example.ui.theme.EcoCriticalContainer
import com.example.ui.theme.EcoForestGreen
import com.example.ui.theme.EcoMint
import com.example.ui.theme.EcoNavy
import com.example.ui.theme.EcoNormalContainer
import com.example.ui.theme.EcoOnCriticalContainer
import com.example.ui.theme.EcoOnNormalContainer
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private fun AdminPage.icon(): ImageVector = when (this) {
    AdminPage.DASHBOARD -> Icons.Rounded.Dashboard
    AdminPage.VEHICLES -> Icons.Rounded.DirectionsCar
    AdminPage.MONITORING -> Icons.Rounded.Sensors
    AdminPage.LIVE_TRACKING -> Icons.Rounded.LocationOn
    AdminPage.ALERTS -> Icons.Rounded.Warning
    AdminPage.ANALYTICS -> Icons.Rounded.Assessment
    AdminPage.USERS -> Icons.Rounded.Group
    AdminPage.SETTINGS -> Icons.Rounded.Settings
}

@Composable
fun AdminShellScreen(
    adminProfile: UserProfile,
    vehiclesRaw: List<Vehicle>,
    usersRaw: List<UserProfile>,
    readingsRaw: List<EmissionReading>,
    alertsRaw: List<PollutionAlert>,
    settings: SystemSettings,
    statusMessage: String?,
    errorMessage: String?,
    onClearMessages: () -> Unit,
    onSeedSampleFleet: () -> Unit,
    onAddVehicle: (String, String, String, String, String, Int, String, String, Double) -> Unit,
    onUpdateVehicle: (Vehicle, String, String, String, String, Int, String) -> Unit,
    onDeleteVehicle: (String) -> Unit,
    onToggleAlertResolved: (String, Boolean) -> Unit,
    onToggleUserStatus: (String, String) -> Unit,
    onSaveSettings: (SystemSettings) -> Unit,
    onShowFeedback: (String) -> Unit,
    onOpenDriverView: () -> Unit,
    onSignOut: () -> Unit,
) {
    var activePage by remember { mutableStateOf(AdminPage.DASHBOARD) }
    var sidebarCollapsed by remember { mutableStateOf(false) }

    val usingSampleData = vehiclesRaw.isEmpty() && readingsRaw.isEmpty()
    val vehicles = if (usingSampleData) SampleFleetData.sampleVehicles else vehiclesRaw
    val users = if (usersRaw.size <= 1 && usingSampleData) SampleFleetData.sampleUsers else usersRaw
    val readings = if (usingSampleData) SampleFleetData.sampleReadings else readingsRaw
    val alerts = if (usingSampleData && alertsRaw.isEmpty()) SampleFleetData.sampleAlerts else alertsRaw

    val unresolvedCriticalCount = remember(alerts) {
        alerts.count { !it.resolved && it.severity == "critical" }
    }
    val todayLabel = remember {
        SimpleDateFormat("EEE, dd MMM yyyy", Locale.US).format(Date())
    }

    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val isWideScreen = maxWidth >= 760.dp

        val mainContent: @Composable () -> Unit = {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
            ) {
                // Top SaaS Navigation Bar
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            if (!isWideScreen) {
                                IconButton(
                                    onClick = { scope.launch { drawerState.open() } },
                                    modifier = Modifier.testTag("admin_drawer_toggle")
                                ) {
                                    Icon(Icons.Rounded.Menu, contentDescription = "Open sidebar menu", tint = EcoNavy)
                                }
                            }
                            Column {
                                Text(
                                    text = if (activePage == AdminPage.DASHBOARD) {
                                        "Welcome back, Administrator"
                                    } else {
                                        activePage.title
                                    },
                                    style = MaterialTheme.typography.titleLarge,
                                    color = EcoNavy,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = todayLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { activePage = AdminPage.ALERTS },
                                modifier = Modifier.testTag("admin_notifications_button")
                            ) {
                                BadgedBox(
                                    badge = {
                                        if (unresolvedCriticalCount > 0) {
                                            Badge(containerColor = EcoCritical) {
                                                Text("$unresolvedCriticalCount")
                                            }
                                        }
                                    }
                                ) {
                                    Icon(
                                        Icons.Rounded.Notifications,
                                        contentDescription = "Alerts notifications",
                                        tint = EcoNavy
                                    )
                                }
                            }
                            IconButton(
                                onClick = onSignOut,
                                modifier = Modifier.testTag("admin_logout_button")
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Rounded.Logout,
                                    contentDescription = "Logout",
                                    tint = EcoCritical
                                )
                            }
                        }
                    }
                }

                // Inline Feedback Banners
                if (statusMessage != null) {
                    Surface(
                        color = EcoNormalContainer,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(statusMessage, style = MaterialTheme.typography.bodySmall, color = EcoOnNormalContainer, modifier = Modifier.weight(1f))
                            TextButton(onClick = onClearMessages) { Text("OK") }
                        }
                    }
                }
                if (errorMessage != null) {
                    Surface(
                        color = EcoCriticalContainer,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(errorMessage, style = MaterialTheme.typography.bodySmall, color = EcoOnCriticalContainer, modifier = Modifier.weight(1f))
                            TextButton(onClick = onClearMessages) { Text("Dismiss") }
                        }
                    }
                }

                // Routed Page Content
                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    when (activePage) {
                        AdminPage.DASHBOARD -> AdminDashboardPage(
                            vehicles = vehicles,
                            users = users,
                            readings = readings,
                            alerts = alerts,
                            settings = settings,
                            usingSampleData = usingSampleData,
                            onSeedSampleFleet = onSeedSampleFleet,
                            onNavigate = { activePage = it }
                        )
                        AdminPage.VEHICLES -> AdminVehiclesPage(
                            vehicles = vehicles,
                            usingSampleData = usingSampleData,
                            onAddVehicle = onAddVehicle,
                            onUpdateVehicle = onUpdateVehicle,
                            onDeleteVehicle = onDeleteVehicle,
                            onSeedSampleFleet = onSeedSampleFleet
                        )
                        AdminPage.MONITORING -> AdminPollutionMonitoringPage(
                            vehicles = vehicles,
                            readings = readings,
                            settings = settings,
                            usingSampleData = usingSampleData
                        )
                        AdminPage.LIVE_TRACKING -> AdminLiveTrackingPage(
                            vehicles = vehicles,
                            usingSampleData = usingSampleData
                        )
                        AdminPage.ALERTS -> AdminAlertsPage(
                            alerts = alerts,
                            usingSampleData = usingSampleData,
                            onToggleResolved = onToggleAlertResolved
                        )
                        AdminPage.ANALYTICS -> AdminAnalyticsReportsPage(
                            vehicles = vehicles,
                            readings = readings,
                            settings = settings,
                            usingSampleData = usingSampleData,
                            onFeedback = onShowFeedback
                        )
                        AdminPage.USERS -> AdminUsersPage(
                            users = users,
                            usingSampleData = usingSampleData,
                            onToggleUserStatus = onToggleUserStatus
                        )
                        AdminPage.SETTINGS -> AdminSystemSettingsPage(
                            adminProfile = adminProfile,
                            settings = settings,
                            onSaveSettings = onSaveSettings,
                            onOpenDriverView = onOpenDriverView,
                            onSignOut = onSignOut
                        )
                    }
                }
            }
        }

        if (isWideScreen) {
            Row(modifier = Modifier.fillMaxSize()) {
                AdminSidebar(
                    activePage = activePage,
                    collapsed = sidebarCollapsed,
                    adminName = adminProfile.displayName.ifBlank { "Administrator" },
                    adminEmail = adminProfile.email,
                    unresolvedAlerts = alerts.count { !it.resolved },
                    onSelectPage = { activePage = it },
                    onToggleCollapse = { sidebarCollapsed = !sidebarCollapsed },
                    onSignOut = onSignOut
                )
                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    mainContent()
                }
            }
        } else {
            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    ModalDrawerSheet(
                        drawerContainerColor = EcoNavy,
                        drawerContentColor = Color.White,
                        modifier = Modifier.width(270.dp)
                    ) {
                        AdminSidebar(
                            activePage = activePage,
                            collapsed = false,
                            adminName = adminProfile.displayName.ifBlank { "Administrator" },
                            adminEmail = adminProfile.email,
                            unresolvedAlerts = alerts.count { !it.resolved },
                            onSelectPage = {
                                activePage = it
                                scope.launch { drawerState.close() }
                            },
                            onToggleCollapse = null,
                            onSignOut = {
                                scope.launch { drawerState.close() }
                                onSignOut()
                            }
                        )
                    }
                }
            ) {
                mainContent()
            }
        }
    }
}

@Composable
private fun AdminSidebar(
    activePage: AdminPage,
    collapsed: Boolean,
    adminName: String,
    adminEmail: String,
    unresolvedAlerts: Int,
    onSelectPage: (AdminPage) -> Unit,
    onToggleCollapse: (() -> Unit)?,
    onSignOut: () -> Unit,
) {
    Column(
        modifier = Modifier
            .width(if (collapsed) 76.dp else 248.dp)
            .fillMaxHeight()
            .background(EcoNavy)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(vertical = 14.dp, horizontal = if (collapsed) 10.dp else 12.dp)
    ) {
        // Brand Row
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = if (collapsed) Arrangement.Center else Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                EcoTrackLogoMark(size = 38.dp, backgroundColor = EcoForestGreen)
                if (!collapsed) {
                    Column {
                        Text("EcoTrack", style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Bold)
                        Text("ADMIN CONSOLE", style = MaterialTheme.typography.labelSmall, color = EcoMint)
                    }
                }
            }
            if (onToggleCollapse != null && !collapsed) {
                IconButton(onClick = onToggleCollapse) {
                    Icon(Icons.Rounded.ChevronLeft, contentDescription = "Collapse sidebar", tint = Color.White.copy(alpha = 0.7f))
                }
            }
        }

        if (onToggleCollapse != null && collapsed) {
            IconButton(
                onClick = onToggleCollapse,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Icon(Icons.Rounded.ChevronRight, contentDescription = "Expand sidebar", tint = Color.White.copy(alpha = 0.7f))
            }
        }

        Spacer(Modifier.height(12.dp))
        HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
        Spacer(Modifier.height(10.dp))

        // Sidebar Nav Items
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            AdminPage.entries.forEach { page ->
                val selected = page == activePage
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) EcoForestGreen else Color.Transparent,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelectPage(page) }
                        .testTag("admin_nav_${page.name.lowercase()}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = if (collapsed) 0.dp else 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = if (collapsed) Arrangement.Center else Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = page.icon(),
                                contentDescription = page.title,
                                tint = if (selected) Color.White else Color.White.copy(alpha = 0.72f),
                                modifier = Modifier.size(20.dp)
                            )
                            if (!collapsed) {
                                Text(
                                    text = page.title,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) Color.White else Color.White.copy(alpha = 0.85f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        if (!collapsed && page == AdminPage.ALERTS && unresolvedAlerts > 0) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(EcoCritical)
                                    .padding(horizontal = 7.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "$unresolvedAlerts",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }

        HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
        Spacer(Modifier.height(10.dp))

        // Admin Profile Footer
        if (!collapsed) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier.size(36.dp).clip(CircleShape).background(EcoForestGreen),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Person, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(adminName, style = MaterialTheme.typography.labelLarge, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(adminEmail, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.65f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            Spacer(Modifier.height(6.dp))
        }
        Surface(
            onClick = onSignOut,
            color = Color.White.copy(alpha = 0.08f),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = "Sign out", tint = Color(0xFFFCA5A5), modifier = Modifier.size(18.dp))
                if (!collapsed) {
                    Spacer(Modifier.width(8.dp))
                    Text("Sign Out", style = MaterialTheme.typography.labelLarge, color = Color(0xFFFCA5A5))
                }
            }
        }
    }
}
