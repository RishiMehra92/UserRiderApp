package com.inride.client.core.base

import android.graphics.Color
import android.os.Bundle
import android.view.View
import androidx.activity.ComponentActivity

/**
 * Base class for all Compose-based activities.
 * Sets white status bar & navigation bar with dark icons to match app theme.
 */
abstract class BaseComposeActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // White status bar & navigation bar with dark icons
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or
            View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        window.statusBarColor = Color.WHITE
        window.navigationBarColor = Color.WHITE
    }
}
