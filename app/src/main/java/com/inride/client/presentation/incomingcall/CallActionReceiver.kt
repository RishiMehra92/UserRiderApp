package com.inride.client.presentation.incomingcall

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.inride.client.core.call.CallManager
import com.inride.client.presentation.activity.CallActivity

class CallActionReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context?, intent: Intent?) {
        val ctx = context ?: return
        val engagementId = intent?.getStringExtra(CallActivity.EXTRA_ENGAGEMENT_ID).orEmpty()

        when (intent?.action) {
            ACTION_ANSWER -> {
                val openIntent = Intent(ctx, CallActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                    putExtra(CallActivity.EXTRA_ENGAGEMENT_ID, engagementId)
                    putExtra(CallActivity.EXTRA_IS_INCOMING, true)
                }
                ctx.startActivity(openIntent)
            }
            ACTION_DECLINE -> {
                CallManager.rejectCall(engagementId)
            }
        }
    }

    companion object {
        const val ACTION_ANSWER  = "com.inride.client.ACTION_ANSWER_CALL"
        const val ACTION_DECLINE = "com.inride.client.ACTION_DECLINE_CALL"
    }
}
