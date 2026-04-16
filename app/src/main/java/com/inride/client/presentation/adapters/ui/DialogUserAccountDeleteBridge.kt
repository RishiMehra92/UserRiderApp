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

/*
object DialogUserAccountDeleteBridge {
    @JvmStatic
    fun showDialog(
        context: Context,
        onDeleteClick: () -> Unit = {},
        onBackClick: () -> Unit = {}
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
            
            // Fix: set lifecycle and saved state registry owners so Compose can recompose
            (context as? LifecycleOwner)?.let { setViewTreeLifecycleOwner(it) }
            (context as? SavedStateRegistryOwner)?.let { setViewTreeSavedStateRegistryOwner(it) }
            
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
            setContent {
                InRideTheme {
                    DialogUserAccountDeleteCompose(
                        onDeleteClick = {
                            onDeleteClick()
                            dialog.dismiss()
                        },
                        onBackClick = {
                            onBackClick()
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
*/
