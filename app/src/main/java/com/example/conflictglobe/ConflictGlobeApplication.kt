package com.example.conflictglobe

import android.app.Application

class ConflictGlobeApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        ThemePreferences.applySavedTheme(this)
    }
}
