package com.example.ui.screens

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.ai.WasteScanResult
import com.example.data.export.ImageUtils
import com.example.data.local.ScanFeedbackEntity
import com.example.data.model.AppLanguage
import com.example.data.model.SuggestedBin
import com.example.data.model.TransparencyTag
import com.example.data.model.WasteCatalog
import com.example.ui.components.PrototypeNoticeBanner
import com.example.ui.components.SectionHeaderBanner
import com.example.ui.components.SmartWasteCard
import com.example.ui.components.TransparencyBadge
import com.example.ui.theme.AccentScannerPurple
import com.example.ui.theme.SeverityMedium
import com.example.ui.viewmodel.ChatMessage
import java.io.File

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AiScannerAndAssistantScreen(
    initialTab: Int,
    language: AppLanguage,
    scanResult: WasteScanResult?,
    isScanning: Boolean,
    scanFeedback: List<ScanFeedbackEntity>,
    chatMessages: List<ChatMessage>,
    isChatLoading: Boolean,
    onRunScan: (String, Boolean) -> Unit,
    onCorrectScan: (String, String, String, Int) -> Unit,
    onSendChat: (String, Boolean, Boolean) -> Unit,
    onRetryChat: (Boolean) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    var activeTab by remember(initialTab) { mutableIntStateOf(initialTab) }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = activeTab) {
            Tab(selected = activeTab == 0, onClick = { activeTab = 0 }, text = { Text("AI Waste Scanner") })
            Tab(selected = activeTab == 1, onClick = { activeTab = 1 }, text = { Text("Swachh Mitra") })
        }

        if (activeTab == 0) {
            // 6.4 AI Waste Scanner
            var itemDesc by remember { mutableStateOf("") }
            var attachedPhotoPath by remember { mutableStateOf<String?>(null) }
            var showCameraXPreview by remember { mutableStateOf(false) }
            var correctionCategory by remember { mutableStateOf("Plastic") }
            var correctionOpen by remember { mutableStateOf(false) }

            val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
                if (uri != null) {
                    attachedPhotoPath = ImageUtils.compressAndSaveUri(context, uri, "scanner")
                }
            }

            if (showCameraXPreview) {
                androidx.compose.ui.window.Dialog(
                    onDismissRequest = { showCameraXPreview = false },
                    properties = androidx.compose.ui.window.DialogProperties(
                        usePlatformDefaultWidth = false,
                        decorFitsSystemWindows = false
                    )
                ) {
                    CameraXPreviewScreen(
                        onImageCaptured = { savedPath ->
                            attachedPhotoPath = savedPath
                            showCameraXPreview = false
                            onShowMessage("Waste photo captured via CameraX")
                            onRunScan(itemDesc, true)
                        },
                        onClose = { showCameraXPreview = false },
                        onError = { msg -> onShowMessage(msg) }
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    SectionHeaderBanner(
                        title = "AI Waste Scanner (14 Categories)",
                        subtitle = "CameraX live capture + DEMO AI mode • Confidence tiers & manual feedback",
                        accentColor = AccentScannerPurple,
                        tag = TransparencyTag.DEMO_AI
                    )
                }

                item {
                    PrototypeNoticeBanner("DEMO AI MODE: Firebase AI Logic is not enabled on this build, so scanning uses transparent local heuristic matching rather than live Gemini Vision.")
                }

                item {
                    SmartWasteCard {
                        Text("Capture or Upload Waste Photo", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            Button(
                                onClick = { showCameraXPreview = true },
                                colors = ButtonDefaults.buttonColors(containerColor = AccentScannerPurple),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("open_camerax_button")
                            ) {
                                Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.size(4.dp))
                                Text("CameraX Scan")
                            }
                            OutlinedButton(
                                onClick = {
                                    picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.size(4.dp))
                                Text(if (attachedPhotoPath != null) "Photo Attached ✓" else "Gallery")
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        AssistChip(
                            onClick = { itemDesc = "Used PET plastic water bottle and snack wrapper" },
                            label = { Text("Fill Sample Description") }
                        )

                        if (attachedPhotoPath != null) {
                            Spacer(modifier = Modifier.height(10.dp))
                            AsyncImage(
                                model = File(attachedPhotoPath!!),
                                contentDescription = "Waste item photo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxWidth().height(170.dp).clip(RoundedCornerShape(14.dp))
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = itemDesc,
                            onValueChange = { itemDesc = it },
                            label = { Text("Describe waste item (e.g. vegetable peels, battery, glass jar)") },
                            modifier = Modifier.fillMaxWidth().testTag("scanner_input")
                        )

                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = { onRunScan(itemDesc, attachedPhotoPath != null) },
                            enabled = !isScanning && (itemDesc.isNotBlank() || attachedPhotoPath != null),
                            colors = ButtonDefaults.buttonColors(containerColor = AccentScannerPurple),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("run_scan_button")
                        ) {
                            if (isScanning) {
                                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(18.dp))
                            } else {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null)
                                Spacer(Modifier.size(6.dp))
                                Text("Classify Waste (DEMO AI)")
                            }
                        }
                    }
                }

                if (scanResult != null) {
                    item {
                        SmartWasteCard(
                            borderColor = if (scanResult.isLowConfidenceWarning) SeverityMedium else AccentScannerPurple.copy(alpha = 0.5f)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(scanResult.wasteName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                TransparencyBadge(TransparencyTag.DEMO_AI)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Category: ${scanResult.category} • ${scanResult.material}", fontWeight = FontWeight.SemiBold, color = AccentScannerPurple)
                            Text("Confidence: ${scanResult.confidencePercent}% — ${scanResult.confidenceTier}", style = MaterialTheme.typography.bodySmall)
                            Text("Suggested Bin: ${scanResult.suggestedBinLabel}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)

                            if (scanResult.isLowConfidenceWarning) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Surface(color = SeverityMedium.copy(alpha = 0.16f), shape = RoundedCornerShape(10.dp)) {
                                    Row(modifier = Modifier.padding(8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Icon(Icons.Default.Warning, contentDescription = null, tint = SeverityMedium, modifier = Modifier.size(18.dp))
                                        Text("Low Confidence (<60%): Please verify or manually select the correct category below.", style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Explanation: ${scanResult.explanation}", style = MaterialTheme.typography.bodySmall)
                            Text("Disposal: ${scanResult.disposalMethod}", style = MaterialTheme.typography.bodySmall)
                            Text("Recycling: ${scanResult.recyclingPossibility}", style = MaterialTheme.typography.bodySmall)
                            Text("Impact: ${scanResult.environmentalImpact}", style = MaterialTheme.typography.bodySmall)

                            Spacer(modifier = Modifier.height(10.dp))
                            Text("Manual Correction & Feedback", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                            ExposedDropdownMenuBox(expanded = correctionOpen, onExpandedChange = { correctionOpen = !correctionOpen }) {
                                OutlinedTextField(
                                    value = correctionCategory,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Correct Category") },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = correctionOpen) },
                                    modifier = Modifier.menuAnchor().fillMaxWidth()
                                )
                                ExposedDropdownMenu(expanded = correctionOpen, onDismissRequest = { correctionOpen = false }) {
                                    WasteCatalog.categoryNames.forEach { cat ->
                                        DropdownMenuItem(
                                            text = { Text(cat) },
                                            onClick = {
                                                correctionCategory = cat
                                                correctionOpen = false
                                            }
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedButton(
                                onClick = {
                                    onCorrectScan(itemDesc, scanResult.category, correctionCategory, scanResult.confidencePercent)
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Save Correction to Feedback History")
                            }
                        }
                    }
                }

                item {
                    SmartWasteCard {
                        Text("Recent Scanner Feedback History (${scanFeedback.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        if (scanFeedback.isEmpty()) {
                            Text("No scans logged yet.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        } else {
                            scanFeedback.take(5).forEach { fb ->
                                Text(
                                    text = "• ${fb.itemDescription}: ${fb.predictedCategory} → ${fb.correctedCategory} (${fb.confidencePercent}% • ${fb.modeLabel})",
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // 6.5 Swachh Mitra AI Assistant
            var question by remember { mutableStateOf("") }
            var oneLineOnly by remember { mutableStateOf(false) }
            var attachPhoto by remember { mutableStateOf(false) }

            val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
                if (uri != null) {
                    attachPhoto = true
                    onShowMessage("Photo attached for Swachh Mitra context")
                }
            }

            val voiceLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { res ->
                if (res.resultCode == Activity.RESULT_OK) {
                    val spoken = res.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
                    if (!spoken.isNullOrBlank()) {
                        question = spoken
                    }
                }
            }

            Column(modifier = Modifier.fillMaxSize()) {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        SectionHeaderBanner(
                            title = "Swachh Mitra AI Assistant",
                            subtitle = "Supports English, Hindi, Marathi & Hinglish • Understands Ola/Suka Kachara, Raddi, Ghanta Gadi",
                            accentColor = AccentScannerPurple,
                            tag = TransparencyTag.DEMO_AI
                        )
                    }

                    // 4-Bin Educational Guide
                    item {
                        SmartWasteCard {
                            Text("4-Bin Segregation Standard", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(6.dp))
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                SuggestedBin.entries.forEach { bin ->
                                    Surface(
                                        color = bin.color.copy(alpha = 0.14f),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                                            Text(bin.label, color = bin.color, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                            Text(bin.subtitle, style = MaterialTheme.typography.labelSmall)
                                        }
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Explain in one line", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                                Switch(checked = oneLineOnly, onCheckedChange = { oneLineOnly = it })
                            }
                            Text(
                                text = "Notice: Placeholder Demo AI responses (Firebase AI Logic not enabled). Never fabricates official NMMC helpline numbers or truck timings.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Suggested Questions
                    item {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(
                                "Where does Ola Kachara go?",
                                "How to dispose Raddi & Suka Kachara?",
                                "Explain the 4-bin rule",
                                "Where to throw old battery & e-waste?",
                                "What if Kacharakundi is overflowing?"
                            ).forEach { prompt ->
                                AssistChip(
                                    onClick = { onSendChat(prompt, oneLineOnly, false) },
                                    label = { Text(prompt) }
                                )
                            }
                        }
                    }

                    items(chatMessages, key = { it.id }) { msg ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = if (msg.isUser) Arrangement.End else Arrangement.Start
                        ) {
                            Surface(
                                color = if (msg.isUser) AccentScannerPurple else MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier.widthIn(max = 310.dp)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    if (!msg.isUser && msg.isDemoAi) {
                                        Text("DEMO AI • ${language.displayName}", style = MaterialTheme.typography.labelSmall, color = AccentScannerPurple, fontWeight = FontWeight.Bold)
                                    }
                                    Text(
                                        text = msg.text,
                                        color = if (msg.isUser) Color.White else MaterialTheme.colorScheme.onSurface,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }
                    }

                    if (isChatLoading) {
                        item {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp))
                                Text("Swachh Mitra thinking...", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }

                // Input bar
                Surface(tonalElevation = 4.dp, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        IconButton(onClick = {
                            photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        }) {
                            Icon(Icons.Default.AttachFile, contentDescription = "Attach photo", tint = if (attachPhoto) AccentScannerPurple else MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = {
                            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                putExtra(RecognizerIntent.EXTRA_LANGUAGE, language.speechLocale)
                            }
                            runCatching { voiceLauncher.launch(intent) }
                                .onFailure { onShowMessage("Voice input unavailable on this device.") }
                        }) {
                            Icon(Icons.Default.Mic, contentDescription = "Voice input")
                        }
                        OutlinedTextField(
                            value = question,
                            onValueChange = { question = it },
                            placeholder = { Text("Ask Swachh Mitra...") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { onRetryChat(oneLineOnly) }) {
                            Icon(Icons.Default.Refresh, contentDescription = "Retry last")
                        }
                        IconButton(onClick = {
                            onSendChat(question, oneLineOnly, attachPhoto)
                            question = ""
                            attachPhoto = false
                        }) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = AccentScannerPurple)
                        }
                    }
                }
            }
        }
    }
}
