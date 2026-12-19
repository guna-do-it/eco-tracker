package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.attemptAutoSignIn
import com.example.auth.performSignOut
import com.example.data.EcoTrackRepository
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.ui.screens.admin.AdminShellScreen
import com.example.ui.screens.admin.AdminViewModel
import com.example.ui.screens.auth.AuthWelcomeScreen
import com.example.ui.screens.auth.SplashLoadingScreen
import com.example.ui.screens.auth.VehicleRegistrationOnboardingScreen
import com.example.ui.screens.user.UserHomeScreen
import com.example.ui.screens.user.UserIndexScreen
import com.example.ui.screens.user.UserSettingsScreen
import com.example.ui.screens.user.UserViewModel
import com.example.ui.theme.EcoTrackTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EcoTrackTheme {
                EcoTrackRoot()
            }
        }
    }
}

private enum class UserDestination { HOME, INDEX, SETTINGS }

@Composable
private fun EcoTrackRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var showSplash by remember { mutableStateOf(true) }
    var currentUser by remember { mutableStateOf<FirebaseUser?>(Firebase.auth.currentUser) }

    // Keep Firebase Auth state reactive
    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    // Brief branded loading splash + silent Google auto sign-in check
    LaunchedEffect(Unit) {
        var authCheckDone = false
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            scope = scope,
            onAuthSuccess = {
                currentUser = Firebase.auth.currentUser
                authCheckDone = true
            },
            onUnauthenticated = {
                authCheckDone = true
            }
        )
        delay(950L)
        while (!authCheckDone) {
            delay(100L)
        }
        showSplash = false
    }

    if (showSplash) {
        SplashLoadingScreen()
        return
    }

    val user = currentUser
    if (user == null) {
        AuthWelcomeScreen(
            onAuthSuccess = { currentUser = Firebase.auth.currentUser }
        )
    } else {
        key(user.uid) {
            AuthenticatedEcoTrackApp(
                currentUser = user,
                onSignOut = {
                    performSignOut(credentialManager, scope) {
                        currentUser = null
                    }
                }
            )
        }
    }
}

@Composable
private fun AuthenticatedEcoTrackApp(
    currentUser: FirebaseUser,
    onSignOut: () -> Unit,
) {
    val uid = currentUser.uid
    val userViewModel: UserViewModel = viewModel(
        key = "user_$uid",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                UserViewModel(EcoTrackRepository(db), uid)
            }
        }
    )

    val profileState by userViewModel.userProfile.collectAsStateWithLifecycle()
    val vehicles by userViewModel.vehicles.collectAsStateWithLifecycle()
    val readings by userViewModel.readings.collectAsStateWithLifecycle()
    val alerts by userViewModel.alerts.collectAsStateWithLifecycle()
    val transactions by userViewModel.transactions.collectAsStateWithLifecycle()
    val statusBanner by userViewModel.statusBanner.collectAsStateWithLifecycle()
    val errorBanner by userViewModel.errorBanner.collectAsStateWithLifecycle()
    val isBusy by userViewModel.isBusy.collectAsStateWithLifecycle()

    val isVerifiedAdmin = remember(currentUser.email, currentUser.isEmailVerified) {
        userViewModel.isVerifiedAdmin()
    }

    when (val state = profileState) {
        is UiState.Loading -> {
            SplashLoadingScreen(statusMessage = "Loading your EcoTrack profile...")
        }
        is UiState.Error -> {
            SplashLoadingScreen(statusMessage = state.message)
        }
        is UiState.Success -> {
            val profile = state.data
            if (profile == null) {
                VehicleRegistrationOnboardingScreen(
                    email = currentUser.email ?: "",
                    initialName = currentUser.displayName ?: "",
                    isVerifiedAdmin = isVerifiedAdmin,
                    isSubmitting = isBusy,
                    errorMessage = errorBanner,
                    onSubmit = { name, phone, role, reg, make, model, fuel, year, devId, verified ->
                        userViewModel.registerProfileAndVehicle(
                            displayName = name,
                            email = currentUser.email ?: "",
                            phone = phone,
                            requestedRole = role,
                            regNumber = reg,
                            manufacturer = make,
                            model = model,
                            fuelType = fuel,
                            manufacturingYear = year,
                            deviceId = devId,
                            deviceVerified = verified
                        )
                    },
                    onSignOut = onSignOut
                )
            } else {
                // Strict RBAC Separation: Only verified admins can EVER enter Admin View
                val hasAdminPrivilege = isVerifiedAdmin || profile.role == "admin"
                var viewingAdminConsole by remember(uid, hasAdminPrivilege) {
                    mutableStateOf(hasAdminPrivilege && profile.role == "admin")
                }

                if (viewingAdminConsole && hasAdminPrivilege) {
                    AdminConsoleEntry(
                        adminUid = uid,
                        adminProfile = profile,
                        onOpenDriverView = { viewingAdminConsole = false },
                        onSignOut = onSignOut
                    )
                } else {
                    var destination by remember { mutableStateOf(UserDestination.HOME) }
                    val primaryVehicle = vehicles.firstOrNull()

                    when (destination) {
                        UserDestination.HOME -> UserHomeScreen(
                            profile = profile,
                            vehicle = primaryVehicle,
                            readings = readings,
                            alerts = alerts,
                            transactions = transactions,
                            statusBanner = statusBanner,
                            errorBanner = errorBanner,
                            onClearBanners = { userViewModel.clearBanners() },
                            onOpenIndex = { destination = UserDestination.INDEX },
                            onOpenSettings = { destination = UserDestination.SETTINGS },
                            onVerifyDevice = { token, devId ->
                                if (primaryVehicle != null) {
                                    userViewModel.verifyDeviceHandshake(primaryVehicle, token, devId)
                                }
                            },
                            onLogReading = { co, co2, nox, hc, pm, label, range ->
                                if (primaryVehicle != null) {
                                    userViewModel.logEmissionReading(profile, primaryVehicle, co, co2, nox, hc, pm, label, range)
                                }
                            },
                            onCashOut = { amount -> userViewModel.cashOutCoins(profile, amount) },
                            onResolveAlert = { alertId -> userViewModel.resolveAlert(alertId) }
                        )
                        UserDestination.INDEX -> UserIndexScreen(
                            profile = profile,
                            transactions = transactions,
                            alerts = alerts,
                            onBack = { destination = UserDestination.HOME },
                            onResolveAlert = { alertId -> userViewModel.resolveAlert(alertId) }
                        )
                        UserDestination.SETTINGS -> UserSettingsScreen(
                            profile = profile,
                            vehicle = primaryVehicle,
                            isVerifiedAdmin = hasAdminPrivilege,
                            statusBanner = statusBanner,
                            errorBanner = errorBanner,
                            onBack = { destination = UserDestination.HOME },
                            onSaveProfile = { name, phone, limit, alertsOn ->
                                userViewModel.updateProfile(name, phone, limit, alertsOn)
                            },
                            onSaveVehicle = { veh, reg, make, model, fuel, year, devId ->
                                userViewModel.updateVehicle(veh, reg, make, model, fuel, year, devId)
                            },
                            onOpenAdminConsole = { viewingAdminConsole = true },
                            onSignOut = onSignOut
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminConsoleEntry(
    adminUid: String,
    adminProfile: UserProfile,
    onOpenDriverView: () -> Unit,
    onSignOut: () -> Unit,
) {
    val adminViewModel: AdminViewModel = viewModel(
        key = "admin_$adminUid",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                AdminViewModel(EcoTrackRepository(db), adminUid)
            }
        }
    )

    val vehicles by adminViewModel.allVehicles.collectAsStateWithLifecycle()
    val users by adminViewModel.allUsers.collectAsStateWithLifecycle()
    val readings by adminViewModel.allReadings.collectAsStateWithLifecycle()
    val alerts by adminViewModel.allAlerts.collectAsStateWithLifecycle()
    val settings by adminViewModel.settings.collectAsStateWithLifecycle()
    val statusMsg by adminViewModel.statusMessage.collectAsStateWithLifecycle()
    val errorMsg by adminViewModel.errorMessage.collectAsStateWithLifecycle()

    AdminShellScreen(
        adminProfile = adminProfile,
        vehiclesRaw = vehicles,
        usersRaw = users,
        readingsRaw = readings,
        alertsRaw = alerts,
        settings = settings,
        statusMessage = statusMsg,
        errorMessage = errorMsg,
        onClearMessages = { adminViewModel.clearMessages() },
        onSeedSampleFleet = { adminViewModel.seedSampleFleet() },
        onAddVehicle = { owner, reg, make, model, fuel, year, devId, devStatus, co2 ->
            adminViewModel.addVehicle(owner, reg, make, model, fuel, year, devId, devStatus, co2)
        },
        onUpdateVehicle = { veh, reg, make, model, fuel, year, devId ->
            adminViewModel.updateVehicle(veh, reg, make, model, fuel, year, devId)
        },
        onDeleteVehicle = { id -> adminViewModel.deleteVehicle(id) },
        onToggleAlertResolved = { id, resolved -> adminViewModel.toggleAlertResolved(id, resolved) },
        onToggleUserStatus = { id, status -> adminViewModel.toggleUserStatus(id, status) },
        onSaveSettings = { updated -> adminViewModel.saveSettings(updated) },
        onShowFeedback = { msg -> adminViewModel.showFeedback(msg) },
        onOpenDriverView = onOpenDriverView,
        onSignOut = onSignOut
    )
}
