package com.inride.client.presentation.adapters.ui

import android.app.Dialog
import android.content.Context
import android.view.WindowManager
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import com.inride.client.presentation.theme.InRideTheme

object DialogPromoCodeBridge {
    @JvmStatic
    fun showDialog(
        context: Context,
        initialCode: String = "",
        isApplyEnabled: Boolean = false,
        onCodeChange: ((String) -> Unit)? = null,
        onApplyClick: (() -> Unit)? = null,
        onCloseClick: (() -> Unit)? = null
    ): Dialog {
        val dialog = Dialog(context, android.R.style.Theme_Translucent_NoTitleBar)
        dialog.setCancelable(false)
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
                    DialogPromoCodeCompose(
                        initialCode = initialCode,
                        isApplyEnabled = isApplyEnabled,
                        onCodeChange = { code ->
                            onCodeChange?.invoke(code)
                        },
                        onApplyClick = {
                            onApplyClick?.invoke()
                        },
                        onCloseClick = {
                            onCloseClick?.invoke()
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
