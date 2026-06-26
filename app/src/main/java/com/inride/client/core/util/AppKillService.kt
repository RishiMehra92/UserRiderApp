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
            if (com.inride.client.core.util.MyApplication.isCallActive) {
                val socketManager = com.inride.client.core.util.MyApplication.getInstance().getSocketManager()
                if (socketManager != null && socketManager.mSocket?.connected() == true) {
                    val socket = socketManager.mSocket
                    
                    // We need engagement_id and call_id to end the call.
                    val eid = com.inride.client.core.util.MyApplication.ongoingEngagementId ?: ""
                    val cid = com.inride.client.core.util.MyApplication.ongoingCallId ?: ""
                    
                    if (eid.isNotEmpty()) {
                        val data = org.json.JSONObject()
                        data.put("engagement_id", eid)
                        data.put("call_id", cid)
                        
                        socket?.emit("call:end", data)
                        socket?.emit("call:cancel", data)
                        socket?.emit("call:reject", data)
                        logger.d("Emitted end call events on task removed")
                    }
                }
                com.inride.client.core.util.MyApplication.isCallActive = false
            }
            
            // Also stop CallForegroundService to prevent ghost audio
            val stopIntent = Intent(this, com.inride.client.core.network.call.service.CallForegroundService::class.java)
            stopService(stopIntent)
            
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
