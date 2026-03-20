package com.inride.client.core.util

import android.app.Activity
import android.app.ProgressDialog
import android.content.Context
import android.graphics.drawable.AnimationDrawable
import android.util.Log
import android.view.View
import android.view.WindowManager
import android.widget.ImageView
import android.widget.RelativeLayout
import com.inride.client.R
import com.inride.client.presentation.adapters.ui.DialogLoadingBoxBridge

object DialogPopup {
    var progressDialog: ProgressDialog? = null

    fun showLoadingDialog(context: Context, message: String?) {
        try {
            if (isDialogShowing()) {
                dismissLoadingDialog()
            }

            if (context is Activity) {
                if (context.isFinishing) {
                    return
                }
            }

            progressDialog = DialogLoadingBoxBridge.showLoadingDialog(context)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /**
     * Dismisses above loading dialog
     */
    fun dismissLoadingDialog() {
        try {
            progressDialog?.let {
                it.dismiss()
                progressDialog = null
            }
        } catch (e: Exception) {
            Log.e("e", "=$e")
        }
    }

    fun isDialogShowing(): Boolean {
        return try {
            progressDialog?.isShowing == true
        } catch (e: Exception) {
            false
        }
    }
}
