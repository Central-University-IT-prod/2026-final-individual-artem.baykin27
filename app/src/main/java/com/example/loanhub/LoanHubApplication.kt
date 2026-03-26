package com.example.loanhub

import android.app.Application
import com.example.loanhub.data.local.ApplicationSerializer
import com.example.loanhub.data.repository.ApplicationsRepository

class LoanHubApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        val prefs = getSharedPreferences("loanhub", MODE_PRIVATE)
        val json = prefs.getString("applications", "[]") ?: "[]"
        val loaded = ApplicationSerializer.fromJson(json)
        ApplicationsRepository.initWithLoaded(loaded)
        ApplicationsRepository.setPersistence(this)
    }
}
