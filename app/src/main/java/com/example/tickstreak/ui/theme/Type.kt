package com.example.tickstreak.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.tickstreak.R

val FiraSans = FontFamily(
    Font(R.font.fira_sans_regular, FontWeight.Normal),
    Font(R.font.fira_sans_medium, FontWeight.Medium),
    Font(R.font.fira_sans_semibold, FontWeight.SemiBold),
    Font(R.font.fira_sans_bold, FontWeight.Bold),
)

fun buildTypography(scale: Float = 1f): Typography {
    fun s(v: Float) = (v * scale).sp
    return Typography(
        displaySmall = TextStyle(
            fontFamily = FiraSans,
            fontWeight = FontWeight.Bold,
            fontSize = s(32f),
            lineHeight = s(38f),
        ),
        headlineLarge = TextStyle(
            fontFamily = FiraSans,
            fontWeight = FontWeight.Bold,
            fontSize = s(28f),
            lineHeight = s(34f),
        ),
        headlineMedium = TextStyle(
            fontFamily = FiraSans,
            fontWeight = FontWeight.Bold,
            fontSize = s(22f),
            lineHeight = s(28f),
        ),
        titleLarge = TextStyle(
            fontFamily = FiraSans,
            fontWeight = FontWeight.SemiBold,
            fontSize = s(20f),
            lineHeight = s(26f),
        ),
        titleMedium = TextStyle(
            fontFamily = FiraSans,
            fontWeight = FontWeight.Medium,
            fontSize = s(18f),
            lineHeight = s(24f),
        ),
        titleSmall = TextStyle(
            fontFamily = FiraSans,
            fontWeight = FontWeight.Medium,
            fontSize = s(15f),
            lineHeight = s(20f),
        ),
        bodyLarge = TextStyle(
            fontFamily = FiraSans,
            fontWeight = FontWeight.Normal,
            fontSize = s(16f),
            lineHeight = s(22f),
        ),
        bodyMedium = TextStyle(
            fontFamily = FiraSans,
            fontWeight = FontWeight.Normal,
            fontSize = s(14f),
            lineHeight = s(20f),
        ),
        bodySmall = TextStyle(
            fontFamily = FiraSans,
            fontWeight = FontWeight.Normal,
            fontSize = s(12f),
            lineHeight = s(16f),
        ),
        labelLarge = TextStyle(
            fontFamily = FiraSans,
            fontWeight = FontWeight.SemiBold,
            fontSize = s(14f),
            lineHeight = s(18f),
        ),
        labelMedium = TextStyle(
            fontFamily = FiraSans,
            fontWeight = FontWeight.Medium,
            fontSize = s(12f),
            lineHeight = s(16f),
        ),
        labelSmall = TextStyle(
            fontFamily = FiraSans,
            fontWeight = FontWeight.Medium,
            fontSize = s(11f),
            lineHeight = s(14f),
        ),
    )
}
