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

            progressDialog = ProgressDialog(context, android.R.style.Theme_Translucent_NoTitleBar).apply {
                show()
                window?.let { win ->
                    val layoutParams = win.attributes
                    layoutParams.dimAmount = 0.6f
                    win.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
                }
                setCancelable(false)
                setContentView(R.layout.dialog_loading_box)
                
                val frameLayout = findViewById<RelativeLayout>(R.id.dlgProgress)
                if (context is Activity) {
                    ASSL(context, frameLayout, 1134, 720, false)
                }
                
                val loader = findViewById<View>(R.id.ivAnimation)
                if (loader is ImageView) {
                    loader.setBackgroundResource(R.drawable.loader_new_frame_anim)
                    loader.post {
                        (loader.background as? AnimationDrawable)?.start()
                    }
                }
            }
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
