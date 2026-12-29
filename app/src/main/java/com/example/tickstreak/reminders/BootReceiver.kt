package com.example.tickstreak.reminders

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.tickstreak.data.repository.HabitRepository
import com.example.tickstreak.widget.MidnightReceiver
import com.example.tickstreak.widget.WidgetUpdater
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {

    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface BootEntryPoint {
        fun repository(): HabitRepository
    }

    override fun onReceive(context: Context, intent: Intent) {
        val pending = goAsync()
        val entryPoint = EntryPointAccessors.fromApplication(
            context.applicationContext,
            BootEntryPoint::class.java,
        )
        CoroutineScope(Dispatchers.IO).launch {
            try {
                ReminderScheduler.rescheduleAll(context, entryPoint.repository())
                MidnightReceiver.scheduleNextMidnight(context)
                WidgetUpdater.updateAll(context)
            } finally {
                pending.finish()
            }
        }
    }
}
