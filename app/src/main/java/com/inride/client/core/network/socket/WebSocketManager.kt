package com.inride.client.core.network.socket

import android.content.Context
import com.inride.client.core.util.AppLogger
import com.inride.client.core.common.Preferences
import io.socket.emitter.Emitter
import org.java_websocket.client.WebSocketClient
import org.java_websocket.handshake.ServerHandshake
import java.net.URI
import java.net.URISyntaxException

class WebSocketManager {
    private val logger = AppLogger.create<WebSocketManager>()

    val onSocketWelcome = Emitter.Listener { args ->
        try {
            logger.w("onSocketWelcome2: ${args.contentToString()}")
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private var mWebSocketClient: WebSocketClient? = null
    private var uri: URI? = null

    fun connectSocket(mContext: Context): WebSocketClient? {
        val url = "${Preferences.get(mContext, Preferences.WEBSOCKET_URL)}?user_id=${Preferences.get(mContext, Preferences.KEY_USER_ID)}&access_token=${Preferences.get(mContext, Preferences.ACCESS_TOKEN)}"
        logger.e("connectWebSocket URL: $url")

        try {
            uri = URI(url)
        } catch (e: URISyntaxException) {
            e.printStackTrace()
        }

        mWebSocketClient = object : WebSocketClient(uri) {
            override fun onOpen(serverHandshake: ServerHandshake) {
                logger.i("WebSocket Opened")
            }

            override fun onMessage(s: String) {
                val message = s
                logger.e("WebSocket Message: $s")
            }

            override fun onClose(i: Int, s: String, b: Boolean) {
                logger.i("WebSocket Closed: $s")
            }

            override fun onError(e: Exception) {
                logger.i("WebSocket Error: ${e.message}")
            }
        }

        mWebSocketClient?.connect()
        return mWebSocketClient
    }
}
