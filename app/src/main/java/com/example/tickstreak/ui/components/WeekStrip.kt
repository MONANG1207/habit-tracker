package com.example.tickstreak.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.tickstreak.ui.theme.AppColors
import com.example.tickstreak.ui.theme.LocalAccentColor
import java.time.DayOfWeek
import java.time.LocalDate

private const val WEEK_PAGE_COUNT = 520

@Composable
fun WeekStrip(
    today: LocalDate,
    selectedDate: LocalDate,
    dayRatioProvider: (Long) -> Float,
    onSelectDate: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = LocalAccentColor.current
    val initialPage = WEEK_PAGE_COUNT - 1
    val pagerState = rememberPagerState(initialPage = initialPage, pageCount = { WEEK_PAGE_COUNT })

    HorizontalPager(
        state = pagerState,
        modifier = modifier.fillMaxWidth(),
    ) { page ->
        val weeksBack = (WEEK_PAGE_COUNT - 1 - page).toLong()
        val endOfStrip = today.minusWeeks(weeksBack)
        val days = (6 downTo 0).map { endOfStrip.minusDays(it.toLong()) }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            days.forEach { date ->
                val isToday = date == today
                val isSelected = date == selectedDate
                val ratio = dayRatioProvider(date.toEpochDay())
                WeekStripDayItem(
                    date = date,
                    isToday = isToday,
                    isSelected = isSelected,
                    ratio = ratio,
                    accent = accent,
                    onClick = { onSelectDate(date) },
                )
            }
        }
    }
}

@Composable
fun WeekStripDayItem(
    date: LocalDate,
    isToday: Boolean,
    isSelected: Boolean,
    ratio: Float,
    accent: Color,
    onClick: () -> Unit,
) {
    val animatedRatio by animateFloatAsState(
        targetValue = ratio.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 350),
        label = "weekRing",
    )
    val letter = when (date.dayOfWeek) {
        DayOfWeek.MONDAY -> "M"
        DayOfWeek.TUESDAY -> "T"
        DayOfWeek.WEDNESDAY -> "W"
        DayOfWeek.THURSDAY -> "T"
        DayOfWeek.FRIDAY -> "F"
        DayOfWeek.SATURDAY -> "S"
        DayOfWeek.SUNDAY -> "S"
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .padding(vertical = 2.dp),
    ) {
        Text(
            text = letter,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (isToday || isSelected) FontWeight.Bold else FontWeight.Medium,
            color = if (isToday || isSelected) AppColors.TextPrimary else AppColors.TextSecondary,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier.size(44.dp),
            contentAlignment = Alignment.Center,
        ) {
            if (isSelected) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(AppColors.SurfaceHigh),
                )
            }
            Canvas(modifier = Modifier.size(44.dp)) {
                val strokeWidth = 3.dp.toPx()
                drawArc(
                    color = AppColors.Outline,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = strokeWidth),
                )
                if (animatedRatio > 0f) {
                    drawArc(
                        color = accent,
                        startAngle = -90f,
                        sweepAngle = 360f * animatedRatio,
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                    )
                }
            }
            Text(
                text = date.dayOfMonth.toString(),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (isToday || isSelected) FontWeight.Bold else FontWeight.Medium,
                color = when {
                    isSelected -> accent
                    isToday -> AppColors.TextPrimary
                    else -> AppColors.TextSecondary
                },
            )
        }
    }
}
