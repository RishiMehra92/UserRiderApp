package com.inride.client.core.receiver

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Handler
import android.util.Log
import android.view.View
import android.widget.RelativeLayout
import android.widget.TextView
import com.google.android.material.snackbar.Snackbar
import com.inride.client.R
import com.inride.client.core.interfaces.Internetchange
import com.inride.client.core.util.MyApplication.Companion.getInstance

class MyInternetReceiver : BroadcastReceiver {
    var mActivity: Activity? = null
    var isInternetClose: Boolean = false
    var internetState: Internetchange? = null

    constructor(myActivity: Activity?) {
        this.mActivity = myActivity
    }

    constructor()

    override fun onReceive(context: Context, intent: Intent?) {
        if (mActivity != null) {
            internetState = mActivity as Internetchange

            val status = getInstance().isOnline()

            Log.e("SHUBHAMJAINNN--", status.toString() + "")
            if (status) {
                if (isInternetClose) {
                    // MAnage for ignoring display snackbar every time
                    val handler = Handler()
                    handler.postDelayed(object : Runnable {
                        override fun run() {
                            snackbar("Back Online", status, mActivity!!)
                            internetState!!.onInternetStateChange(status)
                        }
                    }, 3000)
                }
            } else {
                isInternetClose = true
                internetState!!.onInternetStateChange(status)
                snackbar(context.getString(R.string.no_internet), status, mActivity!!)
            }
        }
    }

    private fun snackbar(msg: String?, aBoolean: Boolean, context: Activity) {
        val snackbar: Snackbar
        if (aBoolean) {
            snackbar = Snackbar.make(
                context.getWindow().getDecorView().getRootView(),
                "",
                Snackbar.LENGTH_LONG
            )
        } else {
            snackbar = Snackbar.make(
                context.getWindow().getDecorView().getRootView(),
                "",
                Snackbar.LENGTH_INDEFINITE
            )
        }

        val customSnackView = context.getLayoutInflater().inflate(R.layout.custom_snackbar, null)
        snackbar.getView().setBackgroundColor(Color.TRANSPARENT)
        val snackbarLayout = snackbar.getView() as Snackbar.SnackbarLayout
        snackbarLayout.setPadding(0, 0, 0, 50)
        val ee_noInternetView = customSnackView.findViewById<RelativeLayout>(R.id.ee_noInternetView)
        val txt_retry = customSnackView.findViewById<TextView>(R.id.txt_retry)

        if (aBoolean) {
            txt_retry.setVisibility(View.GONE)
            ee_noInternetView.setBackgroundResource(R.drawable.curce_black)
        } else {
            txt_retry.setVisibility(View.GONE)
            ee_noInternetView.setBackgroundResource(R.drawable.curce_nointernet_red)
        }
        val txt_status_msg = customSnackView.findViewById<TextView>(R.id.txt_status_msg)
        txt_status_msg.setText(msg)
        snackbarLayout.addView(customSnackView, 0)

        txt_retry.setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View?) {
            }
        })
        snackbar.addCallback(object : Snackbar.Callback() {
            override fun onDismissed(snackbar: Snackbar?, event: Int) {
                if (event == DISMISS_EVENT_TIMEOUT) {
                }
            }

            override fun onShown(snackbar: Snackbar?) {
            }
        })
        snackbar.show()
    }
}