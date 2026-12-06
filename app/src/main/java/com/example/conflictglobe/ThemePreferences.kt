package com.example.conflictglobe

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate

object ThemePreferences {

    private const val PREFS = "app_settings"
    private const val KEY = "theme_mode"

    fun getMode(context: Context): Int {
        return context.getSharedPreferences(
            PREFS,
            Context.MODE_PRIVATE
        ).getInt(
            KEY,
            AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        )
    }

    fun setMode(context: Context, mode: Int) {
        context.getSharedPreferences(
            PREFS,
            Context.MODE_PRIVATE
        ).edit().putInt(KEY, mode).apply()

        AppCompatDelegate.setDefaultNightMode(mode)
    }

    fun applySavedTheme(context: Context) {
        AppCompatDelegate.setDefaultNightMode(
            getMode(context)
        )
    }
}
