package com.inride.client.presentation.adapters.ui

import android.app.Dialog
import android.content.Context
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.fragment.app.Fragment
import com.google.android.material.bottomsheet.BottomSheetDialog

/**
 * Bridge utility class to simplify Compose integration in XML-based activities and fragments
 * Provides factory methods for creating Dialog and BottomSheetDialog with Compose content
 */
object ComposableCompilerBridge {

    /**
     * Create a Dialog with Compose content
     * Usage:
     * ```
     * ComposableCompilerBridge.createDialog(context) {
     *     DeleteAddressDialog(
     *         onConfirm = { /* handle */ },
     *         onCancel = { /* handle */ }
     *     )
     * }
     * ```
     */
    fun createDialog(
        context: Context,
        onDismiss: () -> Unit = {},
        content: @androidx.compose.runtime.Composable () -> Unit
    ): Dialog {
        val dialog = Dialog(context)
        val composeView = ComposeView(context).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent(content)
        }
        dialog.setContentView(composeView)
        dialog.setOnDismissListener { onDismiss() }
        return dialog
    }

    /**
     * Create a BottomSheetDialog with Compose content
     * Usage:
     * ```
     * ComposableCompilerBridge.createBottomSheetDialog(context) {
     *     FareRequestDialog(
     *         onRequestClick = { fare -> /* handle */ },
     *         onCancelClick = { /* handle */ }
     *     )
     * }
     * ```
     */
    fun createBottomSheetDialog(
        context: Context,
        onDismiss: () -> Unit = {},
        content: @androidx.compose.runtime.Composable () -> Unit
    ): BottomSheetDialog {
        val dialog = BottomSheetDialog(context)
        val composeView = ComposeView(context).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent(content)
        }
        dialog.setContentView(composeView)
        dialog.setOnDismissListener { onDismiss() }
        return dialog
    }

    /**
     * Create a Dialog for Fragment usage
     */
    fun Fragment.createComposeDialog(
        content: @androidx.compose.runtime.Composable () -> Unit
    ): Dialog {
        return createDialog(requireContext(), content = content)
    }

    /**
     * Create a BottomSheetDialog for Fragment usage
     */
    fun Fragment.createComposeBottomSheetDialog(
        content: @androidx.compose.runtime.Composable () -> Unit
    ): BottomSheetDialog {
        return createBottomSheetDialog(requireContext(), content = content)
    }
}

/**
 * Extension functions for easy Java integration
 */

/**
 * Java-friendly wrapper for creating dialogs
 * Usage in Java:
 * ```
 * Dialog dialog = ComposeBridgeJava.createDeleteAddressDialog(
 *     this,
 *     () -> deleteAddress(),
 *     this::dismissDialog
 * );
 * dialog.show();
 * ```
 */
object ComposeBridgeJava {

    interface OnClickListener {
        fun onClick()
    }

    interface OnConfirmListener {
        fun onConfirm(value: String)
    }

    /**
     * Create Delete Address confirmation dialog
     */
    fun createDeleteAddressDialog(
        context: Context,
        onConfirm: OnClickListener,
        onCancel: OnClickListener
    ): Dialog {
        return ComposableCompilerBridge.createDialog(context) {
            DeleteAddressDialog(
                onConfirm = { onConfirm.onClick() },
                onCancel = { onCancel.onClick() }
            )
        }
    }

    /**
     * Create Fare Request dialog
     */
    fun createFareRequestDialog(
        context: Context,
        onRequest: OnConfirmListener,
        onCancel: OnClickListener,
        isLoading: Boolean = false
    ): BottomSheetDialog {
        return ComposableCompilerBridge.createBottomSheetDialog(context) {
            FareRequestDialog(
                onRequestClick = { fare -> onRequest.onConfirm(fare) },
                onCancelClick = { onCancel.onClick() },
                isLoading = isLoading
            )
        }
    }

    /**
     * Create Timeout dialog
     */
    fun createTimeoutDialog(
        context: Context,
        onConfirm: OnClickListener
    ): Dialog {
        return ComposableCompilerBridge.createDialog(context) {
            TimeoutDialog(
                onConfirm = { onConfirm.onClick() }
            )
        }
    }

    /**
     * Create Change Location dialog
     */
    fun createChangeLocationDialog(
        context: Context,
        pickupLocation: String,
        dropLocation: String,
        oldFare: String,
        newFare: String,
        onConfirm: OnClickListener,
        onCancel: OnClickListener
    ): Dialog {
        return ComposableCompilerBridge.createDialog(context) {
            ChangeLocationDialog(
                pickupLocation = pickupLocation,
                dropLocation = dropLocation,
                oldFare = oldFare,
                newFare = newFare,
                onConfirm = { onConfirm.onClick() },
                onCancel = { onCancel.onClick() }
            )
        }
    }
}
