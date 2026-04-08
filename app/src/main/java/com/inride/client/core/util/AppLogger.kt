package com.inride.client.core.util
import android.util.Log

/**
 * A generic logger class that uses the class name as the default tag.
 * Usage: val logger = AppLogger.create<MyClass>()
 */
class AppLogger<T : Any>(private val clazz: Class<T>) {

    // --- Developer-level Logging ---
    fun v(message: String) {
        Log.v(clazz.simpleName, message)
    }

    fun d(message: String) {
        Log.d(clazz.simpleName, message)
    }

    fun i(message: String) {
        Log.i(clazz.simpleName, message)
    }

    fun w(message: String) {
        Log.w(clazz.simpleName, message)
    }

    fun w(message: String, throwable: Throwable) {
        Log.w(clazz.simpleName, message, throwable)
    }

    fun e(message: String) {
        Log.e(clazz.simpleName, message)
    }

    fun e(message: String, throwable: Throwable) {
        Log.e(clazz.simpleName, message, throwable)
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
