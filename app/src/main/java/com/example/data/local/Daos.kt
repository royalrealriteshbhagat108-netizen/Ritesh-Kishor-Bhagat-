package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users ORDER BY greenPoints DESC")
    fun observeAllUsers(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun getUserById(id: String): UserEntity?

    @Query("SELECT * FROM users WHERE mobile = :mobile LIMIT 1")
    suspend fun getUserByMobile(mobile: String): UserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUser(user: UserEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(users: List<UserEntity>)

    @Query("DELETE FROM users WHERE isDemo = 1")
    suspend fun deleteDemoUsers()

    @Query("DELETE FROM users")
    suspend fun clearAll()
}

@Dao
interface ComplaintDao {
    @Query("SELECT * FROM complaints ORDER BY createdAtMillis DESC")
    fun observeAllComplaints(): Flow<List<ComplaintEntity>>

    @Query("SELECT * FROM complaints WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): ComplaintEntity?

    @Query("SELECT COUNT(*) FROM complaints WHERE reporterUserId = :userId AND createdAtMillis >= :sinceMillis")
    suspend fun countUserReportsSince(userId: String, sinceMillis: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(complaint: ComplaintEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(complaints: List<ComplaintEntity>)

    @Update
    suspend fun update(complaint: ComplaintEntity)

    @Query("DELETE FROM complaints WHERE isDemo = 1")
    suspend fun deleteDemoComplaints()

    @Query("DELETE FROM complaints")
    suspend fun clearAll()
}

@Dao
interface SmartBinDao {
    @Query("SELECT * FROM smart_bins ORDER BY fillPercent DESC")
    fun observeAllBins(): Flow<List<SmartBinEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(bin: SmartBinEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(bins: List<SmartBinEntity>)

    @Query("DELETE FROM smart_bins WHERE isDemo = 1")
    suspend fun deleteDemoBins()

    @Query("DELETE FROM smart_bins")
    suspend fun clearAll()
}

@Dao
interface BinHistoryDao {
    @Query("SELECT * FROM bin_history ORDER BY collectedAtMillis DESC")
    fun observeHistory(): Flow<List<BinHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(history: BinHistoryEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(items: List<BinHistoryEntity>)

    @Query("DELETE FROM bin_history WHERE isDemo = 1")
    suspend fun deleteDemoHistory()

    @Query("DELETE FROM bin_history")
    suspend fun clearAll()
}

@Dao
interface VehicleDao {
    @Query("SELECT * FROM vehicles ORDER BY vehicleId ASC")
    fun observeVehicles(): Flow<List<VehicleEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(vehicle: VehicleEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(vehicles: List<VehicleEntity>)

    @Query("DELETE FROM vehicles WHERE isDemo = 1")
    suspend fun deleteDemoVehicles()

    @Query("DELETE FROM vehicles")
    suspend fun clearAll()
}

@Dao
interface NotificationDao {
    @Query("SELECT * FROM notifications ORDER BY createdAtMillis DESC")
    fun observeNotifications(): Flow<List<NotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(notification: NotificationEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(notifications: List<NotificationEntity>)

    @Query("UPDATE notifications SET isRead = 1 WHERE id = :id")
    suspend fun markRead(id: String)

    @Query("UPDATE notifications SET isRead = 1")
    suspend fun markAllRead()

    @Query("DELETE FROM notifications WHERE isDemo = 1")
    suspend fun deleteDemoNotifications()

    @Query("DELETE FROM notifications")
    suspend fun clearAll()
}

@Dao
interface CampaignDao {
    @Query("SELECT * FROM campaigns ORDER BY id ASC")
    fun observeCampaigns(): Flow<List<CampaignEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(campaign: CampaignEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(campaigns: List<CampaignEntity>)

    @Query("DELETE FROM campaigns WHERE isDemo = 1")
    suspend fun deleteDemoCampaigns()

    @Query("DELETE FROM campaigns")
    suspend fun clearAll()
}

@Dao
interface ScanFeedbackDao {
    @Query("SELECT * FROM scan_feedback ORDER BY createdAtMillis DESC")
    fun observeFeedback(): Flow<List<ScanFeedbackEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(feedback: ScanFeedbackEntity)

    @Query("DELETE FROM scan_feedback")
    suspend fun clearAll()
}

@Dao
interface PlasticLogDao {
    @Query("SELECT * FROM plastic_logs ORDER BY createdAtMillis DESC")
    fun observeLogs(): Flow<List<PlasticLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: PlasticLogEntity)

    @Query("DELETE FROM plastic_logs")
    suspend fun clearAll()
}
