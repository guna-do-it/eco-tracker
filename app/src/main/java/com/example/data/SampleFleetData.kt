package com.example.data

/**
 * Sample fleet dataset strictly labeled `simulatedData = true` in UI and Firestore.
 * Shown only when backend collections are empty (preview mode) or when an admin
 * explicitly taps "Seed Sample Fleet Data".
 */
object SampleFleetData {
    val sampleVehicles: List<Vehicle> = listOf(
        Vehicle(
            id = "sample_veh_1",
            ownerId = "sample_user_1",
            ownerName = "Arjun Reddy",
            regNumber = "TG 16 ET 9208",
            manufacturer = "Hyundai",
            model = "Creta SX",
            fuelType = "Petrol",
            manufacturingYear = 2023L,
            deviceId = "ECU-TG-9208",
            deviceVerified = true,
            deviceStatus = "online",
            lat = 17.4401,
            lng = 78.3489,
            lastCo2 = 108.4,
            lastStatus = "normal",
            simulatedData = true
        ),
        Vehicle(
            id = "sample_veh_2",
            ownerId = "sample_user_2",
            ownerName = "Priya Sharma",
            regNumber = "TS 09 EF 4421",
            manufacturer = "Tata Motors",
            model = "Nexon EV Max",
            fuelType = "EV",
            manufacturingYear = 2024L,
            deviceId = "EV-TELE-4421",
            deviceVerified = true,
            deviceStatus = "online",
            lat = 17.4239,
            lng = 78.4738,
            lastCo2 = 0.0,
            lastStatus = "normal",
            simulatedData = true
        ),
        Vehicle(
            id = "sample_veh_3",
            ownerId = "sample_user_3",
            ownerName = "Karthik Rao",
            regNumber = "TG 07 AB 1190",
            manufacturer = "Mahindra",
            model = "Scorpio-N",
            fuelType = "Diesel",
            manufacturingYear = 2022L,
            deviceId = "ECU-TG-1190",
            deviceVerified = true,
            deviceStatus = "warning",
            lat = 17.3616,
            lng = 78.4747,
            lastCo2 = 158.6,
            lastStatus = "critical",
            simulatedData = true
        ),
        Vehicle(
            id = "sample_veh_4",
            ownerId = "sample_user_4",
            ownerName = "Sneha Nair",
            regNumber = "TS 08 GH 3315",
            manufacturer = "Maruti Suzuki",
            model = "Ertiga CNG",
            fuelType = "Gas",
            manufacturingYear = 2023L,
            deviceId = "ECU-CNG-3315",
            deviceVerified = true,
            deviceStatus = "online",
            lat = 17.4483,
            lng = 78.3915,
            lastCo2 = 94.2,
            lastStatus = "normal",
            simulatedData = true
        ),
        Vehicle(
            id = "sample_veh_5",
            ownerId = "sample_user_5",
            ownerName = "Vikram Patel",
            regNumber = "TG 11 DK 7854",
            manufacturer = "Kia",
            model = "Seltos Diesel",
            fuelType = "Diesel",
            manufacturingYear = 2021L,
            deviceId = "ECU-TG-7854",
            deviceVerified = false,
            deviceStatus = "offline",
            lat = 17.3984,
            lng = 78.5583,
            lastCo2 = 132.8,
            lastStatus = "warning",
            simulatedData = true
        ),
        Vehicle(
            id = "sample_veh_6",
            ownerId = "sample_user_6",
            ownerName = "Meera Iyer",
            regNumber = "TS 09 EV 0912",
            manufacturer = "MG Motor",
            model = "ZS EV",
            fuelType = "EV",
            manufacturingYear = 2024L,
            deviceId = "EV-TELE-0912",
            deviceVerified = true,
            deviceStatus = "online",
            lat = 17.4948,
            lng = 78.3996,
            lastCo2 = 0.0,
            lastStatus = "normal",
            simulatedData = true
        ),
    )

    val sampleDayTrend = listOf(
        "06:00" to 64.0,
        "09:00" to 118.0,
        "12:00" to 96.0,
        "15:00" to 112.0,
        "18:00" to 134.0,
        "21:00" to 82.0,
    )

    val sampleWeekTrend = listOf(
        "Mon" to 102.0,
        "Tue" to 94.0,
        "Wed" to 126.0,
        "Thu" to 110.0,
        "Fri" to 138.0,
        "Sat" to 88.0,
        "Sun" to 72.0,
    )

    val sampleMonthTrend = listOf(
        "Wk 1" to 112.0,
        "Wk 2" to 104.0,
        "Wk 3" to 128.0,
        "Wk 4" to 98.0,
    )

    val sampleAlerts: List<PollutionAlert> = listOf(
        PollutionAlert(
            id = "sample_alert_1",
            userId = "sample_user_3",
            vehicleId = "sample_veh_3",
            regNumber = "TG 07 AB 1190",
            pollutant = "CO2",
            measuredValue = 158.6,
            thresholdValue = 120.0,
            severity = "critical",
            message = "Exhaust CO2 exceeded daily limit by 32%. Inspect diesel injector & filter.",
            resolved = false,
            simulatedData = true
        ),
        PollutionAlert(
            id = "sample_alert_2",
            userId = "sample_user_5",
            vehicleId = "sample_veh_5",
            regNumber = "TG 11 DK 7854",
            pollutant = "PM2.5",
            measuredValue = 44.2,
            thresholdValue = 35.0,
            severity = "warning",
            message = "Particulate matter approaching critical band. Sensor handshake overdue.",
            resolved = false,
            simulatedData = true
        ),
        PollutionAlert(
            id = "sample_alert_3",
            userId = "sample_user_1",
            vehicleId = "sample_veh_1",
            regNumber = "TG 16 ET 9208",
            pollutant = "NOx",
            measuredValue = 2.3,
            thresholdValue = 2.0,
            severity = "warning",
            message = "Brief NOx spike recorded during peak evening traffic.",
            resolved = true,
            simulatedData = true
        ),
    )

    val sampleReadings: List<EmissionReading> = listOf(
        EmissionReading(
            id = "sample_rd_1",
            userId = "sample_user_1",
            vehicleId = "sample_veh_1",
            regNumber = "TG 16 ET 9208",
            fuelType = "Petrol",
            co = 2.4,
            co2 = 108.4,
            nox = 1.4,
            hc = 48.0,
            pm25 = 18.2,
            dailyLimit = 120.0,
            status = "normal",
            periodTag = "day",
            label = "15:00",
            simulatedData = true
        ),
        EmissionReading(
            id = "sample_rd_2",
            userId = "sample_user_3",
            vehicleId = "sample_veh_3",
            regNumber = "TG 07 AB 1190",
            fuelType = "Diesel",
            co = 5.2,
            co2 = 158.6,
            nox = 3.1,
            hc = 86.0,
            pm25 = 48.5,
            dailyLimit = 120.0,
            status = "critical",
            periodTag = "day",
            label = "18:00",
            simulatedData = true
        ),
        EmissionReading(
            id = "sample_rd_3",
            userId = "sample_user_4",
            vehicleId = "sample_veh_4",
            regNumber = "TS 08 GH 3315",
            fuelType = "Gas",
            co = 1.8,
            co2 = 94.2,
            nox = 0.9,
            hc = 36.0,
            pm25 = 12.4,
            dailyLimit = 120.0,
            status = "normal",
            periodTag = "day",
            label = "12:00",
            simulatedData = true
        ),
        EmissionReading(
            id = "sample_rd_4",
            userId = "sample_user_5",
            vehicleId = "sample_veh_5",
            regNumber = "TG 11 DK 7854",
            fuelType = "Diesel",
            co = 4.3,
            co2 = 132.8,
            nox = 2.4,
            hc = 71.0,
            pm25 = 44.2,
            dailyLimit = 120.0,
            status = "warning",
            periodTag = "day",
            label = "09:00",
            simulatedData = true
        ),
    )

    val sampleUsers: List<UserProfile> = listOf(
        UserProfile(
            id = "sample_user_1",
            userId = "sample_user_1",
            displayName = "Arjun Reddy",
            email = "arjun.reddy@example.com",
            phone = "+91 98480 12345",
            role = "user",
            status = "active",
            vehicleRegNo = "TG 16 ET 9208",
            coins = 240L,
            dailyLimitCo2 = 120.0
        ),
        UserProfile(
            id = "sample_user_2",
            userId = "sample_user_2",
            displayName = "Priya Sharma",
            email = "priya.sharma@example.com",
            phone = "+91 98491 54321",
            role = "user",
            status = "active",
            vehicleRegNo = "TS 09 EF 4421",
            coins = 520L,
            dailyLimitCo2 = 60.0
        ),
        UserProfile(
            id = "sample_user_3",
            userId = "sample_user_3",
            displayName = "Karthik Rao",
            email = "karthik.rao@example.com",
            phone = "+91 90001 77889",
            role = "user",
            status = "active",
            vehicleRegNo = "TG 07 AB 1190",
            coins = 65L,
            dailyLimitCo2 = 120.0
        ),
        UserProfile(
            id = "sample_user_4",
            userId = "sample_user_4",
            displayName = "Sneha Nair",
            email = "sneha.nair@example.com",
            phone = "+91 99490 22334",
            role = "user",
            status = "suspended",
            vehicleRegNo = "TS 08 GH 3315",
            coins = 110L,
            dailyLimitCo2 = 120.0
        ),
    )
}
