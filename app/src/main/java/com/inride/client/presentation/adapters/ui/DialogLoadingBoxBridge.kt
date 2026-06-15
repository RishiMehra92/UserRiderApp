package com.inride.client.presentation.adapters.ui

import android.app.ProgressDialog
import android.content.Context
import android.view.WindowManager
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.inride.client.presentation.theme.InRideTheme

object DialogLoadingBoxBridge {
    @JvmStatic
    fun showLoadingDialog(context: Context): ProgressDialog {
        val progressDialog = ProgressDialog(context, android.R.style.Theme_Translucent_NoTitleBar)
        progressDialog.show()

        val layoutParams = progressDialog.window?.attributes ?: WindowManager.LayoutParams()
        layoutParams.dimAmount = 0.6f
        progressDialog.window?.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
        progressDialog.window?.attributes = layoutParams

        progressDialog.setCancelable(false)

        val composeView = ComposeView(context).apply {
            setBackgroundColor(android.graphics.Color.TRANSPARENT)
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
            
            if (context is androidx.lifecycle.LifecycleOwner) {
                this.setViewTreeLifecycleOwner(context)
            }
            if (context is androidx.lifecycle.ViewModelStoreOwner) {
                this.setViewTreeViewModelStoreOwner(context)
            }
            if (context is androidx.savedstate.SavedStateRegistryOwner) {
                this.setViewTreeSavedStateRegistryOwner(context)
            }
            
            setContent {
                InRideTheme {
                    DialogLoadingBoxCompose()
                }
            }
        }

        progressDialog.setContentView(composeView)
        return progressDialog
    }

    @JvmStatic
    fun dismissLoadingDialog(progressDialog: ProgressDialog?) {
        try {
            progressDialog?.let {
                if (it.isShowing) {
                    it.dismiss()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
