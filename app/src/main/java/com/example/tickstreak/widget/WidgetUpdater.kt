package com.example.tickstreak.widget

import android.content.Context

object WidgetUpdater {
    suspend fun updateAll(context: Context) {
        // Implemented when Glance widgets are registered
        TickStreakWidgetBridge.refreshAll(context)
    }
}

object TickStreakWidgetBridge {
    var refresher: (suspend (Context) -> Unit)? = null

    suspend fun refreshAll(context: Context) {
        refresher?.invoke(context)
    }
}
