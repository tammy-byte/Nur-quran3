package com.nurquran.app

import android.app.Application
import com.nurquran.core.database.QuranSeedInitializer
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class NurQuranApp : Application() {

    @Inject lateinit var seedInitializer: QuranSeedInitializer
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        appScope.launch {
            seedInitializer.ensureSeeded()
        }
    }
}