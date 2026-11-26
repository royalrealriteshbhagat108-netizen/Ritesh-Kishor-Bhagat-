package com.example.data.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.example.data.local.SettingsDataStore
import com.example.data.model.DailyPoint
import com.example.data.model.HourlyPoint
import com.example.data.model.NaviMumbaiLocalities
import com.example.data.model.WeatherAqiUiState
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.first
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit
import kotlin.math.max
import kotlin.math.roundToInt

@JsonClass(generateAdapter = true)
data class CachedWeatherBundle(
    val localityName: String,
    val fetchedAtMillis: Long,
    val weather: OpenMeteoWeatherResponse,
    val aqi: OpenMeteoAqiResponse
)

class WeatherRepository(
    private val context: Context,
    private val settingsDataStore: SettingsDataStore
) {
    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    private val weatherApi = Retrofit.Builder()
        .baseUrl("https://api.open-meteo.com/")
        .client(client)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(OpenMeteoWeatherService::class.java)

    private val aqiApi = Retrofit.Builder()
        .baseUrl("https://air-quality-api.open-meteo.com/")
        .client(client)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(OpenMeteoAqiService::class.java)

    private val cacheAdapter = moshi.adapter(CachedWeatherBundle::class.java)

    private fun isNetworkAvailable(): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        val net = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(net) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    suspend fun fetchLiveOrCached(localityName: String): WeatherAqiUiState {
        val loc = NaviMumbaiLocalities.byName(localityName)
        if (!isNetworkAvailable()) {
            return loadCachedFallback(
                localityName = loc.name,
                errorMsg = "Offline mode: No active internet connection. Showing last cached data if available."
            )
        }

        return try {
            val (weather, aqi) = coroutineScope {
                val wDef = async { weatherApi.getForecast(loc.latitude, loc.longitude) }
                val aDef = async { aqiApi.getAirQuality(loc.latitude, loc.longitude) }
                wDef.await() to aDef.await()
            }
            val now = System.currentTimeMillis()
            val bundle = CachedWeatherBundle(loc.name, now, weather, aqi)
            settingsDataStore.saveCachedWeather(cacheAdapter.toJson(bundle))
            mapToUiState(loc.name, now, weather, aqi, isCached = false, errorMessage = null)
        } catch (e: Exception) {
            loadCachedFallback(
                localityName = loc.name,
                errorMsg = "Live Open-Meteo API unavailable (${e.localizedMessage ?: "network error"})."
            )
        }
    }

    private suspend fun loadCachedFallback(localityName: String, errorMsg: String): WeatherAqiUiState {
        val raw = settingsDataStore.prefsFlow.first().cachedWeatherJson
        if (!raw.isNullOrBlank()) {
            val parsed = runCatching { cacheAdapter.fromJson(raw) }.getOrNull()
            if (parsed != null) {
                return mapToUiState(
                    localityName = parsed.localityName,
                    fetchedAtMillis = parsed.fetchedAtMillis,
                    weather = parsed.weather,
                    aqi = parsed.aqi,
                    isCached = true,
                    errorMessage = errorMsg
                )
            }
        }
        return WeatherAqiUiState(
            isLoading = false,
            isOfflineOrError = true,
            isCached = false,
            errorMessage = errorMsg,
            localityName = localityName,
            weatherLabel = "Unavailable offline"
        )
    }

    private fun mapToUiState(
        localityName: String,
        fetchedAtMillis: Long,
        weather: OpenMeteoWeatherResponse,
        aqi: OpenMeteoAqiResponse,
        isCached: Boolean,
        errorMessage: String?
    ): WeatherAqiUiState {
        val cur = weather.current
        val daily = weather.daily
        val hourly = weather.hourly
        val curAqi = aqi.current

        val pm25 = curAqi?.pm2_5 ?: 0.0
        val pm10 = curAqi?.pm10 ?: 0.0
        val cpcbEst = max(cpcbSubIndexPm25(pm25), cpcbSubIndexPm10(pm10))

        val hourlyList = buildList {
            val times = hourly?.time.orEmpty()
            val temps = hourly?.temperature_2m.orEmpty()
            val rains = hourly?.precipitation_probability.orEmpty()
            for (i in 0 until minOf(24, times.size, temps.size)) {
                val label = times[i].substringAfter("T", times[i]).take(5)
                add(HourlyPoint(label, temps[i], rains.getOrElse(i) { 0 }))
            }
        }

        val dailyList = buildList {
            val times = daily?.time.orEmpty()
            val maxs = daily?.temperature_2m_max.orEmpty()
            val mins = daily?.temperature_2m_min.orEmpty()
            val rains = daily?.precipitation_probability_max.orEmpty()
            val codes = daily?.weather_code.orEmpty()
            for (i in 0 until minOf(7, times.size, maxs.size, mins.size)) {
                add(
                    DailyPoint(
                        dayLabel = times[i].takeLast(5),
                        maxC = maxs[i],
                        minC = mins[i],
                        rainProb = rains.getOrElse(i) { 0 },
                        code = codes.getOrElse(i) { 0 }
                    )
                )
            }
        }

        val code = cur?.weather_code ?: 0
        return WeatherAqiUiState(
            isLoading = false,
            isOfflineOrError = isCached && errorMessage != null,
            isCached = isCached,
            errorMessage = errorMessage,
            localityName = localityName,
            fetchedAtMillis = fetchedAtMillis,
            temperatureC = cur?.temperature_2m ?: 0.0,
            feelsLikeC = cur?.apparent_temperature ?: (cur?.temperature_2m ?: 0.0),
            tempMaxC = daily?.temperature_2m_max?.firstOrNull() ?: (cur?.temperature_2m ?: 0.0),
            tempMinC = daily?.temperature_2m_min?.firstOrNull() ?: (cur?.temperature_2m ?: 0.0),
            weatherLabel = describeWmoCode(code),
            weatherCode = code,
            rainProbabilityPercent = daily?.precipitation_probability_max?.firstOrNull()
                ?: hourly?.precipitation_probability?.firstOrNull() ?: 0,
            humidityPercent = cur?.relative_humidity_2m ?: 0,
            windSpeedKmh = cur?.wind_speed_10m ?: 0.0,
            pressureHpa = cur?.surface_pressure ?: 0.0,
            visibilityKm = ((cur?.visibility ?: 0.0) / 1000.0),
            uvIndex = daily?.uv_index_max?.firstOrNull() ?: hourly?.uv_index?.firstOrNull() ?: 0.0,
            sunriseTime = daily?.sunrise?.firstOrNull()?.substringAfter("T", "--:--")?.take(5) ?: "--:--",
            sunsetTime = daily?.sunset?.firstOrNull()?.substringAfter("T", "--:--")?.take(5) ?: "--:--",
            pm25 = pm25,
            pm10 = pm10,
            no2 = curAqi?.nitrogen_dioxide ?: 0.0,
            ozone = curAqi?.ozone ?: 0.0,
            europeanAqi = curAqi?.european_aqi ?: 0,
            cpcbEstimatedAqi = cpcbEst,
            hourlyForecast = hourlyList,
            dailyForecast = dailyList
        )
    }

    companion object {
        fun cpcbSubIndexPm25(pm25: Double): Int {
            return when {
                pm25 <= 30.0 -> linearAqi(pm25, 0.0, 30.0, 0.0, 50.0)
                pm25 <= 60.0 -> linearAqi(pm25, 30.0, 60.0, 51.0, 100.0)
                pm25 <= 90.0 -> linearAqi(pm25, 60.0, 90.0, 101.0, 200.0)
                pm25 <= 120.0 -> linearAqi(pm25, 90.0, 120.0, 201.0, 300.0)
                pm25 <= 250.0 -> linearAqi(pm25, 120.0, 250.0, 301.0, 400.0)
                else -> linearAqi(pm25.coerceAtMost(500.0), 250.0, 500.0, 401.0, 500.0)
            }
        }

        fun cpcbSubIndexPm10(pm10: Double): Int {
            return when {
                pm10 <= 50.0 -> linearAqi(pm10, 0.0, 50.0, 0.0, 50.0)
                pm10 <= 100.0 -> linearAqi(pm10, 50.0, 100.0, 51.0, 100.0)
                pm10 <= 250.0 -> linearAqi(pm10, 100.0, 250.0, 101.0, 200.0)
                pm10 <= 350.0 -> linearAqi(pm10, 250.0, 350.0, 201.0, 300.0)
                pm10 <= 430.0 -> linearAqi(pm10, 350.0, 430.0, 301.0, 400.0)
                else -> linearAqi(pm10.coerceAtMost(600.0), 430.0, 600.0, 401.0, 500.0)
            }
        }

        private fun linearAqi(c: Double, cLow: Double, cHigh: Double, iLow: Double, iHigh: Double): Int {
            if (cHigh <= cLow) return iLow.roundToInt()
            return (((iHigh - iLow) / (cHigh - cLow)) * (c - cLow) + iLow).roundToInt()
        }

        fun cpcbCategory(aqi: Int): String = when {
            aqi <= 50 -> "Good"
            aqi <= 100 -> "Satisfactory"
            aqi <= 200 -> "Moderate"
            aqi <= 300 -> "Poor"
            aqi <= 400 -> "Very Poor"
            else -> "Severe"
        }

        fun eaqiCategory(eaqi: Int): String = when {
            eaqi <= 20 -> "Good"
            eaqi <= 40 -> "Fair"
            eaqi <= 60 -> "Moderate"
            eaqi <= 80 -> "Poor"
            eaqi <= 100 -> "Very Poor"
            else -> "Extremely Poor"
        }

        fun describeWmoCode(code: Int): String = when (code) {
            0 -> "Clear Sky"
            1, 2 -> "Partly Cloudy"
            3 -> "Overcast"
            45, 48 -> "Fog / Mist"
            51, 53, 55 -> "Light Drizzle"
            61, 63, 65 -> "Rain Showers"
            80, 81, 82 -> "Coastal Rain"
            95, 96, 99 -> "Thunderstorm"
            else -> "Variable Clouds"
        }
    }
}
