package com.example.ui.screens

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.TheaterComedy
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import com.example.config.PunePulseConfig
import com.example.data.UserPrefs
import com.example.l10n.AppLanguage
import com.example.l10n.Localization
import com.example.l10n.NewsLanguageFilter
import com.example.service.QrAndGalleryHelper
import com.example.ui.components.MonoLabel
import com.example.ui.components.bouncyClickable
import com.example.ui.theme.AppMood
import com.example.ui.theme.LocalMoodPalette
import com.example.ui.theme.MoodPalettes
import kotlinx.coroutines.delay

@Composable
fun ProfileScreen(
    prefs: UserPrefs,
    bookmarksCount: Int,
    onOpenMeetDev: () -> Unit,
    onOpenDonate: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenCartoons: () -> Unit,
    onOpenExtras: () -> Unit
) {
    val palette = LocalMoodPalette.current
    val strings = Localization.stringsFor(prefs.appLanguage)
    var showStatsDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }

    val hours = prefs.totalReadingSeconds / 3600L
    val mins = (prefs.totalReadingSeconds % 3600L) / 60L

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
                .testTag("profile_list"),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. "Hello again, {name}!" + monospace subtitle
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(top = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "${strings.helloAgain} ${prefs.userName}!",
                        style = MaterialTheme.typography.displaySmall.copy(
                            color = palette.textPrimary,
                            fontWeight = FontWeight.ExtraBold
                        )
                    )
                    MonoLabel(text = strings.profileSubtitle)
                }
            }

            // 2. Big stat card: "{X}h {Y}m" huge numbers, label "total reading time", divider, "View stats >"
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_stats_card")
                        .bouncyClickable { showStatsDialog = true },
                    shape = RoundedCornerShape(28.dp),
                    color = palette.surfaceCard
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "${hours}h ${mins}m",
                            style = MaterialTheme.typography.displayLarge.copy(
                                color = palette.textPrimary,
                                fontSize = 46.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        )
                        MonoLabel(text = strings.totalReadingTime)
                        HorizontalDivider(
                            color = palette.divider,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = strings.viewStats,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = palette.accentSecondary,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            MonoLabel(text = "${prefs.articlesReadCount} stories")
                        }
                    }
                }
            }

            // Quick shortcuts for Bookmarks, Cartoons, Civic Hub
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .bouncyClickable(onClick = onOpenBookmarks),
                        shape = RoundedCornerShape(24.dp),
                        color = palette.surfaceCard
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Bookmark,
                                contentDescription = strings.bookmarksTitle,
                                tint = palette.accentSecondary
                            )
                            Text(
                                text = "$bookmarksCount",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    color = palette.textPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            MonoLabel(text = "Bookmarks")
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .bouncyClickable(onClick = onOpenCartoons),
                        shape = RoundedCornerShape(24.dp),
                        color = palette.surfaceCard
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.TheaterComedy,
                                contentDescription = strings.cartoonsTitle,
                                tint = palette.accentSecondary
                            )
                            Text(
                                text = "Cartoons",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    color = palette.textPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            MonoLabel(text = "Political & Civic")
                        }
                    }
                }
            }

            // 3. "Version & about app" + huge "1.0.0" + pill "About app"
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp),
                    color = palette.surfaceCard
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(22.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            MonoLabel(text = strings.versionAboutApp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = PunePulseConfig.APP_VERSION,
                                style = MaterialTheme.typography.displaySmall.copy(
                                    color = palette.textPrimary,
                                    fontSize = 36.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            )
                        }
                        Surface(
                            modifier = Modifier.bouncyClickable { showAboutDialog = true },
                            shape = CircleShape,
                            color = palette.surfaceElevated
                        ) {
                            Text(
                                text = strings.aboutApp,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = palette.textPrimary,
                                    fontWeight = FontWeight.Bold
                                ),
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            }

            // 4. Small dark circle with 🚩 inside + "meet da dev :3"
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_meet_dev_btn")
                        .bouncyClickable(onClick = onOpenMeetDev),
                    shape = RoundedCornerShape(28.dp),
                    color = palette.surfaceCard
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF0A0A0C)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🚩", fontSize = 22.sp)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.meetDaDev,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    color = palette.textPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            MonoLabel(text = "${PunePulseConfig.DEV_NAME} • Pune")
                        }
                    }
                }
            }

            // 5. Icon + "support the dev ☕"
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_donate_btn")
                        .bouncyClickable(onClick = onOpenDonate),
                    shape = RoundedCornerShape(28.dp),
                    color = palette.surfaceCard
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(palette.accentSecondary.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Coffee,
                                contentDescription = strings.supportTheDev,
                                tint = palette.accentSecondary
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.supportTheDev,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    color = palette.textPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            MonoLabel(text = "UPI • ${PunePulseConfig.UPI_ID}")
                        }
                    }
                }
            }

            // 6. "Settings" title + gear-in-circle card "Open settings"
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = strings.settingsTitle,
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = palette.textPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_open_settings_btn")
                            .bouncyClickable(onClick = onOpenSettings),
                        shape = RoundedCornerShape(28.dp),
                        color = palette.surfaceCard
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(palette.surfaceElevated),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Settings,
                                    contentDescription = strings.openSettings,
                                    tint = palette.textPrimary
                                )
                            }
                            Text(
                                text = strings.openSettings,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    color = palette.textPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }

                    // Civic Hub quick link
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .bouncyClickable(onClick = onOpenExtras),
                        shape = RoundedCornerShape(28.dp),
                        color = palette.surfaceCard
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(palette.surfaceElevated),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("🚦", fontSize = 20.sp)
                            }
                            Text(
                                text = strings.extrasTitle,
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

    if (showStatsDialog) {
        AlertDialog(
            onDismissRequest = { showStatsDialog = false },
            containerColor = palette.surfaceCard,
            title = {
                Text("Reading Stats 📊", color = palette.textPrimary, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Total reading time: ${hours}h ${mins}m (${prefs.totalReadingSeconds % 60}s)",
                        color = palette.textPrimary
                    )
                    Text("Stories opened: ${prefs.articlesReadCount}", color = palette.textSecondary)
                    Text("Saved bookmarks: $bookmarksCount", color = palette.textSecondary)
                    Text("Pinned area: ${prefs.pinnedAreaId}", color = palette.textSecondary)
                }
            },
            confirmButton = {
                TextButton(onClick = { showStatsDialog = false }) {
                    Text("Nice ✨", color = palette.accentSecondary)
                }
            }
        )
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            containerColor = palette.surfaceCard,
            title = {
                Text("Pune Pulse v${PunePulseConfig.APP_VERSION}", color = palette.textPrimary, fontWeight = FontWeight.Bold)
            },
            text = {
                Text(
                    "Fast, bilingual (EN + मराठी) local news, live Open-Meteo weather & AQI, civic updates, videos, and political cartoons for Pune district.\n\nAll preferences stay locally on your device.",
                    color = palette.textSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) {
                    Text("Close", color = palette.accentSecondary)
                }
            }
        )
    }
}

@Composable
fun MeetDaDevScreen(
    appLanguage: AppLanguage,
    onBack: () -> Unit
) {
    val palette = LocalMoodPalette.current
    val context = LocalContext.current
    val strings = Localization.stringsFor(appLanguage)

    BackHandler(onBack = onBack)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Surface(
            modifier = Modifier
                .padding(16.dp)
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

        // Centered Aaryaveer 🚩 with subtle saffron glow behind the flag (NO photo of dev!)
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Aaryaveer ",
                    style = MaterialTheme.typography.displayLarge.copy(
                        color = palette.textPrimary,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 38.sp
                    )
                )
                Box(contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.size(64.dp)) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFFFF7A00).copy(alpha = 0.55f),
                                    Color.Transparent
                                )
                            )
                        )
                    }
                    Text("🚩", fontSize = 34.sp)
                }
            }

            MonoLabel(text = strings.madeInPune)

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = {
                    openUrlInInstagramOrBrowser(context, PunePulseConfig.DEV_INSTAGRAM_URL)
                },
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.accent,
                    contentColor = palette.onAccent
                ),
                modifier = Modifier
                    .height(54.dp)
                    .testTag("meet_dev_ig_btn")
            ) {
                Text(
                    text = strings.followInstagram,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}

@Composable
fun DonateScreen(
    appLanguage: AppLanguage,
    onBack: () -> Unit
) {
    val palette = LocalMoodPalette.current
    val context = LocalContext.current
    val strings = Localization.stringsFor(appLanguage)

    var selectedAmount by remember { mutableStateOf("20") }
    var customAmount by remember { mutableStateOf("") }
    var showFullQr by remember { mutableStateOf(false) }
    var launchedUpi by remember { mutableStateOf(false) }
    var showThankYou by remember { mutableStateOf(false) }

    val activeAmount = customAmount.ifBlank { selectedAmount }
    val upiUri = remember(activeAmount) { QrAndGalleryHelper.buildUpiUri(activeAmount) }
    val qrBitmap = remember(upiUri) { QrAndGalleryHelper.generateQrBitmap(upiUri, 512) }

    // Show thank-you animation after user returns from UPI app
    LaunchedEffect(launchedUpi) {
        if (launchedUpi) {
            delay(1500)
            showThankYou = true
            launchedUpi = false
        }
    }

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
                .widthIn(max = 600.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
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
                        text = strings.donateTitle,
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = palette.textPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }

            if (showThankYou) {
                item {
                    AnimatedVisibility(
                        visible = showThankYou,
                        enter = fadeIn() + scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy))
                    ) {
                        Surface(
                            shape = RoundedCornerShape(28.dp),
                            color = palette.accentSecondary.copy(alpha = 0.16f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Thank you",
                                    tint = palette.accentSecondary,
                                    modifier = Modifier.size(36.dp)
                                )
                                Text(
                                    text = strings.thankYouTitle,
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        color = palette.textPrimary,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                )
                                MonoLabel(text = strings.thankYouSub)
                            }
                        }
                    }
                }
            }

            // QR Card (rounded, tap for fullscreen, save to gallery)
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp),
                    color = palette.surfaceCard
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Surface(
                            modifier = Modifier
                                .size(220.dp)
                                .testTag("donate_qr_image")
                                .bouncyClickable { showFullQr = true },
                            shape = RoundedCornerShape(24.dp),
                            color = Color.White
                        ) {
                            Image(
                                bitmap = qrBitmap.asImageBitmap(),
                                contentDescription = "UPI QR for ${PunePulseConfig.UPI_ID}",
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(14.dp)
                            )
                        }

                        MonoLabel(text = "Tap QR to expand • ₹$activeAmount")

                        Surface(
                            modifier = Modifier
                                .testTag("save_qr_btn")
                                .bouncyClickable {
                                    val ok = QrAndGalleryHelper.saveBitmapToGallery(
                                        context,
                                        qrBitmap,
                                        "pune_pulse_upi_qr_${System.currentTimeMillis()}.png"
                                    )
                                    Toast.makeText(
                                        context,
                                        if (ok) strings.qrSavedMsg else "Could not save QR",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                },
                            shape = CircleShape,
                            color = palette.surfaceElevated
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Download,
                                    contentDescription = strings.saveQr,
                                    tint = palette.accentSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = strings.saveQr,
                                    style = MaterialTheme.typography.labelLarge.copy(color = palette.textPrimary)
                                )
                            }
                        }
                    }
                }
            }

            // Holder & UPI ID copy card
            item {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = palette.surfaceCard,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            MonoLabel(text = "${strings.holderLabel}: ${PunePulseConfig.UPI_HOLDER_NAME}")
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = PunePulseConfig.UPI_ID,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    color = palette.textPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                        Surface(
                            modifier = Modifier.bouncyClickable {
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                cm.setPrimaryClip(ClipData.newPlainText("UPI ID", PunePulseConfig.UPI_ID))
                                Toast.makeText(context, strings.copiedMsg, Toast.LENGTH_SHORT).show()
                            },
                            shape = CircleShape,
                            color = palette.surfaceElevated
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ContentCopy,
                                    contentDescription = strings.copyUpi,
                                    tint = palette.accentSecondary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = strings.copyUpi,
                                    style = MaterialTheme.typography.labelLarge.copy(color = palette.textPrimary)
                                )
                            }
                        }
                    }
                }
            }

            // Amount pills: ₹10 / ₹20 / ₹50 / ₹100 / custom
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(listOf("10", "20", "50", "100")) { amt ->
                            val selected = customAmount.isBlank() && selectedAmount == amt
                            Surface(
                                modifier = Modifier.bouncyClickable {
                                    selectedAmount = amt
                                    customAmount = ""
                                },
                                shape = CircleShape,
                                color = if (selected) palette.accentSecondary else palette.surfaceCard
                            ) {
                                Text(
                                    text = "₹$amt",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        color = if (selected) Color.Black else palette.textPrimary,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = customAmount,
                        onValueChange = { input ->
                            if (input.all { it.isDigit() } && input.length <= 5) customAmount = input
                        },
                        placeholder = { Text(strings.customAmount, color = palette.textSecondary) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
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
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Pay Now UPI Intent Button
            item {
                Button(
                    onClick = {
                        launchedUpi = true
                        try {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(upiUri)))
                        } catch (_: Exception) {
                            Toast.makeText(
                                context,
                                "No UPI app found — scan or save QR above!",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.accent,
                        contentColor = palette.onAccent
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .testTag("donate_pay_now_btn")
                ) {
                    Text(
                        text = "${strings.payNow} ₹$activeAmount",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }

    if (showFullQr) {
        Dialog(onDismissRequest = { showFullQr = false }) {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = Color.White,
                modifier = Modifier
                    .size(320.dp)
                    .bouncyClickable { showFullQr = false }
            ) {
                Image(
                    bitmap = qrBitmap.asImageBitmap(),
                    contentDescription = "Full QR",
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp)
                )
            }
        }
    }
}

@Composable
fun SettingsScreen(
    prefs: UserPrefs,
    onSetNewsLanguage: (NewsLanguageFilter) -> Unit,
    onSetAppLanguage: (AppLanguage) -> Unit,
    onSetMood: (AppMood) -> Unit,
    onSetName: (String) -> Unit,
    onSetSplashGreeting: (Boolean) -> Unit,
    onSetTextSizeScale: (Float) -> Unit,
    onSetPinnedArea: (String) -> Unit,
    onSetDataSaver: (Boolean) -> Unit,
    onSetBreakingNotif: (Boolean) -> Unit,
    onSetDailyDigest: (Boolean) -> Unit,
    onClearCache: () -> Unit,
    onResetApp: () -> Unit,
    onBack: () -> Unit
) {
    val palette = LocalMoodPalette.current
    val context = LocalContext.current
    val isMarathi = prefs.appLanguage == AppLanguage.MARATHI
    val strings = Localization.stringsFor(prefs.appLanguage)

    var showEditName by remember { mutableStateOf(false) }
    var showAreaPicker by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }

    val notifLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ -> }

    fun ensureNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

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
                .fillMaxSize()
                .testTag("settings_list"),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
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
                        text = strings.settingsTitle,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            color = palette.textPrimary,
                            fontWeight = FontWeight.ExtraBold
                        )
                    )
                }
            }

            // News language
            item {
                SettingsGroupCard(title = strings.newsLangSetting) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NewsLanguageFilter.entries.forEach { filter ->
                            val selected = prefs.newsLanguage == filter
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .bouncyClickable { onSetNewsLanguage(filter) },
                                shape = CircleShape,
                                color = if (selected) palette.accent else palette.surfaceElevated
                            ) {
                                Text(
                                    text = if (isMarathi) filter.labelMr else filter.labelEn,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = if (selected) palette.onAccent else palette.textPrimary,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            // App UI language
            item {
                SettingsGroupCard(title = strings.appLangSetting) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        AppLanguage.entries.forEach { lang ->
                            val selected = prefs.appLanguage == lang
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("settings_app_lang_${lang.code}")
                                    .bouncyClickable { onSetAppLanguage(lang) },
                                shape = CircleShape,
                                color = if (selected) palette.accent else palette.surfaceElevated
                            ) {
                                Text(
                                    text = lang.label,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        color = if (selected) palette.onAccent else palette.textPrimary,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 12.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Change Mood
            item {
                SettingsGroupCard(title = strings.changeMoodSetting) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(AppMood.entries) { mood ->
                            val selected = prefs.mood == mood
                            val mp = MoodPalettes.forMood(mood)
                            Surface(
                                modifier = Modifier
                                    .testTag("settings_mood_${mood.id}")
                                    .bouncyClickable { onSetMood(mood) },
                                shape = RoundedCornerShape(20.dp),
                                color = mp.surfaceCard,
                                border = if (selected) androidx.compose.foundation.BorderStroke(2.dp, mp.accentSecondary) else null
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(mood.emoji, fontSize = 18.sp)
                                    Text(
                                        text = if (isMarathi) mood.labelMr else mood.labelEn,
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            color = mp.textPrimary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Edit Name & My Area
            item {
                SettingsGroupCard(title = "Personal") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .bouncyClickable { showEditName = true }
                            .padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(strings.editNameSetting, color = palette.textPrimary)
                        MonoLabel(text = "${prefs.userName} ✏️", color = palette.accentSecondary)
                    }
                    HorizontalDivider(color = palette.divider, modifier = Modifier.padding(vertical = 8.dp))
                    val areaObj = PunePulseConfig.PUNE_AREAS.firstOrNull { it.id == prefs.pinnedAreaId }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .bouncyClickable { showAreaPicker = true }
                            .padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(strings.myAreaSetting, color = palette.textPrimary)
                        MonoLabel(
                            text = if (isMarathi) areaObj?.nameMr ?: "पुणे" else areaObj?.nameEn ?: "Pune",
                            color = palette.accentSecondary
                        )
                    }
                }
            }

            // Toggles + Text Size
            item {
                SettingsGroupCard(title = "Display & Alerts") {
                    SettingSwitchRow(
                        title = strings.splashGreetingToggle,
                        checked = prefs.splashGreetingEnabled,
                        onCheckedChange = onSetSplashGreeting
                    )
                    HorizontalDivider(color = palette.divider, modifier = Modifier.padding(vertical = 6.dp))
                    SettingSwitchRow(
                        title = strings.dataSaverSetting,
                        checked = prefs.dataSaver,
                        onCheckedChange = onSetDataSaver
                    )
                    HorizontalDivider(color = palette.divider, modifier = Modifier.padding(vertical = 6.dp))
                    SettingSwitchRow(
                        title = strings.breakingNotifSetting,
                        checked = prefs.breakingNotifications,
                        onCheckedChange = {
                            if (it) ensureNotificationPermission()
                            onSetBreakingNotif(it)
                        }
                    )
                    HorizontalDivider(color = palette.divider, modifier = Modifier.padding(vertical = 6.dp))
                    SettingSwitchRow(
                        title = strings.dailyDigestSetting,
                        checked = prefs.dailyDigestNotifications,
                        onCheckedChange = {
                            if (it) ensureNotificationPermission()
                            onSetDailyDigest(it)
                        }
                    )
                    HorizontalDivider(color = palette.divider, modifier = Modifier.padding(vertical = 8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(strings.textSizeSetting, color = palette.textPrimary)
                        MonoLabel(text = "${(prefs.textSizeScale * 100).toInt()}%")
                    }
                    Slider(
                        value = prefs.textSizeScale,
                        onValueChange = onSetTextSizeScale,
                        valueRange = 0.85f..1.25f,
                        colors = SliderDefaults.colors(
                            thumbColor = palette.accentSecondary,
                            activeTrackColor = palette.accentSecondary
                        )
                    )
                }
            }

            // Clear Cache, Share App, Privacy Policy, Reset App
            item {
                SettingsGroupCard(title = "App") {
                    SettingsActionRow(
                        icon = Icons.Rounded.Palette,
                        title = strings.clearCacheSetting,
                        onClick = {
                            onClearCache()
                            Toast.makeText(context, strings.cacheCleared, Toast.LENGTH_SHORT).show()
                        }
                    )
                    HorizontalDivider(color = palette.divider, modifier = Modifier.padding(vertical = 6.dp))
                    SettingsActionRow(
                        icon = Icons.Rounded.Share,
                        title = strings.shareAppSetting,
                        onClick = {
                            shareToWhatsAppOrChooser(
                                context,
                                "Check out Pune Pulse — fast bilingual Pune news, weather, AQI & political cartoons! 🚩✨"
                            )
                        }
                    )
                    HorizontalDivider(color = palette.divider, modifier = Modifier.padding(vertical = 6.dp))
                    SettingsActionRow(
                        icon = Icons.Rounded.PrivacyTip,
                        title = strings.privacyPolicySetting,
                        onClick = { showPrivacyDialog = true }
                    )
                    HorizontalDivider(color = palette.divider, modifier = Modifier.padding(vertical = 6.dp))
                    SettingsActionRow(
                        icon = Icons.Rounded.DeleteForever,
                        title = strings.resetAppSetting,
                        tint = palette.tickerRed,
                        onClick = { showResetConfirm = true }
                    )
                }
            }
        }
    }

    if (showEditName) {
        var draft by remember { mutableStateOf(prefs.userName) }
        AlertDialog(
            onDismissRequest = { showEditName = false },
            containerColor = palette.surfaceCard,
            title = { Text(strings.editNameSetting, color = palette.textPrimary) },
            text = {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { if (it.length <= 24) draft = it },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = palette.textPrimary,
                        unfocusedTextColor = palette.textPrimary,
                        focusedBorderColor = palette.accentSecondary
                    )
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onSetName(draft)
                    showEditName = false
                }) {
                    Text(strings.save, color = palette.accentSecondary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditName = false }) {
                    Text(strings.cancel, color = palette.textSecondary)
                }
            }
        )
    }

    if (showAreaPicker) {
        AlertDialog(
            onDismissRequest = { showAreaPicker = false },
            containerColor = palette.surfaceCard,
            title = { Text(strings.myAreaSetting, color = palette.textPrimary) },
            text = {
                LazyColumn(modifier = Modifier.height(320.dp)) {
                    items(PunePulseConfig.PUNE_AREAS, key = { it.id }) { area ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .bouncyClickable {
                                    onSetPinnedArea(area.id)
                                    showAreaPicker = false
                                }
                                .padding(vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (isMarathi) area.nameMr else area.nameEn,
                                color = palette.textPrimary
                            )
                            MonoLabel(text = area.zone)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAreaPicker = false }) {
                    Text(strings.cancel, color = palette.accentSecondary)
                }
            }
        )
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            containerColor = palette.surfaceCard,
            title = { Text(strings.privacyPolicySetting, color = palette.textPrimary) },
            text = {
                Text(
                    "Pune Pulse stores your name, age, language, mood, bookmarks, and reading stats strictly on your device. Nothing is uploaded to any external server. Location (when granted) is used solely to query Open-Meteo weather for your neighborhood.",
                    color = palette.textSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = { showPrivacyDialog = false }) {
                    Text("Got it", color = palette.accentSecondary)
                }
            }
        )
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            containerColor = palette.surfaceCard,
            title = { Text(strings.resetConfirmTitle, color = palette.textPrimary) },
            text = { Text(strings.resetConfirmBody, color = palette.textSecondary) },
            confirmButton = {
                TextButton(onClick = {
                    showResetConfirm = false
                    onResetApp()
                }) {
                    Text(strings.confirmReset, color = palette.tickerRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text(strings.cancel, color = palette.textSecondary)
                }
            }
        )
    }
}

@Composable
private fun SettingsGroupCard(
    title: String,
    content: @Composable () -> Unit
) {
    val palette = LocalMoodPalette.current
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = palette.surfaceCard,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MonoLabel(text = title, color = palette.accentSecondary)
            content()
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val palette = LocalMoodPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge.copy(color = palette.textPrimary),
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.Black,
                checkedTrackColor = palette.accentSecondary
            )
        )
    }
}

@Composable
private fun SettingsActionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    tint: Color = LocalMoodPalette.current.textPrimary,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .bouncyClickable(onClick = onClick)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(imageVector = icon, contentDescription = title, tint = tint, modifier = Modifier.size(20.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge.copy(color = tint)
        )
    }
}
