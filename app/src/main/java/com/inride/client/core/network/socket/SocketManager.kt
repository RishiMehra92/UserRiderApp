package com.inride.client.core.network.socket

import android.content.Context
import android.os.Handler
import android.os.Looper
import com.inride.client.BuildConfig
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

class SocketManager {
    private val logger = AppLogger.create<SocketManager>()
    private var mSocket: Socket? = null
    @Volatile private var isConnecting = false

    private var emitSuccessCallback_SendMessage: EmitSuccessCallback_SendMessage? = null
    private var emitSuccessCallback_ChatList: EmitSuccessCallback_ChatList? = null
    private var emitSuccessCallback_ReceiveMessage: EmitSuccessCallback_ReceiveMessage? = null
    private var emitSuccessCallback_ListOfMessages: EmitSuccessCallback_ListOfMessages? = null
    private var activeEngagementId: Int? = null
    private var lastJoinedEngagementId: Int = 0
    private var isJoined = false
    private var isListenerAttached = false

    private val onConnected = Emitter.Listener { args ->
        isConnecting = false
        android.util.Log.d("SOCKET_TRACE", "✅ SOCKET_TRACE: event_connect_received")
        if (mSocket != null) {
            android.util.Log.d("SOCKET_TRACE", "🆔 SOCKET_TRACE: socket_id = ${mSocket?.id()}")
        }
        val userId = Preferences.get(MyApplication.getInstance(), Preferences.KEY_USER_ID)
        logger.w("5009 socket connected Socket_ID: ${mSocket?.id()} User_ID: $userId URL: ${SocketConstant.SERVER_URL}")
        
        // Notify UI about successful connection
        EventBus.getDefault().post(SocketConnectionStatusEvent(5009, true))

        isJoined = false
        isListenerAttached = false

        val persistedId = Preferences.getInt(MyApplication.getInstance(), Preferences.KEY_ACTIVE_ENGAGEMENT_ID)
        val idToJoin = if (persistedId != 0) persistedId else activeEngagementId
        
        idToJoin?.let { id ->
            android.util.Log.d("ETA_SOCKET", "🔄 ETA_SOCKET: re-joining engagement $id after connect")
            setupDriverEtaSocket(id)
        }
    }
    val onPing = Emitter.Listener { args ->
        logger.w("onPing")
    }
    val onConnecting = Emitter.Listener { args ->
        logger.w("onConnecting")
    }
    private val onDisconnect = Emitter.Listener { args ->
        isConnecting = false
        val reason = if (args.isNotEmpty()) args[0].toString() else "unknown"
        android.util.Log.w("SOCKET_TRACE", "❌ SOCKET_TRACE: event_disconnect_received with reason: $reason")
        val userId = Preferences.get(MyApplication.getInstance(), Preferences.KEY_USER_ID)
        logger.w("5009 socket disconnect Socket_ID: ${mSocket?.id()} User_ID: $userId URL: ${SocketConstant.SERVER_URL}")
        
        isJoined = false
        isListenerAttached = false
        lastJoinedEngagementId = 0
        
        // Notify UI about disconnection
        EventBus.getDefault().post(SocketConnectionStatusEvent(5009, false))
    }
    private val onConnectError = Emitter.Listener { args ->
        isConnecting = false
        val error = if (args.isNotEmpty()) args[0].toString() else "unknown"
        android.util.Log.e("SOCKET_TRACE", "⚠️ SOCKET_TRACE: event_connect_error with error: $error")
        logger.w("SOCKET_DEBUG: !!! RIDES SOCKET (5009) CONNECTION ERROR !!! Detail: $error")
        
        // Notify UI about connection error/failure
        EventBus.getDefault().post(SocketConnectionStatusEvent(5009, false))

        if (args.isNotEmpty() && args[0] is JSONObject) {
            logger.w("SOCKET_DEBUG: Error JSON: ${args[0]}")
        }
        if (args.isNotEmpty() && args[0] is Exception) {
            (args[0] as Exception).printStackTrace()
        }
    }

    private val onReconnect = Emitter.Listener { args ->
        logger.w("SOCKET_DEBUG: RIDES SOCKET (5009) RECONNECTED. New ID: ${mSocket?.id()}")
    }

    private val onReconnectAttempt = Emitter.Listener { args ->
        val attempt = if (args.isNotEmpty()) args[0] else "unknown"
        android.util.Log.d("SOCKET_TRACE", "🔄 SOCKET_TRACE: event_reconnect_attempt #$attempt")
        logger.d("SOCKET_DEBUG: RIDES SOCKET (5009) RECONNECT ATTEMPT: #$attempt")
    }

    private val onReconnectError = Emitter.Listener { args ->
        val error = if (args.isNotEmpty()) args[0] else "Unknown error"
        logger.e("SOCKET_DEBUG: RIDES SOCKET (5009) RECONNECT ERROR: $error")
    }


    val onChatListListener = Emitter.Listener { args ->
        try {
            val data = JSONObject(args[0].toString())
            logger.e("onChatListListener: $data")
            
            // Post to local callback for ChatActivity UI updates if listener is attached
            emitSuccessCallback_ReceiveMessage?.onEmitSuccessCallback_ReceiveMessage(data)
            
            // Post to global EventBus for other screens (e.g., ArrivingDriverActivity for the red dot)
            val myUserId = Preferences.get(MyApplication.getInstance(), Preferences.KEY_USER_ID)
            val senderId = data.optString("sender_id")
            
            // Only trigger global notification relay if the message is from someone else
            if (senderId != myUserId) {
                val notificationObj = JSONObject()
                notificationObj.put(com.inride.client.core.fcm.NotificationConstant.KEY_FLAG, 21) // Flag 21 = Chat
                notificationObj.put(com.inride.client.core.fcm.NotificationConstant.KEY_MESSAGE, data.toString())
                
                val messageStr = notificationObj.toString()
                
                // Post CustomerRequestSocket for HomeActivity and NotificationHelper
                val requestEvent = CustomerRequestSocket()
                requestEvent.message = messageStr
                EventBus.getDefault().post(requestEvent)
                
                // Post CustomerArrivedSocket for ArrivingDriverActivity red dot
                val arrivedEvent = CustomerArrivedSocket()
                arrivedEvent.message = messageStr
                EventBus.getDefault().post(arrivedEvent)
                
                logger.d("CHAT_SOCKET: Posted global chat events for UI synchronization")
            }
        } catch (e: Exception) {
            logger.e("CHAT_SOCKET: Error in onChatListListener", e)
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

    fun connectSocket(mContext: Context): Socket? {
        val userId = Preferences.get(mContext, Preferences.KEY_USER_ID)
        val accessToken = Preferences.get(mContext, Preferences.ACCESS_TOKEN)
        
        logger.w("connectSocket: userId=$userId, hasToken=${!accessToken.isNullOrEmpty()}")
        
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
                    if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY
                    else HttpLoggingInterceptor.Level.NONE
                )
            }

            val okHttpClient = OkHttpClient.Builder()
                .addInterceptor(httpLoggingInterceptor)
                .build()

            val options = IO.Options().apply {
                callFactory = okHttpClient
                webSocketFactory = okHttpClient
                reconnection = true
                reconnectionAttempts = 5
                reconnectionDelay = 2000
                reconnectionDelayMax = 8000
                timeout = 20000
                transports = arrayOf("websocket", "polling")
                
                val safeUserId = if (userId.isNullOrEmpty() || userId.equals("null", true) || userId.equals("NA", true)) "" else userId
                val safeToken = if (accessToken.isNullOrEmpty() || accessToken.equals("null", true) || accessToken.equals("NA", true)) "" else accessToken
                
                query = "user_id=$safeUserId&user_type=0&access_token=$safeToken"
            }

            val fullUrl = SocketConstant.SERVER_URL
            val path = SocketConstant.CHAT_SOCKET_PATH ?: "/socket.io/"
            android.util.Log.d("SOCKET_TRACE", "🔌 SOCKET_TRACE: Attempting socket connect to $fullUrl with query: ${options.query} and path: $path")
            logger.w("SOCKET_DEBUG: Preparing connection to $fullUrl with path '$path'")

            if (!SocketConstant.CHAT_SOCKET_PATH.isNullOrEmpty()) {
                options.path = SocketConstant.CHAT_SOCKET_PATH
            }

            mSocket = IO.socket(SocketConstant.SERVER_URL, options)

            mSocket?.apply {
                on(Socket.EVENT_CONNECT, onConnected)
                on(Socket.EVENT_DISCONNECT, onDisconnect)
                on(Socket.EVENT_CONNECT_ERROR, onConnectError)
                on("welcome") { args ->
                    android.util.Log.d("SOCKET_TRACE", "👋 SOCKET_TRACE: welcome_received = ${if (args.isNotEmpty()) args[0] else "empty"}")
                }
                on("notification") { args ->
                    android.util.Log.d("SOCKET_TRACE", "🔔 SOCKET_TRACE: notification_received = ${if (args.isNotEmpty()) args[0] else "empty"}")
                }

                logger.w("SOCKET_DEBUG: Invoking connect(). Current state: disconnected")
                isConnecting = true
                connect()
            }
        } catch (e: Exception) {
            logger.e("SOCKET_DEBUG: connectSocket failed", e)
            e.printStackTrace()
        }

        logger.i("connectSocket trace: mSocket ID ${mSocket?.id()} isConnected=${mSocket?.connected()}")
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
        
        android.util.Log.d("ETA_SOCKET", "🚀 ETA_SOCKET: setupDriverEtaSocket started for engagement $engagementId")
        this.activeEngagementId = engagementId
        Preferences.saveInt(MyApplication.getInstance(), Preferences.KEY_ACTIVE_ENGAGEMENT_ID, engagementId)

        // 1. Always register listener first to ensure no events are missed
        setupEtaListener()

        // 2. Handle room join based on connection state
        val isConnected = mSocket != null && mSocket!!.connected()
        android.util.Log.d("SOCKET_TRACE", "📡 SOCKET_TRACE: socket_connected = $isConnected")
        
        if (isConnected) {
            joinEngagement(engagementId)
        } else {
            android.util.Log.d("ETA_SOCKET", "⏳ ETA_SOCKET: join_queued = socket_not_connected")
            connectSocket(MyApplication.getInstance())
        }
    }

    fun joinEngagement(engagementId: Int) {
        if (engagementId == 0) return
        
        // Prevent duplicate join emits for the same ID if socket is already connected
        if (lastJoinedEngagementId == engagementId && mSocket?.connected() == true) {
            android.util.Log.d("ETA_SOCKET", "🚫 ETA_SOCKET: join_skipped = already_joined_to_$engagementId")
            return
        }

        val json = JSONObject().apply {
            put("engagement_id", engagementId) 
        }
        
        android.util.Log.d("ETA_SOCKET", "📦 ETA_SOCKET: join_payload = $json")
        android.util.Log.d("ETA_SOCKET", "📤 ETA_SOCKET: join_engagement_room_emit_called (No Ack requested)")

        mSocket?.emit("join_engagement_room", json)
        lastJoinedEngagementId = engagementId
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

    private fun setupEtaListener() {
        android.util.Log.d("ETA_SOCKET", "👂 ETA_SOCKET: get_driver_eta_response_listener_registered")
        
        mSocket?.off("get_driver_eta_response")
        mSocket?.on("get_driver_eta_response") { args ->
            try {
                if (args.isNotEmpty()) {
                    val rawResponse = args[0].toString()
                    android.util.Log.d("ETA_SOCKET", "📥 ETA_SOCKET: get_driver_eta_response_received_raw = $rawResponse")
                    
                    android.util.Log.d("ETA_SOCKET", "✅ ETA_SOCKET: get_driver_eta_response_parsed_success")
                    
                    // Wrap in CustomerArrivedSocket for HomeActivity compatibility
                    val event = CustomerArrivedSocket().apply {
                        message = rawResponse
                    }
                    EventBus.getDefault().post(event)
                } else {
                    android.util.Log.w("ETA_SOCKET", "⚠️ ETA_SOCKET: get_driver_eta_response_received_empty")
                }
            } catch (e: Exception) {
                android.util.Log.e("ETA_SOCKET", "❌ ETA_SOCKET: get_driver_eta_response_invalid_format - Error: ${e.message}")
            }
        }
    }

    fun removeEtaListener() {
        android.util.Log.d("ETA_SOCKET", "👂 ETA_SOCKET: get_driver_eta_response_listener_removed")
        mSocket?.off("get_driver_eta_response")
        activeEngagementId = null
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
        if (mSocket == null) {
            logger.e("emitSocketEvent_SendMessage failed: mSocket is NULL. Event: $emitEvent")
            return
        }
        mSocket?.emit(emitEvent, jsonObject, object : Ack {
            override fun call(vararg args: Any) {
                Handler(Looper.getMainLooper()).post {
                    try {
                        logger.w("emitSocketEvent $emitEvent: ${JSONObject(args[0].toString())}")
                        val obj = JSONObject(args[0].toString())
                        emitSuccessCallback_SendMessage?.onEmitSuccessCallback_SendMessage(obj)
                    } catch (e: Exception) {
                        logger.e("emitSocketEvent_SendMessage progress error", e)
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
        if (mSocket == null) {
            logger.e("emitSocketEvent_ListOfMessages failed: mSocket is NULL. Event: $emitEvent")
            return
        }
        mSocket?.emit(emitEvent, jsonObject, object : Ack {
            override fun call(vararg args: Any) {
                Handler(Looper.getMainLooper()).post {
                    try {
                        logger.w("emitSocketEvent_ListOfMessages $emitEvent: ${JSONObject(args[0].toString())}")
                        val obj = JSONObject(args[0].toString())
                        emitSuccessCallback_ListOfMessages?.onEmitSuccessCallback_ListOfMessages(obj)
                    } catch (e: Exception) {
                        logger.e("emitSocketEvent_ListOfMessages progress error", e)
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
        if (mSocket == null) {
            logger.e("setEmitSuccessCallback_ReceiveMessage: mSocket is NULL. Listener for $engagementID will NOT be attached yet.")
        }
        mSocket?.off("msg_receiver_listener_${engagementID}_${customerID}")
        mSocket?.on("msg_receiver_listener_${engagementID}_${customerID}", onChatListListener)
        this.emitSuccessCallback_ReceiveMessage = emitSuccessCallback20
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
