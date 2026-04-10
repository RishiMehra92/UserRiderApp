package com.inride.client.core.network.socket

import android.content.Context
import android.os.Handler
import android.os.Looper
import com.inride.client.core.util.AppLogger
import com.inride.client.core.util.MyApplication
import com.inride.client.core.common.Preferences
import io.socket.client.Ack
import io.socket.client.IO
import io.socket.client.Socket
import io.socket.emitter.Emitter
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.greenrobot.eventbus.EventBus
import org.json.JSONException
import org.json.JSONObject
import java.util.logging.Level
import java.util.logging.Logger

class SocketManager {
    private val logger = AppLogger.create<SocketManager>()
    private var mSocket: Socket? = null

    private var emitSuccessCallback_SendMessage: EmitSuccessCallback_SendMessage? = null
    private var emitSuccessCallback_ChatList: EmitSuccessCallback_ChatList? = null
    private var emitSuccessCallback_ReceiveMessage: EmitSuccessCallback_ReceiveMessage? = null
    private var emitSuccessCallback_ListOfMessages: EmitSuccessCallback_ListOfMessages? = null
    private var activeEngagementId: Int? = null

    val onConnected = Emitter.Listener { args ->
        logger.w("SOCKET_DEBUG: onConnected/reconnected event received")
        activeEngagementId?.let { id ->
            logger.d("SOCKET_DEBUG: Re-joining engagement room: $id")
            joinEngagement(id)
        }
    }
    val onPing = Emitter.Listener { args ->
        logger.w("onPing")
    }
    val onConnecting = Emitter.Listener { args ->
        logger.w("onConnecting")
    }
    val onDisconnect = Emitter.Listener { args ->
        logger.w("SOCKET_DEBUG: onDisconnect")
    }
    val onConnectError = Emitter.Listener { args ->
        val error = if (args.isNotEmpty()) args[0] else "Unknown error"
        logger.w("SOCKET_DEBUG: onConnectError detail: $error")
        if (error is Exception) {
            error.printStackTrace()
        }
    }

    val onGetDriverETA = Emitter.Listener { args ->
        logger.d("SOCKET_DEBUG: Received 'get_driver_eta_response' event")
        try {
            val responseData = args[0].toString()
            logger.w("SOCKET_DEBUG: onGetDriverETA data: $responseData")
            
            if (Preferences.getBool(MyApplication.getInstance(), Preferences.KEY_IS_SOCKET)) {
                CustomerArrivedSocket().apply {
                    message = responseData
                    EventBus.getDefault().post(this)
                }
            } else {
                logger.w("SOCKET_DEBUG: KEY_IS_SOCKET is false, but keeping listener active for status updates.")
            }
        } catch (e: Exception) {
            logger.e("SOCKET_DEBUG: Error in onGetDriverETA", e)
            e.printStackTrace()
        }
    }

    val onChatListListener = Emitter.Listener { args ->
        try {
            emitSuccessCallback_ReceiveMessage?.onEmitSuccessCallback_ReceiveMessage(
                JSONObject(args[0].toString())
            )
            logger.e("onChatListListener: ${JSONObject(args[0].toString())}")
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    val onSocketWelcome = Emitter.Listener { args ->
        try {
            logger.w("onSocketWelcome2: ${args.contentToString()}")
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun connectSocket(mContext: Context): Socket? {
        logger.w("connectSocket")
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
                // Force websocket to avoid handshake issues on some restricted networks
                transports = arrayOf("websocket")
                query = "user_id=${Preferences.get(mContext, Preferences.KEY_USER_ID)}&user_type=0&access_token=${Preferences.get(mContext, Preferences.ACCESS_TOKEN)}"
            }

            val fullUrl = SocketConstant.SERVER_URL
            val path = SocketConstant.RIDES_SOCKET_PATH ?: "/socket.io/"
            logger.w("SOCKET_DEBUG: Connecting to $fullUrl with path '$path' and query: ${options.query}")

            // Use rides socket path from remote config
            if (!SocketConstant.RIDES_SOCKET_PATH.isNullOrEmpty()) {
                options.path = SocketConstant.RIDES_SOCKET_PATH
            }

            Logger.getLogger(javaClass.name).level = Level.ALL

            mSocket = IO.socket(SocketConstant.SERVER_URL, options)

            mSocket?.apply {
                on("onConnected", onConnected)
                on(Socket.EVENT_CONNECT, onConnected)
                on(Socket.EVENT_RECONNECT, onConnected)
                on(Socket.EVENT_PING, onPing)
                on(Socket.EVENT_CONNECTING, onConnecting)
                on(Socket.EVENT_DISCONNECT, onDisconnect)
                on(Socket.EVENT_CONNECT_ERROR, onConnectError)
                on(Socket.EVENT_CONNECT_TIMEOUT, onConnectError)
                on("get_driver_eta_response", onGetDriverETA)
                on("welcome2", onSocketWelcome)
                connect()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        logger.i("connectSocket: mSocket ${mSocket?.id()}")
        return mSocket
    }

    fun joinEngagement(engagementId: Int) {
        if (engagementId == 0) return
        this.activeEngagementId = engagementId
        
        val json = JSONObject().apply {
            put("engagement_id", engagementId)
        }

        if (mSocket != null && mSocket!!.connected()) {
            logger.d("SOCKET_DEBUG: Emitting 'join_engagement_room' for engagementId: $engagementId")
            mSocket?.emit("join_engagement_room", json, object : Ack {
                override fun call(vararg args: Any) {
                    logger.d("SOCKET_DEBUG: 'join_engagement_room' ACK received: ${args.contentToString()}")
                }
            })
            logger.d("Subscribed to room: engagement_$engagementId")
        } else {
            logger.w("SOCKET_DEBUG: Cannot join room yet — socket not connected. activeEngagementId is set to $engagementId and will join upon connection.")
        }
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

    fun emitSocketEvent_UpdateLocation(emitEvent: String, jsonObject: JSONObject, ordinal: Int) {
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

    fun emitSocketEvent_SendMessage(emitEvent: String, jsonObject: JSONObject, ordinal: Int) {
        mSocket?.emit(emitEvent, jsonObject, object : Ack {
            override fun call(vararg args: Any) {
                Handler(Looper.getMainLooper()).post {
                    try {
                        logger.w("emitSocketEvent $emitEvent: ${JSONObject(args[0].toString())}")
                        val obj = JSONObject(args[0].toString())
                        emitSuccessCallback_SendMessage?.onEmitSuccessCallback_SendMessage(obj)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
        })
    }

    fun setEmitSuccessCallback_SendMessage(emitSuccessCallback20: EmitSuccessCallback_SendMessage) {
        this.emitSuccessCallback_SendMessage = emitSuccessCallback20
    }

    interface EmitSuccessCallback_SendMessage {
        fun onEmitSuccessCallback_SendMessage(obj: JSONObject)
    }

    fun emitSocketEvent_ChatList(emitEvent: String, jsonObject: JSONObject, ordinal: Int) {
        mSocket?.emit(emitEvent, jsonObject, object : Ack {
            override fun call(vararg args: Any) {
                Handler(Looper.getMainLooper()).post {
                    try {
                        logger.w("emitSocketEvent_ChatList $emitEvent: ${JSONObject(args[0].toString())}")
                        val obj = JSONObject(args[0].toString())
                        emitSuccessCallback_ChatList?.onEmitSuccessCallback_ChatList(obj)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
        })
    }

    interface EmitSuccessCallback_ChatList {
        fun onEmitSuccessCallback_ChatList(obj: JSONObject)
    }

    fun setEmitSuccessCallback_ChatList(emitSuccessCallback20: EmitSuccessCallback_ChatList) {
        this.emitSuccessCallback_ChatList = emitSuccessCallback20
    }

    fun emitSocketEvent_ListOfMessages(emitEvent: String, jsonObject: JSONObject, ordinal: Int) {
        mSocket?.emit(emitEvent, jsonObject, object : Ack {
            override fun call(vararg args: Any) {
                Handler(Looper.getMainLooper()).post {
                    try {
                        logger.w("emitSocketEvent_ListOfMessages $emitEvent: ${JSONObject(args[0].toString())}")
                        val obj = JSONObject(args[0].toString())
                        emitSuccessCallback_ListOfMessages?.onEmitSuccessCallback_ListOfMessages(obj)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
        })
    }

    interface EmitSuccessCallback_ListOfMessages {
        fun onEmitSuccessCallback_ListOfMessages(obj: JSONObject)
    }

    fun setEmitSuccessCallback_ListOfMessages(emitSuccessCallback20: EmitSuccessCallback_ListOfMessages) {
        this.emitSuccessCallback_ListOfMessages = emitSuccessCallback20
    }

    interface EmitSuccessCallback_ReceiveMessage {
        fun onEmitSuccessCallback_ReceiveMessage(obj: JSONObject)
    }

    fun setEmitSuccessCallback_ReceiveMessage(
        engagementID: String,
        customerID: String,
        emitSuccessCallback20: EmitSuccessCallback_ReceiveMessage
    ) {
        mSocket?.off("msg_receiver_listener_${engagementID}_${customerID}")
        mSocket?.on("msg_receiver_listener_${engagementID}_${customerID}", onChatListListener)
        this.emitSuccessCallback_ReceiveMessage = emitSuccessCallback20
    }
}
