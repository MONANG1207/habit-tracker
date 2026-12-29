package com.example.tickstreak.ui.habit_detail

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.tickstreak.domain.logic.HabitCalculator
import com.example.tickstreak.domain.model.Completion
import com.example.tickstreak.domain.model.Habit
import com.example.tickstreak.domain.model.HabitType
import com.example.tickstreak.ui.components.TopBarCircleButton
import com.example.tickstreak.ui.theme.AppColors
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters
import java.util.Locale

@Composable
fun HabitStatsScreen(
    onBack: () -> Unit,
    viewModel: HabitDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val habit = state.habit ?: return
    val habitColor = Color(habit.colorArgb)
    val today = state.today

    val weeklyData = remember(habit, state.completionsByDate, today) {
        buildWeeklySeries(habit, state.completionsByDate, today, state.weekStartDay)
    }
    val monthlyData = remember(habit, state.completionsByDate, today) {
        buildMonthlySeries(habit, state.completionsByDate, today)
    }
    val weekdayData = remember(habit, state.completionsByDate, today) {
        buildWeekdaySeries(habit, state.completionsByDate, today)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Bg)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TopBarCircleButton(
                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Back",
                onClick = onBack,
            )
            Spacer(modifier = Modifier.width(14.dp))
            Text(
                text = "${habit.title} Stats",
                style = MaterialTheme.typography.headlineMedium,
                color = AppColors.TextPrimary,
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Summary grid
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricBox("Completion Rate", "${state.stats.efficiencyPercent}%", habitColor, Modifier.weight(1f))
                MetricBox("Total Completions", "${state.stats.totalCompletions}", habitColor, Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricBox("Current Streak", "${state.stats.currentStreak}", habitColor, Modifier.weight(1f))
                MetricBox("Best Streak", "${state.stats.bestStreak}", habitColor, Modifier.weight(1f))
            }
            MetricBox(
                "Habit Score",
                String.format(Locale.ENGLISH, "%.2f / 100", state.stats.score),
                habitColor,
                Modifier.fillMaxWidth(),
            )

            BarChartCard(
                title = "Weekly Completions",
                bars = weeklyData,
                barColor = habitColor,
            )
            BarChartCard(
                title = "Monthly Completions",
                bars = monthlyData,
                barColor = habitColor,
            )
            BarChartCard(
                title = "Day of Week Breakdown",
                bars = weekdayData,
                barColor = habitColor,
            )
        }
    }
}

@Composable
private fun MetricBox(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(AppColors.Surface)
            .padding(16.dp),
    ) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = AppColors.TextSecondary)
        Spacer(modifier = Modifier.height(6.dp))
        Text(text = value, style = MaterialTheme.typography.headlineMedium, color = color)
    }
}

@Composable
private fun BarChartCard(
    title: String,
    bars: List<Pair<String, Int>>,
    barColor: Color,
) {
    val maxVal = (bars.maxOfOrNull { it.second } ?: 1).coerceAtLeast(1)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(AppColors.Surface)
            .padding(16.dp),
    ) {
        Text(text = title, style = MaterialTheme.typography.titleMedium, color = AppColors.TextPrimary)
        Spacer(modifier = Modifier.height(14.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp),
        ) {
            val count = bars.size.coerceAtLeast(1)
            val slotWidth = size.width / count
            val barWidth = (slotWidth * 0.52f).coerceAtMost(28.dp.toPx())
            val corner = CornerRadius(6.dp.toPx(), 6.dp.toPx())

            bars.forEachIndexed { idx, (_, value) ->
                val ratio = value.toFloat() / maxVal.toFloat()
                val h = (size.height * ratio).coerceAtLeast(if (value > 0) 6.dp.toPx() else 2.dp.toPx())
                val x = idx * slotWidth + (slotWidth - barWidth) / 2f
                val y = size.height - h
                drawRoundRect(
                    color = if (value > 0) barColor else AppColors.SurfaceHigh,
                    topLeft = Offset(x, y),
                    size = Size(barWidth, h),
                    cornerRadius = corner,
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            bars.forEach { (label, value) ->
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = value.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        color = AppColors.TextPrimary,
                    )
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = AppColors.TextSecondary,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

private fun isCompletedForStats(
    habit: Habit,
    dateEpoch: Long,
    completionsByDate: Map<Long, Completion>,
    todayEpoch: Long,
): Boolean {
    if (dateEpoch < habit.startDate || dateEpoch > todayEpoch) return false
    return if (habit.type == HabitType.QUIT) {
        dateEpoch < todayEpoch &&
            HabitCalculator.matchesCalendarSchedule(habit, dateEpoch) &&
            !HabitCalculator.isQuitSlipped(habit, completionsByDate[dateEpoch])
    } else {
        completionsByDate[dateEpoch]?.done == true
    }
}

private fun buildWeeklySeries(
    habit: Habit,
    completionsByDate: Map<Long, Completion>,
    today: LocalDate,
    weekStartDay: DayOfWeek,
): List<Pair<String, Int>> {
    val todayEpoch = today.toEpochDay()
    val currentWeekStart = today.with(TemporalAdjusters.previousOrSame(weekStartDay))
    val fmt = DateTimeFormatter.ofPattern("d/M", Locale.ENGLISH)
    return (7 downTo 0).map { weeksBack ->
        val start = currentWeekStart.minusWeeks(weeksBack.toLong())
        var count = 0
        for (i in 0..6) {
            val d = start.plusDays(i.toLong()).toEpochDay()
            if (isCompletedForStats(habit, d, completionsByDate, todayEpoch)) count++
        }
        start.format(fmt) to count
    }
}

private fun buildMonthlySeries(
    habit: Habit,
    completionsByDate: Map<Long, Completion>,
    today: LocalDate,
): List<Pair<String, Int>> {
    val todayEpoch = today.toEpochDay()
    val currentMonth = YearMonth.from(today)
    val fmt = DateTimeFormatter.ofPattern("MMM", Locale.ENGLISH)
    return (5 downTo 0).map { monthsBack ->
        val ym = currentMonth.minusMonths(monthsBack.toLong())
        var count = 0
        for (day in 1..ym.lengthOfMonth()) {
            val d = ym.atDay(day).toEpochDay()
            if (isCompletedForStats(habit, d, completionsByDate, todayEpoch)) count++
        }
        ym.format(fmt) to count
    }
}

private fun buildWeekdaySeries(
    habit: Habit,
    completionsByDate: Map<Long, Completion>,
    today: LocalDate,
): List<Pair<String, Int>> {
    val todayEpoch = today.toEpochDay()
    val counts = IntArray(7)
    for (d in habit.startDate..todayEpoch) {
        if (isCompletedForStats(habit, d, completionsByDate, todayEpoch)) {
            val dow = LocalDate.ofEpochDay(d).dayOfWeek.value - 1
            counts[dow]++
        }
    }
    val labels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    return labels.mapIndexed { idx, label -> label to counts[idx] }
}
