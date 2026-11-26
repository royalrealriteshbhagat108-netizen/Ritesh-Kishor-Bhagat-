package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Restore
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
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.ComplaintEntity
import com.example.data.local.NotificationEntity
import com.example.data.local.ScanFeedbackEntity
import com.example.data.local.UserEntity
import com.example.data.model.AppLanguage
import com.example.data.model.NaviMumbaiLocalities
import com.example.data.model.TransparencyTag
import com.example.data.model.UserRole
import com.example.ui.components.SectionHeaderBanner
import com.example.ui.components.SmartWasteCard
import com.example.ui.components.TransparencyBadge
import com.example.ui.components.formatTimestamp
import com.example.ui.theme.AccentAdminSlate
import com.example.ui.theme.AccentHomeEmerald
import com.example.ui.theme.SeverityCritical
import java.io.File

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProfileNotificationsSettingsScreen(
    initialTab: Int,
    currentUser: UserEntity?,
    userComplaints: List<ComplaintEntity>,
    notifications: List<NotificationEntity>,
    scanFeedback: List<ScanFeedbackEntity>,
    darkTheme: Boolean,
    language: AppLanguage,
    onToggleDarkTheme: (Boolean) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onUpdateProfile: (name: String, locality: String, avatarUri: Uri?) -> Unit,
    onSwitchRole: (UserRole) -> Unit,
    onExportJson: () -> Unit,
    onLogout: () -> Unit,
    onMarkNotificationRead: (String) -> Unit,
    onMarkAllRead: () -> Unit,
    onRestoreDemo: () -> Unit,
    onRemoveDemo: () -> Unit,
    onWipeAllData: () -> Unit
) {
    var activeTab by remember(initialTab) { mutableIntStateOf(initialTab) }
    var showWipeConfirm by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = activeTab) {
            Tab(selected = activeTab == 0, onClick = { activeTab = 0 }, text = { Text("Notifications (${notifications.count { !it.isRead }})") })
            Tab(selected = activeTab == 1, onClick = { activeTab = 1 }, text = { Text("Profile") })
            Tab(selected = activeTab == 2, onClick = { activeTab = 2 }, text = { Text("Settings") })
        }

        when (activeTab) {
            0 -> {
                // 6.18 Notifications Centre
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        SectionHeaderBanner(
                            title = "Notifications Centre",
                            subtitle = "Status updates, bin overflows & administrative announcements",
                            accentColor = AccentHomeEmerald,
                            tag = TransparencyTag.LOCAL
                        )
                    }
                    item {
                        OutlinedButton(onClick = onMarkAllRead, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Default.DoneAll, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.size(6.dp))
                            Text("Mark All Read")
                        }
                    }
                    items(notifications, key = { it.id }) { n ->
                        SmartWasteCard(
                            containerColor = if (n.isRead) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                            modifier = Modifier.clickable { onMarkNotificationRead(n.id) }
                        ) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(n.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                if (!n.isRead) {
                                    Box(modifier = Modifier.size(9.dp).clip(CircleShape).background(AccentHomeEmerald))
                                }
                            }
                            Text(n.message, style = MaterialTheme.typography.bodySmall)
                            Text("${n.type} • ${formatTimestamp(n.createdAtMillis)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            1 -> {
                // 6.15 User Profile
                var nameInput by remember(currentUser?.id) { mutableStateOf(currentUser?.name ?: "") }
                var homeLoc by remember(currentUser?.id) { mutableStateOf(currentUser?.homeLocality ?: "Vashi") }
                var locOpen by remember { mutableStateOf(false) }
                var pickedAvatarUri by remember { mutableStateOf<Uri?>(null) }

                val avatarPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
                    if (uri != null) {
                        pickedAvatarUri = uri
                        onUpdateProfile(nameInput, homeLoc, uri)
                    }
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        SectionHeaderBanner(
                            title = "User Profile & Green Ledger",
                            subtitle = "Centre-square cropped avatar • Local profile storage • JSON export",
                            accentColor = AccentHomeEmerald,
                            tag = TransparencyTag.LOCAL
                        )
                    }

                    item {
                        SmartWasteCard {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(72.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primaryContainer)
                                        .clickable { avatarPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    val path = currentUser?.avatarPath
                                    if (!path.isNullOrBlank() && File(path).exists()) {
                                        AsyncImage(model = File(path), contentDescription = "Avatar", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                                    } else {
                                        Icon(Icons.Default.Person, contentDescription = "Profile photo", modifier = Modifier.size(36.dp))
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(currentUser?.name ?: "Guest", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text("Role: ${currentUser?.role ?: "CITIZEN"} • ${currentUser?.greenPoints ?: 0} Green Points", style = MaterialTheme.typography.bodySmall)
                                    Text("Mobile: ******${currentUser?.mobile?.takeLast(4) ?: "0000"} (masked)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedButton(
                                onClick = { avatarPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.size(6.dp))
                                Text("Change Avatar (Centre-Square Cropped & Compressed)")
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedTextField(nameInput, { nameInput = it }, label = { Text("Display Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            Spacer(modifier = Modifier.height(8.dp))
                            ExposedDropdownMenuBox(expanded = locOpen, onExpandedChange = { locOpen = !locOpen }) {
                                OutlinedTextField(
                                    value = homeLoc,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Home Locality") },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = locOpen) },
                                    modifier = Modifier.menuAnchor().fillMaxWidth()
                                )
                                ExposedDropdownMenu(expanded = locOpen, onDismissRequest = { locOpen = false }) {
                                    NaviMumbaiLocalities.all.forEach { loc ->
                                        DropdownMenuItem(text = { Text(loc.name) }, onClick = { homeLoc = loc.name; locOpen = false })
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Button(onClick = { onUpdateProfile(nameInput, homeLoc, pickedAvatarUri) }, modifier = Modifier.fillMaxWidth()) {
                                Text("Save Profile Changes")
                            }
                        }
                    }

                    item {
                        SmartWasteCard {
                            Text("Quick Role Switch (Demo Testing)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(6.dp))
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                UserRole.entries.forEach { r ->
                                    FilterChip(
                                        selected = currentUser?.role == r.name,
                                        onClick = { onSwitchRole(r) },
                                        label = { Text(r.label) }
                                    )
                                }
                            }
                        }
                    }

                    item {
                        SmartWasteCard {
                            Text("Your Complaint History (${userComplaints.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            if (userComplaints.isEmpty()) {
                                Text("No complaints submitted by this account yet.", style = MaterialTheme.typography.bodySmall)
                            } else {
                                userComplaints.take(5).forEach { c ->
                                    Text("• ${c.id}: ${c.title} [${c.status}]", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(vertical = 2.dp))
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = onExportJson, modifier = Modifier.weight(1f)) {
                                    Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.size(4.dp))
                                    Text("Export JSON")
                                }
                                Button(
                                    onClick = onLogout,
                                    colors = ButtonDefaults.buttonColors(containerColor = SeverityCritical),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.size(4.dp))
                                    Text("Logout")
                                }
                            }
                        }
                    }
                }
            }

            else -> {
                // 6.16 Application Settings & Integration Transparency Checklist
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        SectionHeaderBanner(
                            title = "Application Settings & Transparency",
                            subtitle = "Theme • Language (EN/HI/MR/HG) • Demo dataset • Integration checklist",
                            accentColor = AccentAdminSlate,
                            tag = TransparencyTag.LOCAL
                        )
                    }

                    item {
                        SmartWasteCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Dark Mode (Charcoal & Navy)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("Remembered locally in DataStore", style = MaterialTheme.typography.bodySmall)
                                }
                                Switch(checked = darkTheme, onCheckedChange = onToggleDarkTheme)
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text("App Language", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                AppLanguage.entries.forEach { lang ->
                                    FilterChip(
                                        selected = language == lang,
                                        onClick = { onSelectLanguage(lang) },
                                        label = { Text(lang.displayName) }
                                    )
                                }
                            }
                        }
                    }

                    item {
                        SmartWasteCard {
                            Text("AI & Gemini Status Notice", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Gemini in Android apps built in AI Studio uses Firebase AI Logic (no client API key stored in app code). Because Firebase setup was declined, AI Waste Scanner, Garbage Detection, and Swachh Mitra currently run in DEMO AI mode returning clearly labeled placeholder/heuristic responses.",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Scanner Feedback Entries Saved: ${scanFeedback.size}", style = MaterialTheme.typography.labelSmall)
                        }
                    }

                    item {
                        SmartWasteCard {
                            Text("Local Database & Demo Data Controls", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = onRestoreDemo, modifier = Modifier.weight(1f)) {
                                    Icon(Icons.Default.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.size(4.dp))
                                    Text("Restore Demo")
                                }
                                OutlinedButton(onClick = onRemoveDemo, modifier = Modifier.weight(1f)) {
                                    Text("Remove Demo")
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = { showWipeConfirm = true },
                                colors = ButtonDefaults.buttonColors(containerColor = SeverityCritical),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.DeleteForever, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.size(6.dp))
                                Text("Delete All Local Data")
                            }
                        }
                    }

                    item {
                        SmartWasteCard {
                            Text("Integration & Transparency Checklist", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(8.dp))
                            val items = listOf(
                                TransparencyTag.LIVE to "Open-Meteo Weather & Air Quality APIs (model-based estimates)",
                                TransparencyTag.LOCAL to "Room SQLite & DataStore (complaints, auth, bins, history, profile)",
                                TransparencyTag.SIMULATED to "Smart Dustbin ultrasonic fill levels & collection vehicle GPS tracks",
                                TransparencyTag.DEMO_AI to "AI Waste Scanner, Garbage Detection & Swachh Mitra (Firebase not enabled)",
                                TransparencyTag.REQUIRES_HARDWARE to "Physical HC-SR04 / ESP32 / NEO-6M IoT bin & truck sensors",
                                TransparencyTag.REQUIRES_BACKEND to "Real multi-user cloud sync, push alerts & server OTP verification",
                                TransparencyTag.REQUIRES_OFFICIAL_INTEGRATION to "NMMC official ward boundaries, helplines & live dispatch"
                            )
                            items.forEach { (tag, desc) ->
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TransparencyBadge(tag)
                                    Text(desc, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showWipeConfirm) {
        AlertDialog(
            onDismissRequest = { showWipeConfirm = false },
            title = { Text("Delete All Local Data?") },
            text = { Text("This clears all complaints, bins, notifications, profile data, and settings from this device.") },
            confirmButton = {
                Button(
                    onClick = {
                        showWipeConfirm = false
                        onWipeAllData()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SeverityCritical)
                ) { Text("Delete Everything") }
            },
            dismissButton = { TextButton(onClick = { showWipeConfirm = false }) { Text("Cancel") } }
        )
    }
}
