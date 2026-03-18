package com.inride.client.presentation.incomingcall

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.inride.client.presentation.activity.CallActivity

class CallActionReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context?, intent: Intent?) {
        val action = intent?.action
        when (action) {
            "ACTION_ANSWER" -> {
                // Code to open the app and connect the call
                val answerIntent = Intent(context, CallActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                }
                context?.startActivity(answerIntent)
            }
            "ACTION_DECLINE" -> {
                // Code to dismiss the call (e.g., notify the server or handle locally)
            }
        }
    }
}
