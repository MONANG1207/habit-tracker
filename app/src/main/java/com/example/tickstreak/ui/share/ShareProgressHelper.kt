package com.example.tickstreak.ui.share

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.tickstreak.R
import com.example.tickstreak.data.repository.HabitRepository
import com.example.tickstreak.domain.logic.HabitCalculator
import com.example.tickstreak.domain.model.HabitType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.io.File
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters
import java.util.Locale

object ShareProgressHelper {

    suspend fun shareProgressCard(context: Context, repository: HabitRepository) {
        val file = withContext(Dispatchers.IO) {
            val habits = repository.observeActiveHabits().first()
            val completions = repository.observeAllCompletions().first()
            val weekStart = repository.getWeekStartDay()
            val today = LocalDate.now()
            val todayEpoch = today.toEpochDay()

            val compByHabit = completions.groupBy { it.habitId }
                .mapValues { (_, list) -> list.associateBy { it.date } }

            val habitStats = habits.map { h ->
                val map = compByHabit[h.id].orEmpty()
                Triple(h, HabitCalculator.summarizeHabit(h, map, todayEpoch, weekStart), map)
            }
            val overallScore = if (habitStats.isEmpty()) 0.0 else habitStats.map { it.second.score }.average()

            val bitmap = Bitmap.createBitmap(1080, 1280, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)

            val boldFont = ResourcesCompat.getFont(context, R.font.fira_sans_bold) ?: Typeface.DEFAULT_BOLD
            val regularFont = ResourcesCompat.getFont(context, R.font.fira_sans_regular) ?: Typeface.DEFAULT

            // Pure black background
            canvas.drawColor(android.graphics.Color.BLACK)

            val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF101010.toInt()
            }
            val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.WHITE
                typeface = boldFont
                textSize = 54f
            }
            val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF8E8E93.toInt()
                typeface = regularFont
                textSize = 34f
            }
            val scoreBigPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFFFFD60A.toInt()
                typeface = boldFont
                textSize = 96f
            }

            // Header date
            val dateStr = today.format(DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH))
            canvas.drawText("Habit Progress", 72f, 120f, titlePaint)
            canvas.drawText(dateStr, 72f, 170f, subPaint)

            // Overall Score Card
            canvas.drawRoundRect(RectF(64f, 210f, 1016f, 460f), 44f, 44f, cardPaint)
            canvas.drawText("Overall Habit Score", 104f, 280f, subPaint)
            canvas.drawText(
                String.format(Locale.ENGLISH, "%.1f%%", overallScore),
                104f,
                400f,
                scoreBigPaint,
            )

            // Top streaks + mini heatmap
            val topHabits = habitStats
                .sortedByDescending { it.second.currentStreak }
                .take(4)

            var y = 510f
            if (topHabits.isEmpty()) {
                canvas.drawRoundRect(RectF(64f, y, 1016f, y + 180f), 44f, 44f, cardPaint)
                canvas.drawText("No active habits yet", 104f, y + 104f, subPaint)
            } else {
                val cellPaint = Paint(Paint.ANTI_ALIAS_FLAG)
                val habitTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = android.graphics.Color.WHITE
                    typeface = boldFont
                    textSize = 38f
                }
                val streakPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = 0xFF8E8E93.toInt()
                    typeface = regularFont
                    textSize = 30f
                }

                val currentWeekMonday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                val cols = 20
                val startMonday = currentWeekMonday.minusWeeks((cols - 1).toLong())

                topHabits.forEach { (habit, stats, map) ->
                    canvas.drawRoundRect(RectF(64f, y, 1016f, y + 170f), 36f, 36f, cardPaint)
                    canvas.drawText(habit.title, 104f, y + 58f, habitTitlePaint)
                    val streakTxt = "Streak: ${HabitCalculator.formatStreakLength(stats.currentStreak, stats.streakUnit)}"
                    canvas.drawText(streakTxt, 104f, y + 104f, streakPaint)

                    // Mini 7-row heatmap on right side of card
                    val gridLeft = 580f
                    val gridTop = y + 26f
                    val cell = 13f
                    val gap = 4f
                    val step = cell + gap
                    val baseColor = habit.colorArgb
                    val dimColor = (baseColor and 0x00FFFFFF) or (0x24 shl 24)

                    for (c in 0 until cols) {
                        val wStart = startMonday.plusWeeks(c.toLong())
                        for (r in 0 until 7) {
                            val d = wStart.plusDays(r.toLong()).toEpochDay()
                            if (d > todayEpoch) continue
                            val filled = if (habit.type == HabitType.QUIT) {
                                d >= habit.startDate && d < todayEpoch && !HabitCalculator.isQuitSlipped(habit, map[d])
                            } else {
                                map[d]?.done == true
                            }
                            cellPaint.color = if (filled) baseColor else dimColor
                            val cx = gridLeft + c * step
                            val cy = gridTop + r * step
                            canvas.drawRoundRect(RectF(cx, cy, cx + cell, cy + cell), 3f, 3f, cellPaint)
                        }
                    }
                    y += 190f
                }
            }

            val dir = File(context.cacheDir, "shared").apply { mkdirs() }
            val outFile = File(dir, "tickstreak_progress.png")
            outFile.outputStream().use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            bitmap.recycle()
            outFile
        }

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(shareIntent, "Share Progress").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }
}
