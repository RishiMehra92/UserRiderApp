package com.inride.client.core.network.socket

import android.content.Context
import android.util.Log
import com.inride.client.core.common.Preferences
import io.socket.emitter.Emitter
import org.java_websocket.client.WebSocketClient
import org.java_websocket.handshake.ServerHandshake
import java.net.URI
import java.net.URISyntaxException

class WebSocketManager {

    val onSocketWelcome = Emitter.Listener { args ->
        try {
            Log.w("SocketManager5009", "onSocketWelcome2: ${args.contentToString()}")
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private var mWebSocketClient: WebSocketClient? = null
    private var uri: URI? = null

    fun connectSocket(mContext: Context): WebSocketClient? {
        val url = "${Preferences.get(mContext, Preferences.WEBSOCKET_URL)}?user_id=${Preferences.get(mContext, Preferences.KEY_USER_ID)}&access_token=${Preferences.get(mContext, Preferences.ACCESS_TOKEN)}"
        Log.e("connectWebSocket", url)

        try {
            uri = URI(url)
        } catch (e: URISyntaxException) {
            e.printStackTrace()
        }

        mWebSocketClient = object : WebSocketClient(uri) {
            override fun onOpen(serverHandshake: ServerHandshake) {
                Log.i("Websocket", "Opened")
            }

            override fun onMessage(s: String) {
                val message = s
                Log.e("mWebSocketClient", message)
            }

            override fun onClose(i: Int, s: String, b: Boolean) {
                Log.i("mWebSocketClient", "Closed $s")
            }

            override fun onError(e: Exception) {
                Log.i("mWebSocketClient", "Error ${e.message}")
            }
        }

        mWebSocketClient?.connect()
        return mWebSocketClient
    }
}
