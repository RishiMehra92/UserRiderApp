package com.inride.client.incomingcall;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.inride.client.R;

public class VoIPCallReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        // Define intents for answer and decline actions
        Intent answerIntent = new Intent(context, CallActionReceiver.class);
        answerIntent.setAction("ACTION_ANSWER");

        Intent declineIntent = new Intent(context, CallActionReceiver.class);
        declineIntent.setAction("ACTION_DECLINE");

        // PendingIntents for Answer and Decline actions
        PendingIntent answerPendingIntent = PendingIntent.getBroadcast(context, 0, answerIntent, PendingIntent.FLAG_UPDATE_CURRENT);
        PendingIntent declinePendingIntent = PendingIntent.getBroadcast(context, 1, declineIntent, PendingIntent.FLAG_UPDATE_CURRENT);

        // Build the notification
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, "CALL_NOTIFICATION_CHANNEL")
                .setContentTitle("Incoming Call")
                .setContentText("Someone is calling you...")
                .setSmallIcon(R.drawable.call_icon_ic) // Replace with your own icon
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_CALL)
                .addAction(R.drawable.cash, "Answer", answerPendingIntent)
                .addAction(R.drawable.chat_icon, "Decline", declinePendingIntent)
                .setAutoCancel(true);

        // Show the notification
        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(context);
        notificationManager.notify(1083, builder.build());
    }
}
