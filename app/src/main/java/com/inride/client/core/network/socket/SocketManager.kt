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
    private var isJoined = false
    private var isListenerAttached = false

    private val onConnected = Emitter.Listener { args ->
        isConnecting = false
        android.util.Log.d("SOCKET_TRACE", "✅ Socket Connected")
        val userId = Preferences.get(MyApplication.getInstance(), Preferences.KEY_USER_ID)
        logger.w("5009 socket connected Socket_ID: ${mSocket?.id()} User_ID: $userId URL: ${SocketConstant.SERVER_URL}")
        
        // Notify UI about successful connection
        EventBus.getDefault().post(SocketConnectionStatusEvent(5009, true))

        val persistedId = Preferences.getInt(MyApplication.getInstance(), Preferences.KEY_ACTIVE_ENGAGEMENT_ID)
        val idToJoin = if (persistedId != 0) persistedId else activeEngagementId
        
        idToJoin?.let { id ->
            if (!isJoined) {
                joinEngagement(id)
                isJoined = true
            } else {
                android.util.Log.d("SOCKET_TRACE", "🚫 Skipping duplicate join")
            }

            if (!isListenerAttached) {
                setupEtaListener()
                isListenerAttached = true
            } else {
                android.util.Log.d("SOCKET_TRACE", "🚫 Skipping duplicate listener")
            }
        }
    }
    val onPing = Emitter.Listener { args ->
        logger.w("onPing")
    }
    val onConnecting = Emitter.Listener { args ->
        logger.w("onConnecting")
    }
    val onDisconnect = Emitter.Listener { args ->
        isConnecting = false
        android.util.Log.d("SOCKET_TRACE", "❌ Socket Disconnected")
        val userId = Preferences.get(MyApplication.getInstance(), Preferences.KEY_USER_ID)
        logger.w("5009 socket disconnect Socket_ID: ${mSocket?.id()} User_ID: $userId URL: ${SocketConstant.SERVER_URL}")
        
        isJoined = false
        isListenerAttached = false
        
        // Notify UI about disconnection
        EventBus.getDefault().post(SocketConnectionStatusEvent(5009, false))
    }
    private val onConnectError = Emitter.Listener { args ->
        isConnecting = false
        val error = if (args.isNotEmpty()) args[0] else "Unknown error"
        android.util.Log.d("SOCKET_TRACE", "⚠️ Socket Error: $error")
        logger.w("SOCKET_DEBUG: !!! RIDES SOCKET (5009) CONNECTION ERROR !!! Detail: $error")
        
        // Notify UI about connection error/failure
        EventBus.getDefault().post(SocketConnectionStatusEvent(5009, false))

        if (error is JSONObject) {
            logger.w("SOCKET_DEBUG: Error JSON: $error")
        }
        if (error is Exception) {
            error.printStackTrace()
        }
    }

    private val onReconnect = Emitter.Listener { args ->
        logger.w("SOCKET_DEBUG: RIDES SOCKET (5009) RECONNECTED. New ID: ${mSocket?.id()}")
    }

    private val onReconnectAttempt = Emitter.Listener { args ->
        val attempt = if (args.isNotEmpty()) args[0] else "unknown"
        logger.d("SOCKET_DEBUG: RIDES SOCKET (5009) RECONNECT ATTEMPT: #$attempt")
    }

    private val onReconnectError = Emitter.Listener { args ->
        val error = if (args.isNotEmpty()) args[0] else "Unknown error"
        logger.e("SOCKET_DEBUG: RIDES SOCKET (5009) RECONNECT ERROR: $error")
    }

    val onGetDriverETA = Emitter.Listener { args ->
        logger.d("SOCKET_DEBUG: Received 'get_driver_eta_response' event")
        try {
            val responseData = args[0].toString()
            android.util.Log.d("SOCKET_TRACE", "📍 ETA SOCKET RESPONSE: $responseData")
            try {
                val jObj = JSONObject(responseData)
                val data = jObj.optJSONObject("data") ?: jObj
                val lat = data.optDouble("latitude")
                val lng = data.optDouble("longitude")
                android.util.Log.d("SOCKET_TRACE", "📍 Driver Location (Socket): lat=$lat lng=$lng")
            } catch (e: Exception) {
                // Parse error log already handled below
            }
            logger.w("SOCKET_DEBUG: onGetDriverETA data: $responseData")
            
          //  if (Preferences.getBool(MyApplication.getInstance(), Preferences.KEY_IS_SOCKET)) {
                CustomerArrivedSocket().apply {
                    message = responseData
                    EventBus.getDefault().post(this)
                }
//            } else {
//                logger.w("SOCKET_DEBUG: KEY_IS_SOCKET is false, but keeping listener active for status updates.")
//            }
        } catch (e: Exception) {
            logger.e("SOCKET_DEBUG: Error in onGetDriverETA", e)
            e.printStackTrace()
        }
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
                transports = arrayOf("websocket")
                
                val safeUserId = if (userId.isNullOrEmpty() || userId.equals("null", true) || userId.equals("NA", true)) "" else userId
                val safeToken = if (accessToken.isNullOrEmpty() || accessToken.equals("null", true) || accessToken.equals("NA", true)) "" else accessToken
                
                query = "user_id=$safeUserId&user_type=0&access_token=$safeToken"
            }

            val fullUrl = SocketConstant.SERVER_URL
            val path = SocketConstant.CHAT_SOCKET_PATH ?: "/socket.io/"
            android.util.Log.d("SOCKET_TRACE", "🔌 Attempting socket connect to $fullUrl")
            logger.w("SOCKET_DEBUG: Preparing connection to $fullUrl with path '$path'")

            if (!SocketConstant.CHAT_SOCKET_PATH.isNullOrEmpty()) {
                options.path = SocketConstant.CHAT_SOCKET_PATH
            }

            mSocket = IO.socket(SocketConstant.SERVER_URL, options)

            mSocket?.apply {
                on(Socket.EVENT_CONNECT, onConnected)
                on(Socket.EVENT_DISCONNECT, onDisconnect)
                on(Socket.EVENT_CONNECT_ERROR, onConnectError)
                on("get_driver_eta_response", onGetDriverETA)
                on("welcome", onSocketWelcome)
                on("notification", onSocketNotification)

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


    fun prepareEngagement(engagementId: Int) {
        if (engagementId == 0) return
        this.activeEngagementId = engagementId
        Preferences.saveInt(MyApplication.getInstance(), Preferences.KEY_ACTIVE_ENGAGEMENT_ID, engagementId)
        
        if (isSocketConnected()) {
            if (!isJoined) {
                joinEngagement(engagementId)
                isJoined = true
            } else {
                android.util.Log.d("SOCKET_TRACE", "🚫 Skipping duplicate join")
            }
        } else {
            connectSocket(MyApplication.getInstance())
        }
    }

    fun joinEngagement(engagementId: Int) {
        if (engagementId == 0) return
        this.activeEngagementId = engagementId
        // Persist the engagement ID to handle app restarts/kills
        Preferences.saveInt(MyApplication.getInstance(), Preferences.KEY_ACTIVE_ENGAGEMENT_ID, engagementId)
        
        val json = JSONObject().apply {
            put("engagement_id", engagementId.toString())
        }
        android.util.Log.d("SOCKET_TRACE", "📡 Joining room: engagement_id=$engagementId")

        val isConnected = mSocket != null && mSocket!!.connected()

        if (isConnected) {
            mSocket?.emit("join_engagement_room", json, object : Ack {
                override fun call(vararg args: Any) {
                    android.util.Log.d("SOCKET_TRACE", "📡 join_engagement_room emitted")
                    val userId = Preferences.get(MyApplication.getInstance(), Preferences.KEY_USER_ID)
                    logger.w("room connected Socket_ID: ${mSocket?.id()} User_ID: $userId URL: ${SocketConstant.SERVER_URL}")
                }
            })
        }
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

    fun setupEtaListener() {
        android.util.Log.d("SOCKET_TRACE", "👂 Setting ETA listener")
        mSocket?.off("get_driver_eta_response", onGetDriverETA) // ensure no duplicates
        mSocket?.on("get_driver_eta_response", onGetDriverETA)
    }

    fun removeEtaListener() {
        mSocket?.off("get_driver_eta_response", onGetDriverETA)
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
