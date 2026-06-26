package com.inride.client.core.network.call.socket

import android.content.Context
import android.util.Log
import com.inride.client.core.common.Preferences
import dagger.hilt.android.qualifiers.ApplicationContext
import io.socket.client.IO
import io.socket.client.Socket
import io.socket.emitter.Emitter
import io.socket.engineio.client.transports.WebSocket
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import org.json.JSONObject
import java.net.URI
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Manages the dedicated WebRTC call socket.
 *
 * Connects to: wss://api-dev.inride-admin.com  path=/engagement/socket.io
 * (same server that CallManager uses — NOT the main ride socket on port 5013)
 *
 * Lifecycle:
 *   connect()          → called from CallViewModel.init when a call is about to start
 *   disconnectSocket() → called from CallViewModel.endCall()
 */
@Singleton
class CallSocketManager @Inject constructor(
    @ApplicationContext private val context: Context
) {

    companion object {
        private const val CALL_SERVER_URL  = "https://api-dev.inride-admin.com"
        private const val CALL_SOCKET_PATH = "/engagement/socket.io"
    }

    private val _callEvents = MutableSharedFlow<JSONObject>(
        replay = 5,
        extraBufferCapacity = 10,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    val callEvents = _callEvents.asSharedFlow()

    // ── Dedicated call socket (NOT SocketRequestManager.mSocket / port 5013) ──
    private var callSocket: Socket? = null
    private var lastResetTime = 0L

    private val socket: Socket?
        get() = callSocket

    // ─────────────────────────────────────────────────────────────────────────
    // Socket lifecycle
    // ─────────────────────────────────────────────────────────────────────────

    fun connect() {
        if (callSocket != null) {
            // Socket object exists — either connecting or already connected. Don't create a
            // second socket. Creating a duplicate causes the server to see two sessions from
            // the same user and may route call:offer to the wrong (orphaned) socket.
            if (!isRegistered) {
                // Listeners were stripped by a previous resetForNextCall() that couldn't
                // re-register (e.g., socket was null at the time). Re-register now so the
                // socket is not deaf when the next ViewModel subscribes to callEvents.
                Log.w("CallLog", "connect: socket exists but listeners are unregistered — re-registering")
                registerListeners()
            }
            if (callSocket?.connected() == false) {
                Log.w("CallLog", "connect: socket exists but connected=false. Forcing connect() again.")
                callSocket?.connect()
            }
            Log.d("CallLog", "Call socket already exists (connected=${callSocket?.connected()}) — skipping")
            return
        }

        val userId = Preferences.get(context, Preferences.KEY_USER_ID)
        Log.d("CallLog", "Connecting dedicated call socket (user=$userId) → $CALL_SERVER_URL$CALL_SOCKET_PATH")

        val opts = IO.Options.builder()
            .setPath(CALL_SOCKET_PATH)
            .setQuery("user_id=$userId&role=customer")
            .setTransports(arrayOf(WebSocket.NAME))
            .setReconnection(true)
            .setReconnectionAttempts(5)
            .setReconnectionDelay(1000L)
            .build()

        try {
            callSocket = IO.socket(URI.create(CALL_SERVER_URL), opts)
            // Register listeners BEFORE connect() so no event is missed
            registerListeners()
            callSocket?.connect()
        } catch (e: Exception) {
            Log.e("CallLog", "❌ Call socket connect error: ${e.message}", e)
        }
    }

    fun disconnectSocket() {
        Log.d("CallLog", "Disconnecting dedicated call socket")
        unregisterListeners()
        callSocket?.disconnect()
        callSocket = null
    }

    /**
     * End-of-call reset that keeps the socket alive and ready for the next incoming call.
     *
     * Problem it solves:
     *   disconnectSocket() makes the customer invisible between calls — the server sends
     *   call:incoming on the socket but finds it disconnected (event lost). The customer then
     *   depends entirely on FCM push reliability for the second call notification.
     *
     * What this does instead:
     *   1. Clears dedup state and the _callEvents replay cache (stale events from the
     *      just-ended call don't pollute the next ViewModel).
     *   2. Removes old listeners and immediately re-registers fresh ones on the same socket
     *      (no connection gap — the server can deliver call:incoming the moment the driver
     *      dials again).
     *   3. Does NOT disconnect or null the socket.
     *
     * Stale-event safety:
     *   The server echoes call:ended back to the customer socket ~50 ms after we emit it.
     *   That echo lands in the _callEvents replay buffer (replay=5). The next ViewModel
     *   reads it as a replayed terminal event with CallState.IDLE — the IDLE guard in
     *   handleSocketEvent drops it before endCall() can be triggered.
     */
    fun resetForNextCall() {
        Log.d("CallLog", "resetForNextCall: clearing state, keeping socket alive (connected=${callSocket?.connected()})")
        clearDeduplication()
        // Purge any events buffered from the just-ended call so they don't replay to the
        // next ViewModel (e.g. the server's call:ended loop-back, stale call:offer etc.)
        _callEvents.resetReplayCache()
        lastResetTime = System.currentTimeMillis()
        // Strip listeners so the old callbacks (with captured state from the previous call)
        // are not active when the socket starts receiving the next call's events.
        isRegistered = false
        socket?.apply {
            off(Socket.EVENT_CONNECT)
            off(Socket.EVENT_DISCONNECT)
            off(Socket.EVENT_CONNECT_ERROR)
            off("call:ringing")
            off("call:incoming")
            off("call:accepted")
            off("call:accept")
            off("call:offer")
            off("call:answer")
            off("call:ice")
            off("call:rejected")
            off("call:reject")
            off("call:missed")
            off("call:ended")
            off("call:end")
            off("call:cancelled")
            off("call:cancel")
            off("call:error")
            off("call:busy")
        }
        
        // CLEAR REPLAY CACHE so new ViewModel doesn't get old events (like call:answer)
        // which can corrupt the PeerConnection state before the new call even starts.
        _callEvents.resetReplayCache()
        
        // Re-register immediately so the next call:incoming is forwarded to _callEvents
        // and held in the replay buffer (replay=5) until the new ViewModel subscribes.
        if (callSocket != null) {
            registerListeners()
        }
        Log.d("CallLog", "resetForNextCall: done — socket alive=${callSocket?.connected()}, isRegistered=$isRegistered")
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Listeners
    // ─────────────────────────────────────────────────────────────────────────

    private fun createListener(eventName: String): Emitter.Listener {
        return Emitter.Listener { args ->
            try {
                val data = args[0] as JSONObject
                data.put("_event_name", eventName)
                
                if (eventName == "call:ended" || eventName == "call:end" || eventName == "call:rejected" || eventName == "call:reject" || eventName == "call:cancelled" || eventName == "call:cancel" || eventName == "call:busy" || eventName == "call:missed" || eventName == "call:accepted" || eventName == "call:accept") {
                    if (System.currentTimeMillis() - lastResetTime < 2000L) {
                        Log.w("CallLog", "Ignoring stale terminal event $eventName right after reset (loop-back).")
                        return@Listener
                    }
                    
                    // Clear persisted call data on true terminal events (so it doesn't reappear if the app is reopened)
                    // We specifically do NOT clear it for "call:accepted" because the active call screen needs it.
                    if (eventName != "call:accepted" && eventName != "call:accept") {
                        com.inride.client.core.common.Preferences.save(
                            context,
                            com.inride.client.core.common.Preferences.KEY_ACTIVE_CALL_DATA,
                            ""
                        )
                    }

                    // Stop IncomingCallForegroundService on any terminal event (or if accepted elsewhere)
                    val stopIntent = android.content.Intent(context, com.inride.client.core.network.call.service.IncomingCallForegroundService::class.java).apply {
                        action = com.inride.client.core.network.call.service.IncomingCallForegroundService.ACTION_STOP
                    }
                    context.startService(stopIntent)
                }

                Log.e("CallLog", "⬇️ Received call event: $eventName | data: $data")

                if (eventName == "call:incoming") {
                    handleSocketIncoming(data)
                }

                val result = _callEvents.tryEmit(data)
                if (!result) {
                    Log.e("CallLog", "❌ Failed to emit socket event to flow: $eventName")
                }
            } catch (e: Exception) {
                Log.e("CallLog", "❌ Error parsing call event $eventName", e)
            }
        }
    }

    fun stopForegroundService() {
        try {
            val stopIntent = android.content.Intent(context, com.inride.client.core.network.call.service.IncomingCallForegroundService::class.java).apply {
                action = com.inride.client.core.network.call.service.IncomingCallForegroundService.ACTION_STOP
            }
            context.startService(stopIntent)
        } catch (e: Exception) {
            Log.e("CallLog", "Failed to stop foreground service: ${e.message}")
        }
    }

    private var isRegistered = false
    private var registeredSocket: Socket? = null

    private val pendingEmits = mutableListOf<Pair<String, JSONObject>>()

    fun registerListeners() {
        val currentSocket = socket
        if (currentSocket == null) {
            Log.e("CallLog", "❌ Socket is null, cannot register listeners")
            return
        }
        if (isRegistered && registeredSocket === currentSocket) {
            Log.d("CallLog", "⏩ Listeners already registered on this socket, skipping re-registration")
            return
        }

        isRegistered = true
        registeredSocket = currentSocket
        // NOTE: Do NOT reset replay cache here — resetReplayCache() only runs in
        // unregisterListeners() (call end) to avoid dropping a buffered call:offer.
        Log.e("CallLog", "Registering call socket listeners. connected: ${currentSocket.connected()}")

        currentSocket.apply {
            val events = listOf(
                "call:ringing", "call:incoming", "call:accepted", "call:accept",
                "call:offer", "call:answer", "call:ice", "call:rejected", "call:reject",
                "call:missed", "call:ended", "call:end", "call:cancelled", "call:cancel", "call:error", "call:busy"
            )
            for (event in events) {
                off(event)
                on(event, createListener(event))
            }

            // Flush any pending emits once the socket connects.
            off(Socket.EVENT_CONNECT)
            on(Socket.EVENT_CONNECT) {
                Log.d("CallLog", "✅ Dedicated call socket CONNECTED id=${currentSocket.id()}")
                val emitsToFlush = pendingEmits.toList()
                pendingEmits.clear()
                for ((eventName, payload) in emitsToFlush) {
                    Log.e("CallLog", "⬆️ Flushing pending emit $eventName with payload: $payload")
                    emit(eventName, payload)
                }
            }

            on(Socket.EVENT_DISCONNECT) { args ->
                Log.w("CallLog", "Call socket disconnected: ${args.getOrNull(0)}")
            }
            on(Socket.EVENT_CONNECT_ERROR) { args ->
                Log.e("CallLog", "Call socket error: ${args.getOrNull(0)}")
            }

            // If already connected when registerListeners() is called, flush immediately.
            if (connected()) {
                val emitsToFlush = pendingEmits.toList()
                pendingEmits.clear()
                for ((eventName, payload) in emitsToFlush) {
                    Log.e("CallLog", "⬆️ Flushing pending emit (already-connected) $eventName with payload: $payload")
                    emit(eventName, payload)
                }
            }
        }
    }

    fun unregisterListeners() {
        Log.e("CallLog", "Unregistering call socket listeners — clearing replay cache")
        _callEvents.resetReplayCache()
        isRegistered = false
        registeredSocket = null
        socket?.apply {
            off(Socket.EVENT_CONNECT)
            off(Socket.EVENT_DISCONNECT)
            off(Socket.EVENT_CONNECT_ERROR)
            off("call:ringing")
            off("call:incoming")
            off("call:accepted")
            off("call:accept")
            off("call:offer")
            off("call:answer")
            off("call:ice")
            off("call:rejected")
            off("call:reject")
            off("call:missed")
            off("call:ended")
            off("call:end")
            off("call:cancelled")
            off("call:cancel")
            off("call:error")
            off("call:busy")
        }
    }

    private fun handleSocketIncoming(data: JSONObject) {
        val incomingEid = data.optString("engagement_id")

        // Glare guard: customer and driver tapped "call" at the same time.
        // If we are already in an active call we must NOT launch IncomingCallActivity
        // on top of ActiveCallActivity — two ViewModels sharing the WebRtcManager
        // singleton would both try to create a PeerConnection simultaneously → crash.
        // Reject the incoming call immediately; the server will notify the driver.
        if (com.inride.client.core.util.MyApplication.isCallActive) {
            android.util.Log.w("CallLog", "⚠️ Glare: call:incoming received while isCallActive=true — auto-rejecting incoming $incomingEid")
            rejectCall(incomingEid)
            return
        }

        val isAppInForeground = !com.inride.client.core.util.MyApplication.appMinimized
        if (isAppInForeground) {
            var carModel = data.optString("car_model", "").takeIf { it != "null" } ?: ""
            var carColor = data.optString("car_color", "").takeIf { it != "null" } ?: ""
            var licensePlate = data.optString("license_plate", "").takeIf { it != "null" } ?: ""
            var callerName = data.optString("caller_name", "Unknown").takeIf { it != "null" } ?: "Unknown"
            var callerImage = data.optString("caller_image", "").takeIf { it != "null" } ?: ""

            // ── Primary: ArrivingDriverViewModel cache (processed & merged data) ──
            val cachedModel = com.inride.client.core.util.MyApplication.currentRideCarModel
            val cachedColor = com.inride.client.core.util.MyApplication.currentRideCarColor
            val cachedPlate = com.inride.client.core.util.MyApplication.currentRideLicensePlate
            val cachedDriverName = com.inride.client.core.util.MyApplication.currentRideDriverName
            val cachedDriverImage = com.inride.client.core.util.MyApplication.currentRideDriverImage

            if (carModel.isBlank() && cachedModel.isNotBlank()) carModel = cachedModel
            if (carColor.isBlank() && cachedColor.isNotBlank()) carColor = cachedColor
            if (licensePlate.isBlank() && cachedPlate.isNotBlank()) licensePlate = cachedPlate
            if ((callerName.isBlank() || callerName == "Unknown") && cachedDriverName.isNotBlank()) callerName = cachedDriverName
            if (callerImage.isBlank() && cachedDriverImage.isNotBlank()) callerImage = cachedDriverImage

            // ── Secondary fallback: LAST_ENGAGEMENT_DATA ──────────────────────────
            if (carModel.isBlank() || licensePlate.isBlank()) {
                try {
                    val engagementJson = com.inride.client.core.common.Preferences.get(context, com.inride.client.core.common.Preferences.LAST_ENGAGEMENT_DATA)
                    if (!engagementJson.isNullOrEmpty()) {
                        val engagementInfo = com.google.gson.Gson().fromJson(
                            engagementJson,
                            com.inride.client.domain.models.LoginOtp.LastEngagementInfo::class.java
                        )
                        if (carModel.isBlank()) {
                            val brand = engagementInfo.vehicle_brand?.takeIf { it != "null" } ?: ""
                            val model = engagementInfo.vehicle_model?.takeIf { it != "null" } ?: engagementInfo.vehicleName ?: ""
                            carModel = buildString {
                                if (brand.isNotBlank()) append(brand)
                                if (model.isNotBlank()) {
                                    if (isNotBlank()) append(" ")
                                    append(model)
                                }
                            }.trim()
                        }
                        if (carColor.isBlank()) {
                            carColor = engagementInfo.vehicle_color?.takeIf { it != "null" } ?: ""
                        }
                        if (licensePlate.isBlank()) {
                            licensePlate = com.inride.client.presentation.arriving.util.PlateMapper.getPlainPlateString(
                                ps = engagementInfo.plateStructure,
                                fallback = engagementInfo.vehicleNo ?: engagementInfo.driverCarNo ?: "",
                                isArabic = false
                            ).takeIf { it != "null" } ?: ""
                        }
                    }
                } catch (e: Exception) {
                    android.util.Log.e("CallLog", "Failed to parse LAST_ENGAGEMENT_DATA: ${e.message}")
                }
            }

            val intent = android.content.Intent(context, com.inride.client.presentation.call.ui.IncomingCallActivity::class.java).apply {
                flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK or android.content.Intent.FLAG_ACTIVITY_SINGLE_TOP
                putExtra("EXTRA_ENGAGEMENT_ID", data.optString("engagement_id"))
                putExtra("EXTRA_CALL_ID", data.optString("call_id"))
                putExtra("EXTRA_CALLER_ID", data.optString("caller_id"))
                putExtra("EXTRA_CALLER_NAME", callerName)
                putExtra("EXTRA_CALLER_ROLE", data.optString("caller_role", "driver"))
                putExtra("EXTRA_CALLER_IMAGE", callerImage)
                putExtra("EXTRA_CAR_MODEL", carModel)
                putExtra("EXTRA_CAR_COLOR", carColor)
                putExtra("EXTRA_LICENSE_PLATE", licensePlate)
                putExtra("EXTRA_IS_INCOMING", true)
            }
            
            // Start the Foreground Service to keep ringing alive across app kills
            val serviceIntent = android.content.Intent(context, com.inride.client.core.network.call.service.IncomingCallForegroundService::class.java).apply {
                action = com.inride.client.core.network.call.service.IncomingCallForegroundService.ACTION_START
                putExtras(intent.extras!!)
            }
            androidx.core.content.ContextCompat.startForegroundService(context, serviceIntent)

            context.startActivity(intent)
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Emit helpers
    // ─────────────────────────────────────────────────────────────────────────

    fun emitCallEvent(eventName: String, payload: JSONObject) {
        val currentSocket = socket
        if (currentSocket == null || !currentSocket.connected()) {
            Log.e("CallLog", "⚠️ Socket is NULL or NOT CONNECTED. Queueing $eventName. Payload: $payload")
            pendingEmits.add(Pair(eventName, payload))
        } else {
            Log.e("CallLog", "⬆️ Emitting $eventName with payload: $payload")
            currentSocket.emit(eventName, payload)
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
        emitCallEvent("call:accept", payload)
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

    fun cancelCall(engagementId: String) {
        val payload = JSONObject().apply {
            put("engagement_id", engagementId)
        }
        emitCallEvent("call:cancel", payload)
    }

    // ─────────────────────────────────────────────────────────────────────────
    // SDP / ICE with deduplication
    // ─────────────────────────────────────────────────────────────────────────

    private var lastOfferSdp: String? = null
    private var lastAnswerSdp: String? = null
    private val sentIceCandidates = mutableSetOf<String>()

    fun clearDeduplication() {
        lastOfferSdp = null
        lastAnswerSdp = null
        sentIceCandidates.clear()
    }

    /** Reset dedup state before an ICE restart so new offer/answer/candidates aren't dropped. */
    fun clearForIceRestart() {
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
            put("sdp", JSONObject().apply {
                put("type", "offer")
                put("sdp", sdpStr)
            })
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
            put("sdp", JSONObject().apply {
                put("type", "answer")
                put("sdp", sdpStr)
            })
        }
        emitCallEvent("call:answer", payload)
    }

    fun sendIceCandidate(
        engagementId: String,
        callId: String?,
        sdpMid: String,
        sdpMLineIndex: Int,
        candidate: String
    ) {
        if (sentIceCandidates.contains(candidate)) {
            Log.d("CallLog", "⏩ Skipping duplicate call:ice")
            return
        }
        sentIceCandidates.add(candidate)
        val payload = JSONObject().apply {
            put("engagement_id", engagementId)
            if (callId != null) put("call_id", callId)
            put("candidate", JSONObject().apply {
                put("sdpMid", sdpMid)
                put("sdpMLineIndex", sdpMLineIndex)
                put("candidate", candidate)
            })
        }
        emitCallEvent("call:ice", payload)
    }
}
