package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.l10n.AppLanguage
import com.example.l10n.Localization
import com.example.model.NewsArticle
import com.example.ui.components.CleanNewsCard
import com.example.ui.components.MonoLabel
import com.example.ui.components.bouncyClickable
import com.example.ui.theme.LocalMoodPalette

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SearchScreen(
    allArticles: List<NewsArticle>,
    appLanguage: AppLanguage,
    dataSaver: Boolean,
    onOpenArticle: (NewsArticle) -> Unit
) {
    val palette = LocalMoodPalette.current
    val isMarathi = appLanguage == AppLanguage.MARATHI
    val strings = Localization.stringsFor(appLanguage)
    var query by remember { mutableStateOf("") }

    val quickChips = remember(isMarathi) {
        if (isMarathi) {
            listOf("पुणे मेट्रो", "कोथरूड", "हिंजवडी", "पाणीकपात", "ट्रॅफिक", "बारामती", "शिवाजीनगर")
        } else {
            listOf("Metro", "Kothrud", "Hinjewadi", "Water Cut", "Traffic", "PCMC", "Baramati", "SPPU")
        }
    }

    val results = remember(query, allArticles) {
        val q = query.trim().lowercase()
        if (q.isBlank()) allArticles.take(15)
        else allArticles.filter {
            it.title.lowercase().contains(q) ||
                it.description.lowercase().contains(q) ||
                it.areaTagEn.lowercase().contains(q) ||
                it.areaTagMr.contains(q) ||
                it.sourceName.lowercase().contains(q)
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
                .fillMaxSize(),
            contentPadding = PaddingValues(bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(start = 20.dp, end = 20.dp, top = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = strings.navSearch,
                        style = MaterialTheme.typography.displaySmall.copy(
                            color = palette.textPrimary,
                            fontWeight = FontWeight.ExtraBold
                        )
                    )
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = {
                            Text(strings.searchHint, color = palette.textSecondary)
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = strings.navSearch,
                                tint = palette.accentSecondary
                            )
                        },
                        trailingIcon = {
                            if (query.isNotEmpty()) {
                                IconButton(onClick = { query = "" }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Clear,
                                        contentDescription = "Clear",
                                        tint = palette.textSecondary
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(24.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = palette.surfaceCard,
                            unfocusedContainerColor = palette.surfaceCard,
                            focusedTextColor = palette.textPrimary,
                            unfocusedTextColor = palette.textPrimary,
                            focusedBorderColor = palette.accentSecondary,
                            unfocusedBorderColor = Color.Transparent
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("search_input")
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        quickChips.forEach { chip ->
                            Surface(
                                modifier = Modifier.bouncyClickable { query = chip },
                                shape = CircleShape,
                                color = palette.surfaceCard
                            ) {
                                Text(
                                    text = "#$chip",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = palette.accentSecondary
                                    ),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (results.isEmpty()) {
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
                            Text("🔍", fontSize = 36.sp)
                            Text(
                                text = strings.searchEmptyTitle,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    color = palette.textPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            MonoLabel(text = strings.searchEmptySub)
                        }
                    }
                }
            } else {
                items(results, key = { it.id }) { article ->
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

@Composable
fun BookmarksScreen(
    bookmarks: List<NewsArticle>,
    appLanguage: AppLanguage,
    dataSaver: Boolean,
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
                        text = strings.bookmarksTitle,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            color = palette.textPrimary,
                            fontWeight = FontWeight.ExtraBold
                        )
                    )
                }
            }

            if (bookmarks.isEmpty()) {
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
                            Text("🔖", fontSize = 36.sp)
                            Text(
                                text = strings.noBookmarks,
                                style = MaterialTheme.typography.bodyLarge.copy(color = palette.textSecondary)
                            )
                        }
                    }
                }
            } else {
                items(bookmarks, key = { it.id }) { article ->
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
