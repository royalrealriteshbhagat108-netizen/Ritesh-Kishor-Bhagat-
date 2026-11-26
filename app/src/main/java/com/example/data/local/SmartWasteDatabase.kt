package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserEntity::class,
        ComplaintEntity::class,
        SmartBinEntity::class,
        BinHistoryEntity::class,
        VehicleEntity::class,
        NotificationEntity::class,
        CampaignEntity::class,
        ScanFeedbackEntity::class,
        PlasticLogEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class SmartWasteDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun complaintDao(): ComplaintDao
    abstract fun smartBinDao(): SmartBinDao
    abstract fun binHistoryDao(): BinHistoryDao
    abstract fun vehicleDao(): VehicleDao
    abstract fun notificationDao(): NotificationDao
    abstract fun campaignDao(): CampaignDao
    abstract fun scanFeedbackDao(): ScanFeedbackDao
    abstract fun plasticLogDao(): PlasticLogDao

    companion object {
        @Volatile
        private var INSTANCE: SmartWasteDatabase? = null

        fun getInstance(context: Context): SmartWasteDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SmartWasteDatabase::class.java,
                    "navi_mumbai_smart_waste.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
