package com.inride.client.incomingcall;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.inride.client.activity.CallActivity;

public class CallActionReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();
        if ("ACTION_ANSWER".equals(action)) {
            // Code to open the app and connect the call
            Intent answerIntent = new Intent(context, CallActivity.class);
            answerIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            context.startActivity(answerIntent);
        } else if ("ACTION_DECLINE".equals(action)) {
            // Code to dismiss the call (e.g., notify the server or handle locally)
        }
    }
}
