package com.example.tickstreak.ui.theme

import androidx.compose.ui.graphics.Color

object AppColors {
    val Bg = Color(0xFF000000)
    val Surface = Color(0xFF101010)
    val SurfaceHigh = Color(0xFF1A1A1A)
    val Outline = Color(0xFF2A2A2A)
    val TextPrimary = Color(0xFFFFFFFF)
    val TextSecondary = Color(0xFF8E8E93)
    val DefaultAccent = Color(0xFFFFD60A)
    val FabBg = Color(0xFFFFFFFF)
    val FabFg = Color(0xFF000000)
    val ScoreRed = Color(0xFFE5533D)
    val ScoreAmber = Color(0xFFF2B01E)
    val ScoreGreen = Color(0xFF2E8B57)
    val QuitRed = Color(0xFFFF3B5C)
}

data class HabitColorOption(
    val name: String,
    val argb: Int,
) {
    val color: Color get() = Color(argb)
}

val HabitPalette = listOf(
    HabitColorOption("Yellow", 0xFFFFD60A.toInt()),
    HabitColorOption("Red", 0xFFFF3B5C.toInt()),
    HabitColorOption("Green", 0xFF1DB87A.toInt()),
    HabitColorOption("Blue", 0xFF0A9DFF.toInt()),
    HabitColorOption("Cyan", 0xFF00BCD4.toInt()),
    HabitColorOption("Orange", 0xFFFF8A00.toInt()),
    HabitColorOption("Deep Orange", 0xFFFF5A00.toInt()),
    HabitColorOption("Purple", 0xFFC040FF.toInt()),
    HabitColorOption("Rose", 0xFFFF5C7A.toInt()),
    HabitColorOption("Lime", 0xFF8BC34A.toInt()),
    HabitColorOption("Teal", 0xFF009688.toInt()),
    HabitColorOption("Indigo", 0xFF5C6BC0.toInt()),
)
