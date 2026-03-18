package com.inride.client.presentation.incomingcall

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.inride.client.presentation.activity.CallActivity

class IncomingBroadCastReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context?, intent: Intent?) {
        if (intent != null && intent.extras != null) {
            val datalogin = intent.getStringExtra(IncomingConstants.MY_SIP_LOGIN)
            datalogin?.let {
                performClickAction(context, it)
            }

            // Close the notification after the click action is performed.
            val closeDialogIntent = Intent(Intent.ACTION_CLOSE_SYSTEM_DIALOGS)
            context?.sendBroadcast(closeDialogIntent)
            context?.stopService(Intent(context, IncomingService::class.java))
        }
    }

    private fun performClickAction(context: Context?, loginData: String?) {
        if (loginData != null) {
            try {
                val openIntent = Intent(context, CallActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    putExtra(IncomingConstants.MY_SIP_LOGIN, loginData)
                }
                context?.startActivity(openIntent)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        } else {
            context?.stopService(Intent(context, IncomingService::class.java))
            val closeDialogIntent = Intent(Intent.ACTION_CLOSE_SYSTEM_DIALOGS)
            context?.sendBroadcast(closeDialogIntent)
        }
    }
}
