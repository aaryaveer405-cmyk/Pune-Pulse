package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.SubcomposeAsyncImage
import com.example.config.PunePulseConfig
import com.example.l10n.AppLanguage
import com.example.l10n.Localization
import com.example.model.CartoonItem
import com.example.ui.components.MonoLabel
import com.example.ui.components.ShimmerBlock
import com.example.ui.components.bouncyClickable
import com.example.ui.components.formatTimeAgo
import com.example.ui.theme.LocalMoodPalette

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun CartoonsScreen(
    cartoons: List<CartoonItem>,
    appLanguage: AppLanguage,
    isRefreshing: Boolean = false,
    onRefresh: () -> Unit = {},
    onBack: () -> Unit
) {
    val palette = LocalMoodPalette.current
    val context = LocalContext.current
    val isMarathi = appLanguage == AppLanguage.MARATHI
    val strings = Localization.stringsFor(appLanguage)
    var selectedCartoon by remember { mutableStateOf<CartoonItem?>(null) }

    BackHandler(onBack = onBack)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.TopCenter
    ) {
        androidx.compose.material3.pulltorefresh.PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier.fillMaxSize()
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxSize()
                    .testTag("cartoons_list"),
                contentPadding = PaddingValues(bottom = 36.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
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
                                    text = strings.cartoonsTitle,
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        color = palette.textPrimary,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                )
                                MonoLabel(
                                    text = if (isMarathi) "दर १५ मिनिटांनी अपडेट • ताज्या व्यंगचित्रे ⚡" else "Auto-updating every 15m • Satire & Memes ⚡",
                                    color = palette.accentSecondary
                                )
                            }
                        }

                        Surface(
                            modifier = Modifier
                                .size(42.dp)
                                .testTag("refresh_cartoons_btn")
                                .bouncyClickable(onClick = onRefresh),
                            shape = CircleShape,
                            color = palette.surfaceElevated
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = "Refresh cartoons",
                                    tint = palette.accentSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }

            // Instagram Political & Meme Page Links (Shiv Sena & Maharashtra Cartoonists)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    MonoLabel(
                        text = if (isMarathi) "इंस्टाग्राम कार्टून व मीम पेजेस 🚩" else "Instagram political cartoon & meme pages 🚩",
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(PunePulseConfig.CARTOON_INSTAGRAM_PAGES) { igPage ->
                            Surface(
                                modifier = Modifier.bouncyClickable {
                                    openUrlInInstagramOrBrowser(context, igPage.url)
                                },
                                shape = RoundedCornerShape(22.dp),
                                color = palette.surfaceElevated
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text("🚩", fontSize = 16.sp)
                                    Column {
                                        Text(
                                            text = igPage.handle,
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                color = palette.accentSecondary,
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                        Text(
                                            text = if (isMarathi) igPage.displayNameMr else igPage.displayNameEn,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = palette.textSecondary
                                            )
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                        contentDescription = igPage.handle,
                                        tint = palette.textSecondary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Cartoon Cards
            items(cartoons, key = { it.id }) { cartoon ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .bouncyClickable { selectedCartoon = cartoon },
                    shape = RoundedCornerShape(28.dp),
                    color = palette.surfaceCard
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(230.dp)
                                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                        ) {
                            if (cartoon.localDrawableId != null) {
                                Image(
                                    painter = painterResource(id = cartoon.localDrawableId),
                                    contentDescription = cartoon.titleEn,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else if (!cartoon.imageUrl.isNullOrBlank()) {
                                SubcomposeAsyncImage(
                                    model = cartoon.imageUrl,
                                    contentDescription = cartoon.titleEn,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                    loading = { ShimmerBlock(Modifier.fillMaxSize(), 0.dp) }
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .padding(14.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.7f))
                                    .padding(horizontal = 12.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = cartoon.tag,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = palette.accentSecondary,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = if (isMarathi) cartoon.titleMr else cartoon.titleEn,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    color = palette.textPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Text(
                                text = if (isMarathi) cartoon.captionMr else cartoon.captionEn,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = palette.textSecondary
                                )
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                MonoLabel(
                                    text = "${cartoon.sourceHandle} • ${formatTimeAgo(cartoon.publishedAtMillis, isMarathi)}"
                                )
                                IconButton(
                                    onClick = {
                                        shareToWhatsAppOrChooser(
                                            context,
                                            "${if (isMarathi) cartoon.titleMr else cartoon.titleEn}\n${cartoon.sourceUrl}"
                                        )
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Share,
                                        contentDescription = "Share cartoon",
                                        tint = palette.accentSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Full-screen Cartoon Viewer Dialog
    selectedCartoon?.let { item ->
        Dialog(
            onDismissRequest = { selectedCartoon = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.95f))
                    .bouncyClickable { selectedCartoon = null }
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (item.localDrawableId != null) {
                        Image(
                            painter = painterResource(id = item.localDrawableId),
                            contentDescription = item.titleEn,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(24.dp))
                        )
                    } else if (!item.imageUrl.isNullOrBlank()) {
                        SubcomposeAsyncImage(
                            model = item.imageUrl,
                            contentDescription = item.titleEn,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(24.dp))
                        )
                    }
                    Text(
                        text = if (isMarathi) item.titleMr else item.titleEn,
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = if (isMarathi) item.captionMr else item.captionEn,
                        style = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFFD4D4D8))
                    )
                    Surface(
                        modifier = Modifier.bouncyClickable {
                            openUrlInInstagramOrBrowser(context, item.sourceUrl)
                        },
                        shape = CircleShape,
                        color = palette.accentSecondary
                    ) {
                        Text(
                            text = "View source (${item.sourceHandle}) →",
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = Color.Black,
                                fontWeight = FontWeight.Bold
                            ),
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        }
    }
}
}

fun openUrlInInstagramOrBrowser(context: android.content.Context, url: String) {
    val igIntent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
        setPackage("com.instagram.android")
    }
    try {
        context.startActivity(igIntent)
    } catch (_: Exception) {
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (_: Exception) {
        }
    }
}
