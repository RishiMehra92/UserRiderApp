package com.inride.client.core.util

import android.content.Context
import android.widget.Toast

/**
 * A centralized utility for showing standard Android Toasts.
 */
object AppToast {

    /**
     * Shows a short duration toast.
     */
    fun show(context: Context, message: String) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }

    /**
     * Shows a long duration toast.
     */
    fun showLong(context: Context, message: String) {
        Toast.makeText(context, message, Toast.LENGTH_LONG).show()
    }

    /**
     * Shows a toast from a resource ID.
     */
    fun show(context: Context, resId: Int) {
        Toast.makeText(context, context.getString(resId), Toast.LENGTH_SHORT).show()
    }
}
