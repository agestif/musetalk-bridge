package com.agestif.musetalk

import android.app.Application
import com.agestif.musetalk.data.BridgeRepository
import com.agestif.musetalk.data.SettingsStore

/**
 * Application + manual DI container (kotlin-pro: manual DI is fine for
 * small apps; no Hilt to keep the build lean and the graph explicit).
 */
class MuseTalkApp : Application() {
    lateinit var settingsStore: SettingsStore
        private set
    lateinit var bridgeRepository: BridgeRepository
        private set

    override fun onCreate() {
        super.onCreate()
        settingsStore = SettingsStore(applicationContext)
        bridgeRepository = BridgeRepository()
    }
}
