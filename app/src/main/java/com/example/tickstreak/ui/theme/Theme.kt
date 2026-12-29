package com.example.tickstreak.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

val LocalAccentColor = staticCompositionLocalOf { AppColors.DefaultAccent }

@Composable
fun TickStreakTheme(
    accentColor: Color = AppColors.DefaultAccent,
    fontScale: Float = 1f,
    content: @Composable () -> Unit,
) {
    val colorScheme = darkColorScheme(
        primary = accentColor,
        onPrimary = Color.Black,
        secondary = accentColor,
        onSecondary = Color.Black,
        background = AppColors.Bg,
        onBackground = AppColors.TextPrimary,
        surface = AppColors.Surface,
        onSurface = AppColors.TextPrimary,
        surfaceVariant = AppColors.SurfaceHigh,
        onSurfaceVariant = AppColors.TextSecondary,
        outline = AppColors.Outline,
        error = AppColors.QuitRed,
        onError = Color.White,
    )

    CompositionLocalProvider(LocalAccentColor provides accentColor) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = buildTypography(fontScale),
            content = content,
        )
    }
}
