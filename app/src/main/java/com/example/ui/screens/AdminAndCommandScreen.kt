package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.export.ImageUtils
import com.example.data.local.ComplaintEntity
import com.example.data.local.SmartBinEntity
import com.example.data.local.UserEntity
import com.example.data.local.VehicleEntity
import com.example.data.model.ComplaintStatus
import com.example.data.model.DashboardStats
import com.example.data.model.LocalityStats
import com.example.data.model.TransparencyTag
import com.example.data.model.UserRole
import com.example.data.model.WeatherAqiUiState
import com.example.ui.components.SectionHeaderBanner
import com.example.ui.components.SeverityChip
import com.example.ui.components.SmartWasteCard
import com.example.ui.components.StatusChip
import com.example.ui.components.TransparencyBadge
import com.example.ui.theme.AccentAdminSlate
import com.example.ui.theme.SeverityCritical
import com.example.ui.theme.SeverityLow

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminAndCommandScreen(
    initialTab: Int,
    stats: DashboardStats,
    weather: WeatherAqiUiState,
    complaints: List<ComplaintEntity>,
    bins: List<SmartBinEntity>,
    vehicles: List<VehicleEntity>,
    localityStats: List<LocalityStats>,
    allUsers: List<UserEntity>,
    currentUserRole: UserRole,
    onAdvanceComplaint: (String, ComplaintStatus, String?, String?, String?) -> Unit,
    onUpdateUserRole: (UserEntity, UserRole) -> Unit,
    onBroadcast: (String, String) -> Unit,
    onExportCsv: () -> Unit,
    onExportPdf: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    var activeTab by remember(initialTab) { mutableIntStateOf(initialTab) }
    var rejectTarget by remember { mutableStateOf<ComplaintEntity?>(null) }
    var rejectReason by remember { mutableStateOf("") }
    var resolveTarget by remember { mutableStateOf<ComplaintEntity?>(null) }
    var resolvePhotoPath by remember { mutableStateOf<String?>(null) }
    var broadcastTitle by remember { mutableStateOf("") }
    var broadcastMessage by remember { mutableStateOf("") }

    val afterPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            resolvePhotoPath = ImageUtils.compressAndSaveUri(context, uri, "admin_after")
            onShowMessage("After-cleaning photo attached")
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Permanent Mandatory Prototype Notice Banner (6.17)
        Surface(
            color = SeverityCritical,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.Warning, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                Text(
                    text = "STANDALONE DEMONSTRATION CONSOLE – NOT CONNECTED TO NMMC.",
                    color = Color.White,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        TabRow(selectedTabIndex = activeTab) {
            Tab(selected = activeTab == 0, onClick = { activeTab = 0 }, text = { Text("Command Centre") })
            Tab(selected = activeTab == 1, onClick = { activeTab = 1 }, text = { Text("Admin Console") })
        }

        if (activeTab == 0) {
            // 7.4 Smart City Command Centre
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    SectionHeaderBanner(
                        title = "Smart City Command Centre",
                        subtitle = "Unified city telemetry • KPIs • Hotspots • Fleet • Bins • Live Open-Meteo",
                        accentColor = AccentAdminSlate,
                        tag = TransparencyTag.SIMULATED
                    )
                }

                item {
                    SmartWasteCard {
                        Text("City-Wide Snapshot", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Complaints: ${stats.totalComplaints} total • ${stats.pendingComplaints} open • ${stats.resolvedComplaints} resolved (${stats.resolutionRatePercent}%)")
                        Text("Active High-Risk Hotspots: ${stats.activeHotspots} • Overflowing Bins (SIMULATED): ${stats.overflowingBins}/${bins.size}")
                        Text("Collection Fleet (SIMULATED): ${vehicles.size} vehicles • ${vehicles.sumOf { it.completedStops }} stops done / ${vehicles.sumOf { it.pendingStops }} pending")
                        Text("Environment (${weather.localityName}): ${weather.temperatureC.toInt()}°C • ${weather.weatherLabel} • CPCB Est. ${weather.cpcbEstimatedAqi}")
                    }
                }

                item {
                    SmartWasteCard {
                        Text("Locality Cleanliness Indicators (Top Concerns)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        localityStats.sortedBy { it.cleanlinessScore }.take(6).forEach { loc ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("${loc.locality.name} (${loc.riskLevel} risk)", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                                Text("Score ${loc.cleanlinessScore}/100 • Open ${loc.openComplaints}", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }

                item {
                    SmartWasteCard {
                        Text("Active Vehicles & Staff Assignments (DEMO)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        vehicles.forEach { v ->
                            Text("• ${v.vehicleId} (${v.driverName}) — ${v.assignedLocality}: ${v.currentTask}", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(vertical = 2.dp))
                        }
                    }
                }
            }
        } else {
            // 6.17 Admin Demonstration Console
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    SectionHeaderBanner(
                        title = "Admin Demonstration Console",
                        subtitle = "Verify, assign, start, resolve (with photo), reject (with reason) & manage roles",
                        accentColor = AccentAdminSlate,
                        tag = TransparencyTag.REQUIRES_OFFICIAL_INTEGRATION
                    )
                }

                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = onExportCsv, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.size(4.dp))
                            Text("CSV Export")
                        }
                        Button(
                            onClick = onExportPdf,
                            colors = ButtonDefaults.buttonColors(containerColor = AccentAdminSlate),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.size(4.dp))
                            Text("PDF Export")
                        }
                    }
                }

                item {
                    SmartWasteCard {
                        Text("Broadcast Announcement (Local)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(broadcastTitle, { broadcastTitle = it }, label = { Text("Announcement Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(broadcastMessage, { broadcastMessage = it }, label = { Text("Message") }, modifier = Modifier.fillMaxWidth())
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = {
                                onBroadcast(broadcastTitle, broadcastMessage)
                                broadcastTitle = ""
                                broadcastMessage = ""
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = AccentAdminSlate),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Campaign, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.size(6.dp))
                            Text("Send Broadcast")
                        }
                    }
                }

                item {
                    Text("Complaint Lifecycle Operations (${complaints.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }

                items(complaints, key = { it.id }) { item ->
                    SmartWasteCard {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${item.id} • ${item.locality}", fontWeight = FontWeight.Bold)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                SeverityChip(item.severity)
                                StatusChip(item.status)
                            }
                        }
                        Text(item.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        Text("Assigned: ${item.assignedWorkerName ?: "Unassigned"}", style = MaterialTheme.typography.bodySmall)
                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (currentUserRole.canVerify) {
                                OutlinedButton(onClick = {
                                    onAdvanceComplaint(item.id, ComplaintStatus.VERIFIED, null, null, null)
                                }) { Text("Verify") }
                                OutlinedButton(onClick = {
                                    onAdvanceComplaint(item.id, ComplaintStatus.ASSIGNED, "Suresh Kamble (Demo Worker)", null, null)
                                }) { Text("Assign Crew") }
                            }
                            if (currentUserRole.canResolve) {
                                OutlinedButton(onClick = {
                                    onAdvanceComplaint(item.id, ComplaintStatus.IN_PROGRESS, null, null, null)
                                }) { Text("Start Work") }
                                Button(onClick = {
                                    resolvePhotoPath = null
                                    resolveTarget = item
                                }) { Text("Resolve w/ Photo") }
                            }
                            if (currentUserRole.canVerify) {
                                OutlinedButton(onClick = {
                                    rejectReason = ""
                                    rejectTarget = item
                                }) { Text("Reject", color = SeverityCritical) }
                            }
                        }
                        if (!currentUserRole.canVerify && !currentUserRole.canResolve) {
                            Text("Current role (${currentUserRole.label}) has read-only audit view. Switch to Worker/Supervisor/Admin in Profile or Auth to test transitions.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }

                item {
                    SmartWasteCard {
                        Text("Staff, Citizen & Role Management (${allUsers.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        allUsers.forEach { u ->
                            Column(modifier = Modifier.padding(vertical = 6.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("${u.name} (${u.homeLocality})", fontWeight = FontWeight.SemiBold)
                                    Text(u.role, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                }
                                if (currentUserRole.isAdmin) {
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        UserRole.entries.forEach { r ->
                                            TextButton(onClick = { onUpdateUserRole(u, r) }) {
                                                Text(r.name, style = MaterialTheme.typography.labelSmall)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Reject with mandatory reason dialog
    if (rejectTarget != null) {
        val target = rejectTarget!!
        AlertDialog(
            onDismissRequest = { rejectTarget = null },
            title = { Text("Reject ${target.id}") },
            text = {
                OutlinedTextField(
                    value = rejectReason,
                    onValueChange = { rejectReason = it },
                    label = { Text("Mandatory Rejection Reason") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    enabled = rejectReason.isNotBlank(),
                    onClick = {
                        onAdvanceComplaint(target.id, ComplaintStatus.REJECTED, null, rejectReason.trim(), null)
                        rejectTarget = null
                    }
                ) { Text("Confirm Reject") }
            },
            dismissButton = { TextButton(onClick = { rejectTarget = null }) { Text("Cancel") } }
        )
    }

    // Resolve with mandatory after-cleaning photo dialog
    if (resolveTarget != null) {
        val target = resolveTarget!!
        AlertDialog(
            onDismissRequest = { resolveTarget = null },
            title = { Text("Resolve ${target.id}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Upload an after-cleaning photograph to mark this ticket Resolved.")
                    OutlinedButton(
                        onClick = { afterPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (resolvePhotoPath != null) "After Photo Selected ✓" else "Choose After Photo")
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = !resolvePhotoPath.isNullOrBlank(),
                    onClick = {
                        onAdvanceComplaint(target.id, ComplaintStatus.RESOLVED, null, null, resolvePhotoPath)
                        resolveTarget = null
                    }
                ) { Text("Mark Resolved") }
            },
            dismissButton = { TextButton(onClick = { resolveTarget = null }) { Text("Cancel") } }
        )
    }
}
