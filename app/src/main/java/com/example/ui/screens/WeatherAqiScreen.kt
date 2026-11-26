package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Compress
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Umbrella
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.NaviMumbaiLocalities
import com.example.data.model.TransparencyTag
import com.example.data.model.WeatherAqiUiState
import com.example.data.network.WeatherRepository
import com.example.ui.components.TransparencyBadge
import com.example.ui.components.formatTimestamp
import com.example.ui.theme.AccentWeatherBlue
import com.example.ui.theme.EnvCardBg
import com.example.ui.theme.EnvCardBorder
import com.example.ui.theme.EnvCyanGlow
import com.example.ui.theme.EnvNightBg
import com.example.ui.theme.SeverityCritical
import com.example.ui.theme.SeverityLow
import com.example.ui.theme.SeverityMedium
import java.util.Locale

@Composable
fun WeatherAqiScreen(
    weather: WeatherAqiUiState,
    onSelectLocality: (String) -> Unit,
    onRefresh: () -> Unit
) {
    var useCpcb by remember { mutableStateOf(true) }
    var localityMenuOpen by remember { mutableStateOf(false) }

    // Premium Dark Environmental Dashboard
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(EnvNightBg)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color.Transparent,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .background(
                                Brush.linearGradient(
                                    listOf(AccentWeatherBlue, Color(0xFF0F172A))
                                ),
                                shape = RoundedCornerShape(22.dp)
                            )
                            .padding(18.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box {
                                    Surface(
                                        onClick = { localityMenuOpen = true },
                                        color = Color.White.copy(alpha = 0.16f),
                                        shape = RoundedCornerShape(50)
                                    ) {
                                        Text(
                                            text = "${weather.localityName} ▾",
                                            color = Color.White,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                        )
                                    }
                                    DropdownMenu(expanded = localityMenuOpen, onDismissRequest = { localityMenuOpen = false }) {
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

                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    TransparencyBadge(if (weather.isCached) TransparencyTag.LOCAL else TransparencyTag.LIVE)
                                    IconButton(onClick = onRefresh) {
                                        Icon(Icons.Default.Refresh, contentDescription = "Retry / Refresh weather", tint = Color.White)
                                    }
                                }
                            }

                            if (weather.isLoading) {
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                    CircularProgressIndicator(color = EnvCyanGlow, modifier = Modifier.size(22.dp))
                                    Text("Fetching live Open-Meteo Weather & Air Quality...", color = Color.White)
                                }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Bottom
                                ) {
                                    Column {
                                        Text(
                                            text = "${weather.temperatureC.toInt()}°C",
                                            style = MaterialTheme.typography.displaySmall,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(weather.weatherLabel, color = EnvCyanGlow, style = MaterialTheme.typography.titleMedium)
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text("Feels like ${weather.feelsLikeC.toInt()}°C", color = Color.White.copy(alpha = 0.9f), style = MaterialTheme.typography.bodySmall)
                                        Text("H: ${weather.tempMaxC.toInt()}°  L: ${weather.tempMinC.toInt()}°", color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.bodySmall)
                                        Text("Rain Prob: ${weather.rainProbabilityPercent}%", color = EnvCyanGlow, style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                            }

                            if (!weather.errorMessage.isNullOrBlank()) {
                                Surface(color = SeverityMedium.copy(alpha = 0.22f), shape = RoundedCornerShape(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(weather.errorMessage, color = Color.White, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                                        Button(onClick = onRefresh, colors = ButtonDefaults.buttonColors(containerColor = AccentWeatherBlue)) {
                                            Text("Retry")
                                        }
                                    }
                                }
                            }
                            if (weather.fetchedAtMillis > 0L) {
                                Text(
                                    text = "${if (weather.isCached) "Cached" else "Live Open-Meteo"} • ${formatTimestamp(weather.fetchedAtMillis)}",
                                    color = Color.White.copy(alpha = 0.72f),
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                    }
                }
            }

            // Separate CPCB vs European AQI Standard Card
            item {
                EnvDarkCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Air Quality Standard", color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            FilterChip(
                                selected = useCpcb,
                                onClick = { useCpcb = true },
                                label = { Text("CPCB India") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AccentWeatherBlue,
                                    selectedLabelColor = Color.White,
                                    labelColor = Color.White.copy(alpha = 0.8f)
                                )
                            )
                            FilterChip(
                                selected = !useCpcb,
                                onClick = { useCpcb = false },
                                label = { Text("EAQI") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AccentWeatherBlue,
                                    selectedLabelColor = Color.White,
                                    labelColor = Color.White.copy(alpha = 0.8f)
                                )
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    val displayedAqi = if (useCpcb) weather.cpcbEstimatedAqi else weather.europeanAqi
                    val category = if (useCpcb) WeatherRepository.cpcbCategory(displayedAqi) else WeatherRepository.eaqiCategory(displayedAqi)
                    val aqiColor = when {
                        displayedAqi <= 50 -> SeverityLow
                        displayedAqi <= 100 -> SeverityMedium
                        else -> SeverityCritical
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "$displayedAqi",
                                style = MaterialTheme.typography.displaySmall,
                                color = aqiColor,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${if (useCpcb) "CPCB PM2.5/PM10 Sub-Index Estimate" else "European AQI"} • $category",
                                color = Color.White.copy(alpha = 0.9f),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("PM2.5: ${String.format(Locale.ENGLISH, "%.1f", weather.pm25)} µg/m³", color = EnvCyanGlow, style = MaterialTheme.typography.bodySmall)
                            Text("PM10: ${String.format(Locale.ENGLISH, "%.1f", weather.pm10)} µg/m³", color = EnvCyanGlow, style = MaterialTheme.typography.bodySmall)
                            Text("NO₂: ${String.format(Locale.ENGLISH, "%.1f", weather.no2)} • O₃: ${String.format(Locale.ENGLISH, "%.1f", weather.ozone)}", color = Color.White.copy(alpha = 0.78f), style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Model-based Open-Meteo estimate (not official municipal CAAQMS station readings). Complete CPCB AQI requires 8 pollutants (PM2.5, PM10, NO₂, SO₂, CO, O₃, NH₃, Pb) from certified monitoring stations.",
                        color = Color.White.copy(alpha = 0.7f),
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }

            // 8 Environmental Detail Cards
            item {
                val cards = listOf(
                    Triple("Humidity", "${weather.humidityPercent}%", Icons.Default.WaterDrop),
                    Triple("Wind Speed", "${String.format(Locale.ENGLISH, "%.1f", weather.windSpeedKmh)} km/h", Icons.Default.Air),
                    Triple("Pressure", "${weather.pressureHpa.toInt()} hPa", Icons.Default.Compress),
                    Triple("Visibility", "${String.format(Locale.ENGLISH, "%.1f", weather.visibilityKm)} km", Icons.Default.Visibility),
                    Triple("UV Index", String.format(Locale.ENGLISH, "%.1f", weather.uvIndex), Icons.Default.WbSunny),
                    Triple("Rain Prob", "${weather.rainProbabilityPercent}%", Icons.Default.Umbrella),
                    Triple("Sunrise", weather.sunriseTime, Icons.Default.Thermostat),
                    Triple("Sunset", weather.sunsetTime, Icons.Default.NightsStay)
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    cards.chunked(2).forEach { pair ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            pair.forEach { (title, value, icon) ->
                                EnvDetailTile(title, value, icon, Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            // 24-Hour Forecast
            if (weather.hourlyForecast.isNotEmpty()) {
                item {
                    EnvDarkCard {
                        Text("24-Hour Forecast", color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(10.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(weather.hourlyForecast) { pt ->
                                Surface(
                                    color = EnvNightBg,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, EnvCardBorder)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(pt.hourLabel, color = Color.White.copy(alpha = 0.75f), style = MaterialTheme.typography.labelSmall)
                                        Spacer(Modifier.height(4.dp))
                                        Text("${pt.tempC.toInt()}°C", color = Color.White, fontWeight = FontWeight.Bold)
                                        Text("${pt.rainProb}%", color = EnvCyanGlow, style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 7-Day Forecast
            if (weather.dailyForecast.isNotEmpty()) {
                item {
                    EnvDarkCard {
                        Text("7-Day Forecast", color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        weather.dailyForecast.forEach { d ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(d.dayLabel, color = Color.White, fontWeight = FontWeight.SemiBold, modifier = Modifier.width(68.dp))
                                Text(WeatherRepository.describeWmoCode(d.code), color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                                Text("${d.rainProb}%", color = EnvCyanGlow, style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(38.dp))
                                Text("${d.minC.toInt()}° / ${d.maxC.toInt()}°C", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EnvDarkCard(content: @Composable () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = EnvCardBg,
        border = BorderStroke(1.dp, EnvCardBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) { content() }
    }
}

@Composable
private fun EnvDetailTile(title: String, value: String, icon: ImageVector, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = EnvCardBg,
        border = BorderStroke(1.dp, EnvCardBorder)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(icon, contentDescription = title, tint = EnvCyanGlow, modifier = Modifier.size(20.dp))
            Column {
                Text(title, color = Color.White.copy(alpha = 0.72f), style = MaterialTheme.typography.labelSmall)
                Text(value, color = Color.White, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            }
        }
    }
}
