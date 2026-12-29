package com.example.tickstreak.widget

import android.content.Context

object WidgetPrefs {
    private const val PREF_NAME = "tickstreak_widget_prefs"
    private const val KEY_PREFIX = "widget_habit_"

    fun saveHabitId(context: Context, appWidgetId: Int, habitId: Long) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putLong("$KEY_PREFIX$appWidgetId", habitId)
            .apply()
    }

    fun getHabitId(context: Context, appWidgetId: Int): Long {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getLong("$KEY_PREFIX$appWidgetId", -1L)
    }

    fun removeHabitId(context: Context, appWidgetId: Int) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .remove("$KEY_PREFIX$appWidgetId")
            .apply()
    }
}
