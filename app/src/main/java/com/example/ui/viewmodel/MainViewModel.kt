package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.AiRepository
import com.example.data.ai.DemoAiRepository
import com.example.data.ai.GarbageDetectionResult
import com.example.data.ai.WasteScanResult
import com.example.data.export.ExportUtils
import com.example.data.export.ImageUtils
import com.example.data.geo.NaviMumbaiGeo
import com.example.data.local.AppSettingsPrefs
import com.example.data.local.BinHistoryEntity
import com.example.data.local.CampaignEntity
import com.example.data.local.ComplaintEntity
import com.example.data.local.NotificationEntity
import com.example.data.local.PlasticLogEntity
import com.example.data.local.ScanFeedbackEntity
import com.example.data.local.SettingsDataStore
import com.example.data.local.SmartBinEntity
import com.example.data.local.SmartWasteDatabase
import com.example.data.local.UserEntity
import com.example.data.local.VehicleEntity
import com.example.data.model.AppLanguage
import com.example.data.model.AppSection
import com.example.data.model.ComplaintSeverity
import com.example.data.model.ComplaintStatus
import com.example.data.model.DashboardStats
import com.example.data.model.LocalityStats
import com.example.data.model.NaviMumbaiLocalities
import com.example.data.model.UserRole
import com.example.data.model.WeatherAqiUiState
import com.example.data.network.WeatherRepository
import com.example.data.repository.AggregationEngine
import com.example.data.repository.WasteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val hasPhoto: Boolean = false,
    val isDemoAi: Boolean = true
)

data class DuplicatePromptState(
    val pendingComplaint: ComplaintEntity,
    val matches: List<ComplaintEntity>
)

data class MainUiState(
    val currentSection: AppSection = AppSection.HOME,
    val backStack: List<AppSection> = emptyList(),
    val prefs: AppSettingsPrefs = AppSettingsPrefs(),
    val currentUser: UserEntity? = null,
    val allUsers: List<UserEntity> = emptyList(),
    val complaints: List<ComplaintEntity> = emptyList(),
    val bins: List<SmartBinEntity> = emptyList(),
    val binHistory: List<BinHistoryEntity> = emptyList(),
    val vehicles: List<VehicleEntity> = emptyList(),
    val notifications: List<NotificationEntity> = emptyList(),
    val campaigns: List<CampaignEntity> = emptyList(),
    val scanFeedback: List<ScanFeedbackEntity> = emptyList(),
    val plasticLogs: List<PlasticLogEntity> = emptyList(),
    val localityStats: List<LocalityStats> = emptyList(),
    val dashboardStats: DashboardStats = DashboardStats(0, 0, 0, 0, 0, 0, 0, 0, 0.0, 0),
    val suggestedRoutes: List<NaviMumbaiGeo.SuggestedVehicleRoute> = emptyList(),
    val unreadNotifications: Int = 0
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val db = SmartWasteDatabase.getInstance(application)
    private val settings = SettingsDataStore(application)
    private val repository = WasteRepository(db, settings)
    private val weatherRepository = WeatherRepository(application, settings)
    private val aiRepository: AiRepository = DemoAiRepository()

    private val _currentSection = MutableStateFlow(AppSection.HOME)
    private val _backStack = MutableStateFlow<List<AppSection>>(emptyList())

    private val _weatherState = MutableStateFlow(WeatherAqiUiState(isLoading = true))
    val weatherState: StateFlow<WeatherAqiUiState> = _weatherState.asStateFlow()

    private val _scanResult = MutableStateFlow<WasteScanResult?>(null)
    val scanResult: StateFlow<WasteScanResult?> = _scanResult.asStateFlow()

    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    private val _detectionResult = MutableStateFlow<GarbageDetectionResult?>(null)
    val detectionResult: StateFlow<GarbageDetectionResult?> = _detectionResult.asStateFlow()

    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(
        listOf(
            ChatMessage(
                id = "welcome",
                isUser = false,
                text = "Namaste! I am Swachh Mitra (Demo Mode). Ask me about Green/Blue/Red/Black bins, Ola Kachara, Suka Kachara, Raddi, or Ghanta Gadi!",
                isDemoAi = true
            )
        )
    )
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _isChatLoading = MutableStateFlow(false)
    val isChatLoading: StateFlow<Boolean> = _isChatLoading.asStateFlow()

    private val _duplicatePrompt = MutableStateFlow<DuplicatePromptState?>(null)
    val duplicatePrompt: StateFlow<DuplicatePromptState?> = _duplicatePrompt.asStateFlow()

    private val _lastSubmittedId = MutableStateFlow<String?>(null)
    val lastSubmittedId: StateFlow<String?> = _lastSubmittedId.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _hasUnsavedReportDraft = MutableStateFlow(false)
    val hasUnsavedReportDraft: StateFlow<Boolean> = _hasUnsavedReportDraft.asStateFlow()

    private val _pendingUnsavedNavTarget = MutableStateFlow<AppSection?>(null)
    val pendingUnsavedNavTarget: StateFlow<AppSection?> = _pendingUnsavedNavTarget.asStateFlow()

    private val _generatedOtp = MutableStateFlow<String>(generateOtp())
    val generatedOtp: StateFlow<String> = _generatedOtp.asStateFlow()

    private val _selectedQrBinId = MutableStateFlow<String?>(null)
    val selectedQrBinId: StateFlow<String?> = _selectedQrBinId.asStateFlow()

    private val coreDataFlow = combine(
        repository.users,
        repository.complaints,
        repository.bins,
        repository.binHistory,
        repository.vehicles
    ) { users, complaints, bins, binHistory, vehicles ->
        CoreLists(users, complaints, bins, binHistory, vehicles)
    }

    private val civicDataFlow = combine(
        repository.notifications,
        repository.campaigns,
        repository.scanFeedback,
        repository.plasticLogs
    ) { notifs, campaigns, feedback, plastic ->
        CivicLists(notifs, campaigns, feedback, plastic)
    }

    val uiState: StateFlow<MainUiState> = combine(
        _currentSection,
        _backStack,
        settings.prefsFlow,
        coreDataFlow,
        civicDataFlow
    ) { section, stack, prefs, core, civic ->
        val activeUser = core.users.find { it.id == prefs.activeUserId }
        val locStats = AggregationEngine.computeLocalityStats(core.complaints, core.bins)
        val dashStats = AggregationEngine.computeDashboardStats(core.complaints, core.bins, locStats)
        val routes = NaviMumbaiGeo.suggestOptimizedRoutes(core.bins, core.complaints, core.vehicles)
        MainUiState(
            currentSection = section,
            backStack = stack,
            prefs = prefs,
            currentUser = activeUser,
            allUsers = core.users,
            complaints = core.complaints,
            bins = core.bins,
            binHistory = core.binHistory,
            vehicles = core.vehicles,
            notifications = civic.notifications,
            campaigns = civic.campaigns,
            scanFeedback = civic.scanFeedback,
            plasticLogs = civic.plasticLogs,
            localityStats = locStats,
            dashboardStats = dashStats,
            suggestedRoutes = routes,
            unreadNotifications = civic.notifications.count { !it.isRead }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MainUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureSeededOnFirstRun()
            refreshWeather("Vashi")
        }
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun showMessage(msg: String) {
        _snackbarMessage.value = msg
    }

    fun setHasUnsavedDraft(dirty: Boolean) {
        _hasUnsavedReportDraft.value = dirty
    }

    fun navigateTo(target: AppSection, bypassUnsavedCheck: Boolean = false) {
        val current = _currentSection.value
        if (current == target) return
        if (!bypassUnsavedCheck && current == AppSection.REPORT && _hasUnsavedReportDraft.value) {
            _pendingUnsavedNavTarget.value = target
            return
        }
        if (target == AppSection.HOME) {
            _backStack.value = emptyList()
        } else {
            _backStack.value = (_backStack.value + current).takeLast(12)
        }
        _currentSection.value = target
    }

    fun confirmDiscardUnsavedAndNavigate() {
        val target = _pendingUnsavedNavTarget.value
        _pendingUnsavedNavTarget.value = null
        _hasUnsavedReportDraft.value = false
        if (target != null) {
            navigateTo(target, bypassUnsavedCheck = true)
        } else {
            navigateBack(bypassUnsavedCheck = true)
        }
    }

    fun dismissUnsavedPrompt() {
        _pendingUnsavedNavTarget.value = null
    }

    fun navigateBack(bypassUnsavedCheck: Boolean = false): Boolean {
        val current = _currentSection.value
        if (!bypassUnsavedCheck && current == AppSection.REPORT && _hasUnsavedReportDraft.value) {
            _pendingUnsavedNavTarget.value = null
            return true // handled by showing unsaved warning inside Report or via flag
        }
        val stack = _backStack.value
        return if (stack.isNotEmpty()) {
            _currentSection.value = stack.last()
            _backStack.value = stack.dropLast(1)
            true
        } else if (current != AppSection.HOME) {
            _currentSection.value = AppSection.HOME
            true
        } else {
            false
        }
    }

    // --- Authentication & Roles ---
    fun regenerateOtp() {
        _generatedOtp.value = generateOtp()
    }

    fun loginWithOtp(
        name: String,
        mobile: String,
        role: UserRole,
        locality: String,
        enteredOtp: String
    ): Boolean {
        val validMobile = Regex("^[6-9]\\d{9}$").matches(mobile.trim())
        if (name.trim().length < 2) {
            showMessage("Please enter a valid full name.")
            return false
        }
        if (!validMobile) {
            showMessage("Enter a valid 10-digit Indian mobile number (starting 6–9).")
            return false
        }
        if (enteredOtp.trim() != _generatedOtp.value) {
            showMessage("Invalid 6-digit demo OTP. Check the OTP shown on screen.")
            return false
        }
        viewModelScope.launch {
            val existing = repository.getUserByMobile(mobile.trim())
            val user = existing?.copy(
                name = name.trim(),
                role = role.name,
                homeLocality = locality,
                isGuest = false
            ) ?: UserEntity(
                id = "user_${mobile.trim()}",
                name = name.trim(),
                mobile = mobile.trim(),
                role = role.name,
                homeLocality = locality,
                greenPoints = 50,
                isGuest = false,
                isDemo = false
            )
            repository.upsertUser(user)
            refreshWeather(locality)
            showMessage("Signed in as ${user.name} (${role.label})")
        }
        return true
    }

    fun loginAsGuest(role: UserRole, locality: String) {
        viewModelScope.launch {
            val guest = UserEntity(
                id = "guest_${role.name.lowercase()}",
                name = "Guest ${role.label.substringBefore(" ")}",
                mobile = "9000000000",
                role = role.name,
                homeLocality = locality,
                greenPoints = 20,
                isGuest = true,
                isDemo = false
            )
            repository.upsertUser(guest)
            refreshWeather(locality)
            showMessage("Entered as Guest (${role.label})")
        }
    }

    fun switchActiveRoleDemo(role: UserRole) {
        val cur = uiState.value.currentUser ?: return
        viewModelScope.launch {
            repository.updateUserRole(cur, role)
            showMessage("Role switched to ${role.label}")
        }
    }

    fun logout() {
        viewModelScope.launch {
            settings.setActiveUserId(null)
            _generatedOtp.value = generateOtp()
            _currentSection.value = AppSection.HOME
            _backStack.value = emptyList()
        }
    }

    // --- Weather & AQI ---
    fun selectLocality(localityName: String) {
        viewModelScope.launch {
            settings.setSelectedLocality(localityName)
            refreshWeather(localityName)
        }
    }

    fun refreshWeather(localityName: String = uiState.value.prefs.selectedLocality) {
        viewModelScope.launch {
            _weatherState.value = _weatherState.value.copy(isLoading = true, localityName = localityName)
            _weatherState.value = weatherRepository.fetchLiveOrCached(localityName)
        }
    }

    // --- Reporting & Complaint Lifecycle ---
    fun submitOrCheckDuplicateComplaint(
        title: String,
        issueType: String,
        category: String,
        severity: ComplaintSeverity,
        locality: String,
        landmark: String,
        description: String,
        latitude: Double,
        longitude: Double,
        compressedPhotoPath: String?,
        isWaterPollution: Boolean
    ) {
        viewModelScope.launch {
            val curUser = uiState.value.currentUser
            val userId = curUser?.id ?: "guest"
            if (!NaviMumbaiGeo.isPointInNaviMumbai(latitude, longitude)) {
                showMessage("Location outside Navi Mumbai service boundary. Select a valid Navi Mumbai locality.")
                return@launch
            }
            if (repository.checkRateLimitExceeded(userId)) {
                showMessage("Rate limit reached: Max 5 reports per hour per user.")
                return@launch
            }
            val now = System.currentTimeMillis()
            val id = "NMCW-${(10000..99999).random()}"
            val alias = if (curUser != null) "${curUser.name.substringBefore(" ")} (${locality.take(3).uppercase()})" else "Citizen"
            val draft = ComplaintEntity(
                id = id,
                title = title.ifBlank { "$issueType in $locality" },
                issueType = issueType,
                category = category,
                severity = severity.name,
                status = ComplaintStatus.SUBMITTED.name,
                locality = locality,
                landmark = landmark.ifBlank { "$locality Main Road" },
                description = description.ifBlank { "$issueType reported via Navi Mumbai Smart Waste." },
                latitude = latitude,
                longitude = longitude,
                beforePhotoUri = compressedPhotoPath,
                reporterUserId = userId,
                reporterAlias = alias,
                isWaterPollution = isWaterPollution,
                isDemo = false,
                createdAtMillis = now,
                updatedAtMillis = now
            )

            val matches = repository.findNearbyDuplicates(uiState.value.complaints, latitude, longitude, category)
            if (matches.isNotEmpty()) {
                _duplicatePrompt.value = DuplicatePromptState(draft, matches)
            } else {
                repository.submitComplaint(draft, curUser)
                _hasUnsavedReportDraft.value = false
                _lastSubmittedId.value = draft.id
                showMessage("Complaint ${draft.id} submitted (+25 Green Points)")
            }
        }
    }

    fun confirmSubmitAsNewFromDuplicate() {
        val dup = _duplicatePrompt.value ?: return
        _duplicatePrompt.value = null
        viewModelScope.launch {
            repository.submitComplaint(dup.pendingComplaint, uiState.value.currentUser)
            _hasUnsavedReportDraft.value = false
            _lastSubmittedId.value = dup.pendingComplaint.id
            showMessage("Submitted new complaint ${dup.pendingComplaint.id}")
        }
    }

    fun supportDuplicateInstead(existingId: String) {
        _duplicatePrompt.value = null
        viewModelScope.launch {
            repository.supportExistingComplaint(existingId, uiState.value.currentUser)
            _hasUnsavedReportDraft.value = false
            showMessage("Supported existing complaint $existingId (+10 Green Points)")
        }
    }

    fun dismissDuplicateDialog() {
        _duplicatePrompt.value = null
    }

    fun clearLastSubmittedId() {
        _lastSubmittedId.value = null
    }

    fun advanceComplaintStatus(
        complaintId: String,
        targetStatus: ComplaintStatus,
        workerName: String? = null,
        rejectionReason: String? = null,
        afterPhotoPath: String? = null
    ) {
        val role = UserRole.fromName(uiState.value.currentUser?.role ?: UserRole.CITIZEN.name)
        if (targetStatus == ComplaintStatus.RESOLVED && !role.canResolve) {
            showMessage("Only Worker, Supervisor, or Admin can resolve complaints.")
            return
        }
        if (targetStatus == ComplaintStatus.RESOLVED && afterPhotoPath.isNullOrBlank()) {
            showMessage("An after-cleaning photograph is mandatory to mark a complaint Resolved.")
            return
        }
        if (targetStatus == ComplaintStatus.REJECTED && rejectionReason.isNullOrBlank()) {
            showMessage("Please provide a rejection reason.")
            return
        }
        viewModelScope.launch {
            repository.updateComplaintStatus(
                complaintId = complaintId,
                newStatus = targetStatus,
                assignedWorker = workerName,
                rejectionReason = rejectionReason,
                afterPhotoUri = afterPhotoPath
            )
            showMessage("Complaint $complaintId updated to ${targetStatus.label}")
        }
    }

    // --- AI Scanner, Garbage Detection & Swachh Mitra ---
    fun runAiScanner(description: String, hasImageAttached: Boolean) {
        viewModelScope.launch {
            _isScanning.value = true
            val res = aiRepository.analyzeWasteItem(description, hasImageAttached)
            _scanResult.value = res
            repository.saveScanFeedback(
                ScanFeedbackEntity(
                    itemDescription = description.ifBlank { "Image-only sample" },
                    predictedCategory = res.category,
                    correctedCategory = res.category,
                    confidencePercent = res.confidencePercent,
                    wasCorrected = false,
                    modeLabel = "DEMO AI",
                    createdAtMillis = System.currentTimeMillis()
                )
            )
            _isScanning.value = false
        }
    }

    fun correctLastScan(description: String, predicted: String, corrected: String, confidence: Int) {
        viewModelScope.launch {
            repository.saveScanFeedback(
                ScanFeedbackEntity(
                    itemDescription = description.ifBlank { "Manual correction" },
                    predictedCategory = predicted,
                    correctedCategory = corrected,
                    confidencePercent = confidence,
                    wasCorrected = true,
                    modeLabel = "MANUAL CORRECTION",
                    createdAtMillis = System.currentTimeMillis()
                )
            )
            val info = com.example.data.model.WasteCatalog.infoFor(corrected)
            _scanResult.value = _scanResult.value?.copy(
                category = info.name,
                disposalMethod = info.disposalMethod,
                recyclingPossibility = info.recyclingPossibility,
                environmentalImpact = info.environmentalImpact,
                suggestedBinLabel = "${info.suggestedBin.label} (${info.suggestedBin.subtitle})",
                isLowConfidenceWarning = false
            )
            showMessage("Saved correction: $predicted → $corrected")
        }
    }

    fun detectGarbageForDraft(description: String, hasPhoto: Boolean) {
        viewModelScope.launch {
            _detectionResult.value = aiRepository.detectGarbageFromReport(description, hasPhoto)
        }
    }

    fun clearDetectionResult() {
        _detectionResult.value = null
    }

    fun sendSwachhMitraMessage(question: String, oneLineOnly: Boolean, hasPhoto: Boolean) {
        if (question.isBlank() && !hasPhoto) return
        val prompt = question.ifBlank { "Analyze attached waste photo and guide disposal." }
        val lang = AppLanguage.fromCode(uiState.value.prefs.languageCode)
        val userMsg = ChatMessage("u_${System.currentTimeMillis()}", true, prompt, hasPhoto, false)
        _chatMessages.value = _chatMessages.value + userMsg
        viewModelScope.launch {
            _isChatLoading.value = true
            val reply = aiRepository.askSwachhMitra(prompt, lang, oneLineOnly, hasPhoto)
            _chatMessages.value = _chatMessages.value + ChatMessage(
                id = "a_${System.currentTimeMillis()}",
                isUser = false,
                text = reply.text,
                isDemoAi = reply.isDemoMode
            )
            _isChatLoading.value = false
        }
    }

    fun retryLastSwachhMitra(oneLineOnly: Boolean) {
        val lastUser = _chatMessages.value.lastOrNull { it.isUser } ?: return
        sendSwachhMitraMessage(lastUser.text, oneLineOnly, lastUser.hasPhoto)
    }

    // --- Smart Bins, QR & Fleet ---
    fun markBinCollected(bin: SmartBinEntity) {
        val name = uiState.value.currentUser?.name ?: "Sanitation Team"
        viewModelScope.launch {
            repository.markBinCollected(bin, name)
            showMessage("${bin.binId} marked collected")
        }
    }

    fun simulateBinReadings() {
        viewModelScope.launch {
            repository.simulateBinSensorTick(uiState.value.bins)
            showMessage("Simulated ultrasonic sensor tick applied")
        }
    }

    fun simulateVehicleMovement() {
        viewModelScope.launch {
            repository.simulateVehicleStep(uiState.value.vehicles)
            showMessage("Simulated vehicle GPS positions updated")
        }
    }

    fun openQrForBin(binId: String?) {
        _selectedQrBinId.value = binId
    }

    fun reportBinIssue(bin: SmartBinEntity, issueNote: String) {
        viewModelScope.launch {
            repository.reportBinProblem(bin, issueNote, uiState.value.currentUser)
            showMessage("Reported issue for ${bin.binId}")
        }
    }

    // --- Community, Learn & Calculators ---
    fun toggleCampaignJoin(campaign: CampaignEntity) {
        viewModelScope.launch {
            repository.toggleCampaignJoin(campaign, uiState.value.currentUser)
        }
    }

    fun toggleChallengeDone(challengeId: String) {
        viewModelScope.launch {
            settings.toggleChallengeDone(challengeId)
        }
    }

    fun saveQuizScore(score: Int) {
        viewModelScope.launch {
            settings.updateQuizBest(score)
            val cur = uiState.value.currentUser
            if (cur != null && score >= 4) {
                repository.upsertUser(cur.copy(greenPoints = cur.greenPoints + 20))
            }
        }
    }

    fun savePlasticFootprint(dailyItems: Int, grams: Int, monthlyKg: Double, topAlt: String) {
        viewModelScope.launch {
            repository.savePlasticLog(
                PlasticLogEntity(
                    dailyItems = dailyItems,
                    estimatedDailyGrams = grams,
                    estimatedMonthlyKg = monthlyKg,
                    topAlternative = topAlt,
                    createdAtMillis = System.currentTimeMillis()
                )
            )
            showMessage("Plastic footprint log saved locally")
        }
    }

    // --- Notifications & Admin ---
    fun markNotificationRead(id: String) {
        viewModelScope.launch { repository.markNotificationRead(id) }
    }

    fun markAllNotificationsRead() {
        viewModelScope.launch { repository.markAllNotificationsRead() }
    }

    fun broadcastAnnouncement(title: String, message: String) {
        if (title.isBlank() || message.isBlank()) return
        viewModelScope.launch {
            repository.addBroadcastNotification(title.trim(), message.trim())
            showMessage("Broadcast notification sent locally")
        }
    }

    fun updateAnyUserRole(user: UserEntity, role: UserRole) {
        viewModelScope.launch {
            repository.updateUserRole(user, role)
            showMessage("Updated ${user.name} role to ${role.label}")
        }
    }

    // --- Profile & Settings ---
    fun setDarkTheme(enabled: Boolean) {
        viewModelScope.launch { settings.setDarkTheme(enabled) }
    }

    fun setLanguage(lang: AppLanguage) {
        viewModelScope.launch { settings.setLanguage(lang.code) }
    }

    fun updateProfile(name: String, locality: String, avatarUri: Uri?, context: Context) {
        val cur = uiState.value.currentUser ?: return
        viewModelScope.launch {
            val savedPath = avatarUri?.let {
                ImageUtils.compressAndSaveUri(context, it, "avatar_${cur.id}", centerSquareCrop = true, maxDimension = 480)
            }
            repository.updateUserProfile(cur, name.ifBlank { cur.name }, locality, savedPath)
            refreshWeather(locality)
            showMessage("Profile saved locally")
        }
    }

    fun restoreDemoDataset() {
        viewModelScope.launch {
            repository.restoreDemoDataInternal()
            showMessage("Demo dataset restored (no duplicates created)")
        }
    }

    fun removeDemoDataset() {
        viewModelScope.launch {
            repository.removeDemoDataOnly()
            showMessage("Demo records removed")
        }
    }

    fun deleteAllData() {
        viewModelScope.launch {
            repository.wipeAllLocalData()
            showMessage("All local app data wiped")
        }
    }

    // --- Exports (CSV / JSON / PDF / Print) ---
    fun exportCsvAndShare(context: Context) {
        val csv = ExportUtils.buildComplaintsCsv(uiState.value.complaints)
        val file = java.io.File(context.cacheDir, "NaviMumbai_Complaints_${System.currentTimeMillis()}.csv")
        file.writeText(csv)
        ExportUtils.shareFile(context, file, "text/csv", "Export Complaints CSV")
    }

    fun exportUserJsonAndShare(context: Context) {
        val state = uiState.value
        val json = ExportUtils.buildUserDataJson(state.currentUser, state.complaints, state.bins, state.localityStats)
        val file = java.io.File(context.cacheDir, "NaviMumbai_LocalData_${System.currentTimeMillis()}.json")
        file.writeText(json)
        ExportUtils.shareFile(context, file, "application/json", "Export Local JSON Data")
    }

    fun generateAndShareSustainabilityPdf(context: Context, printInstead: Boolean = false) {
        val state = uiState.value
        val pdf = ExportUtils.generateSustainabilityPdfFile(
            context = context,
            stats = state.dashboardStats,
            localities = state.localityStats,
            bins = state.bins,
            binHistory = state.binHistory,
            complaints = state.complaints
        )
        if (printInstead) {
            ExportUtils.printPdfFile(context, pdf)
        } else {
            ExportUtils.shareFile(context, pdf, "application/pdf", "Share Sustainability Report PDF")
        }
    }

    private fun generateOtp(): String = (100000..999999).random().toString()

    private data class CoreLists(
        val users: List<UserEntity>,
        val complaints: List<ComplaintEntity>,
        val bins: List<SmartBinEntity>,
        val binHistory: List<BinHistoryEntity>,
        val vehicles: List<VehicleEntity>
    )

    private data class CivicLists(
        val notifications: List<NotificationEntity>,
        val campaigns: List<CampaignEntity>,
        val scanFeedback: List<ScanFeedbackEntity>,
        val plasticLogs: List<PlasticLogEntity>
    )
}
