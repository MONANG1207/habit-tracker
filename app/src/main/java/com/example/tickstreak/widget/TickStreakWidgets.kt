package com.example.tickstreak.widget

import android.appwidget.AppWidgetManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.example.tickstreak.MainActivity
import com.example.tickstreak.data.repository.HabitRepository
import com.example.tickstreak.domain.logic.HabitCalculator
import com.example.tickstreak.domain.model.Completion
import com.example.tickstreak.domain.model.Habit
import com.example.tickstreak.domain.model.HabitType
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters
import java.util.Locale

@EntryPoint
@InstallIn(SingletonComponent::class)
interface WidgetEntryPoint {
    fun repository(): HabitRepository
}

private val KEY_HABIT_ID = ActionParameters.Key<Long>("habit_id")

class ToggleHabitWidgetAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters,
    ) {
        val habitId = parameters[KEY_HABIT_ID] ?: return
        val ep = EntryPointAccessors.fromApplication(context.applicationContext, WidgetEntryPoint::class.java)
        ep.repository().setCompletionFromCalendar(habitId, LocalDate.now().toEpochDay())
    }
}

object WidgetBridgeRegistrar {
    fun ensureRegistered() {
        TickStreakWidgetBridge.refresher = { context ->
            SmallHabitWidget().updateAll(context)
            MediumHabitWidget().updateAll(context)
            WideHabitWidget().updateAll(context)
        }
    }
}

private suspend fun loadWidgetHabitData(
    context: Context,
    glanceId: GlanceId,
): Triple<Habit, Map<Long, Completion>, Int>? {
    val manager = GlanceAppWidgetManager(context)
    val appWidgetId = manager.getAppWidgetId(glanceId)
    val repo = EntryPointAccessors.fromApplication(context.applicationContext, WidgetEntryPoint::class.java)
        .repository()

    var habitId = WidgetPrefs.getHabitId(context, appWidgetId)
    val habit = if (habitId > 0L) {
        repo.getHabitOnce(habitId)
    } else {
        repo.getAllActiveHabitsOnce().firstOrNull()?.also {
            habitId = it.id
        }
    } ?: return null

    val completions = repo.getCompletionsForHabitOnce(habit.id).associateBy { it.date }
    val weekStart = repo.getWeekStartDay()
    val streak = HabitCalculator.calculateStreaks(
        habit = habit,
        completionsByDate = completions,
        todayEpoch = LocalDate.now().toEpochDay(),
        weekStartDay = weekStart,
    ).current
    return Triple(habit, completions, streak)
}

class SmallHabitWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        WidgetBridgeRegistrar.ensureRegistered()
        val data = loadWidgetHabitData(context, id)
        val todayEpoch = LocalDate.now().toEpochDay()

        provideContent {
            if (data == null) {
                EmptyWidgetBox()
            } else {
                val (habit, completions, streak) = data
                val habitColor = Color(habit.colorArgb)
                val comp = completions[todayEpoch]
                val doneToday = if (habit.type == HabitType.QUIT) {
                    HabitCalculator.isQuitSlipped(habit, comp)
                } else {
                    comp?.done == true
                }
                val btnBg = when {
                    habit.type == HabitType.QUIT && doneToday -> Color(0xFFFF3B5C)
                    habit.type == HabitType.QUIT -> Color(0xFF3A1219)
                    doneToday -> habitColor
                    else -> Color(0xFF1F1F1F)
                }
                val streakLabel = if (streak == 1) "1 DAY" else "$streak DAYS"

                Row(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .background(Color(0xFF101010))
                        .cornerRadius(20.dp)
                        .clickable(actionStartActivity<MainActivity>())
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = GlanceModifier.defaultWeight()) {
                        Text(
                            text = habit.title,
                            style = TextStyle(
                                color = ColorProvider(Color.White),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            maxLines = 1,
                        )
                        Spacer(modifier = GlanceModifier.height(4.dp))
                        Text(
                            text = "\uD83D\uDD25 $streakLabel",
                            style = TextStyle(
                                color = ColorProvider(Color(0xFF8E8E93)),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                            ),
                            maxLines = 1,
                        )
                    }
                    Spacer(modifier = GlanceModifier.width(8.dp))
                    Box(
                        modifier = GlanceModifier
                            .size(38.dp)
                            .cornerRadius(19.dp)
                            .background(btnBg)
                            .clickable(
                                actionRunCallback<ToggleHabitWidgetAction>(
                                    actionParametersOf(KEY_HABIT_ID to habit.id),
                                ),
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        val symbol = if (habit.type == HabitType.QUIT) "✕" else "✓"
                        val fg = when {
                            habit.type == HabitType.QUIT -> Color.White
                            doneToday -> Color.Black
                            else -> habitColor
                        }
                        Text(
                            text = symbol,
                            style = TextStyle(
                                color = ColorProvider(fg),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                        )
                    }
                }
            }
        }
    }
}

class MediumHabitWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        WidgetBridgeRegistrar.ensureRegistered()
        val data = loadWidgetHabitData(context, id)
        val today = LocalDate.now()
        val todayEpoch = today.toEpochDay()
        val ym = YearMonth.from(today)
        val monthName = ym.format(DateTimeFormatter.ofPattern("MMMM", Locale.ENGLISH))

        provideContent {
            if (data == null) {
                EmptyWidgetBox()
            } else {
                val (habit, completions, streak) = data
                val habitColor = Color(habit.colorArgb)
                val comp = completions[todayEpoch]
                val doneToday = if (habit.type == HabitType.QUIT) {
                    HabitCalculator.isQuitSlipped(habit, comp)
                } else {
                    comp?.done == true
                }
                val btnBg = if (doneToday) habitColor else Color(0xFF1F1F1F)
                val bitmap = renderMonthlyHeatmapBitmap(habit, completions, today)

                Column(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .background(Color(0xFF101010))
                        .cornerRadius(22.dp)
                        .clickable(actionStartActivity<MainActivity>())
                        .padding(12.dp),
                ) {
                    Row(
                        modifier = GlanceModifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = GlanceModifier
                                .size(30.dp)
                                .cornerRadius(15.dp)
                                .background(btnBg)
                                .clickable(
                                    actionRunCallback<ToggleHabitWidgetAction>(
                                        actionParametersOf(KEY_HABIT_ID to habit.id),
                                    ),
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = if (habit.type == HabitType.QUIT) "✕" else "✓",
                                style = TextStyle(
                                    color = ColorProvider(if (doneToday) Color.Black else habitColor),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                            )
                        }
                        Spacer(modifier = GlanceModifier.width(8.dp))
                        Column(modifier = GlanceModifier.defaultWeight()) {
                            Text(
                                text = habit.title,
                                style = TextStyle(
                                    color = ColorProvider(Color.White),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                                maxLines = 1,
                            )
                            Text(
                                text = monthName,
                                style = TextStyle(
                                    color = ColorProvider(Color(0xFF8E8E93)),
                                    fontSize = 11.sp,
                                ),
                                maxLines = 1,
                            )
                        }
                        Text(
                            text = "\uD83D\uDD25 $streak",
                            style = TextStyle(
                                color = ColorProvider(habitColor),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                        )
                    }

                    Spacer(modifier = GlanceModifier.height(6.dp))

                    Row(modifier = GlanceModifier.fillMaxWidth()) {
                        listOf("S", "M", "T", "W", "T", "F", "S").forEach { letter ->
                            Box(
                                modifier = GlanceModifier.defaultWeight(),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = letter,
                                    style = TextStyle(
                                        color = ColorProvider(Color(0xFF8E8E93)),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Medium,
                                    ),
                                )
                            }
                        }
                    }

                    Spacer(modifier = GlanceModifier.height(4.dp))

                    Image(
                        provider = ImageProvider(bitmap),
                        contentDescription = "Monthly heatmap",
                        modifier = GlanceModifier
                            .fillMaxWidth()
                            .defaultWeight(),
                    )
                }
            }
        }
    }
}

class WideHabitWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        WidgetBridgeRegistrar.ensureRegistered()
        val data = loadWidgetHabitData(context, id)
        val today = LocalDate.now()
        val todayEpoch = today.toEpochDay()

        provideContent {
            if (data == null) {
                EmptyWidgetBox()
            } else {
                val (habit, completions, streak) = data
                val habitColor = Color(habit.colorArgb)
                val comp = completions[todayEpoch]
                val doneToday = if (habit.type == HabitType.QUIT) {
                    HabitCalculator.isQuitSlipped(habit, comp)
                } else {
                    comp?.done == true
                }
                val btnBg = if (doneToday) habitColor else Color(0xFF1F1F1F)
                val bitmap = renderFourMonthHeatmapBitmap(habit, completions, today)

                Column(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .background(Color(0xFF101010))
                        .cornerRadius(22.dp)
                        .clickable(actionStartActivity<MainActivity>())
                        .padding(12.dp),
                ) {
                    Row(
                        modifier = GlanceModifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = habit.title,
                            style = TextStyle(
                                color = ColorProvider(Color.White),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            maxLines = 1,
                            modifier = GlanceModifier.defaultWeight(),
                        )
                        Text(
                            text = "\uD83D\uDD25 $streak",
                            style = TextStyle(
                                color = ColorProvider(habitColor),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                        )
                        Spacer(modifier = GlanceModifier.width(8.dp))
                        Box(
                            modifier = GlanceModifier
                                .size(28.dp)
                                .cornerRadius(14.dp)
                                .background(btnBg)
                                .clickable(
                                    actionRunCallback<ToggleHabitWidgetAction>(
                                        actionParametersOf(KEY_HABIT_ID to habit.id),
                                    ),
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = if (habit.type == HabitType.QUIT) "✕" else "✓",
                                style = TextStyle(
                                    color = ColorProvider(if (doneToday) Color.Black else habitColor),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                            )
                        }
                    }

                    Spacer(modifier = GlanceModifier.height(6.dp))

                    Row(
                        modifier = GlanceModifier
                            .fillMaxWidth()
                            .defaultWeight(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(
                            modifier = GlanceModifier.padding(end = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            listOf("M", "T", "W", "T", "F", "S", "S").forEach { d ->
                                Text(
                                    text = d,
                                    style = TextStyle(
                                        color = ColorProvider(Color(0xFF8E8E93)),
                                        fontSize = 9.sp,
                                    ),
                                )
                            }
                        }
                        Image(
                            provider = ImageProvider(bitmap),
                            contentDescription = "4-month heatmap",
                            modifier = GlanceModifier
                                .defaultWeight()
                                .fillMaxSize(),
                        )
                    }
                }
            }
        }
    }
}

@androidx.compose.runtime.Composable
private fun EmptyWidgetBox() {
    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(Color(0xFF101010))
            .cornerRadius(20.dp)
            .clickable(actionStartActivity<MainActivity>())
            .padding(12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "Tap to set up TickStreak",
            style = TextStyle(
                color = ColorProvider(Color(0xFF8E8E93)),
                fontSize = 13.sp,
            ),
        )
    }
}

private fun renderMonthlyHeatmapBitmap(
    habit: Habit,
    completions: Map<Long, Completion>,
    today: LocalDate,
): Bitmap {
    val width = 420
    val height = 260
    val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bmp)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    val ym = YearMonth.from(today)
    val firstDay = ym.atDay(1)
    // Sunday-first offset: Sun=0, Mon=1..Sat=6
    val leading = firstDay.dayOfWeek.value % 7
    val daysInMonth = ym.lengthOfMonth()
    val rows = ((leading + daysInMonth + 6) / 7).coerceAtLeast(5)
    val cols = 7
    val gap = 8f
    val cellW = (width - gap * (cols - 1)) / cols
    val cellH = (height - gap * (rows - 1)) / rows
    val cell = minOf(cellW, cellH)
    val totalW = cols * cell + (cols - 1) * gap
    val leftOffset = (width - totalW) / 2f
    val todayEpoch = today.toEpochDay()
    val baseColor = habit.colorArgb
    val dimColor = (baseColor and 0x00FFFFFF) or (0x24 shl 24)

    for (dayNum in 1..daysInMonth) {
        val idx = leading + dayNum - 1
        val r = idx / 7
        val c = idx % 7
        val d = ym.atDay(dayNum).toEpochDay()
        if (d > todayEpoch) continue
        val filled = if (habit.type == HabitType.QUIT) {
            d >= habit.startDate && d < todayEpoch && !HabitCalculator.isQuitSlipped(habit, completions[d])
        } else {
            completions[d]?.done == true
        }
        paint.color = if (filled) baseColor else dimColor
        val x = leftOffset + c * (cell + gap)
        val y = r * (cell + gap)
        canvas.drawRoundRect(RectF(x, y, x + cell, y + cell), 8f, 8f, paint)
    }
    return bmp
}

private fun renderFourMonthHeatmapBitmap(
    habit: Habit,
    completions: Map<Long, Completion>,
    today: LocalDate,
): Bitmap {
    val cols = 17
    val rows = 7
    val width = 540
    val height = 210
    val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bmp)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    val gap = 6f
    val cellW = (width - gap * (cols - 1)) / cols
    val cellH = (height - gap * (rows - 1)) / rows
    val cell = minOf(cellW, cellH)
    val step = cell + gap
    val todayEpoch = today.toEpochDay()
    val currentMonday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    val startMonday = currentMonday.minusWeeks((cols - 1).toLong())
    val baseColor = habit.colorArgb
    val dimColor = (baseColor and 0x00FFFFFF) or (0x24 shl 24)

    for (c in 0 until cols) {
        val weekStart = startMonday.plusWeeks(c.toLong())
        for (r in 0 until rows) {
            val d = weekStart.plusDays(r.toLong()).toEpochDay()
            if (d > todayEpoch) continue
            val filled = if (habit.type == HabitType.QUIT) {
                d >= habit.startDate && d < todayEpoch && !HabitCalculator.isQuitSlipped(habit, completions[d])
            } else {
                completions[d]?.done == true
            }
            paint.color = if (filled) baseColor else dimColor
            val x = c * step
            val y = r * step
            canvas.drawRoundRect(RectF(x, y, x + cell, y + cell), 6f, 6f, paint)
        }
    }
    return bmp
}

class SmallHabitWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = SmallHabitWidget()
    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        super.onDeleted(context, appWidgetIds)
        appWidgetIds.forEach { WidgetPrefs.removeHabitId(context, it) }
    }
}

class MediumHabitWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = MediumHabitWidget()
    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        super.onDeleted(context, appWidgetIds)
        appWidgetIds.forEach { WidgetPrefs.removeHabitId(context, it) }
    }
}

class WideHabitWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = WideHabitWidget()
    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        super.onDeleted(context, appWidgetIds)
        appWidgetIds.forEach { WidgetPrefs.removeHabitId(context, it) }
    }
}
