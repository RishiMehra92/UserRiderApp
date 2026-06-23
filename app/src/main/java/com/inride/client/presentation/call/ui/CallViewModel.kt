package com.inride.client.presentation.call.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.inride.client.core.network.call.api.CallRepository
import com.inride.client.core.network.call.socket.CallSocketManager
import com.inride.client.core.network.call.webrtc.WebRtcManager
import com.inride.client.domain.call.entity.IceServerDto
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONObject
import org.webrtc.IceCandidate
import org.webrtc.PeerConnection
import org.webrtc.SessionDescription
import javax.inject.Inject

enum class CallState {
    IDLE, INCOMING, RINGING, CONNECTING, ACTIVE, ENDED
}

@HiltViewModel
class CallViewModel @Inject constructor(
    private val repository: CallRepository,
    private val socketManager: CallSocketManager,
    private val webRtcManager: WebRtcManager
) : ViewModel() {

    private val TAG = "CallLog"

    private val _callState = MutableStateFlow(CallState.IDLE)
    val callState: StateFlow<CallState> = _callState.asStateFlow()

    private val _engagementId = MutableStateFlow<String?>(null)
    val engagementId = _engagementId.asStateFlow()

    private val _callId = MutableStateFlow<String?>(null)
    val callId = _callId.asStateFlow()

    private val _callerName = MutableStateFlow<String?>("Unknown")
    val callerName = _callerName.asStateFlow()

    private val _isMuted = MutableStateFlow(false)
    val isMuted = _isMuted.asStateFlow()

    private val _isSpeakerOn = MutableStateFlow(false)
    val isSpeakerOn = _isSpeakerOn.asStateFlow()

    init {
        // Connect the dedicated call socket (api-dev.inride-admin.com/engagement/socket.io).
        // registerListeners() is called inside connect() before socket.connect(),
        // so no event is missed even if the socket connects very fast.
        socketManager.connect()
        listenToSocketEvents()
        listenToWebRtcEvents()
    }

    private var socketJob: kotlinx.coroutines.Job? = null
    private var webRtcJobSdp: kotlinx.coroutines.Job? = null
    private var webRtcJobIce: kotlinx.coroutines.Job? = null
    private var webRtcJobConnection: kotlinx.coroutines.Job? = null
    private var disconnectedWatchdog: kotlinx.coroutines.Job? = null

    // Counts ICE restart attempts for the current call — reset to 0 on CONNECTED
    private var iceRestartCount = 0

    private fun listenToSocketEvents() {
        socketJob = viewModelScope.launch {
            socketManager.callEvents.collect { payload ->
                handleSocketEvent(payload)
            }
        }
    }

    fun stopListening() {
        socketJob?.cancel()
        webRtcJobSdp?.cancel()
        webRtcJobIce?.cancel()
        webRtcJobConnection?.cancel()
        disconnectedWatchdog?.cancel()
    }

    private fun listenToWebRtcEvents() {
        webRtcJobSdp = viewModelScope.launch {
            webRtcManager.localSdp.collect { sdp ->
                sdp?.let {
                    val eid = _engagementId.value ?: run {
                        Log.e(TAG, "⚠️ localSdp fired but _engagementId is null — answer/offer dropped!")
                        return@collect
                    }
                    val cid = _callId.value
                    if (it.type == SessionDescription.Type.OFFER) {
                        Log.e(TAG, "⬆️ Sending call:offer")
                        socketManager.sendOffer(eid, cid, it.description)
                    } else if (it.type == SessionDescription.Type.ANSWER) {
                        Log.e(TAG, "⬆️ Sending call:answer (eid=$eid)")
                        socketManager.sendAnswer(eid, cid, it.description)
                        // Do NOT set ACTIVE here — wait for ICE CONNECTED via onConnectionChange
                        _callState.value = CallState.CONNECTING
                    }
                }
            }
        }

        webRtcJobIce = viewModelScope.launch {
            // iceCandidates is now SharedFlow<IceCandidate> (non-nullable).
            // Every local ICE candidate gathered by WebRTC is delivered here in order.
            webRtcManager.iceCandidates.collect { candidate ->
                val eid = _engagementId.value ?: run {
                    Log.e(TAG, "⚠️ ICE candidate ready but _engagementId is null — candidate dropped!")
                    return@collect
                }
                val cid = _callId.value
                Log.d(TAG, "⬆️ Sending call:ice candidate: ${candidate.sdpMid}:${candidate.sdpMLineIndex}")
                socketManager.sendIceCandidate(eid, cid, candidate.sdpMid, candidate.sdpMLineIndex, candidate.sdp)
            }
        }

        // Set CallState.ACTIVE only when ICE actually connects, not when answer is sent
        webRtcJobConnection = viewModelScope.launch {
            webRtcManager.connectionState.collect { state ->
                when (state) {
                    PeerConnection.PeerConnectionState.CONNECTED -> {
                        Log.e(TAG, "✅ ICE CONNECTED — setting CallState.ACTIVE")
                        iceRestartCount = 0          // successful connection resets restart budget
                        disconnectedWatchdog?.cancel()
                        _callState.value = CallState.ACTIVE
                    }

                    PeerConnection.PeerConnectionState.FAILED -> {
                        Log.e(TAG, "❌ ICE FAILED (restart #$iceRestartCount)")
                        disconnectedWatchdog?.cancel()
                        if (iceRestartCount < 3) {
                            iceRestartCount++
                            viewModelScope.launch {
                                kotlinx.coroutines.delay(2000)
                                if (_callState.value != CallState.ENDED) {
                                    Log.e(TAG, "🔄 ICE restart attempt #$iceRestartCount — sending new offer")
                                    socketManager.clearForIceRestart()
                                    webRtcManager.prepareForIceRestartAnswer()
                                    webRtcManager.createIceRestartOffer()
                                    // _localSdp emission → webRtcJobSdp → socketManager.sendOffer()
                                }
                            }
                        } else {
                            Log.e(TAG, "❌ ICE FAILED after $iceRestartCount retries — ending call")
                            endCall()
                        }
                    }

                    PeerConnection.PeerConnectionState.DISCONNECTED -> {
                        Log.e(TAG, "⚠️ ICE DISCONNECTED — waiting 10s for auto-recovery")
                        // Mobile networks briefly drop (cell handoff, tunnel, etc.).
                        // Give WebRTC 10 s to reconnect on its own before forcing a restart.
                        disconnectedWatchdog?.cancel()
                        disconnectedWatchdog = viewModelScope.launch {
                            kotlinx.coroutines.delay(10_000)
                            if (webRtcManager.connectionState.value ==
                                PeerConnection.PeerConnectionState.DISCONNECTED &&
                                _callState.value != CallState.ENDED
                            ) {
                                Log.e(TAG, "⏱️ DISCONNECTED for 10s — triggering ICE restart")
                                if (iceRestartCount < 3) {
                                    iceRestartCount++
                                    socketManager.clearForIceRestart()
                                    webRtcManager.prepareForIceRestartAnswer()
                                    webRtcManager.createIceRestartOffer()
                                } else {
                                    Log.e(TAG, "❌ ICE restart budget exhausted after DISCONNECTED — ending call")
                                    endCall()
                                }
                            }
                        }
                    }

                    else -> {
                        Log.w(TAG, "ICE State Changed: $state")
                    }
                }
            }
        }

        // Cold-start recovery: if we sent call:accept but never received call:offer,
        // the server may have routed the offer to our old socket session (before reconnect).
        // Re-send call:accept every 3 seconds while connecting with no offer, up to 3 retries.
        viewModelScope.launch {
            var retryCount = 0
            while(true) {
                kotlinx.coroutines.delay(3000)
                if (_callState.value == CallState.CONNECTING) {
                    val hasPendingOffer = webRtcManager.pendingOfferSdp != null
                    Log.e(TAG, "⏳ STILL CONNECTING... Has Pending Offer: $hasPendingOffer (retry $retryCount/3)")
                    if (!hasPendingOffer && retryCount < 3) {
                        val eid = _engagementId.value
                        val cid = _callId.value
                        if (eid != null) {
                            Log.e(TAG, "🔄 Re-sending call:accept (cold-start retry $retryCount) eid=$eid cid=$cid")
                            socketManager.acceptCall(eid, cid)
                            retryCount++
                        }
                    } else if (retryCount >= 3 && !hasPendingOffer) {
                        Log.e(TAG, "❌ No offer after $retryCount retries — ending call")
                        endCall()
                        break
                    }
                } else {
                    break  // ACTIVE, ENDED, etc. — stop monitoring
                }
            }
        }
    }

    private fun handleSocketEvent(payload: JSONObject) {
        val eventName = payload.optString("_event_name", "")
        Log.d(TAG, "CallLog event: $eventName with $payload")

        when (eventName) {
            "call:incoming" -> {
                _engagementId.value = payload.optString("engagement_id")
                _callId.value = payload.optString("call_id")
                _callerName.value = payload.optString("caller_name", "Unknown")
                _callState.value = CallState.INCOMING

                // Pre-fetch TURN credentials so call:offer handler can skip the API round-trip.
                // Cached in the Singleton WebRtcManager — survives Activity transition.
                viewModelScope.launch {
                    val result = repository.getTurnCredentials()
                    result.getOrNull()?.data?.iceServers?.let { servers ->
                        webRtcManager.cachedTurnServers = servers
                        Log.d(TAG, "✅ TURN pre-fetched: ${servers.size} servers")
                    }
                    if (result.isFailure) {
                        Log.e(TAG, "⚠️ TURN pre-fetch failed: ${result.exceptionOrNull()?.message}")
                    }
                }
            }

            "call:ringing" -> {
                _callId.value = payload.optString("call_id")
                _callState.value = CallState.RINGING
                Log.d(TAG, "CallLog :ringing callId=${_callId.value}")
            }

            "call:accepted", "call:accept" -> {
                // Callee accepted our OUTGOING call — now create and send the offer.
                _callState.value = CallState.CONNECTING
                viewModelScope.launch {
                    val servers = resolveIceServers("call:accepted")
                    webRtcManager.init()
                    webRtcManager.setIceServers(servers)
                    webRtcManager.createPeerConnection()
                    webRtcManager.createOffer()
                }
            }

            "call:offer" -> {
                // Incoming SDP offer from caller.
                val sdpObj = payload.optJSONObject("sdp")
                val sdpStr = sdpObj?.optString("sdp")
                if (sdpStr.isNullOrEmpty()) {
                    Log.e(TAG, "CallLog :offer: missing sdp field. payload=$payload")
                    return
                }

                // Store immediately in the Singleton before async processing.
                // If this coroutine is cancelled (Activity destruction), ActiveCallActivity's
                // ViewModel will find it via bindCallData() and re-process it.
                webRtcManager.storePendingOffer(sdpStr)
                processOffer(sdpStr)
            }

            "call:answer" -> {
                val sdpObj = payload.optJSONObject("sdp")
                val sdpStr = sdpObj?.optString("sdp")
                if (sdpStr.isNullOrEmpty()) {
                    Log.e(TAG, "CallLog :answer: missing sdp field. payload=$payload")
                    return
                }
                webRtcManager.setRemoteDescription(
                    SessionDescription(SessionDescription.Type.ANSWER, sdpStr)
                )
                // ACTIVE will be set by webRtcJobConnection on ICE CONNECTED
            }

            "call:ice" -> {
                val candidateObj = payload.optJSONObject("candidate")
                candidateObj?.let {
                    val candidate = IceCandidate(
                        it.optString("sdpMid"),
                        it.optInt("sdpMLineIndex"),
                        it.optString("candidate")
                    )
                    webRtcManager.addIceCandidate(candidate)
                }
            }

            "call:ended", "call:end", "call:rejected", "call:missed", "call:cancelled" -> {
                endCall()
            }

            "call:error" -> {
                Log.e(TAG, "call:error received: $payload")
                endCall()
            }
        }
    }

    /**
     * Process an incoming SDP offer: uses cached TURN credentials (from call:incoming
     * pre-fetch), creates PeerConnection, sets remote description, creates answer.
     *
     * Called from:
     *  1. handleSocketEvent("call:offer") — normal path
     *  2. bindCallData() — recovery path after Activity transition
     */
    private fun processOffer(sdpStr: String) {
        viewModelScope.launch {
            val servers = resolveIceServers("call:offer")
            webRtcManager.init()
            webRtcManager.setIceServers(servers)
            webRtcManager.createPeerConnection()
            webRtcManager.setRemoteDescription(
                SessionDescription(SessionDescription.Type.OFFER, sdpStr)
            )
            webRtcManager.clearPendingOffer()
            webRtcManager.createAnswer()  // → fires _localSdp → webRtcJobSdp sends call:answer
            Log.e(TAG, "✅ call:offer processed — awaiting createAnswer callback")
        }
    }

    /** Returns cached TURN servers or fetches fresh ones (fallback to STUN-only on failure). */
    private suspend fun resolveIceServers(context: String): List<IceServerDto> {
        webRtcManager.cachedTurnServers?.let {
            Log.d(TAG, "Using cached TURN credentials ($context): ${it.size} servers")
            return it
        }
        val result = repository.getTurnCredentials()
        if (result.isFailure) {
            Log.e(TAG, "⚠️ TURN fetch failed ($context) — STUN only: ${result.exceptionOrNull()?.message}")
        }
        return result.getOrNull()?.data?.iceServers ?: emptyList()
    }

    fun initCall(eid: String, cid: String?, name: String, role: String) {
        com.inride.client.core.util.MyApplication.isCallActive = true
        _engagementId.value = eid
        if (!cid.isNullOrEmpty()) _callId.value = cid
        _callerName.value = name
        _callState.value = CallState.INCOMING
        // Start socket immediately so it's ready for accept OR decline from the notification.
        // Without this, rejectCall() queues call:rejected while the socket is null, then
        // endCall() kills the socket before it ever connects — event is lost.
        socketManager.connect()
        eid.toIntOrNull()?.let {
            com.inride.client.core.util.MyApplication.getInstance().getSocketRequestManager()?.setupDriverEtaSocket(it)
        }
    }

    fun bindCallData(eid: String, cid: String?, name: String, role: String) {
        com.inride.client.core.util.MyApplication.isCallActive = true
        _engagementId.value = eid
        if (!cid.isNullOrEmpty()) _callId.value = cid
        _callerName.value = name
        
        eid.toIntOrNull()?.let {
            com.inride.client.core.util.MyApplication.getInstance().getSocketRequestManager()?.setupDriverEtaSocket(it)
        }

        // Ensure state is CONNECTING while WebRTC sets up (especially for incoming calls)
        if (_callState.value == CallState.IDLE) {
            _callState.value = CallState.CONNECTING
        }

        // Recovery: if call:offer was stored but the processing coroutine was cancelled
        // (Activity destruction during IncomingCallActivity → ActiveCallActivity transition),
        // re-process it now that _engagementId is set and we're in a stable ViewModel scope.
        val pendingOffer = webRtcManager.pendingOfferSdp
        if (pendingOffer != null) {
            Log.e(TAG, "📦 Recovering pending offer (eid=$eid) — processing now")
            processOffer(pendingOffer)
        }

        // Ensure dedicated call socket is up (no-op if already connected)
        socketManager.connect()
    }

    fun initOutgoingCall(
        eid: String,
        calleeId: String,
        calleeRole: String,
        calleeDisplayName: String,
        callerRole: String,
        callerName: String
    ) {
        com.inride.client.core.util.MyApplication.isCallActive = true
        _engagementId.value = eid
        _callerName.value = calleeDisplayName
        _callState.value = CallState.RINGING

        socketManager.initiateCall(
            engagementId = eid,
            calleeId = calleeId,
            calleeRole = calleeRole,
            callerRole = callerRole,
            callerName = callerName
        )
    }

    fun acceptCall() {
        val eid = _engagementId.value ?: return
        val cid = _callId.value

        com.inride.client.core.network.call.ringtone.CallRingtoneManager.stopRinging()
        socketManager.acceptCall(eid, cid)
        _callState.value = CallState.CONNECTING
    }

    fun rejectCall() {
        val eid = _engagementId.value ?: return
        com.inride.client.core.network.call.ringtone.CallRingtoneManager.stopRinging()
        socketManager.rejectCall(eid)    // call:rejected  — server records the rejection
        socketManager.endCall(eid)       // call:ended    — general call termination signal
        socketManager.cancelCall(eid)    // call:cancelled — driver screen dismiss hogi

        // Tear down everything except the socket — that's delayed below.
        socketJob?.cancel()
        webRtcJobSdp?.cancel()
        webRtcJobIce?.cancel()
        webRtcJobConnection?.cancel()
        disconnectedWatchdog?.cancel()
        webRtcManager.closeConnection()
        _callState.value = CallState.ENDED
        com.inride.client.core.util.MyApplication.isCallActive = false

        // Delay socket disconnect so call:rejected can be flushed once the socket connects.
        // We use a Handler (not viewModelScope) because the Activity may finish() before
        // the delay completes — viewModelScope is cancelled on onCleared(), but the
        // main-looper Handler survives Activity destruction.
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            socketManager.clearDeduplication()
            socketManager.disconnectSocket()
        }, 2000)
    }

    fun toggleMute() {
        _isMuted.value = !_isMuted.value
        webRtcManager.setMicrophoneMute(_isMuted.value)
    }

    fun toggleSpeaker() {
        _isSpeakerOn.value = !_isSpeakerOn.value
        webRtcManager.setSpeakerphoneOn(_isSpeakerOn.value)
    }

    fun endCall() {
        val eid = _engagementId.value
        com.inride.client.core.network.call.ringtone.CallRingtoneManager.stopRinging()
        socketJob?.cancel()
        webRtcJobSdp?.cancel()
        webRtcJobIce?.cancel()
        webRtcJobConnection?.cancel()
        disconnectedWatchdog?.cancel()
        if (eid != null && _callState.value != CallState.ENDED) {
            socketManager.endCall(eid)
        }
        socketManager.clearDeduplication()
        socketManager.disconnectSocket()   // tear down dedicated call socket
        webRtcManager.closeConnection()
        _callState.value = CallState.ENDED
        com.inride.client.core.util.MyApplication.isCallActive = false
    }

    override fun onCleared() {
        super.onCleared()
        if (_callState.value == CallState.ENDED || _callState.value == CallState.IDLE) {
            socketManager.unregisterListeners()
            webRtcManager.destroy()
        }

    }
}
