package com.example.service

import com.example.config.PunePulseConfig
import com.example.model.DailyForecast
import com.example.model.HourlyForecast
import com.example.model.WeatherData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.Request
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Locale

class WeatherService {
    private val client = HttpClientProvider.client

    suspend fun fetchWeatherAndAqi(
        lat: Double = PunePulseConfig.DEFAULT_PUNE_LAT,
        lon: Double = PunePulseConfig.DEFAULT_PUNE_LON,
        locationNameEn: String = "Pune",
        locationNameMr: String = "पुणे"
    ): WeatherData? = withContext(Dispatchers.IO) {
        try {
            coroutineScope {
                val forecastDeferred = async { fetchForecastJson(lat, lon) }
                val aqiDeferred = async { fetchAqiJson(lat, lon) }

                val forecastJson = forecastDeferred.await() ?: return@coroutineScope null
                val aqiJson = aqiDeferred.await()

                val current = forecastJson.optJSONObject("current") ?: JSONObject()
                val hourly = forecastJson.optJSONObject("hourly") ?: JSONObject()
                val daily = forecastJson.optJSONObject("daily") ?: JSONObject()

                val tempC = current.optDouble("temperature_2m", 28.0).toInt()
                val feelsLikeC = current.optDouble("apparent_temperature", tempC.toDouble()).toInt()
                val humidity = current.optInt("relative_humidity_2m", 55)
                val windKmh = current.optDouble("wind_speed_10m", 10.0).toInt()
                val weatherCode = current.optInt("weather_code", 1)

                val hourlyTimes = hourly.optJSONArray("time")
                val hourlyTemps = hourly.optJSONArray("temperature_2m")
                val hourlyCodes = hourly.optJSONArray("weather_code")
                val hourlyRain = hourly.optJSONArray("precipitation_probability")

                val hourlyList = mutableListOf<HourlyForecast>()
                if (hourlyTimes != null && hourlyTemps != null) {
                    val count = minOf(24, hourlyTimes.length(), hourlyTemps.length())
                    for (i in 0 until count) {
                        val rawTime = hourlyTimes.optString(i)
                        val label = rawTime.substringAfter("T", rawTime).take(5)
                        hourlyList += HourlyForecast(
                            timeLabel = label,
                            tempC = hourlyTemps.optDouble(i, tempC.toDouble()).toInt(),
                            weatherCode = hourlyCodes?.optInt(i, weatherCode) ?: weatherCode,
                            rainChance = hourlyRain?.optInt(i, 0) ?: 0
                        )
                    }
                }

                val dailyDates = daily.optJSONArray("time")
                val dailyMax = daily.optJSONArray("temperature_2m_max")
                val dailyMin = daily.optJSONArray("temperature_2m_min")
                val dailyCodes = daily.optJSONArray("weather_code")
                val dailyRain = daily.optJSONArray("precipitation_probability_max")
                val dailySunrise = daily.optJSONArray("sunrise")
                val dailySunset = daily.optJSONArray("sunset")

                val dayFmtIn = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH)
                val dayFmtOut = SimpleDateFormat("EEE", Locale.ENGLISH)

                val dailyList = mutableListOf<DailyForecast>()
                if (dailyDates != null && dailyMax != null && dailyMin != null) {
                    val count = minOf(7, dailyDates.length())
                    for (i in 0 until count) {
                        val dateStr = dailyDates.optString(i)
                        val dayLabel = try {
                            if (i == 0) "Today" else dayFmtOut.format(dayFmtIn.parse(dateStr)!!)
                        } catch (_: Exception) {
                            dateStr
                        }
                        dailyList += DailyForecast(
                            dayLabel = dayLabel,
                            minTempC = dailyMin.optDouble(i, 18.0).toInt(),
                            maxTempC = dailyMax.optDouble(i, 31.0).toInt(),
                            weatherCode = dailyCodes?.optInt(i, weatherCode) ?: weatherCode,
                            rainChance = dailyRain?.optInt(i, 10) ?: 10
                        )
                    }
                }

                val sunrise = dailySunrise?.optString(0)?.substringAfter("T")?.take(5) ?: "06:32"
                val sunset = dailySunset?.optString(0)?.substringAfter("T")?.take(5) ?: "18:15"
                val todayRain = dailyRain?.optInt(0, hourlyList.firstOrNull()?.rainChance ?: 10) ?: 10

                val aqiCurrent = aqiJson?.optJSONObject("current")
                val usAqi = aqiCurrent?.optInt("us_aqi", 68) ?: 68
                val pm25 = aqiCurrent?.optDouble("pm2_5", 19.4) ?: 19.4
                val pm10 = aqiCurrent?.optDouble("pm10", 34.2) ?: 34.2

                WeatherData(
                    locationNameEn = locationNameEn,
                    locationNameMr = locationNameMr,
                    tempC = tempC,
                    feelsLikeC = feelsLikeC,
                    humidity = humidity,
                    windKmh = windKmh,
                    rainChance = todayRain,
                    weatherCode = weatherCode,
                    sunrise = sunrise,
                    sunset = sunset,
                    aqi = usAqi,
                    pm25 = pm25,
                    pm10 = pm10,
                    hourly = hourlyList,
                    daily = dailyList,
                    fetchedAtMillis = System.currentTimeMillis()
                )
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun fetchForecastJson(lat: Double, lon: Double): JSONObject? {
        val url = "https://api.open-meteo.com/v1/forecast" +
            "?latitude=$lat&longitude=$lon" +
            "&current=temperature_2m,relative_humidity_2m,apparent_temperature,weather_code,wind_speed_10m" +
            "&hourly=temperature_2m,weather_code,precipitation_probability" +
            "&daily=weather_code,temperature_2m_max,temperature_2m_min,sunrise,sunset,precipitation_probability_max" +
            "&timezone=Asia%2FKolkata"
        return fetchJson(url)
    }

    private fun fetchAqiJson(lat: Double, lon: Double): JSONObject? {
        val url = "https://air-quality-api.open-meteo.com/v1/air-quality" +
            "?latitude=$lat&longitude=$lon" +
            "&current=pm10,pm2_5,us_aqi"
        return fetchJson(url)
    }

    private fun fetchJson(url: String): JSONObject? {
        return try {
            val req = Request.Builder().url(url).get().build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return null
                val body = resp.body?.string().orEmpty()
                if (body.isBlank()) null else JSONObject(body)
            }
        } catch (_: Exception) {
            null
        }
    }

    companion object {
        fun weatherEmoji(code: Int): String = when (code) {
            0 -> "☀️"
            1, 2 -> "🌤️"
            3 -> "☁️"
            45, 48 -> "🌫️"
            51, 53, 55, 61, 63, 65, 80, 81, 82 -> "🌧️"
            95, 96, 99 -> "⛈️"
            else -> "🌤️"
        }

        fun weatherLabel(code: Int, isMarathi: Boolean): String = when (code) {
            0 -> if (isMarathi) "स्वच्छ आकाश" else "Clear Sky"
            1, 2 -> if (isMarathi) "अंशतः ढगाळ" else "Partly Cloudy"
            3 -> if (isMarathi) "ढगाळ" else "Overcast"
            45, 48 -> if (isMarathi) "धुके" else "Misty"
            51, 53, 55, 61, 63, 65, 80, 81, 82 -> if (isMarathi) "पाऊस" else "Rainy"
            95, 96, 99 -> if (isMarathi) "वादळी पाऊस" else "Thunderstorm"
            else -> if (isMarathi) "सुखद हवामान" else "Pleasant"
        }

        fun aqiTip(aqi: Int, isMarathi: Boolean): String = when {
            aqi <= 50 -> if (isMarathi) "हवा एकदम मस्त आहे, फिरायला जा! 🌿" else "crispy clean air, touch grass bestie 🌿"
            aqi <= 100 -> if (isMarathi) "हवा ठीकठाक आहे, आरामात बाहेर पडा ✨" else "air is chill, good for an FC Road walk ✨"
            aqi <= 150 -> if (isMarathi) "धूळ थोडी जास्त आहे, काळजी घ्या 😷" else "a lil dusty out there, mask up if biking 😷"
            else -> if (isMarathi) "मास्क नक्की वापरा, प्रदूषण जास्त आहे 😷🚨" else "mask up bestie 😷 AQI is spicy today"
        }
    }
}
