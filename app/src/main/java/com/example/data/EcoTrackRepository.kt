package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlin.math.max
import kotlin.math.roundToInt

class EcoTrackRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        check(!uid.isNullOrBlank()) { "User must be signed in with Google before accessing Firestore." }
        return uid
    }

    fun isCurrentUserBootstrappedAdmin(): Boolean {
        val user = auth.currentUser ?: return false
        return user.email.equals(BOOTSTRAPPED_ADMIN_EMAIL, ignoreCase = true) && user.isEmailVerified
    }

    // --- Real-time Observers (Query.snapshots() with ServerTimestampBehavior.ESTIMATE) ---

    fun observeUserProfile(userId: String): Flow<UserProfile?> =
        db.collection("users").document(userId)
            .snapshots()
            .map { snapshot ->
                if (!snapshot.exists()) null
                else snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .catch { error ->
                if (error is CancellationException) throw error
                if (auth.currentUser?.uid == userId) {
                    handleFirestoreError(error, OperationType.GET, "users/$userId")
                }
                throw error
            }

    fun observeUserVehicles(userId: String): Flow<List<Vehicle>> =
        db.collection("vehicles")
            .whereEqualTo("ownerId", userId)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(Vehicle::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
            }

    fun observeUserReadings(userId: String): Flow<List<EmissionReading>> =
        db.collection("emission_readings")
            .whereEqualTo("userId", userId)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(EmissionReading::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }

    fun observeUserAlerts(userId: String): Flow<List<PollutionAlert>> =
        db.collection("alerts")
            .whereEqualTo("userId", userId)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(PollutionAlert::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }

    fun observeUserTransactions(userId: String): Flow<List<CoinTransaction>> =
        db.collection("coin_transactions")
            .whereEqualTo("userId", userId)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(CoinTransaction::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }

    fun observeSystemSettings(): Flow<SystemSettings> =
        db.collection("system_settings").document(SYSTEM_SETTINGS_DOC_ID)
            .snapshots()
            .map { snapshot ->
                snapshot.toObject(SystemSettings::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    ?: SystemSettings()
            }

    // --- Admin-only Collection Observers ---

    fun observeAllUsers(): Flow<List<UserProfile>> =
        db.collection("users")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }

    fun observeAllVehicles(): Flow<List<Vehicle>> =
        db.collection("vehicles")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(Vehicle::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
            }

    fun observeAllReadings(): Flow<List<EmissionReading>> =
        db.collection("emission_readings")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(EmissionReading::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }

    fun observeAllAlerts(): Flow<List<PollutionAlert>> =
        db.collection("alerts")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(PollutionAlert::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }

    suspend fun checkIsAdminDocument(uid: String): Boolean {
        if (isCurrentUserBootstrappedAdmin()) return true
        return try {
            val doc = db.collection("admins").document(uid).get().await()
            doc.exists()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            false
        }
    }

    // --- Onboarding / Registration ---

    suspend fun registerUserAndVehicle(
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
        dailyLimitCo2: Double,
    ): Result<Unit> {
        return try {
            val uid = requireUserId()
            val normReg = VehicleValidators.normalizeRegNo(regNumber)
            require(displayName.trim().length in 2..80) { "Please enter your full name (2-80 characters)." }
            require(VehicleValidators.isValidRegNo(normReg)) {
                "Vehicle number must match format like TG 16 ET 9208."
            }
            val effectiveRole = if (requestedRole == "admin" && isCurrentUserBootstrappedAdmin()) "admin" else "user"
            val startingCoins = if (fuelType == "EV") 100L else 50L
            val sanitizedDevice = deviceId.trim().ifEmpty {
                if (fuelType == "EV") "EV-TELE-${normReg.takeLast(4)}" else "ECU-UNSET"
            }
            val userPayload = mapOf(
                "userId" to uid,
                "displayName" to displayName.trim().take(80),
                "email" to email.trim().take(120),
                "phone" to phone.trim().take(24),
                "role" to effectiveRole,
                "status" to "active",
                "vehicleRegNo" to normReg,
                "coins" to startingCoins,
                "dailyLimitCo2" to dailyLimitCo2.coerceIn(10.0, 1000.0),
                "alertsEnabled" to true,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            db.collection("users").document(uid).set(userPayload).await()

            val vehRef = db.collection("vehicles").document()
            val initialCo2 = when (fuelType) {
                "EV" -> 0.0
                "Gas" -> 88.0
                "Petrol" -> 108.0
                else -> 124.0
            }
            val status = VehicleValidators.classifyEmissionStatus(initialCo2, dailyLimitCo2)
            val vehPayload = mapOf(
                "ownerId" to uid,
                "ownerName" to displayName.trim().take(80),
                "regNumber" to normReg,
                "manufacturer" to manufacturer.trim().ifEmpty { "Unknown" }.take(60),
                "model" to model.trim().ifEmpty { "Standard" }.take(60),
                "fuelType" to fuelType,
                "manufacturingYear" to manufacturingYear.coerceIn(1980, 2035),
                "deviceId" to sanitizedDevice.take(40),
                "deviceVerified" to deviceVerified,
                "deviceStatus" to if (deviceVerified) "online" else "warning",
                "lat" to 17.4239,
                "lng" to 78.4738,
                "lastCo2" to initialCo2,
                "lastStatus" to status,
                "simulatedData" to true,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            vehRef.set(vehPayload).await()

            // Initial welcome coin reward transaction
            db.collection("coin_transactions").document().set(
                mapOf(
                    "userId" to uid,
                    "type" to "reward",
                    "amount" to startingCoins,
                    "cashValueInr" to (startingCoins * 0.10),
                    "reason" to if (fuelType == "EV") "EV Clean Mobility Welcome Bonus" else "EcoTrack Registration Bonus",
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            ).await()

            // Seed a baseline simulated reading so user chart immediately displays data clearly marked
            db.collection("emission_readings").document().set(
                mapOf(
                    "userId" to uid,
                    "vehicleId" to vehRef.id,
                    "regNumber" to normReg,
                    "fuelType" to fuelType,
                    "co" to if (fuelType == "EV") 0.0 else 2.2,
                    "co2" to initialCo2,
                    "nox" to if (fuelType == "EV") 0.0 else 1.2,
                    "hc" to if (fuelType == "EV") 0.0 else 44.0,
                    "pm25" to if (fuelType == "EV") 0.0 else 16.5,
                    "dailyLimit" to dailyLimitCo2,
                    "status" to status,
                    "periodTag" to "day",
                    "label" to "Today",
                    "simulatedData" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            ).await()

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/${auth.currentUser?.uid}")
            Result.failure(e)
        }
    }

    // --- User Profile & Vehicle Updates ---

    suspend fun updateUserProfile(
        displayName: String,
        phone: String,
        dailyLimitCo2: Double,
        alertsEnabled: Boolean,
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        return try {
            require(displayName.trim().length in 2..80) { "Name must be 2-80 characters." }
            db.collection("users").document(uid).update(
                mapOf(
                    "displayName" to displayName.trim().take(80),
                    "phone" to phone.trim().take(24),
                    "dailyLimitCo2" to dailyLimitCo2.coerceIn(10.0, 1000.0),
                    "alertsEnabled" to alertsEnabled,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/$uid")
            Result.failure(e)
        }
    }

    suspend fun verifyAndUpdateVehicleDevice(
        vehicle: Vehicle,
        inputSignalToken: String,
        deviceId: String,
    ): Result<Boolean> {
        return try {
            val uid = requireUserId()
            val expected = VehicleValidators.computeDeviceHandshakeToken(vehicle.regNumber, deviceId)
            val matched = inputSignalToken.trim().equals(expected, ignoreCase = true)
            if (vehicle.id.isNotBlank()) {
                db.collection("vehicles").document(vehicle.id).update(
                    mapOf(
                        "deviceId" to deviceId.trim().take(40),
                        "deviceVerified" to matched,
                        "deviceStatus" to if (matched) "online" else "warning",
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(matched)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "vehicles/${vehicle.id}")
            Result.failure(e)
        }
    }

    suspend fun updateVehicleDetails(
        vehicle: Vehicle,
        regNumber: String,
        manufacturer: String,
        model: String,
        fuelType: String,
        manufacturingYear: Int,
        deviceId: String,
    ): Result<Unit> {
        return try {
            val uid = requireUserId()
            val normReg = VehicleValidators.normalizeRegNo(regNumber)
            require(VehicleValidators.isValidRegNo(normReg)) {
                "Registration number must match format TG 16 ET 9208."
            }
            db.collection("vehicles").document(vehicle.id).update(
                mapOf(
                    "regNumber" to normReg,
                    "manufacturer" to manufacturer.trim().take(60),
                    "model" to model.trim().take(60),
                    "fuelType" to fuelType,
                    "manufacturingYear" to manufacturingYear.coerceIn(1980, 2035),
                    "deviceId" to deviceId.trim().take(40),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            if (vehicle.ownerId == uid) {
                db.collection("users").document(uid).update(
                    mapOf(
                        "vehicleRegNo" to normReg,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "vehicles/${vehicle.id}")
            Result.failure(e)
        }
    }

    // --- Emission Reading Logging + Automatic Challenge Reward / Penalty + Alerts ---

    suspend fun submitEmissionReading(
        profile: UserProfile,
        vehicle: Vehicle,
        co: Double,
        co2: Double,
        nox: Double,
        hc: Double,
        pm25: Double,
        label: String,
        periodTag: String,
        simulated: Boolean = true,
    ): Result<Pair<String, Long>> {
        return try {
            val uid = requireUserId()
            val limit = profile.dailyLimitCo2.coerceAtLeast(10.0)
            val status = VehicleValidators.classifyEmissionStatus(co2, limit)
            val readingRef = db.collection("emission_readings").document()
            readingRef.set(
                mapOf(
                    "userId" to vehicle.ownerId.ifBlank { uid },
                    "vehicleId" to vehicle.id.ifBlank { "veh_pending" },
                    "regNumber" to vehicle.regNumber,
                    "fuelType" to vehicle.fuelType,
                    "co" to co.coerceIn(0.0, 500.0),
                    "co2" to co2.coerceIn(0.0, 5000.0),
                    "nox" to nox.coerceIn(0.0, 500.0),
                    "hc" to hc.coerceIn(0.0, 500.0),
                    "pm25" to pm25.coerceIn(0.0, 1000.0),
                    "dailyLimit" to limit,
                    "status" to status,
                    "periodTag" to periodTag,
                    "label" to label.ifBlank { "Now" }.take(24),
                    "simulatedData" to simulated,
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            ).await()

            if (vehicle.id.isNotBlank()) {
                db.collection("vehicles").document(vehicle.id).update(
                    mapOf(
                        "lastCo2" to co2.coerceIn(0.0, 5000.0),
                        "lastStatus" to status,
                        "deviceStatus" to if (status == "critical") "warning" else "online",
                        "simulatedData" to simulated,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }

            // Challenge reward vs penalty
            val deltaCoins: Long = when {
                co2 <= limit -> if (vehicle.fuelType == "EV") 50L else 25L
                else -> -15L
            }
            val newCoins = max(0L, profile.coins + deltaCoins)

            if (vehicle.ownerId == uid || profile.userId == uid) {
                db.collection("users").document(uid).update(
                    mapOf(
                        "coins" to newCoins,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()

                val txType = if (deltaCoins >= 0) "reward" else "penalty"
                val reason = if (deltaCoins >= 0) {
                    "Daily limit met (${co2.roundToInt()} / ${limit.roundToInt()} g/km CO₂)"
                } else {
                    "Exceeded daily limit (${co2.roundToInt()} > ${limit.roundToInt()} g/km CO₂)"
                }
                db.collection("coin_transactions").document().set(
                    mapOf(
                        "userId" to uid,
                        "type" to txType,
                        "amount" to kotlin.math.abs(deltaCoins),
                        "cashValueInr" to (kotlin.math.abs(deltaCoins) * 0.10),
                        "reason" to reason,
                        "createdAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }

            // Create warning/critical alert automatically if exceeded
            if (status == "warning" || status == "critical") {
                db.collection("alerts").document().set(
                    mapOf(
                        "userId" to vehicle.ownerId.ifBlank { uid },
                        "vehicleId" to vehicle.id.ifBlank { "veh_pending" },
                        "regNumber" to vehicle.regNumber,
                        "pollutant" to "CO2",
                        "measuredValue" to co2,
                        "thresholdValue" to limit,
                        "severity" to status,
                        "message" to "Vehicle ${vehicle.regNumber} recorded ${co2.roundToInt()} g/km CO₂ (limit ${limit.roundToInt()} g/km).",
                        "resolved" to false,
                        "simulatedData" to simulated,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }

            Result.success(status to deltaCoins)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "emission_readings")
            Result.failure(e)
        }
    }

    suspend fun convertCoinsToCash(profile: UserProfile, coinsToConvert: Long): Result<Double> {
        return try {
            val uid = requireUserId()
            require(coinsToConvert >= 50L) { "Minimum conversion is 50 Gold Coins (₹5.00)." }
            require(coinsToConvert <= profile.coins) { "Insufficient Gold Coins balance." }
            val cashValue = coinsToConvert * 0.10
            val updatedCoins = profile.coins - coinsToConvert
            db.collection("users").document(uid).update(
                mapOf(
                    "coins" to updatedCoins,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            db.collection("coin_transactions").document().set(
                mapOf(
                    "userId" to uid,
                    "type" to "cashout",
                    "amount" to coinsToConvert,
                    "cashValueInr" to cashValue,
                    "reason" to "Converted $coinsToConvert Gold Coins to ₹${"%.2f".format(cashValue)} payout request",
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(cashValue)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "coin_transactions")
            Result.failure(e)
        }
    }

    // --- Admin Actions ---

    suspend fun adminAddVehicle(
        ownerName: String,
        regNumber: String,
        manufacturer: String,
        model: String,
        fuelType: String,
        manufacturingYear: Int,
        deviceId: String,
        deviceStatus: String,
        co2: Double,
    ): Result<Unit> {
        return try {
            val uid = requireUserId()
            val normReg = VehicleValidators.normalizeRegNo(regNumber)
            require(VehicleValidators.isValidRegNo(normReg)) {
                "Registration number must match format TG 16 ET 9208."
            }
            val lastStatus = VehicleValidators.classifyEmissionStatus(co2, 120.0)
            db.collection("vehicles").document().set(
                mapOf(
                    "ownerId" to uid,
                    "ownerName" to ownerName.trim().ifEmpty { "Fleet Driver" }.take(80),
                    "regNumber" to normReg,
                    "manufacturer" to manufacturer.trim().ifEmpty { "Tata Motors" }.take(60),
                    "model" to model.trim().ifEmpty { "Nexon" }.take(60),
                    "fuelType" to fuelType,
                    "manufacturingYear" to manufacturingYear.coerceIn(1980, 2035),
                    "deviceId" to deviceId.trim().ifEmpty { "ECU-${normReg.takeLast(4)}" }.take(40),
                    "deviceVerified" to true,
                    "deviceStatus" to deviceStatus,
                    "lat" to (17.35 + (kotlin.random.Random.nextDouble() * 0.16)),
                    "lng" to (78.34 + (kotlin.random.Random.nextDouble() * 0.22)),
                    "lastCo2" to co2.coerceIn(0.0, 5000.0),
                    "lastStatus" to lastStatus,
                    "simulatedData" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "vehicles")
            Result.failure(e)
        }
    }

    suspend fun adminDeleteVehicle(vehicleId: String): Result<Unit> {
        return try {
            requireUserId()
            db.collection("vehicles").document(vehicleId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "vehicles/$vehicleId")
            Result.failure(e)
        }
    }

    suspend fun setAlertResolved(alertId: String, resolved: Boolean): Result<Unit> {
        return try {
            requireUserId()
            db.collection("alerts").document(alertId).update(
                mapOf(
                    "resolved" to resolved,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "alerts/$alertId")
            Result.failure(e)
        }
    }

    suspend fun setUserAccountStatus(targetUserId: String, status: String): Result<Unit> {
        return try {
            requireUserId()
            db.collection("users").document(targetUserId).update(
                mapOf(
                    "status" to status,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/$targetUserId")
            Result.failure(e)
        }
    }

    suspend fun saveSystemSettings(settings: SystemSettings): Result<Unit> {
        return try {
            val uid = requireUserId()
            db.collection("system_settings").document(SYSTEM_SETTINGS_DOC_ID).set(
                mapOf(
                    "co2Limit" to settings.co2Limit.coerceIn(10.0, 1000.0),
                    "coLimit" to settings.coLimit.coerceIn(0.5, 200.0),
                    "noxLimit" to settings.noxLimit.coerceIn(0.5, 200.0),
                    "hcLimit" to settings.hcLimit.coerceIn(1.0, 500.0),
                    "pm25Limit" to settings.pm25Limit.coerceIn(5.0, 500.0),
                    "pollingIntervalSec" to settings.pollingIntervalSec.coerceIn(1L, 3600L),
                    "strictHandshake" to settings.strictHandshake,
                    "criticalNotifications" to settings.criticalNotifications,
                    "dailyDigest" to settings.dailyDigest,
                    "updatedBy" to uid,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "system_settings/$SYSTEM_SETTINGS_DOC_ID")
            Result.failure(e)
        }
    }

    suspend fun seedSampleFleetData(): Result<Unit> {
        return try {
            val uid = requireUserId()
            val batch = db.batch()
            SampleFleetData.sampleVehicles.forEachIndexed { idx, v ->
                val ref = db.collection("vehicles").document("seed_veh_${idx + 1}")
                batch.set(
                    ref,
                    mapOf(
                        "ownerId" to uid,
                        "ownerName" to v.ownerName,
                        "regNumber" to v.regNumber,
                        "manufacturer" to v.manufacturer,
                        "model" to v.model,
                        "fuelType" to v.fuelType,
                        "manufacturingYear" to v.manufacturingYear,
                        "deviceId" to v.deviceId,
                        "deviceVerified" to v.deviceVerified,
                        "deviceStatus" to v.deviceStatus,
                        "lat" to v.lat,
                        "lng" to v.lng,
                        "lastCo2" to v.lastCo2,
                        "lastStatus" to v.lastStatus,
                        "simulatedData" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
            }
            SampleFleetData.sampleAlerts.forEachIndexed { idx, a ->
                val ref = db.collection("alerts").document("seed_alert_${idx + 1}")
                batch.set(
                    ref,
                    mapOf(
                        "userId" to uid,
                        "vehicleId" to "seed_veh_${(idx % 3) + 1}",
                        "regNumber" to a.regNumber,
                        "pollutant" to a.pollutant,
                        "measuredValue" to a.measuredValue,
                        "thresholdValue" to a.thresholdValue,
                        "severity" to a.severity,
                        "message" to a.message,
                        "resolved" to a.resolved,
                        "simulatedData" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
            }
            SampleFleetData.sampleReadings.forEachIndexed { idx, r ->
                val ref = db.collection("emission_readings").document("seed_reading_${idx + 1}")
                batch.set(
                    ref,
                    mapOf(
                        "userId" to uid,
                        "vehicleId" to "seed_veh_${idx + 1}",
                        "regNumber" to r.regNumber,
                        "fuelType" to r.fuelType,
                        "co" to r.co,
                        "co2" to r.co2,
                        "nox" to r.nox,
                        "hc" to r.hc,
                        "pm25" to r.pm25,
                        "dailyLimit" to r.dailyLimit,
                        "status" to r.status,
                        "periodTag" to r.periodTag,
                        "label" to r.label,
                        "simulatedData" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "seed_fleet_batch")
            Result.failure(e)
        }
    }
}
