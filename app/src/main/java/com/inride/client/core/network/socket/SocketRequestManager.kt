package com.inride.client.core.network.socket

import android.content.Context
import android.os.Handler
import android.os.Looper
import com.inride.client.core.util.AppLogger
import com.google.gson.Gson
import com.inride.client.core.common.Preferences
import io.socket.client.Ack
import io.socket.client.IO
import io.socket.client.Socket
import io.socket.emitter.Emitter
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.greenrobot.eventbus.EventBus
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.util.logging.Level
import java.util.logging.Logger

class SocketRequestManager {
    private val logger = AppLogger.create<SocketRequestManager>()
    private var mSocket: Socket? = null

    private var listesner_welcome: Listesner_Welcome? = null
    private var sendSupportMessageSocket: EmitSuccessCallback_SendSupportMessage? = null
    private var receiveSupportMessageSocket: EmitSuccessCallback_ReceiveSupportMessage? = null

    interface Listesner_Welcome {
        fun onEmitListesner_Welcome(obj: JSONObject)
    }

    fun setListesner_Welcome(emitSuccessCallback20: Listesner_Welcome) {
        this.listesner_welcome = emitSuccessCallback20
    }

    val onConnected = Emitter.Listener { args ->
        logger.w("SOCKET_REQUEST_DEBUG: >>> NOTIFICATION SOCKET (5013) CONNECTED SUCCESSFULLY <<< ID: ${mSocket?.id()}")
    }

    val onPing = Emitter.Listener { args ->
        logger.w("onPing")
    }

    val onConnecting = Emitter.Listener { args ->
        logger.w("onConnecting")
    }

    val onDisconnect = Emitter.Listener { args ->
        logger.w("SOCKET_REQUEST_DEBUG: <<< NOTIFICATION SOCKET (5013) DISCONNECTED >>> Reason: ${args.contentToString()}")
    }

    val onConnectError = Emitter.Listener { args ->
        val error = if (args.isNotEmpty()) args[0] else "Unknown error"
        logger.w("SOCKET_REQUEST_DEBUG: !!! NOTIFICATION SOCKET (5013) CONNECTION ERROR !!! Detail: $error")
        if (error is Exception) {
            error.printStackTrace()
        }
    }

    val onSocketWelcome = Emitter.Listener { args ->
        try {
            logger.w("onSocketWelcome: ${args.contentToString()}")
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    val onSocketNotification = Emitter.Listener { args ->
        try {
            logger.w("SOCKET_REQUEST_DEBUG: onSocketNotification: ${JSONObject(args[0].toString())}")
            CustomerRequestSocket().apply {
                message = JSONObject(args[0].toString()).toString()
                EventBus.getDefault().post(this)
            }

            CustomerArrivedSocket().apply {
                message = JSONObject(args[0].toString()).toString()
                EventBus.getDefault().post(this)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    val onSocketSupportReply = Emitter.Listener { args ->
        try {
            logger.w("SOCKET_REQUEST_DEBUG: onSocketSupportReply: ${JSONObject(args[0].toString())}")

            val mJsonObj = JSONObject(args[0].toString())
            val mData = mJsonObj.getJSONObject("data")

            val gson = Gson()
            val obj = gson.fromJson(mData.toString(), Data::class.java)
            CustomerSupportArrivedSocket().apply {
                data = obj
                EventBus.getDefault().post(this)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun connectSocket(mContext: Context): Socket? {
        logger.w("connectSocket ${SocketConstant.SERVER_URL_REQUEST}")
        if (mSocket != null && mSocket!!.connected()) return mSocket

        try {
            val httpLoggingInterceptor = HttpLoggingInterceptor().apply {
                setLevel(HttpLoggingInterceptor.Level.BODY)
            }
            logger.w("okhttp3 interceptor: $httpLoggingInterceptor")

            val okHttpClient = OkHttpClient.Builder()
                .addInterceptor(httpLoggingInterceptor)
                .build()

            val options = IO.Options().apply {
                callFactory = okHttpClient
                webSocketFactory = okHttpClient
                reconnection = true
                // Start with polling and upgrade to websocket for maximum compatibility and stability
                transports = arrayOf("polling", "websocket")
                query = "user_id=${Preferences.get(mContext, Preferences.KEY_USER_ID)}&user_type=0&access_token=${Preferences.get(mContext, Preferences.ACCESS_TOKEN)}"
            }

            val fullUrl = SocketConstant.SERVER_URL_REQUEST
            val path = SocketConstant.CHAT_SOCKET_PATH ?: "/socket.io/"
            logger.w("SOCKET_REQUEST_DEBUG: Preparing connection to $fullUrl with path '$path'")

            // Use chat socket path from remote config
            if (!SocketConstant.CHAT_SOCKET_PATH.isNullOrEmpty()) {
                options.path = SocketConstant.CHAT_SOCKET_PATH
            }

            Logger.getLogger(IO::class.java.name).level = Level.ALL

            mSocket = IO.socket(SocketConstant.SERVER_URL_REQUEST, options)

            mSocket?.apply {
                // Remove existing listeners to avoid duplicates
                off(Socket.EVENT_CONNECT, onConnected)
                off(Socket.EVENT_PING, onPing)
                off(Socket.EVENT_CONNECTING, onConnecting)
                off(Socket.EVENT_DISCONNECT, onDisconnect)
                off(Socket.EVENT_CONNECT_ERROR, onConnectError)
                off(Socket.EVENT_CONNECT_TIMEOUT, onConnectError)
                off("welcome", onSocketWelcome)
                off("notification", onSocketNotification)
                off("newEngagementChatMessage", onSocketSupportReply)

                // Re-add listeners
                on(Socket.EVENT_CONNECT, onConnected)
                on(Socket.EVENT_PING, onPing)
                on(Socket.EVENT_CONNECTING, onConnecting)
                on(Socket.EVENT_DISCONNECT, onDisconnect)
                on(Socket.EVENT_CONNECT_ERROR, onConnectError)
                on(Socket.EVENT_CONNECT_TIMEOUT, onConnectError)
                on("welcome", onSocketWelcome)
                on("notification", onSocketNotification)
                on("newEngagementChatMessage", onSocketSupportReply)
                
                logger.w("SOCKET_REQUEST_DEBUG: Invoking connect(). Current state: connected=${connected()}")
                connect()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        logger.i("connectSocket: mSocket ${mSocket?.id()}")
        return mSocket
    }

    fun isSocketConnected(): Boolean {
        return mSocket?.let { socket ->
            if (socket.connected()) {
                logger.i("connectSocket: mSocket ${socket.id()}")
                true
            } else {
                false
            }
        } ?: false
    }

    fun disconnectSocket() {
        mSocket?.let { socket ->
            if (socket.connected()) {
                socket.disconnect()
            }
        }
    }

    fun emitSocketEvent_NetworkInfo(emitEvent: String, jsonObject: JSONObject) {
        mSocket?.emit(emitEvent, jsonObject, object : Ack {
            override fun call(vararg args: Any) {
                Handler(Looper.getMainLooper()).post {
                    try {
                        logger.w("emitSocketEvent $emitEvent: ${JSONObject(args[0].toString())}")
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
        })
    }

    fun emitSocketEvent_SendSupportMessage(emitEvent: String, jsonObject: JSONObject, ordinal: Int) {
        mSocket?.emit(emitEvent, jsonObject, object : Ack {
            override fun call(vararg args: Any) {
                Handler(Looper.getMainLooper()).post {
                    try {
                        logger.w("emitSocketEvent $emitEvent: ${JSONObject(args[0].toString())}")
                        val obj = JSONObject(args[0].toString())
                        sendSupportMessageSocket?.onEmitSuccessCallback_SendSupportMessage(obj)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
        })
    }

    fun setEmitSuccessCallback_SendSupportMessage(emitSuccessCallback20: EmitSuccessCallback_SendSupportMessage) {
        this.sendSupportMessageSocket = emitSuccessCallback20
    }

    interface EmitSuccessCallback_SendSupportMessage {
        fun onEmitSuccessCallback_SendSupportMessage(obj: JSONObject)
    }

    fun emitSocketEvent_ReceiveSupportMessage(emitEvent: String, jsonObject: JSONObject) {
        mSocket?.emit(emitEvent, jsonObject, object : Ack {
            override fun call(vararg args: Any) {
                Handler(Looper.getMainLooper()).post {
                    try {
                        logger.w("emitSocketEvent_ReceiveSupportMessage $emitEvent: ${JSONArray(args[0].toString())}")
                        val obj = JSONArray(args[0].toString())
                        receiveSupportMessageSocket?.onEmitSuccessCallback_ReceiveSupportMessage(obj)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
        })
    }

    fun setEmitSuccessCallback_ReceiveSupportMessage(emitSuccessCallback20: EmitSuccessCallback_ReceiveSupportMessage) {
        this.receiveSupportMessageSocket = emitSuccessCallback20
    }

    interface EmitSuccessCallback_ReceiveSupportMessage {
        fun onEmitSuccessCallback_ReceiveSupportMessage(obj: JSONArray)
    }
}
