package com.inride.client.presentation.dialog

import android.app.Activity
import android.app.AlertDialog
import android.app.Dialog
import android.app.ProgressDialog
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.drawable.AnimationDrawable
import android.location.LocationManager
import android.net.Uri
import android.text.method.LinkMovementMethod
import android.util.Log
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView

import com.inride.client.R


object DialogPopup {

    @JvmField
    var dialog: Dialog? = null

    @JvmStatic
    fun alertPopup(activity: Context, title: String, message: String) {
        try {
            val resolvedTitle = if (title.equals("", ignoreCase = true)) {
                activity.resources.getString(R.string.alert)
            } else title

            dialog = Dialog(activity, android.R.style.Theme_Translucent_NoTitleBar)
            dialog!!.setContentView(R.layout.dialog_custom_one_button)

            val frameLayout = dialog!!.findViewById<RelativeLayout>(R.id.rv)
            val layoutParams = dialog!!.window!!.attributes
            layoutParams.dimAmount = 0.6f
            dialog!!.window!!.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
            dialog!!.setCancelable(true)
            dialog!!.setCanceledOnTouchOutside(true)

            val relativeLayoutInner = dialog!!.findViewById<RelativeLayout>(R.id.relativeLayoutInner)
            val textHead = dialog!!.findViewById<TextView>(R.id.textHead)
            val textMessage = dialog!!.findViewById<TextView>(R.id.textMessage)

            textMessage.movementMethod = LinkMovementMethod.getInstance()
            textMessage.text = message
            textHead.visibility = View.GONE

            val btnOk = dialog!!.findViewById<Button>(R.id.btnOk)

            val dismissOnClickListener = View.OnClickListener { dialog!!.dismiss() }
            btnOk.setOnClickListener(dismissOnClickListener)
            frameLayout.setOnClickListener(dismissOnClickListener)
            relativeLayoutInner.setOnClickListener { }

            if (dialog != null && activity != null) {
                dialog!!.show()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    @JvmStatic
    fun trim(s: CharSequence): CharSequence {
        if (s.isEmpty()) return ""

        var start = 0
        var end = s.length
        while (start < end && Character.isWhitespace(s[start])) {
            start++
        }
        while (end > start && Character.isWhitespace(s[end - 1])) {
            end--
        }
        return s.subSequence(start, end)
    }

    @JvmStatic
    fun dismissAlertPopup() {
        try {
            if (dialog != null && dialog!!.isShowing) {
                dialog!!.dismiss()
            }
        } catch (e: Exception) {
            // ignored
        }
    }

    @JvmField
    var progressDialog: ProgressDialog? = null

    @JvmStatic
    fun showLoadingDialog(context: Context, message: String) {
        try {
            if (isDialogShowing()) {
                dismissLoadingDialog()
            }

            if (context is Activity) {
                if (context.isFinishing) return
            }

            progressDialog = ProgressDialog(context, android.R.style.Theme_Translucent_NoTitleBar)
            progressDialog!!.show()
            val layoutParams = progressDialog!!.window!!.attributes
            layoutParams.dimAmount = 0.6f
            progressDialog!!.window!!.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
            progressDialog!!.setCancelable(false)
            progressDialog!!.setContentView(R.layout.dialog_loading_box)

            val loader = progressDialog!!.findViewById<View>(R.id.ivAnimation)
            if (loader is ImageView) {
                loader.setBackgroundResource(R.drawable.loader_new_frame_anim)
                loader.post {
                    val frameAnimation = loader.background as AnimationDrawable
                    frameAnimation.start()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    @JvmStatic
    fun isDialogShowing(): Boolean {
        return try {
            progressDialog?.isShowing ?: false
        } catch (e: Exception) {
            false
        }
    }

    @JvmStatic
    fun dismissLoadingDialog() {
        try {
            if (progressDialog != null) {
                progressDialog!!.dismiss()
                progressDialog = null
            }
        } catch (e: Exception) {
            Log.e("e", "=$e")
        }
    }

    @JvmStatic
    fun showLoadingDialogNewInstance(context: Context, message: String): ProgressDialog? {
        return try {
            if (context is Activity) {
                if (context.isFinishing) return null
            }

            val progressDialog = ProgressDialog(context, android.R.style.Theme_Translucent_NoTitleBar)
            progressDialog.show()
            val layoutParams = progressDialog.window!!.attributes
            layoutParams.dimAmount = 0.6f
            progressDialog.window!!.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
            progressDialog.setCancelable(false)
            progressDialog.setContentView(R.layout.dialog_loading_box)

            val loader = progressDialog.findViewById<View>(R.id.ivAnimation)
            if (loader is ImageView) {
                loader.setBackgroundResource(R.drawable.loader_new_frame_anim)
                loader.post {
                    val frameAnimation = loader.background as AnimationDrawable
                    frameAnimation.start()
                }
            }
            progressDialog
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    @JvmField
    var googlePlayAlertDialog: AlertDialog? = null

    @JvmStatic
    fun showGooglePlayErrorAlert(mContext: Activity) {
        try {
            if (googlePlayAlertDialog != null && googlePlayAlertDialog!!.isShowing) {
                googlePlayAlertDialog!!.dismiss()
            }
            val alertDialogPrepare = AlertDialog.Builder(mContext)
            alertDialogPrepare.setTitle(R.string.google_play_services_error)
            alertDialogPrepare.setCancelable(false)
            alertDialogPrepare.setMessage(R.string.google_play_services_outdated_please_update)

            alertDialogPrepare.setPositiveButton(R.string.ok) { dialog, _ ->
                dialog.dismiss()
                try {
                    val intent = Intent(Intent.ACTION_VIEW)
                    intent.data = Uri.parse("https://play.google.com/store/apps/details?id=com.google.android.gms")
                    val componentName: ComponentName? = intent.resolveActivity(mContext.packageManager)
                    if (componentName != null) {
                        mContext.startActivity(intent)
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }

            alertDialogPrepare.setNegativeButton(R.string.cancel) { dialog, _ ->
                dialog.dismiss()
                mContext.finish()
            }

            googlePlayAlertDialog = alertDialogPrepare.create()
            googlePlayAlertDialog!!.show()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    @JvmField
    var locationAlertDialog: AlertDialog? = null

    @JvmStatic
    fun showLocationSettingsAlert(mContext: Context) {
        try {
            val locationManager = mContext.getSystemService(Context.LOCATION_SERVICE) as LocationManager
            if (!locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) &&
                !locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)
            ) {
                if (locationAlertDialog != null && locationAlertDialog!!.isShowing) {
                    locationAlertDialog!!.dismiss()
                }
                val alertDialogPrepare = AlertDialog.Builder(mContext)
                alertDialogPrepare.setTitle(R.string.location_settings)
                alertDialogPrepare.setCancelable(false)
                alertDialogPrepare.setMessage(R.string.location_not_enabled_enable_from_settings)

                alertDialogPrepare.setPositiveButton(R.string.settings) { dialog, _ ->
                    val intent = Intent(android.provider.Settings.ACTION_LOCATION_SOURCE_SETTINGS)
                    mContext.startActivity(intent)
                    dialog.dismiss()
                }

                locationAlertDialog = alertDialogPrepare.create()
                locationAlertDialog!!.show()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    @JvmStatic
    fun showLocationSettingsAlertGPS(mContext: Context) {
        try {
            val locationManager = mContext.getSystemService(Context.LOCATION_SERVICE) as LocationManager
            if (!locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                if (locationAlertDialog != null && locationAlertDialog!!.isShowing) {
                    locationAlertDialog!!.dismiss()
                }
                val alertDialogPrepare = AlertDialog.Builder(mContext)
                alertDialogPrepare.setTitle(R.string.location_settings)
                alertDialogPrepare.setCancelable(false)
                alertDialogPrepare.setMessage(R.string.gps_not_enabled_enable_from_settings)

                alertDialogPrepare.setPositiveButton(R.string.settings) { dialog, _ ->
                    val intent = Intent(android.provider.Settings.ACTION_LOCATION_SOURCE_SETTINGS)
                    mContext.startActivity(intent)
                    dialog.dismiss()
                }

                locationAlertDialog = alertDialogPrepare.create()
                locationAlertDialog!!.show()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
