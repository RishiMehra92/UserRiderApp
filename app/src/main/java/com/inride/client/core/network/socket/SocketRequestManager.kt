package com.inride.client.core.network.socket

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Log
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
        Log.w("SocketManager", "onConnected")
    }

    val onPing = Emitter.Listener { args ->
        Log.w("SocketManager", "onPing")
    }

    val onConnecting = Emitter.Listener { args ->
        Log.w("SocketManager", "onConnecting")
    }

    val onDisconnect = Emitter.Listener { args ->
        Log.w("SocketManager", "onDisconnect")
    }

    val onConnectError = Emitter.Listener { args ->
        // Intentionally empty based on original Java code
    }

    val onSocketWelcome = Emitter.Listener { args ->
        try {
            Log.w("Socket onSocketWelcome", "onSocketWelcome: ${args.contentToString()}")
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    val onSocketNotification = Emitter.Listener { args ->
        try {
            Log.w("Socket onSocketNotification", "onSocketNotification: ${JSONObject(args[0].toString())}")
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
            Log.w("Socket onSocketNotification", "onSocketSupportReply: ${JSONObject(args[0].toString())}")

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
        Log.w("SocketManager", "connectSocket ${SocketConstant.SERVER_URL_REQUEST}")
        if (mSocket != null && mSocket!!.connected()) return mSocket

        try {
            Log.w("SocketManager", "NOOconnectSocket")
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
            if (!SocketConstant.SOCKET_PATH.isNullOrEmpty()) {
                options.path = SocketConstant.SOCKET_PATH
                Log.e("SocketRequestManager", "Socket path APPLIED: ${options.path}, SERVER_URL_REQUEST: '${SocketConstant.SERVER_URL_REQUEST}'")
            } else {
                Log.e("SocketRequestManager", "Socket path is NULL/EMPTY — using default /socket.io/, SERVER_URL_REQUEST: '${SocketConstant.SERVER_URL_REQUEST}'")
            }

            Logger.getLogger(javaClass.name).level = Level.ALL

            mSocket = IO.socket(SocketConstant.SERVER_URL_REQUEST, options)

            mSocket?.apply {
                on("onConnected", onConnected)
                on(Socket.EVENT_PING, onPing)
                on(Socket.EVENT_CONNECTING, onConnecting)
                on(Socket.EVENT_DISCONNECT, onDisconnect)
                on(Socket.EVENT_CONNECT_ERROR, onConnectError)
                on(Socket.EVENT_CONNECT_TIMEOUT, onConnectError)
                on("welcome", onSocketWelcome)
                on("notification", onSocketNotification)
                on("newEngagementChatMessage", onSocketSupportReply)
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

    fun emitSocketEvent_NetworkInfo(emitEvent: String, jsonObject: JSONObject) {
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

    fun emitSocketEvent_SendSupportMessage(emitEvent: String, jsonObject: JSONObject, ordinal: Int) {
        mSocket?.emit(emitEvent, jsonObject, object : Ack {
            override fun call(vararg args: Any) {
                Handler(Looper.getMainLooper()).post {
                    try {
                        Log.w("SocketManager", "emitSocketEvent $emitEvent: ${JSONObject(args[0].toString())}")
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
                        Log.w("SocketManager", "emitSocketEvent_ReceiveSupportMessage $emitEvent: ${JSONArray(args[0].toString())}")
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
