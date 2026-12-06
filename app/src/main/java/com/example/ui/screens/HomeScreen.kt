package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import kotlin.math.absoluteValue
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import com.example.data.UserPrefs
import com.example.l10n.AppLanguage
import com.example.l10n.Localization
import com.example.model.CartoonItem
import com.example.model.NewsArticle
import com.example.model.NewsCategory
import com.example.model.VideoItem
import com.example.model.WeatherData
import com.example.service.WeatherService
import com.example.ui.components.ArticleImageOrPlaceholder
import com.example.ui.components.CleanNewsCard
import com.example.ui.components.MonoLabel
import com.example.ui.components.ShimmerBlock
import com.example.ui.components.bouncyClickable
import com.example.ui.components.formatTimeAgo
import com.example.ui.theme.LocalMoodPalette

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    prefs: UserPrefs,
    articles: List<NewsArticle>,
    allArticles: List<NewsArticle>,
    selectedCategory: NewsCategory,
    weather: WeatherData?,
    videos: List<VideoItem>,
    cartoons: List<CartoonItem>,
    isRefreshing: Boolean,
    isOffline: Boolean,
    lastUpdatedMillis: Long,
    onRefresh: () -> Unit,
    onSelectCategory: (NewsCategory) -> Unit,
    onOpenArticle: (NewsArticle) -> Unit,
    onOpenWeatherTab: () -> Unit,
    onOpenVideo: (VideoItem) -> Unit,
    onOpenCartoons: () -> Unit,
    onOpenExtras: () -> Unit,
    onOpenBookmarks: () -> Unit
) {
    val palette = LocalMoodPalette.current
    val isMarathi = prefs.appLanguage == AppLanguage.MARATHI
    val strings = Localization.stringsFor(prefs.appLanguage)

    val top5 = allArticles.take(5)
    val breakingNews = allArticles.filter { it.isBreaking }.take(8)
    val updatedLabel = if (lastUpdatedMillis == 0L) {
        strings.swipeDownHint
    } else {
        "${strings.swipeDownHint} • ${formatTimeAgo(lastUpdatedMillis, isMarathi)}"
    }

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxSize()
                    .testTag("home_feed_list"),
                contentPadding = PaddingValues(bottom = 112.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // 1. Greeting + Monospace subtitle + quick chips
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .windowInsetsPadding(WindowInsets.statusBars)
                            .padding(start = 20.dp, end = 20.dp, top = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            MonoLabel(text = updatedLabel)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                QuickHeaderPill(
                                    label = "🎭",
                                    onClick = onOpenCartoons,
                                    tag = "home_cartoons_pill"
                                )
                                QuickHeaderPill(
                                    label = "🚦",
                                    onClick = onOpenExtras,
                                    tag = "home_extras_pill"
                                )
                                Surface(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .testTag("home_bookmarks_btn")
                                        .bouncyClickable(onClick = onOpenBookmarks),
                                    shape = CircleShape,
                                    color = palette.surfaceCard
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.Bookmark,
                                            contentDescription = strings.bookmarksTitle,
                                            tint = palette.accentSecondary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Text(
                            text = Localization.greetingForHour(prefs.userName, prefs.appLanguage),
                            style = MaterialTheme.typography.displaySmall.copy(
                                color = palette.textPrimary,
                                fontWeight = FontWeight.ExtraBold
                            )
                        )
                        MonoLabel(text = strings.homeSubtitle)
                    }
                }

                // Offline banner
                if (isOffline) {
                    item {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
                            shape = RoundedCornerShape(20.dp),
                            color = palette.surfaceElevated
                        ) {
                            Text(
                                text = strings.offlineBanner,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = palette.accentSecondary
                                ),
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                            )
                        }
                    }
                }

                // 2. Weather + AQI cards side by side
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Weather card
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(106.dp)
                                .testTag("home_weather_card")
                                .bouncyClickable(onClick = onOpenWeatherTab),
                            shape = RoundedCornerShape(28.dp),
                            color = palette.surfaceCard
                        ) {
                            if (weather == null) {
                                ShimmerBlock(modifier = Modifier.fillMaxSize())
                            } else {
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
                                        Text(
                                            text = "${weather.tempC}°C",
                                            style = MaterialTheme.typography.headlineMedium.copy(
                                                color = palette.textPrimary,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        )
                                        Text(
                                            text = WeatherService.weatherEmoji(weather.weatherCode),
                                            fontSize = 24.sp
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = if (isMarathi) weather.locationNameMr else weather.locationNameEn,
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                color = palette.textPrimary
                                            ),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        MonoLabel(
                                            text = WeatherService.weatherLabel(weather.weatherCode, isMarathi)
                                        )
                                    }
                                }
                            }
                        }

                        // AQI card
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(106.dp)
                                .testTag("home_aqi_card")
                                .bouncyClickable(onClick = onOpenWeatherTab),
                            shape = RoundedCornerShape(28.dp),
                            color = palette.surfaceCard
                        ) {
                            if (weather == null) {
                                ShimmerBlock(modifier = Modifier.fillMaxSize())
                            } else {
                                val aqiColor = when {
                                    weather.aqi <= 50 -> Color(0xFF22C55E)
                                    weather.aqi <= 100 -> Color(0xFFEAB308)
                                    weather.aqi <= 150 -> Color(0xFFF97316)
                                    else -> Color(0xFFEF4444)
                                }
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
                                        Text(
                                            text = "AQI ${weather.aqi}",
                                            style = MaterialTheme.typography.titleLarge.copy(
                                                color = aqiColor,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        )
                                        Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .clip(CircleShape)
                                                .background(aqiColor)
                                        )
                                    }
                                    Text(
                                        text = WeatherService.aqiTip(weather.aqi, isMarathi),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = palette.textSecondary
                                        ),
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                // 3. Top 5 in Pune swipeable big image cards
                if (top5.isNotEmpty()) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(
                                text = strings.top5Title,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    color = palette.textPrimary,
                                    fontWeight = FontWeight.Bold
                                ),
                                modifier = Modifier.padding(horizontal = 20.dp)
                            )

                            val pagerState = rememberPagerState(pageCount = { top5.size })
                            HorizontalPager(
                                state = pagerState,
                                contentPadding = PaddingValues(horizontal = 20.dp),
                                pageSpacing = 14.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) { page ->
                                val item = top5[page]
                                val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction).absoluteValue.coerceIn(0f, 1f)
                                TopFiveHeroCard(
                                    article = item,
                                    rank = page + 1,
                                    isMarathi = isMarathi,
                                    dataSaver = prefs.dataSaver,
                                    onClick = { onOpenArticle(item) },
                                    modifier = Modifier.graphicsLayer {
                                        val s = 1f - (pageOffset * 0.055f)
                                        scaleX = s
                                        scaleY = s
                                        alpha = 1f - (pageOffset * 0.28f)
                                    }
                                )
                            }

                            // Smooth expanding capsule page indicator
                            if (top5.size > 1) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    repeat(top5.size) { idx ->
                                        val isCurrent = pagerState.currentPage == idx
                                        val dotWidth by animateDpAsState(
                                            targetValue = if (isCurrent) 22.dp else 7.dp,
                                            animationSpec = tween(250),
                                            label = "pager_dot_w"
                                        )
                                        val dotColor by animateColorAsState(
                                            targetValue = if (isCurrent) palette.accentSecondary else palette.divider,
                                            animationSpec = tween(250),
                                            label = "pager_dot_c"
                                        )
                                        Box(
                                            modifier = Modifier
                                                .padding(horizontal = 3.dp)
                                                .height(6.dp)
                                                .width(dotWidth)
                                                .clip(CircleShape)
                                                .background(dotColor)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 4. Red breaking ticker (news from last 1 hour)
                if (breakingNews.isNotEmpty()) {
                    item {
                        BreakingTickerRow(
                            label = strings.breakingLabel,
                            items = breakingNews,
                            onOpenArticle = onOpenArticle
                        )
                    }
                }

                // 5. Category chips
                item {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(NewsCategory.entries) { category ->
                            val selected = category == selectedCategory
                            val chipBg by animateColorAsState(
                                targetValue = if (selected) palette.accent else palette.surfaceCard,
                                animationSpec = tween(200),
                                label = "chip_bg"
                            )
                            val chipFg by animateColorAsState(
                                targetValue = if (selected) palette.onAccent else palette.textPrimary,
                                animationSpec = tween(200),
                                label = "chip_fg"
                            )
                            Surface(
                                modifier = Modifier
                                    .testTag("category_chip_${category.id}")
                                    .bouncyClickable { onSelectCategory(category) },
                                shape = CircleShape,
                                color = chipBg
                            ) {
                                Text(
                                    text = "${category.emoji} ${if (isMarathi) category.labelMr else category.labelEn}",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        color = chipFg,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                }

                // 6. News feed or Shimmer / Empty state
                if (articles.isEmpty() && isRefreshing) {
                    items(4) {
                        ShimmerBlock(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(250.dp)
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
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text("☕", fontSize = 36.sp)
                                Text(
                                    text = strings.emptyNewsTitle,
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        color = palette.textPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                MonoLabel(text = strings.emptyNewsSub)
                                Surface(
                                    modifier = Modifier.bouncyClickable(onClick = onRefresh),
                                    shape = CircleShape,
                                    color = palette.accent
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Refresh,
                                            contentDescription = strings.retry,
                                            tint = palette.onAccent,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = strings.retry,
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                color = palette.onAccent
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    items(articles, key = { it.id }) { article ->
                        CleanNewsCard(
                            article = article,
                            isMarathi = isMarathi,
                            dataSaver = prefs.dataSaver,
                            onClick = { onOpenArticle(article) },
                            modifier = Modifier.padding(horizontal = 20.dp)
                        )
                    }
                }

                // 7. Pune Videos horizontal row
                if (!prefs.dataSaver && videos.isNotEmpty()) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(
                                text = strings.puneVideosTitle,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    color = palette.textPrimary,
                                    fontWeight = FontWeight.Bold
                                ),
                                modifier = Modifier.padding(horizontal = 20.dp)
                            )
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 20.dp),
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                items(videos, key = { it.id }) { video ->
                                    VideoPreviewCard(
                                        video = video,
                                        isMarathi = isMarathi,
                                        onClick = { onOpenVideo(video) }
                                    )
                                }
                            }
                        }
                    }
                }

                // 8. Cartoons & Satire preview row
                if (cartoons.isNotEmpty()) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = strings.cartoonsTitle,
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            color = palette.textPrimary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                    MonoLabel(text = strings.cartoonsSubtitle)
                                }
                                Surface(
                                    modifier = Modifier
                                        .testTag("home_see_all_cartoons")
                                        .bouncyClickable(onClick = onOpenCartoons),
                                    shape = CircleShape,
                                    color = palette.surfaceElevated
                                ) {
                                    Text(
                                        text = "Open →",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = palette.accentSecondary,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }

                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 20.dp),
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                items(cartoons.take(5), key = { it.id }) { cartoon ->
                                    Surface(
                                        modifier = Modifier
                                            .width(230.dp)
                                            .bouncyClickable(onClick = onOpenCartoons),
                                        shape = RoundedCornerShape(24.dp),
                                        color = palette.surfaceCard
                                    ) {
                                        Column {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(140.dp)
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
                                                        modifier = Modifier.fillMaxSize()
                                                    )
                                                }
                                            }
                                            Column(
                                                modifier = Modifier.padding(12.dp),
                                                verticalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Text(
                                                    text = if (isMarathi) cartoon.titleMr else cartoon.titleEn,
                                                    style = MaterialTheme.typography.labelLarge.copy(
                                                        color = palette.textPrimary,
                                                        fontWeight = FontWeight.Bold
                                                    ),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                MonoLabel(text = cartoon.sourceHandle)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 9. End footer
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        MonoLabel(text = strings.allCaughtUp)
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickHeaderPill(label: String, onClick: () -> Unit, tag: String) {
    val palette = LocalMoodPalette.current
    Surface(
        modifier = Modifier
            .size(36.dp)
            .testTag(tag)
            .bouncyClickable(onClick = onClick),
        shape = CircleShape,
        color = palette.surfaceCard
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(label, fontSize = 16.sp)
        }
    }
}

@Composable
private fun TopFiveHeroCard(
    article: NewsArticle,
    rank: Int,
    isMarathi: Boolean,
    dataSaver: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalMoodPalette.current
    val hasRealImage = !article.imageUrl.isNullOrBlank() && !dataSaver

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(235.dp)
            .bouncyClickable(onClick = onClick),
        shape = RoundedCornerShape(28.dp),
        color = palette.surfaceCard,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (hasRealImage) {
                SubcomposeAsyncImage(
                    model = article.imageUrl,
                    contentDescription = article.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                    loading = {
                        ShimmerBlock(modifier = Modifier.fillMaxSize(), cornerRadius = 0.dp)
                    }
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.15f),
                                    Color.Black.copy(alpha = 0.88f)
                                )
                            )
                        )
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    palette.accent.copy(alpha = 0.12f),
                                    palette.surfaceElevated,
                                    palette.surfaceCard
                                )
                            )
                        )
                )
            }

            // Top Rank & Area pill
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(palette.accentSecondary)
                        .padding(horizontal = 12.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = "#$rank",
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = Color.Black,
                            fontWeight = FontWeight.ExtraBold
                        )
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.65f))
                        .padding(horizontal = 12.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = if (isMarathi) article.areaTagMr else article.areaTagEn,
                        style = MaterialTheme.typography.labelSmall.copy(color = Color.White)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = article.title,
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                MonoLabel(
                    text = "${article.sourceName} • ${formatTimeAgo(article.publishedAtMillis, isMarathi)}",
                    color = Color(0xFFD4D4D8)
                )
            }
        }
    }
}

@Composable
private fun BreakingTickerRow(
    label: String,
    items: List<NewsArticle>,
    onOpenArticle: (NewsArticle) -> Unit
) {
    val palette = LocalMoodPalette.current
    val pulseTransition = rememberInfiniteTransition(label = "breaking_dot")
    val dotAlpha by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.25f,
        animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
        label = "dot_alpha"
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        shape = RoundedCornerShape(22.dp),
        color = palette.tickerRed.copy(alpha = 0.14f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .clip(CircleShape)
                    .background(palette.tickerRed)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .alpha(dotAlpha)
                        .clip(CircleShape)
                        .background(Color.White)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                )
            }

            items.forEach { item ->
                Text(
                    text = "• ${item.title}",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = palette.textPrimary,
                        fontWeight = FontWeight.SemiBold
                    ),
                    maxLines = 1,
                    modifier = Modifier.bouncyClickable { onOpenArticle(item) }
                )
            }
        }
    }
}

@Composable
private fun VideoPreviewCard(
    video: VideoItem,
    isMarathi: Boolean,
    onClick: () -> Unit
) {
    val palette = LocalMoodPalette.current
    Surface(
        modifier = Modifier
            .width(240.dp)
            .bouncyClickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        color = palette.surfaceCard
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(135.dp)
            ) {
                SubcomposeAsyncImage(
                    model = video.thumbnailUrl,
                    contentDescription = video.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.72f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = video.title,
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = video.title,
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = palette.textPrimary,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                MonoLabel(
                    text = "${video.channelName} • ${formatTimeAgo(video.publishedAtMillis, isMarathi)}"
                )
            }
        }
    }
}
