package com.example.tickstreak.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.tickstreak.ui.theme.AppColors
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun TopBarCircleButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = AppColors.TextPrimary,
) {
    Box(
        modifier = modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(AppColors.SurfaceHigh)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(22.dp),
        )
    }
}

@Composable
fun DateHeaderTitle(
    selectedDate: LocalDate,
    today: LocalDate,
    modifier: Modifier = Modifier,
) {
    val prefix = when (selectedDate) {
        today -> "Today, "
        today.minusDays(1) -> "Yesterday, "
        else -> selectedDate.format(DateTimeFormatter.ofPattern("EEE, ", Locale.ENGLISH))
    }
    val day = selectedDate.dayOfMonth
    val ordinal = ordinalSuffix(day)
    val month = selectedDate.format(DateTimeFormatter.ofPattern("MMM", Locale.ENGLISH))
    val annotated = buildAnnotatedString {
        withStyle(SpanStyle(color = AppColors.TextPrimary, fontWeight = FontWeight.Bold)) {
            append(prefix)
        }
        withStyle(SpanStyle(color = AppColors.TextSecondary, fontWeight = FontWeight.Bold)) {
            append("$day$ordinal $month")
        }
    }
    Text(
        text = annotated,
        style = MaterialTheme.typography.headlineLarge,
        modifier = modifier,
    )
}

fun ordinalSuffix(day: Int): String {
    if (day in 11..13) return "th"
    return when (day % 10) {
        1 -> "st"
        2 -> "nd"
        3 -> "rd"
        else -> "th"
    }
}

fun formatShortDate(epochDay: Long): String {
    val d = LocalDate.ofEpochDay(epochDay)
    return d.format(DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH))
}

fun formatFullDate(epochDay: Long): String {
    val d = LocalDate.ofEpochDay(epochDay)
    return d.format(DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH))
}

fun formatMonthYear(epochDay: Long): String {
    val d = LocalDate.ofEpochDay(epochDay)
    return d.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH))
}
