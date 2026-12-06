package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.l10n.AppLanguage
import com.example.l10n.NewsLanguageFilter
import com.example.ui.theme.AppMood
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "pune_pulse_prefs")

data class UserPrefs(
    val onboardingDone: Boolean = false,
    val userName: String = "Punekar",
    val userAge: Int = 21,
    val appLanguage: AppLanguage = AppLanguage.ENGLISH,
    val newsLanguage: NewsLanguageFilter = NewsLanguageFilter.BOTH,
    val mood: AppMood = AppMood.MIDNIGHT,
    val splashGreetingEnabled: Boolean = true,
    val textSizeScale: Float = 1.0f,
    val pinnedAreaId: String = "pune",
    val dataSaver: Boolean = false,
    val breakingNotifications: Boolean = true,
    val dailyDigestNotifications: Boolean = true,
    val totalReadingSeconds: Long = 0L,
    val articlesReadCount: Int = 0
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val USER_NAME = stringPreferencesKey("user_name")
        val USER_AGE = intPreferencesKey("user_age")
        val APP_LANGUAGE = stringPreferencesKey("app_language")
        val NEWS_LANGUAGE = stringPreferencesKey("news_language")
        val MOOD = stringPreferencesKey("mood")
        val SPLASH_GREETING = booleanPreferencesKey("splash_greeting")
        val TEXT_SIZE_SCALE = floatPreferencesKey("text_size_scale")
        val PINNED_AREA_ID = stringPreferencesKey("pinned_area_id")
        val DATA_SAVER = booleanPreferencesKey("data_saver")
        val BREAKING_NOTIF = booleanPreferencesKey("breaking_notif")
        val DAILY_DIGEST = booleanPreferencesKey("daily_digest")
        val TOTAL_READING_SECONDS = longPreferencesKey("total_reading_seconds")
        val ARTICLES_READ_COUNT = intPreferencesKey("articles_read_count")
    }

    val prefsFlow: Flow<UserPrefs> = context.dataStore.data.map { prefs ->
        UserPrefs(
            onboardingDone = prefs[Keys.ONBOARDING_DONE] ?: false,
            userName = prefs[Keys.USER_NAME] ?: "Punekar",
            userAge = prefs[Keys.USER_AGE] ?: 21,
            appLanguage = AppLanguage.fromCode(prefs[Keys.APP_LANGUAGE]),
            newsLanguage = NewsLanguageFilter.fromCode(prefs[Keys.NEWS_LANGUAGE]),
            mood = AppMood.fromId(prefs[Keys.MOOD]),
            splashGreetingEnabled = prefs[Keys.SPLASH_GREETING] ?: true,
            textSizeScale = prefs[Keys.TEXT_SIZE_SCALE] ?: 1.0f,
            pinnedAreaId = prefs[Keys.PINNED_AREA_ID] ?: "pune",
            dataSaver = prefs[Keys.DATA_SAVER] ?: false,
            breakingNotifications = prefs[Keys.BREAKING_NOTIF] ?: true,
            dailyDigestNotifications = prefs[Keys.DAILY_DIGEST] ?: true,
            totalReadingSeconds = prefs[Keys.TOTAL_READING_SECONDS] ?: 0L,
            articlesReadCount = prefs[Keys.ARTICLES_READ_COUNT] ?: 0
        )
    }

    suspend fun completeOnboarding(
        name: String,
        age: Int,
        appLanguage: AppLanguage,
        newsLanguage: NewsLanguageFilter,
        mood: AppMood
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.ONBOARDING_DONE] = true
            prefs[Keys.USER_NAME] = name.trim().ifBlank { "Punekar" }
            prefs[Keys.USER_AGE] = age.coerceIn(5, 100)
            prefs[Keys.APP_LANGUAGE] = appLanguage.code
            prefs[Keys.NEWS_LANGUAGE] = newsLanguage.code
            prefs[Keys.MOOD] = mood.id
        }
    }

    suspend fun updateName(name: String) {
        context.dataStore.edit { it[Keys.USER_NAME] = name.trim().ifBlank { "Punekar" } }
    }

    suspend fun updateMood(mood: AppMood) {
        context.dataStore.edit { it[Keys.MOOD] = mood.id }
    }

    suspend fun updateAppLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.APP_LANGUAGE] = language.code }
    }

    suspend fun updateNewsLanguage(filter: NewsLanguageFilter) {
        context.dataStore.edit { it[Keys.NEWS_LANGUAGE] = filter.code }
    }

    suspend fun updateSplashGreeting(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SPLASH_GREETING] = enabled }
    }

    suspend fun updateTextSizeScale(scale: Float) {
        context.dataStore.edit { it[Keys.TEXT_SIZE_SCALE] = scale.coerceIn(0.85f, 1.3f) }
    }

    suspend fun updatePinnedArea(areaId: String) {
        context.dataStore.edit { it[Keys.PINNED_AREA_ID] = areaId }
    }

    suspend fun updateDataSaver(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DATA_SAVER] = enabled }
    }

    suspend fun updateBreakingNotifications(enabled: Boolean) {
        context.dataStore.edit { it[Keys.BREAKING_NOTIF] = enabled }
    }

    suspend fun updateDailyDigestNotifications(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DAILY_DIGEST] = enabled }
    }

    suspend fun addReadingTime(seconds: Long, incrementArticleCount: Boolean = false) {
        if (seconds <= 0 && !incrementArticleCount) return
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.TOTAL_READING_SECONDS] ?: 0L
            prefs[Keys.TOTAL_READING_SECONDS] = current + seconds
            if (incrementArticleCount) {
                prefs[Keys.ARTICLES_READ_COUNT] = (prefs[Keys.ARTICLES_READ_COUNT] ?: 0) + 1
            }
        }
    }

    suspend fun resetAll() {
        context.dataStore.edit { it.clear() }
    }
}
