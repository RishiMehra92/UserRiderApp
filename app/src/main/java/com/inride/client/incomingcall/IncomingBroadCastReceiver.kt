package com.inride.client.incomingcall;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.inride.client.activity.CallActivity;


public class IncomingBroadCastReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent != null && intent.getExtras() != null) {
            String datalogin = intent.getStringExtra(IncomingConstants.MY_SIP_LOGIN);
            if (datalogin != null) {
                performClickAction(context, datalogin);
            }

            // Close the notification after the click action is performed.

            Intent it = new Intent(Intent.ACTION_CLOSE_SYSTEM_DIALOGS);
            context.sendBroadcast(it);
            context.stopService(new Intent(context, IncomingService.class));
        }
    }

    private void performClickAction(Context context, String loginData) {
        if (loginData != null) {
            Intent openIntent = null;
            try
            {
                openIntent = new Intent(context, CallActivity.class);
                openIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                openIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                openIntent.putExtra(IncomingConstants.MY_SIP_LOGIN, loginData);
                context.startActivity(openIntent);
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            context.stopService(new Intent(context, IncomingService.class));
            Intent it = new Intent(Intent.ACTION_CLOSE_SYSTEM_DIALOGS);
            context.sendBroadcast(it);
        }
    }
}