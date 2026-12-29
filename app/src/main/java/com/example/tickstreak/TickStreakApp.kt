package com.example.tickstreak

import android.app.Application
import com.example.tickstreak.widget.MidnightReceiver
import com.example.tickstreak.widget.WidgetBridgeRegistrar
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class TickStreakApp : Application() {
    override fun onCreate() {
        super.onCreate()
        WidgetBridgeRegistrar.ensureRegistered()
        MidnightReceiver.scheduleNextMidnight(this)
    }
}
