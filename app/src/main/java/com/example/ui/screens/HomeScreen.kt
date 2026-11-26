package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Assistant
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.AssistChip
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.i18n.AppStrings
import com.example.data.model.AppLanguage
import com.example.data.model.AppSection
import com.example.data.model.ComplaintSeverity
import com.example.data.model.NaviMumbaiLocalities
import com.example.data.model.TransparencyTag
import com.example.data.model.WeatherAqiUiState
import com.example.ui.components.PrototypeNoticeBanner
import com.example.ui.components.SeverityChip
import com.example.ui.components.SmartWasteCard
import com.example.ui.components.StatusChip
import com.example.ui.components.TransparencyBadge
import com.example.ui.components.formatTimestamp
import com.example.ui.theme.AccentAnalyticsCyan
import com.example.ui.theme.AccentBinsTurquoise
import com.example.ui.theme.AccentHomeEmerald
import com.example.ui.theme.AccentHotspotRed
import com.example.ui.theme.AccentReportOrange
import com.example.ui.theme.AccentScannerPurple
import com.example.ui.theme.AccentWeatherBlue
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.SeverityCritical
import com.example.ui.viewmodel.MainUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    state: MainUiState,
    weather: WeatherAqiUiState,
    lang: AppLanguage,
    onNavigate: (AppSection) -> Unit,
    onSelectLocality: (String) -> Unit
) {
    var localityMenuOpen by remember { mutableStateOf(false) }
    val userName = state.currentUser?.name ?: "Citizen"
    val criticalAlerts = state.complaints.filter {
        it.severity == ComplaintSeverity.CRITICAL.name && it.status != "RESOLVED" && it.status != "REJECTED"
    }
    val overflowBins = state.bins.filter { it.fillPercent >= 85 }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Hero Greeting Card + Locality Selector + Weather/AQI Chips
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_navimumbai),
                    contentDescription = "Navi Mumbai Smart City Banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Black.copy(alpha = 0.35f), EmeraldDeep.copy(alpha = 0.92f))
                            )
                        )
                        .padding(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = AppStrings.greeting(userName, lang),
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = AppStrings.tagline(lang),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.9f)
                                )
                            }
                            Surface(
                                color = Color.White.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = "DEMO DATA",
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        // Locality dropdown + Live Weather & AQI Chips
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box {
                                AssistChip(
                                    onClick = { localityMenuOpen = true },
                                    label = {
                                        Text(
                                            state.prefs.selectedLocality,
                                            color = Color.White,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    },
                                    modifier = Modifier.testTag("home_locality_chip")
                                )
                                DropdownMenu(
                                    expanded = localityMenuOpen,
                                    onDismissRequest = { localityMenuOpen = false }
                                ) {
                                    NaviMumbaiLocalities.all.forEach { loc ->
                                        DropdownMenuItem(
                                            text = { Text(loc.name) },
                                            onClick = {
                                                localityMenuOpen = false
                                                onSelectLocality(loc.name)
                                            }
                                        )
                                    }
                                }
                            }

                            Surface(
                                color = AccentWeatherBlue.copy(alpha = 0.85f),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.clickable { onNavigate(AppSection.WEATHER) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Default.WbSunny, contentDescription = "Weather", tint = Color.White, modifier = Modifier.size(16.dp))
                                    Text(
                                        text = if (weather.isLoading) "Loading..." else "${weather.temperatureC.toInt()}°C • ${weather.weatherLabel}",
                                        color = Color.White,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            }

                            Surface(
                                color = Color.Black.copy(alpha = 0.45f),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.clickable { onNavigate(AppSection.WEATHER) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Default.Air, contentDescription = "AQI", tint = Color(0xFF38BDF8), modifier = Modifier.size(16.dp))
                                    Text(
                                        text = "CPCB Est. ${weather.cpcbEstimatedAqi} (${if (weather.isCached) "CACHED" else "LIVE"})",
                                        color = Color.White,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            }
                        }

                        Text(
                            text = "Last updated: ${formatTimestamp(state.prefs.lastUpdatedMillis)} • Independent Prototype (Not NMMC)",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.82f)
                        )
                    }
                }
            }
        }

        // 2. Shared Aggregation KPI Strip & City Resolution Progress
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HomeKpiTile(
                        title = AppStrings.label("total_complaints", lang),
                        value = "${state.dashboardStats.totalComplaints}",
                        color = AccentHomeEmerald,
                        modifier = Modifier.weight(1f)
                    )
                    HomeKpiTile(
                        title = AppStrings.label("pending", lang),
                        value = "${state.dashboardStats.pendingComplaints}",
                        color = AccentReportOrange,
                        modifier = Modifier.weight(1f)
                    )
                    HomeKpiTile(
                        title = AppStrings.label("resolved", lang),
                        value = "${state.dashboardStats.resolvedComplaints}",
                        color = AccentAnalyticsCyan,
                        modifier = Modifier.weight(1f)
                    )
                }

                val selectedLocStats = state.localityStats.find {
                    it.locality.name.equals(state.prefs.selectedLocality, ignoreCase = true)
                }
                SmartWasteCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "City Resolution & ${state.prefs.selectedLocality} Score",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Resolution Rate: ${state.dashboardStats.resolutionRatePercent}% • Hotspots: ${state.dashboardStats.activeHotspots} • Your Points: ${state.currentUser?.greenPoints ?: 0} pts",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "${selectedLocStats?.cleanlinessScore ?: 80}/100",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = AccentHomeEmerald
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    androidx.compose.material3.LinearProgressIndicator(
                        progress = { (state.dashboardStats.resolutionRatePercent / 100f).coerceIn(0f, 1f) },
                        color = AccentHomeEmerald,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50))
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        AssistChip(
                            onClick = { onNavigate(AppSection.SCANNER) },
                            leadingIcon = {
                                Icon(Icons.Default.CameraAlt, contentDescription = null, tint = AccentScannerPurple, modifier = Modifier.size(16.dp))
                            },
                            label = { Text("CameraX AI Scan") }
                        )
                        AssistChip(
                            onClick = { onNavigate(AppSection.ANALYTICS) },
                            leadingIcon = {
                                Icon(Icons.Default.Analytics, contentDescription = null, tint = AccentAnalyticsCyan, modifier = Modifier.size(16.dp))
                            },
                            label = { Text("Analytics & CSV") }
                        )
                        AssistChip(
                            onClick = { onNavigate(AppSection.COMMUNITY) },
                            label = { Text("Community Drives") }
                        )
                        AssistChip(
                            onClick = { onNavigate(AppSection.SUSTAINABILITY_REPORT) },
                            label = { Text("Monthly PDF") }
                        )
                    }
                }
            }
        }

        // 3. Six Quick Actions
        item {
            SmartWasteCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = AppStrings.label("quick_actions", lang),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    TransparencyBadge(TransparencyTag.LOCAL)
                }
                Spacer(modifier = Modifier.height(12.dp))
                val actions = listOf(
                    Triple(AppSection.REPORT, Icons.Default.ReportProblem, AccentReportOrange),
                    Triple(AppSection.SCANNER, Icons.Default.CameraAlt, AccentScannerPurple),
                    Triple(AppSection.ASSISTANT, Icons.Default.Assistant, AccentScannerPurple),
                    Triple(AppSection.MAP, Icons.Default.Map, AccentHotspotRed),
                    Triple(AppSection.BINS, Icons.Default.DeleteOutline, AccentBinsTurquoise),
                    Triple(AppSection.COMMAND_CENTRE, Icons.Default.AdminPanelSettings, AccentAnalyticsCyan)
                )
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    actions.chunked(3).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowItems.forEach { (section, icon, color) ->
                                QuickActionTile(
                                    label = AppStrings.sectionTitle(section, lang),
                                    icon = icon,
                                    color = color,
                                    onClick = { onNavigate(section) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("quick_action_${section.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4. Critical & Overflowing Dustbin Alerts
        if (criticalAlerts.isNotEmpty() || overflowBins.isNotEmpty()) {
            item {
                SmartWasteCard(borderColor = SeverityCritical.copy(alpha = 0.5f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = SeverityCritical)
                        Text(
                            text = "Active Critical & Overflow Alerts",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = SeverityCritical
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    criticalAlerts.take(3).forEach { alert ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onNavigate(AppSection.TRACK) }
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(alert.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                Text("${alert.locality} • ${alert.category}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            SeverityChip(alert.severity)
                        }
                    }
                    overflowBins.take(3).forEach { bin ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onNavigate(AppSection.BINS) }
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Bin ${bin.binId} • ${bin.locality}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                Text("${bin.locationLabel} • SIMULATED sensor", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            TransparencyBadge(TransparencyTag.SIMULATED)
                        }
                    }
                }
            }
        }

        // 5. Recent Complaints
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Recent Complaints", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                TextButton(onClick = { onNavigate(AppSection.TRACK) }) {
                    Text("View All")
                }
            }
        }

        items(state.complaints.take(4), key = { it.id }) { item ->
            SmartWasteCard(
                modifier = Modifier.clickable { onNavigate(AppSection.TRACK) }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(item.id, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (item.isDemo) TransparencyBadge(TransparencyTag.LOCAL)
                        StatusChip(item.status)
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(item.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(
                    text = "${item.locality} • ${item.landmark} • ${item.category}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // 6. Four-Step How It Works
        item {
            SmartWasteCard {
                Text("How It Works (4-Step Civic Flow)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(10.dp))
                val steps = listOf(
                    "1. Spot & Capture" to "Snap photo, validate Navi Mumbai GPS boundary & detect nearby duplicates.",
                    "2. AI Segregate" to "Identify 14 waste categories & 4-bin guidance via Swachh Mitra.",
                    "3. Route & Collect" to "Smart bin alerts & optimized collection routes prioritize urgent zones.",
                    "4. Verify & Reward" to "Before/After photo resolution earns Green Points & boosts locality score."
                )
                steps.forEach { (title, desc) ->
                    Row(
                        modifier = Modifier.padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(Icons.Default.Verified, contentDescription = null, tint = AccentHomeEmerald, modifier = Modifier.size(18.dp))
                        Column {
                            Text(title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                            Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        item {
            PrototypeNoticeBanner("Academic & Smart City Prototype by Ritesh Bhagat & Aaradhya Gupta. Seeded records are labeled DEMO; sensor/vehicle streams are SIMULATED; not connected to official NMMC servers.")
        }
    }
}

@Composable
private fun HomeKpiTile(title: String, value: String, color: Color, modifier: Modifier = Modifier) {
    SmartWasteCard(modifier = modifier) {
        Text(value, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = color)
        Spacer(modifier = Modifier.height(2.dp))
        Text(title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun QuickActionTile(
    label: String,
    icon: ImageVector,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(82.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = color.copy(alpha = 0.11f)
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = label, tint = color, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
