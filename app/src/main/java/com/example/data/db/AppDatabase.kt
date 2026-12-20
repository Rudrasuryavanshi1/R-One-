package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        BookingEntity::class,
        EmergencyContactEntity::class,
        TravelCardStateEntity::class,
        NotificationEntity::class,
        SecurityProfileEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun bookingDao(): BookingDao
    abstract fun emergencyContactDao(): EmergencyContactDao
    abstract fun travelCardStateDao(): TravelCardStateDao
    abstract fun notificationDao(): NotificationDao
    abstract fun securityProfileDao(): SecurityProfileDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "r_india_travel_demo.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
