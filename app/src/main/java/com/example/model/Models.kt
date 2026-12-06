package com.example.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Forest
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.SportsCricket
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.Work
import androidx.compose.ui.graphics.vector.ImageVector

enum class NewsCategory(
    val id: String,
    val labelEn: String,
    val labelMr: String,
    val emoji: String,
    val icon: ImageVector
) {
    ALL("all", "All", "सर्व", "✨", Icons.Rounded.Newspaper),
    PUNE_CITY("pune_city", "Pune City", "पुणे शहर", "🏙️", Icons.Rounded.Apartment),
    PCMC("pcmc", "PCMC", "पिंपरी चिंचवड", "🏭", Icons.Rounded.Apartment),
    RURAL("rural", "Rural", "ग्रामीण", "🌾", Icons.Rounded.Forest),
    TRAFFIC("traffic", "Traffic", "वाहतूक", "🚦", Icons.Rounded.DirectionsCar),
    CRIME("crime", "Crime", "गुन्हेगारी", "🚨", Icons.Rounded.Gavel),
    POLITICS("politics", "Politics", "राजकारण", "🏛️", Icons.Rounded.AccountBalance),
    EDUCATION("education", "Education", "शिक्षण", "🎓", Icons.Rounded.School),
    JOBS("jobs", "Jobs", "नोकरी", "💼", Icons.Rounded.Work),
    SPORTS("sports", "Sports", "क्रीडा", "🏏", Icons.Rounded.SportsCricket),
    EVENTS("events", "Events", "कार्यक्रम", "🎉", Icons.Rounded.Celebration),
    WATER_CUT("water_cut", "Water Cut", "पाणीकपात", "💧", Icons.Rounded.WaterDrop);

    companion object {
        fun fromId(id: String): NewsCategory = entries.firstOrNull { it.id == id } ?: ALL
    }
}

data class PuneArea(
    val id: String,
    val nameEn: String,
    val nameMr: String,
    val lat: Double,
    val lon: Double,
    val zone: String
)

data class NewsArticle(
    val id: String,
    val title: String,
    val description: String,
    val url: String,
    val imageUrl: String?,
    val sourceName: String,
    val publishedAtMillis: Long,
    val areaTagEn: String,
    val areaTagMr: String,
    val category: NewsCategory,
    val language: String, // "en" or "mr"
    val isBookmarked: Boolean = false
) {
    val isBreaking: Boolean
        get() = (System.currentTimeMillis() - publishedAtMillis) <= 60 * 60 * 1000L
}

data class VideoItem(
    val id: String,
    val videoId: String,
    val title: String,
    val channelName: String,
    val thumbnailUrl: String,
    val publishedAtMillis: Long,
    val language: String
)

data class CartoonItem(
    val id: String,
    val titleEn: String,
    val titleMr: String,
    val captionEn: String,
    val captionMr: String,
    val sourceHandle: String,
    val sourceUrl: String,
    val imageUrl: String? = null,
    val localDrawableId: Int? = null,
    val tag: String,
    val publishedAtMillis: Long
)

data class HourlyForecast(
    val timeLabel: String,
    val tempC: Int,
    val weatherCode: Int,
    val rainChance: Int
)

data class DailyForecast(
    val dayLabel: String,
    val minTempC: Int,
    val maxTempC: Int,
    val weatherCode: Int,
    val rainChance: Int
)

data class WeatherData(
    val locationNameEn: String,
    val locationNameMr: String,
    val tempC: Int,
    val feelsLikeC: Int,
    val humidity: Int,
    val windKmh: Int,
    val rainChance: Int,
    val weatherCode: Int,
    val sunrise: String,
    val sunset: String,
    val aqi: Int,
    val pm25: Double,
    val pm10: Double,
    val hourly: List<HourlyForecast>,
    val daily: List<DailyForecast>,
    val fetchedAtMillis: Long
)

data class EmergencyHelpline(
    val number: String,
    val titleEn: String,
    val titleMr: String,
    val emoji: String
)

data class CivicUpdate(
    val titleEn: String,
    val titleMr: String,
    val detailEn: String,
    val detailMr: String,
    val area: String,
    val tag: String,
    val actionUrl: String? = null
)
