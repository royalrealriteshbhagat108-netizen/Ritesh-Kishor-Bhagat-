package com.example.data.network

import com.squareup.moshi.JsonClass
import retrofit2.http.GET
import retrofit2.http.Query

@JsonClass(generateAdapter = true)
data class OpenMeteoWeatherResponse(
    val current: CurrentWeather? = null,
    val hourly: HourlyWeather? = null,
    val daily: DailyWeather? = null
)

@JsonClass(generateAdapter = true)
data class CurrentWeather(
    val temperature_2m: Double? = null,
    val relative_humidity_2m: Int? = null,
    val apparent_temperature: Double? = null,
    val weather_code: Int? = null,
    val wind_speed_10m: Double? = null,
    val surface_pressure: Double? = null,
    val visibility: Double? = null
)

@JsonClass(generateAdapter = true)
data class HourlyWeather(
    val time: List<String>? = null,
    val temperature_2m: List<Double>? = null,
    val precipitation_probability: List<Int>? = null,
    val uv_index: List<Double>? = null
)

@JsonClass(generateAdapter = true)
data class DailyWeather(
    val time: List<String>? = null,
    val weather_code: List<Int>? = null,
    val temperature_2m_max: List<Double>? = null,
    val temperature_2m_min: List<Double>? = null,
    val sunrise: List<String>? = null,
    val sunset: List<String>? = null,
    val precipitation_probability_max: List<Int>? = null,
    val uv_index_max: List<Double>? = null
)

@JsonClass(generateAdapter = true)
data class OpenMeteoAqiResponse(
    val current: CurrentAqi? = null
)

@JsonClass(generateAdapter = true)
data class CurrentAqi(
    val european_aqi: Int? = null,
    val pm10: Double? = null,
    val pm2_5: Double? = null,
    val nitrogen_dioxide: Double? = null,
    val ozone: Double? = null
)

interface OpenMeteoWeatherService {
    @GET("v1/forecast")
    suspend fun getForecast(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String = "temperature_2m,relative_humidity_2m,apparent_temperature,weather_code,wind_speed_10m,surface_pressure,visibility",
        @Query("hourly") hourly: String = "temperature_2m,precipitation_probability,uv_index",
        @Query("daily") daily: String = "weather_code,temperature_2m_max,temperature_2m_min,sunrise,sunset,precipitation_probability_max,uv_index_max",
        @Query("timezone") timezone: String = "Asia/Kolkata"
    ): OpenMeteoWeatherResponse
}

interface OpenMeteoAqiService {
    @GET("v1/air-quality")
    suspend fun getAirQuality(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String = "european_aqi,pm10,pm2_5,nitrogen_dioxide,ozone",
        @Query("timezone") timezone: String = "Asia/Kolkata"
    ): OpenMeteoAqiResponse
}
