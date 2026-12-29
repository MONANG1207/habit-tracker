package com.example.tickstreak.reminders

import android.app.AlarmManager
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.example.tickstreak.MainActivity
import com.example.tickstreak.R
import com.example.tickstreak.data.repository.HabitRepository
import com.example.tickstreak.domain.logic.HabitCalculator
import com.example.tickstreak.domain.model.HabitType
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDate

class ReminderReceiver : BroadcastReceiver() {

    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface ReminderEntryPoint {
        fun repository(): HabitRepository
    }

    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        val entryPoint = EntryPointAccessors.fromApplication(
            context.applicationContext,
            ReminderEntryPoint::class.java,
        )
        val repository = entryPoint.repository()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                when (intent.action) {
                    ACTION_SHOW_REMINDER -> handleShowReminder(context, intent, repository)
                    ACTION_MARK_DONE -> handleMarkDone(context, intent, repository)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    private suspend fun handleShowReminder(
        context: Context,
        intent: Intent,
        repository: HabitRepository,
    ) {
        val habitId = intent.getLongExtra(ReminderScheduler.EXTRA_HABIT_ID, -1L)
        val reminderId = intent.getLongExtra(ReminderScheduler.EXTRA_REMINDER_ID, -1L)
        if (habitId <= 0L) return

        val habit = repository.getHabitOnce(habitId) ?: return
        if (habit.archived) return

        // Reschedule the next occurrence of this reminder
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        repository.getRemindersForHabitOnce(habitId)
            .firstOrNull { it.id == reminderId }
            ?.let { ReminderScheduler.scheduleNext(context, alarmManager, it) }

        val today = LocalDate.now().toEpochDay()
        val completions = repository.getCompletionsForHabitOnce(habitId).associateBy { it.date }
        val weekStart = repository.getWeekStartDay()
        if (!HabitCalculator.isDueOn(habit, today, completions, weekStart)) return

        // Do not send a reminder if already done today
        if (habit.type == HabitType.BUILD && completions[today]?.done == true) return
        if (habit.type == HabitType.QUIT && HabitCalculator.isQuitSlipped(habit, completions[today])) return

        if (!ReminderScheduler.hasNotificationPermission(context)) return
        ReminderScheduler.ensureNotificationChannel(context)

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPending = PendingIntent.getActivity(
            context,
            habitId.toInt(),
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val doneIntent = Intent(context, ReminderReceiver::class.java).apply {
            action = ACTION_MARK_DONE
            putExtra(ReminderScheduler.EXTRA_HABIT_ID, habitId)
        }
        val donePending = PendingIntent.getBroadcast(
            context,
            (habitId * 1000L + 77).toInt(),
            doneIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val bodyText = habit.description.ifBlank {
            if (habit.type == HabitType.QUIT) "Stay strong on your goal today"
            else "Time to complete your habit"
        }

        val builder = NotificationCompat.Builder(context, ReminderScheduler.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(habit.title)
            .setContentText(bodyText)
            .setColor(habit.colorArgb)
            .setContentIntent(openPending)
            .setAutoCancel(true)

        if (habit.type == HabitType.BUILD) {
            builder.addAction(0, "Done", donePending)
        }

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(habitId.toInt(), builder.build())
    }

    private suspend fun handleMarkDone(
        context: Context,
        intent: Intent,
        repository: HabitRepository,
    ) {
        val habitId = intent.getLongExtra(ReminderScheduler.EXTRA_HABIT_ID, -1L)
        if (habitId <= 0L) return
        val today = LocalDate.now().toEpochDay()
        val habit = repository.getHabitOnce(habitId) ?: return
        if (habit.type == HabitType.BUILD) {
            val completions = repository.getCompletionsForHabitOnce(habitId).associateBy { it.date }
            if (completions[today]?.done != true) {
                repository.setCompletionFromCalendar(habitId, today)
            }
        }
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.cancel(habitId.toInt())
    }

    companion object {
        const val ACTION_SHOW_REMINDER = "com.example.tickstreak.ACTION_SHOW_REMINDER"
        const val ACTION_MARK_DONE = "com.example.tickstreak.ACTION_MARK_DONE"
    }
}
