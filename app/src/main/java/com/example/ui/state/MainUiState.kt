package com.example.ui.state

import com.example.data.CatalogData
import com.example.data.db.BookingEntity
import com.example.data.db.EmergencyContactEntity
import com.example.data.db.NotificationEntity
import com.example.data.db.SecurityProfileEntity
import com.example.data.db.TravelCardStateEntity
import com.example.data.model.Airport
import com.example.data.model.BookingMode
import com.example.data.model.GlobalCategory
import com.example.data.model.LiveSubTab
import com.example.data.model.MainTab
import com.example.data.model.RailwayStation
import com.example.data.model.SatelliteLinkStatus

data class MainUiState(
    val selectedTab: MainTab = MainTab.CONCIERGE,
    val bookingMode: BookingMode = BookingMode.PRIVATE_JET,
    val globalCategory: GlobalCategory = GlobalCategory.FLIGHTS,
    val liveSubTab: LiveSubTab = LiveSubTab.GPS,

    // Jet Search state
    val jetRoundTrip: Boolean = false,
    val jetOrigin: Airport = CatalogData.airports[0], // BOM
    val jetDestination: Airport = CatalogData.airports[4], // DXB
    val jetDate: String = "26 Dec 2026",
    val jetPassengers: Int = 4,
    val jetCategoryFilter: String = "All",

    // Train Search state
    val trainOrigin: RailwayStation = CatalogData.stations[0], // MMCT
    val trainDestination: RailwayStation = CatalogData.stations[1], // NDLS
    val trainDate: String = "27 Dec 2026",
    val trainPassengers: Int = 2,
    val pnrLookupText: String = "",
    val pnrLookupResult: BookingEntity? = null,
    val pnrLookupMessage: String? = null,

    // Cards
    val selectedCardId: String = "card_black",
    val revealDemoCardNumber: Boolean = false,

    // Live Tracking & Satellite
    val selectedTrackedAssetId: String = "track_jet_1",
    val sosActive: Boolean = false,
    val deviceCoordinates: String = "19.0896° N, 72.8656° E",
    val locationPermissionGranted: Boolean = false,
    val cameraPermissionGranted: Boolean = false,
    val satelliteStatus: SatelliteLinkStatus = CatalogData.defaultSatelliteStatus,

    // Persisted Flows
    val bookings: List<BookingEntity> = emptyList(),
    val contacts: List<EmergencyContactEntity> = emptyList(),
    val cardStates: List<TravelCardStateEntity> = emptyList(),
    val notifications: List<NotificationEntity> = emptyList(),
    val securityProfile: SecurityProfileEntity = SecurityProfileEntity(),

    // Transient Feedback
    val activeBoardingPassBooking: BookingEntity? = null,
    val snackbarMessage: String? = null
) {
    val unreadNotificationCount: Int
        get() = notifications.count { it.isUnread }

    val activeJourney: BookingEntity?
        get() = bookings.firstOrNull { it.status == "IN_TRANSIT" }
            ?: bookings.firstOrNull { it.status == "CONFIRMED" }
}
