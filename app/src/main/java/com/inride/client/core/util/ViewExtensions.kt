package com.inride.client.core.util

import android.os.SystemClock
import android.view.View
import androidx.compose.foundation.Indication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material3.ripple
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import com.inride.client.presentation.theme.InRideColors

/**
 * Extension function for setting up click listener with a default debounce of 600ms.
 */
fun View.setSafeOnClickListener(onSafeClick: (View) -> Unit) {
    val safeClickListener = SafeClickListener {
        onSafeClick(it)
    }
    setOnClickListener(safeClickListener)
}

fun View.setOnSingleClickListener(debounceTime: Long = 600L, action: (View) -> Unit) {
    val safeClickListener = SafeClickListener(defaultInterval = debounceTime.toInt()) {
        action(it)
    }
    setOnClickListener(safeClickListener)
}

fun Modifier.singleClick(
    debounceTime: Long = 700L,
    enabled: Boolean = true,
    isRound: Boolean = false,
    onClickLabel: String? = null,
    role: Role? = null,
    rippleColor: Color = InRideColors.RippleColor,
    onClick: () -> Unit
): Modifier = composed {

    var lastClickTime by remember { mutableLongStateOf(0L) }

    // Using new Material3 ripple API (fixes deprecation error in Compose 1.7+)
    val rippleIndication = ripple(
        bounded = !isRound,
        color = rippleColor
    )

    this.clickable(
        enabled = enabled,
        onClickLabel = onClickLabel,
        role = role,
        interactionSource = remember { MutableInteractionSource() },
        indication = rippleIndication
    ) {
        val currentTime = SystemClock.elapsedRealtime()
        if (currentTime - lastClickTime > debounceTime) {
            lastClickTime = currentTime
            onClick()
        }
    }
}

/**
 * Debounced click without ripple effect.
 */
fun Modifier.singleNoRippleClick(
    debounceTime: Long = 700L,
    enabled: Boolean = true,
    onClickLabel: String? = null,
    role: Role? = null,
    onClick: () -> Unit
): Modifier = composed {
    var lastClickTime by remember { mutableLongStateOf(0L) }
    
    this.clickable(
        enabled = enabled,
        onClickLabel = onClickLabel,
        role = role,
        interactionSource = remember { MutableInteractionSource() },
        indication = null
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