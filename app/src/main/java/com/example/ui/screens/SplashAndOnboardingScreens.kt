package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.R

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.l10n.AppLanguage
import com.example.l10n.Localization
import com.example.l10n.NewsLanguageFilter
import com.example.ui.components.MonoLabel
import com.example.ui.components.bouncyClickable
import com.example.ui.theme.AppMood
import com.example.ui.theme.LocalMoodPalette
import com.example.ui.theme.MoodPalettes
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@Composable
fun SplashScreen(
    userName: String,
    splashGreetingEnabled: Boolean,
    appLanguage: AppLanguage,
    onFinished: () -> Unit
) {
    val strings = Localization.stringsFor(appLanguage)
    var animationStarted by remember { mutableStateOf(false) }
    var showGreeting by remember { mutableStateOf(false) }
    var isExiting by remember { mutableStateOf(false) }

    val infiniteTransition = rememberInfiniteTransition(label = "pulse_halo")
    val haloPulse by infiniteTransition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "halo_scale"
    )
    val haloAlpha by infiniteTransition.animateFloat(
        initialValue = 0.40f,
        targetValue = 0.75f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "halo_alpha"
    )

    // Smooth logo entrance scale
    val logoScale by animateFloatAsState(
        targetValue = if (animationStarted) 1f else 0.78f,
        animationSpec = tween(700, easing = FastOutSlowInEasing),
        label = "logo_scale"
    )
    val logoAlpha by animateFloatAsState(
        targetValue = if (animationStarted) 1f else 0f,
        animationSpec = tween(500),
        label = "logo_alpha"
    )
    val contentAlpha by animateFloatAsState(
        targetValue = if (isExiting) 0f else 1f,
        animationSpec = tween(350, easing = FastOutSlowInEasing),
        label = "splash_exit"
    )

    LaunchedEffect(Unit) {
        delay(60)
        animationStarted = true
        delay(400)
        showGreeting = true
        delay(1400)
        isExiting = true
        delay(320)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .graphicsLayer { alpha = contentAlpha },
        contentAlignment = Alignment.Center
    ) {
        // Glowing saffron aura
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFF7A00).copy(alpha = 0.45f * haloAlpha),
                        Color(0xFFFF5500).copy(alpha = 0.18f * haloAlpha),
                        Color.Transparent
                    ),
                    center = center,
                    radius = (size.minDimension * 0.45f) * haloPulse
                )
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(horizontal = 28.dp)
        ) {
            // Ultra neon Pune Pulse crest
            Box(
                modifier = Modifier
                    .size(140.dp)
                    .graphicsLayer {
                        scaleX = logoScale
                        scaleY = logoScale
                        alpha = logoAlpha
                    },
                contentAlignment = Alignment.Center
            ) {
                // Outer subtle neon ring
                Box(
                    modifier = Modifier
                        .size(140.dp)
                        .clip(RoundedCornerShape(32.dp))
                        .background(
                            Brush.sweepGradient(
                                listOf(
                                    Color(0xFFFF7A00).copy(alpha = 0.4f),
                                    Color(0xFFFFB300).copy(alpha = 0.4f),
                                    Color(0xFFFF3D00).copy(alpha = 0.4f),
                                    Color(0xFFFF7A00).copy(alpha = 0.4f)
                                )
                            )
                        )
                )
                Image(
                    painter = painterResource(id = R.drawable.pune_pulse_crest_ultra_1796540255093),
                    contentDescription = "Pune Pulse Emblem",
                    modifier = Modifier
                        .size(134.dp)
                        .clip(RoundedCornerShape(28.dp)),
                    contentScale = ContentScale.Crop
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Main Jai Maharashtra headline
            Text(
                text = strings.splashTitle,
                style = MaterialTheme.typography.displayLarge.copy(
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 32.sp
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier.alpha(logoAlpha)
            )

            AnimatedVisibility(
                visible = showGreeting && splashGreetingEnabled,
                enter = fadeIn(tween(450)) + slideInVertically(tween(450)) { it / 4 },
                exit = fadeOut(tween(200))
            ) {
                Text(
                    text = "${strings.splashGreetingPrefix} ${userName.ifBlank { "Punekar" }}!",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        color = Color(0xFFFF9E44),
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    ),
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.alpha(logoAlpha)
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFF7A00).copy(alpha = haloAlpha))
                )
                MonoLabel(
                    text = strings.splashLoading,
                    color = Color(0xFF9E9E9E)
                )
            }
        }
    }
}

@Composable
fun OnboardingScreen(
    onPreviewMood: (AppMood) -> Unit,
    onComplete: (name: String, age: Int, appLang: AppLanguage, newsLang: NewsLanguageFilter, mood: AppMood) -> Unit
) {
    val palette = LocalMoodPalette.current
    var step by remember { mutableIntStateOf(0) }
    var englishSelected by remember { mutableStateOf(true) }
    var marathiSelected by remember { mutableStateOf(true) }
    var name by remember { mutableStateOf("") }
    var age by remember { mutableIntStateOf(21) }
    var selectedMood by remember { mutableStateOf(AppMood.MIDNIGHT) }

    val activeAppLang = if (marathiSelected && !englishSelected) AppLanguage.MARATHI else AppLanguage.ENGLISH
    val strings = Localization.stringsFor(activeAppLang)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top step indicator pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                repeat(5) { idx ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(if (idx <= step) palette.accentSecondary else palette.surfaceElevated)
                    )
                }
            }

            AnimatedContent(
                targetState = step,
                transitionSpec = {
                    (slideInHorizontally { it / 3 } + fadeIn(tween(260)))
                        .togetherWith(slideOutHorizontally { -it / 3 } + fadeOut(tween(200)))
                },
                label = "onboarding_step",
                modifier = Modifier.weight(1f)
            ) { currentStep ->
                when (currentStep) {
                    0 -> {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.Start
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(RoundedCornerShape(24.dp))
                                    .background(palette.surfaceCard),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("🚩", fontSize = 36.sp)
                            }
                            Spacer(modifier = Modifier.height(24.dp))
                            Text(
                                text = strings.onboardingWelcomeTitle,
                                style = MaterialTheme.typography.displaySmall.copy(
                                    color = palette.textPrimary,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = strings.onboardingWelcomeSub,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    color = palette.textSecondary
                                )
                            )
                        }
                    }

                    1 -> {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = strings.onboardingLangTitle,
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    color = palette.textPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            MonoLabel(text = strings.onboardingLangSub)
                            Spacer(modifier = Modifier.height(24.dp))

                            LanguagePickCard(
                                title = "English 🇬🇧",
                                subtitle = "Punekar News, Pune Mirror, HT, IE, TOI",
                                selected = englishSelected,
                                onClick = {
                                    if (!englishSelected || marathiSelected) {
                                        englishSelected = !englishSelected
                                    }
                                },
                                modifier = Modifier.testTag("lang_en_card")
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            LanguagePickCard(
                                title = "मराठी 🚩",
                                subtitle = "लोकमत, महाराष्ट्र टाइम्स, लोकसत्ता, सकाळ",
                                selected = marathiSelected,
                                onClick = {
                                    if (!marathiSelected || englishSelected) {
                                        marathiSelected = !marathiSelected
                                    }
                                },
                                modifier = Modifier.testTag("lang_mr_card")
                            )
                        }
                    }

                    2 -> {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = strings.onboardingNameTitle,
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    color = palette.textPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Spacer(modifier = Modifier.height(20.dp))
                            OutlinedTextField(
                                value = name,
                                onValueChange = { if (it.length <= 24) name = it },
                                placeholder = {
                                    Text(strings.onboardingNameHint, color = palette.textSecondary)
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
                                    .testTag("onboarding_name_input")
                            )
                        }
                    }

                    3 -> {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = strings.onboardingAgeTitle,
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    color = palette.textPrimary,
                                    fontWeight = FontWeight.Bold
                                ),
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(24.dp))
                            Text(
                                text = "$age",
                                style = MaterialTheme.typography.displayLarge.copy(
                                    color = palette.accentSecondary,
                                    fontSize = 64.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            )
                            MonoLabel(text = strings.onboardingAgeLabel)
                            Spacer(modifier = Modifier.height(20.dp))
                            Slider(
                                value = age.toFloat(),
                                onValueChange = { age = it.roundToInt().coerceIn(5, 100) },
                                valueRange = 5f..100f,
                                colors = SliderDefaults.colors(
                                    thumbColor = palette.accentSecondary,
                                    activeTrackColor = palette.accentSecondary,
                                    inactiveTrackColor = palette.surfaceElevated
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("onboarding_age_slider")
                            )
                        }
                    }

                    else -> {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = strings.onboardingMoodTitle,
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    color = palette.textPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            MonoLabel(text = strings.onboardingMoodSub)
                            Spacer(modifier = Modifier.height(18.dp))

                            AppMood.entries.forEach { mood ->
                                val previewPalette = MoodPalettes.forMood(mood)
                                val isSelected = mood == selectedMood
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 5.dp)
                                        .testTag("mood_pick_${mood.id}")
                                        .bouncyClickable {
                                            selectedMood = mood
                                            onPreviewMood(mood)
                                        },
                                    shape = RoundedCornerShape(24.dp),
                                    color = previewPalette.surfaceCard,
                                    border = if (isSelected) {
                                        androidx.compose.foundation.BorderStroke(2.dp, previewPalette.accentSecondary)
                                    } else null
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
                                            Text(mood.emoji, fontSize = 22.sp)
                                            Text(
                                                text = if (activeAppLang == AppLanguage.MARATHI) mood.labelMr else mood.labelEn,
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    color = previewPalette.textPrimary,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            )
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Box(
                                                modifier = Modifier
                                                    .size(16.dp)
                                                    .clip(CircleShape)
                                                    .background(previewPalette.background)
                                                    .border(1.dp, previewPalette.textSecondary.copy(alpha = 0.3f), CircleShape)
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .size(16.dp)
                                                    .clip(CircleShape)
                                                    .background(previewPalette.accentSecondary)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Bottom CTA Pill
            Button(
                onClick = {
                    if (step < 4) {
                        step++
                    } else {
                        val newsFilter = when {
                            englishSelected && marathiSelected -> NewsLanguageFilter.BOTH
                            marathiSelected -> NewsLanguageFilter.MARATHI
                            else -> NewsLanguageFilter.ENGLISH
                        }
                        onComplete(name, age, activeAppLang, newsFilter, selectedMood)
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
                    .testTag("onboarding_next_btn")
            ) {
                Text(
                    text = when (step) {
                        0 -> strings.getStarted
                        4 -> strings.letsGo
                        else -> strings.next
                    },
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}

@Composable
private fun LanguagePickCard(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalMoodPalette.current
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .bouncyClickable(onClick = onClick),
        shape = RoundedCornerShape(28.dp),
        color = if (selected) palette.surfaceElevated else palette.surfaceCard,
        border = if (selected) androidx.compose.foundation.BorderStroke(2.dp, palette.accentSecondary) else null
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = palette.textPrimary,
                        fontWeight = FontWeight.Bold
                    )
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = palette.textSecondary
                    )
                )
            }
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(if (selected) palette.accentSecondary else palette.pillBackground),
                contentAlignment = Alignment.Center
            ) {
                if (selected) {
                    Text("✓", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
