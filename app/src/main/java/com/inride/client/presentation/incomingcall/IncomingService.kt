package com.inride.client.presentation.incomingcall

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.AudioManager
import android.net.Uri
import android.os.Build
import android.os.IBinder
import androidx.annotation.Nullable
import androidx.core.app.NotificationCompat
import com.inride.client.R
import org.json.JSONObject
import java.util.Objects

class IncomingService : Service() {
    private val CHANNEL_ID = "VoipChannel"
    private val CHANNEL_NAME = "Voip Channel"

    @Nullable
    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        try {
            val receiveCallAction = Intent(applicationContext, IncomingBroadCastReceiver::class.java).apply {
                putExtra(IncomingConstants.MY_SIP_LOGIN, intent?.getStringExtra(IncomingConstants.MY_SIP_LOGIN))
                action = "RECEIVE_CALL"
            }

            val cancelCallAction = Intent(applicationContext, IncomingBroadCastReceiver::class.java).apply {
                action = "CANCEL_CALL"
            }

            val receiveCallPendingIntent = PendingIntent.getBroadcast(
                applicationContext,
                1200,
                receiveCallAction,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val cancelCallPendingIntent = PendingIntent.getBroadcast(
                applicationContext,
                1201,
                cancelCallAction,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            createChannel()

            var notificationBuilder: NotificationCompat.Builder? = null
            val sipLogin = intent?.getStringExtra(IncomingConstants.MY_SIP_LOGIN)

            if (sipLogin != null) {
                val otherUsername = JSONObject(sipLogin).getString("otherusername")
                notificationBuilder = NotificationCompat.Builder(this, CHANNEL_ID)
                    .setContentText(otherUsername)
                    .setContentTitle("Incoming Voice Call")
                    .setSmallIcon(R.drawable.receive)
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setCategory(NotificationCompat.CATEGORY_CALL)
                    .addAction(R.drawable.receive, "Receive Call", receiveCallPendingIntent)
                    .addAction(R.drawable.disconnect, "Cancel call", cancelCallPendingIntent)
                    .setAutoCancel(true)
                    .setSound(Uri.parse("android.resource://${applicationContext.packageName}/${R.raw.ringing}"))
                    .setFullScreenIntent(receiveCallPendingIntent, true)
            }

            val incomingCallNotification: Notification = notificationBuilder?.build() ?: return START_NOT_STICKY

            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
                startForeground(120, incomingCallNotification)
            } else {
                startForeground(120, incomingCallNotification, ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION)
            }

        } catch (e: Exception) {
            e.printStackTrace()
        }

        return START_STICKY
    }

    /**
     * Create notification channel if OS version is greater than or equal to Oreo
     */
    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Call Notifications"
                setSound(
                    Uri.parse("android.resource://${applicationContext.packageName}/${R.raw.ringing}"),
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .setLegacyStreamType(AudioManager.STREAM_RING)
                        .setUsage(AudioAttributes.USAGE_VOICE_COMMUNICATION)
                        .build()
                )
            }
            Objects.requireNonNull(applicationContext.getSystemService(NotificationManager::class.java))
                ?.createNotificationChannel(channel)
        }
    }
}
