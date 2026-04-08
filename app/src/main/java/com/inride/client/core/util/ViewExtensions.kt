package com.inride.client.core.util

import android.os.SystemClock
import android.view.View
import androidx.compose.foundation.Indication
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.semantics.Role

/**
 * Extension function for setting up click listener with a default debounce of 600ms.
 */
fun View.setSafeOnClickListener(onSafeClick: (View) -> Unit) {
    val safeClickListener = SafeClickListener {
        onSafeClick(it)
    }
    setOnClickListener(safeClickListener)
}

/**
 * Alternative name for consistency, maps to setSafeOnClickListener.
 */
fun View.setOnSingleClickListener(debounceTime: Long = 600L, action: (View) -> Unit) {
    val safeClickListener = SafeClickListener(defaultInterval = debounceTime.toInt()) {
        action(it)
    }
    setOnClickListener(safeClickListener)
}

/**
 * Compose Modifier extension to handle single clicks with a default debounce.
 * Now supports standard clickable parameters and uses the theme's default indication (ripple).
 */
fun Modifier.singleClick(
    debounceTime: Long = 600L,
    enabled: Boolean = true,
    onClickLabel: String? = null,
    role: Role? = null,
    indication: Indication? = null, // Will use LocalIndication.current by default inside composed
    onClick: () -> Unit
): Modifier = composed {
    var lastClickTime by remember { mutableStateOf(0L) }
    val currentIndication = indication ?: LocalIndication.current
    
    this.clickable(
        enabled = enabled,
        onClickLabel = onClickLabel,
        role = role,
        interactionSource = remember { MutableInteractionSource() },
        indication = currentIndication
    ) {
        val currentTime = SystemClock.elapsedRealtime()
        if (currentTime - lastClickTime > debounceTime) {
            lastClickTime = currentTime
            onClick()
        }
    }
}

/**
 * Internal helper for traditional View debouncing.
 */
class SafeClickListener(
    private var defaultInterval: Int = 600,
    private val onSafeClick: (View) -> Unit
) : View.OnClickListener {
    private var lastTimeClicked: Long = 0
    override fun onClick(v: View) {
        if (SystemClock.elapsedRealtime() - lastTimeClicked < defaultInterval) {
            return
        }
        lastTimeClicked = SystemClock.elapsedRealtime()
        onSafeClick(v)
    }
}

