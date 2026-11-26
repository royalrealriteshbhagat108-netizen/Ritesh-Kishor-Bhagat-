package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.BinHistoryEntity
import com.example.data.local.ComplaintEntity
import com.example.data.local.SmartBinEntity
import com.example.data.model.ComplaintSeverity
import com.example.data.model.ComplaintStatus
import com.example.data.model.DashboardStats
import com.example.data.model.LocalityStats
import com.example.data.model.TransparencyTag
import com.example.ui.components.BarChartCanvas
import com.example.ui.components.DoughnutChartCanvas
import com.example.ui.components.LineTrendChartCanvas
import com.example.ui.components.PrototypeNoticeBanner
import com.example.ui.components.SectionHeaderBanner
import com.example.ui.components.SmartWasteCard
import com.example.ui.components.TransparencyBadge
import com.example.ui.theme.AccentAnalyticsCyan
import com.example.ui.theme.AccentBinsTurquoise
import com.example.ui.theme.AccentHomeEmerald
import com.example.ui.theme.AccentReportOrange
import com.example.ui.theme.AccentScannerPurple
import com.example.ui.theme.SeverityCritical
import com.example.ui.theme.SeverityHigh
import com.example.ui.theme.SeverityLow
import com.example.ui.theme.SeverityMedium
import java.util.Locale

@Composable
fun AnalyticsAndCityScreen(
    initialTab: Int,
    stats: DashboardStats,
    complaints: List<ComplaintEntity>,
    localityStats: List<LocalityStats>,
    bins: List<SmartBinEntity>,
    binHistory: List<BinHistoryEntity>,
    totalGreenPoints: Int,
    onExportCsv: () -> Unit,
    onExportPdf: (printInstead: Boolean) -> Unit
) {
    var activeTab by remember(initialTab) { mutableIntStateOf(initialTab) }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = activeTab) {
            Tab(selected = activeTab == 0, onClick = { activeTab = 0 }, text = { Text("Analytics") })
            Tab(selected = activeTab == 1, onClick = { activeTab = 1 }, text = { Text("City Wards (14)") })
            Tab(selected = activeTab == 2, onClick = { activeTab = 2 }, text = { Text("Monthly PDF") })
        }

        when (activeTab) {
            0 -> {
                val categoryCounts = complaints.groupingBy { it.category }.eachCount()
                val palette = listOf(AccentHomeEmerald, AccentAnalyticsCyan, AccentReportOrange, AccentScannerPurple, AccentBinsTurquoise, SeverityMedium)
                val slices = categoryCounts.entries.sortedByDescending { it.value }.mapIndexed { idx, e ->
                    Triple(e.key, e.value, palette[idx % palette.size])
                }

                val statusBars = ComplaintStatus.entries.map { st ->
                    val count = complaints.count { it.status == st.name }
                    val col = when (st) {
                        ComplaintStatus.RESOLVED -> SeverityLow
                        ComplaintStatus.REJECTED -> SeverityCritical
                        else -> AccentAnalyticsCyan
                    }
                    Triple(st.label, count, col)
                }

                val wardBars = localityStats.take(8).map { loc ->
                    Triple(loc.locality.name, loc.totalReports, AccentHomeEmerald)
                }

                val monthlyTrend = listOf(
                    "Jun" to 8,
                    "Jul" to 11,
                    "Aug" to 14,
                    "Sep" to 12,
                    "Oct" to 16,
                    "Nov" to stats.totalComplaints
                )

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        SectionHeaderBanner(
                            title = "Waste & Civic Analytics",
                            subtitle = "Shared aggregation • Category doughnut • Status & ward charts • CSV export",
                            accentColor = AccentAnalyticsCyan,
                            tag = TransparencyTag.LOCAL
                        )
                    }

                    item {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AnalyticsMetricTile("Total", "${stats.totalComplaints}", Modifier.weight(1f))
                            AnalyticsMetricTile("Pending", "${stats.pendingComplaints}", Modifier.weight(1f))
                            AnalyticsMetricTile("Verified", "${stats.verifiedComplaints}", Modifier.weight(1f))
                            AnalyticsMetricTile("Resolved", "${stats.resolvedComplaints}", Modifier.weight(1f))
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AnalyticsMetricTile("Res. Rate", "${stats.resolutionRatePercent}%", Modifier.weight(1f))
                            AnalyticsMetricTile("Hotspots", "${stats.activeHotspots}", Modifier.weight(1f))
                            AnalyticsMetricTile("7d Reports", "${stats.weeklyComplaints}", Modifier.weight(1f))
                            AnalyticsMetricTile("Avg Hrs", String.format(Locale.ENGLISH, "%.1f", stats.avgResolutionHours), Modifier.weight(1f))
                        }
                    }

                    item {
                        OutlinedButton(onClick = onExportCsv, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.size(6.dp))
                            Text("Export Complaints CSV")
                        }
                    }

                    item {
                        SmartWasteCard {
                            Text("Waste Category Distribution", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(10.dp))
                            DoughnutChartCanvas(slices)
                        }
                    }

                    item {
                        SmartWasteCard {
                            Text("Complaint Status Breakdown", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(10.dp))
                            BarChartCanvas(statusBars)
                        }
                    }

                    item {
                        SmartWasteCard {
                            Text("Ward / Locality Comparison (Top 8)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(10.dp))
                            BarChartCanvas(wardBars)
                        }
                    }

                    item {
                        SmartWasteCard {
                            Text("Monthly Complaint Volume Trend (Demo Baseline + Live Count)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(8.dp))
                            LineTrendChartCanvas(monthlyTrend, AccentAnalyticsCyan)
                        }
                    }

                    item {
                        SmartWasteCard {
                            Text("Severity-by-Area Table", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(8.dp))
                            localityStats.forEach { loc ->
                                val area = complaints.filter { it.locality.equals(loc.locality.name, true) }
                                val crit = area.count { it.severity == ComplaintSeverity.CRITICAL.name }
                                val high = area.count { it.severity == ComplaintSeverity.HIGH.name }
                                val med = area.count { it.severity == ComplaintSeverity.MEDIUM.name }
                                val low = area.count { it.severity == ComplaintSeverity.LOW.name }
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(loc.locality.name, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1.3f))
                                    Text("C:$crit", style = MaterialTheme.typography.labelSmall, color = SeverityCritical, modifier = Modifier.weight(0.5f))
                                    Text("H:$high", style = MaterialTheme.typography.labelSmall, color = SeverityHigh, modifier = Modifier.weight(0.5f))
                                    Text("M:$med", style = MaterialTheme.typography.labelSmall, color = SeverityMedium, modifier = Modifier.weight(0.5f))
                                    Text("L:$low", style = MaterialTheme.typography.labelSmall, color = SeverityLow, modifier = Modifier.weight(0.5f))
                                }
                                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                            }
                        }
                    }
                }
            }

            1 -> {
                // 6.10 City Dashboard
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        SectionHeaderBanner(
                            title = "Navi Mumbai City Dashboard",
                            subtitle = "All 14 localities • Exact shared aggregation with Home & Analytics",
                            accentColor = AccentAnalyticsCyan,
                            tag = TransparencyTag.LOCAL
                        )
                    }
                    items(localityStats, key = { it.locality.id }) { loc ->
                        SmartWasteCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(loc.locality.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text("${loc.locality.wardNote} • Zone: ${loc.locality.zoneGroup}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                TransparencyBadge(TransparencyTag.LOCAL)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Total: ${loc.totalReports}", style = MaterialTheme.typography.labelLarge)
                                Text("Open: ${loc.openComplaints}", style = MaterialTheme.typography.labelLarge, color = AccentReportOrange)
                                Text("Resolved: ${loc.resolvedComplaints}", style = MaterialTheme.typography.labelLarge, color = SeverityLow)
                                Text("Load: ${loc.complaintLoadLabel}", style = MaterialTheme.typography.labelLarge)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Top Waste Category: ${loc.topCategory} • Indicative Cleanliness: ${loc.cleanlinessScore}/100", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            else -> {
                // 7.14 Monthly Sustainability Reports
                val demoCount = complaints.count { it.isDemo }
                val userCount = complaints.count { !it.isDemo }
                val estCo2SavedKg = stats.resolvedComplaints * 14.5

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        SectionHeaderBanner(
                            title = "Monthly Sustainability Report",
                            subtitle = "Separates DEMO vs user-submitted data • Export CSV, PDF & Print",
                            accentColor = AccentAnalyticsCyan,
                            tag = TransparencyTag.LOCAL
                        )
                    }
                    item {
                        SmartWasteCard {
                            Text("Report Summary Preview", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("• Total Reports: ${stats.totalComplaints} (Demo: $demoCount | User-Created: $userCount)")
                            Text("• Resolved / Pending: ${stats.resolvedComplaints} resolved / ${stats.pendingComplaints} open (${stats.resolutionRatePercent}%)")
                            Text("• Smart Bins Monitored (SIMULATED): ${bins.size} bins, ${binHistory.size} collection lifts logged")
                            Text("• Community Green Points Pool: $totalGreenPoints pts")
                            Text("• Estimated CO₂ Avoided (Planning Estimate): ${String.format(Locale.ENGLISH, "%.1f", estCo2SavedKg)} kg CO₂e")
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { onExportPdf(false) },
                                    colors = ButtonDefaults.buttonColors(containerColor = AccentAnalyticsCyan),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.size(4.dp))
                                    Text("Export PDF")
                                }
                                OutlinedButton(
                                    onClick = { onExportPdf(true) },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.size(4.dp))
                                    Text("Print")
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedButton(onClick = onExportCsv, modifier = Modifier.fillMaxWidth()) {
                                Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.size(4.dp))
                                Text("Download CSV Spreadsheet")
                            }
                        }
                    }
                    item {
                        PrototypeNoticeBanner("All demo records are clearly segregated from user-generated data inside generated CSV and PDF exports.")
                    }
                }
            }
        }
    }
}

@Composable
private fun AnalyticsMetricTile(label: String, value: String, modifier: Modifier = Modifier) {
    SmartWasteCard(modifier = modifier) {
        Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = AccentAnalyticsCyan)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
    }
}
