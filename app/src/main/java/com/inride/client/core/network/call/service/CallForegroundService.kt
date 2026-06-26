package com.inride.client.core.network.call.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import kotlinx.coroutines.launch
import com.inride.client.R
import com.inride.client.presentation.call.ui.ActiveCallActivity

@dagger.hilt.android.AndroidEntryPoint
class CallForegroundService : Service() {

    @javax.inject.Inject
    lateinit var callSocketManager: com.inride.client.core.network.call.socket.CallSocketManager

    private lateinit var audioManager: AudioManager
    private var audioFocusRequest: AudioFocusRequest? = null
    private var currentEngagementId: String? = null

    override fun onCreate() {
        super.onCreate()
        audioManager = getSystemService(AUDIO_SERVICE) as AudioManager
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action
        if (action == ACTION_START) {
            val engagementId = intent.getStringExtra("engagementId")
            currentEngagementId = engagementId
            val callId = intent.getStringExtra("callId")
            val callerName = intent.getStringExtra("callerName")
            startForegroundService(engagementId, callId, callerName)
        } else if (action == ACTION_STOP) {
            kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
                try {
                    audioManager.mode = AudioManager.MODE_NORMAL
                    audioManager.isSpeakerphoneOn = false
                } catch (e: Exception) {
                    android.util.Log.e("CallForegroundService", "Error resetting audio manager", e)
                }
            }
            stopForeground(true)
            stopSelfResult(startId)
        }
        return START_NOT_STICKY
    }

    private fun startForegroundService(engagementId: String?, callId: String?, callerName: String?) {
        val channelId = "call_service_channel"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Ongoing Call",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Keeps the ongoing call active"
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }

        val pendingIntent = Intent(this, ActiveCallActivity::class.java).let { notificationIntent ->
            notificationIntent.putExtra("engagementId", engagementId)
            notificationIntent.putExtra("callId", callId)
            notificationIntent.putExtra("callerName", callerName)
            notificationIntent.putExtra("isOutgoing", false)
            PendingIntent.getActivity(
                this, 0, notificationIntent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )
        }

        val notification: Notification = NotificationCompat.Builder(this, channelId)
            .setContentTitle("InRide Call")
            .setContentText("Call is ongoing")
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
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
                startForeground(NOTIFICATION_ID, notification)
            }
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        super.onTaskRemoved(rootIntent)
        try {
            // DO NOT call callSocketManager.endCall() here.
            //
            // If we explicitly end the call on the server the customer cannot reconnect
            // after reopening the app. The server detects the socket disconnect on its own
            // and will wait for reconnection (or timeout). KEY_ACTIVE_CALL_DATA is still
            // in SharedPrefs so HomeActivity.checkAndRestoreActiveCall() can relaunch
            // ActiveCallActivity and resume the call.
            com.inride.client.core.util.MyApplication.isCallActive = false
            audioManager.mode = AudioManager.MODE_NORMAL
            audioManager.isSpeakerphoneOn = false
            stopForeground(true)
            stopSelf()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        const val ACTION_START = "com.inride.call.service.START"
        const val ACTION_STOP = "com.inride.call.service.STOP"
        private const val NOTIFICATION_ID = 404
    }
}
