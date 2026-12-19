package com.example.ui.screens.user

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CoinTransaction
import com.example.data.EcoTrackRepository
import com.example.data.EmissionReading
import com.example.data.PollutionAlert
import com.example.data.SystemSettings
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.Vehicle
import com.example.data.extractFirestoreErrorMessage
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class UserViewModel(
    private val repository: EcoTrackRepository,
    val currentUserId: String,
) : ViewModel() {

    val userProfile: StateFlow<UiState<UserProfile?>> = repository.observeUserProfile(currentUserId)
        .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
        .catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            emit(UiState.Error(extractFirestoreErrorMessage(error, "Unable to load profile.")))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val vehicles: StateFlow<List<Vehicle>> = repository.observeUserVehicles(currentUserId)
        .catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val readings: StateFlow<List<EmissionReading>> = repository.observeUserReadings(currentUserId)
        .catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val alerts: StateFlow<List<PollutionAlert>> = repository.observeUserAlerts(currentUserId)
        .catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val transactions: StateFlow<List<CoinTransaction>> = repository.observeUserTransactions(currentUserId)
        .catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val systemSettings: StateFlow<SystemSettings> = repository.observeSystemSettings()
        .catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            emit(SystemSettings())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), SystemSettings())

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _errorBanner = MutableStateFlow<String?>(null)
    val errorBanner: StateFlow<String?> = _errorBanner.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    fun isVerifiedAdmin(): Boolean = repository.isCurrentUserBootstrappedAdmin()

    fun clearBanners() {
        _statusBanner.value = null
        _errorBanner.value = null
    }

    fun registerProfileAndVehicle(
        displayName: String,
        email: String,
        phone: String,
        requestedRole: String,
        regNumber: String,
        manufacturer: String,
        model: String,
        fuelType: String,
        manufacturingYear: Int,
        deviceId: String,
        deviceVerified: Boolean,
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            _errorBanner.value = null
            val limit = systemSettings.value.co2Limit
            val result = repository.registerUserAndVehicle(
                displayName = displayName,
                email = email,
                phone = phone,
                requestedRole = requestedRole,
                regNumber = regNumber,
                manufacturer = manufacturer,
                model = model,
                fuelType = fuelType,
                manufacturingYear = manufacturingYear,
                deviceId = deviceId,
                deviceVerified = deviceVerified,
                dailyLimitCo2 = limit
            )
            _isBusy.value = false
            result.onFailure {
                _errorBanner.value = extractFirestoreErrorMessage(it, it.localizedMessage ?: "Registration failed.")
            }
        }
    }

    fun logEmissionReading(
        profile: UserProfile,
        vehicle: Vehicle,
        co: Double,
        co2: Double,
        nox: Double,
        hc: Double,
        pm25: Double,
        label: String,
        periodTag: String,
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            clearBanners()
            val result = repository.submitEmissionReading(
                profile = profile,
                vehicle = vehicle,
                co = co,
                co2 = co2,
                nox = nox,
                hc = hc,
                pm25 = pm25,
                label = label,
                periodTag = periodTag,
                simulated = true
            )
            _isBusy.value = false
            result.onSuccess { (status, delta) ->
                _statusBanner.value = if (delta >= 0) {
                    "Reading logged (${status.uppercase()}). +$delta Gold Coins awarded!"
                } else {
                    "Limit exceeded (${status.uppercase()})! ${delta} Gold Coins penalty applied & alert triggered."
                }
            }.onFailure {
                _errorBanner.value = extractFirestoreErrorMessage(it, "Could not save reading.")
            }
        }
    }

    fun verifyDeviceHandshake(vehicle: Vehicle, inputToken: String, deviceId: String) {
        viewModelScope.launch {
            _isBusy.value = true
            clearBanners()
            val result = repository.verifyAndUpdateVehicleDevice(vehicle, inputToken, deviceId)
            _isBusy.value = false
            result.onSuccess { matched ->
                if (matched) {
                    _statusBanner.value = "Device signal matched (TRUE). Sensor verified online."
                } else {
                    _errorBanner.value = "Device signal mismatch (FALSE). Check OBD-II device ID."
                }
            }.onFailure {
                _errorBanner.value = extractFirestoreErrorMessage(it, "Device verification failed.")
            }
        }
    }

    fun cashOutCoins(profile: UserProfile, amount: Long) {
        viewModelScope.launch {
            _isBusy.value = true
            clearBanners()
            val result = repository.convertCoinsToCash(profile, amount)
            _isBusy.value = false
            result.onSuccess { inr ->
                _statusBanner.value = "Conversion logged: $amount coins -> ₹${"%.2f".format(inr)} payout request."
            }.onFailure {
                _errorBanner.value = it.localizedMessage ?: "Conversion failed."
            }
        }
    }

    fun updateProfile(displayName: String, phone: String, dailyLimit: Double, alertsEnabled: Boolean) {
        viewModelScope.launch {
            _isBusy.value = true
            clearBanners()
            val result = repository.updateUserProfile(displayName, phone, dailyLimit, alertsEnabled)
            _isBusy.value = false
            result.onSuccess { _statusBanner.value = "Profile & challenge settings saved." }
                .onFailure { _errorBanner.value = extractFirestoreErrorMessage(it, "Failed to update profile.") }
        }
    }

    fun updateVehicle(
        vehicle: Vehicle,
        regNumber: String,
        manufacturer: String,
        model: String,
        fuelType: String,
        year: Int,
        deviceId: String,
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            clearBanners()
            val result = repository.updateVehicleDetails(vehicle, regNumber, manufacturer, model, fuelType, year, deviceId)
            _isBusy.value = false
            result.onSuccess { _statusBanner.value = "Vehicle details updated." }
                .onFailure { _errorBanner.value = extractFirestoreErrorMessage(it, "Failed to update vehicle.") }
        }
    }

    fun resolveAlert(alertId: String) {
        viewModelScope.launch {
            repository.setAlertResolved(alertId, true)
                .onFailure { _errorBanner.value = extractFirestoreErrorMessage(it, "Unable to acknowledge alert.") }
        }
    }
}
