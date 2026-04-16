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
import org.greenrobot.eventbus.EventBus
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.util.logging.Level
import java.util.logging.Logger
import com.inride.client.core.util.MyApplication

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

    // ────────────────────────────────────────────────────────────────
    // Socket listeners
    // ────────────────────────────────────────────────────────────────

    val onConnected = Emitter.Listener { _ ->
        val userId = MyApplication.REF_SMART_APPLICATION?.let { Preferences.get(it, Preferences.KEY_USER_ID) }
        logger.w("5013 socket connected Socket_ID: ${mSocket?.id()} User_ID: $userId URL: ${SocketConstant.SERVER_URL_REQUEST}")
        EventBus.getDefault().post(SocketConnectionStatusEvent(5013, true))
    }

    val onDisconnect = Emitter.Listener { _ ->
        val userId = MyApplication.REF_SMART_APPLICATION?.let { Preferences.get(it, Preferences.KEY_USER_ID) }
        logger.w("5013 socket disconnect Socket_ID: ${mSocket?.id()} User_ID: $userId URL: ${SocketConstant.SERVER_URL_REQUEST}")
        EventBus.getDefault().post(SocketConnectionStatusEvent(5013, false))
    }

    val onConnectError = Emitter.Listener { args ->
        val error = if (args.isNotEmpty()) args[0] else "Unknown error"
        logger.w("SOCKET_REQUEST_DEBUG: !!! 5013 CONNECTION ERROR !!! Detail: $error")
        EventBus.getDefault().post(SocketConnectionStatusEvent(5013, false))
    }

    val onSocketWelcome = Emitter.Listener { args ->
        try {
            val welcomeMsg = args.contentToString()
            logger.w("SOCKET_REQUEST_DEBUG: !!! onSocketWelcome RECEIVED on 5013 !!! Content: $welcomeMsg")
        } catch (e: Exception) {
            logger.e("SOCKET_REQUEST_DEBUG: onSocketWelcome error", e)
        }
    }

    val onSocketNotification = Emitter.Listener { args ->
        try {
            if (args.isEmpty() || args[0] == null) {
                logger.w("SOCKET_REQUEST_DEBUG: >>> 5013 notification received but args EMPTY <<<")
                return@Listener
            }

            val dataStr = args[0].toString()
            logger.w("SOCKET_REQUEST_DEBUG: >>> BID NOTIFICATION RECEIVED on 5013 <<< RawData: $dataStr")

            val json = try { JSONObject(dataStr) } catch (e: Exception) { null }
            if (json == null) {
                logger.e("SOCKET_REQUEST_DEBUG: Failed to parse notification as JSON: $dataStr")
                return@Listener
            }

            CustomerRequestSocket().apply {
                message = json.toString()
                EventBus.getDefault().post(this)
            }

            CustomerArrivedSocket().apply {
                message = json.toString()
                EventBus.getDefault().post(this)
            }
        } catch (e: Exception) {
            logger.e("SOCKET_REQUEST_DEBUG: onSocketNotification exception: ${e.message}")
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
            logger.w("SOCKET_REQUEST_DEBUG: onSocketSupportReply exception: ${e.message}")
        }
    }

    // ────────────────────────────────────────────────────────────────
    // Connect / Disconnect
    // ────────────────────────────────────────────────────────────────

    fun connectSocket(mContext: Context): Socket? {
        val rawUserId = Preferences.get(mContext, Preferences.KEY_USER_ID)
        val accessToken = Preferences.get(mContext, Preferences.ACCESS_TOKEN)

        val safeUserId = if (rawUserId.isNullOrEmpty() || rawUserId.equals("null", true) || rawUserId.equals("NA", true)) "" else rawUserId
        val safeToken = if (accessToken.isNullOrEmpty() || accessToken.equals("null", true) || accessToken.equals("NA", true)) "" else accessToken

        logger.w("SOCKET_REQUEST_DEBUG: connectSocket called. URL: ${SocketConstant.SERVER_URL_REQUEST} UserId: $safeUserId")

        // If already connected reuse — just refresh UI
        if (mSocket != null && mSocket!!.connected()) {
            logger.i("SOCKET_REQUEST_DEBUG: Already connected, reusing socket id=${mSocket?.id()}")
            EventBus.getDefault().post(SocketConnectionStatusEvent(5013, true))
            return mSocket
        }

        try {
            val options = IO.Options().apply {
                reconnection = true
                reconnectionAttempts = Int.MAX_VALUE
                reconnectionDelay = 2000
                forceNew = true          // bypass IO internal URL cache
                transports = arrayOf("websocket")  // server does NOT support polling
                query = "user_id=$safeUserId&user_type=0&access_token=$safeToken"
            }

            if (!SocketConstant.CHAT_SOCKET_PATH.isNullOrEmpty()) {
                options.path = SocketConstant.CHAT_SOCKET_PATH
            }

            Logger.getLogger(IO::class.java.name).level = Level.ALL

            logger.w("SOCKET_REQUEST_DEBUG: Creating new socket instance to ${SocketConstant.SERVER_URL_REQUEST}")

            // Clean up old socket
            mSocket?.off()
            mSocket = null

            mSocket = IO.socket(SocketConstant.SERVER_URL_REQUEST, options)

            mSocket?.apply {
                on(Socket.EVENT_CONNECT, onConnected)
                on(Socket.EVENT_DISCONNECT, onDisconnect)
                on(Socket.EVENT_CONNECT_ERROR, onConnectError)
                on("welcome", onSocketWelcome)
                on("notification", onSocketNotification)
                if (safeUserId.isNotEmpty()) {
                    on("msg_receiver_listener_$safeUserId", onSocketNotification)
                }
                on("msg_receiver_listener", onSocketNotification)
                on("newEngagementChatMessage", onSocketSupportReply)

                logger.w("SOCKET_REQUEST_DEBUG: Calling connect() on socket...")
                connect()
            }

        } catch (e: Exception) {
            logger.e("SOCKET_REQUEST_DEBUG: connectSocket exception: ${e.message}")
            e.printStackTrace()
        }

        return mSocket
    }

    fun isSocketConnected(): Boolean {
        return mSocket?.connected() ?: false
    }

    fun disconnectSocket() {
        mSocket?.let { socket ->
            if (socket.connected()) {
                socket.disconnect()
            }
        }
    }

    // ────────────────────────────────────────────────────────────────
    // Emit helpers
    // ────────────────────────────────────────────────────────────────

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
