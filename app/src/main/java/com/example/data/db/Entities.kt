package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bookings")
data class BookingEntity(
    @PrimaryKey val id: String,
    val category: String, // PRIVATE_JET, TRAIN, FLIGHT, HOTEL, TRANSFER, CAR, PACKAGE
    val title: String,
    val subtitle: String,
    val routeOrLocation: String,
    val departureDate: String,
    val passengerName: String,
    val passengerCount: Int,
    val referenceCode: String, // PNR or Charter Ref
    val cardUsedId: String,
    val totalAmountInr: Long,
    val status: String, // CONFIRMED, BOARDING, IN_TRANSIT, CANCELLED
    val refundStatus: String = "NONE", // NONE, PROCESSING, REFUNDED
    val refundAmountInr: Long = 0L,
    val seatOrTailInfo: String,
    val gateOrPlatform: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "emergency_contacts")
data class EmergencyContactEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val relation: String,
    val phoneNumber: String,
    val shareLiveLocation: Boolean = true
)

@Entity(tableName = "travel_card_states")
data class TravelCardStateEntity(
    @PrimaryKey val cardId: String,
    val isFrozen: Boolean = false,
    val demoSpendInr: Long = 0L,
    val rewardPoints: Int = 0
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val message: String,
    val category: String, // BOOKING, LIVE, SATELLITE, SECURITY
    val timestampLabel: String,
    val isUnread: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "security_profile")
data class SecurityProfileEntity(
    @PrimaryKey val id: Int = 1,
    val memberName: String = "Arjun Malhotra",
    val mobileNumber: String = "+91 98200 44120",
    val isMobileVerified: Boolean = true,
    val isAadhaarVerified: Boolean = false,
    val aadhaarStatusLabel: String = "Not Verified",
    val kycTokenLast4: String = "",
    val isFaceAuthEnabled: Boolean = false,
    val isDeviceVerified: Boolean = true,
    val isLocationSharingEnabled: Boolean = true,
    val isSatelliteAlertsEnabled: Boolean = true,
    val isItineraryNotificationsEnabled: Boolean = true,
    val isBiometricLockEnabled: Boolean = true,
    val lastVerifiedDevice: String = "Android Flagship · Trusted Enclave"
)
