package com.inride.client.core.network.call.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.inride.client.R
import com.inride.client.core.network.call.ringtone.CallRingtoneManager
import com.inride.client.presentation.call.ui.IncomingCallActivity
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class IncomingCallForegroundService : Service() {

    private var currentEngagementId: String = ""
    private var currentCallId: String = ""
    private var currentCallerId: String = ""
    private var currentCallerName: String = "Unknown"
    private var currentCallerRole: String = ""
    private var currentCallerImage: String = ""
    private var currentCarModel: String = ""
    private var currentCarColor: String = ""
    private var currentLicensePlate: String = ""
    private var currentIsIncoming: Boolean = true

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action
        if (action == ACTION_START) {
            currentEngagementId = intent.getStringExtra("EXTRA_ENGAGEMENT_ID") ?: ""
            currentCallId = intent.getStringExtra("EXTRA_CALL_ID") ?: ""
            currentCallerId = intent.getStringExtra("EXTRA_CALLER_ID") ?: ""
            currentCallerName = intent.getStringExtra("EXTRA_CALLER_NAME") ?: "Unknown"
            currentCallerRole = intent.getStringExtra("EXTRA_CALLER_ROLE") ?: ""
            currentCallerImage = intent.getStringExtra("EXTRA_CALLER_IMAGE") ?: ""
            currentCarModel = intent.getStringExtra("EXTRA_CAR_MODEL") ?: ""
            currentCarColor = intent.getStringExtra("EXTRA_CAR_COLOR") ?: ""
            currentLicensePlate = intent.getStringExtra("EXTRA_LICENSE_PLATE") ?: ""
            currentIsIncoming = intent.getBooleanExtra("EXTRA_IS_INCOMING", true)

            // Start ringing in the service
            CallRingtoneManager.startIncomingRinging(this)

            postNotification(isAppForeground = !com.inride.client.core.util.MyApplication.appMinimized)
        } else if (action == ACTION_UPDATE_SILENT) {
            postNotification(isAppForeground = true)
        } else if (action == ACTION_UPDATE_HIGH) {
            postNotification(isAppForeground = false)
        } else if (action == ACTION_STOP) {
            val keepRinging = intent.getBooleanExtra("KEEP_RINGING", false)
            if (!keepRinging) {
                CallRingtoneManager.stopRinging()
            }
            stopForeground(true)
            stopSelf()
        }
        return START_REDELIVER_INTENT
    }

    private fun postNotification(isAppForeground: Boolean, asRegularNotification: Boolean = false) {
        val channelId = if (isAppForeground) "incoming_call_channel_silent" else "incoming_call_channel"

        val manager = getSystemService(NotificationManager::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            if (!isAppForeground) {
                val channel = NotificationChannel(
                    channelId,
                    "Incoming Calls",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Shows heads-up notification for incoming calls"
                    setSound(null, null) // Custom ringtone handled by CallRingtoneManager
                }
                manager.createNotificationChannel(channel)
            } else {
                val silentChannel = NotificationChannel(
                    channelId,
                    "Incoming Calls (Silent)",
                    NotificationManager.IMPORTANCE_LOW
                ).apply {
                    description = "Silent foreground notification for active incoming calls"
                    setSound(null, null)
                }
                manager.createNotificationChannel(silentChannel)
            }
        }

        // Base Intent that we reuse to construct the PendingIntents
        fun createIntent(actionStr: String? = null): Intent {
            return Intent(this, IncomingCallActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
                if (actionStr != null) action = actionStr
                putExtra("EXTRA_ENGAGEMENT_ID", currentEngagementId)
                putExtra("EXTRA_CALL_ID", currentCallId)
                putExtra("EXTRA_CALLER_ID", currentCallerId)
                putExtra("EXTRA_CALLER_NAME", currentCallerName)
                putExtra("EXTRA_CALLER_ROLE", currentCallerRole)
                putExtra("EXTRA_CALLER_IMAGE", currentCallerImage)
                putExtra("EXTRA_CAR_MODEL", currentCarModel)
                putExtra("EXTRA_CAR_COLOR", currentCarColor)
                putExtra("EXTRA_LICENSE_PLATE", currentLicensePlate)
                putExtra("EXTRA_IS_INCOMING", currentIsIncoming)
                putExtra("fromNotificationAction", true)
            }
        }

        val fullScreenPendingIntent = PendingIntent.getActivity(
            this, 9001, createIntent(),
            PendingIntent.FLAG_MUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val acceptPendingIntent = PendingIntent.getActivity(
            this, 9002, createIntent("ACTION_ACCEPT_CALL"),
            PendingIntent.FLAG_MUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val declinePendingIntent = PendingIntent.getActivity(
            this, 9003, createIntent("ACTION_DECLINE_CALL"),
            PendingIntent.FLAG_MUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val builder = NotificationCompat.Builder(this, channelId)
            .setContentTitle("$currentCallerName is calling...")
            .setContentText("Incoming call")
            .setSmallIcon(R.mipmap.ic_launcher)
            .setOngoing(true)

        if (!isAppForeground) {
            builder.setPriority(NotificationCompat.PRIORITY_MAX)
                .setCategory(NotificationCompat.CATEGORY_CALL)
                .setFullScreenIntent(fullScreenPendingIntent, true)
                .addAction(0, "Decline", declinePendingIntent)
                .addAction(0, "Accept", acceptPendingIntent)
        } else {
            builder.setPriority(NotificationCompat.PRIORITY_LOW)
                .setContentIntent(fullScreenPendingIntent)
        }

        val notification: Notification = builder.build()

        if (asRegularNotification) {
            // Post as a standard notification that survives the service being killed
            manager.notify(NOTIFICATION_ID, notification)
        } else {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                // FOREGROUND_SERVICE_TYPE_MICROPHONE requires RECORD_AUDIO permission
                // to already be granted on API 34+. If it hasn't been granted yet (e.g.
                // first call), fall back to no-type so the service can still start.
                val hasMicPermission = androidx.core.content.ContextCompat.checkSelfPermission(
                    this, android.Manifest.permission.RECORD_AUDIO
                ) == android.content.pm.PackageManager.PERMISSION_GRANTED

                if (hasMicPermission) {
                    startForeground(
                        NOTIFICATION_ID,
                        notification,
                        android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE
                    )
                } else {
                    // Mic not yet granted — start without a typed foreground service.
                    // The IncomingCallActivity will request the permission from the user.
                    startForeground(NOTIFICATION_ID, notification)
                }
            } else {
                startForeground(NOTIFICATION_ID, notification)
            }
        }
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        super.onTaskRemoved(rootIntent)
        // User swiped app away. The OS will soon kill this service.
        // We post a regular notification with the same parameters so that
        // the Accept/Decline banner stays visible in the tray seamlessly.
        postNotification(isAppForeground = false, asRegularNotification = true)
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        const val ACTION_START = "com.inride.call.service.INCOMING_START"
        const val ACTION_UPDATE_SILENT = "com.inride.call.service.INCOMING_UPDATE_SILENT"
        const val ACTION_UPDATE_HIGH = "com.inride.call.service.INCOMING_UPDATE_HIGH"
        const val ACTION_STOP = "com.inride.call.service.INCOMING_STOP"
        private const val NOTIFICATION_ID = 330 // Reuse ID 330 from GCMIntentService
    }
}
