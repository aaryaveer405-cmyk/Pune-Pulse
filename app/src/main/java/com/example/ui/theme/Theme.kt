package com.example.ui.theme

import android.app.Activity
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

val LocalMoodPalette = staticCompositionLocalOf { MoodPalettes.Midnight }
val LocalCurrentMood = staticCompositionLocalOf { AppMood.MIDNIGHT }

val PunePulseShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun PunePulseTheme(
    mood: AppMood = AppMood.MIDNIGHT,
    fontScale: Float = 1.0f,
    useDevanagari: Boolean = false,
    content: @Composable () -> Unit
) {
    val target = MoodPalettes.forMood(mood)
    val animSpec = tween<androidx.compose.ui.graphics.Color>(durationMillis = 360)

    val animatedPalette = MoodPalette(
        background = animateColorAsState(target.background, animSpec, label = "bg").value,
        surfaceCard = animateColorAsState(target.surfaceCard, animSpec, label = "card").value,
        surfaceElevated = animateColorAsState(target.surfaceElevated, animSpec, label = "elev").value,
        textPrimary = animateColorAsState(target.textPrimary, animSpec, label = "txtP").value,
        textSecondary = animateColorAsState(target.textSecondary, animSpec, label = "txtS").value,
        accent = animateColorAsState(target.accent, animSpec, label = "acc").value,
        accentSecondary = animateColorAsState(target.accentSecondary, animSpec, label = "acc2").value,
        onAccent = animateColorAsState(target.onAccent, animSpec, label = "onAcc").value,
        tickerRed = animateColorAsState(target.tickerRed, animSpec, label = "red").value,
        pillBackground = animateColorAsState(target.pillBackground, animSpec, label = "pill").value,
        divider = animateColorAsState(target.divider, animSpec, label = "div").value,
        shimmerBase = animateColorAsState(target.shimmerBase, animSpec, label = "shmB").value,
        shimmerHighlight = animateColorAsState(target.shimmerHighlight, animSpec, label = "shmH").value,
        gradientStart = animateColorAsState(target.gradientStart, animSpec, label = "gStart").value,
        gradientEnd = animateColorAsState(target.gradientEnd, animSpec, label = "gEnd").value
    )

    val colorScheme = if (mood.isDark) {
        darkColorScheme(
            primary = animatedPalette.accent,
            onPrimary = animatedPalette.onAccent,
            secondary = animatedPalette.accentSecondary,
            onSecondary = animatedPalette.onAccent,
            background = animatedPalette.background,
            onBackground = animatedPalette.textPrimary,
            surface = animatedPalette.surfaceCard,
            onSurface = animatedPalette.textPrimary,
            surfaceVariant = animatedPalette.surfaceElevated,
            onSurfaceVariant = animatedPalette.textSecondary,
            error = animatedPalette.tickerRed
        )
    } else {
        lightColorScheme(
            primary = animatedPalette.accent,
            onPrimary = animatedPalette.onAccent,
            secondary = animatedPalette.accentSecondary,
            onSecondary = animatedPalette.onAccent,
            background = animatedPalette.background,
            onBackground = animatedPalette.textPrimary,
            surface = animatedPalette.surfaceCard,
            onSurface = animatedPalette.textPrimary,
            surfaceVariant = animatedPalette.surfaceElevated,
            onSurfaceVariant = animatedPalette.textSecondary,
            error = animatedPalette.tickerRed
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !mood.isDark
                WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !mood.isDark
            }
        }
    }

    CompositionLocalProvider(
        LocalMoodPalette provides animatedPalette,
        LocalCurrentMood provides mood
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = buildPuneTypography(scale = fontScale, useDevanagari = useDevanagari),
            shapes = PunePulseShapes,
            content = content
        )
    }
}
