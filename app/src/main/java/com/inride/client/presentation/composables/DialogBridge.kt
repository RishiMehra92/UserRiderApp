package com.inride.client.presentation.composables

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Handler
import android.os.Looper
import android.view.ViewGroup
import android.view.Window
import android.view.WindowManager
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import com.google.android.material.bottomsheet.BottomSheetDialog

/**
 * Bridge object providing @JvmStatic methods so Java callers can show
 * Compose-based dialogs and bottom sheets without touching Compose APIs directly.
 */
object DialogBridge {

    // ─── Timeout Dialog (replaces dialog_timeout.xml) ────────────────

    @JvmStatic
    fun showTimeoutDialog(context: Context, onOk: Runnable) {
        val dialog = Dialog(context).apply {
            requestWindowFeature(Window.FEATURE_NO_TITLE)
            setCancelable(false)
            window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        }
        val composeView = ComposeView(context).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
            setContent {
                TimeoutDialogContent(
                    onOkClick = {
                        dialog.dismiss()
                        onOk.run()
                    }
                )
            }
        }
        dialog.setContentView(composeView)
        dialog.show()
        dialog.window?.setDimAmount(0.5f)
    }

    // ─── Fare Request Dialog (replaces dialog_fare_request.xml) ──────

    @JvmStatic
    fun showFareRequestDialog(
        context: Context,
        message: String,
        onDecline: Runnable,
        onAccept: Runnable
    ) {
        val dialog = Dialog(context, com.inride.client.R.style.Theme_DialogKeyboard).apply {
            setCancelable(true)
            setCanceledOnTouchOutside(true)
            window?.apply {
                setBackgroundDrawableResource(android.R.color.transparent)
                val params = attributes
                params.width = WindowManager.LayoutParams.MATCH_PARENT
                params.height = WindowManager.LayoutParams.MATCH_PARENT
                params.gravity = android.view.Gravity.CENTER
                attributes = params
                setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN)
            }
        }
        val composeView = ComposeView(context).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
            setContent {
                FareRequestDialogContent(
                    message = message,
                    onDeclineClick = {
                        onDecline.run()
                    },
                    onAcceptClick = {
                        onAccept.run()
                    }
                )
            }
        }
        dialog.setContentView(composeView)
        dialog.show()
        dialog.window?.setDimAmount(0.5f)
    }

    /**
     * Returns the Dialog instance so callers can dismiss it later.
     */
    @JvmStatic
    fun showFareRequestDialogReturning(
        context: Context,
        message: String,
        onDecline: Runnable,
        onAccept: Runnable
    ): Dialog {
        val dialog = Dialog(context, com.inride.client.R.style.Theme_DialogKeyboard).apply {
            setCancelable(true)
            setCanceledOnTouchOutside(true)
            window?.apply {
                setBackgroundDrawableResource(android.R.color.transparent)
                val params = attributes
                params.width = WindowManager.LayoutParams.MATCH_PARENT
                params.height = WindowManager.LayoutParams.MATCH_PARENT
                params.gravity = android.view.Gravity.CENTER
                attributes = params
                setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN)
            }
        }
        val composeView = ComposeView(context).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
            setContent {
                FareRequestDialogContent(
                    message = message,
                    onDeclineClick = { onDecline.run() },
                    onAcceptClick = { onAccept.run() }
                )
            }
        }
        dialog.setContentView(composeView)
        dialog.show()
        // Match scrim to Compose overlays (50% black)
        dialog.window?.setDimAmount(0.5f)
        return dialog
    }

    // ─── Offer Fare Bottom Sheet (replaces offer_fare_bottom_sheet_dialog_layout.xml) ──

    interface OfferFareCallback {
        fun onConfirm(price: String)
        fun onCancel()
    }

    @JvmStatic
    fun showOfferFareBottomSheet(
        context: Context,
        currency: String,
        callback: OfferFareCallback
    ): BottomSheetDialog {
        val bottomSheet = BottomSheetDialog(context).apply {
            setCancelable(false)
            window?.setSoftInputMode(
                WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE or
                        WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE
            )
        }
        val composeView = ComposeView(context).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
            setContent {
                OfferFareDialogContent(
                    currency = currency,
                    recommendedText = "",
                    reasonText = "",
                    onConfirmClick = { price -> callback.onConfirm(price) },
                    onBackClick = { bottomSheet.dismiss() },
                    onCancelClick = {
                        bottomSheet.dismiss()
                        callback.onCancel()
                    }
                )
            }
        }
        bottomSheet.setContentView(composeView)
        bottomSheet.show()
        bottomSheet.behavior.isDraggable = false
        bottomSheet.behavior.maxHeight = 600 * 3
        // Match scrim to Compose overlays (50% black)
        bottomSheet.window?.setDimAmount(0.5f)
        return bottomSheet
    }

    // ─── Card Instruction Dialog (replaces card_instruction_dialog.xml) ──

    @JvmStatic
    fun showCardInstructionDialog(context: Context) {
        val bottomSheet = BottomSheetDialog(context).apply {
            setCanceledOnTouchOutside(false)
            setCancelable(false)
        }
        val composeView = ComposeView(context).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
            setContent {
                CardInstructionDialogContent(
                    onGotItClick = { bottomSheet.dismiss() }
                )
            }
        }
        bottomSheet.setContentView(composeView)
        bottomSheet.show()
        bottomSheet.window?.setDimAmount(0.5f)
    }

    // ─── Card CVV Dialog (replaces card_cvv_dialog.xml) ──────────────

    @JvmStatic
    fun showCvvDialog(context: Context) {
        val bottomSheet = BottomSheetDialog(context).apply {
            setCanceledOnTouchOutside(false)
            setCancelable(false)
        }
        val composeView = ComposeView(context).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
            setContent {
                CardCvvDialogContent(
                    onGotItClick = { bottomSheet.dismiss() }
                )
            }
        }
        bottomSheet.setContentView(composeView)
        bottomSheet.show()
        bottomSheet.window?.setDimAmount(0.5f)
    }
}
