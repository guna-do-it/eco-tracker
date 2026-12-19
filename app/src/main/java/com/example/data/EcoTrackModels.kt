package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

const val BOOTSTRAPPED_ADMIN_EMAIL = "kolasanigunasai@gmail.com"
const val SYSTEM_SETTINGS_DOC_ID = "thresholds"

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val phone: String = "",
    val role: String = "user",
    val status: String = "active",
    val vehicleRegNo: String = "",
    val coins: Long = 0L,
    val dailyLimitCo2: Double = 120.0,
    val alertsEnabled: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class Vehicle(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val ownerName: String = "",
    val regNumber: String = "",
    val manufacturer: String = "",
    val model: String = "",
    val fuelType: String = "Petrol",
    val manufacturingYear: Long = 2024L,
    val deviceId: String = "",
    val deviceVerified: Boolean = false,
    val deviceStatus: String = "online",
    val lat: Double = 17.3850,
    val lng: Double = 78.4867,
    val lastCo2: Double = 0.0,
    val lastStatus: String = "normal",
    val simulatedData: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class EmissionReading(
    @DocumentId val id: String = "",
    val userId: String = "",
    val vehicleId: String = "",
    val regNumber: String = "",
    val fuelType: String = "Petrol",
    val co: Double = 0.0,
    val co2: Double = 0.0,
    val nox: Double = 0.0,
    val hc: Double = 0.0,
    val pm25: Double = 0.0,
    val dailyLimit: Double = 120.0,
    val status: String = "normal",
    val periodTag: String = "day",
    val label: String = "",
    val simulatedData: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class PollutionAlert(
    @DocumentId val id: String = "",
    val userId: String = "",
    val vehicleId: String = "",
    val regNumber: String = "",
    val pollutant: String = "CO2",
    val measuredValue: Double = 0.0,
    val thresholdValue: Double = 120.0,
    val severity: String = "warning",
    val message: String = "",
    val resolved: Boolean = false,
    val simulatedData: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CoinTransaction(
    @DocumentId val id: String = "",
    val userId: String = "",
    val type: String = "reward",
    val amount: Long = 0L,
    val cashValueInr: Double = 0.0,
    val reason: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class SystemSettings(
    @DocumentId val id: String = "",
    val co2Limit: Double = 120.0,
    val coLimit: Double = 4.5,
    val noxLimit: Double = 2.0,
    val hcLimit: Double = 100.0,
    val pm25Limit: Double = 35.0,
    val pollingIntervalSec: Long = 5L,
    val strictHandshake: Boolean = true,
    val criticalNotifications: Boolean = true,
    val dailyDigest: Boolean = true,
    val updatedBy: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

object VehicleValidators {
    // Supports Indian/Telangana format e.g. "TG 16 ET 9208" or "TS 09 EF 4421"
    private val REG_NO_REGEX = Regex("^[A-Z]{2}\\s\\d{2}\\s[A-Z]{1,2}\\s\\d{4}$")

    fun normalizeRegNo(raw: String): String {
        val cleaned = raw.uppercase().replace(Regex("\\s+"), " ").trim()
        return cleaned
    }

    fun isValidRegNo(raw: String): Boolean {
        return REG_NO_REGEX.matches(normalizeRegNo(raw))
    }

    fun isValidDeviceId(raw: String): Boolean {
        val trimmed = raw.trim()
        return trimmed.length in 5..32 && trimmed.matches(Regex("^[A-Za-z0-9_\\-]+$"))
    }

    fun classifyEmissionStatus(co2: Double, limit: Double): String {
        if (limit <= 0.0) return if (co2 <= 0.5) "normal" else "warning"
        val ratio = co2 / limit
        return when {
            ratio > 1.15 -> "critical"
            ratio > 0.90 -> "warning"
            else -> "normal"
        }
    }

    fun computeDeviceHandshakeToken(regNumber: String, deviceId: String): String {
        val normReg = normalizeRegNo(regNumber).replace(" ", "")
        val normDev = deviceId.uppercase().trim()
        val combined = "$normReg:$normDev"
        var hash = 7
        for (ch in combined) {
            hash = (hash * 31 + ch.code) and 0x7FFFFFFF
        }
        return "SIG-${(hash % 9000 + 1000)}"
    }

    fun formatCompactUserId(uid: String): String {
        val clean = uid.filter { it.isLetterOrDigit() }.uppercase()
        return "ET-${clean.takeLast(4).ifEmpty { "0001" }}"
    }
}

enum class FuelCategory(val label: String) {
    EV("EV"),
    Petrol("Petrol"),
    Diesel("Diesel"),
    Gas("Gas")
}

enum class TimeRange(val label: String, val tag: String) {
    DAY("Day", "day"),
    WEEK("Week", "week"),
    MONTH("Month", "month")
}

enum class AdminPage(val title: String) {
    DASHBOARD("Dashboard"),
    VEHICLES("Vehicle Management"),
    MONITORING("Pollution Monitoring"),
    LIVE_TRACKING("Live Tracking"),
    ALERTS("Alerts Management"),
    ANALYTICS("Analytics & Reports"),
    USERS("User Management"),
    SETTINGS("System Settings"),
}
