package com.inride.client.core.network.socket

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Log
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
    private var mSocket: Socket? = null

    private var emitSuccessCallback_SendMessage: EmitSuccessCallback_SendMessage? = null
    private var emitSuccessCallback_ChatList: EmitSuccessCallback_ChatList? = null
    private var emitSuccessCallback_ReceiveMessage: EmitSuccessCallback_ReceiveMessage? = null
    private var emitSuccessCallback_ListOfMessages: EmitSuccessCallback_ListOfMessages? = null

    val onConnected = Emitter.Listener { args ->
        Log.w("SocketManager5009", "onConnected")
    }

    val onPing = Emitter.Listener { args ->
        Log.w("SocketManager5009", "onPing")
    }

    val onConnecting = Emitter.Listener { args ->
        Log.w("SocketManager5009", "onConnecting")
    }

    val onDisconnect = Emitter.Listener { args ->
        Log.w("SocketManager5009", "onDisconnect")
    }

    val onConnectError = Emitter.Listener { args ->
        Log.w("SocketManager5009", "onConnectError: ${args.contentToString()}")
    }

    val onGetDriverETA = Emitter.Listener { args ->
        try {
            if (Preferences.getBool(MyApplication.getInstance(), Preferences.KEY_IS_SOCKET)) {
                Log.w("SocketManager5009", "onGetDriverETA: ${JSONObject(args[0].toString())}")
                CustomerArrivedSocket().apply {
                    message = JSONObject(args[0].toString()).toString()
                    EventBus.getDefault().post(this)
                }
            } else {
                mSocket?.off("get_driver_eta")
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    val onChatListListener = Emitter.Listener { args ->
        try {
            emitSuccessCallback_ReceiveMessage?.onEmitSuccessCallback_ReceiveMessage(
                JSONObject(args[0].toString())
            )
            Log.e("KamleshJi", "onChatListListener: ${JSONObject(args[0].toString())}")
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    val onSocketWelcome = Emitter.Listener { args ->
        try {
            Log.w("SocketManager5009", "onSocketWelcome2: ${args.contentToString()}")
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun connectSocket(mContext: Context): Socket? {
        Log.w("SocketManager 5009", "connectSocket")
        if (mSocket != null && mSocket!!.connected()) return mSocket

        try {
            val httpLoggingInterceptor = HttpLoggingInterceptor().apply {
                setLevel(HttpLoggingInterceptor.Level.BODY)
            }
            Log.w("SocketManager okhttp3", httpLoggingInterceptor.toString())

            val okHttpClient = OkHttpClient.Builder()
                .addInterceptor(httpLoggingInterceptor)
                .build()

            val options = IO.Options().apply {
                callFactory = okHttpClient
                webSocketFactory = okHttpClient
                reconnection = true
                query = "user_id=${Preferences.get(mContext, Preferences.KEY_USER_ID)}&user_type=0&access_token=${Preferences.get(mContext, Preferences.ACCESS_TOKEN)}"
            }

            // Use configured socket path (set from remote config url_config_test)
            Log.e("SocketManager", "SOCKET_PATH value: '${SocketConstant.SOCKET_PATH}', SERVER_URL: '${SocketConstant.SERVER_URL}'")
            if (!SocketConstant.SOCKET_PATH.isNullOrEmpty()) {
                options.path = SocketConstant.SOCKET_PATH
                Log.e("SocketManager============", "Socket path APPLIED: ${options.path}")
            } else {
                Log.e("SocketManager============ 11", "Socket path is NULL/EMPTY — using default /socket.io/")
            }

            Logger.getLogger(javaClass.name).level = Level.ALL

            mSocket = IO.socket(SocketConstant.SERVER_URL, options)

            mSocket?.apply {
                on("onConnected", onConnected)
                on(Socket.EVENT_PING, onPing)
                on(Socket.EVENT_CONNECTING, onConnecting)
                on(Socket.EVENT_DISCONNECT, onDisconnect)
                on(Socket.EVENT_CONNECT_ERROR, onConnectError)
                on(Socket.EVENT_CONNECT_TIMEOUT, onConnectError)
                on("get_driver_eta", onGetDriverETA)
                on("welcome2", onSocketWelcome)
                connect()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        Log.i("asdasdas", "connectSocket: mSocket${mSocket?.id()}")
        return mSocket
    }

    fun isSocketConnected(): Boolean {
        return mSocket?.let { socket ->
            if (socket.connected()) {
                Log.i("adsdsa", "connectSocket: mSocket${socket.id()}")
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
                        Log.w("SocketManager", "emitSocketEvent $emitEvent: ${JSONObject(args[0].toString())}")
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
                        Log.w("SocketManager", "emitSocketEvent $emitEvent: ${JSONObject(args[0].toString())}")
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
                        Log.w("SocketManager", "emitSocketEvent_ChatList $emitEvent: ${JSONObject(args[0].toString())}")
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
                        Log.w("SocketManager", "emitSocketEvent_ListOfMessages $emitEvent: ${JSONObject(args[0].toString())}")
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
