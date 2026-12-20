package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.CatalogData
import com.example.data.TravelRepository
import com.example.data.db.BookingEntity
import com.example.data.model.Airport
import com.example.data.model.BookingMode
import com.example.data.model.GlobalCategory
import com.example.data.model.GlobalOffer
import com.example.data.model.LiveSubTab
import com.example.data.model.MainTab
import com.example.data.model.PrivateJet
import com.example.data.model.RailwayStation
import com.example.data.model.TrainClassAvailability
import com.example.data.model.TrainService
import com.example.ui.state.MainUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MainViewModel(
    private val repository: TravelRepository
) : ViewModel() {

    private val localState = MutableStateFlow(MainUiState())

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    val uiState: StateFlow<MainUiState> = combine(
        localState,
        repository.bookingsFlow,
        repository.contactsFlow,
        repository.cardStatesFlow,
        combine(repository.notificationsFlow, repository.securityProfileFlow) { notifs, profile -> notifs to profile }
    ) { local, bookings, contacts, cardStates, (notifications, profile) ->
        local.copy(
            bookings = bookings,
            contacts = contacts,
            cardStates = cardStates,
            notifications = notifications,
            securityProfile = profile ?: local.securityProfile
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MainUiState()
    )

    fun selectTab(tab: MainTab) {
        localState.update { it.copy(selectedTab = tab) }
    }

    fun openBooking(mode: BookingMode, globalCategory: GlobalCategory = GlobalCategory.FLIGHTS) {
        localState.update {
            it.copy(
                selectedTab = MainTab.BOOK,
                bookingMode = mode,
                globalCategory = globalCategory
            )
        }
    }

    fun openLive(subTab: LiveSubTab, assetId: String? = null) {
        localState.update {
            it.copy(
                selectedTab = MainTab.LIVE,
                liveSubTab = subTab,
                selectedTrackedAssetId = assetId ?: it.selectedTrackedAssetId
            )
        }
    }

    fun setBookingMode(mode: BookingMode) {
        localState.update { it.copy(bookingMode = mode) }
    }

    fun setGlobalCategory(category: GlobalCategory) {
        localState.update { it.copy(globalCategory = category) }
    }

    fun setLiveSubTab(subTab: LiveSubTab) {
        localState.update { it.copy(liveSubTab = subTab) }
    }

    fun updateJetRoundTrip(roundTrip: Boolean) {
        localState.update { it.copy(jetRoundTrip = roundTrip) }
    }

    fun updateJetOrigin(airport: Airport) {
        localState.update {
            val newDest = if (airport.code == it.jetDestination.code) {
                CatalogData.airports.first { a -> a.code != airport.code }
            } else it.jetDestination
            it.copy(jetOrigin = airport, jetDestination = newDest)
        }
    }

    fun updateJetDestination(airport: Airport) {
        localState.update {
            val newOrigin = if (airport.code == it.jetOrigin.code) {
                CatalogData.airports.first { a -> a.code != airport.code }
            } else it.jetOrigin
            it.copy(jetDestination = airport, jetOrigin = newOrigin)
        }
    }

    fun swapJetAirports() {
        localState.update { it.copy(jetOrigin = it.jetDestination, jetDestination = it.jetOrigin) }
    }

    fun updateJetDate(date: String) {
        localState.update { it.copy(jetDate = date) }
    }

    fun updateJetPassengers(count: Int) {
        localState.update { it.copy(jetPassengers = count.coerceIn(1, 16)) }
    }

    fun updateJetCategoryFilter(category: String) {
        localState.update { it.copy(jetCategoryFilter = category) }
    }

    fun confirmJetBooking(
        jet: PrivateJet,
        passengerName: String,
        cardId: String
    ) {
        val current = localState.value
        viewModelScope.launch {
            val booking = repository.bookPrivateJet(
                jet = jet,
                origin = current.jetOrigin,
                destination = current.jetDestination,
                dateLabel = current.jetDate,
                roundTrip = current.jetRoundTrip,
                passengerName = passengerName,
                passengerCount = current.jetPassengers,
                cardId = cardId
            )
            localState.update {
                it.copy(
                    activeBoardingPassBooking = booking,
                    snackbarMessage = "Charter confirmed · Ref ${booking.referenceCode}"
                )
            }
        }
    }

    fun updateTrainOrigin(station: RailwayStation) {
        localState.update { it.copy(trainOrigin = station) }
    }

    fun updateTrainDestination(station: RailwayStation) {
        localState.update { it.copy(trainDestination = station) }
    }

    fun swapTrainStations() {
        localState.update { it.copy(trainOrigin = it.trainDestination, trainDestination = it.trainOrigin) }
    }

    fun updateTrainDate(date: String) {
        localState.update { it.copy(trainDate = date) }
    }

    fun updateTrainPassengers(count: Int) {
        localState.update { it.copy(trainPassengers = count.coerceIn(1, 6)) }
    }

    fun confirmTrainBooking(
        train: TrainService,
        selectedClass: TrainClassAvailability,
        passengerName: String,
        cardId: String
    ) {
        val current = localState.value
        viewModelScope.launch {
            val booking = repository.bookTrain(
                train = train,
                selectedClass = selectedClass,
                dateLabel = current.trainDate,
                passengerName = passengerName,
                passengerCount = current.trainPassengers,
                cardId = cardId
            )
            localState.update {
                it.copy(
                    activeBoardingPassBooking = booking,
                    snackbarMessage = "Train booked · PNR ${booking.referenceCode}"
                )
            }
        }
    }

    fun updatePnrLookupText(text: String) {
        localState.update { it.copy(pnrLookupText = text, pnrLookupMessage = null) }
    }

    fun lookupPnr() {
        val query = localState.value.pnrLookupText.trim()
        if (query.length < 5) {
            localState.update { it.copy(pnrLookupMessage = "Enter a valid PNR (e.g. 4829104521)", pnrLookupResult = null) }
            return
        }
        viewModelScope.launch {
            val found = repository.findBookingByPnr(query)
            if (found != null) {
                localState.update {
                    it.copy(
                        pnrLookupResult = found,
                        pnrLookupMessage = "Live PNR status retrieved"
                    )
                }
            } else {
                localState.update {
                    it.copy(
                        pnrLookupResult = null,
                        pnrLookupMessage = "No ticket found for PNR $query in demo history"
                    )
                }
            }
        }
    }

    fun confirmGlobalOffer(
        offer: GlobalOffer,
        dateLabel: String,
        passengerName: String,
        cardId: String
    ) {
        viewModelScope.launch {
            val booking = repository.bookGlobalOffer(
                offer = offer,
                dateLabel = dateLabel,
                passengerName = passengerName,
                passengerCount = 2,
                cardId = cardId
            )
            localState.update {
                it.copy(
                    activeBoardingPassBooking = booking,
                    snackbarMessage = "Reserved · Ref ${booking.referenceCode}"
                )
            }
        }
    }

    fun cancelBooking(booking: BookingEntity) {
        viewModelScope.launch {
            val refund = repository.cancelTrainOrBooking(booking)
            localState.update {
                it.copy(
                    pnrLookupResult = if (it.pnrLookupResult?.id == booking.id) {
                        booking.copy(status = "CANCELLED", refundStatus = "PROCESSING", refundAmountInr = refund)
                    } else it.pnrLookupResult,
                    snackbarMessage = "Cancelled · Demo refund ${CatalogData.formatInr(refund)} initiated"
                )
            }
        }
    }

    fun showBoardingPass(booking: BookingEntity) {
        localState.update { it.copy(activeBoardingPassBooking = booking) }
    }

    fun dismissBoardingPass() {
        localState.update { it.copy(activeBoardingPassBooking = null) }
    }

    fun selectCard(cardId: String) {
        localState.update { it.copy(selectedCardId = cardId, revealDemoCardNumber = false) }
    }

    fun toggleRevealCardNumber() {
        localState.update { it.copy(revealDemoCardNumber = !it.revealDemoCardNumber) }
    }

    fun toggleCardFrozen(cardId: String, currentlyFrozen: Boolean) {
        viewModelScope.launch {
            repository.toggleCardFrozen(cardId, !currentlyFrozen)
            localState.update {
                it.copy(
                    snackbarMessage = if (!currentlyFrozen) "Demo card locked for travel" else "Demo card activated"
                )
            }
        }
    }

    fun selectTrackedAsset(assetId: String) {
        localState.update { it.copy(selectedTrackedAssetId = assetId) }
    }

    fun toggleSos(active: Boolean) {
        localState.update {
            it.copy(
                sosActive = active,
                snackbarMessage = if (active) "Demo SOS beacon armed · Contacts previewed" else "SOS beacon disarmed"
            )
        }
    }

    fun updateDeviceCoordinates(coords: String, permissionGranted: Boolean) {
        localState.update {
            it.copy(
                deviceCoordinates = coords,
                locationPermissionGranted = permissionGranted
            )
        }
    }

    fun setCameraPermissionGranted(granted: Boolean) {
        localState.update { it.copy(cameraPermissionGranted = granted) }
    }

    fun refreshSatelliteTelemetry() {
        val current = localState.value.satelliteStatus
        val nextElevation = if (current.elevationDeg >= 68) 47 else current.elevationDeg + 7
        val nextLatency = if (current.latencyMs <= 36) 49 else current.latencyMs - 5
        localState.update {
            it.copy(
                satelliteStatus = current.copy(
                    elevationDeg = nextElevation,
                    latencyMs = nextLatency,
                    lastSyncLabel = "Updated just now"
                ),
                snackbarMessage = "Satellite relay synced (Demo Mode)"
            )
        }
    }

    fun addEmergencyContact(name: String, relation: String, phone: String) {
        viewModelScope.launch {
            repository.addEmergencyContact(name, relation, phone)
            localState.update { it.copy(snackbarMessage = "Emergency contact saved") }
        }
    }

    fun removeEmergencyContact(id: Int) {
        viewModelScope.launch {
            repository.removeEmergencyContact(id)
            localState.update { it.copy(snackbarMessage = "Emergency contact removed") }
        }
    }

    fun markAllNotificationsRead() {
        viewModelScope.launch {
            repository.markAllNotificationsRead()
        }
    }

    fun verifyMobileOtp(mobile: String, otp: String) {
        if (otp != "482910") {
            localState.update { it.copy(snackbarMessage = "Enter demo OTP 482910 to verify") }
            return
        }
        viewModelScope.launch {
            repository.updateMobileVerification(mobile, true)
            localState.update { it.copy(snackbarMessage = "Mobile number verified (OTP not stored)") }
        }
    }

    fun completeAadhaarDemoVerification(consentChecked: Boolean, last4Preview: String) {
        if (!consentChecked) {
            localState.update { it.copy(snackbarMessage = "Please confirm consent before e-KYC verification") }
            return
        }
        viewModelScope.launch {
            // Never stores raw Aadhaar number or OTP
            val tokenSuffix = last4Preview.filter { it.isDigit() }.takeLast(4).ifEmpty { "8421" }
            repository.markAadhaarVerifiedZeroStorage(tokenSuffix)
            localState.update { it.copy(snackbarMessage = "Authorized e-KYC demo complete · No Aadhaar/OTP stored") }
        }
    }

    fun setFaceAuthEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setFaceAuthEnabled(enabled)
            localState.update {
                it.copy(
                    snackbarMessage = if (enabled) "Face authentication enabled with consent" else "Face authentication disabled"
                )
            }
        }
    }

    fun updatePrivacyToggle(
        locationSharing: Boolean? = null,
        satelliteAlerts: Boolean? = null,
        itineraryNotifications: Boolean? = null,
        biometricLock: Boolean? = null
    ) {
        viewModelScope.launch {
            repository.updatePrivacySettings(
                locationSharing = locationSharing,
                satelliteAlerts = satelliteAlerts,
                itineraryNotifications = itineraryNotifications,
                biometricLock = biometricLock
            )
        }
    }

    fun clearSnackbar() {
        localState.update { it.copy(snackbarMessage = null) }
    }

    class Factory(private val repository: TravelRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MainViewModel(repository) as T
        }
    }
}
