package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.l10n.AppLanguage
import com.example.model.NewsArticle
import com.example.model.PuneArea
import com.example.model.VideoItem
import com.example.ui.components.FloatingPillBottomNav
import com.example.ui.components.MainTab
import com.example.ui.components.PuneNavigationRail
import com.example.ui.screens.AreaDetailFeedScreen
import com.example.ui.screens.AreasScreen
import com.example.ui.screens.BookmarksScreen
import com.example.ui.screens.CartoonsScreen
import com.example.ui.screens.DonateScreen
import com.example.ui.screens.ExtrasScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.InAppArticleReaderScreen
import com.example.ui.screens.InAppVideoPlayerScreen
import com.example.ui.screens.MeetDaDevScreen
import com.example.ui.screens.NewsDetailScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.WeatherScreen
import com.example.ui.theme.AppMood
import com.example.ui.theme.LocalMoodPalette
import com.example.ui.theme.PunePulseTheme
import com.example.viewmodel.PunePulseViewModel

sealed interface AppOverlay {
    data class NewsDetail(val articleId: String) : AppOverlay
    data class ArticleReader(val article: NewsArticle) : AppOverlay
    data class VideoPlayer(val video: VideoItem) : AppOverlay
    data object Cartoons : AppOverlay
    data object Bookmarks : AppOverlay
    data class AreaFeed(val area: PuneArea) : AppOverlay
    data object Extras : AppOverlay
    data object MeetDaDev : AppOverlay
    data object Donate : AppOverlay
    data object Settings : AppOverlay
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PunePulseRoot()
        }
    }
}

@Composable
fun PunePulseRoot(viewModel: PunePulseViewModel = viewModel()) {
    val prefs by viewModel.userPrefs.collectAsStateWithLifecycle()
    val filteredArticles by viewModel.filteredArticles.collectAsStateWithLifecycle()
    val allArticles by viewModel.allArticlesUnfiltered.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarkedArticles.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val weather by viewModel.weatherData.collectAsStateWithLifecycle()
    val videos by viewModel.videos.collectAsStateWithLifecycle()
    val cartoons by viewModel.cartoons.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()
    val isOffline by viewModel.isOffline.collectAsStateWithLifecycle()
    val lastUpdatedMillis by viewModel.lastUpdatedMillis.collectAsStateWithLifecycle()
    val readerState by viewModel.readerState.collectAsStateWithLifecycle()

    var splashDone by remember { mutableStateOf(false) }
    var previewMood by remember { mutableStateOf<AppMood?>(null) }
    var currentTab by remember { mutableStateOf(MainTab.HOME) }
    val overlayStack = remember { mutableStateListOf<AppOverlay>() }

    val activeMood = previewMood ?: prefs.mood
    val isMarathi = prefs.appLanguage == AppLanguage.MARATHI

    PunePulseTheme(
        mood = activeMood,
        fontScale = prefs.textSizeScale,
        useDevanagari = isMarathi
    ) {
        val palette = LocalMoodPalette.current

        val rootPhase = when {
            !splashDone -> "splash"
            !prefs.onboardingDone -> "onboarding"
            else -> "main"
        }

        AnimatedContent(
            targetState = rootPhase,
            transitionSpec = {
                fadeIn(tween(420, easing = FastOutSlowInEasing))
                    .togetherWith(fadeOut(tween(320, easing = FastOutSlowInEasing)))
            },
            label = "root_phase"
        ) { phase ->
            when (phase) {
                "splash" -> {
                    SplashScreen(
                        userName = prefs.userName,
                        splashGreetingEnabled = prefs.splashGreetingEnabled,
                        appLanguage = prefs.appLanguage,
                        onFinished = { splashDone = true }
                    )
                }

                "onboarding" -> {
                    OnboardingScreen(
                        onPreviewMood = { previewMood = it },
                        onComplete = { name, age, appLang, newsLang, mood ->
                            previewMood = null
                            viewModel.completeOnboarding(name, age, appLang, newsLang, mood)
                        }
                    )
                }

                else -> {
                val topOverlay = overlayStack.lastOrNull()

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(palette.background)
                ) {
                    if (topOverlay != null) {
                        AnimatedContent(
                            targetState = topOverlay,
                            transitionSpec = {
                                (slideInVertically(tween(260)) { it / 12 } + fadeIn(tween(220)))
                                    .togetherWith(fadeOut(tween(180)))
                            },
                            label = "overlay_nav"
                        ) { overlay ->
                            when (overlay) {
                                is AppOverlay.NewsDetail -> {
                                    val liveArticle = allArticles.firstOrNull { it.id == overlay.articleId }
                                        ?: bookmarks.firstOrNull { it.id == overlay.articleId }
                                    if (liveArticle == null) {
                                        overlayStack.removeLastOrNull()
                                    } else {
                                        val related = allArticles
                                            .filter {
                                                it.id != liveArticle.id &&
                                                    it.areaTagEn.equals(liveArticle.areaTagEn, ignoreCase = true)
                                            }
                                            .take(5)
                                        NewsDetailScreen(
                                            article = liveArticle,
                                            moreFromArea = related,
                                            appLanguage = prefs.appLanguage,
                                            dataSaver = prefs.dataSaver,
                                            onBack = { overlayStack.removeLastOrNull() },
                                            onToggleBookmark = { viewModel.toggleBookmark(it) },
                                            onReadInApp = { art ->
                                                viewModel.loadReaderContent(art, startInWebView = false)
                                                overlayStack.add(AppOverlay.ArticleReader(art))
                                            },
                                            onOpenArticle = { nextArt ->
                                                overlayStack.add(AppOverlay.NewsDetail(nextArt.id))
                                            },
                                            onStartReading = { viewModel.startReadingSession() },
                                            onStopReading = { viewModel.stopReadingSession(countedArticle = true) }
                                        )
                                    }
                                }

                                is AppOverlay.ArticleReader -> {
                                    InAppArticleReaderScreen(
                                        article = overlay.article,
                                        readerState = readerState,
                                        appLanguage = prefs.appLanguage,
                                        onToggleWebView = { viewModel.toggleReaderWebView(it) },
                                        onBack = { overlayStack.removeLastOrNull() }
                                    )
                                }

                                is AppOverlay.VideoPlayer -> {
                                    InAppVideoPlayerScreen(
                                        video = overlay.video,
                                        onBack = { overlayStack.removeLastOrNull() }
                                    )
                                }

                                AppOverlay.Cartoons -> {
                                    CartoonsScreen(
                                        cartoons = cartoons,
                                        appLanguage = prefs.appLanguage,
                                        isRefreshing = isRefreshing,
                                        onRefresh = { viewModel.refreshCartoons() },
                                        onBack = { overlayStack.removeLastOrNull() }
                                    )
                                }

                                AppOverlay.Bookmarks -> {
                                    BookmarksScreen(
                                        bookmarks = bookmarks,
                                        appLanguage = prefs.appLanguage,
                                        dataSaver = prefs.dataSaver,
                                        onOpenArticle = { art ->
                                            overlayStack.add(AppOverlay.NewsDetail(art.id))
                                        },
                                        onBack = { overlayStack.removeLastOrNull() }
                                    )
                                }

                                is AppOverlay.AreaFeed -> {
                                    val areaArticles = allArticles.filter {
                                        it.areaTagEn.equals(overlay.area.nameEn, ignoreCase = true) ||
                                            it.title.contains(overlay.area.nameEn, ignoreCase = true) ||
                                            it.title.contains(overlay.area.nameMr)
                                    }
                                    AreaDetailFeedScreen(
                                        area = overlay.area,
                                        articles = areaArticles,
                                        isPinned = prefs.pinnedAreaId == overlay.area.id,
                                        appLanguage = prefs.appLanguage,
                                        dataSaver = prefs.dataSaver,
                                        isRefreshing = isRefreshing,
                                        onPinArea = { viewModel.setPinnedArea(overlay.area.id) },
                                        onOpenArticle = { art ->
                                            overlayStack.add(AppOverlay.NewsDetail(art.id))
                                        },
                                        onBack = {
                                            viewModel.clearAreaFilter()
                                            overlayStack.removeLastOrNull()
                                        }
                                    )
                                }

                                AppOverlay.Extras -> {
                                    ExtrasScreen(
                                        allArticles = allArticles,
                                        appLanguage = prefs.appLanguage,
                                        dataSaver = prefs.dataSaver,
                                        onOpenArticle = { art ->
                                            overlayStack.add(AppOverlay.NewsDetail(art.id))
                                        },
                                        onBack = { overlayStack.removeLastOrNull() }
                                    )
                                }

                                AppOverlay.MeetDaDev -> {
                                    MeetDaDevScreen(
                                        appLanguage = prefs.appLanguage,
                                        onBack = { overlayStack.removeLastOrNull() }
                                    )
                                }

                                AppOverlay.Donate -> {
                                    DonateScreen(
                                        appLanguage = prefs.appLanguage,
                                        onBack = { overlayStack.removeLastOrNull() }
                                    )
                                }

                                AppOverlay.Settings -> {
                                    SettingsScreen(
                                        prefs = prefs,
                                        onSetNewsLanguage = { viewModel.setNewsLanguage(it) },
                                        onSetAppLanguage = { viewModel.setAppLanguage(it) },
                                        onSetMood = { viewModel.setMood(it) },
                                        onSetName = { viewModel.setName(it) },
                                        onSetSplashGreeting = { viewModel.setSplashGreeting(it) },
                                        onSetTextSizeScale = { viewModel.setTextSizeScale(it) },
                                        onSetPinnedArea = { viewModel.setPinnedArea(it) },
                                        onSetDataSaver = { viewModel.setDataSaver(it) },
                                        onSetBreakingNotif = { viewModel.setBreakingNotifications(it) },
                                        onSetDailyDigest = { viewModel.setDailyDigestNotifications(it) },
                                        onClearCache = { viewModel.clearCache() },
                                        onResetApp = {
                                            viewModel.resetApp {
                                                overlayStack.clear()
                                                currentTab = MainTab.HOME
                                                splashDone = true
                                            }
                                        },
                                        onBack = { overlayStack.removeLastOrNull() }
                                    )
                                }
                            }
                        }
                    } else {
                        val strings = com.example.l10n.Localization.stringsFor(prefs.appLanguage)

                        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                            val useRail = maxWidth >= 600.dp

                            Row(modifier = Modifier.fillMaxSize()) {
                                if (useRail) {
                                    PuneNavigationRail(
                                        currentTab = currentTab,
                                        strings = strings,
                                        onSelectTab = { currentTab = it }
                                    )
                                }

                                Box(modifier = Modifier.weight(1f)) {
                                    AnimatedContent(
                                        targetState = currentTab,
                                        transitionSpec = {
                                            (fadeIn(tween(220, easing = FastOutSlowInEasing)) +
                                                scaleIn(tween(220, easing = FastOutSlowInEasing), initialScale = 0.98f))
                                                .togetherWith(fadeOut(tween(150)))
                                        },
                                        label = "main_tab_transition"
                                    ) { tab ->
                                        when (tab) {
                                            MainTab.HOME -> {
                                                HomeScreen(
                                                    prefs = prefs,
                                                    articles = filteredArticles,
                                                    allArticles = allArticles,
                                                    selectedCategory = selectedCategory,
                                                    weather = weather,
                                                    videos = videos,
                                                    cartoons = cartoons,
                                                    isRefreshing = isRefreshing,
                                                    isOffline = isOffline,
                                                    lastUpdatedMillis = lastUpdatedMillis,
                                                    onRefresh = { viewModel.refreshAll() },
                                                    onSelectCategory = { viewModel.selectCategory(it) },
                                                    onOpenArticle = { art ->
                                                        overlayStack.add(AppOverlay.NewsDetail(art.id))
                                                    },
                                                    onOpenWeatherTab = { currentTab = MainTab.WEATHER },
                                                    onOpenVideo = { vid ->
                                                        overlayStack.add(AppOverlay.VideoPlayer(vid))
                                                    },
                                                    onOpenCartoons = { overlayStack.add(AppOverlay.Cartoons) },
                                                    onOpenExtras = { overlayStack.add(AppOverlay.Extras) },
                                                    onOpenBookmarks = { overlayStack.add(AppOverlay.Bookmarks) }
                                                )
                                            }

                                            MainTab.SEARCH -> {
                                                SearchScreen(
                                                    allArticles = allArticles,
                                                    appLanguage = prefs.appLanguage,
                                                    dataSaver = prefs.dataSaver,
                                                    onOpenArticle = { art ->
                                                        overlayStack.add(AppOverlay.NewsDetail(art.id))
                                                    }
                                                )
                                            }

                                            MainTab.AREAS -> {
                                                AreasScreen(
                                                    pinnedAreaId = prefs.pinnedAreaId,
                                                    appLanguage = prefs.appLanguage,
                                                    onSelectArea = { area ->
                                                        viewModel.loadAreaFeed(area)
                                                        overlayStack.add(AppOverlay.AreaFeed(area))
                                                    },
                                                    onPinArea = { area ->
                                                        viewModel.setPinnedArea(area.id)
                                                    }
                                                )
                                            }

                                            MainTab.WEATHER -> {
                                                WeatherScreen(
                                                    weather = weather,
                                                    appLanguage = prefs.appLanguage,
                                                    onSelectArea = { viewModel.fetchWeatherForArea(it) },
                                                    onUseGpsCoordinates = { lat, lon ->
                                                        viewModel.fetchWeatherForGps(lat, lon)
                                                    }
                                                )
                                            }

                                            MainTab.PROFILE -> {
                                                ProfileScreen(
                                                    prefs = prefs,
                                                    bookmarksCount = bookmarks.size,
                                                    onOpenMeetDev = { overlayStack.add(AppOverlay.MeetDaDev) },
                                                    onOpenDonate = { overlayStack.add(AppOverlay.Donate) },
                                                    onOpenSettings = { overlayStack.add(AppOverlay.Settings) },
                                                    onOpenBookmarks = { overlayStack.add(AppOverlay.Bookmarks) },
                                                    onOpenCartoons = { overlayStack.add(AppOverlay.Cartoons) },
                                                    onOpenExtras = { overlayStack.add(AppOverlay.Extras) }
                                                )
                                            }
                                        }
                                    }

                                    if (!useRail) {
                                        FloatingPillBottomNav(
                                            currentTab = currentTab,
                                            strings = strings,
                                            onSelectTab = { currentTab = it },
                                            modifier = Modifier.align(Alignment.BottomCenter)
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
}


