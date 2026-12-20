package com.example.data.model

enum class MainTab(val label: String) {
    CONCIERGE("Concierge"),
    BOOK("Book"),
    CARDS("Cards"),
    LIVE("Live"),
    ACCOUNT("Account")
}

enum class BookingMode(val label: String) {
    PRIVATE_JET("Private Jet"),
    TRAIN("Railways"),
    GLOBAL("Global")
}

enum class GlobalCategory(val label: String) {
    FLIGHTS("Flights"),
    HOTELS("Hotels"),
    TRANSFERS("Transfers"),
    CARS("Cars"),
    PACKAGES("Packages")
}

enum class LiveSubTab(val label: String) {
    GPS("GPS Live"),
    SATELLITE("Satellite")
}

data class Airport(
    val code: String,
    val city: String,
    val name: String,
    val country: String,
    val lat: Double,
    val lon: Double,
    val terminalNote: String
)

data class RailwayStation(
    val code: String,
    val city: String,
    val name: String,
    val state: String,
    val lat: Double,
    val lon: Double
)

data class PrivateJet(
    val id: String,
    val model: String,
    val manufacturer: String,
    val category: String,
    val seats: Int,
    val rangeKm: Int,
    val cruiseSpeedKmh: Int,
    val baseRatePerHourInr: Long,
    val tailNumber: String,
    val highlights: String,
    val availability: String
)

data class TrainClassAvailability(
    val code: String,
    val label: String,
    val availableSeats: Int,
    val fareInr: Long
)

data class TrainService(
    val number: String,
    val name: String,
    val originCode: String,
    val destinationCode: String,
    val departureTime: String,
    val arrivalTime: String,
    val duration: String,
    val runningDays: String,
    val classes: List<TrainClassAvailability>,
    val stops: List<String>
)

data class GlobalOffer(
    val id: String,
    val category: GlobalCategory,
    val title: String,
    val subtitle: String,
    val originOrCity: String,
    val destinationOrArea: String,
    val durationOrNights: String,
    val priceInr: Long,
    val provider: String,
    val tag: String,
    val rating: String,
    val imageKey: String
)

data class TravelCardDesign(
    val id: String,
    val name: String,
    val tierSubtitle: String,
    val maskedNumber: String,
    val fullDemoNumber: String,
    val holderName: String,
    val expiry: String,
    val networkLabel: String,
    val annualLimitLabel: String,
    val benefits: List<String>,
    val styleKey: String
)

data class LiveTrackedAsset(
    val id: String,
    val type: String, // "JET", "TRAIN", "FLIGHT"
    val code: String,
    val title: String,
    val originCode: String,
    val destinationCode: String,
    val originLat: Double,
    val originLon: Double,
    val destLat: Double,
    val destLon: Double,
    val progress: Float,
    val etaText: String,
    val speedText: String,
    val altitudeOrPlatform: String,
    val currentLocationName: String,
    val statusText: String,
    val navSteps: List<String>
)

data class SatelliteLinkStatus(
    val hardwareCompatible: Boolean,
    val providerName: String,
    val modeLabel: String,
    val signalBars: Int,
    val elevationDeg: Int,
    val latencyMs: Int,
    val constellation: String,
    val lastSyncLabel: String
)
