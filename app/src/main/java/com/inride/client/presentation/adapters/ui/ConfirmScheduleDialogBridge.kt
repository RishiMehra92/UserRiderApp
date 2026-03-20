package com.inride.client.presentation.adapters.ui

import android.app.Dialog
import android.content.Context
import android.view.WindowManager
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import com.inride.client.presentation.theme.InRideTheme

object ConfirmScheduleDialogBridge {
    @JvmStatic
    fun showDialog(
        context: Context,
        pickupLocation: String = "233 main shayam nagar near mount carmal school indore",
        pickupTime: String = "",
        dropLocation: String = "233 main shayam nagar near mount carmal school indore",
        scheduleTime: String = "04 feb, 10:12 PM",
        onOkClick: () -> Unit = {},
        onManageRideClick: () -> Unit = {}
    ): Dialog {
        val dialog = Dialog(context, android.R.style.Theme_Translucent_NoTitleBar)
        dialog.setCancelable(true)
        dialog.setCanceledOnTouchOutside(false)

        val layoutParams = dialog.window?.attributes ?: WindowManager.LayoutParams()
        layoutParams.dimAmount = 0.6f
        dialog.window?.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
        dialog.window?.attributes = layoutParams

        val composeView = ComposeView(context).apply {
            setBackgroundColor(android.graphics.Color.TRANSPARENT)
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
            setContent {
                InRideTheme {
                    ConfirmScheduleDialogCompose(
                        pickupLocation = pickupLocation,
                        pickupTime = pickupTime,
                        dropLocation = dropLocation,
                        scheduleTime = scheduleTime,
                        onOkClick = {
                            onOkClick()
                            dialog.dismiss()
                        },
                        onManageRideClick = {
                            onManageRideClick()
                            dialog.dismiss()
                        }
                    )
                }
            }
        }

        dialog.setContentView(composeView)
        dialog.show()
        return dialog
    }
}
