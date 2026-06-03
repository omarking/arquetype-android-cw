package com.codeway.archetype

import android.app.Application
import com.codeway.core.logging.AppLogger
import com.codeway.core.logging.crash.CrashReportingTree
import dagger.hilt.android.HiltAndroidApp
import timber.log.Timber
import javax.inject.Inject

@HiltAndroidApp
class CodewayApp : Application() {

    @Inject
    lateinit var appLogger: AppLogger

    override fun onCreate() {
        super.onCreate()
        initTimber()
    }

    private fun initTimber() {
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }
        // Always plant crash reporting tree for DevTools visibility
        Timber.plant(CrashReportingTree(appLogger))
    }
}
