package com.inride.client.presentation.adapters.ui

import android.app.Dialog
import android.content.Context
import android.view.WindowManager
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import com.inride.client.presentation.theme.InRideTheme

object DialogIssueBridge {
    @JvmStatic
    fun showDialog(
        context: Context,
        title: String = "Title",
        message: String = "Message",
        onOkClick: () -> Unit = {}
    ): Dialog {
        val dialog = Dialog(context, android.R.style.Theme_Translucent_NoTitleBar)
        dialog.setCancelable(true)
        dialog.setCanceledOnTouchOutside(true)

        val layoutParams = dialog.window?.attributes ?: WindowManager.LayoutParams()
        layoutParams.dimAmount = 0.6f
        dialog.window?.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
        dialog.window?.attributes = layoutParams

        val composeView = ComposeView(context).apply {
            setBackgroundColor(android.graphics.Color.TRANSPARENT)
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
            setContent {
                InRideTheme {
                    DialogIssueCompose(
                        title = title,
                        message = message,
                        onOkClick = {
                            onOkClick()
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
