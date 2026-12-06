package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.config.PunePulseConfig
import com.example.l10n.AppLanguage
import com.example.l10n.Localization
import com.example.model.NewsArticle
import com.example.model.PuneArea
import com.example.model.WeatherData
import com.example.service.WeatherService
import com.example.ui.components.CleanNewsCard
import com.example.ui.components.MonoLabel
import com.example.ui.components.ShimmerBlock
import com.example.ui.components.bouncyClickable
import com.example.ui.theme.LocalMoodPalette
import com.google.android.gms.location.LocationServices

@Composable
fun AreasScreen(
    pinnedAreaId: String,
    appLanguage: AppLanguage,
    onSelectArea: (PuneArea) -> Unit,
    onPinArea: (PuneArea) -> Unit
) {
    val palette = LocalMoodPalette.current
    val isMarathi = appLanguage == AppLanguage.MARATHI
    val strings = Localization.stringsFor(appLanguage)
    var zoneFilter by remember { mutableStateOf("All") }

    val areas = remember(zoneFilter) {
        if (zoneFilter == "All") PunePulseConfig.PUNE_AREAS
        else PunePulseConfig.PUNE_AREAS.filter { it.zone == zoneFilter }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 156.dp),
            modifier = Modifier
                .widthIn(max = 840.dp)
                .fillMaxSize()
                .testTag("areas_grid"),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, bottom = 112.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(top = 16.dp, bottom = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = strings.areasTitle,
                        style = MaterialTheme.typography.displaySmall.copy(
                            color = palette.textPrimary,
                            fontWeight = FontWeight.ExtraBold
                        )
                    )
                    MonoLabel(text = strings.areasSubtitle)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(listOf("All", "City", "PCMC", "Rural")) { zone ->
                            val selected = zoneFilter == zone
                            Surface(
                                modifier = Modifier.bouncyClickable { zoneFilter = zone },
                                shape = CircleShape,
                                color = if (selected) palette.accent else palette.surfaceCard
                            ) {
                                Text(
                                    text = zone,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        color = if (selected) palette.onAccent else palette.textPrimary
                                    ),
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }

            items(areas, key = { it.id }) { area ->
                val isPinned = area.id == pinnedAreaId
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(118.dp)
                        .testTag("area_card_${area.id}")
                        .bouncyClickable { onSelectArea(area) },
                    shape = RoundedCornerShape(28.dp),
                    color = if (isPinned) palette.surfaceElevated else palette.surfaceCard
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(palette.pillBackground)
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = if (isPinned) strings.pinnedBadge else area.zone,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = if (isPinned) palette.accentSecondary else palette.textSecondary,
                                        fontSize = 10.sp
                                    )
                                )
                            }

                            Surface(
                                modifier = Modifier
                                    .size(34.dp)
                                    .bouncyClickable { onPinArea(area) },
                                shape = CircleShape,
                                color = if (isPinned) palette.accentSecondary else palette.pillBackground
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.PushPin,
                                        contentDescription = strings.pinMyArea,
                                        tint = if (isPinned) Color.Black else palette.textSecondary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }

                        Column {
                            Text(
                                text = if (isMarathi) area.nameMr else area.nameEn,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = palette.textPrimary,
                                    fontWeight = FontWeight.Bold
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            MonoLabel(
                                text = if (isMarathi) area.nameEn else area.nameMr,
                                color = palette.textSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AreaDetailFeedScreen(
    area: PuneArea,
    articles: List<NewsArticle>,
    isPinned: Boolean,
    appLanguage: AppLanguage,
    dataSaver: Boolean,
    isRefreshing: Boolean,
    onPinArea: () -> Unit,
    onOpenArticle: (NewsArticle) -> Unit,
    onBack: () -> Unit
) {
    val palette = LocalMoodPalette.current
    val isMarathi = appLanguage == AppLanguage.MARATHI
    val strings = Localization.stringsFor(appLanguage)

    BackHandler(onBack = onBack)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            modifier = Modifier
                                .size(48.dp)
                                .bouncyClickable(onClick = onBack),
                            shape = CircleShape,
                            color = palette.surfaceCard
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Back",
                                    tint = palette.textPrimary
                                )
                            }
                        }
                        Column {
                            Text(
                                text = if (isMarathi) area.nameMr else area.nameEn,
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    color = palette.textPrimary,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            )
                            MonoLabel(text = area.zone)
                        }
                    }

                    Surface(
                        modifier = Modifier.bouncyClickable(onClick = onPinArea),
                        shape = CircleShape,
                        color = if (isPinned) palette.accentSecondary else palette.surfaceCard
                    ) {
                        Text(
                            text = if (isPinned) "📍 ${strings.pinnedBadge}" else strings.pinMyArea,
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = if (isPinned) Color.Black else palette.textPrimary,
                                fontWeight = FontWeight.Bold
                            ),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        )
                    }
                }
            }

            if (articles.isEmpty() && isRefreshing) {
                items(3) {
                    ShimmerBlock(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(230.dp)
                            .padding(horizontal = 20.dp)
                    )
                }
            } else if (articles.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        shape = RoundedCornerShape(28.dp),
                        color = palette.surfaceCard
                    ) {
                        Column(
                            modifier = Modifier.padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("📍", fontSize = 34.sp)
                            Text(
                                text = strings.emptyNewsTitle,
                                style = MaterialTheme.typography.titleLarge.copy(color = palette.textPrimary)
                            )
                        }
                    }
                }
            } else {
                items(articles, key = { it.id }) { article ->
                    CleanNewsCard(
                        article = article,
                        isMarathi = isMarathi,
                        dataSaver = dataSaver,
                        onClick = { onOpenArticle(article) },
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }
            }
        }
    }
}

@SuppressLint("MissingPermission")
@Composable
fun WeatherScreen(
    weather: WeatherData?,
    appLanguage: AppLanguage,
    onSelectArea: (PuneArea) -> Unit,
    onUseGpsCoordinates: (Double, Double) -> Unit
) {
    val palette = LocalMoodPalette.current
    val context = LocalContext.current
    val isMarathi = appLanguage == AppLanguage.MARATHI
    val strings = Localization.stringsFor(appLanguage)
    var showAreaPicker by remember { mutableStateOf(false) }

    val fusedClient = remember { LocationServices.getFusedLocationProviderClient(context) }

    val locationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            try {
                fusedClient.lastLocation.addOnSuccessListener { loc ->
                    if (loc != null) {
                        onUseGpsCoordinates(loc.latitude, loc.longitude)
                    }
                }
            } catch (_: SecurityException) {
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize()
                .testTag("weather_screen_list"),
            contentPadding = PaddingValues(bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(start = 20.dp, end = 20.dp, top = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = strings.weatherTitle,
                        style = MaterialTheme.typography.displaySmall.copy(
                            color = palette.textPrimary,
                            fontWeight = FontWeight.ExtraBold
                        )
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Surface(
                            modifier = Modifier
                                .testTag("weather_gps_btn")
                                .bouncyClickable {
                                    val hasPerm = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (hasPerm) {
                                        fusedClient.lastLocation.addOnSuccessListener { loc ->
                                            if (loc != null) onUseGpsCoordinates(loc.latitude, loc.longitude)
                                        }
                                    } else {
                                        locationLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                                    }
                                },
                            shape = CircleShape,
                            color = palette.surfaceCard
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocationOn,
                                    contentDescription = strings.useGps,
                                    tint = palette.accentSecondary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = strings.useGps,
                                    style = MaterialTheme.typography.labelLarge.copy(color = palette.textPrimary)
                                )
                            }
                        }

                        Surface(
                            modifier = Modifier.bouncyClickable { showAreaPicker = !showAreaPicker },
                            shape = CircleShape,
                            color = palette.surfaceCard
                        ) {
                            Text(
                                text = "📍 ${strings.pickArea}",
                                style = MaterialTheme.typography.labelLarge.copy(color = palette.textPrimary),
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                            )
                        }
                    }

                    if (showAreaPicker) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(PunePulseConfig.PUNE_AREAS, key = { it.id }) { area ->
                                Surface(
                                    modifier = Modifier.bouncyClickable {
                                        onSelectArea(area)
                                        showAreaPicker = false
                                    },
                                    shape = CircleShape,
                                    color = palette.surfaceElevated
                                ) {
                                    Text(
                                        text = if (isMarathi) area.nameMr else area.nameEn,
                                        style = MaterialTheme.typography.labelLarge.copy(color = palette.textPrimary),
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (weather == null) {
                items(3) {
                    ShimmerBlock(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(170.dp)
                            .padding(horizontal = 20.dp)
                    )
                }
            } else {
                // Hero Weather Card
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        shape = RoundedCornerShape(28.dp),
                        color = palette.surfaceCard
                    ) {
                        Column(
                            modifier = Modifier.padding(22.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    MonoLabel(
                                        text = if (isMarathi) weather.locationNameMr else weather.locationNameEn,
                                        color = palette.accentSecondary
                                    )
                                    Text(
                                        text = "${weather.tempC}°C",
                                        style = MaterialTheme.typography.displayLarge.copy(
                                            color = palette.textPrimary,
                                            fontSize = 54.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    )
                                    Text(
                                        text = WeatherService.weatherLabel(weather.weatherCode, isMarathi),
                                        style = MaterialTheme.typography.titleMedium.copy(color = palette.textSecondary)
                                    )
                                }
                                Text(
                                    text = WeatherService.weatherEmoji(weather.weatherCode),
                                    fontSize = 56.sp
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                WeatherMetric(strings.feelsLike, "${weather.feelsLikeC}°")
                                WeatherMetric(strings.humidity, "${weather.humidity}%")
                                WeatherMetric(strings.wind, "${weather.windKmh} km/h")
                                WeatherMetric(strings.rainChance, "${weather.rainChance}%")
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                MonoLabel(text = "🌅 ${strings.sunrise} ${weather.sunrise}")
                                MonoLabel(text = "🌇 ${strings.sunset} ${weather.sunset}")
                            }
                        }
                    }
                }

                // AQI Card
                item {
                    val aqiColor = when {
                        weather.aqi <= 50 -> Color(0xFF22C55E)
                        weather.aqi <= 100 -> Color(0xFFEAB308)
                        weather.aqi <= 150 -> Color(0xFFF97316)
                        else -> Color(0xFFEF4444)
                    }
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        shape = RoundedCornerShape(28.dp),
                        color = palette.surfaceCard
                    ) {
                        Column(
                            modifier = Modifier.padding(22.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            MonoLabel(text = strings.aqiTitle)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${weather.aqi}",
                                    style = MaterialTheme.typography.displayLarge.copy(
                                        color = aqiColor,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                )
                                Column(horizontalAlignment = Alignment.End) {
                                    MonoLabel(text = "PM2.5: ${String.format("%.1f", weather.pm25)} µg/m³")
                                    MonoLabel(text = "PM10: ${String.format("%.1f", weather.pm10)} µg/m³")
                                }
                            }
                            Text(
                                text = WeatherService.aqiTip(weather.aqi, isMarathi),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = palette.textPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }

                // Hourly Forecast
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = strings.hourlyForecast,
                            style = MaterialTheme.typography.titleLarge.copy(
                                color = palette.textPrimary,
                                fontWeight = FontWeight.Bold
                            ),
                            modifier = Modifier.padding(horizontal = 20.dp)
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(weather.hourly) { hr ->
                                Surface(
                                    shape = RoundedCornerShape(22.dp),
                                    color = palette.surfaceCard,
                                    modifier = Modifier.width(78.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        MonoLabel(text = hr.timeLabel)
                                        Text(WeatherService.weatherEmoji(hr.weatherCode), fontSize = 22.sp)
                                        Text(
                                            text = "${hr.tempC}°",
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                color = palette.textPrimary,
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                        MonoLabel(text = "${hr.rainChance}%", color = palette.accentSecondary)
                                    }
                                }
                            }
                        }
                    }
                }

                // 7-day Forecast
                item {
                    Column(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = strings.sevenDayForecast,
                            style = MaterialTheme.typography.titleLarge.copy(
                                color = palette.textPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Surface(
                            shape = RoundedCornerShape(28.dp),
                            color = palette.surfaceCard
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                weather.daily.forEach { day ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = day.dayLabel,
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                color = palette.textPrimary,
                                                fontWeight = FontWeight.SemiBold
                                            ),
                                            modifier = Modifier.width(64.dp)
                                        )
                                        Text(WeatherService.weatherEmoji(day.weatherCode), fontSize = 20.sp)
                                        MonoLabel(text = "💧${day.rainChance}%")
                                        Text(
                                            text = "${day.minTempC}° / ${day.maxTempC}°",
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                color = palette.textPrimary,
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WeatherMetric(label: String, value: String) {
    val palette = LocalMoodPalette.current
    Column(horizontalAlignment = Alignment.Start) {
        MonoLabel(text = label)
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(
                color = palette.textPrimary,
                fontWeight = FontWeight.Bold
            )
        )
    }
}
