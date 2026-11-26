package com.example.ui.screens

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
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.Route
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.geo.NaviMumbaiGeo
import com.example.data.local.BinHistoryEntity
import com.example.data.local.SmartBinEntity
import com.example.data.local.VehicleEntity
import com.example.data.model.TransparencyTag
import com.example.ui.components.PrototypeNoticeBanner
import com.example.ui.components.QrMatrixImage
import com.example.ui.components.SectionHeaderBanner
import com.example.ui.components.SmartWasteCard
import com.example.ui.components.TransparencyBadge
import com.example.ui.components.formatTimestamp
import com.example.ui.theme.AccentBinsTurquoise
import com.example.ui.theme.SeverityCritical
import com.example.ui.theme.SeverityLow
import com.example.ui.theme.SeverityMedium

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SmartBinsAndFleetScreen(
    initialTab: Int,
    bins: List<SmartBinEntity>,
    binHistory: List<BinHistoryEntity>,
    vehicles: List<VehicleEntity>,
    suggestedRoutes: List<NaviMumbaiGeo.SuggestedVehicleRoute>,
    onMarkBinCollected: (SmartBinEntity) -> Unit,
    onSimulateBins: () -> Unit,
    onSimulateVehicles: () -> Unit,
    onReportBinIssue: (SmartBinEntity, String) -> Unit
) {
    var activeTab by remember(initialTab) { mutableIntStateOf(initialTab) }
    var qrInspectBin by remember { mutableStateOf<SmartBinEntity?>(null) }
    var qrLookupText by remember { mutableStateOf("") }
    var showQrScannerDialog by remember { mutableStateOf(false) }
    var reportIssueBin by remember { mutableStateOf<SmartBinEntity?>(null) }
    var issueNote by remember { mutableStateOf("Overflowing bin / Sensor damaged") }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = activeTab) {
            Tab(selected = activeTab == 0, onClick = { activeTab = 0 }, text = { Text("Smart Bins (${bins.size})") })
            Tab(selected = activeTab == 1, onClick = { activeTab = 1 }, text = { Text("Collection Fleet (${vehicles.size})") })
        }

        if (activeTab == 0) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    SectionHeaderBanner(
                        title = "Smart Dustbins & QR Monitoring",
                        subtitle = "Simulated ultrasonic fill telemetry • QR bin tags • Mark Collected workflow",
                        accentColor = AccentBinsTurquoise,
                        tag = TransparencyTag.SIMULATED
                    )
                }

                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = onSimulateBins, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.size(4.dp))
                            Text("Simulate Sensor Tick")
                        }
                        Button(
                            onClick = { showQrScannerDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = AccentBinsTurquoise),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.QrCodeScanner, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.size(4.dp))
                            Text("Scan / Lookup QR")
                        }
                    }
                }

                items(bins, key = { it.binId }) { bin ->
                    val statusLabel = when {
                        bin.fillPercent >= 85 -> "Full / Overflow Alert"
                        bin.fillPercent >= 45 -> "Half Full"
                        else -> "Empty / Normal"
                    }
                    val fillColor = when {
                        bin.fillPercent >= 85 -> SeverityCritical
                        bin.fillPercent >= 50 -> SeverityMedium
                        else -> SeverityLow
                    }
                    SmartWasteCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${bin.binId} • ${bin.locality}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("${bin.locationLabel} • Type: ${bin.wasteType}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            TransparencyBadge(TransparencyTag.SIMULATED)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("$statusLabel (${bin.fillPercent}%)", color = fillColor, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                            Text("Last lifted: ${formatTimestamp(bin.lastCollectedMillis)}", style = MaterialTheme.typography.labelSmall)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { (bin.fillPercent / 100f).coerceIn(0f, 1f) },
                            color = fillColor,
                            modifier = Modifier.fillMaxWidth().height(8.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Button(
                                onClick = { onMarkBinCollected(bin) },
                                colors = ButtonDefaults.buttonColors(containerColor = AccentBinsTurquoise)
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.size(4.dp))
                                Text("Mark Collected")
                            }
                            OutlinedButton(onClick = { qrInspectBin = bin }) {
                                Icon(Icons.Default.QrCode2, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.size(4.dp))
                                Text("View QR")
                            }
                            OutlinedButton(onClick = { reportIssueBin = bin }) {
                                Icon(Icons.Default.ReportProblem, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.size(4.dp))
                                Text("Report Issue")
                            }
                        }
                    }
                }

                // Proposed Hardware Architecture Card (6.8)
                item {
                    SmartWasteCard {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Memory, contentDescription = null, tint = AccentBinsTurquoise)
                            Text("Proposed IoT Hardware Architecture", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            TransparencyBadge(TransparencyTag.REQUIRES_HARDWARE)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            "• Ultrasonic Sensor (HC-SR04 / JSN-SR04T waterproof) measures lid-to-waste distance.\n" +
                                "• Microcontroller (ESP32) samples fill %, battery voltage, and tilt.\n" +
                                "• GPS Module (NEO-6M) tags fixed bin coordinates.\n" +
                                "• Communication (LoRaWAN / NB-IoT / GSM SIM800L) pushes telemetry to cloud gateway.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                item {
                    SmartWasteCard {
                        Text("Recent Bin Collection History (${binHistory.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        binHistory.take(6).forEach { h ->
                            Text(
                                text = "• ${h.binId} (${h.locality}): ${h.fillBeforeCollect}% → 6% by ${h.collectedBy} (${formatTimestamp(h.collectedAtMillis)})",
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    SectionHeaderBanner(
                        title = "Collection Fleet & Route Optimization",
                        subtitle = "Simulated GPS vehicle movement & priority-based suggested routes (no live dispatch claimed)",
                        accentColor = AccentBinsTurquoise,
                        tag = TransparencyTag.SIMULATED
                    )
                }

                item {
                    Button(
                        onClick = onSimulateVehicles,
                        colors = ButtonDefaults.buttonColors(containerColor = AccentBinsTurquoise),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.LocalShipping, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.size(6.dp))
                        Text("Simulate Vehicle GPS Step")
                    }
                }

                items(suggestedRoutes, key = { it.vehicle.vehicleId }) { route ->
                    val v = route.vehicle
                    SmartWasteCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${v.vehicleId} • ${v.vehicleType}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("Driver: ${v.driverName} • Assigned: ${v.assignedLocality}", style = MaterialTheme.typography.bodySmall)
                            }
                            TransparencyBadge(TransparencyTag.SIMULATED)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Status: ${v.status} • Progress: ${v.completedStops} done / ${v.pendingStops} pending • GPS: ${String.format("%.4f, %.4f", v.latitude, v.longitude)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Route, contentDescription = null, tint = AccentBinsTurquoise, modifier = Modifier.size(18.dp))
                            Text(
                                text = "Suggested Optimized Route (~${String.format("%.2f", route.totalDistanceKm)} km)",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        if (route.stops.isEmpty()) {
                            Text("No urgent bins or pending complaints remaining.", style = MaterialTheme.typography.bodySmall)
                        } else {
                            route.stops.forEachIndexed { idx, stop ->
                                Text(
                                    text = "${idx + 1}. ${stop.title} [${stop.locality}] • +${stop.distanceFromPrevMeters}m",
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(top = 3.dp)
                                )
                            }
                        }
                    }
                }

                item {
                    PrototypeNoticeBanner("Routes are heuristic priority+distance suggestions based on overflowing bins and critical/pending reports. Real dispatch requires live municipal fleet hardware.")
                }
            }
        }
    }

    // QR Code Display Dialog (7.7)
    if (qrInspectBin != null) {
        val b = qrInspectBin!!
        AlertDialog(
            onDismissRequest = { qrInspectBin = null },
            title = { Text("QR Smart Bin: ${b.binId}") },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    QrMatrixImage(b.qrPayload, modifier = Modifier.size(180.dp))
                    Text("${b.locality} • ${b.locationLabel}", fontWeight = FontWeight.Bold)
                    Text("Stream: ${b.wasteType} • Fill: ${b.fillPercent}% (SIMULATED)")
                    Text("Last Collected: ${formatTimestamp(b.lastCollectedMillis)}", style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = {
                Button(onClick = {
                    reportIssueBin = b
                    qrInspectBin = null
                }) { Text("Report Problem") }
            },
            dismissButton = {
                TextButton(onClick = { qrInspectBin = null }) { Text("Close") }
            }
        )
    }

    // QR Scan / Lookup Simulator Dialog
    if (showQrScannerDialog) {
        AlertDialog(
            onDismissRequest = { showQrScannerDialog = false },
            title = { Text("QR Smart Dustbin Scanner") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Enter a Bin ID (e.g. BIN-VSH-01) or tap a quick bin tag to simulate scanning:")
                    OutlinedTextField(
                        value = qrLookupText,
                        onValueChange = { qrLookupText = it },
                        label = { Text("Bin ID") },
                        singleLine = true
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        bins.take(4).forEach { b ->
                            OutlinedButton(onClick = {
                                showQrScannerDialog = false
                                qrInspectBin = b
                            }) { Text(b.binId) }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val found = bins.find { it.binId.equals(qrLookupText.trim(), true) }
                    if (found != null) {
                        showQrScannerDialog = false
                        qrInspectBin = found
                    }
                }) { Text("Inspect Bin") }
            },
            dismissButton = {
                TextButton(onClick = { showQrScannerDialog = false }) { Text("Cancel") }
            }
        )
    }

    // Report Bin Problem Dialog
    if (reportIssueBin != null) {
        val b = reportIssueBin!!
        AlertDialog(
            onDismissRequest = { reportIssueBin = null },
            title = { Text("Report Problem: ${b.binId}") },
            text = {
                OutlinedTextField(
                    value = issueNote,
                    onValueChange = { issueNote = it },
                    label = { Text("Issue (overflowing / missing / damaged)") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    onReportBinIssue(b, issueNote)
                    reportIssueBin = null
                }) { Text("Submit Bin Issue") }
            },
            dismissButton = {
                TextButton(onClick = { reportIssueBin = null }) { Text("Cancel") }
            }
        )
    }
}
