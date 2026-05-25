package com.inride.client.core.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.ConcurrentLinkedQueue

object LogRepository {
    private const val MAX_LOG_LINES = 1000
    private val logQueue = ConcurrentLinkedQueue<String>()
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.getDefault())

    fun addLog(level: String, tag: String, message: String, throwable: Throwable? = null) {
        val timestamp = dateFormat.format(Date())
        val logLine = "$timestamp [$level] $tag: $message" + 
                (throwable?.let { "\n${android.util.Log.getStackTraceString(it)}" } ?: "")
        
        logQueue.add(logLine)
        
        // Keep queue size under MAX_LOG_LINES
        while (logQueue.size > MAX_LOG_LINES) {
            logQueue.poll()
        }
    }

    fun getLogs(): List<String> = logQueue.toList()

    fun clear() {
        logQueue.clear()
    }
}
