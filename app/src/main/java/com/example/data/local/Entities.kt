package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val name: String,
    val mobile: String, // Masked/kept private on public views
    val role: String, // UserRole name
    val homeLocality: String,
    val greenPoints: Int = 0,
    val avatarPath: String? = null,
    val isGuest: Boolean = false,
    val isDemo: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "complaints")
data class ComplaintEntity(
    @PrimaryKey val id: String,
    val title: String,
    val issueType: String,
    val category: String,
    val severity: String,
    val status: String,
    val locality: String,
    val landmark: String,
    val description: String,
    val latitude: Double,
    val longitude: Double,
    val beforePhotoUri: String? = null,
    val afterPhotoUri: String? = null,
    val useDemoBeforeDrawable: Boolean = false,
    val useDemoAfterDrawable: Boolean = false,
    val reporterUserId: String,
    val reporterAlias: String, // Privacy-safe alias (no phone exposed)
    val assignedWorkerName: String? = null,
    val rejectionReason: String? = null,
    val supportCount: Int = 1,
    val isWaterPollution: Boolean = false,
    val isDemo: Boolean = false,
    val createdAtMillis: Long,
    val updatedAtMillis: Long,
    val resolvedAtMillis: Long? = null
)

@Entity(tableName = "smart_bins")
data class SmartBinEntity(
    @PrimaryKey val binId: String,
    val locality: String,
    val locationLabel: String,
    val wasteType: String,
    val fillPercent: Int,
    val sensorStatus: String, // "ONLINE_SIMULATED", "ALERT_OVERFLOW", "MAINTENANCE"
    val latitude: Double,
    val longitude: Double,
    val lastCollectedMillis: Long,
    val qrPayload: String,
    val isDemo: Boolean = true
)

@Entity(tableName = "bin_history")
data class BinHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val binId: String,
    val locality: String,
    val fillBeforeCollect: Int,
    val collectedBy: String,
    val collectedAtMillis: Long,
    val note: String = "",
    val isDemo: Boolean = false
)

@Entity(tableName = "vehicles")
data class VehicleEntity(
    @PrimaryKey val vehicleId: String,
    val vehicleType: String,
    val driverName: String,
    val assignedLocality: String,
    val status: String, // "ACTIVE", "EN_ROUTE", "IDLE"
    val latitude: Double,
    val longitude: Double,
    val pendingStops: Int,
    val completedStops: Int,
    val currentTask: String,
    val isDemo: Boolean = true
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey val id: String,
    val title: String,
    val message: String,
    val type: String,
    val relatedId: String? = null,
    val isRead: Boolean = false,
    val isDemo: Boolean = false,
    val createdAtMillis: Long
)

@Entity(tableName = "campaigns")
data class CampaignEntity(
    @PrimaryKey val id: String,
    val title: String,
    val locality: String,
    val dateLabel: String,
    val description: String,
    val volunteersCount: Int,
    val targetVolunteers: Int,
    val userJoined: Boolean = false,
    val isDemo: Boolean = true
)

@Entity(tableName = "scan_feedback")
data class ScanFeedbackEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val itemDescription: String,
    val predictedCategory: String,
    val correctedCategory: String,
    val confidencePercent: Int,
    val wasCorrected: Boolean,
    val modeLabel: String, // "DEMO AI"
    val createdAtMillis: Long
)

@Entity(tableName = "plastic_logs")
data class PlasticLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dailyItems: Int,
    val estimatedDailyGrams: Int,
    val estimatedMonthlyKg: Double,
    val topAlternative: String,
    val createdAtMillis: Long
)
