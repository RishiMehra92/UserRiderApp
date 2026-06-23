package com.inride.client.core.network.call.socket

import android.util.Log

import io.socket.client.Socket
import io.socket.emitter.Emitter
import kotlinx.coroutines.flow.receiveAsFlow
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.coroutines.channels.onFailure
import kotlinx.coroutines.flow.asSharedFlow
@Singleton
class CallSocketManager @Inject constructor() {

    private val TAG = "CallSocketManager"

    private val _callEvents = kotlinx.coroutines.flow.MutableSharedFlow<JSONObject>(extraBufferCapacity = 100)
    val callEvents = _callEvents.asSharedFlow()

    private val socket: Socket?
        get() = com.inride.client.core.util.MyApplication.getInstance().getSocketRequestManager()?.mSocket

    // Generic listener for all call events
    private fun createListener(eventName: String): Emitter.Listener {
        return Emitter.Listener { args ->
            try {
                val data = args[0] as JSONObject
                data.put("_event_name", eventName)
                Log.e("CallLog", "⬇️ Received call event: $eventName | data: $data")
                val result = _callEvents.tryEmit(data)
                if (!result) {
                    Log.e("CallLog", "❌ Failed to emit socket event to flow: $eventName")
                }
            } catch (e: Exception) {
                Log.e("CallLog", "❌ Error parsing call event $eventName", e)
            }
        }
    }

    private var isRegistered = false
    private var registeredSocket: Socket? = null

    fun registerListeners() {
        val currentSocket = socket
        if (currentSocket == null) {
            Log.e("CallLog", "❌ Socket is null, cannot register listeners")
            return
        }
        
        isRegistered = true
        registeredSocket = currentSocket
        Log.e("CallLog", "Registering call socket listeners. socket is null? false, connected: ${currentSocket.connected()}")
        
        currentSocket.apply {
            off("call:ringing")
            off("call:incoming")
            off("call:accepted")
            off("call:accept")
            off("call:offer")
            off("call:answer")
            off("call:ice")
            off("call:rejected")
            off("call:missed")
            off("call:ended")
            off("call:end")
            off("call:cancelled")
            off("call:error")

            on("call:ringing", createListener("call:ringing"))
            on("call:incoming", createListener("call:incoming"))
            on("call:accepted", createListener("call:accepted"))
            on("call:accept", createListener("call:accept"))
            on("call:offer", createListener("call:offer"))
            on("call:answer", createListener("call:answer"))
            on("call:ice", createListener("call:ice"))
            on("call:rejected", createListener("call:rejected"))
            on("call:missed", createListener("call:missed"))
            on("call:ended", createListener("call:ended"))
            on("call:end", createListener("call:end"))
            on("call:cancelled", createListener("call:cancelled"))
            on("call:error", createListener("call:error"))
        } ?: Log.e("CallLog", "❌ Socket is null, cannot register listeners")
    }

    fun unregisterListeners() {
        Log.e("CallLog", "Unregistering call socket listeners")
        isRegistered = false
        socket?.apply {
            off("call:ringing")
            off("call:incoming")
            off("call:accepted")
            off("call:accept")
            off("call:offer")
            off("call:answer")
            off("call:ice")
            off("call:rejected")
            off("call:missed")
            off("call:ended")
            off("call:end")
            off("call:cancelled")
            off("call:error")
        }
    }

    fun emitCallEvent(eventName: String, payload: JSONObject) {
        if (socket == null) {
            Log.e("CallLog", "❌ Cannot emit $eventName, socket is NULL. Payload: $payload")
        } else if (socket?.connected() != true) {
            Log.e("CallLog", "⚠️ Socket is NOT CONNECTED. Attempting to emit $eventName anyway. Payload: $payload")
            socket?.emit(eventName, payload)
        } else {
            Log.e("CallLog", "⬆️ Emitting $eventName with payload: $payload")
            socket?.emit(eventName, payload)
        }
    }

    fun initiateCall(
        engagementId: String,
        calleeId: String,
        calleeRole: String,
        callerRole: String,
        callerName: String
    ) {
        val payload = JSONObject().apply {
            put("engagement_id", engagementId)
            put("callee_id", calleeId)
            put("callee_role", calleeRole)
            put("caller_role", callerRole)
            put("caller_name", callerName)
        }
        emitCallEvent("call:initiate", payload)
    }

    fun acceptCall(engagementId: String, callId: String?) {
        val payload = JSONObject().apply {
            put("engagement_id", engagementId)
            if (callId != null) put("call_id", callId)
        }
        Log.e("CallLog", "⬆️ Emitting call:accept with payload: $payload, connected: ${socket?.connected()}")
        socket?.emit("call:accept", payload)
    }

    fun rejectCall(engagementId: String) {
        val payload = JSONObject().apply {
            put("engagement_id", engagementId)
        }
        emitCallEvent("call:reject", payload)
    }

    fun endCall(engagementId: String) {
        val payload = JSONObject().apply {
            put("engagement_id", engagementId)
        }
        emitCallEvent("call:end", payload)
    }

    private var lastOfferSdp: String? = null
    private var lastAnswerSdp: String? = null
    private val sentIceCandidates = mutableSetOf<String>()

    fun clearDeduplication() {
        lastOfferSdp = null
        lastAnswerSdp = null
        sentIceCandidates.clear()
    }

    fun sendOffer(engagementId: String, callId: String?, sdpStr: String) {
        if (lastOfferSdp == sdpStr) {
            Log.d("CallLog", "⏩ Skipping duplicate call:offer")
            return
        }
        lastOfferSdp = sdpStr

        val payload = JSONObject().apply {
            put("engagement_id", engagementId)
            if (callId != null) put("call_id", callId)
            val sdpObj = JSONObject().apply {
                put("type", "offer")
                put("sdp", sdpStr)
            }
            put("sdp", sdpObj)
        }
        emitCallEvent("call:offer", payload)
    }

    fun sendAnswer(engagementId: String, callId: String?, sdpStr: String) {
        if (lastAnswerSdp == sdpStr) {
            Log.d("CallLog", "⏩ Skipping duplicate call:answer")
            return
        }
        lastAnswerSdp = sdpStr

        val payload = JSONObject().apply {
            put("engagement_id", engagementId)
            if (callId != null) put("call_id", callId)
            val sdpObj = JSONObject().apply {
                put("type", "answer")
                put("sdp", sdpStr)
            }
            put("sdp", sdpObj)
        }
        emitCallEvent("call:answer", payload)
    }

    fun sendIceCandidate(engagementId: String, callId: String?, sdpMid: String, sdpMLineIndex: Int, candidate: String) {
        if (sentIceCandidates.contains(candidate)) {
            Log.d("CallLog", "⏩ Skipping duplicate call:ice")
            return
        }
        sentIceCandidates.add(candidate)

        val payload = JSONObject().apply {
            put("engagement_id", engagementId)
            if (callId != null) put("call_id", callId)
            val candidateObj = JSONObject().apply {
                put("sdpMid", sdpMid)
                put("sdpMLineIndex", sdpMLineIndex)
                put("candidate", candidate)
            }
            put("candidate", candidateObj)
        }
        emitCallEvent("call:ice", payload)
    }
}
