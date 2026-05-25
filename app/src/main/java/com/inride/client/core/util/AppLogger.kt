package com.inride.client.core.util
import android.util.Log
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.inride.client.BuildConfig

/**
 * A generic logger class that uses the class name as the default tag.
 *
 * ALL log levels (v/d/i/w/e) are suppressed in release builds to eliminate
 * string allocation and I/O overhead on every GPS event, marker refresh, etc.
 *
 * Real errors in production are reported to Crashlytics via recordException()
 * so they remain observable without logcat overhead.
 *
 * Usage: val logger = AppLogger.create<MyClass>()
 */
class AppLogger<T : Any>(private val clazz: Class<T>) {

    // --- Developer-level Logging (debug builds only) ---
    fun v(message: String) {
        if (BuildConfig.DEBUG) {
            LogRepository.addLog("VERBOSE", clazz.simpleName, message)
            Log.v(clazz.simpleName, message)
        }
    }

    fun d(message: String) {
        if (BuildConfig.DEBUG) {
            LogRepository.addLog("DEBUG", clazz.simpleName, message)
            Log.d(clazz.simpleName, message)
        }
    }

    fun i(message: String) {
        if (BuildConfig.DEBUG) {
            LogRepository.addLog("INFO", clazz.simpleName, message)
            Log.i(clazz.simpleName, message)
        }
    }

    fun w(message: String) {
        if (BuildConfig.DEBUG) {
            LogRepository.addLog("WARN", clazz.simpleName, message)
            Log.w(clazz.simpleName, message)
        }
    }

    fun w(message: String, throwable: Throwable) {
        if (BuildConfig.DEBUG) {
            LogRepository.addLog("WARN", clazz.simpleName, message, throwable)
            Log.w(clazz.simpleName, message, throwable)
        }
    }

    // --- Error logging ---
    // In debug: prints to logcat so developers see it immediately.
    // In release: recorded to Crashlytics (non-fatal) for crash observability
    //             without the logcat I/O overhead on every production device.
    fun e(message: String) {
        if (BuildConfig.DEBUG) {
            LogRepository.addLog("ERROR", clazz.simpleName, message)
            Log.e(clazz.simpleName, message)
        } else {
            try {
                FirebaseCrashlytics.getInstance().log("${clazz.simpleName}: $message")
            } catch (_: Exception) { /* Crashlytics not initialised yet */ }
        }
    }

    fun e(message: String, throwable: Throwable) {
        if (BuildConfig.DEBUG) {
            LogRepository.addLog("ERROR", clazz.simpleName, message, throwable)
            Log.e(clazz.simpleName, message, throwable)
        } else {
            try {
                val crashlytics = FirebaseCrashlytics.getInstance()
                crashlytics.log("${clazz.simpleName}: $message")
                crashlytics.recordException(throwable)
            } catch (_: Exception) { /* Crashlytics not initialised yet */ }
        }
    }

    companion object {
        /**
         * Creates an AppLogger instance for the specified class (Kotlin).
         */
        inline fun <reified T : Any> create() = AppLogger(T::class.java)

        /**
         * Creates an AppLogger instance for the specified class (Java/General).
         */
        @JvmStatic
        fun <T : Any> create(clazz: Class<T>): AppLogger<T> = AppLogger(clazz)
    }
}
