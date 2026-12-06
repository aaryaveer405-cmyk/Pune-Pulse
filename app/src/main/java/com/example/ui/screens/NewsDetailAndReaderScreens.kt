package com.example.ui.screens

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.SubcomposeAsyncImage
import com.example.ui.components.ShimmerBlock
import com.example.l10n.AppLanguage
import com.example.l10n.Localization
import com.example.model.NewsArticle
import com.example.model.VideoItem
import com.example.ui.components.ArticleImageOrPlaceholder
import com.example.ui.components.CleanNewsCard
import com.example.ui.components.MonoLabel
import com.example.ui.components.bouncyClickable
import com.example.ui.components.formatTimeAgo
import com.example.ui.theme.LocalMoodPalette
import com.example.viewmodel.ReaderUiState

@Composable
fun NewsDetailScreen(
    article: NewsArticle,
    moreFromArea: List<NewsArticle>,
    appLanguage: AppLanguage,
    dataSaver: Boolean,
    onBack: () -> Unit,
    onToggleBookmark: (NewsArticle) -> Unit,
    onReadInApp: (NewsArticle) -> Unit,
    onOpenArticle: (NewsArticle) -> Unit,
    onStartReading: () -> Unit,
    onStopReading: () -> Unit
) {
    val palette = LocalMoodPalette.current
    val context = LocalContext.current
    val isMarathi = appLanguage == AppLanguage.MARATHI
    val strings = Localization.stringsFor(appLanguage)
    val areaLabel = if (isMarathi) article.areaTagMr else article.areaTagEn

    BackHandler(onBack = onBack)

    DisposableEffect(article.id) {
        onStartReading()
        onDispose { onStopReading() }
    }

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
            // Top bar
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("detail_back_btn")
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

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Surface(
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("detail_bookmark_btn")
                                .bouncyClickable { onToggleBookmark(article) },
                            shape = CircleShape,
                            color = palette.surfaceCard
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (article.isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                    contentDescription = "Bookmark",
                                    tint = if (article.isBookmarked) palette.accentSecondary else palette.textPrimary
                                )
                            }
                        }

                        Surface(
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("detail_share_btn")
                                .bouncyClickable {
                                    shareToWhatsAppOrChooser(
                                        context = context,
                                        text = "${article.title}\n\n${article.sourceName} • Pune Pulse\n${article.url}"
                                    )
                                },
                            shape = CircleShape,
                            color = palette.surfaceCard
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Share,
                                    contentDescription = strings.shareToWhatsApp,
                                    tint = palette.textPrimary
                                )
                            }
                        }
                    }
                }
            }

            // Big hero image (only if authentic article image is available)
            if (!dataSaver && !article.imageUrl.isNullOrBlank()) {
                item {
                    SubcomposeAsyncImage(
                        model = article.imageUrl,
                        contentDescription = article.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(250.dp)
                            .padding(horizontal = 16.dp)
                            .clip(RoundedCornerShape(28.dp)),
                        loading = {
                            ShimmerBlock(modifier = Modifier.fillMaxSize(), cornerRadius = 28.dp)
                        }
                    )
                }
            }

            // Tags + Headline + Summary + Credit + Read in App CTA
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TagPill(text = areaLabel, highlight = true)
                        TagPill(text = if (article.language == "mr") "मराठी" else "EN")
                        TagPill(text = formatTimeAgo(article.publishedAtMillis, isMarathi))
                    }

                    Text(
                        text = article.title,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            color = palette.textPrimary,
                            fontWeight = FontWeight.ExtraBold
                        )
                    )

                    MonoLabel(
                        text = "${strings.creditPrefix} ${article.sourceName}",
                        color = palette.accentSecondary
                    )

                    if (article.description.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = palette.surfaceCard
                        ) {
                            Text(
                                text = article.description,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    color = palette.textSecondary
                                ),
                                maxLines = 4,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(18.dp)
                            )
                        }
                    }

                    // Primary CTA: opens INSIDE our app!
                    Button(
                        onClick = { onReadInApp(article) },
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.accent,
                            contentColor = palette.onAccent
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(58.dp)
                            .testTag("read_full_story_btn")
                    ) {
                        Text(
                            text = strings.readFullStory,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }

            // More from area
            if (moreFromArea.isNotEmpty()) {
                item {
                    Text(
                        text = "${strings.moreFromArea} $areaLabel",
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = palette.textPrimary,
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 10.dp)
                    )
                }

                items(moreFromArea, key = { it.id }) { related ->
                    CleanNewsCard(
                        article = related,
                        isMarathi = isMarathi,
                        dataSaver = dataSaver,
                        onClick = { onOpenArticle(related) },
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun TagPill(text: String, highlight: Boolean = false) {
    val palette = LocalMoodPalette.current
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(if (highlight) palette.accentSecondary.copy(alpha = 0.18f) else palette.surfaceCard)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                color = if (highlight) palette.accentSecondary else palette.textSecondary,
                fontWeight = FontWeight.Bold
            )
        )
    }
}

/**
 * In-app article viewer: renders full article INSIDE the app (clean Reader view + embedded WebView),
 * plus a small optional chip in the top bar if the user chooses to open the external website.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun InAppArticleReaderScreen(
    article: NewsArticle,
    readerState: ReaderUiState,
    appLanguage: AppLanguage,
    onToggleWebView: (Boolean) -> Unit,
    onBack: () -> Unit
) {
    val palette = LocalMoodPalette.current
    val context = LocalContext.current
    val strings = Localization.stringsFor(appLanguage)

    BackHandler(onBack = onBack)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        // Sleek top bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = palette.textPrimary
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = article.sourceName,
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = palette.textPrimary,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    MonoLabel(
                        text = "In-app reader",
                        color = palette.accentSecondary
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Toggle Reader vs Embedded In-App WebView
                Surface(
                    modifier = Modifier.bouncyClickable { onToggleWebView(!readerState.showWebView) },
                    shape = CircleShape,
                    color = palette.surfaceCard
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Language,
                            contentDescription = "Switch view",
                            tint = palette.accentSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (readerState.showWebView) "Reader" else "Web",
                            style = MaterialTheme.typography.labelSmall.copy(color = palette.textPrimary)
                        )
                    }
                }

                // Small optional button to open original site externally if user explicitly clicks it
                Surface(
                    modifier = Modifier
                        .testTag("reader_open_external_btn")
                        .bouncyClickable {
                            try {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(article.url)))
                            } catch (_: Exception) {
                            }
                        },
                    shape = CircleShape,
                    color = palette.surfaceCard
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = strings.openInBrowser,
                            style = MaterialTheme.typography.labelSmall.copy(color = palette.textSecondary)
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = strings.openInBrowser,
                            tint = palette.textSecondary,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }

        if (readerState.showWebView) {
            var loadingPage by remember { mutableStateOf(true) }
            Box(modifier = Modifier.fillMaxSize()) {
                AndroidView(
                    factory = { ctx ->
                        WebView(ctx).apply {
                            settings.javaScriptEnabled = true
                            settings.domStorageEnabled = true
                            webViewClient = object : WebViewClient() {
                                override fun shouldOverrideUrlLoading(
                                    view: WebView?,
                                    request: WebResourceRequest?
                                ): Boolean = false

                                override fun onPageFinished(view: WebView?, url: String?) {
                                    loadingPage = false
                                }
                            }
                            webChromeClient = WebChromeClient()
                            loadUrl(article.url)
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
                if (loadingPage) {
                    CircularProgressIndicator(
                        color = palette.accentSecondary,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }
        } else if (readerState.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CircularProgressIndicator(color = palette.accentSecondary)
                    MonoLabel(text = "Loading story inside Pune Pulse...")
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 700.dp)
                    .fillMaxSize()
                    .align(Alignment.CenterHorizontally),
                contentPadding = PaddingValues(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    ArticleImageOrPlaceholder(
                        imageUrl = article.imageUrl,
                        category = article.category,
                        contentDescription = article.title,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .clip(RoundedCornerShape(24.dp))
                    )
                }
                item {
                    Text(
                        text = article.title,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            color = palette.textPrimary,
                            fontWeight = FontWeight.ExtraBold
                        )
                    )
                }
                item {
                    MonoLabel(
                        text = "${strings.creditPrefix} ${article.sourceName}",
                        color = palette.accentSecondary
                    )
                }
                items(readerState.paragraphs) { para ->
                    Text(
                        text = para,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            color = palette.textPrimary.copy(alpha = 0.92f),
                            lineHeight = 26.sp
                        )
                    )
                }
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .bouncyClickable { onToggleWebView(true) },
                        shape = RoundedCornerShape(24.dp),
                        color = palette.surfaceCard
                    ) {
                        Text(
                            text = "Switch to embedded source view inside app →",
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = palette.accentSecondary
                            ),
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun InAppVideoPlayerScreen(
    video: VideoItem,
    onBack: () -> Unit
) {
    val palette = LocalMoodPalette.current
    BackHandler(onBack = onBack)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = video.title,
                    style = MaterialTheme.typography.titleMedium.copy(color = Color.White),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                MonoLabel(text = video.channelName, color = palette.accentSecondary)
            }
        }

        AndroidView(
            factory = { ctx ->
                WebView(ctx).apply {
                    settings.javaScriptEnabled = true
                    settings.mediaPlaybackRequiresUserGesture = false
                    webChromeClient = WebChromeClient()
                    webViewClient = WebViewClient()
                    loadUrl("https://www.youtube.com/embed/${video.videoId}?autoplay=1&playsinline=1")
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        )
    }
}

fun shareToWhatsAppOrChooser(context: android.content.Context, text: String) {
    val waIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        setPackage("com.whatsapp")
        putExtra(Intent.EXTRA_TEXT, text)
    }
    try {
        context.startActivity(waIntent)
    } catch (_: Exception) {
        val fallback = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(fallback, "Share via"))
    }
}
