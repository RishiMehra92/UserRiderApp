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
    IDLE, INCOMING, RINGING, CONNECTING, ACTIVE, ENDED, BUSY, REJECTED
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

    private val _callDurationSeconds = MutableStateFlow(0)
    val callDurationSeconds: StateFlow<Int> = _callDurationSeconds.asStateFlow()
    private var callStartTimeMs: Long = 0L
    private var timerJob: kotlinx.coroutines.Job? = null

    private fun setCallState(newState: CallState) {
        val oldState = _callState.value
        if (oldState == newState) return
        
        _callState.value = newState
        
        if (newState == CallState.ACTIVE && oldState != CallState.ACTIVE) {
            if (callStartTimeMs == 0L) {
                callStartTimeMs = System.currentTimeMillis()
            }
            timerJob?.cancel()
            timerJob = viewModelScope.launch(kotlinx.coroutines.Dispatchers.Default) {
                while (true) {
                    val elapsedSeconds = ((System.currentTimeMillis() - callStartTimeMs) / 1000).toInt()
                    _callDurationSeconds.value = elapsedSeconds
                    kotlinx.coroutines.delay(1000)
                }
            }
        } else if (newState == CallState.ENDED || newState == CallState.IDLE) {
            timerJob?.cancel()
            timerJob = null
            callStartTimeMs = 0L
            _callDurationSeconds.value = 0
        }
        // In all other transitional states (RINGING, CONNECTING), we leave the timer running
        // in the background if it was already running, OR we don't start it.
        // It ensures the duration is preserved during re-negotiations.
    }

    private val _engagementId = MutableStateFlow<String?>(null)
    val engagementId = _engagementId.asStateFlow()

    private val _callId = MutableStateFlow<String?>(null)
    val callId = _callId.asStateFlow()

    private val _callerName = MutableStateFlow<String?>("Unknown")
    val callerName = _callerName.asStateFlow()

    private val _callerImage = MutableStateFlow<String?>("")
    val callerImage = _callerImage.asStateFlow()

    private val _callerRole = MutableStateFlow<String?>("")
    val callerRole = _callerRole.asStateFlow()

    private val _isUserBusy = MutableStateFlow(false)
    val isUserBusy: StateFlow<Boolean> = _isUserBusy.asStateFlow()

    private val _isCallRejected = MutableStateFlow(false)
    val isCallRejected: StateFlow<Boolean> = _isCallRejected.asStateFlow()

    private val _isCallCancelled = MutableStateFlow(false)
    val isCallCancelled: StateFlow<Boolean> = _isCallCancelled.asStateFlow()

    private val _isPoorConnection = MutableStateFlow(false)
    val isPoorConnection: StateFlow<Boolean> = _isPoorConnection.asStateFlow()

    private val _isMuted = MutableStateFlow(false)
    val isMuted = _isMuted.asStateFlow()

    private val _isSpeakerOn = MutableStateFlow(false)
    val isSpeakerOn = _isSpeakerOn.asStateFlow()

    // Outgoing call — vehicle / driver info shown on OutgoingCallScreen
    private val _carModel = MutableStateFlow("")
    val carModel = _carModel.asStateFlow()

    private val _carColor = MutableStateFlow("")
    val carColor = _carColor.asStateFlow()

    private val _licensePlate = MutableStateFlow("")
    val licensePlate = _licensePlate.asStateFlow()

    private val _driverProfileUrl = MutableStateFlow<String?>(null)
    val driverProfileUrl = _driverProfileUrl.asStateFlow()

    // Flag to distinguish if this ViewModel belongs to ActiveCallActivity (which should process offers)
    // vs IncomingCallActivity (which should only store them).
    var isActiveScreen = false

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
    private var acceptRetryJob: kotlinx.coroutines.Job? = null

    // Counts ICE restart attempts for the current call — reset to 0 on CONNECTED
    private var iceRestartCount = 0
    var hasReceivedOffer = false
        private set
    var hasAudioPermission = false
    var isOutgoingCall = false
        private set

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
        acceptRetryJob?.cancel()
    }

    private fun listenToWebRtcEvents() {
        webRtcJobSdp = viewModelScope.launch {
            webRtcManager.localSdp.collect { sdp ->
                val eid = _engagementId.value ?: run {
                    Log.e(TAG, "⚠️ localSdp fired but _engagementId is null — answer/offer dropped!")
                    return@collect
                }
                val cid = _callId.value
                if (sdp.type == SessionDescription.Type.OFFER) {
                    Log.e(TAG, "⬆️ Sending call:offer")
                    socketManager.sendOffer(eid, cid, sdp.description)
                } else if (sdp.type == SessionDescription.Type.ANSWER) {
                    Log.e(TAG, "⬆️ Sending call:answer (eid=$eid)")
                    socketManager.sendAnswer(eid, cid, sdp.description)
                    // Do NOT set ACTIVE here — wait for ICE CONNECTED via onConnectionChange
                    setCallState(CallState.CONNECTING)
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
                        Log.d(TAG, "✅ ICE CONNECTED successfully")
                        _isPoorConnection.value = false
                        disconnectedWatchdog?.cancel()
                        iceRestartCount = 0 // Reset budget after a successful connection
                        setCallState(CallState.ACTIVE)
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
                        _isPoorConnection.value = true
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

        // Cold-start recovery job is stored so acceptCall() can (re)start it from time-zero.
        // Do NOT launch it here — it starts only after the first call:accept is sent.
        // Launching from ViewModel init caused the retry to fire before the user even tapped
        // Accept, resulting in a stale retry arriving milliseconds after the first accept
        // and triggering call:error "No ringing call found" from the server.
    }

    private fun handleSocketEvent(payload: JSONObject) {
        val eventName = payload.optString("_event_name", "")
        Log.d(TAG, "CallLog event: $eventName with $payload")

        when (eventName) {
            "call:incoming" -> {
                val incomingEid = payload.optString("engagement_id")
                
                // If we are already in an active call for this engagement, the other party
                // probably killed their app and is trying to reconnect. Auto-accept it.
                if (com.inride.client.core.util.MyApplication.isCallActive &&
                    _engagementId.value == incomingEid &&
                    (_callState.value == CallState.ACTIVE || _callState.value == CallState.CONNECTING)
                ) {
                    Log.d(TAG, "Reconnecting: Auto-accepting call:incoming because we are already ACTIVE")
                    _callId.value = payload.optString("call_id")
                    acceptCall()
                    return
                }

                _engagementId.value = incomingEid
                _callId.value = payload.optString("call_id")
                _callerName.value = payload.optString("caller_name", "Unknown")
                _callerImage.value = payload.optString("caller_image", "")
                setCallState(CallState.INCOMING)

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
                val ringingEid = payload.optString("engagement_id")
                
                // If we are already in an active call for this engagement, auto-accept it.
                // (This happens if the original caller killed their app and called again).
                if (com.inride.client.core.util.MyApplication.isCallActive &&
                    _engagementId.value == ringingEid &&
                    (_callState.value == CallState.ACTIVE || _callState.value == CallState.CONNECTING)
                ) {
                    Log.d(TAG, "Reconnecting: Auto-accepting call:ringing because we are already ACTIVE")
                    _callId.value = payload.optString("call_id")
                    acceptCall()
                    return
                }

                _callId.value = payload.optString("call_id")
                setCallState(CallState.RINGING)
                Log.d(TAG, "CallLog :ringing callId=${_callId.value}")
                if (isOutgoingCall) {
                    com.inride.client.core.network.call.ringtone.CallRingtoneManager.startOutgoingRinging(
                        com.inride.client.core.util.MyApplication.getInstance().applicationContext
                    )
                }
            }

            "call:accepted", "call:accept" -> {
                val cid = payload.optString("call_id")
                if (cid.isNotEmpty()) {
                    _callId.value = cid
                }
                com.inride.client.core.network.call.ringtone.CallRingtoneManager.stopRinging()
                setCallState(CallState.CONNECTING)
                
                if (isOutgoingCall) {
                    // Callee accepted our OUTGOING call — now create and send the offer.
                    viewModelScope.launch {
                        val servers = resolveIceServers("call:accepted")
                        webRtcManager.init()
                        webRtcManager.setIceServers(servers)
                        webRtcManager.createPeerConnection()
                        webRtcManager.createOffer()
                    }
                } else {
                    Log.d(TAG, "call:accepted echoed back from server. We are the callee, waiting for call:offer from driver.")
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

                // storePendingOffer returns false if this exact offer was already stored by
                // another ViewModel (callEvents replay=5 delivers the same event to BOTH
                // IncomingCallActivity's ViewModel and ActiveCallActivity's ViewModel during
                // the Activity transition window). If false, the first ViewModel already
                // owns the processOffer coroutine — skip to prevent double peer connection init.
                val isNew = webRtcManager.storePendingOffer(sdpStr)
                if (!isNew) {
                    // If isNew is false, the hash matched. 
                    // This means either we already processed it (so pendingOfferSdp is null),
                    // OR the old ViewModel stored it but didn't process it (so pendingOfferSdp == sdpStr).
                    if (webRtcManager.pendingOfferSdp == sdpStr) {
                        Log.d(TAG, "📦 call:offer is duplicate, but still pending. Continuing.")
                    } else {
                        return
                    }
                }
                
                hasReceivedOffer = true
                if (_callState.value != CallState.ENDED && hasAudioPermission && isActiveScreen) {
                    processOffer(sdpStr)
                } else {
                    Log.d(TAG, "⏸️ call:offer received. Stored for later. (accepted=${_callState.value}, hasPermission=$hasAudioPermission, isActiveScreen=$isActiveScreen)")
                }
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

            "call:ended", "call:end", "call:rejected", "call:reject", "call:missed", "call:cancelled", "call:cancel", "call:busy" -> {
                // IDLE guard — drop terminal events replayed to a brand-new ViewModel.
                //
                // After endCall() → resetForNextCall(), the socket is kept alive and fresh
                // listeners are registered. The server's call:ended echo (~50ms later) arrives
                // on the still-live socket and is emitted to _callEvents (replay=5). When the
                // next ViewModel subscribes it replays the buffered call:ended. Without this
                // guard that stale event would immediately endCall() the new call.
                //
                // A new ViewModel always starts in CallState.IDLE. The FIRST valid state
                // transition is to INCOMING (via handleSocketEvent("call:incoming") or
                // initCall()). So any terminal event seen while IDLE is definitionally stale.
                if (_callState.value == CallState.IDLE) {
                    Log.w(TAG, "Dropping stale terminal event '$eventName' received in IDLE state (previous call loop-back)")
                    return
                }

                if (eventName == "call:busy") {
                    _isUserBusy.value = true
                    setCallState(CallState.BUSY)
                } else if (eventName == "call:rejected" || eventName == "call:reject") {
                    _isCallRejected.value = true
                    setCallState(CallState.REJECTED)
                } else if (eventName == "call:cancelled" || eventName == "call:cancel") {
                    _isCallCancelled.value = true
                }

                endCall()
            }

            "call:error" -> {
                Log.e(TAG, "call:error received: $payload")
                val message = payload.optString("message", "")
                if (message.contains("No ringing call found", ignoreCase = true)) {
                    Log.w(TAG, "Ignoring 'No ringing call found' error (likely caused by accept retry)")
                    return
                }
                // Give a short grace period before ending — in practice call:offer can arrive
                // within ~100ms of call:error (both triggered by the same call:accept burst).
                // If call:offer arrives in time, _callState transitions out of CONNECTING and
                // the delayed endCall is skipped.
                viewModelScope.launch {
                    kotlinx.coroutines.delay(1500)
                    if ((_callState.value == CallState.CONNECTING && !hasReceivedOffer) || _callState.value == CallState.INCOMING) {
                        Log.e(TAG, "call:error — no offer arrived in grace period, ending call")
                        endCall()
                    } else if (_callState.value == CallState.CONNECTING && hasReceivedOffer) {
                        Log.d(TAG, "call:error — ignored because offer was received and we are negotiating ICE")
                    }
                }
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
        // Synchronous main-thread gate — prevents two rapid calls to processOffer() from
        // both launching coroutines that each call createPeerConnection(). The second
        // createPeerConnection() destroys the first's PeerConnection mid-setup and causes
        // ICE failure. The lock is released by clearPendingOffer() on success or
        // unlockOfferProcessing() on error / coroutine cancellation.
        if (!webRtcManager.tryLockOfferProcessing()) {
            Log.w(TAG, "⏩ processOffer: already processing — skip duplicate (lock held)")
            return
        }
        viewModelScope.launch {
            try {
                val servers = resolveIceServers("call:offer")
                webRtcManager.init()
                webRtcManager.setIceServers(servers)
                webRtcManager.createPeerConnection()
                webRtcManager.setRemoteDescription(
                    SessionDescription(SessionDescription.Type.OFFER, sdpStr)
                )
                webRtcManager.clearPendingOffer()   // clears pendingOfferSdp + releases lock
                webRtcManager.createAnswer()
                Log.e(TAG, "✅ call:offer processed — awaiting createAnswer callback")
            } catch (e: kotlinx.coroutines.CancellationException) {
                // Activity was destroyed mid-setup (IncomingCallActivity → ActiveCallActivity).
                // Release the lock so the next ViewModel can retry via processPendingOfferIfAny().
                webRtcManager.unlockOfferProcessing()
                throw e   // must re-throw to honour structured concurrency cancellation
            } catch (e: Exception) {
                webRtcManager.unlockOfferProcessing()
                Log.e(TAG, "❌ processOffer failed: ${e.message}")
            }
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

    fun initCall(
        eid: String, 
        cid: String?, 
        name: String, 
        image: String, 
        role: String,
        carModel: String = "",
        carColor: String = "",
        licensePlate: String = ""
    ) {
        com.inride.client.core.util.MyApplication.isCallActive = true
        com.inride.client.core.util.MyApplication.ongoingEngagementId = eid
        com.inride.client.core.util.MyApplication.ongoingCallId = cid
        saveActiveCallData(eid, cid, name, image, role, carModel, carColor, licensePlate, false)
        _engagementId.value = eid
        if (!cid.isNullOrEmpty()) _callId.value = cid
        _callerName.value = name
        _callerImage.value = image
        _carModel.value = carModel
        _carColor.value = carColor
        _licensePlate.value = licensePlate
        setCallState(CallState.INCOMING)
        iceRestartCount = 0

        // Bug Fix (Bug 2): If this ViewModel was reused via onNewIntent() on a finishing
        // Activity, endCall()/rejectCall() will have already cancelled socketJob and webRtc
        // jobs. A second call arriving via FLAG_ACTIVITY_SINGLE_TOP would call initCall()
        // on the same ViewModel, but with no active listeners — the ViewModel is deaf to
        // all socket/WebRTC events. Restart any cancelled listeners here.
        if (socketJob?.isActive != true) {
            Log.w(TAG, "initCall: socketJob is cancelled — restarting socket listener for new call")
            listenToSocketEvents()
        }
        if (webRtcJobSdp?.isActive != true || webRtcJobIce?.isActive != true || webRtcJobConnection?.isActive != true) {
            Log.w(TAG, "initCall: WebRTC jobs are cancelled — restarting WebRTC listeners for new call")
            listenToWebRtcEvents()
        }

        // Start socket immediately so it's ready for accept OR decline from the notification.
        // Without this, rejectCall() queues call:rejected while the socket is null, then
        // endCall() kills the socket before it ever connects — event is lost.
        socketManager.connect()
        eid.toIntOrNull()?.let {
            com.inride.client.core.util.MyApplication.getInstance().getSocketRequestManager()?.setupDriverEtaSocket(it)
        }
    }

    fun bindCallData(eid: String, cid: String?, name: String, image: String, role: String,
                     carModel: String = "", carColor: String = "", licensePlate: String = "") {
        com.inride.client.core.util.MyApplication.isCallActive = true
        com.inride.client.core.util.MyApplication.ongoingEngagementId = eid
        com.inride.client.core.util.MyApplication.ongoingCallId = cid
        saveActiveCallData(eid, cid, name, image, role, carModel, carColor, licensePlate, false)
        isActiveScreen = true
        _engagementId.value = eid
        if (!cid.isNullOrEmpty()) _callId.value = cid
        _callerName.value = name
        _callerImage.value = image
        _callerRole.value = role
        _carModel.value = carModel
        _carColor.value = carColor
        _licensePlate.value = licensePlate
        
        eid.toIntOrNull()?.let {
            com.inride.client.core.util.MyApplication.getInstance().getSocketRequestManager()?.setupDriverEtaSocket(it)
        }

        // Ensure state is CONNECTING while WebRTC sets up (especially for incoming calls)
        if (_callState.value == CallState.IDLE) {
            setCallState(CallState.CONNECTING)
        }

        // Recovery: if call:offer was stored but the processing coroutine was cancelled
        // (Activity destruction during IncomingCallActivity → ActiveCallActivity transition),
        // re-process it now that _engagementId is set and we're in a stable ViewModel scope.
        processPendingOfferIfAny()

        // Ensure dedicated call socket is up (no-op if already connected)
        socketManager.connect()

        // Removed flawed workaround: The Callee MUST NOT create an offer.
        // The driver app (Caller) creates the offer when it receives call:accept.
        // We just wait for the call:offer event from the socket.
        // Start cold-start retry loop NOW (from the moment bindCallData is called).
        // Since IncomingCallActivity finishes immediately after acceptCall(), its
        // ViewModel is destroyed and its acceptRetryJob is cancelled.
        // We restart it here in ActiveCallActivity to ensure we retry if the first
        // call:accept is lost or if the customer app takes too long to send call:offer.
        acceptRetryJob?.cancel()
        acceptRetryJob = viewModelScope.launch {
            var retryCount = 0
            while (true) {
                kotlinx.coroutines.delay(5000)   // 5s window for server to respond
                if (_callState.value != CallState.CONNECTING) break
                Log.e(TAG, "⏳ STILL CONNECTING after ${(retryCount + 1) * 5}s — hasReceivedOffer=$hasReceivedOffer (retry $retryCount/3)")
                if (!hasReceivedOffer && retryCount < 3) {
                    Log.e(TAG, "🔄 Re-sending call:accept (retry $retryCount) eid=$eid cid=$cid")
                    socketManager.acceptCall(eid, cid)
                    retryCount++
                } else if (!hasReceivedOffer && retryCount >= 3) {
                    Log.w(TAG, "⏳ STILL waiting for offer after ${retryCount * 5}s... continuing to wait.")
                    retryCount++
                }
            }
        }
    }

    fun initOutgoingCall(
        eid: String,
        calleeId: String,
        calleeRole: String,
        calleeDisplayName: String,
        callerRole: String,
        callerName: String,
        carModel: String = "",
        carColor: String = "",
        licensePlate: String = "",
        driverProfileUrl: String? = null
    ) {
        com.inride.client.core.util.MyApplication.isCallActive = true
        com.inride.client.core.util.MyApplication.ongoingEngagementId = eid
        saveActiveCallData(eid, null, calleeDisplayName, driverProfileUrl ?: "", calleeRole, carModel, carColor, licensePlate, true, calleeId, callerRole, callerName)
        isActiveScreen = true
        isOutgoingCall = true
        _engagementId.value = eid
        _callerName.value = calleeDisplayName
        setCallState(CallState.RINGING)
        _carModel.value = carModel
        _carColor.value = carColor
        _licensePlate.value = licensePlate
        _driverProfileUrl.value = driverProfileUrl

        socketManager.initiateCall(
            engagementId = eid,
            calleeId = calleeId,
            calleeRole = calleeRole,
            callerRole = callerRole,
            callerName = callerName
        )
        
        // Pre-fetch TURN credentials now so resolveIceServers("call:accepted") returns instantly
        viewModelScope.launch {
            val result = repository.getTurnCredentials()
            result.getOrNull()?.data?.iceServers?.let { servers ->
                webRtcManager.cachedTurnServers = servers
                Log.d(TAG, "✅ TURN pre-fetched (outgoing): ${servers.size} servers")
            }
            if (result.isFailure) {
                Log.e(TAG, "⚠️ TURN pre-fetch failed (outgoing): ${result.exceptionOrNull()?.message}")
            }
        }
    }

    fun processPendingOfferIfAny() {
        val pendingOffer = webRtcManager.pendingOfferSdp
        if (pendingOffer != null && hasAudioPermission) {
            Log.e(TAG, "📦 Processing pending offer now that permission is granted and call is accepted")
            hasReceivedOffer = true
            processOffer(pendingOffer)
        }
    }

    fun acceptCall() {
        val eid = _engagementId.value ?: return
        val cid = _callId.value

        com.inride.client.core.network.call.ringtone.CallRingtoneManager.stopRinging()
        socketManager.stopForegroundService()
        socketManager.acceptCall(eid, cid)
        setCallState(CallState.CONNECTING)

        // Do NOT call processOffer here! IncomingCallActivity is about to be destroyed.
        // If we call it, webRtcManager.clearPendingOffer() runs, but then the coroutine
        // is cancelled when IncomingCallActivity finishes.
        // ActiveCallActivity will safely process it in bindCallData() or processPendingOfferIfAny().
    }

    fun rejectCall() {
        val eid = _engagementId.value ?: return
        clearActiveCallData()
        com.inride.client.core.network.call.ringtone.CallRingtoneManager.stopRinging()
        socketManager.stopForegroundService()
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
        setCallState(CallState.ENDED)
        com.inride.client.core.util.MyApplication.isCallActive = false

        // Delay socket disconnect so call:rejected can be flushed once the socket connects.
        // We use a Handler (not viewModelScope) because the Activity may finish() before
        // the delay completes — viewModelScope is cancelled on onCleared(), but the
        // main-looper Handler survives Activity destruction.
        //
        // Bug Fix (Bug 1): Guard the disconnect behind isCallActive. If the driver calls
        // again within 2 seconds, initCall() sets isCallActive=true and connects a new
        // socket. Without this guard, the delayed Handler would silently kill that new socket,
        // leaving the customer unable to accept the second call.
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            if (!com.inride.client.core.util.MyApplication.isCallActive) {
                // resetForNextCall() includes clearDeduplication() + replay cache reset +
                // listener re-registration without disconnecting. Keeps socket alive so any
                // call:incoming that arrives shortly after a reject is captured immediately.
                socketManager.resetForNextCall()
            } else {
                Log.w(TAG, "rejectCall: new call already active — skipping socket reset (initCall handles it)")
            }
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
        clearActiveCallData()
        
        // Fix: Set state to ENDED immediately to trigger UI updates.
        // If endCall() is called from within socketJob, cancelling it below will
        // throw CancellationException and abort the rest of the function!
        val prevState = _callState.value
        if (prevState == CallState.ENDED) return
        setCallState(CallState.ENDED)
        
        com.inride.client.core.util.MyApplication.isCallActive = false
        com.inride.client.core.network.call.ringtone.CallRingtoneManager.stopRinging()
        
        if (eid != null) {
            if (prevState == CallState.RINGING || prevState == CallState.CONNECTING || prevState == CallState.INCOMING) {
                socketManager.cancelCall(eid)
            }
            socketManager.endCall(eid)
        }

        socketManager.resetForNextCall()

        // Close WebRTC connection. 
        // State variables are cleared synchronously on the main thread,
        // while the blocking peerConnection.close() is handled internally via IO dispatcher.
        webRtcManager.closeConnection()

        socketJob?.cancel()
        webRtcJobSdp?.cancel()
        webRtcJobIce?.cancel()
        webRtcJobConnection?.cancel()
        disconnectedWatchdog?.cancel()
        acceptRetryJob?.cancel()
    }

    private fun clearActiveCallData() {
        com.inride.client.core.common.Preferences.save(
            com.inride.client.core.util.MyApplication.getInstance(),
            com.inride.client.core.common.Preferences.KEY_ACTIVE_CALL_DATA,
            ""
        )
    }

    private fun saveActiveCallData(
        eid: String,
        cid: String?,
        name: String,
        image: String,
        role: String,
        carModel: String,
        carColor: String,
        licensePlate: String,
        isOutgoing: Boolean,
        calleeId: String? = null,
        callerRole: String? = null,
        callerName: String? = null
    ) {
        try {
            val json = JSONObject().apply {
                put("engagementId", eid)
                put("callId", cid ?: "")
                put("callerName", name)
                put("callerImage", image)
                put("callerRole", role)
                put("carModel", carModel)
                put("carColor", carColor)
                put("licensePlate", licensePlate)
                put("isOutgoing", isOutgoing)
                put("calleeId", calleeId ?: "")
                put("callerRoleSent", callerRole ?: "")
                put("callerNameSent", callerName ?: "")
                put("timestamp", System.currentTimeMillis())
            }
            com.inride.client.core.common.Preferences.save(
                com.inride.client.core.util.MyApplication.getInstance(),
                com.inride.client.core.common.Preferences.KEY_ACTIVE_CALL_DATA,
                json.toString()
            )
        } catch (e: Exception) {
            Log.e(TAG, "Failed to save active call data", e)
        }
    }

    override fun onCleared() {
        super.onCleared()
        if (_callState.value == CallState.ENDED || _callState.value == CallState.IDLE) {
            // DO NOT call socketManager.unregisterListeners() here.
            //
            // endCall() / rejectCall() already called resetForNextCall(), which:
            //   • cleared the replay cache
            //   • stripped old listeners
            //   • re-registered fresh listeners on the still-connected socket
            //
            // Calling unregisterListeners() now would remove those freshly registered
            // listeners and leave the socket deaf between calls — exactly the problem
            // Bug 4 fixes. Socket lifecycle is owned by endCall()/rejectCall(), not by
            // ViewModel teardown.

            // Bug Fix (Bug 3): Only destroy WebRTC resources when no new call is in flight.
            if (!com.inride.client.core.util.MyApplication.isCallActive) {
                webRtcManager.destroy()
            } else {
                Log.w(TAG, "onCleared: new call active — skipping webRtcManager.destroy() to avoid race")
            }
        }
    }
}
