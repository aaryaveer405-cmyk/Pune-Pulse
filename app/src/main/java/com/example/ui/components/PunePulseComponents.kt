package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import com.example.l10n.AppStrings
import com.example.model.NewsArticle
import com.example.model.NewsCategory
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalMoodPalette

/**
 * Super-smooth Alien-grade spring scale tap modifier with tactile haptic feedback.
 */
fun Modifier.bouncyClickable(
    enabled: Boolean = true,
    onClick: () -> Unit
): Modifier = composed {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.955f else 1f,
        animationSpec = spring(
            dampingRatio = 0.45f,
            stiffness = 450f
        ),
        label = "alien_bouncy_scale"
    )
    val haptic = LocalHapticFeedback.current
    this
        .scale(scale)
        .pointerInput(enabled) {
            if (!enabled) return@pointerInput
            detectTapGestures(
                onPress = {
                    pressed = true
                    tryAwaitRelease()
                    pressed = false
                },
                onTap = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                }
            )
        }
}

@Composable
fun ShimmerBlock(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 28.dp
) {
    val palette = LocalMoodPalette.current
    val transition = rememberInfiniteTransition(label = "shimmer_sweep")
    val shift by transition.animateFloat(
        initialValue = -300f,
        targetValue = 900f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1250, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_offset"
    )
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(
                Brush.linearGradient(
                    colors = listOf(palette.shimmerBase, palette.shimmerHighlight, palette.shimmerBase),
                    start = Offset(shift, 0f),
                    end = Offset(shift + 380f, 380f)
                )
            )
    )
}

@Composable
fun CleanNewsCard(
    article: NewsArticle,
    isMarathi: Boolean,
    dataSaver: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalMoodPalette.current
    val areaLabel = if (isMarathi) article.areaTagMr else article.areaTagEn
    val hasRealImage = !article.imageUrl.isNullOrBlank() && !dataSaver

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("news_card_${article.id}")
            .bouncyClickable(onClick = onClick),
        shape = RoundedCornerShape(28.dp),
        color = palette.surfaceCard,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            if (hasRealImage) {
                SubcomposeAsyncImage(
                    model = article.imageUrl,
                    contentDescription = article.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(188.dp)
                        .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)),
                    loading = {
                        ShimmerBlock(modifier = Modifier.fillMaxSize(), cornerRadius = 0.dp)
                    }
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = article.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = palette.textPrimary
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${article.sourceName} • ${formatTimeAgo(article.publishedAtMillis, isMarathi)}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = palette.textSecondary
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(palette.pillBackground)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = areaLabel,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = palette.accentSecondary,
                                fontSize = 10.sp
                            ),
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ArticleImageOrPlaceholder(
    imageUrl: String?,
    category: NewsCategory,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    if (!imageUrl.isNullOrBlank()) {
        SubcomposeAsyncImage(
            model = imageUrl,
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier,
            loading = {
                ShimmerBlock(modifier = Modifier.fillMaxSize(), cornerRadius = 0.dp)
            }
        )
    }
}

@Composable
fun CategoryIconPlaceholder(
    category: NewsCategory,
    modifier: Modifier = Modifier
) {
    val palette = LocalMoodPalette.current
    Box(
        modifier = modifier.background(
            Brush.linearGradient(
                colors = listOf(palette.surfaceElevated, palette.surfaceCard)
            )
        ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(palette.pillBackground),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = category.icon,
                    contentDescription = category.labelEn,
                    tint = palette.accentSecondary,
                    modifier = Modifier.size(28.dp)
                )
            }
            Text(
                text = "${category.emoji} ${category.labelEn}",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = palette.textSecondary
                )
            )
        }
    }
}

enum class MainTab(
    val route: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("home", Icons.Rounded.Home, Icons.Outlined.Home),
    SEARCH("search", Icons.Rounded.Search, Icons.Outlined.Search),
    AREAS("areas", Icons.Rounded.LocationOn, Icons.Outlined.LocationOn),
    WEATHER("weather", Icons.Rounded.Cloud, Icons.Outlined.Cloud),
    PROFILE("profile", Icons.Rounded.Person, Icons.Outlined.Person)
}

@Composable
fun FloatingPillBottomNav(
    currentTab: MainTab,
    strings: AppStrings,
    onSelectTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalMoodPalette.current
    val haptic = LocalHapticFeedback.current

    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(66.dp),
            shape = CircleShape,
            color = palette.surfaceElevated.copy(alpha = 0.98f),
            tonalElevation = 8.dp,
            shadowElevation = 12.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                MainTab.entries.forEach { tab ->
                    val selected = tab == currentTab
                    val label = when (tab) {
                        MainTab.HOME -> strings.navHome
                        MainTab.SEARCH -> strings.navSearch
                        MainTab.AREAS -> strings.navAreas
                        MainTab.WEATHER -> strings.navWeather
                        MainTab.PROFILE -> strings.navProfile
                    }
                    val pillColor by animateColorAsState(
                        targetValue = if (selected) palette.accent else Color.Transparent,
                        animationSpec = tween(220),
                        label = "nav_pill_bg"
                    )
                    val contentColor by animateColorAsState(
                        targetValue = if (selected) palette.onAccent else palette.textSecondary,
                        animationSpec = tween(220),
                        label = "nav_pill_fg"
                    )

                    Row(
                        modifier = Modifier
                            .testTag("nav_tab_${tab.route}")
                            .clip(CircleShape)
                            .background(pillColor)
                            .animateContentSize(
                                animationSpec = spring(
                                    dampingRatio = 0.72f,
                                    stiffness = 460f
                                )
                            )
                            .bouncyClickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectTab(tab)
                            }
                            .padding(
                                horizontal = if (selected) 14.dp else 12.dp,
                                vertical = 10.dp
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                            contentDescription = label,
                            tint = contentColor,
                            modifier = Modifier.size(22.dp)
                        )
                        AnimatedVisibility(
                            visible = selected,
                            enter = fadeIn(tween(180)) + expandHorizontally(tween(200)),
                            exit = fadeOut(tween(120)) + shrinkHorizontally(tween(160))
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = contentColor,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PuneNavigationRail(
    currentTab: MainTab,
    strings: AppStrings,
    onSelectTab: (MainTab) -> Unit
) {
    val palette = LocalMoodPalette.current
    NavigationRail(
        containerColor = palette.surfaceCard,
        contentColor = palette.textPrimary,
        modifier = Modifier.fillMaxHeight()
    ) {
        Spacer(modifier = Modifier.height(20.dp))
        MainTab.entries.forEach { tab ->
            val selected = tab == currentTab
            val label = when (tab) {
                MainTab.HOME -> strings.navHome
                MainTab.SEARCH -> strings.navSearch
                MainTab.AREAS -> strings.navAreas
                MainTab.WEATHER -> strings.navWeather
                MainTab.PROFILE -> strings.navProfile
            }
            NavigationRailItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = {
                    Icon(
                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                        contentDescription = label
                    )
                },
                label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = palette.onAccent,
                    selectedTextColor = palette.accent,
                    indicatorColor = palette.accent,
                    unselectedIconColor = palette.textSecondary,
                    unselectedTextColor = palette.textSecondary
                )
            )
        }
    }
}

fun formatTimeAgo(timestampMillis: Long, isMarathi: Boolean): String {
    val diffSec = ((System.currentTimeMillis() - timestampMillis) / 1000L).coerceAtLeast(0L)
    return when {
        diffSec < 60 -> if (isMarathi) "आत्ताच" else "just now"
        diffSec < 3600 -> {
            val m = diffSec / 60
            if (isMarathi) "${m}मि पूर्वी" else "${m}m ago"
        }
        diffSec < 86400 -> {
            val h = diffSec / 3600
            if (isMarathi) "${h}ता पूर्वी" else "${h}h ago"
        }
        else -> {
            val d = diffSec / 86400
            if (isMarathi) "${d}दि पूर्वी" else "${d}d ago"
        }
    }
}

@Composable
fun MonoLabel(
    text: String,
    color: Color = LocalMoodPalette.current.textSecondary,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall.copy(
            fontFamily = JetBrainsMonoFontFamily,
            color = color
        ),
        modifier = modifier
    )
}
