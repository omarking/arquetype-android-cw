package com.codeway.core.logging.crash

import com.codeway.core.logging.AppLogger
import timber.log.Timber

/**
 * Custom Timber Tree that captures errors and warnings into [AppLogger].
 * Plant this tree in the Application class for automatic crash/error logging.
 *
 * Usage in CodewayApp.onCreate():
 * ```
 * Timber.plant(CrashReportingTree(appLogger))
 * ```
 */
class CrashReportingTree(
    private val appLogger: AppLogger
) : Timber.Tree() {

    override fun log(priority: Int, tag: String?, message: String, t: Throwable?) {
        // Only capture warnings and errors
        if (priority < android.util.Log.WARN) return

        when (priority) {
            android.util.Log.WARN -> {
                appLogger.w(tag ?: "App", message, t?.message)
            }
            android.util.Log.ERROR -> {
                if (t != null) {
                    appLogger.crash(tag ?: "App", message, t)
                } else {
                    appLogger.e(tag ?: "App", message)
                }
            }
        }
    }
}
