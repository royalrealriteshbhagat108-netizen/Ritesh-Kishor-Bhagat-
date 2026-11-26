package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Recycling
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.geo.NaviMumbaiGeo
import com.example.data.local.ComplaintEntity
import com.example.data.local.SmartBinEntity
import com.example.data.local.VehicleEntity
import com.example.data.model.ComplaintSeverity
import com.example.data.model.LocalityStats
import com.example.data.model.NaviMumbaiLocalities
import com.example.data.model.RecyclingCentersCatalog
import com.example.data.model.TransparencyTag
import com.example.ui.components.PrototypeNoticeBanner
import com.example.ui.components.SectionHeaderBanner
import com.example.ui.components.SeverityChip
import com.example.ui.components.SmartWasteCard
import com.example.ui.components.StatusChip
import com.example.ui.components.TransparencyBadge
import com.example.ui.theme.AccentBinsTurquoise
import com.example.ui.theme.AccentHotspotRed
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.SeverityCritical
import com.example.ui.theme.SeverityLow
import com.example.ui.theme.SeverityMedium

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MapAndHotspotsScreen(
    initialTab: Int,
    complaints: List<ComplaintEntity>,
    bins: List<SmartBinEntity>,
    vehicles: List<VehicleEntity>,
    localityStats: List<LocalityStats>,
    suggestedRoutes: List<NaviMumbaiGeo.SuggestedVehicleRoute>
) {
    val context = LocalContext.current
    var activeTab by remember(initialTab) { mutableIntStateOf(initialTab) }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = activeTab) {
            Tab(selected = activeTab == 0, onClick = { activeTab = 0 }, text = { Text("City Map") })
            Tab(selected = activeTab == 1, onClick = { activeTab = 1 }, text = { Text("Hotspots") })
            Tab(selected = activeTab == 2, onClick = { activeTab = 2 }, text = { Text("Cleanliness") })
            Tab(selected = activeTab == 3, onClick = { activeTab = 3 }, text = { Text("Recycling") })
        }

        when (activeTab) {
            0 -> {
                var searchArea by remember { mutableStateOf("") }
                var showBins by remember { mutableStateOf(true) }
                var showVehicles by remember { mutableStateOf(true) }
                var showRoutes by remember { mutableStateOf(true) }
                var clusterMode by remember { mutableStateOf(false) }
                var listView by remember { mutableStateOf(false) }
                var zoomScale by remember { mutableFloatStateOf(1f) }
                var panOffset by remember { mutableStateOf(Offset.Zero) }

                val filteredComplaints = complaints.filter {
                    searchArea.isBlank() || it.locality.contains(searchArea, true) || it.title.contains(searchArea, true)
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        SectionHeaderBanner(
                            title = "Interactive Navi Mumbai Map",
                            subtitle = "Service boundary • Severity markers • Clustered view • Smart bins & suggested routes",
                            accentColor = AccentHotspotRed,
                            tag = TransparencyTag.SIMULATED
                        )
                    }

                    item {
                        OutlinedTextField(
                            value = searchArea,
                            onValueChange = { searchArea = it },
                            label = { Text("Filter / Search Locality (e.g. Vashi, Nerul, Kharghar)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            FilterChip(selected = showBins, onClick = { showBins = !showBins }, label = { Text("Smart Bins") })
                            FilterChip(selected = showVehicles, onClick = { showVehicles = !showVehicles }, label = { Text("Vehicles") })
                            FilterChip(selected = showRoutes, onClick = { showRoutes = !showRoutes }, label = { Text("Routes") })
                            FilterChip(selected = clusterMode, onClick = { clusterMode = !clusterMode }, label = { Text("Cluster") })
                            FilterChip(selected = listView, onClick = { listView = !listView }, label = { Text(if (listView) "Map View" else "List View") })
                        }
                    }

                    if (!listView) {
                        item {
                            SmartWasteCard {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Pinch/Drag Navi Mumbai GIS Canvas", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("Zoom ${String.format("%.1fx", zoomScale)}", style = MaterialTheme.typography.labelSmall)
                                }
                                Spacer(modifier = Modifier.height(8.dp))

                                val minLat = 18.945
                                val maxLat = 19.205
                                val minLng = 72.972
                                val maxLng = 73.125

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(310.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(Color(0xFF0E1B2A))
                                        .pointerInput(Unit) {
                                            detectTransformGestures { _, pan, zoom, _ ->
                                                zoomScale = (zoomScale * zoom).coerceIn(1f, 2.8f)
                                                panOffset += pan
                                            }
                                        }
                                ) {
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        fun project(lat: Double, lng: Double): Offset {
                                            val nx = ((lng - minLng) / (maxLng - minLng)).toFloat()
                                            val ny = (1.0 - (lat - minLat) / (maxLat - minLat)).toFloat()
                                            val cx = size.width / 2f
                                            val cy = size.height / 2f
                                            val sx = (nx * size.width - cx) * zoomScale + cx + panOffset.x
                                            val sy = (ny * size.height - cy) * zoomScale + cy + panOffset.y
                                            return Offset(sx, sy)
                                        }

                                        // Approximate service boundary polygon
                                        val boundaryPath = Path()
                                        NaviMumbaiGeo.serviceBoundary.forEachIndexed { idx, pt ->
                                            val p = project(pt.latitude, pt.longitude)
                                            if (idx == 0) boundaryPath.moveTo(p.x, p.y) else boundaryPath.lineTo(p.x, p.y)
                                        }
                                        boundaryPath.close()
                                        drawPath(boundaryPath, color = EmeraldPrimary.copy(alpha = 0.14f))
                                        drawPath(
                                            boundaryPath,
                                            color = EmeraldPrimary.copy(alpha = 0.8f),
                                            style = Stroke(width = 2.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f)))
                                        )

                                        // 14 Locality anchor nodes
                                        NaviMumbaiLocalities.all.forEach { loc ->
                                            val p = project(loc.latitude, loc.longitude)
                                            drawCircle(color = Color.White.copy(alpha = 0.28f), radius = 5.dp.toPx(), center = p)
                                        }

                                        // Suggested Route Polylines
                                        if (showRoutes) {
                                            suggestedRoutes.forEach { route ->
                                                if (route.stops.isNotEmpty()) {
                                                    val rPath = Path()
                                                    val start = project(route.vehicle.latitude, route.vehicle.longitude)
                                                    rPath.moveTo(start.x, start.y)
                                                    route.stops.forEach { stop ->
                                                        val sp = project(stop.latitude, stop.longitude)
                                                        rPath.lineTo(sp.x, sp.y)
                                                    }
                                                    drawPath(
                                                        rPath,
                                                        color = Color(0xFF38BDF8).copy(alpha = 0.75f),
                                                        style = Stroke(width = 2.dp.toPx())
                                                    )
                                                }
                                            }
                                        }

                                        // Complaint markers (or clustered per locality)
                                        if (clusterMode) {
                                            filteredComplaints.groupBy { it.locality }.forEach { (locName, group) ->
                                                val loc = NaviMumbaiLocalities.byName(locName)
                                                val p = project(loc.latitude, loc.longitude)
                                                val r = (10f + group.size * 3f).coerceAtMost(24f)
                                                drawCircle(color = AccentHotspotRed.copy(alpha = 0.85f), radius = r, center = p)
                                                drawCircle(color = Color.White, radius = 3.dp.toPx(), center = p)
                                            }
                                        } else {
                                            filteredComplaints.forEach { c ->
                                                val p = project(c.latitude, c.longitude)
                                                val col = ComplaintSeverity.fromName(c.severity).color
                                                drawCircle(color = col, radius = 6.dp.toPx(), center = p)
                                                drawCircle(color = Color.White, radius = 2.dp.toPx(), center = p)
                                            }
                                        }

                                        // Smart Bins
                                        if (showBins) {
                                            bins.forEach { b ->
                                                val p = project(b.latitude, b.longitude)
                                                val col = if (b.fillPercent >= 85) SeverityCritical else AccentBinsTurquoise
                                                drawRect(
                                                    color = col,
                                                    topLeft = Offset(p.x - 5.dp.toPx(), p.y - 5.dp.toPx()),
                                                    size = androidx.compose.ui.geometry.Size(10.dp.toPx(), 10.dp.toPx())
                                                )
                                            }
                                        }

                                        // Vehicles
                                        if (showVehicles) {
                                            vehicles.forEach { v ->
                                                val p = project(v.latitude, v.longitude)
                                                drawCircle(color = Color(0xFFFACC15), radius = 7.dp.toPx(), center = p)
                                            }
                                        }
                                    }

                                    // Legend overlay
                                    Surface(
                                        color = Color.Black.copy(alpha = 0.6f),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.align(Alignment.BottomStart).padding(8.dp)
                                    ) {
                                        Text(
                                            text = "● Complaints  ■ Smart Bins  ● Vehicles  --- Service Boundary",
                                            color = Color.White,
                                            style = MaterialTheme.typography.labelSmall,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    items(filteredComplaints, key = { it.id }) { c ->
                        SmartWasteCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("${c.id} • ${c.locality}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    SeverityChip(c.severity)
                                    StatusChip(c.status)
                                }
                            }
                            Text(c.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            Text("${c.landmark} • ${String.format("%.4f, %.4f", c.latitude, c.longitude)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            1 -> {
                // 6.7 & 7.2 Hotspots & Predictive Waste Hotspots
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        SectionHeaderBanner(
                            title = "Hotspot & Predictive Risk Monitor",
                            subtitle = "Observed complaint density + 7-day trend estimates (clearly labeled)",
                            accentColor = AccentHotspotRed,
                            tag = TransparencyTag.DEMO_AI
                        )
                    }
                    item {
                        PrototypeNoticeBanner("Observed hotspots reflect local complaint records; predictive future risk labels are statistical planning estimates only.")
                    }
                    items(localityStats, key = { it.locality.id }) { item ->
                        val riskColor = when (item.riskLevel) {
                            "High" -> SeverityCritical
                            "Medium" -> SeverityMedium
                            else -> SeverityLow
                        }
                        SmartWasteCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.locality.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text("${item.locality.wardNote} • Top: ${item.topCategory}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Surface(color = riskColor.copy(alpha = 0.15f), shape = RoundedCornerShape(50)) {
                                    Text(
                                        text = "${item.riskLevel} Risk (${item.hotspotScore})",
                                        color = riskColor,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Reports: ${item.totalReports} • Open: ${item.openComplaints} • Mode: ${if (item.isEstimatedPrediction) "Estimated Predictive Signal" else "Observed Historical"}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }

            2 -> {
                // 7.8 AI Cleanliness Score
                val ranked = localityStats.sortedByDescending { it.cleanlinessScore }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        SectionHeaderBanner(
                            title = "AI Cleanliness Score (Indicative)",
                            subtitle = "0–100 index from complaint frequency, severity, resolution % & bin overflows",
                            accentColor = EmeraldPrimary,
                            tag = TransparencyTag.DEMO_AI
                        )
                    }
                    item {
                        PrototypeNoticeBanner("Indicative prototype cleanliness index across the 14 Navi Mumbai localities. Never an official municipal ranking.")
                    }
                    items(ranked, key = { it.locality.id }) { loc ->
                        val scoreCol = when {
                            loc.cleanlinessScore >= 80 -> SeverityLow
                            loc.cleanlinessScore >= 60 -> SeverityMedium
                            else -> SeverityCritical
                        }
                        SmartWasteCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(loc.locality.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text("Resolved: ${loc.resolvedComplaints}/${loc.totalReports} • Load: ${loc.complaintLoadLabel}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text(
                                    text = "${loc.cleanlinessScore}/100",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = scoreCol
                                )
                            }
                        }
                    }
                }
            }

            else -> {
                // 7.9 Recycling Centre Locator
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        SectionHeaderBanner(
                            title = "Recycling & Drop-Off Locator",
                            subtitle = "Prototype reference hubs across Navi Mumbai • No fabricated official helplines",
                            accentColor = AccentBinsTurquoise,
                            tag = TransparencyTag.REQUIRES_OFFICIAL_INTEGRATION
                        )
                    }
                    items(RecyclingCentersCatalog.centers, key = { it.id }) { center ->
                        SmartWasteCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(center.locality, style = MaterialTheme.typography.labelLarge, color = AccentBinsTurquoise, fontWeight = FontWeight.Bold)
                                TransparencyBadge(TransparencyTag.LOCAL)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(center.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(center.address, style = MaterialTheme.typography.bodySmall)
                            Text("Hours: ${center.hours}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("Accepted: ${center.acceptedMaterials.joinToString(", ")}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                            Text(center.contactNote, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = {
                                    val uri = Uri.parse("geo:${center.latitude},${center.longitude}?q=${center.latitude},${center.longitude}(${Uri.encode(center.name)})")
                                    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, uri)) }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.Directions, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.size(6.dp))
                                Text("Open Map Directions")
                            }
                        }
                    }
                }
            }
        }
    }
}
