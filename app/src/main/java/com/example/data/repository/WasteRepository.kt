package com.example.data.repository

import com.example.data.geo.NaviMumbaiGeo
import com.example.data.local.BinHistoryEntity
import com.example.data.local.CampaignEntity
import com.example.data.local.ComplaintEntity
import com.example.data.local.NotificationEntity
import com.example.data.local.PlasticLogEntity
import com.example.data.local.ScanFeedbackEntity
import com.example.data.local.SeedData
import com.example.data.local.SettingsDataStore
import com.example.data.local.SmartBinEntity
import com.example.data.local.SmartWasteDatabase
import com.example.data.local.UserEntity
import com.example.data.local.VehicleEntity
import com.example.data.model.ComplaintSeverity
import com.example.data.model.ComplaintStatus
import com.example.data.model.DashboardStats
import com.example.data.model.LocalityStats
import com.example.data.model.NaviMumbaiLocalities
import com.example.data.model.UserRole
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlin.math.roundToInt

object AggregationEngine {
    fun computeDashboardStats(
        complaints: List<ComplaintEntity>,
        bins: List<SmartBinEntity>,
        localityStats: List<LocalityStats>
    ): DashboardStats {
        val now = System.currentTimeMillis()
        val weekAgo = now - 7 * 86_400_000L

        val total = complaints.size
        val resolved = complaints.count { it.status == ComplaintStatus.RESOLVED.name }
        val rejected = complaints.count { it.status == ComplaintStatus.REJECTED.name }
        val verified = complaints.count {
            it.status == ComplaintStatus.VERIFIED.name ||
                it.status == ComplaintStatus.ASSIGNED.name ||
                it.status == ComplaintStatus.IN_PROGRESS.name ||
                it.status == ComplaintStatus.RESOLVED.name
        }
        val pending = complaints.count {
            it.status != ComplaintStatus.RESOLVED.name && it.status != ComplaintStatus.REJECTED.name
        }
        val effectiveDenominator = (total - rejected).coerceAtLeast(1)
        val resRate = ((resolved.toDouble() / effectiveDenominator) * 100.0).roundToInt()
        val weekly = complaints.count { it.createdAtMillis >= weekAgo }

        val resolvedDurations = complaints.mapNotNull { c ->
            if (c.status == ComplaintStatus.RESOLVED.name && c.resolvedAtMillis != null && c.resolvedAtMillis > c.createdAtMillis) {
                (c.resolvedAtMillis - c.createdAtMillis) / 3_600_000.0
            } else null
        }
        val avgHrs = if (resolvedDurations.isNotEmpty()) resolvedDurations.average() else 0.0
        val activeHotspots = localityStats.count { it.riskLevel == "High" }
        val overflowingBins = bins.count { it.fillPercent >= 85 }

        return DashboardStats(
            totalComplaints = total,
            pendingComplaints = pending,
            verifiedComplaints = verified,
            resolvedComplaints = resolved,
            rejectedComplaints = rejected,
            resolutionRatePercent = if (total == 0) 0 else resRate,
            activeHotspots = activeHotspots,
            weeklyComplaints = weekly,
            avgResolutionHours = avgHrs,
            overflowingBins = overflowingBins
        )
    }

    fun computeLocalityStats(
        complaints: List<ComplaintEntity>,
        bins: List<SmartBinEntity>
    ): List<LocalityStats> {
        val now = System.currentTimeMillis()
        val weekAgo = now - 7 * 86_400_000L

        return NaviMumbaiLocalities.all.map { loc ->
            val areaReports = complaints.filter { it.locality.equals(loc.name, ignoreCase = true) }
            val openReports = areaReports.filter {
                it.status != ComplaintStatus.RESOLVED.name && it.status != ComplaintStatus.REJECTED.name
            }
            val resolvedCount = areaReports.count { it.status == ComplaintStatus.RESOLVED.name }
            val recent7dCount = areaReports.count { it.createdAtMillis >= weekAgo }
            val repeatedBonus = if (areaReports.size >= 2) (areaReports.size - 1) * 4 else 0
            val severitySum = openReports.sumOf { ComplaintSeverity.fromName(it.severity).weight }

            val rawHotspot = (areaReports.size * 6) + (severitySum * 4) + (recent7dCount * 5) + repeatedBonus
            val hotspotScore = rawHotspot.coerceIn(0, 100)
            val riskLevel = when {
                hotspotScore >= 45 -> "High"
                hotspotScore >= 20 -> "Medium"
                else -> "Low"
            }

            val topCategory = areaReports
                .groupingBy { it.category }
                .eachCount()
                .maxByOrNull { it.value }
                ?.key ?: "None"

            val loadLabel = when {
                openReports.size >= 3 -> "Heavy"
                openReports.size == 2 -> "Moderate"
                openReports.size == 1 -> "Light"
                else -> "Clear"
            }

            // Indicative AI Cleanliness Score (0-100)
            val overflowCount = bins.count { it.locality.equals(loc.name, true) && it.fillPercent >= 85 }
            val resolutionPct = if (areaReports.isEmpty()) 100 else (resolvedCount * 100 / areaReports.size)
            val penalty = (openReports.size * 8) + (severitySum * 2) + (recent7dCount * 3) + (overflowCount * 7)
            val bonus = (resolutionPct / 10)
            val cleanliness = (94 - penalty + bonus).coerceIn(22, 99)

            LocalityStats(
                locality = loc,
                totalReports = areaReports.size,
                openComplaints = openReports.size,
                resolvedComplaints = resolvedCount,
                topCategory = topCategory,
                complaintLoadLabel = loadLabel,
                hotspotScore = hotspotScore,
                riskLevel = riskLevel,
                cleanlinessScore = cleanliness,
                isEstimatedPrediction = areaReports.isEmpty() || openReports.isNotEmpty()
            )
        }.sortedByDescending { it.hotspotScore }
    }
}

class WasteRepository(
    private val db: SmartWasteDatabase,
    val settings: SettingsDataStore
) {
    val users: Flow<List<UserEntity>> = db.userDao().observeAllUsers()
    val complaints: Flow<List<ComplaintEntity>> = db.complaintDao().observeAllComplaints()
    val bins: Flow<List<SmartBinEntity>> = db.smartBinDao().observeAllBins()
    val binHistory: Flow<List<BinHistoryEntity>> = db.binHistoryDao().observeHistory()
    val vehicles: Flow<List<VehicleEntity>> = db.vehicleDao().observeVehicles()
    val notifications: Flow<List<NotificationEntity>> = db.notificationDao().observeNotifications()
    val campaigns: Flow<List<CampaignEntity>> = db.campaignDao().observeCampaigns()
    val scanFeedback: Flow<List<ScanFeedbackEntity>> = db.scanFeedbackDao().observeFeedback()
    val plasticLogs: Flow<List<PlasticLogEntity>> = db.plasticLogDao().observeLogs()

    suspend fun ensureSeededOnFirstRun() {
        val prefs = settings.prefsFlow.first()
        if (!prefs.seeded) {
            restoreDemoDataInternal()
        }
    }

    suspend fun restoreDemoDataInternal() {
        val now = System.currentTimeMillis()
        db.userDao().insertAllIgnore(SeedData.demoUsers(now))
        db.complaintDao().insertAllIgnore(SeedData.demoComplaints(now))
        db.smartBinDao().insertAllIgnore(SeedData.demoBins(now))
        db.binHistoryDao().insertAllIgnore(SeedData.demoBinHistory(now))
        db.vehicleDao().insertAllIgnore(SeedData.demoVehicles())
        db.campaignDao().insertAllIgnore(SeedData.demoCampaigns())
        db.notificationDao().insertAllIgnore(SeedData.demoNotifications(now))
        settings.setSeeded(true)
    }

    suspend fun removeDemoDataOnly() {
        db.complaintDao().deleteDemoComplaints()
        db.smartBinDao().deleteDemoBins()
        db.binHistoryDao().deleteDemoHistory()
        db.vehicleDao().deleteDemoVehicles()
        db.campaignDao().deleteDemoCampaigns()
        db.notificationDao().deleteDemoNotifications()
        db.userDao().deleteDemoUsers()
        settings.touchLastUpdated()
    }

    suspend fun wipeAllLocalData() {
        db.complaintDao().clearAll()
        db.smartBinDao().clearAll()
        db.binHistoryDao().clearAll()
        db.vehicleDao().clearAll()
        db.campaignDao().clearAll()
        db.notificationDao().clearAll()
        db.scanFeedbackDao().clearAll()
        db.plasticLogDao().clearAll()
        db.userDao().clearAll()
        settings.resetAllPrefs()
    }

    suspend fun upsertUser(user: UserEntity) {
        db.userDao().upsertUser(user)
        settings.setActiveUserId(user.id)
        settings.setSelectedLocality(user.homeLocality)
    }

    suspend fun getUserByMobile(mobile: String): UserEntity? = db.userDao().getUserByMobile(mobile)
    suspend fun getUserById(id: String): UserEntity? = db.userDao().getUserById(id)

    suspend fun checkRateLimitExceeded(userId: String): Boolean {
        val oneHourAgo = System.currentTimeMillis() - 3_600_000L
        return db.complaintDao().countUserReportsSince(userId, oneHourAgo) >= 5
    }

    fun findNearbyDuplicates(
        existing: List<ComplaintEntity>,
        latitude: Double,
        longitude: Double,
        category: String
    ): List<ComplaintEntity> {
        return existing.filter { c ->
            val st = ComplaintStatus.fromName(c.status)
            if (st == ComplaintStatus.RESOLVED || st == ComplaintStatus.REJECTED) return@filter false
            val dist = NaviMumbaiGeo.haversineDistanceMeters(latitude, longitude, c.latitude, c.longitude)
            val sameCatWithin180 = c.category.equals(category, ignoreCase = true) && dist <= 180.0
            val anyCatWithin80 = dist <= 80.0
            sameCatWithin180 || anyCatWithin80
        }
    }

    suspend fun submitComplaint(complaint: ComplaintEntity, user: UserEntity?) {
        db.complaintDao().upsert(complaint)
        if (user != null) {
            db.userDao().upsertUser(user.copy(greenPoints = user.greenPoints + 25))
        }
        db.notificationDao().insert(
            NotificationEntity(
                id = "NOTIF-${System.currentTimeMillis()}",
                title = "Complaint Submitted: ${complaint.id}",
                message = "${complaint.issueType} reported in ${complaint.locality} (${complaint.severity}).",
                type = "SUBMITTED",
                relatedId = complaint.id,
                isRead = false,
                isDemo = false,
                createdAtMillis = System.currentTimeMillis()
            )
        )
        settings.touchLastUpdated()
    }

    suspend fun supportExistingComplaint(complaintId: String, supporter: UserEntity?) {
        val existing = db.complaintDao().getById(complaintId) ?: return
        db.complaintDao().update(
            existing.copy(
                supportCount = existing.supportCount + 1,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
        if (supporter != null) {
            db.userDao().upsertUser(supporter.copy(greenPoints = supporter.greenPoints + 10))
        }
        settings.touchLastUpdated()
    }

    suspend fun updateComplaintStatus(
        complaintId: String,
        newStatus: ComplaintStatus,
        assignedWorker: String? = null,
        rejectionReason: String? = null,
        afterPhotoUri: String? = null,
        useDemoAfterDrawable: Boolean? = null
    ) {
        val existing = db.complaintDao().getById(complaintId) ?: return
        val now = System.currentTimeMillis()
        val updated = existing.copy(
            status = newStatus.name,
            assignedWorkerName = assignedWorker ?: existing.assignedWorkerName,
            rejectionReason = rejectionReason ?: existing.rejectionReason,
            afterPhotoUri = afterPhotoUri ?: existing.afterPhotoUri,
            useDemoAfterDrawable = useDemoAfterDrawable ?: existing.useDemoAfterDrawable,
            updatedAtMillis = now,
            resolvedAtMillis = if (newStatus == ComplaintStatus.RESOLVED) now else existing.resolvedAtMillis
        )
        db.complaintDao().update(updated)
        db.notificationDao().insert(
            NotificationEntity(
                id = "NOTIF-${now}-${complaintId}",
                title = "Status Update: $complaintId",
                message = "Complaint moved to ${newStatus.label} in ${existing.locality}.",
                type = newStatus.name,
                relatedId = complaintId,
                isRead = false,
                isDemo = false,
                createdAtMillis = now
            )
        )
        settings.touchLastUpdated()
    }

    suspend fun markBinCollected(bin: SmartBinEntity, collectorName: String) {
        val now = System.currentTimeMillis()
        db.binHistoryDao().insert(
            BinHistoryEntity(
                binId = bin.binId,
                locality = bin.locality,
                fillBeforeCollect = bin.fillPercent,
                collectedBy = collectorName,
                collectedAtMillis = now,
                note = "Marked collected in prototype",
                isDemo = false
            )
        )
        db.smartBinDao().upsert(
            bin.copy(
                fillPercent = 6,
                sensorStatus = "ONLINE_SIMULATED",
                lastCollectedMillis = now
            )
        )
        settings.touchLastUpdated()
    }

    suspend fun simulateBinSensorTick(bins: List<SmartBinEntity>) {
        bins.forEach { bin ->
            val next = (bin.fillPercent + (3..9).random()).coerceAtMost(98)
            val status = if (next >= 85) "ALERT_OVERFLOW" else "ONLINE_SIMULATED"
            db.smartBinDao().upsert(bin.copy(fillPercent = next, sensorStatus = status))
            if (next >= 90 && bin.fillPercent < 90) {
                db.notificationDao().insert(
                    NotificationEntity(
                        id = "NOTIF-BIN-${bin.binId}-${System.currentTimeMillis()}",
                        title = "[SIMULATED] Overflow Alert: ${bin.binId}",
                        message = "${bin.locality} (${bin.locationLabel}) fill reached $next%.",
                        type = "BIN_OVERFLOW",
                        relatedId = bin.binId,
                        isRead = false,
                        isDemo = false,
                        createdAtMillis = System.currentTimeMillis()
                    )
                )
            }
        }
        settings.touchLastUpdated()
    }

    suspend fun simulateVehicleStep(vehicles: List<VehicleEntity>) {
        vehicles.forEach { v ->
            val dLat = ((-12..12).random()) * 0.00025
            val dLng = ((-12..12).random()) * 0.00025
            val nextLat = (v.latitude + dLat).coerceIn(18.96, 19.18)
            val nextLng = (v.longitude + dLng).coerceIn(72.99, 73.10)
            val done = if (v.pendingStops > 0) v.completedStops + 1 else v.completedStops
            val pending = (v.pendingStops - 1).coerceAtLeast(0)
            db.vehicleDao().upsert(
                v.copy(
                    latitude = nextLat,
                    longitude = nextLng,
                    completedStops = done,
                    pendingStops = pending,
                    status = if (pending == 0) "IDLE" else "EN_ROUTE"
                )
            )
        }
        settings.touchLastUpdated()
    }

    suspend fun reportBinProblem(bin: SmartBinEntity, issueNote: String, reporter: UserEntity?) {
        val now = System.currentTimeMillis()
        val id = "NMCW-BIN-${(1000..9999).random()}"
        db.complaintDao().upsert(
            ComplaintEntity(
                id = id,
                title = "Smart Bin Issue: ${bin.binId}",
                issueType = "Overflowing Bin",
                category = bin.wasteType,
                severity = ComplaintSeverity.HIGH.name,
                status = ComplaintStatus.SUBMITTED.name,
                locality = bin.locality,
                landmark = bin.locationLabel,
                description = issueNote,
                latitude = bin.latitude,
                longitude = bin.longitude,
                reporterUserId = reporter?.id ?: "guest",
                reporterAlias = reporter?.name ?: "Citizen",
                isDemo = false,
                createdAtMillis = now,
                updatedAtMillis = now
            )
        )
        db.notificationDao().insert(
            NotificationEntity(
                id = "NOTIF-$now",
                title = "QR Bin Issue Logged: ${bin.binId}",
                message = "$issueNote at ${bin.locality} (${bin.locationLabel}).",
                type = "SUBMITTED",
                relatedId = id,
                isRead = false,
                isDemo = false,
                createdAtMillis = now
            )
        )
        settings.touchLastUpdated()
    }

    suspend fun toggleCampaignJoin(campaign: CampaignEntity, user: UserEntity?) {
        val joining = !campaign.userJoined
        db.campaignDao().upsert(
            campaign.copy(
                userJoined = joining,
                volunteersCount = if (joining) campaign.volunteersCount + 1 else (campaign.volunteersCount - 1).coerceAtLeast(0)
            )
        )
        if (joining && user != null) {
            db.userDao().upsertUser(user.copy(greenPoints = user.greenPoints + 30))
        }
    }

    suspend fun addBroadcastNotification(title: String, message: String) {
        val now = System.currentTimeMillis()
        db.notificationDao().insert(
            NotificationEntity(
                id = "NOTIF-BCAST-$now",
                title = title,
                message = message,
                type = "ANNOUNCEMENT",
                isRead = false,
                isDemo = false,
                createdAtMillis = now
            )
        )
    }

    suspend fun markNotificationRead(id: String) = db.notificationDao().markRead(id)
    suspend fun markAllNotificationsRead() = db.notificationDao().markAllRead()

    suspend fun saveScanFeedback(feedback: ScanFeedbackEntity) {
        db.scanFeedbackDao().insert(feedback)
        settings.incrementScanCount()
    }

    suspend fun savePlasticLog(log: PlasticLogEntity) = db.plasticLogDao().insert(log)

    suspend fun updateUserRole(user: UserEntity, newRole: UserRole) {
        db.userDao().upsertUser(user.copy(role = newRole.name))
    }

    suspend fun updateUserProfile(user: UserEntity, name: String, homeLocality: String, avatarPath: String?) {
        db.userDao().upsertUser(
            user.copy(
                name = name,
                homeLocality = homeLocality,
                avatarPath = avatarPath ?: user.avatarPath
            )
        )
        settings.setSelectedLocality(homeLocality)
    }
}
