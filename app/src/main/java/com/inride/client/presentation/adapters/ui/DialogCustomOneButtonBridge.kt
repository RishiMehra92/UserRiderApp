package com.inride.client.presentation.adapters.ui

import android.app.Dialog
import android.content.Context
import android.view.WindowManager
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.inride.client.presentation.theme.InRideTheme

object DialogCustomOneButtonBridge {
    @JvmStatic
    fun showDialog(
        context: Context,
        title: String = "",
        message: String = "",
        buttonText: String = "OK",
        onButtonClick: () -> Unit = {}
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
                    DialogCustomOneButtonCompose(
                        title = title,
                        message = message,
                        buttonText = buttonText,
                        onButtonClick = {
                            onButtonClick()
                            dialog.dismiss()
                        }
                    )
                }
            }
        }

        dialog.setContentView(composeView)

        // Find activity and lifecycle owners from context wrappers
        var currentContext = context
        var activity: android.app.Activity? = null
        while (currentContext is android.content.ContextWrapper) {
            if (currentContext is android.app.Activity) {
                activity = currentContext
                break
            }
            currentContext = currentContext.baseContext
        }
        
        val lifecycleOwner = activity as? androidx.lifecycle.LifecycleOwner
        val savedStateRegistryOwner = activity as? androidx.savedstate.SavedStateRegistryOwner
        dialog.window?.decorView?.let { decorView ->
            if (lifecycleOwner != null) {
                decorView.setViewTreeLifecycleOwner(lifecycleOwner)
            }
            if (savedStateRegistryOwner != null) {
                decorView.setViewTreeSavedStateRegistryOwner(savedStateRegistryOwner)
            }
        }

        dialog.show()
        return dialog
    }
}
