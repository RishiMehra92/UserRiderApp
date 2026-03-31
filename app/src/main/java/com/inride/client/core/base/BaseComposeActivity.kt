package com.inride.client.core.base

import android.content.res.Configuration
import android.graphics.Color
import android.os.Bundle
import android.view.View
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.inride.client.core.common.Preferences
import com.inride.client.core.network.NetworkMonitor
import com.inride.client.core.network.NetworkState
import com.inride.client.presentation.compose.NetworkAwareContent
import com.inride.client.presentation.theme.InRideTheme
import kotlinx.coroutines.launch
import java.util.Locale

/**
 * Base class for all Compose-based activities.
 * Sets white status bar & navigation bar with dark icons to match app theme.
 * Automatically wraps content with a "No internet connection" banner.
 */
abstract class BaseComposeActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Apply saved locale so all Compose activities use the correct language
        applyLocale()

        // White status bar & navigation bar with dark icons
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or
            View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        window.statusBarColor = Color.WHITE
        window.navigationBarColor = Color.WHITE

        // Observe network state and update status bar color
        observeNetworkForStatusBar()
    }

    @Suppress("DEPRECATION")
    private fun applyLocale() {
        val lang = Preferences.get(this, Preferences.KEY_LANGUAGE)
        if (lang.isNullOrEmpty()) return
        val locale = Locale(lang)
        Locale.setDefault(locale)
        val config = Configuration(resources.configuration)
        config.setLocale(locale)
        resources.updateConfiguration(config, resources.displayMetrics)
    }

    private fun observeNetworkForStatusBar() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                NetworkMonitor.networkState.collect { state ->
                    when (state) {
                        NetworkState.DISCONNECTED -> {
                            window.statusBarColor = BANNER_RED
                            setLightStatusBar(false)
                        }
                        NetworkState.BACK_ONLINE -> {
                            window.statusBarColor = BANNER_GREEN
                            setLightStatusBar(false)
                        }
                        NetworkState.CONNECTED -> {
                            window.statusBarColor = Color.WHITE
                            setLightStatusBar(true)
                        }
                    }
                }
            }
        }
    }

    private fun setLightStatusBar(light: Boolean) {
        @Suppress("DEPRECATION")
        if (light) {
            window.decorView.systemUiVisibility =
                View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        } else {
            window.decorView.systemUiVisibility =
                window.decorView.systemUiVisibility and View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR.inv()
        }
    }

    /**
     * Call this instead of [setContent] to automatically wrap content with
     * the "No internet connection" banner and [InRideTheme].
     */
    protected fun setThemedContent(content: @Composable () -> Unit) {
        setContent {
            InRideTheme {
                NetworkAwareContent {
                    content()
                }
            }
        }
    }

    companion object {
        private const val BANNER_RED = 0xFFC91D2B.toInt()
        private const val BANNER_GREEN = 0xFF32BB78.toInt()
    }
}
