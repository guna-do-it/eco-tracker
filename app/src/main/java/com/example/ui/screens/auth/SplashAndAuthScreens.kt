package com.example.ui.screens.auth

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.ElectricCar
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.auth.onGoogleSignInClicked
import com.example.data.FuelCategory
import com.example.data.VehicleValidators
import com.example.ui.components.EcoCard
import com.example.ui.components.EcoTrackLogoMark
import com.example.ui.theme.EcoCritical
import com.example.ui.theme.EcoCriticalContainer
import com.example.ui.theme.EcoEmerald
import com.example.ui.theme.EcoForestGreen
import com.example.ui.theme.EcoForestGreenDark
import com.example.ui.theme.EcoMint
import com.example.ui.theme.EcoMintContainer
import com.example.ui.theme.EcoNavy
import com.example.ui.theme.EcoNormal
import com.example.ui.theme.EcoNormalContainer
import com.example.ui.theme.EcoOnCriticalContainer
import com.example.ui.theme.EcoOnMintContainer
import com.example.ui.theme.EcoOnNormalContainer

@Composable
fun SplashLoadingScreen(
    statusMessage: String = "Connecting to EcoTrack telemetry...",
) {
    val infiniteTransition = rememberInfiniteTransition(label = "splash_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.55f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_alpha"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(EcoForestGreenDark, EcoForestGreen, EcoNavy)
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(32.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .size(124.dp)
                        .scale(pulseScale)
                        .alpha(glowAlpha)
                        .clip(CircleShape)
                        .background(EcoMint)
                )
                EcoTrackLogoMark(
                    size = 90.dp,
                    backgroundColor = EcoForestGreenDark
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "EcoTrack",
                style = MaterialTheme.typography.displayLarge,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Vehicle Pollution Monitoring System",
                style = MaterialTheme.typography.bodyLarge,
                color = EcoMintContainer.copy(alpha = 0.9f),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(40.dp))
            LinearProgressIndicator(
                modifier = Modifier
                    .width(200.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(50)),
                color = EcoMint,
                trackColor = Color.White.copy(alpha = 0.2f)
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = statusMessage,
                style = MaterialTheme.typography.labelMedium,
                color = Color.White.copy(alpha = 0.78f),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun AuthWelcomeScreen(
    onAuthSuccess: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Sign In, 1 = Register
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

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
                .widthIn(max = 520.dp)
                .verticalScroll(rememberScrollState())
                .padding(bottom = 28.dp)
        ) {
            // Hero Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_auth_hero_1797700201907),
                    contentDescription = "EcoTrack clean smart mobility hero illustration",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    EcoNavy.copy(alpha = 0.15f),
                                    EcoNavy.copy(alpha = 0.82f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(20.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        EcoTrackLogoMark(size = 44.dp, backgroundColor = EcoForestGreen)
                        Column {
                            Text(
                                text = "EcoTrack",
                                style = MaterialTheme.typography.headlineLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Live Emission Intelligence & Rewards",
                                style = MaterialTheme.typography.labelMedium,
                                color = EcoMint
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    tonalElevation = 1.dp
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        TabRow(
                            selectedTabIndex = selectedTab,
                            containerColor = MaterialTheme.colorScheme.surface,
                            contentColor = EcoForestGreen
                        ) {
                            Tab(
                                selected = selectedTab == 0,
                                onClick = { selectedTab = 0; errorMessage = null },
                                text = { Text("Sign In", fontWeight = FontWeight.SemiBold) },
                                modifier = Modifier.testTag("auth_tab_signin")
                            )
                            Tab(
                                selected = selectedTab == 1,
                                onClick = { selectedTab = 1; errorMessage = null },
                                text = { Text("Register", fontWeight = FontWeight.SemiBold) },
                                modifier = Modifier.testTag("auth_tab_register")
                            )
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Text(
                                text = if (selectedTab == 0) {
                                    "Welcome back to EcoTrack"
                                } else {
                                    "Register your vehicle & account"
                                },
                                style = MaterialTheme.typography.titleLarge,
                                color = EcoNavy
                            )
                            Text(
                                text = if (selectedTab == 0) {
                                    "Authenticate securely with your Google account to access your personalized emission dashboard or administrator console."
                                } else {
                                    "Step 1: Verify your identity with Google.\nStep 2: Enter your phone, vehicle number (e.g. TG 16 ET 9208), fuel type (EV / Fossil Fuel), and monitoring device ID."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            // Feature badges
                            if (selectedTab == 1) {
                                Surface(
                                    color = EcoMintContainer.copy(alpha = 0.6f),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                Icons.Rounded.DirectionsCar,
                                                contentDescription = null,
                                                tint = EcoForestGreen,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            Text(
                                                "Telangana & Indian plates (TG 16 ET 9208)",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = EcoOnMintContainer
                                            )
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                Icons.Rounded.Sensors,
                                                contentDescription = null,
                                                tint = EcoForestGreen,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            Text(
                                                "Embedded device handshake verification",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = EcoOnMintContainer
                                            )
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                Icons.Rounded.VerifiedUser,
                                                contentDescription = null,
                                                tint = EcoForestGreen,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            Text(
                                                "Role-based access (Driver vs Admin)",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = EcoOnMintContainer
                                            )
                                        }
                                    }
                                }
                            }

                            if (errorMessage != null) {
                                Surface(
                                    color = EcoCriticalContainer,
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            Icons.Rounded.ErrorOutline,
                                            contentDescription = "Error",
                                            tint = EcoCritical,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = errorMessage ?: "",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = EcoOnCriticalContainer
                                        )
                                    }
                                }
                            }

                            Button(
                                onClick = {
                                    isLoading = true
                                    errorMessage = null
                                    onGoogleSignInClicked(
                                        context = context,
                                        credentialManager = credentialManager,
                                        scope = scope,
                                        onAuthSuccess = {
                                            isLoading = false
                                            onAuthSuccess()
                                        },
                                        onAuthError = { msg ->
                                            isLoading = false
                                            errorMessage = msg
                                        },
                                        onAuthCancelled = {
                                            isLoading = false
                                        }
                                    )
                                },
                                enabled = !isLoading,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("google_sign_in_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = EcoForestGreen,
                                    contentColor = Color.White
                                )
                            ) {
                                if (isLoading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(22.dp),
                                        color = Color.White,
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.VerifiedUser,
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = if (selectedTab == 0) "Sign in with Google" else "Continue to Register with Google",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }

                            Text(
                                text = "Email/password auth is disabled in favor of verified Google Sign-In for stronger account protection.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VehicleRegistrationOnboardingScreen(
    email: String,
    initialName: String,
    isVerifiedAdmin: Boolean,
    isSubmitting: Boolean,
    errorMessage: String?,
    onSubmit: (
        displayName: String,
        phone: String,
        requestedRole: String,
        regNumber: String,
        manufacturer: String,
        model: String,
        fuelType: String,
        manufacturingYear: Int,
        deviceId: String,
        deviceVerified: Boolean,
    ) -> Unit,
    onSignOut: () -> Unit,
) {
    var fullName by remember { mutableStateOf(initialName.ifBlank { "" }) }
    var phone by remember { mutableStateOf("") }
    var regNumber by remember { mutableStateOf("") }
    var manufacturer by remember { mutableStateOf("Hyundai") }
    var model by remember { mutableStateOf("Creta SX") }
    var yearText by remember { mutableStateOf("2024") }
    var fuelType by remember { mutableStateOf(FuelCategory.Petrol.label) }
    var hasEmbeddedDevice by remember { mutableStateOf(true) }
    var deviceId by remember { mutableStateOf("ECU-TG-9208") }
    var signalInput by remember { mutableStateOf("") }
    var deviceHandshakeResult by remember { mutableStateOf<Boolean?>(null) }
    var selectedRole by remember { mutableStateOf(if (isVerifiedAdmin) "admin" else "user") }
    var localValidationError by remember { mutableStateOf<String?>(null) }

    val isFossilFuel = fuelType != FuelCategory.EV.label
    val isRegValid = VehicleValidators.isValidRegNo(regNumber)
    val expectedSignal = remember(regNumber, deviceId) {
        if (regNumber.isNotBlank() && deviceId.isNotBlank()) {
            VehicleValidators.computeDeviceHandshakeToken(regNumber, deviceId)
        } else ""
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
                .widthIn(max = 600.dp)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    EcoTrackLogoMark(size = 40.dp)
                    Column {
                        Text(
                            text = "Complete Registration",
                            style = MaterialTheme.typography.headlineMedium,
                            color = EcoNavy
                        )
                        Text(
                            text = "Link your profile, vehicle & emission monitor",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                TextButton(onClick = onSignOut) {
                    Text("Sign out")
                }
            }

            // Personal Details
            EcoCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        "Account Details",
                        style = MaterialTheme.typography.titleMedium,
                        color = EcoNavy
                    )
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it },
                        label = { Text("Full Name") },
                        leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reg_name_input")
                    )
                    OutlinedTextField(
                        value = email,
                        onValueChange = {},
                        enabled = false,
                        label = { Text("Verified Email") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("Phone Number") },
                        placeholder = { Text("+91 98765 43210") },
                        leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reg_phone_input")
                    )
                }
            }

            // Vehicle Details
            EcoCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        "Vehicle Information",
                        style = MaterialTheme.typography.titleMedium,
                        color = EcoNavy
                    )
                    OutlinedTextField(
                        value = regNumber,
                        onValueChange = { regNumber = it.uppercase() },
                        label = { Text("Vehicle Registration Number") },
                        placeholder = { Text("TG 16 ET 9208") },
                        supportingText = {
                            Text(
                                text = if (regNumber.isEmpty() || isRegValid) {
                                    "Format: e.g. TG 16 ET 9208 (State RTO Series Number)"
                                } else {
                                    "Invalid format. Example: TG 16 ET 9208"
                                },
                                color = if (regNumber.isNotEmpty() && !isRegValid) EcoCritical else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        trailingIcon = {
                            if (isRegValid) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = "Valid plate", tint = EcoNormal)
                            }
                        },
                        isError = regNumber.isNotEmpty() && !isRegValid,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reg_vehicle_number_input")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = manufacturer,
                            onValueChange = { manufacturer = it },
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
                        value = yearText,
                        onValueChange = { if (it.length <= 4) yearText = it.filter(Char::isDigit) },
                        label = { Text("Manufacturing Year") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(
                        "Fuel Type",
                        style = MaterialTheme.typography.labelLarge,
                        color = EcoNavy
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FuelCategory.entries.forEach { cat ->
                            val selected = fuelType == cat.label
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    fuelType = cat.label
                                    deviceHandshakeResult = null
                                },
                                label = { Text(cat.label) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = if (cat == FuelCategory.EV) Icons.Rounded.ElectricCar else Icons.Rounded.LocalGasStation,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = EcoMintContainer,
                                    selectedLabelColor = EcoOnMintContainer,
                                    selectedLeadingIconColor = EcoForestGreen
                                )
                            )
                        }
                    }

                    // Fossil Fuel Device Check + Handshake
                    if (isFossilFuel) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(
                                        checked = hasEmbeddedDevice,
                                        onCheckedChange = { hasEmbeddedDevice = it },
                                        modifier = Modifier.testTag("device_number_checkbox")
                                    )
                                    Column {
                                        Text(
                                            "Embedded Monitoring Device Installed",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = EcoNavy
                                        )
                                        Text(
                                            "Verify your exhaust sensor ID with EcoTrack",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                if (hasEmbeddedDevice) {
                                    OutlinedTextField(
                                        value = deviceId,
                                        onValueChange = {
                                            deviceId = it.uppercase()
                                            deviceHandshakeResult = null
                                        },
                                        label = { Text("Device Number (OBD/ECU)") },
                                        leadingIcon = { Icon(Icons.Rounded.Memory, contentDescription = null) },
                                        singleLine = true,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("reg_device_id_input")
                                    )
                                    if (expectedSignal.isNotBlank()) {
                                        Text(
                                            text = "Software signal sent: $expectedSignal",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = EcoForestGreen
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        OutlinedTextField(
                                            value = signalInput,
                                            onValueChange = { signalInput = it.uppercase() },
                                            label = { Text("Device Response Token") },
                                            placeholder = { Text(expectedSignal.ifBlank { "SIG-0000" }) },
                                            singleLine = true,
                                            modifier = Modifier.weight(1f)
                                        )
                                        OutlinedButton(
                                            onClick = {
                                                val checkToken = signalInput.ifBlank { expectedSignal }
                                                signalInput = checkToken
                                                deviceHandshakeResult = expectedSignal.isNotBlank() &&
                                                    checkToken.equals(expectedSignal, ignoreCase = true)
                                            },
                                            modifier = Modifier.height(52.dp)
                                        ) {
                                            Text("Verify")
                                        }
                                    }
                                    deviceHandshakeResult?.let { matched ->
                                        Surface(
                                            color = if (matched) EcoNormalContainer else EcoCriticalContainer,
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Text(
                                                text = if (matched) {
                                                    "Signal Match: TRUE — Embedded device authenticated."
                                                } else {
                                                    "Signal Match: FALSE — Token mismatch."
                                                },
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (matched) EcoOnNormalContainer else EcoOnCriticalContainer,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Role Selection (Backend RBAC protected)
            EcoCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Account Role",
                        style = MaterialTheme.typography.titleMedium,
                        color = EcoNavy
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        RoleChoiceChip(
                            title = "Driver / User",
                            subtitle = "Track emissions & coins",
                            icon = Icons.Rounded.Person,
                            selected = selectedRole == "user",
                            onClick = { selectedRole = "user" },
                            modifier = Modifier.weight(1f)
                        )
                        RoleChoiceChip(
                            title = "Administrator",
                            subtitle = if (isVerifiedAdmin) "Authorized account" else "Restricted access",
                            icon = Icons.Rounded.AdminPanelSettings,
                            selected = selectedRole == "admin" && isVerifiedAdmin,
                            enabled = isVerifiedAdmin,
                            onClick = { if (isVerifiedAdmin) selectedRole = "admin" },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (!isVerifiedAdmin) {
                        Text(
                            text = "Admin Dashboard access is strictly hidden from regular drivers and requires a backend-verified administrator account.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            val displayError = localValidationError ?: errorMessage
            if (displayError != null) {
                Surface(
                    color = EcoCriticalContainer,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = displayError,
                        style = MaterialTheme.typography.bodySmall,
                        color = EcoOnCriticalContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    )
                }
            }

            Button(
                onClick = {
                    localValidationError = when {
                        fullName.trim().length < 2 -> "Please enter your full name."
                        phone.trim().length < 7 -> "Please enter a valid phone number."
                        !isRegValid -> "Enter a valid vehicle number like TG 16 ET 9208."
                        isFossilFuel && hasEmbeddedDevice && !VehicleValidators.isValidDeviceId(deviceId) ->
                            "Enter a valid Device Number (5-32 alphanumeric chars)."
                        else -> null
                    }
                    if (localValidationError == null) {
                        onSubmit(
                            fullName.trim(),
                            phone.trim(),
                            selectedRole,
                            VehicleValidators.normalizeRegNo(regNumber),
                            manufacturer.trim(),
                            model.trim(),
                            fuelType,
                            yearText.toIntOrNull() ?: 2024,
                            if (isFossilFuel && hasEmbeddedDevice) deviceId.trim() else "",
                            if (isFossilFuel) (deviceHandshakeResult == true) else true
                        )
                    }
                },
                enabled = !isSubmitting,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("complete_registration_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = EcoForestGreen,
                    contentColor = Color.White
                )
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = if (selectedRole == "admin" && isVerifiedAdmin) {
                            "Register & Open Admin Panel"
                        } else {
                            "Register & Enter EcoTrack"
                        },
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun RoleChoiceChip(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    enabled: Boolean = true,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.alpha(if (enabled) 1f else 0.52f),
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) EcoMintContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) EcoForestGreen else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = if (selected) EcoForestGreen else EcoNavy,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = EcoNavy
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
