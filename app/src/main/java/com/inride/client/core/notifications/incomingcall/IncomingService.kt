package com.inride.client.core.notifications.incomingcall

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
import androidx.core.app.NotificationCompat
import com.inride.client.R
import org.json.JSONObject

class IncomingService : Service() {

    private val CHANNEL_ID = "VoipChannel"
    private val CHANNEL_NAME = "Voip Channel"

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        try {
            val sipLogin = intent?.getStringExtra(IncomingConstants.MY_SIP_LOGIN)

            val receiveCallAction = Intent(applicationContext, IncomingBroadCastReceiver::class.java).apply {
                putExtra(IncomingConstants.MY_SIP_LOGIN, sipLogin)
                action = "RECEIVE_CALL"
            }
            val cancelCallAction = Intent(applicationContext, IncomingBroadCastReceiver::class.java).apply {
                action = "CANCEL_CALL"
            }

            val receiveCallPendingIntent = PendingIntent.getBroadcast(
                applicationContext, 1200, receiveCallAction,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val cancelCallPendingIntent = PendingIntent.getBroadcast(
                applicationContext, 1201, cancelCallAction,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            createChannel()

            val incomingCallNotification = if (sipLogin != null) {
                val callerName = JSONObject(sipLogin).getString("otherusername")
                NotificationCompat.Builder(this, CHANNEL_ID)
                    .setContentText(callerName)
                    .setContentTitle("Incoming Voice Call")
                    .setSmallIcon(R.drawable.receive)
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setCategory(NotificationCompat.CATEGORY_CALL)
                    .addAction(R.drawable.receive, "Receive Call", receiveCallPendingIntent)
                    .addAction(R.drawable.disconnect, "Cancel call", cancelCallPendingIntent)
                    .setAutoCancel(true)
                    .setSound(Uri.parse("android.resource://${applicationContext.packageName}/${R.raw.ringing}"))
                    .setFullScreenIntent(receiveCallPendingIntent, true)
                    .build()
            } else null

            val notification = incomingCallNotification ?: return START_STICKY
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
                startForeground(120, notification)
            } else {
                startForeground(120, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return START_STICKY
    }

    /**
     * Create notification channel on OS >= Oreo.
     */
    fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val audioAttr = AudioAttributes.Builder()
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .setLegacyStreamType(AudioManager.STREAM_RING)
                .setUsage(AudioAttributes.USAGE_VOICE_COMMUNICATION)
                .build()

            val channel = NotificationChannel(CHANNEL_ID, CHANNEL_NAME, NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = "Call Notifications"
                setSound(
                    Uri.parse("android.resource://${applicationContext.packageName}/${R.raw.ringing}"),
                    audioAttr
                )
            }
            (applicationContext.getSystemService(NotificationManager::class.java))
                ?.createNotificationChannel(channel)
        }
    }
}
