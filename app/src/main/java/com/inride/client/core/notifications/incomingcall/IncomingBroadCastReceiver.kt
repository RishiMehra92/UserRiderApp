package com.inride.client.core.notifications.incomingcall

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.inride.client.presentation.call.ui.IncomingCallActivity

class IncomingBroadCastReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.extras == null) return

        val datalogin = intent.getStringExtra(IncomingConstants.MY_SIP_LOGIN)
        if (datalogin != null) {
            performClickAction(context, datalogin)
        }

        // Close the notification after the click action is performed
        context.sendBroadcast(Intent(Intent.ACTION_CLOSE_SYSTEM_DIALOGS))
        context.stopService(Intent(context, IncomingService::class.java))
    }

    private fun performClickAction(context: Context, loginData: String?) {
        if (loginData != null) {
            try {
                context.startActivity(
                    Intent(context, IncomingCallActivity::class.java).apply {
                        addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        putExtra(IncomingConstants.MY_SIP_LOGIN, loginData)
                    }
                )
            } catch (e: Exception) {
                e.printStackTrace()
            }
        } else {
            context.stopService(Intent(context, IncomingService::class.java))
            context.sendBroadcast(Intent(Intent.ACTION_CLOSE_SYSTEM_DIALOGS))
        }
    }
}
