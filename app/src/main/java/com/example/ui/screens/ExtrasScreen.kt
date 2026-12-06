package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.l10n.AppLanguage
import com.example.l10n.Localization
import com.example.model.NewsArticle
import com.example.model.NewsCategory
import com.example.service.CivicExtrasProvider
import com.example.ui.components.CleanNewsCard
import com.example.ui.components.MonoLabel
import com.example.ui.components.bouncyClickable
import com.example.ui.theme.LocalMoodPalette

@Composable
fun ExtrasScreen(
    allArticles: List<NewsArticle>,
    appLanguage: AppLanguage,
    dataSaver: Boolean,
    onOpenArticle: (NewsArticle) -> Unit,
    onBack: () -> Unit
) {
    val palette = LocalMoodPalette.current
    val context = LocalContext.current
    val isMarathi = appLanguage == AppLanguage.MARATHI
    val strings = Localization.stringsFor(appLanguage)

    val waterAlerts = allArticles.filter { it.category == NewsCategory.WATER_CUT }.take(4)
    val trafficAlerts = allArticles.filter { it.category == NewsCategory.TRAFFIC }.take(4)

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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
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
                    Text(
                        text = strings.extrasTitle,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            color = palette.textPrimary,
                            fontWeight = FontWeight.ExtraBold
                        )
                    )
                }
            }

            // Emergency Numbers (Tap to call)
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = strings.emergencyNumbers,
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = palette.textPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    CivicExtrasProvider.emergencyHelplines.forEach { helpline ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("emergency_call_${helpline.number}")
                                .bouncyClickable {
                                    try {
                                        context.startActivity(
                                            Intent(Intent.ACTION_DIAL, Uri.parse("tel:${helpline.number}"))
                                        )
                                    } catch (_: Exception) {
                                    }
                                },
                            shape = RoundedCornerShape(24.dp),
                            color = palette.surfaceCard
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 18.dp, vertical = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(helpline.emoji, fontSize = 24.sp)
                                    Column {
                                        Text(
                                            text = if (isMarathi) helpline.titleMr else helpline.titleEn,
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                color = palette.textPrimary,
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                        MonoLabel(text = helpline.number, color = palette.accentSecondary)
                                    }
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = palette.tickerRed.copy(alpha = 0.16f),
                                    modifier = Modifier.size(42.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.Call,
                                            contentDescription = "Call ${helpline.number}",
                                            tint = palette.tickerRed,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Metro & PMPML Links
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = strings.metroPmpml,
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = palette.textPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    CivicExtrasProvider.metroAndTransitLinks.forEach { linkItem ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .bouncyClickable {
                                    linkItem.actionUrl?.let { url ->
                                        try {
                                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                        } catch (_: Exception) {
                                        }
                                    }
                                },
                            shape = RoundedCornerShape(24.dp),
                            color = palette.surfaceCard
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    MonoLabel(text = linkItem.tag, color = palette.accentSecondary)
                                    Text(
                                        text = if (isMarathi) linkItem.titleMr else linkItem.titleEn,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            color = palette.textPrimary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                    Text(
                                        text = if (isMarathi) linkItem.detailMr else linkItem.detailEn,
                                        style = MaterialTheme.typography.bodyMedium.copy(color = palette.textSecondary)
                                    )
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                    contentDescription = linkItem.titleEn,
                                    tint = palette.textSecondary
                                )
                            }
                        }
                    }
                }
            }

            // Events & Festivals
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = strings.eventsFestivals,
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = palette.textPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    CivicExtrasProvider.upcomingEvents.forEach { evt ->
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = palette.surfaceCard,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                MonoLabel(text = "${evt.tag} • ${evt.area}", color = palette.accentSecondary)
                                Text(
                                    text = if (isMarathi) evt.titleMr else evt.titleEn,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        color = palette.textPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Text(
                                    text = if (isMarathi) evt.detailMr else evt.detailEn,
                                    style = MaterialTheme.typography.bodyMedium.copy(color = palette.textSecondary)
                                )
                            }
                        }
                    }
                }
            }

            // Live Water Cut Alerts
            if (waterAlerts.isNotEmpty()) {
                item {
                    Text(
                        text = strings.waterCutAlerts,
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = palette.textPrimary,
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }
                items(waterAlerts, key = { "w_${it.id}" }) { article ->
                    CleanNewsCard(
                        article = article,
                        isMarathi = isMarathi,
                        dataSaver = dataSaver,
                        onClick = { onOpenArticle(article) },
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }
            }

            // Live Traffic Alerts
            if (trafficAlerts.isNotEmpty()) {
                item {
                    Text(
                        text = strings.trafficClosures,
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = palette.textPrimary,
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }
                items(trafficAlerts, key = { "t_${it.id}" }) { article ->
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
