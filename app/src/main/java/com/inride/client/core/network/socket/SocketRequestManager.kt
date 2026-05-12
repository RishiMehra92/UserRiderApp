package com.inride.client.core.network.socket

import android.content.Context
import android.os.Handler
import android.os.Looper
import com.inride.client.BuildConfig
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
import com.inride.client.core.util.MyApplication

class SocketRequestManager {
    private val logger = AppLogger.create<SocketRequestManager>()
    private var mSocket: Socket? = null
    @Volatile private var isConnecting = false
    private var listesner_welcome: Listesner_Welcome? = null
    private var sendSupportMessageSocket: EmitSuccessCallback_SendSupportMessage? = null
    private var receiveSupportMessageSocket: EmitSuccessCallback_ReceiveSupportMessage? = null
    private var activeEngagementId: Int? = null
    private var lastJoinedEngagementId: Int = 0

    interface Listesner_Welcome {
        fun onEmitListesner_Welcome(obj: JSONObject)
    }

    fun setListesner_Welcome(emitSuccessCallback20: Listesner_Welcome) {
        this.listesner_welcome = emitSuccessCallback20
    }

    val onConnected = Emitter.Listener { args ->
        isConnecting = false
        val userId = MyApplication.REF_SMART_APPLICATION?.let { Preferences.get(it, Preferences.KEY_USER_ID) }
        logger.w("CHAT_DEBUG: [SUCCESS] Notification Socket (5013) Connected. ID: ${mSocket?.id()} User: $userId URL: ${SocketConstant.SERVER_URL_REQUEST}")
        
        // Notify UI about successful connection
        EventBus.getDefault().post(SocketConnectionStatusEvent(5013, true))

        val persistedId = Preferences.getInt(MyApplication.getInstance(), Preferences.KEY_ACTIVE_ENGAGEMENT_ID)
        val idToJoin = if (persistedId != 0) persistedId else activeEngagementId
        
        idToJoin?.let { id ->
            android.util.Log.d("ETA_SOCKET", "🔄 ETA_SOCKET: re-joining engagement $id after connect (5013)")
            setupDriverEtaSocket(id)
        }
    }

    private val onReconnect = Emitter.Listener { args ->
        logger.w("SOCKET_REQUEST_DEBUG: NOTIFICATION SOCKET (5013) RECONNECTED. New ID: ${mSocket?.id()}")
    }

    private val onReconnectAttempt = Emitter.Listener { args ->
        val attempt = if (args.isNotEmpty()) args[0] else "unknown"
        logger.d("SOCKET_REQUEST_DEBUG: NOTIFICATION SOCKET (5013) RECONNECT ATTEMPT: #$attempt")
    }

    private val onReconnectError = Emitter.Listener { args ->
        val error = if (args.isNotEmpty()) args[0] else "Unknown error"
        logger.e("SOCKET_REQUEST_DEBUG: NOTIFICATION SOCKET (5013) RECONNECT ERROR: $error")
    }

    val onPing = Emitter.Listener { args ->
        logger.w("onPing")
    }

    val onDisconnect = Emitter.Listener { args ->
        isConnecting = false
        val userId = MyApplication.REF_SMART_APPLICATION?.let { Preferences.get(it, Preferences.KEY_USER_ID) }
        logger.w("5013 socket disconnect Socket_ID: ${mSocket?.id()} User_ID: $userId URL: ${SocketConstant.SERVER_URL_REQUEST}")
        
        // Notify UI about disconnection
        EventBus.getDefault().post(SocketConnectionStatusEvent(5013, false))
        lastJoinedEngagementId = 0
    }

    val onConnectError = Emitter.Listener { args ->
        isConnecting = false
        val error = if (args.isNotEmpty()) args[0] else "Unknown error"
        logger.e("CHAT_DEBUG: [ERROR] Notification Socket (5013) Connection Failed. Detail: $error")
        
        // Notify UI about connection error/failure
        EventBus.getDefault().post(SocketConnectionStatusEvent(5013, false))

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
            logger.w("SOCKET_REQUEST_DEBUG: >>> BID NOTIFICATION RECEIVED on 5013 <<< Data: ${JSONObject(args[0].toString())}")
            CustomerRequestSocket().apply {
                message = JSONObject(args[0].toString()).toString()
                EventBus.getDefault().post(this)
            }

            CustomerArrivedSocket().apply {
                message = JSONObject(args[0].toString()).toString()
                EventBus.getDefault().post(this)
            }
        } catch (e: Exception) {
            logger.w("SOCKET_REQUEST_DEBUG: >>> BID NOTIFICATION RECEIVED on 5013 <<< exception: ${ e.printStackTrace()}")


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
            logger.w("SOCKET_REQUEST_DEBUG: onSocketSupportReply exception: ${e.printStackTrace()}")


        }
    }

    fun connectSocket(mContext: Context): Socket? {
        logger.w("connectSocket ${SocketConstant.SERVER_URL_REQUEST}")
        mSocket?.takeIf { it.connected() }?.let {
            logger.i("connectSocket: Already connected, returning existing socket.")
            return it
        }
        if (isConnecting) {
            logger.i("connectSocket: Handshake in progress, skipping duplicate connect call.")
            return mSocket
        }
        if (mSocket != null) {
            cleanupSocket("reconnect_non_connected")
        }

        try {
            val httpLoggingInterceptor = HttpLoggingInterceptor().apply {
                setLevel(
                    if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.HEADERS
                    else HttpLoggingInterceptor.Level.NONE
                )
            }

            val okHttpClient = OkHttpClient.Builder()
                .addInterceptor(httpLoggingInterceptor)
                .build()

            val rawUserId = Preferences.get(mContext, Preferences.KEY_USER_ID)
            val accessToken = Preferences.get(mContext, Preferences.ACCESS_TOKEN)
            
            val safeUserId = if (rawUserId.isNullOrEmpty() || rawUserId.equals("null", true) || rawUserId.equals("NA", true)) "" else rawUserId
            val safeToken = if (accessToken.isNullOrEmpty() || accessToken.equals("null", true) || accessToken.equals("NA", true)) "" else accessToken
            
            val options = IO.Options().apply {
                callFactory = okHttpClient
                webSocketFactory = okHttpClient
                reconnection = true
                reconnectionAttempts = 5
                reconnectionDelay = 2000
                reconnectionDelayMax = 8000
                timeout = 20000
                transports = arrayOf("websocket")
                
                query = "user_id=$safeUserId&user_type=0&access_token=$safeToken"
            }

            val fullUrl = SocketConstant.SERVER_URL_REQUEST
            val path = SocketConstant.RIDES_SOCKET_PATH ?: "/socket.io/"
            logger.w("SOCKET_REQUEST_DEBUG: Preparing connection to $fullUrl with path '$path'")

            if (!SocketConstant.RIDES_SOCKET_PATH.isNullOrEmpty()) {
                options.path = SocketConstant.RIDES_SOCKET_PATH
            }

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

                logger.w("CHAT_DEBUG: Attempting to connect to Notification Socket (5013) at ${SocketConstant.SERVER_URL_REQUEST}")
                isConnecting = true
                connect()
            }
        } catch (e: Exception) {
            logger.i("connectSocket: mSocket ${e.printStackTrace()}")

        }

        logger.i("connectSocket: mSocket ${mSocket?.id()}")
        return mSocket
    }

    /**
     * Entry point for ArrivingDriver state to ensure socket is ready for ETA updates.
     */
    fun setupDriverEtaSocket(engagementId: Int) {
        if (engagementId == 0) {
            android.util.Log.e("ETA_SOCKET", "❌ ETA_SOCKET: join_skipped_reason = invalid_engagement_id(0)")
            return
        }
        
        android.util.Log.d("ETA_SOCKET", "🚀 ETA_SOCKET: setupDriverEtaSocket started for engagement $engagementId on 5013")
        this.activeEngagementId = engagementId
        Preferences.saveInt(MyApplication.getInstance(), Preferences.KEY_ACTIVE_ENGAGEMENT_ID, engagementId)

        // 1. Always register listener first to ensure no events are missed
        setupEtaListener()

        // 2. Handle room join based on connection state
        val isConnected = mSocket != null && mSocket!!.connected()
        android.util.Log.d("SOCKET_TRACE", "📡 SOCKET_TRACE: socket_connected_5013 = $isConnected")
        
        if (isConnected) {
            joinEngagement(engagementId)
        } else {
            android.util.Log.d("ETA_SOCKET", "⏳ ETA_SOCKET: join_queued_5013 = socket_not_connected")
            connectSocket(MyApplication.getInstance())
        }
    }

    fun joinEngagement(engagementId: Int) {
        if (engagementId == 0) return
        
        // Prevent duplicate join emits for the same ID if socket is already connected
        if (lastJoinedEngagementId == engagementId && mSocket?.connected() == true) {
            android.util.Log.d("ETA_SOCKET", "🚫 ETA_SOCKET: join_skipped_5013 = already_joined_to_$engagementId")
            return
        }

        val json = JSONObject().apply {
            put("engagement_id", engagementId.toString()) 
        }
        
        android.util.Log.d("ETA_SOCKET", "📦 ETA_SOCKET: join_payload_5013 = $json")
        android.util.Log.d("ETA_SOCKET", "📤 ETA_SOCKET: join_engagement_room_emit_called_5013")

        mSocket?.emit("join_engagement_room", json)
        lastJoinedEngagementId = engagementId
    }

    private fun setupEtaListener() {
        android.util.Log.d("ETA_SOCKET", "👂 ETA_SOCKET: get_driver_eta_response_listener_registered_5013")
        
        mSocket?.off("get_driver_eta_response")
        mSocket?.on("get_driver_eta_response") { args ->
            try {
                if (args.isNotEmpty()) {
                    val rawResponse = args[0].toString()
                    android.util.Log.d("ETA_SOCKET", "📥 ETA_SOCKET: get_driver_eta_response_received_raw_5013 = $rawResponse")
                    
                    // Wrap in CustomerArrivedSocket for HomeActivity compatibility
                    val event = CustomerArrivedSocket().apply {
                        message = rawResponse
                    }
                    EventBus.getDefault().post(event)
                } else {
                    android.util.Log.w("ETA_SOCKET", "⚠️ ETA_SOCKET: get_driver_eta_response_received_empty_5013")
                }
            } catch (e: Exception) {
                android.util.Log.e("ETA_SOCKET", "❌ ETA_SOCKET: get_driver_eta_response_invalid_format_5013 - Error: ${e.message}")
            }
        }
    }

    fun removeEtaListener() {
        android.util.Log.d("ETA_SOCKET", "👂 ETA_SOCKET: get_driver_eta_response_listener_removed_5013")
        mSocket?.off("get_driver_eta_response")
        activeEngagementId = null
        lastJoinedEngagementId = 0
    }

    /**
     * Clears the active engagement ID from memory and preferences.
     * Should be called when the ride is finished or cancelled.
     */
    fun clearEngagement() {
        logger.d("SOCKET_DEBUG: Clearing active engagement: $activeEngagementId")
        this.activeEngagementId = null
        Preferences.saveInt(MyApplication.getInstance(), Preferences.KEY_ACTIVE_ENGAGEMENT_ID, 0)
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
        cleanupSocket("disconnectSocket")
    }



    fun emitSocketEvent_SendSupportMessage(emitEvent: String, jsonObject: JSONObject, ordinal: Int) {
        android.util.Log.d("SUPPORT_CHAT_LOG", "emitSocketEvent_SendSupportMessage [$emitEvent]: $jsonObject")
        mSocket?.emit(emitEvent, jsonObject, object : Ack {
            override fun call(vararg args: Any) {
                Handler(Looper.getMainLooper()).post {
                    try {
                        val responseJson = args[0].toString()
                        android.util.Log.d("SUPPORT_CHAT_LOG", "emitSocketEvent_SendSupportMessage_RESPONSE [$emitEvent]: $responseJson")
                        logger.w("emitSocketEvent $emitEvent: ${JSONObject(responseJson)}")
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

    /**
     * Generic emit with acknowledgment for special events like driver_lookup.
     */
    fun emitWithAck(event: String, params: JSONObject, callback: (JSONObject) -> Unit) {
        if (mSocket == null || !mSocket!!.connected()) {
            logger.e("emitWithAck failed: Socket 5013 not connected. Event: $event")
            return
        }
        
        mSocket?.emit(event, params, object : Ack {
            override fun call(vararg args: Any?) {
                if (args != null && args.isNotEmpty()) {
                    try {
                        val response = normalizeAckPayload(args[0])
                        if (response != null) {
                            Handler(Looper.getMainLooper()).post {
                                callback(response)
                            }
                        } else {
                            logger.e("SOCKET_REQUEST_DEBUG: emitWithAck ($event) empty/unrecognized ACK payload: ${args[0]}")
                        }
                    } catch (e: Exception) {
                        logger.e("SOCKET_REQUEST_DEBUG: emitWithAck ($event) response parse error", e)
                    }
                }
            }
        })
    }

    /**
     * Some socket ACKs arrive as `[payload]` instead of a plain object. Normalize
     * them here so callers consistently receive the actual JSON payload.
     */
    private fun normalizeAckPayload(rawPayload: Any?): JSONObject? {
        rawPayload ?: return null

        return when (rawPayload) {
            is JSONObject -> rawPayload
            is JSONArray -> extractAckObject(rawPayload)
            is String -> parseAckString(rawPayload)
            else -> parseAckString(rawPayload.toString())
        }
    }

    private fun parseAckString(rawPayload: String): JSONObject? {
        val trimmed = rawPayload.trim()
        if (trimmed.isEmpty()) return null

        return when {
            trimmed.startsWith("{") -> JSONObject(trimmed)
            trimmed.startsWith("[") -> extractAckObject(JSONArray(trimmed))
            else -> null
        }
    }

    private fun extractAckObject(jsonArray: JSONArray): JSONObject? {
        if (jsonArray.length() == 0) return null

        val firstItem = jsonArray.opt(0) ?: return null
        return when (firstItem) {
            is JSONObject -> firstItem
            is JSONArray -> extractAckObject(firstItem)
            is String -> parseAckString(firstItem)
            else -> parseAckString(firstItem.toString())
        }
    }

    private fun cleanupSocket(reason: String) {
        val socket = mSocket ?: return
        try {
            logger.i("cleanupSocket: reason=$reason id=${socket.id()}")
            socket.off()
            if (socket.connected()) socket.disconnect()
            socket.close()
        } catch (t: Throwable) {
            logger.w("cleanupSocket failed: reason=$reason", t)
        } finally {
            isConnecting = false
            mSocket = null
        }
    }
}
