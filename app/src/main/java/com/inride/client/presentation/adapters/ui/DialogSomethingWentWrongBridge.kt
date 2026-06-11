package com.inride.client.presentation.adapters.ui

import android.app.Dialog
import android.content.Context
import android.view.WindowManager
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.LifecycleOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import androidx.savedstate.SavedStateRegistryOwner
import com.inride.client.presentation.theme.InRideTheme

object DialogSomethingWentWrongBridge {
    @JvmStatic
    fun showDialog(
        context: Context,
        title: String? = null,
        description: String? = null,
        onCloseClick: () -> Unit = {}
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
            val savedStateRegistry = activity as? androidx.savedstate.SavedStateRegistryOwner
            if (lifecycleOwner != null) {
                setViewTreeLifecycleOwner(lifecycleOwner)
            }
            if (savedStateRegistry != null) {
                setViewTreeSavedStateRegistryOwner(savedStateRegistry)
            }
            
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
            setContent {
                InRideTheme {
                    DialogSomethingWentWrongCompose(
                        title = title,
                        message = description,
                        onCancelClick = {
                            dialog.dismiss()
                        },
                        onTryAgainClick = {
                            onCloseClick()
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
