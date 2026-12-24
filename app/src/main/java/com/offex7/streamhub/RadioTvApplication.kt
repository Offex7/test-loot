package com.offex7.streamhub

import android.app.Application
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking

class RadioTvApplication : Application() {
    @Volatile private var safeModeRequested = false

    override fun onCreate() {
        super.onCreate()
        CrashLogger.install(this)

        safeModeRequested = runCatching {
            runBlocking(Dispatchers.IO) {
                SettingsStore(applicationContext).activateSafeModeIfNeeded()
            }
        }.onFailure {
            CrashLogger.logHandled("Safe Mode state could not be read; continuing with a clean UI route", it)
        }.getOrDefault(false)

        if (safeModeRequested) {
            Log.w("RadioTvApplication", "Safe Mode activated after consecutive cold-start crashes")
            LogExporter.log("Safe Mode activated on this launch")
        }
    }

    fun consumeSafeModeRequest(): Boolean {
        val requested = safeModeRequested
        safeModeRequested = false
        return requested
    }
}
