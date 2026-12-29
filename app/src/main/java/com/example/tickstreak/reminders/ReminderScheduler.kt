package com.example.tickstreak.reminders

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.example.tickstreak.data.repository.HabitRepository
import com.example.tickstreak.domain.model.Reminder
import java.time.ZonedDateTime

object ReminderScheduler {
    const val CHANNEL_ID = "habit_reminders"
    const val EXTRA_HABIT_ID = "extra_habit_id"
    const val EXTRA_REMINDER_ID = "extra_reminder_id"

    fun ensureNotificationChannel(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val existing = manager.getNotificationChannel(CHANNEL_ID)
        if (existing == null) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Habit Reminders",
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply {
                description = "Daily reminders for your scheduled habits"
            }
            manager.createNotificationChannel(channel)
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    suspend fun rescheduleAll(context: Context, repository: HabitRepository) {
        ensureNotificationChannel(context)
        val activeHabitIds = repository.getAllActiveHabitsOnce().map { it.id }.toSet()
        val reminders = repository.getAllRemindersOnce()
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        reminders.forEach { reminder ->
            cancelReminderAlarm(context, alarmManager, reminder.id)
            if (reminder.habitId in activeHabitIds && reminder.daysMask != 0) {
                scheduleNext(context, alarmManager, reminder)
            }
        }
    }

    fun scheduleNext(context: Context, alarmManager: AlarmManager, reminder: Reminder) {
        val triggerMillis = nextTriggerMillis(reminder) ?: return
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = ReminderReceiver.ACTION_SHOW_REMINDER
            putExtra(EXTRA_HABIT_ID, reminder.habitId)
            putExtra(EXTRA_REMINDER_ID, reminder.id)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            reminder.id.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val canExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }
        if (canExact) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, pi)
        } else {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, pi)
        }
    }

    private fun cancelReminderAlarm(context: Context, alarmManager: AlarmManager, reminderId: Long) {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = ReminderReceiver.ACTION_SHOW_REMINDER
        }
        val pi = PendingIntent.getBroadcast(
            context,
            reminderId.toInt(),
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
        )
        if (pi != null) {
            alarmManager.cancel(pi)
            pi.cancel()
        }
    }

    private fun nextTriggerMillis(reminder: Reminder): Long? {
        if (reminder.daysMask == 0) return null
        val now = ZonedDateTime.now()
        for (offsetDays in 0..7) {
            val candidateDate = now.toLocalDate().plusDays(offsetDays.toLong())
            val bitIndex = candidateDate.dayOfWeek.value - 1 // Mon=0..Sun=6
            if ((reminder.daysMask and (1 shl bitIndex)) == 0) continue
            val candidateZdt = candidateDate
                .atTime(reminder.hour.coerceIn(0, 23), reminder.minute.coerceIn(0, 59))
                .atZone(now.zone)
            if (candidateZdt.isAfter(now.plusSeconds(5))) {
                return candidateZdt.toInstant().toEpochMilli()
            }
        }
        return null
    }
}
