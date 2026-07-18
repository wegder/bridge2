package com.candle.bridge

import android.app.Application
import com.candle.bridge.data.database.AppDatabase

class BridgeApplication : Application() {

    val database: AppDatabase by lazy {
        AppDatabase.getInstance(this)
    }

    companion object {
        lateinit var instance: BridgeApplication
            private set
    }

    override fun onCreate() {
        super.onCreate()
        instance = this
    }
}
