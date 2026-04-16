package com.inride.client.core.network.socket

import android.content.Context
import com.inride.client.core.common.Preferences
import com.inride.client.core.util.AppLogger
import com.inride.client.core.util.MyApplication

/**
 * Central policy for customer-app socket lifecycle.
 *
 * Rules:
 * - Connect sockets only when session is valid.
 * - Disconnect sockets on logout/session-expired/background.
 * - Reconnect sockets when app returns to foreground with valid session.
 */
object SocketSessionController {
    private val logger = AppLogger.create<SocketSessionController>()

    @JvmStatic
    fun hasValidSession(context: Context): Boolean {
        val accessToken = Preferences.get(context, Preferences.ACCESS_TOKEN)
        val userId = Preferences.get(context, Preferences.KEY_USER_ID)
        val safeToken = accessToken.isNotBlank() &&
            !accessToken.equals("null", true) &&
            !accessToken.equals("NA", true)
        val safeUserId = userId.isNotBlank() &&
            !userId.equals("null", true) &&
            !userId.equals("NA", true)
        return safeToken && safeUserId
    }

    @JvmStatic
    fun connectIfEligible(context: Context, reason: String = "unspecified"): Boolean {
        if (!hasValidSession(context)) {
            logger.i("connectIfEligible skipped: invalid session, reason=$reason")
            disconnect("invalid_session_$reason")
            return false
        }

        return try {
            val app = MyApplication.REF_SMART_APPLICATION ?: MyApplication.getInstance()
            app.getSocketManager()?.connectSocket(context.applicationContext)
            app.getSocketRequestManager()?.connectSocket(context.applicationContext)
            logger.i("Sockets connected, reason=$reason")
            true
        } catch (t: Throwable) {
            logger.e("connectIfEligible failed, reason=$reason", t)
            false
        }
    }

    @JvmStatic
    fun disconnect(reason: String = "unspecified") {
        try {
            val app = MyApplication.REF_SMART_APPLICATION ?: MyApplication.getInstance()
            app.getSocketManager()?.disconnectSocket()
            app.getSocketRequestManager()?.disconnectSocket()
            logger.i("Sockets disconnected, reason=$reason")
        } catch (t: Throwable) {
            logger.w("disconnect failed, reason=$reason", t)
        }
    }
}
