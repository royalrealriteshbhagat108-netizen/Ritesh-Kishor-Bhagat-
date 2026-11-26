package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.speech.RecognizerIntent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.data.ai.GarbageDetectionResult
import com.example.data.export.ExportUtils
import com.example.data.export.ImageUtils
import com.example.data.geo.NaviMumbaiGeo
import com.example.data.model.AppLanguage
import com.example.data.model.ComplaintSeverity
import com.example.data.model.NaviMumbaiLocalities
import com.example.data.model.QuickIssueType
import com.example.data.model.TransparencyTag
import com.example.data.model.WasteCatalog
import com.example.ui.components.PrototypeNoticeBanner
import com.example.ui.components.SectionHeaderBanner
import com.example.ui.components.SmartWasteCard
import com.example.ui.components.TransparencyBadge
import com.example.ui.theme.AccentReportOrange
import com.example.ui.theme.SeverityCritical
import com.example.ui.viewmodel.DuplicatePromptState
import com.google.android.gms.location.LocationServices
import java.io.File

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ReportWasteScreen(
    selectedLocality: String,
    language: AppLanguage,
    duplicatePrompt: DuplicatePromptState?,
    lastSubmittedId: String?,
    detectionResult: GarbageDetectionResult?,
    pendingUnsavedTargetExists: Boolean,
    onDirtyChange: (Boolean) -> Unit,
    onDetectGarbage: (String, Boolean) -> Unit,
    onSubmitReport: (
        title: String,
        issueType: String,
        category: String,
        severity: ComplaintSeverity,
        locality: String,
        landmark: String,
        description: String,
        lat: Double,
        lng: Double,
        compressedPhotoPath: String?,
        isWaterPollution: Boolean
    ) -> Unit,
    onConfirmNewDuplicate: () -> Unit,
    onSupportExisting: (String) -> Unit,
    onDismissDuplicate: () -> Unit,
    onClearSubmittedId: () -> Unit,
    onNavigateBackBypass: () -> Unit,
    onDismissUnsavedNav: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val initialLoc = NaviMumbaiLocalities.byName(selectedLocality)

    var title by remember { mutableStateOf("") }
    var selectedIssue by remember { mutableStateOf(QuickIssueType.OVERFLOWING_BIN) }
    var selectedCategory by remember { mutableStateOf(QuickIssueType.OVERFLOWING_BIN.defaultCategory) }
    var selectedSeverity by remember { mutableStateOf(ComplaintSeverity.MEDIUM) }
    var locality by remember { mutableStateOf(initialLoc.name) }
    var landmark by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var latitude by remember { mutableDoubleStateOf(initialLoc.latitude) }
    var longitude by remember { mutableDoubleStateOf(initialLoc.longitude) }
    var gpsStatusNote by remember { mutableStateOf("Reference locality coordinates (${initialLoc.name})") }
    var compressedPhotoPath by remember { mutableStateOf<String?>(null) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }
    var pendingCameraFile by remember { mutableStateOf<File?>(null) }
    var isWaterMode by remember { mutableStateOf(false) }
    var showUnsavedBackDialog by remember { mutableStateOf(false) }
    var catMenuOpen by remember { mutableStateOf(false) }
    var locMenuOpen by remember { mutableStateOf(false) }

    val isDirty = title.isNotBlank() || landmark.isNotBlank() || description.isNotBlank() || compressedPhotoPath != null
    LaunchedEffect(isDirty) { onDirtyChange(isDirty) }
    DisposableEffect(Unit) { onDispose { onDirtyChange(false) } }

    BackHandler(enabled = isDirty) {
        showUnsavedBackDialog = true
    }

    // Photo Picker (Play-policy zero-permission)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val saved = ImageUtils.compressAndSaveUri(context, uri, "complaint")
            if (saved != null) {
                compressedPhotoPath = saved
                onShowMessage("Photo compressed and attached locally")
            }
        }
    }

    // Camera capture
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            pendingCameraUri?.let { uri ->
                val saved = ImageUtils.compressAndSaveUri(context, uri, "camera_complaint")
                if (saved != null) {
                    compressedPhotoPath = saved
                    onShowMessage("Camera photo compressed and attached")
                }
            }
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val (uri, file) = ImageUtils.createCameraOutputUri(context, "waste_cam")
            pendingCameraUri = uri
            pendingCameraFile = file
            cameraLauncher.launch(uri)
        } else {
            onShowMessage("Camera permission denied. Use Gallery Photo Picker instead.")
        }
    }

    @SuppressLint("MissingPermission")
    fun fetchDeviceGps() {
        val client = LocationServices.getFusedLocationProviderClient(context)
        client.lastLocation.addOnSuccessListener { loc ->
            if (loc != null) {
                val inside = NaviMumbaiGeo.isPointInNaviMumbai(loc.latitude, loc.longitude)
                if (inside) {
                    latitude = loc.latitude
                    longitude = loc.longitude
                    val nearest = NaviMumbaiGeo.nearestLocality(loc.latitude, loc.longitude)
                    locality = nearest.name
                    gpsStatusNote = "GPS Verified inside Navi Mumbai (${nearest.name})"
                } else {
                    gpsStatusNote = "GPS (${String.format("%.4f", loc.latitude)}, ${String.format("%.4f", loc.longitude)}) is OUTSIDE Navi Mumbai boundary — rejected!"
                    onShowMessage("Outside Navi Mumbai service boundary! Please pick a locality within Navi Mumbai.")
                }
            } else {
                gpsStatusNote = "GPS fix unavailable; using ${locality} coordinates."
                onShowMessage("No active GPS fix on device. Using selected locality coordinates.")
            }
        }.addOnFailureListener {
            onShowMessage("Unable to query GPS: ${it.localizedMessage}")
        }
    }

    val locationPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        if (perms[Manifest.permission.ACCESS_FINE_LOCATION] == true || perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true) {
            fetchDeviceGps()
        } else {
            onShowMessage("Location permission denied. Select locality manually.")
        }
    }

    // Voice-based complaint registration (7.3)
    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { res ->
        if (res.resultCode == Activity.RESULT_OK) {
            val spoken = res.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                description = if (description.isBlank()) spoken else "$description $spoken"
                if (title.isBlank()) title = spoken.take(48)
                onShowMessage("Voice draft captured — review and confirm before submitting.")
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeaderBanner(
                title = "Report Garbage & Water Issues",
                subtitle = "GPS boundary check • 180m/80m duplicate guard • 5/hr rate limit • Compressed photos",
                accentColor = AccentReportOrange,
                tag = TransparencyTag.LOCAL
            )
        }

        // Water Pollution Mode Toggle (7.13)
        item {
            SmartWasteCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Default.WaterDrop, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                        Column {
                            Text("Water Pollution Reporting Mode", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("Lakes, coastal plastic, drain blockages & visible sewage", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Switch(
                        checked = isWaterMode,
                        onCheckedChange = { checked ->
                            isWaterMode = checked
                            if (checked) {
                                selectedIssue = QuickIssueType.LAKE_GARBAGE
                                selectedCategory = QuickIssueType.LAKE_GARBAGE.defaultCategory
                                selectedSeverity = ComplaintSeverity.CRITICAL
                            }
                        }
                    )
                }
                if (isWaterMode) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Notice: Reports document visible litter or blockage only. This app does not measure chemical water quality without laboratory or sensor testing.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        }

        // 9 Quick Issue Types
        item {
            SmartWasteCard {
                Text("Quick Issue Type (9 Types)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    QuickIssueType.entries.forEach { issue ->
                        FilterChip(
                            selected = selectedIssue == issue,
                            onClick = {
                                selectedIssue = issue
                                selectedCategory = issue.defaultCategory
                                isWaterMode = issue.isWaterRelated
                            },
                            label = { Text(issue.label) }
                        )
                    }
                }
            }
        }

        // Photo, Voice & AI Garbage Detection
        item {
            SmartWasteCard {
                Text("Photo Evidence & Voice Draft", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                                val (uri, file) = ImageUtils.createCameraOutputUri(context, "waste_cam")
                                pendingCameraUri = uri
                                pendingCameraFile = file
                                cameraLauncher.launch(uri)
                            } else {
                                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                            }
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.size(4.dp))
                        Text("Camera")
                    }
                    OutlinedButton(
                        onClick = {
                            photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.size(4.dp))
                        Text("Gallery")
                    }
                    OutlinedButton(
                        onClick = {
                            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                putExtra(RecognizerIntent.EXTRA_LANGUAGE, language.speechLocale)
                                putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak complaint details (${language.displayName})")
                            }
                            runCatching { speechLauncher.launch(intent) }
                                .onFailure { onShowMessage("Speech recognition service unavailable on this device.") }
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Mic, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.size(4.dp))
                        Text("Voice")
                    }
                }

                if (compressedPhotoPath != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    AsyncImage(
                        model = File(compressedPhotoPath!!),
                        contentDescription = "Attached compressed waste photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = { onDetectGarbage(description.ifBlank { selectedIssue.label }, compressedPhotoPath != null) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(6.dp))
                    Text("AI Garbage Detection Assist (DEMO AI)")
                }

                if (detectionResult != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Detected: ${detectionResult.suggestedCategory}", fontWeight = FontWeight.Bold)
                                TransparencyBadge(TransparencyTag.DEMO_AI)
                            }
                            Text(detectionResult.detectedIssues.joinToString(" • "), style = MaterialTheme.typography.bodySmall)
                            Text(detectionResult.notice, style = MaterialTheme.typography.labelSmall)
                            TextButton(onClick = {
                                selectedCategory = detectionResult.suggestedCategory
                                selectedSeverity = ComplaintSeverity.fromName(detectionResult.suggestedSeverity)
                            }) {
                                Text("Apply Suggested Category & Severity")
                            }
                        }
                    }
                }
            }
        }

        // Form Fields + GPS
        item {
            SmartWasteCard {
                Text("Location & Details", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))

                ExposedDropdownMenuBox(expanded = locMenuOpen, onExpandedChange = { locMenuOpen = !locMenuOpen }) {
                    OutlinedTextField(
                        value = locality,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Locality (Navi Mumbai Only)") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = locMenuOpen) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = locMenuOpen, onDismissRequest = { locMenuOpen = false }) {
                        NaviMumbaiLocalities.all.forEach { loc ->
                            DropdownMenuItem(
                                text = { Text(loc.name) },
                                onClick = {
                                    locality = loc.name
                                    latitude = loc.latitude
                                    longitude = loc.longitude
                                    gpsStatusNote = "Manual locality coordinates (${loc.name})"
                                    locMenuOpen = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = gpsStatusNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (NaviMumbaiGeo.isPointInNaviMumbai(latitude, longitude)) MaterialTheme.colorScheme.primary else SeverityCritical,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedButton(onClick = {
                        val fineGranted = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                        if (fineGranted) fetchDeviceGps()
                        else locationPermLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
                    }) {
                        Icon(Icons.Default.GpsFixed, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.size(4.dp))
                        Text("Check GPS")
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                ExposedDropdownMenuBox(expanded = catMenuOpen, onExpandedChange = { catMenuOpen = !catMenuOpen }) {
                    OutlinedTextField(
                        value = selectedCategory,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Waste Category (14 Categories)") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = catMenuOpen) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = catMenuOpen, onDismissRequest = { catMenuOpen = false }) {
                        WasteCatalog.categoryNames.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat) },
                                onClick = {
                                    selectedCategory = cat
                                    catMenuOpen = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text("Severity", style = MaterialTheme.typography.labelLarge)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ComplaintSeverity.entries.forEach { sev ->
                        FilterChip(
                            selected = selectedSeverity == sev,
                            onClick = { selectedSeverity = sev },
                            label = { Text(sev.label) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Short Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("report_title_input")
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = landmark,
                    onValueChange = { landmark = it },
                    label = { Text("Landmark / Sector / Street") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("report_landmark_input")
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description (or use Voice button above)") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth().testTag("report_description_input")
                )

                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = {
                        onSubmitReport(
                            title,
                            selectedIssue.label,
                            selectedCategory,
                            selectedSeverity,
                            locality,
                            landmark,
                            description,
                            latitude,
                            longitude,
                            compressedPhotoPath,
                            isWaterMode
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentReportOrange),
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("submit_report_button")
                ) {
                    Text("Submit Complaint", fontWeight = FontWeight.Bold)
                }
            }
        }

        item {
            PrototypeNoticeBanner("Duplicate check runs within 180m (same category) and 80m (any category). Maximum 5 submissions per hour per user.")
        }
    }

    // Duplicate Detection Dialog
    if (duplicatePrompt != null) {
        val firstMatch = duplicatePrompt.matches.first()
        AlertDialog(
            onDismissRequest = onDismissDuplicate,
            title = { Text("Nearby Existing Report Found") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("We found ${duplicatePrompt.matches.size} open complaint(s) nearby (within 180m same category / 80m any category):")
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("${firstMatch.id} • ${firstMatch.title}", fontWeight = FontWeight.Bold)
                            Text("${firstMatch.locality} • ${firstMatch.category} • Supporters: ${firstMatch.supportCount}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    Text("Supporting an existing complaint boosts priority faster without creating duplicate tickets.")
                }
            },
            confirmButton = {
                Button(onClick = { onSupportExisting(firstMatch.id) }) {
                    Text("Support Existing (+10 pts)")
                }
            },
            dismissButton = {
                TextButton(onClick = onConfirmNewDuplicate) {
                    Text("Submit as New")
                }
            }
        )
    }

    // Submission Confirmation Dialog with Copy & Share ID
    if (lastSubmittedId != null) {
        AlertDialog(
            onDismissRequest = onClearSubmittedId,
            title = { Text("Complaint Registered") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Your unique complaint ID is:")
                    Text(lastSubmittedId, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text("Saved locally on this device. No private phone numbers are shared publicly.")
                }
            },
            confirmButton = {
                Button(onClick = {
                    clipboard.setText(AnnotatedString(lastSubmittedId))
                    onShowMessage("Copied $lastSubmittedId")
                }) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.size(4.dp))
                    Text("Copy ID")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = {
                    ExportUtils.shareText(
                        context,
                        "Navi Mumbai Smart Waste Complaint ID: $lastSubmittedId (Reported in $locality). Track locally in the app.",
                        "Share Complaint ID"
                    )
                }) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.size(4.dp))
                    Text("Share")
                }
            }
        )
    }

    // Unsaved Form Protection Dialog
    if (showUnsavedBackDialog || pendingUnsavedTargetExists) {
        AlertDialog(
            onDismissRequest = {
                showUnsavedBackDialog = false
                onDismissUnsavedNav()
            },
            title = { Text("Discard Unsaved Report?") },
            text = { Text("You have unsaved complaint details or photos in this form. Leave anyway?") },
            confirmButton = {
                Button(
                    onClick = {
                        showUnsavedBackDialog = false
                        onNavigateBackBypass()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SeverityCritical)
                ) {
                    Text("Discard & Leave")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showUnsavedBackDialog = false
                    onDismissUnsavedNav()
                }) {
                    Text("Keep Editing")
                }
            }
        )
    }
}
