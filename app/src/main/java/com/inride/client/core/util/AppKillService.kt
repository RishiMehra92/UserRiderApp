package com.inride.client.core.util

import android.app.Service
import android.content.Intent
import android.os.IBinder
import com.inride.client.core.util.AppLogger

class AppKillService : Service() {
    private val logger = AppLogger.create<AppKillService>()

    override fun onCreate() {
        super.onCreate()
        logger.d("Service created")
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        logger.d("Service started")
        // Your service logic goes here
        return START_STICKY
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        super.onTaskRemoved(rootIntent)
        logger.d("App removed from recent tasks")
        try {
            com.inride.client.core.util.MyApplication.getInstance().getSocketManager()?.disconnectSocket()
            com.inride.client.core.util.MyApplication.getInstance().getSocketRequestManager()?.disconnectSocket()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        logger.d("Service destroyed")
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

}
