package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface BookingDao {
    @Query("SELECT * FROM bookings ORDER BY createdAt DESC")
    fun observeAllBookings(): Flow<List<BookingEntity>>

    @Query("SELECT COUNT(*) FROM bookings")
    suspend fun countBookings(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBooking(booking: BookingEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookings(bookings: List<BookingEntity>)

    @Query(
        "UPDATE bookings SET status = 'CANCELLED', refundStatus = :refundStatus, refundAmountInr = :refundAmount WHERE id = :bookingId"
    )
    suspend fun cancelBooking(bookingId: String, refundStatus: String, refundAmount: Long)

    @Query("SELECT * FROM bookings WHERE referenceCode = :reference LIMIT 1")
    suspend fun findByReference(reference: String): BookingEntity?
}

@Dao
interface EmergencyContactDao {
    @Query("SELECT * FROM emergency_contacts ORDER BY id ASC")
    fun observeContacts(): Flow<List<EmergencyContactEntity>>

    @Query("SELECT COUNT(*) FROM emergency_contacts")
    suspend fun countContacts(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContact(contact: EmergencyContactEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContacts(contacts: List<EmergencyContactEntity>)

    @Query("DELETE FROM emergency_contacts WHERE id = :id")
    suspend fun deleteContactById(id: Int)
}

@Dao
interface TravelCardStateDao {
    @Query("SELECT * FROM travel_card_states")
    fun observeCardStates(): Flow<List<TravelCardStateEntity>>

    @Query("SELECT COUNT(*) FROM travel_card_states")
    suspend fun countCardStates(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStates(states: List<TravelCardStateEntity>)

    @Query("UPDATE travel_card_states SET isFrozen = :frozen WHERE cardId = :cardId")
    suspend fun setCardFrozen(cardId: String, frozen: Boolean)

    @Query("UPDATE travel_card_states SET demoSpendInr = demoSpendInr + :amount, rewardPoints = rewardPoints + :points WHERE cardId = :cardId")
    suspend fun recordCardSpend(cardId: String, amount: Long, points: Int)
}

@Dao
interface NotificationDao {
    @Query("SELECT * FROM notifications ORDER BY createdAt DESC")
    fun observeNotifications(): Flow<List<NotificationEntity>>

    @Query("SELECT COUNT(*) FROM notifications")
    suspend fun countNotifications(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotifications(notifications: List<NotificationEntity>)

    @Query("UPDATE notifications SET isUnread = 0")
    suspend fun markAllRead()
}

@Dao
interface SecurityProfileDao {
    @Query("SELECT * FROM security_profile WHERE id = 1")
    fun observeProfile(): Flow<SecurityProfileEntity?>

    @Query("SELECT * FROM security_profile WHERE id = 1")
    suspend fun getProfileOnce(): SecurityProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: SecurityProfileEntity)

    @Update
    suspend fun updateProfile(profile: SecurityProfileEntity)
}
