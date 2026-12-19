package com.example.ui.screens.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.EcoTrackRepository
import com.example.data.EmissionReading
import com.example.data.PollutionAlert
import com.example.data.SystemSettings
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
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AdminViewModel(
    private val repository: EcoTrackRepository,
    val adminUid: String,
) : ViewModel() {

    val allVehicles: StateFlow<List<Vehicle>> = repository.observeAllVehicles()
        .catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>().firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            _errorMessage.value = extractFirestoreErrorMessage(error, "Unable to load vehicles.")
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val allUsers: StateFlow<List<UserProfile>> = repository.observeAllUsers()
        .catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>().firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val allReadings: StateFlow<List<EmissionReading>> = repository.observeAllReadings()
        .catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>().firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val allAlerts: StateFlow<List<PollutionAlert>> = repository.observeAllAlerts()
        .catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>().firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val settings: StateFlow<SystemSettings> = repository.observeSystemSettings()
        .catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>().firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            emit(SystemSettings())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), SystemSettings())

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    fun clearMessages() {
        _statusMessage.value = null
        _errorMessage.value = null
    }

    fun seedSampleFleet() {
        viewModelScope.launch {
            _isBusy.value = true
            clearMessages()
            val result = repository.seedSampleFleetData()
            _isBusy.value = false
            result.onSuccess {
                _statusMessage.value = "Sample fleet vehicles, readings, and alerts seeded to Firestore (marked simulated)."
            }.onFailure {
                _errorMessage.value = extractFirestoreErrorMessage(it, "Failed to seed sample fleet.")
            }
        }
    }

    fun addVehicle(
        ownerName: String,
        regNumber: String,
        manufacturer: String,
        model: String,
        fuelType: String,
        year: Int,
        deviceId: String,
        deviceStatus: String,
        co2: Double,
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            clearMessages()
            val result = repository.adminAddVehicle(
                ownerName, regNumber, manufacturer, model, fuelType, year, deviceId, deviceStatus, co2
            )
            _isBusy.value = false
            result.onSuccess { _statusMessage.value = "Vehicle $regNumber added." }
                .onFailure { _errorMessage.value = extractFirestoreErrorMessage(it, it.localizedMessage ?: "Failed to add vehicle.") }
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
            clearMessages()
            val result = repository.updateVehicleDetails(vehicle, regNumber, manufacturer, model, fuelType, year, deviceId)
            _isBusy.value = false
            result.onSuccess { _statusMessage.value = "Vehicle updated." }
                .onFailure { _errorMessage.value = extractFirestoreErrorMessage(it, "Failed to update vehicle.") }
        }
    }

    fun deleteVehicle(vehicleId: String) {
        viewModelScope.launch {
            _isBusy.value = true
            clearMessages()
            val result = repository.adminDeleteVehicle(vehicleId)
            _isBusy.value = false
            result.onSuccess { _statusMessage.value = "Vehicle record deleted." }
                .onFailure { _errorMessage.value = extractFirestoreErrorMessage(it, "Failed to delete vehicle.") }
        }
    }

    fun toggleAlertResolved(alertId: String, resolved: Boolean) {
        viewModelScope.launch {
            repository.setAlertResolved(alertId, resolved)
                .onSuccess { _statusMessage.value = if (resolved) "Alert resolved." else "Alert reopened." }
                .onFailure { _errorMessage.value = extractFirestoreErrorMessage(it, "Unable to update alert.") }
        }
    }

    fun toggleUserStatus(userId: String, newStatus: String) {
        viewModelScope.launch {
            repository.setUserAccountStatus(userId, newStatus)
                .onSuccess { _statusMessage.value = "User account marked $newStatus." }
                .onFailure { _errorMessage.value = extractFirestoreErrorMessage(it, "Unable to update user status.") }
        }
    }

    fun saveSettings(updated: SystemSettings) {
        viewModelScope.launch {
            _isBusy.value = true
            clearMessages()
            val result = repository.saveSystemSettings(updated)
            _isBusy.value = false
            result.onSuccess { _statusMessage.value = "System thresholds & configuration saved." }
                .onFailure { _errorMessage.value = extractFirestoreErrorMessage(it, "Failed to save settings.") }
        }
    }

    fun showFeedback(msg: String) {
        _statusMessage.value = msg
    }
}
