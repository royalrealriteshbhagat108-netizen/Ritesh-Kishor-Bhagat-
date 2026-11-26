package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Compare
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.export.ExportUtils
import com.example.data.export.ImageUtils
import com.example.data.local.ComplaintEntity
import com.example.data.model.ComplaintStatus
import com.example.data.model.TransparencyTag
import com.example.data.model.UserRole
import com.example.ui.components.BeforeAfterSlider
import com.example.ui.components.ComplaintPhotoBox
import com.example.ui.components.ComplaintTimeline
import com.example.ui.components.SectionHeaderBanner
import com.example.ui.components.SeverityChip
import com.example.ui.components.SmartWasteCard
import com.example.ui.components.StatusChip
import com.example.ui.components.TransparencyBadge
import com.example.ui.components.formatTimestamp
import com.example.ui.theme.AccentHomeEmerald
import com.example.ui.theme.AccentReportOrange
import com.example.ui.theme.SeverityCritical

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TrackAndGalleryScreen(
    complaints: List<ComplaintEntity>,
    currentUserRole: UserRole,
    initialTab: Int = 0,
    onSupportComplaint: (String) -> Unit,
    onAdvanceStatus: (String, ComplaintStatus, String?, String?, String?) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var activeTab by remember(initialTab) { mutableIntStateOf(initialTab) }
    var statusFilter by remember { mutableStateOf("ALL") }
    var searchQuery by remember { mutableStateOf("") }
    var selectedForDetail by remember { mutableStateOf<ComplaintEntity?>(null) }
    var resolvingComplaint by remember { mutableStateOf<ComplaintEntity?>(null) }
    var pickedAfterPhotoPath by remember { mutableStateOf<String?>(null) }

    val afterPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            pickedAfterPhotoPath = ImageUtils.compressAndSaveUri(context, uri, "after_clean")
            onShowMessage("After-cleaning photo compressed & attached")
        }
    }

    val filtered = complaints.filter { c ->
        val matchesStatus = statusFilter == "ALL" || c.status == statusFilter
        val q = searchQuery.trim().lowercase()
        val matchesQuery = q.isBlank() || c.id.lowercase().contains(q) || c.locality.lowercase().contains(q) || c.title.lowercase().contains(q)
        matchesStatus && matchesQuery
    }

    val resolvedWithPhotos = complaints.filter {
        it.status == ComplaintStatus.RESOLVED.name &&
            (it.useDemoAfterDrawable || !it.afterPhotoUri.isNullOrBlank())
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = activeTab) {
            Tab(
                selected = activeTab == 0,
                onClick = { activeTab = 0 },
                text = { Text("Track Complaints (${complaints.size})") }
            )
            Tab(
                selected = activeTab == 1,
                onClick = { activeTab = 1 },
                text = { Text("Before & After (${resolvedWithPhotos.size})") }
            )
        }

        if (activeTab == 0) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    SectionHeaderBanner(
                        title = "Complaint Tracking & Verification",
                        subtitle = "6-stage lifecycle • Privacy-safe sharing (no personal phones exposed)",
                        accentColor = AccentReportOrange,
                        tag = TransparencyTag.LOCAL
                    )
                }

                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        label = { Text("Search by Complaint ID, Locality, or Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(selected = statusFilter == "ALL", onClick = { statusFilter = "ALL" }, label = { Text("All") })
                        ComplaintStatus.entries.forEach { st ->
                            FilterChip(
                                selected = statusFilter == st.name,
                                onClick = { statusFilter = st.name },
                                label = { Text(st.label) }
                            )
                        }
                    }
                }

                items(filtered, key = { it.id }) { item ->
                    SmartWasteCard(modifier = Modifier.clickable { selectedForDetail = item }) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(item.id, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                if (item.isWaterPollution) {
                                    Icon(Icons.Default.WaterDrop, contentDescription = "Water body", tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(16.dp))
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                SeverityChip(item.severity)
                                StatusChip(item.status)
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(item.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("${item.locality} • ${item.landmark} • ${item.category}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(8.dp))
                        ComplaintTimeline(item.status)

                        if (!item.rejectionReason.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Rejection Reason: ${item.rejectionReason}", style = MaterialTheme.typography.bodySmall, color = SeverityCritical)
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(onClick = { onSupportComplaint(item.id) }) {
                                Icon(Icons.Default.ThumbUp, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.size(4.dp))
                                Text("Support (${item.supportCount})")
                            }
                            OutlinedButton(onClick = {
                                val summary = "Navi Mumbai Smart Waste Ticket ${item.id}: ${item.title} in ${item.locality} [${ComplaintStatus.fromName(item.status).label}]. (Privacy-safe civic summary)"
                                ExportUtils.shareText(context, summary, "Share via WhatsApp / Telegram / X")
                            }) {
                                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.size(4.dp))
                                Text("Share")
                            }
                            OutlinedButton(onClick = {
                                val link = "https://navimumbaismartwaste.local/ticket/${item.id}"
                                clipboard.setText(AnnotatedString(link))
                                onShowMessage("Copied privacy-safe ticket link")
                            }) {
                                Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.size(4.dp))
                                Text("Copy Link")
                            }
                            if (currentUserRole.canResolve && item.status != ComplaintStatus.RESOLVED.name && item.status != ComplaintStatus.REJECTED.name) {
                                Button(onClick = {
                                    pickedAfterPhotoPath = null
                                    resolvingComplaint = item
                                }) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.size(4.dp))
                                    Text("Resolve w/ Photo")
                                }
                            }
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    SectionHeaderBanner(
                        title = "Before & After Cleanliness Gallery",
                        subtitle = "Drag the comparison slider horizontally to inspect verified cleanups",
                        accentColor = AccentHomeEmerald,
                        tag = TransparencyTag.LOCAL
                    )
                }
                items(resolvedWithPhotos, key = { it.id }) { item ->
                    SmartWasteCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${item.id} • ${item.locality}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                Text(item.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }
                            if (item.isDemo) TransparencyBadge(TransparencyTag.LOCAL)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Cleaned: ${formatTimestamp(item.resolvedAtMillis ?: item.updatedAtMillis)} • ${item.landmark}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        BeforeAfterSlider(
                            beforePhotoPath = item.beforePhotoUri,
                            afterPhotoPath = item.afterPhotoUri,
                            useDemoBefore = item.useDemoBeforeDrawable,
                            useDemoAfter = item.useDemoAfterDrawable
                        )
                    }
                }
            }
        }
    }

    // Detail Dialog
    if (selectedForDetail != null) {
        val c = selectedForDetail!!
        AlertDialog(
            onDismissRequest = { selectedForDetail = null },
            title = { Text("${c.id} • ${c.title}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Locality: ${c.locality} (${c.landmark})")
                    Text("Category: ${c.category} • Severity: ${c.severity}")
                    Text("Reported by: ${c.reporterAlias} (Private phone hidden)")
                    Text("Assigned Worker: ${c.assignedWorkerName ?: "Pending assignment"}")
                    Text("Description: ${c.description}")
                    if (!c.beforePhotoUri.isNullOrBlank() || c.useDemoBeforeDrawable) {
                        Surface(modifier = Modifier.fillMaxWidth().height(130.dp).clip(RoundedCornerShape(12.dp))) {
                            ComplaintPhotoBox(c.beforePhotoUri, R.drawable.img_cleanup_before, "BEFORE")
                        }
                    }
                    if (!c.afterPhotoUri.isNullOrBlank() || c.useDemoAfterDrawable) {
                        Surface(modifier = Modifier.fillMaxWidth().height(130.dp).clip(RoundedCornerShape(12.dp))) {
                            ComplaintPhotoBox(c.afterPhotoUri, R.drawable.img_cleanup_after, "AFTER")
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedForDetail = null }) { Text("Close") }
            }
        )
    }

    // Mandatory After-Cleaning Photo Resolution Dialog (6.3)
    if (resolvingComplaint != null) {
        val target = resolvingComplaint!!
        AlertDialog(
            onDismissRequest = { resolvingComplaint = null },
            title = { Text("Resolve ${target.id}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Authorized role policy: Uploading an after-cleaning photograph is mandatory before marking this complaint Resolved.")
                    OutlinedButton(
                        onClick = {
                            afterPhotoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.PhotoCamera, contentDescription = null)
                        Spacer(Modifier.size(6.dp))
                        Text(if (pickedAfterPhotoPath != null) "After Photo Selected ✓" else "Pick After-Cleaning Photo")
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = !pickedAfterPhotoPath.isNullOrBlank(),
                    onClick = {
                        onAdvanceStatus(target.id, ComplaintStatus.RESOLVED, null, null, pickedAfterPhotoPath)
                        resolvingComplaint = null
                    }
                ) {
                    Text("Confirm Resolved")
                }
            },
            dismissButton = {
                TextButton(onClick = { resolvingComplaint = null }) { Text("Cancel") }
            }
        )
    }
}
