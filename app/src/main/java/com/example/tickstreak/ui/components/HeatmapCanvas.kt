package com.example.tickstreak.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.tickstreak.domain.logic.HabitCalculator
import com.example.tickstreak.domain.model.Completion
import com.example.tickstreak.domain.model.Habit
import com.example.tickstreak.domain.model.HabitType
import com.example.tickstreak.ui.theme.AppColors
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

/**
 * 7-row (Mon..Sun) x N-column heatmap ending on today's week.
 * Adapts column count to card width (~10dp squares, 3dp gap).
 */
@Composable
fun HabitHeatmap(
    habit: Habit,
    completionsByDate: Map<Long, Completion>,
    today: LocalDate,
    modifier: Modifier = Modifier,
) {
    val habitColor = Color(habit.colorArgb)
    val dimColor = habitColor.copy(alpha = 0.12f)
    val preStartColor = habitColor.copy(alpha = 0.04f)
    val slipColor = AppColors.QuitRed.copy(alpha = 0.7f)
    val todayEpoch = today.toEpochDay()

    // 7 rows * 10dp + 6 gaps * 3dp = 88dp
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(88.dp),
    ) {
        val rows = 7
        val gapPx = 3.dp.toPx()
        val cellSize = (size.height - gapPx * (rows - 1)) / rows
        val step = cellSize + gapPx
        val cols = ((size.width + gapPx) / step).toInt().coerceIn(12, 30)
        val totalGridWidth = cols * cellSize + (cols - 1) * gapPx
        val leftOffset = ((size.width - totalGridWidth) / 2f).coerceAtLeast(0f)
        val corner = CornerRadius(3.dp.toPx(), 3.dp.toPx())

        val currentWeekMonday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val startMonday = currentWeekMonday.minusWeeks((cols - 1).toLong())

        for (col in 0 until cols) {
            val weekStart = startMonday.plusWeeks(col.toLong())
            for (row in 0 until rows) {
                val cellDate = weekStart.plusDays(row.toLong())
                val cellEpoch = cellDate.toEpochDay()
                if (cellEpoch > todayEpoch) continue

                val fillColor = when {
                    cellEpoch < habit.startDate -> preStartColor
                    habit.endDate != null && cellEpoch > habit.endDate -> preStartColor
                    habit.type == HabitType.QUIT -> {
                        val comp = completionsByDate[cellEpoch]
                        when {
                            HabitCalculator.isQuitSlipped(habit, comp) -> slipColor
                            cellEpoch < todayEpoch -> habitColor
                            else -> dimColor
                        }
                    }
                    else -> {
                        if (completionsByDate[cellEpoch]?.done == true) habitColor else dimColor
                    }
                }

                drawRoundRect(
                    color = fillColor,
                    topLeft = Offset(x = leftOffset + col * step, y = row * step),
                    size = Size(cellSize, cellSize),
                    cornerRadius = corner,
                )
            }
        }
    }
}
