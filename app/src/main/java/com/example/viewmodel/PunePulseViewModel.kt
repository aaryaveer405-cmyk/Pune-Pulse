package com.example.viewmodel

import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.config.PunePulseConfig
import com.example.data.CachedArticleEntity
import com.example.data.PreferencesRepository
import com.example.data.PunePulseDatabase
import com.example.data.UserPrefs
import com.example.l10n.AppLanguage
import com.example.l10n.NewsLanguageFilter
import com.example.model.CartoonItem
import com.example.model.NewsArticle
import com.example.model.NewsCategory
import com.example.model.PuneArea
import com.example.model.VideoItem
import com.example.model.WeatherData
import com.example.service.NewsService
import com.example.service.VideoAndCartoonService
import com.example.service.WeatherService
import com.example.ui.theme.AppMood
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class ReaderUiState(
    val isLoading: Boolean = false,
    val title: String = "",
    val paragraphs: List<String> = emptyList(),
    val showWebView: Boolean = false
)

class PunePulseViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = PreferencesRepository(application)
    private val db = PunePulseDatabase.getInstance(application)
    private val articleDao = db.articleDao()
    private val newsService = NewsService()
    private val weatherService = WeatherService()
    private val videoAndCartoonService = VideoAndCartoonService(newsService)

    val userPrefs: StateFlow<UserPrefs> = prefsRepo.prefsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = UserPrefs()
    )

    private val allCachedArticles: StateFlow<List<NewsArticle>> = articleDao.observeAllArticles()
        .map { list -> list.map { it.toModel() } }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val bookmarkedArticles: StateFlow<List<NewsArticle>> = articleDao.observeBookmarks()
        .map { list -> list.map { it.toModel() } }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val _selectedCategory = MutableStateFlow(NewsCategory.ALL)
    val selectedCategory: StateFlow<NewsCategory> = _selectedCategory.asStateFlow()

    private val _selectedAreaFilter = MutableStateFlow<PuneArea?>(null)
    val selectedAreaFilter: StateFlow<PuneArea?> = _selectedAreaFilter.asStateFlow()

    val filteredArticles: StateFlow<List<NewsArticle>> = combine(
        allCachedArticles,
        userPrefs,
        _selectedCategory,
        _selectedAreaFilter
    ) { articles, prefs, category, areaFilter ->
        articles.filter { article ->
            val langOk = when (prefs.newsLanguage) {
                NewsLanguageFilter.ENGLISH -> article.language == "en"
                NewsLanguageFilter.MARATHI -> article.language == "mr"
                NewsLanguageFilter.BOTH -> true
            }
            val catOk = category == NewsCategory.ALL || article.category == category
            val areaOk = areaFilter == null ||
                article.areaTagEn.equals(areaFilter.nameEn, ignoreCase = true) ||
                article.title.contains(areaFilter.nameEn, ignoreCase = true) ||
                article.title.contains(areaFilter.nameMr)
            langOk && catOk && areaOk
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val allArticlesUnfiltered: StateFlow<List<NewsArticle>> = allCachedArticles

    private val _weatherData = MutableStateFlow<WeatherData?>(null)
    val weatherData: StateFlow<WeatherData?> = _weatherData.asStateFlow()

    private val _videos = MutableStateFlow<List<VideoItem>>(emptyList())
    val videos: StateFlow<List<VideoItem>> = _videos.asStateFlow()

    private val _cartoons = MutableStateFlow<List<CartoonItem>>(emptyList())
    val cartoons: StateFlow<List<CartoonItem>> = _cartoons.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _isOffline = MutableStateFlow(false)
    val isOffline: StateFlow<Boolean> = _isOffline.asStateFlow()

    private val _lastUpdatedMillis = MutableStateFlow(0L)
    val lastUpdatedMillis: StateFlow<Long> = _lastUpdatedMillis.asStateFlow()

    private val _readerState = MutableStateFlow(ReaderUiState())
    val readerState: StateFlow<ReaderUiState> = _readerState.asStateFlow()

    private var readingSessionStartMillis: Long = 0L

    init {
        refreshAll(initial = true)
        startPeriodicRefresh()
    }

    private fun startPeriodicRefresh() {
        viewModelScope.launch {
            while (isActive) {
                delay(PunePulseConfig.REFRESH_INTERVAL_MS)
                refreshAll(initial = false)
            }
        }
    }

    fun refreshAll(initial: Boolean = false) {
        viewModelScope.launch {
            _isRefreshing.value = true
            _isOffline.value = !hasNetworkConnection()
            val prefs = userPrefs.value
            val pinnedArea = PunePulseConfig.PUNE_AREAS.firstOrNull { it.id == prefs.pinnedAreaId }
                ?: PunePulseConfig.PUNE_AREAS.first()

            val newsJob = launch {
                val fresh = newsService.fetchAllPuneNews(pinnedArea = pinnedArea)
                if (fresh.isNotEmpty()) {
                    val bookmarkedIds = articleDao.getBookmarkedIds().toSet()
                    val entities = fresh.map { article ->
                        CachedArticleEntity.fromModel(
                            article.copy(isBookmarked = article.id in bookmarkedIds)
                        )
                    }
                    articleDao.upsertAll(entities)
                    _lastUpdatedMillis.value = System.currentTimeMillis()
                    if (!prefs.dataSaver) {
                        enrichMissingImages(fresh.filter { it.imageUrl == null }.take(32))
                    }
                }
            }

            val weatherJob = launch {
                if (_weatherData.value == null || !initial) {
                    val weather = weatherService.fetchWeatherAndAqi(
                        lat = pinnedArea.lat,
                        lon = pinnedArea.lon,
                        locationNameEn = pinnedArea.nameEn,
                        locationNameMr = pinnedArea.nameMr
                    )
                    if (weather != null) _weatherData.value = weather
                }
            }

            val videoJob = launch {
                val vids = videoAndCartoonService.fetchPuneVideos()
                if (vids.isNotEmpty()) _videos.value = vids
            }

            val cartoonJob = launch {
                val cartoonList = videoAndCartoonService.fetchCartoons()
                if (cartoonList.isNotEmpty()) _cartoons.value = cartoonList
            }

            newsJob.join()
            weatherJob.join()
            videoJob.join()
            cartoonJob.join()
            _isRefreshing.value = false
        }
    }

    fun refreshCartoons() {
        viewModelScope.launch {
            _isRefreshing.value = true
            val cartoonList = videoAndCartoonService.fetchCartoons()
            if (cartoonList.isNotEmpty()) {
                _cartoons.value = cartoonList
            }
            _isRefreshing.value = false
        }
    }

    private fun enrichMissingImages(missing: List<NewsArticle>) {
        if (missing.isEmpty()) return
        viewModelScope.launch {
            missing.chunked(5).forEach { batch ->
                batch.map { article ->
                    async {
                        val og = newsService.resolveOgImage(article.url)
                        if (!og.isNullOrBlank()) {
                            articleDao.updateImageUrl(article.id, og)
                        }
                    }
                }.awaitAll()
            }
        }
    }

    fun selectCategory(category: NewsCategory) {
        _selectedCategory.value = category
    }

    fun loadAreaFeed(area: PuneArea) {
        _selectedAreaFilter.value = area
        viewModelScope.launch {
            _isRefreshing.value = true
            val fresh = newsService.fetchAreaSpecificNews(area)
            if (fresh.isNotEmpty()) {
                val bookmarkedIds = articleDao.getBookmarkedIds().toSet()
                articleDao.upsertAll(
                    fresh.map { CachedArticleEntity.fromModel(it.copy(isBookmarked = it.id in bookmarkedIds)) }
                )
                if (!userPrefs.value.dataSaver) {
                    enrichMissingImages(fresh.filter { it.imageUrl == null }.take(10))
                }
            }
            _isRefreshing.value = false
        }
    }

    fun clearAreaFilter() {
        _selectedAreaFilter.value = null
    }

    fun fetchWeatherForArea(area: PuneArea) {
        viewModelScope.launch {
            val data = weatherService.fetchWeatherAndAqi(
                lat = area.lat,
                lon = area.lon,
                locationNameEn = area.nameEn,
                locationNameMr = area.nameMr
            )
            if (data != null) _weatherData.value = data
        }
    }

    fun fetchWeatherForGps(lat: Double, lon: Double) {
        viewModelScope.launch {
            val nearest = PunePulseConfig.PUNE_AREAS.minByOrNull { area ->
                val dLat = area.lat - lat
                val dLon = area.lon - lon
                dLat * dLat + dLon * dLon
            } ?: PunePulseConfig.PUNE_AREAS.first()
            val data = weatherService.fetchWeatherAndAqi(
                lat = lat,
                lon = lon,
                locationNameEn = "${nearest.nameEn} (GPS)",
                locationNameMr = "${nearest.nameMr} (GPS)"
            )
            if (data != null) _weatherData.value = data
        }
    }

    fun toggleBookmark(article: NewsArticle) {
        viewModelScope.launch {
            articleDao.setBookmarked(article.id, !article.isBookmarked)
        }
    }

    fun getArticleById(id: String): NewsArticle? =
        allCachedArticles.value.firstOrNull { it.id == id }

    fun loadReaderContent(article: NewsArticle, startInWebView: Boolean = false) {
        _readerState.value = ReaderUiState(
            isLoading = !startInWebView,
            title = article.title,
            paragraphs = emptyList(),
            showWebView = startInWebView
        )
        if (!startInWebView) {
            viewModelScope.launch {
                val (parsedTitle, paragraphs) = newsService.fetchArticleReaderContent(article.url)
                _readerState.value = ReaderUiState(
                    isLoading = false,
                    title = parsedTitle.ifBlank { article.title },
                    paragraphs = paragraphs,
                    showWebView = paragraphs.isEmpty() // seamlessly fall back to in-app WebView if site blocks HTML parsing
                )
            }
        }
    }

    fun toggleReaderWebView(showWeb: Boolean) {
        _readerState.value = _readerState.value.copy(showWebView = showWeb)
    }

    fun startReadingSession() {
        readingSessionStartMillis = System.currentTimeMillis()
    }

    fun stopReadingSession(countedArticle: Boolean = true) {
        if (readingSessionStartMillis > 0L) {
            val elapsedSec = ((System.currentTimeMillis() - readingSessionStartMillis) / 1000L)
                .coerceIn(2L, 3600L)
            readingSessionStartMillis = 0L
            viewModelScope.launch {
                prefsRepo.addReadingTime(elapsedSec, incrementArticleCount = countedArticle)
            }
        }
    }

    // Settings & Onboarding Actions
    fun completeOnboarding(
        name: String,
        age: Int,
        appLanguage: AppLanguage,
        newsLanguage: NewsLanguageFilter,
        mood: AppMood
    ) {
        viewModelScope.launch {
            prefsRepo.completeOnboarding(name, age, appLanguage, newsLanguage, mood)
        }
    }

    fun setMood(mood: AppMood) = viewModelScope.launch { prefsRepo.updateMood(mood) }
    fun setName(name: String) = viewModelScope.launch { prefsRepo.updateName(name) }
    fun setAppLanguage(lang: AppLanguage) = viewModelScope.launch { prefsRepo.updateAppLanguage(lang) }
    fun setNewsLanguage(filter: NewsLanguageFilter) = viewModelScope.launch { prefsRepo.updateNewsLanguage(filter) }
    fun setSplashGreeting(enabled: Boolean) = viewModelScope.launch { prefsRepo.updateSplashGreeting(enabled) }
    fun setTextSizeScale(scale: Float) = viewModelScope.launch { prefsRepo.updateTextSizeScale(scale) }
    fun setPinnedArea(areaId: String) = viewModelScope.launch {
        prefsRepo.updatePinnedArea(areaId)
        val area = PunePulseConfig.PUNE_AREAS.firstOrNull { it.id == areaId }
        if (area != null) fetchWeatherForArea(area)
    }
    fun setDataSaver(enabled: Boolean) = viewModelScope.launch { prefsRepo.updateDataSaver(enabled) }
    fun setBreakingNotifications(enabled: Boolean) = viewModelScope.launch { prefsRepo.updateBreakingNotifications(enabled) }
    fun setDailyDigestNotifications(enabled: Boolean) = viewModelScope.launch { prefsRepo.updateDailyDigestNotifications(enabled) }

    fun clearCache() = viewModelScope.launch {
        articleDao.clearNonBookmarkedCache()
        refreshAll(initial = false)
    }

    fun resetApp(onDone: () -> Unit) = viewModelScope.launch {
        articleDao.clearAll()
        prefsRepo.resetAll()
        onDone()
    }

    private fun hasNetworkConnection(): Boolean {
        val cm = getApplication<Application>().getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return true
        val net = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(net) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }
}
