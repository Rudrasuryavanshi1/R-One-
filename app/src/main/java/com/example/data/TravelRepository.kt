package com.example.data

import com.example.data.db.AppDatabase
import com.example.data.db.BookingEntity
import com.example.data.db.EmergencyContactEntity
import com.example.data.db.NotificationEntity
import com.example.data.db.SecurityProfileEntity
import com.example.data.db.TravelCardStateEntity
import com.example.data.model.Airport
import com.example.data.model.GlobalOffer
import com.example.data.model.PrivateJet
import com.example.data.model.TrainClassAvailability
import com.example.data.model.TrainService
import kotlinx.coroutines.flow.Flow
import kotlin.random.Random

class TravelRepository(private val database: AppDatabase) {

    private val bookingDao = database.bookingDao()
    private val contactDao = database.emergencyContactDao()
    private val cardStateDao = database.travelCardStateDao()
    private val notificationDao = database.notificationDao()
    private val profileDao = database.securityProfileDao()

    val bookingsFlow: Flow<List<BookingEntity>> = bookingDao.observeAllBookings()
    val contactsFlow: Flow<List<EmergencyContactEntity>> = contactDao.observeContacts()
    val cardStatesFlow: Flow<List<TravelCardStateEntity>> = cardStateDao.observeCardStates()
    val notificationsFlow: Flow<List<NotificationEntity>> = notificationDao.observeNotifications()
    val securityProfileFlow: Flow<SecurityProfileEntity?> = profileDao.observeProfile()

    suspend fun ensureSeeded() {
        if (bookingDao.countBookings() == 0) {
            bookingDao.insertBookings(CatalogData.seedBookings())
        }
        if (contactDao.countContacts() == 0) {
            contactDao.insertContacts(CatalogData.seedContacts())
        }
        if (cardStateDao.countCardStates() == 0) {
            cardStateDao.upsertStates(CatalogData.seedCardStates())
        }
        if (notificationDao.countNotifications() == 0) {
            notificationDao.insertNotifications(CatalogData.seedNotifications())
        }
        if (profileDao.getProfileOnce() == null) {
            profileDao.upsertProfile(SecurityProfileEntity())
        }
    }

    suspend fun bookPrivateJet(
        jet: PrivateJet,
        origin: Airport,
        destination: Airport,
        dateLabel: String,
        roundTrip: Boolean,
        passengerName: String,
        passengerCount: Int,
        cardId: String
    ): BookingEntity {
        val (_, price) = CatalogData.calculateJetCharterPrice(jet, origin, destination, roundTrip)
        val ref = "RJ-${Random.nextInt(10000, 99999)}"
        val booking = BookingEntity(
            id = "bk_jet_${System.currentTimeMillis()}",
            category = "PRIVATE_JET",
            title = "${jet.model} · ${jet.tailNumber}",
            subtitle = "Private Jet · ${if (roundTrip) "Round-Trip" else "One-Way"} · ${jet.category}",
            routeOrLocation = "${origin.code} ${if (roundTrip) "⇄" else "→"} ${destination.code}",
            departureDate = "$dateLabel · Flex Slot",
            passengerName = passengerName.ifBlank { "Arjun Malhotra" },
            passengerCount = passengerCount,
            referenceCode = ref,
            cardUsedId = cardId,
            totalAmountInr = price,
            status = "CONFIRMED",
            seatOrTailInfo = "Tail ${jet.tailNumber} · $passengerCount Seats",
            gateOrPlatform = origin.terminalNote.substringBefore(" · ")
        )
        bookingDao.insertBooking(booking)
        cardStateDao.recordCardSpend(cardId, price, (price / 5000).toInt().coerceAtLeast(100))
        notificationDao.insertNotification(
            NotificationEntity(
                title = "Private Jet Confirmed · $ref",
                message = "${jet.model} reserved for ${origin.code} → ${destination.code}. Digital boarding pass ready.",
                category = "BOOKING",
                timestampLabel = "Just now",
                isUnread = true
            )
        )
        return booking
    }

    suspend fun bookTrain(
        train: TrainService,
        selectedClass: TrainClassAvailability,
        dateLabel: String,
        passengerName: String,
        passengerCount: Int,
        cardId: String
    ): BookingEntity {
        val pnr = "${Random.nextInt(21000, 89999)}${Random.nextInt(10000, 99999)}"
        val total = selectedClass.fareInr * passengerCount
        val coachPrefix = when (selectedClass.code) {
            "1A" -> "H1"
            "2A" -> "A2"
            "3A" -> "B4"
            "EC" -> "E1"
            else -> "C3"
        }
        val seatStart = Random.nextInt(1, 28)
        val seatsText = (0 until passengerCount).joinToString(", ") { (seatStart + it).toString().padStart(2, '0') }

        val booking = BookingEntity(
            id = "bk_train_${System.currentTimeMillis()}",
            category = "TRAIN",
            title = "${train.number} ${train.name}",
            subtitle = "Indian Railways · ${selectedClass.label} (${selectedClass.code})",
            routeOrLocation = "${train.originCode} → ${train.destinationCode}",
            departureDate = "$dateLabel · ${train.departureTime}",
            passengerName = passengerName.ifBlank { "Arjun Malhotra" },
            passengerCount = passengerCount,
            referenceCode = pnr,
            cardUsedId = cardId,
            totalAmountInr = total,
            status = "CONFIRMED",
            seatOrTailInfo = "Coach $coachPrefix · Berth $seatsText",
            gateOrPlatform = "Platform ${Random.nextInt(1, 8)}"
        )
        bookingDao.insertBooking(booking)
        cardStateDao.recordCardSpend(cardId, total, (total / 100).toInt().coerceAtLeast(20))
        notificationDao.insertNotification(
            NotificationEntity(
                title = "Train Ticket Booked · PNR $pnr",
                message = "${train.name} (${train.originCode} → ${train.destinationCode}) confirmed in $coachPrefix.",
                category = "BOOKING",
                timestampLabel = "Just now",
                isUnread = true
            )
        )
        return booking
    }

    suspend fun bookGlobalOffer(
        offer: GlobalOffer,
        dateLabel: String,
        passengerName: String,
        passengerCount: Int,
        cardId: String
    ): BookingEntity {
        val prefix = when (offer.category.name) {
            "FLIGHTS" -> "RF"
            "HOTELS" -> "RH"
            "TRANSFERS" -> "RT"
            "CARS" -> "RC"
            else -> "RP"
        }
        val ref = "$prefix-${Random.nextInt(10000, 99999)}"
        val total = offer.priceInr * if (offer.category.name == "FLIGHTS") passengerCount else 1
        val booking = BookingEntity(
            id = "bk_global_${System.currentTimeMillis()}",
            category = when (offer.category.name) {
                "FLIGHTS" -> "FLIGHT"
                "HOTELS" -> "HOTEL"
                "TRANSFERS" -> "TRANSFER"
                "CARS" -> "CAR"
                else -> "PACKAGE"
            },
            title = offer.title,
            subtitle = "${offer.provider} · ${offer.durationOrNights}",
            routeOrLocation = "${offer.originOrCity} → ${offer.destinationOrArea}",
            departureDate = dateLabel,
            passengerName = passengerName.ifBlank { "Arjun Malhotra" },
            passengerCount = passengerCount,
            referenceCode = ref,
            cardUsedId = cardId,
            totalAmountInr = total,
            status = "CONFIRMED",
            seatOrTailInfo = if (offer.category.name == "FLIGHTS") "Suite 2A · Priority" else "Confirmed Voucher",
            gateOrPlatform = offer.provider
        )
        bookingDao.insertBooking(booking)
        cardStateDao.recordCardSpend(cardId, total, (total / 250).toInt().coerceAtLeast(50))
        notificationDao.insertNotification(
            NotificationEntity(
                title = "Booking Confirmed · $ref",
                message = "${offer.title} added to your itinerary. Authorized travel checkout completed.",
                category = "BOOKING",
                timestampLabel = "Just now",
                isUnread = true
            )
        )
        return booking
    }

    suspend fun cancelTrainOrBooking(booking: BookingEntity): Long {
        val refundAmount = CatalogData.calculateTrainRefund(booking.totalAmountInr)
        bookingDao.cancelBooking(
            bookingId = booking.id,
            refundStatus = "PROCESSING",
            refundAmount = refundAmount
        )
        notificationDao.insertNotification(
            NotificationEntity(
                title = "Cancellation Initiated · ${booking.referenceCode}",
                message = "Demo refund of ${CatalogData.formatInr(refundAmount)} queued to your original travel card.",
                category = "BOOKING",
                timestampLabel = "Just now",
                isUnread = true
            )
        )
        return refundAmount
    }

    suspend fun findBookingByPnr(pnr: String): BookingEntity? {
        return bookingDao.findByReference(pnr.trim())
    }

    suspend fun toggleCardFrozen(cardId: String, frozen: Boolean) {
        cardStateDao.setCardFrozen(cardId, frozen)
    }

    suspend fun addEmergencyContact(name: String, relation: String, phone: String) {
        if (name.isBlank() || phone.isBlank()) return
        contactDao.insertContact(
            EmergencyContactEntity(
                name = name.trim(),
                relation = relation.ifBlank { "Trusted Contact" }.trim(),
                phoneNumber = phone.trim(),
                shareLiveLocation = true
            )
        )
    }

    suspend fun removeEmergencyContact(id: Int) {
        contactDao.deleteContactById(id)
    }

    suspend fun markAllNotificationsRead() {
        notificationDao.markAllRead()
    }

    suspend fun updateMobileVerification(mobile: String, verified: Boolean) {
        val current = profileDao.getProfileOnce() ?: SecurityProfileEntity()
        profileDao.upsertProfile(
            current.copy(
                mobileNumber = mobile.trim(),
                isMobileVerified = verified
            )
        )
        if (verified) {
            notificationDao.insertNotification(
                NotificationEntity(
                    title = "Mobile Verified",
                    message = "Secure login linked to ${mobile.trim()}. OTP was not stored.",
                    category = "SECURITY",
                    timestampLabel = "Just now",
                    isUnread = true
                )
            )
        }
    }

    suspend fun markAadhaarVerifiedZeroStorage(tokenSuffix: String) {
        // Explicitly never stores Aadhaar number or OTP — only a masked verification token suffix.
        val current = profileDao.getProfileOnce() ?: SecurityProfileEntity()
        profileDao.upsertProfile(
            current.copy(
                isAadhaarVerified = true,
                aadhaarStatusLabel = "Verified (Authorized e-KYC Demo)",
                kycTokenLast4 = tokenSuffix.takeLast(4).padStart(4, 'X')
            )
        )
        notificationDao.insertNotification(
            NotificationEntity(
                title = "Identity e-KYC Verified",
                message = "Authorized demo verification complete. Zero Aadhaar digits or OTPs stored.",
                category = "SECURITY",
                timestampLabel = "Just now",
                isUnread = true
            )
        )
    }

    suspend fun setFaceAuthEnabled(enabled: Boolean) {
        val current = profileDao.getProfileOnce() ?: SecurityProfileEntity()
        profileDao.upsertProfile(current.copy(isFaceAuthEnabled = enabled))
    }

    suspend fun updatePrivacySettings(
        locationSharing: Boolean? = null,
        satelliteAlerts: Boolean? = null,
        itineraryNotifications: Boolean? = null,
        biometricLock: Boolean? = null
    ) {
        val current = profileDao.getProfileOnce() ?: SecurityProfileEntity()
        profileDao.upsertProfile(
            current.copy(
                isLocationSharingEnabled = locationSharing ?: current.isLocationSharingEnabled,
                isSatelliteAlertsEnabled = satelliteAlerts ?: current.isSatelliteAlertsEnabled,
                isItineraryNotificationsEnabled = itineraryNotifications ?: current.isItineraryNotificationsEnabled,
                isBiometricLockEnabled = biometricLock ?: current.isBiometricLockEnabled
            )
        )
    }
}
