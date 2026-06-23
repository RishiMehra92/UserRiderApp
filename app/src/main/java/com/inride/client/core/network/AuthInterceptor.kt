package com.inride.client.core.network

import android.content.Context
import android.content.Intent
import com.inride.client.core.util.AppLogger
import com.inride.client.core.common.Preferences
import com.inride.client.presentation.activity.SessionExpiredActivity
import okhttp3.Interceptor
import okhttp3.Response

/**
 * OkHttp interceptor that globally handles HTTP 401 Unauthorized responses.
 *
 * When any API returns HTTP 401, the interceptor:
 * 1. Clears user session (preferences)
 * 2. Navigates to ChooseLoginActivity (login type screen)
 *
 * This avoids showing "Something went wrong" dialogs for auth failures.
 *
 * Thread-safe: Uses a flag to prevent multiple simultaneous redirects.
 */
class AuthInterceptor(private val context: Context) : Interceptor {
    private val logger = AppLogger.create<AuthInterceptor>()

    companion object {
        @Volatile
        private var isRedirecting = false
        @Volatile
        private var lastRedirectAtMs: Long = 0L
    }

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val response = chain.proceed(request)

        if (response.code == 401 && !isRedirecting) {
            logger.w("HTTP 401 received for: ${request.url}")

            // Skip redirect for initial auth endpoints (phone login, OTP) where 401
            // means "wrong credentials", not "expired session".
            // Note: login_using_access_token SHOULD trigger redirect (token expired).
            val path = request.url.encodedPath
            if (path.contains("verify_otp") || path.contains("send_otp") ||
                path.contains("google_login") || path.contains("social_login") ||
                path.contains("logout_user") || path.contains("delete_account") ||
                path.contains("turn-credentials") || path.contains("call/active") ||
                (path.endsWith("/login") && !path.contains("access_token"))
            ) {
                logger.d("Skipping redirect for auth endpoint: $path")
                return response
            }

            // If user is already logged out, avoid redirect loops.
            val accessToken = Preferences.get(context, Preferences.ACCESS_TOKEN)
            if (accessToken.isNullOrBlank()) {
                logger.d("Skipping 401 redirect because access token is already cleared")
                return response
            }

            synchronized(this) {
                if (!isRedirecting) {
                    val now = System.currentTimeMillis()
                    if (now - lastRedirectAtMs < 15_000L) {
                        logger.d("Skipping duplicate 401 redirect within cooldown window")
                        return response
                    }
                    isRedirecting = true
                    lastRedirectAtMs = now
                    try {
                        Preferences.clearPreference(context)
                        val intent = Intent(context, SessionExpiredActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                            putExtra("no_anim", "yes")
                        }
                        context.startActivity(intent)
                    } catch (e: Exception) {
                        logger.e("Failed to redirect to login", e)
                    } finally {
                        // Reset after a short delay to allow activity transition
                        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                            isRedirecting = false
                        }, 3000)
                    }
                }
            }
        }

        return response
    }
}
