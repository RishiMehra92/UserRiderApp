package com.inride.client.core.util

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter
import java.util.Date

class CustomCrashHandler(
    private val context: Context,
    private val defaultHandler: Thread.UncaughtExceptionHandler?
) : Thread.UncaughtExceptionHandler {

    override fun uncaughtException(thread: Thread, throwable: Throwable) {
        try {
            // 1. Capture stack trace
            val stackTraceWriter = StringWriter()
            throwable.printStackTrace(PrintWriter(stackTraceWriter))
            val stackTrace = stackTraceWriter.toString()

            // 2. Fetch app version info
            var appVersionName = ""
            var appVersionCode = 0
            try {
                val pInfo = context.packageManager.getPackageInfo(context.packageName, 0)
                appVersionName = pInfo.versionName ?: ""
                @Suppress("DEPRECATION")
                appVersionCode = pInfo.versionCode
            } catch (e: PackageManager.NameNotFoundException) {
                e.printStackTrace()
            }

            // 3. Format detailed report
            val report = """
                Crash Time: ${Date()}
                Thread Name: ${thread.name}
                Device Brand: ${Build.BRAND}
                Device Manufacturer: ${Build.MANUFACTURER}
                Device Model: ${Build.MODEL}
                Android Version: ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})
                App Version Name: $appVersionName
                App Version Code: $appVersionCode
                ------------------ STACK TRACE ------------------
                $stackTrace
            """.trimIndent()

            // 4. Save synchronously to internal storage
            val file = File(context.filesDir, "pending_crash_log.txt")
            file.writeText(report)
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // 5. Pass control back to default exception handler (so Firebase Crashlytics still logs it)
        defaultHandler?.uncaughtException(thread, throwable)
    }
}
