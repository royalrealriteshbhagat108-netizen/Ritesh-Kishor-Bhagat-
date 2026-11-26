package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Assistant
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Compare
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Recycling
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.i18n.AppStrings
import com.example.data.model.AppLanguage
import com.example.data.model.AppSection
import com.example.data.model.NavGroup
import com.example.data.model.UserRole
import com.example.ui.components.AuthScreen
import com.example.ui.screens.AdminAndCommandScreen
import com.example.ui.screens.AiScannerAndAssistantScreen
import com.example.ui.screens.AnalyticsAndCityScreen
import com.example.ui.screens.CommunityAndLearnScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MapAndHotspotsScreen
import com.example.ui.screens.ProfileNotificationsSettingsScreen
import com.example.ui.screens.ReportWasteScreen
import com.example.ui.screens.SmartBinsAndFleetScreen
import com.example.ui.screens.TrackAndGalleryScreen
import com.example.ui.screens.WeatherAqiScreen
import com.example.ui.theme.AccentReportOrange
import com.example.ui.theme.SmartWasteTheme
import com.example.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: MainViewModel = viewModel()
            val state by vm.uiState.collectAsStateWithLifecycle()
            val weather by vm.weatherState.collectAsStateWithLifecycle()
            val scanResult by vm.scanResult.collectAsStateWithLifecycle()
            val isScanning by vm.isScanning.collectAsStateWithLifecycle()
            val detectionResult by vm.detectionResult.collectAsStateWithLifecycle()
            val chatMessages by vm.chatMessages.collectAsStateWithLifecycle()
            val isChatLoading by vm.isChatLoading.collectAsStateWithLifecycle()
            val duplicatePrompt by vm.duplicatePrompt.collectAsStateWithLifecycle()
            val lastSubmittedId by vm.lastSubmittedId.collectAsStateWithLifecycle()
            val snackbarMsg by vm.snackbarMessage.collectAsStateWithLifecycle()
            val pendingUnsavedNav by vm.pendingUnsavedNavTarget.collectAsStateWithLifecycle()
            val generatedOtp by vm.generatedOtp.collectAsStateWithLifecycle()

            val context = LocalContext.current
            val snackbarHostState = remember { SnackbarHostState() }
            var showAllModulesSheet by remember { mutableStateOf(false) }

            LaunchedEffect(snackbarMsg) {
                if (!snackbarMsg.isNullOrBlank()) {
                    snackbarHostState.showSnackbar(snackbarMsg!!)
                    vm.clearSnackbar()
                }
            }

            SmartWasteTheme(darkTheme = state.prefs.darkTheme) {
                val lang = AppLanguage.fromCode(state.prefs.languageCode)

                if (state.currentUser == null) {
                    Scaffold(
                        contentWindowInsets = WindowInsets.safeDrawing,
                        snackbarHost = { SnackbarHost(snackbarHostState) }
                    ) { innerPadding ->
                        AuthScreen(
                            generatedOtp = generatedOtp,
                            onRegenerateOtp = { vm.regenerateOtp() },
                            onLoginWithOtp = { name, mobile, role, loc, otp ->
                                vm.loginWithOtp(name, mobile, role, loc, otp)
                            },
                            onGuestLogin = { role, loc ->
                                vm.loginAsGuest(role, loc)
                            },
                            modifier = Modifier.padding(innerPadding)
                        )
                    }
                } else {
                    BackHandler(enabled = state.currentSection != AppSection.HOME) {
                        vm.navigateBack()
                    }

                    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                        val isWideScreen = maxWidth >= 680.dp

                        Scaffold(
                            contentWindowInsets = WindowInsets.safeDrawing,
                            snackbarHost = { SnackbarHost(snackbarHostState) },
                            topBar = {
                                SmartWasteTopBar(
                                    section = state.currentSection,
                                    lang = lang,
                                    canGoBack = state.currentSection != AppSection.HOME,
                                    unreadCount = state.unreadNotifications,
                                    darkTheme = state.prefs.darkTheme,
                                    onBack = { vm.navigateBack() },
                                    onToggleDark = { vm.setDarkTheme(!state.prefs.darkTheme) },
                                    onOpenNotifications = { vm.navigateTo(AppSection.NOTIFICATIONS) },
                                    onOpenAllModules = { showAllModulesSheet = true }
                                )
                            },
                            bottomBar = {
                                if (!isWideScreen) {
                                    SmartWasteBottomBar(
                                        currentSection = state.currentSection,
                                        lang = lang,
                                        onNavigate = { vm.navigateTo(it) },
                                        onOpenAllModules = { showAllModulesSheet = true }
                                    )
                                }
                            }
                        ) { innerPadding ->
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                            ) {
                                if (isWideScreen) {
                                    SmartWasteSideRail(
                                        currentSection = state.currentSection,
                                        lang = lang,
                                        onNavigate = { vm.navigateTo(it) },
                                        onOpenAllModules = { showAllModulesSheet = true }
                                    )
                                }

                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.TopCenter
                                ) {
                                    Box(modifier = Modifier.widthIn(max = 960.dp).fillMaxSize()) {
                                        val userRole = UserRole.fromName(state.currentUser?.role ?: UserRole.CITIZEN.name)
                                        when (state.currentSection) {
                                            AppSection.HOME -> HomeScreen(
                                                state = state,
                                                weather = weather,
                                                lang = lang,
                                                onNavigate = { vm.navigateTo(it) },
                                                onSelectLocality = { vm.selectLocality(it) }
                                            )

                                            AppSection.REPORT -> ReportWasteScreen(
                                                selectedLocality = state.prefs.selectedLocality,
                                                language = lang,
                                                duplicatePrompt = duplicatePrompt,
                                                lastSubmittedId = lastSubmittedId,
                                                detectionResult = detectionResult,
                                                pendingUnsavedTargetExists = pendingUnsavedNav != null,
                                                onDirtyChange = { vm.setHasUnsavedDraft(it) },
                                                onDetectGarbage = { d, hasPhoto -> vm.detectGarbageForDraft(d, hasPhoto) },
                                                onSubmitReport = { t, issue, cat, sev, loc, lm, desc, lat, lng, photo, water ->
                                                    vm.submitOrCheckDuplicateComplaint(t, issue, cat, sev, loc, lm, desc, lat, lng, photo, water)
                                                },
                                                onConfirmNewDuplicate = { vm.confirmSubmitAsNewFromDuplicate() },
                                                onSupportExisting = { vm.supportDuplicateInstead(it) },
                                                onDismissDuplicate = { vm.dismissDuplicateDialog() },
                                                onClearSubmittedId = { vm.clearLastSubmittedId() },
                                                onNavigateBackBypass = { vm.confirmDiscardUnsavedAndNavigate() },
                                                onDismissUnsavedNav = { vm.dismissUnsavedPrompt() },
                                                onShowMessage = { vm.showMessage(it) }
                                            )

                                            AppSection.TRACK, AppSection.GALLERY -> TrackAndGalleryScreen(
                                                complaints = state.complaints,
                                                currentUserRole = userRole,
                                                initialTab = if (state.currentSection == AppSection.GALLERY) 1 else 0,
                                                onSupportComplaint = { vm.supportDuplicateInstead(it) },
                                                onAdvanceStatus = { id, st, w, r, p -> vm.advanceComplaintStatus(id, st, w, r, p) },
                                                onShowMessage = { vm.showMessage(it) }
                                            )

                                            AppSection.SCANNER, AppSection.ASSISTANT -> AiScannerAndAssistantScreen(
                                                initialTab = if (state.currentSection == AppSection.ASSISTANT) 1 else 0,
                                                language = lang,
                                                scanResult = scanResult,
                                                isScanning = isScanning,
                                                scanFeedback = state.scanFeedback,
                                                chatMessages = chatMessages,
                                                isChatLoading = isChatLoading,
                                                onRunScan = { desc, img -> vm.runAiScanner(desc, img) },
                                                onCorrectScan = { d, p, c, conf -> vm.correctLastScan(d, p, c, conf) },
                                                onSendChat = { q, oneLine, img -> vm.sendSwachhMitraMessage(q, oneLine, img) },
                                                onRetryChat = { oneLine -> vm.retryLastSwachhMitra(oneLine) },
                                                onShowMessage = { vm.showMessage(it) }
                                            )

                                            AppSection.MAP, AppSection.HOTSPOTS, AppSection.RECYCLING_CENTRES -> MapAndHotspotsScreen(
                                                initialTab = when (state.currentSection) {
                                                    AppSection.HOTSPOTS -> 1
                                                    AppSection.RECYCLING_CENTRES -> 3
                                                    else -> 0
                                                },
                                                complaints = state.complaints,
                                                bins = state.bins,
                                                vehicles = state.vehicles,
                                                localityStats = state.localityStats,
                                                suggestedRoutes = state.suggestedRoutes
                                            )

                                            AppSection.BINS, AppSection.COLLECTION -> SmartBinsAndFleetScreen(
                                                initialTab = if (state.currentSection == AppSection.COLLECTION) 1 else 0,
                                                bins = state.bins,
                                                binHistory = state.binHistory,
                                                vehicles = state.vehicles,
                                                suggestedRoutes = state.suggestedRoutes,
                                                onMarkBinCollected = { vm.markBinCollected(it) },
                                                onSimulateBins = { vm.simulateBinReadings() },
                                                onSimulateVehicles = { vm.simulateVehicleMovement() },
                                                onReportBinIssue = { bin, note -> vm.reportBinIssue(bin, note) }
                                            )

                                            AppSection.ANALYTICS, AppSection.CITY, AppSection.SUSTAINABILITY_REPORT -> AnalyticsAndCityScreen(
                                                initialTab = when (state.currentSection) {
                                                    AppSection.CITY -> 1
                                                    AppSection.SUSTAINABILITY_REPORT -> 2
                                                    else -> 0
                                                },
                                                stats = state.dashboardStats,
                                                complaints = state.complaints,
                                                localityStats = state.localityStats,
                                                bins = state.bins,
                                                binHistory = state.binHistory,
                                                totalGreenPoints = state.allUsers.sumOf { it.greenPoints },
                                                onExportCsv = { vm.exportCsvAndShare(context) },
                                                onExportPdf = { print -> vm.generateAndShareSustainabilityPdf(context, print) }
                                            )

                                            AppSection.WEATHER -> WeatherAqiScreen(
                                                weather = weather,
                                                onSelectLocality = { vm.selectLocality(it) },
                                                onRefresh = { vm.refreshWeather() }
                                            )

                                            AppSection.COMMUNITY, AppSection.LEARN, AppSection.WEALTH_CALCULATOR, AppSection.PLASTIC_CALCULATOR -> CommunityAndLearnScreen(
                                                initialTab = when (state.currentSection) {
                                                    AppSection.LEARN -> 1
                                                    AppSection.WEALTH_CALCULATOR -> 2
                                                    AppSection.PLASTIC_CALCULATOR -> 3
                                                    else -> 0
                                                },
                                                currentUser = state.currentUser,
                                                allUsers = state.allUsers,
                                                campaigns = state.campaigns,
                                                completedChallengesCsv = state.prefs.completedChallengesCsv,
                                                quizBestScore = state.prefs.quizBestScore,
                                                plasticLogs = state.plasticLogs,
                                                onToggleCampaign = { vm.toggleCampaignJoin(it) },
                                                onToggleChallenge = { vm.toggleChallengeDone(it) },
                                                onSaveQuizScore = { vm.saveQuizScore(it) },
                                                onSavePlasticLog = { d, g, m, a -> vm.savePlasticFootprint(d, g, m, a) }
                                            )

                                            AppSection.COMMAND_CENTRE, AppSection.ADMIN -> AdminAndCommandScreen(
                                                initialTab = if (state.currentSection == AppSection.ADMIN) 1 else 0,
                                                stats = state.dashboardStats,
                                                weather = weather,
                                                complaints = state.complaints,
                                                bins = state.bins,
                                                vehicles = state.vehicles,
                                                localityStats = state.localityStats,
                                                allUsers = state.allUsers,
                                                currentUserRole = userRole,
                                                onAdvanceComplaint = { id, st, w, r, p -> vm.advanceComplaintStatus(id, st, w, r, p) },
                                                onUpdateUserRole = { u, r -> vm.updateAnyUserRole(u, r) },
                                                onBroadcast = { t, m -> vm.broadcastAnnouncement(t, m) },
                                                onExportCsv = { vm.exportCsvAndShare(context) },
                                                onExportPdf = { vm.generateAndShareSustainabilityPdf(context, printInstead = false) },
                                                onShowMessage = { vm.showMessage(it) }
                                            )

                                            AppSection.NOTIFICATIONS, AppSection.PROFILE, AppSection.SETTINGS -> ProfileNotificationsSettingsScreen(
                                                initialTab = when (state.currentSection) {
                                                    AppSection.PROFILE -> 1
                                                    AppSection.SETTINGS -> 2
                                                    else -> 0
                                                },
                                                currentUser = state.currentUser,
                                                userComplaints = state.complaints.filter { it.reporterUserId == state.currentUser?.id },
                                                notifications = state.notifications,
                                                scanFeedback = state.scanFeedback,
                                                darkTheme = state.prefs.darkTheme,
                                                language = lang,
                                                onToggleDarkTheme = { vm.setDarkTheme(it) },
                                                onSelectLanguage = { vm.setLanguage(it) },
                                                onUpdateProfile = { n, l, uri -> vm.updateProfile(n, l, uri, context) },
                                                onSwitchRole = { vm.switchActiveRoleDemo(it) },
                                                onExportJson = { vm.exportUserJsonAndShare(context) },
                                                onLogout = { vm.logout() },
                                                onMarkNotificationRead = { vm.markNotificationRead(it) },
                                                onMarkAllRead = { vm.markAllNotificationsRead() },
                                                onRestoreDemo = { vm.restoreDemoDataset() },
                                                onRemoveDemo = { vm.removeDemoDataset() },
                                                onWipeAllData = { vm.deleteAllData() }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (showAllModulesSheet) {
                            AllSectionsSheet(
                                lang = lang,
                                currentSection = state.currentSection,
                                onSelect = {
                                    showAllModulesSheet = false
                                    vm.navigateTo(it)
                                },
                                onDismiss = { showAllModulesSheet = false }
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SmartWasteTopBar(
    section: AppSection,
    lang: AppLanguage,
    canGoBack: Boolean,
    unreadCount: Int,
    darkTheme: Boolean,
    onBack: () -> Unit,
    onToggleDark: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenAllModules: () -> Unit
) {
    TopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        navigationIcon = {
            if (canGoBack) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("top_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            }
        },
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(section.accentColor)
                )
                Column {
                    Text(
                        text = AppStrings.sectionTitle(section, lang),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Navi Mumbai Smart Waste",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        actions = {
            IconButton(onClick = onToggleDark) {
                Icon(
                    imageVector = if (darkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                    contentDescription = "Toggle theme"
                )
            }
            IconButton(onClick = onOpenNotifications, modifier = Modifier.testTag("top_notifications_button")) {
                BadgedBox(
                    badge = {
                        if (unreadCount > 0) {
                            Badge { Text("$unreadCount") }
                        }
                    }
                ) {
                    Icon(Icons.Default.Notifications, contentDescription = "Notifications")
                }
            }
            IconButton(onClick = onOpenAllModules, modifier = Modifier.testTag("top_all_modules_button")) {
                Icon(Icons.Default.Apps, contentDescription = AppStrings.label("all_sections", lang))
            }
        }
    )
}

@Composable
private fun SmartWasteBottomBar(
    currentSection: AppSection,
    lang: AppLanguage,
    onNavigate: (AppSection) -> Unit,
    onOpenAllModules: () -> Unit
) {
    Surface(
        tonalElevation = 6.dp,
        shadowElevation = 8.dp,
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomNavItem(
                label = AppStrings.sectionTitle(AppSection.HOME, lang),
                icon = Icons.Default.Home,
                selected = currentSection == AppSection.HOME,
                accent = AppSection.HOME.accentColor,
                onClick = { onNavigate(AppSection.HOME) },
                modifier = Modifier.weight(1f)
            )
            BottomNavItem(
                label = AppStrings.sectionTitle(AppSection.MAP, lang),
                icon = Icons.Default.Map,
                selected = currentSection == AppSection.MAP || currentSection == AppSection.HOTSPOTS,
                accent = AppSection.MAP.accentColor,
                onClick = { onNavigate(AppSection.MAP) },
                modifier = Modifier.weight(1f)
            )
            // Raised center report button
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.Center
            ) {
                FloatingActionButton(
                    onClick = { onNavigate(AppSection.REPORT) },
                    containerColor = AccentReportOrange,
                    contentColor = Color.White,
                    shape = CircleShape,
                    modifier = Modifier
                        .offset(y = (-10).dp)
                        .size(54.dp)
                        .testTag("bottom_center_report_button")
                ) {
                    Icon(Icons.Default.Add, contentDescription = AppStrings.sectionTitle(AppSection.REPORT, lang))
                }
            }
            BottomNavItem(
                label = AppStrings.sectionTitle(AppSection.SCANNER, lang),
                icon = Icons.Default.CameraAlt,
                selected = currentSection == AppSection.SCANNER || currentSection == AppSection.ASSISTANT,
                accent = AppSection.SCANNER.accentColor,
                onClick = { onNavigate(AppSection.SCANNER) },
                modifier = Modifier.weight(1f)
            )
            BottomNavItem(
                label = AppStrings.label("all_sections", lang),
                icon = Icons.Default.Apps,
                selected = false,
                accent = MaterialTheme.colorScheme.primary,
                onClick = onOpenAllModules,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun BottomNavItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SmartWasteSideRail(
    currentSection: AppSection,
    lang: AppLanguage,
    onNavigate: (AppSection) -> Unit,
    onOpenAllModules: () -> Unit
) {
    NavigationRail(
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxHeight()
    ) {
        val primaryItems = listOf(
            AppSection.HOME to Icons.Default.Home,
            AppSection.REPORT to Icons.Default.ReportProblem,
            AppSection.TRACK to Icons.Default.TrackChanges,
            AppSection.SCANNER to Icons.Default.CameraAlt,
            AppSection.MAP to Icons.Default.Map,
            AppSection.BINS to Icons.Default.DeleteOutline,
            AppSection.ANALYTICS to Icons.Default.Analytics,
            AppSection.WEATHER to Icons.Default.WbSunny,
            AppSection.COMMAND_CENTRE to Icons.Default.AdminPanelSettings
        )
        primaryItems.forEach { (sec, icon) ->
            NavigationRailItem(
                selected = currentSection == sec,
                onClick = { onNavigate(sec) },
                icon = { Icon(icon, contentDescription = AppStrings.sectionTitle(sec, lang)) },
                label = { Text(AppStrings.sectionTitle(sec, lang), maxLines = 1, overflow = TextOverflow.Ellipsis) }
            )
        }
        Spacer(Modifier.weight(1f))
        NavigationRailItem(
            selected = false,
            onClick = onOpenAllModules,
            icon = { Icon(Icons.Default.Apps, contentDescription = "All Modules") },
            label = { Text("More") }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun AllSectionsSheet(
    lang: AppLanguage,
    currentSection: AppSection,
    onSelect: (AppSection) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        LazyColumn(
            modifier = Modifier.fillMaxWidth().navigationBarsPadding(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "${AppStrings.label("all_sections", lang)} (33 Integrated Features)",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
            NavGroup.entries.forEach { group ->
                val sections = AppSection.entries.filter { it.group == group }
                item(key = group.name) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = group.name,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            sections.forEach { sec ->
                                val selected = sec == currentSection
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (selected) sec.accentColor else sec.accentColor.copy(alpha = 0.12f),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable { onSelect(sec) }
                                        .testTag("menu_section_${sec.name.lowercase()}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = iconForSection(sec),
                                            contentDescription = null,
                                            tint = if (selected) Color.White else sec.accentColor,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = AppStrings.sectionTitle(sec, lang),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                    }
                }
            }
        }
    }
}

private fun iconForSection(section: AppSection): ImageVector = when (section) {
    AppSection.HOME -> Icons.Default.Home
    AppSection.REPORT -> Icons.Default.ReportProblem
    AppSection.TRACK -> Icons.Default.TrackChanges
    AppSection.SCANNER -> Icons.Default.CameraAlt
    AppSection.ASSISTANT -> Icons.Default.Assistant
    AppSection.MAP -> Icons.Default.Map
    AppSection.HOTSPOTS -> Icons.Default.Warning
    AppSection.BINS -> Icons.Default.DeleteOutline
    AppSection.COLLECTION -> Icons.Default.DirectionsCar
    AppSection.ANALYTICS -> Icons.Default.Analytics
    AppSection.CITY -> Icons.Default.LocationCity
    AppSection.WEATHER -> Icons.Default.WbSunny
    AppSection.COMMUNITY -> Icons.Default.Groups
    AppSection.LEARN -> Icons.Default.School
    AppSection.WEALTH_CALCULATOR -> Icons.Default.Calculate
    AppSection.PLASTIC_CALCULATOR -> Icons.Default.Eco
    AppSection.GALLERY -> Icons.Default.Compare
    AppSection.RECYCLING_CENTRES -> Icons.Default.Recycling
    AppSection.SUSTAINABILITY_REPORT -> Icons.Default.PictureAsPdf
    AppSection.COMMAND_CENTRE -> Icons.Default.AdminPanelSettings
    AppSection.ADMIN -> Icons.Default.AdminPanelSettings
    AppSection.NOTIFICATIONS -> Icons.Default.Notifications
    AppSection.PROFILE -> Icons.Default.Person
    AppSection.SETTINGS -> Icons.Default.Settings
}
