package com.inride.client.core.network.call.webrtc

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.Build
import android.util.Log
import com.inride.client.domain.call.entity.IceServerDto
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import org.webrtc.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WebRtcManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val TAG = "WebRtcManager"

    private var factory: PeerConnectionFactory? = null
    private var peerConnection: PeerConnection? = null
    private var rootEglBase: EglBase? = null

    private var localAudioTrack: AudioTrack? = null
    private var audioSource: AudioSource? = null

    // Audio focus — must be held for microphone capture to work on Android
    private var audioFocusRequest: AudioFocusRequest? = null

    private val _connectionState = MutableStateFlow<PeerConnection.PeerConnectionState?>(null)
    val connectionState = _connectionState.asStateFlow()

    /**
     * SharedFlow (not StateFlow) so EVERY ICE candidate is delivered.
     * StateFlow is conflated — it drops intermediate values when the collector
     * is slow. With 5–10 candidates gathered in ~200ms, all but the last would
     * be lost, leaving the remote side with an incomplete picture of our ICE paths.
     */
    private val _iceCandidates = MutableSharedFlow<IceCandidate>(
        replay = 0,
        extraBufferCapacity = 100,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    val iceCandidates: SharedFlow<IceCandidate> = _iceCandidates.asSharedFlow()

    // SharedFlow with replay=0.
    // replay=1 caused stale SDPs from a previous call to be delivered to the next
    // ViewModel the moment it subscribed — before _engagementId was set — dropping
    // the SDP silently. Recovery for the Activity-transition case is handled by
    // pendingOfferSdp + bindCallData(), so replay is not needed.

    val hasActiveConnection: Boolean get() = peerConnection != null

    private val _localSdp = MutableSharedFlow<SessionDescription>(
        replay = 0,
        extraBufferCapacity = 4,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    val localSdp = _localSdp.asSharedFlow()

    private var iceServers: List<PeerConnection.IceServer> = emptyList()

    var cachedTurnServers: List<IceServerDto>? = null

    var pendingOfferSdp: String? = null
        private set

    // Hash of the most-recently stored offer SDP.
    // Persists even after clearPendingOffer() so that a second ViewModel
    // (created during IncomingCallActivity → ActiveCallActivity transition)
    // cannot re-process the same call:offer that the first ViewModel already
    // handled. Cleared only in closeConnection() / destroy() at call end.
    private var processedOfferHash: Int = 0

    /**
     * Store the incoming offer SDP.
     * Returns true  → first time this offer is seen; caller SHOULD call processOffer().
     * Returns false → duplicate; caller should skip (another ViewModel already processed it).
     */
    fun storePendingOffer(sdpStr: String): Boolean {
        val hash = sdpStr.hashCode()
        if (processedOfferHash == hash) {
            Log.w("WebRtcManager", "⏩ Duplicate call:offer (hash=$hash) — skipping double-process")
            return false
        }
        processedOfferHash = hash
        pendingOfferSdp = sdpStr
        return true
    }

    fun clearPendingOffer() {
        pendingOfferSdp = null
        offerProcessingLocked = false   // unlock so the next call can enter processOffer()
        // processedOfferHash intentionally kept — survives to guard against late replays
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Offer processing lock
    //
    // Two coroutines can race to processOffer() for the same call:offer:
    //   1. bindCallData() calls processPendingOfferIfAny() → processOffer() launches
    //   2. callEvents replay delivers call:offer → handleSocketEvent → processOffer() again
    //
    // The hash dedup in storePendingOffer() blocks a *second ViewModel* from
    // processing the same offer, but does NOT protect against two rapid calls
    // within the SAME ViewModel (both see the hash already set to the current
    // offer and fall through to the "still pending" branch).
    //
    // tryLockOfferProcessing() is a synchronous main-thread gate:
    //   • Called *before* viewModelScope.launch {} so no suspension gap.
    //   • First caller wins; second returns false immediately.
    //   • Lock is cleared by clearPendingOffer() (success) or
    //     unlockOfferProcessing() (error / coroutine cancellation).
    // ─────────────────────────────────────────────────────────────────────────

    private var offerProcessingLocked = false

    /** Atomically claim the offer-processing slot.
     *  Returns true if the caller may proceed; false if another coroutine is already running. */
    fun tryLockOfferProcessing(): Boolean {
        if (offerProcessingLocked) return false
        offerProcessingLocked = true
        return true
    }

    /** Release the lock without clearing pendingOfferSdp (used on error / cancellation). */
    fun unlockOfferProcessing() {
        offerProcessingLocked = false
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Audio Focus
    // Without exclusive transient audio focus the OS may route the microphone
    // to another app or silence AudioRecord entirely. This is why the callee
    // can HEAR the caller but the caller hears SILENCE from the callee —
    // playback is unaffected by focus loss, but capture stops.
    // ─────────────────────────────────────────────────────────────────────────

    private fun requestAudioFocus() {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val attrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_VOICE_COMMUNICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build()
            var req: AudioFocusRequest? = null
            val listener = AudioManager.OnAudioFocusChangeListener { change ->
                Log.w(TAG, "Audio focus changed: $change")
                if (change == AudioManager.AUDIOFOCUS_LOSS ||
                    change == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT) {
                    // Re-request focus if we lose it (e.g. notification sound)
                    try {
                        req?.let {
                            am.requestAudioFocus(it)
                            Log.w(TAG, "Audio focus lost — re-requesting")
                        }
                    } catch (e: Exception) {
                        Log.e(TAG, "Failed to re-request audio focus", e)
                    }
                }
            }
            req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_EXCLUSIVE)
                .setAudioAttributes(attrs)
                .setAcceptsDelayedFocusGain(false)
                .setOnAudioFocusChangeListener(listener)
                .build()
            
            val result = am.requestAudioFocus(req!!)
            if (result == AudioManager.AUDIOFOCUS_REQUEST_GRANTED) {
                audioFocusRequest = req
                Log.d(TAG, "✅ Audio focus GRANTED (TRANSIENT_EXCLUSIVE)")
            } else {
                Log.e(TAG, "❌ Audio focus NOT granted — mic may capture silence! result=$result")
            }
        } else {
            @Suppress("DEPRECATION")
            val result = am.requestAudioFocus(
                { change -> Log.w(TAG, "Audio focus changed (legacy): $change") },
                AudioManager.STREAM_VOICE_CALL,
                AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_EXCLUSIVE
            )
            Log.d(TAG, "Audio focus result (legacy API): $result")
        }
    }

    private fun abandonAudioFocus() {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            audioFocusRequest?.let {
                am.abandonAudioFocusRequest(it)
                audioFocusRequest = null
            }
        } else {
            @Suppress("DEPRECATION")
            am.abandonAudioFocus(null)
        }
        Log.d(TAG, "Audio focus abandoned")
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Init
    // ─────────────────────────────────────────────────────────────────────────

    fun init() {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        am.mode = AudioManager.MODE_IN_COMMUNICATION
        am.isMicrophoneMute = false
        am.isSpeakerphoneOn = false   // earpiece by default; user toggles

        // Request audio focus BEFORE initialising AudioRecord.
        // On many Android devices, AudioRecord with VOICE_COMMUNICATION source
        // captures silence if the app does not hold audio focus.
        requestAudioFocus()

        // Initialize PeerConnectionFactory ONLY ONCE per app lifecycle.
        // Repeatedly destroying and recreating the factory causes native C++ thread
        // corruption, leading to ICE gathering failures or silent audio tracks.
        if (factory == null) {
            PeerConnectionFactory.initialize(
                PeerConnectionFactory.InitializationOptions.builder(context)
                    .setEnableInternalTracer(true)
                    .createInitializationOptions()
            )
            rootEglBase = EglBase.create()

        val audioDeviceModule = org.webrtc.audio.JavaAudioDeviceModule.builder(context)
            .setUseHardwareAcousticEchoCanceler(false)  // software AEC3 is more reliable
            .setUseHardwareNoiseSuppressor(false)
            // Callbacks surface silent AudioRecord failures in logcat
            .setAudioRecordErrorCallback(object :
                org.webrtc.audio.JavaAudioDeviceModule.AudioRecordErrorCallback {
                override fun onWebRtcAudioRecordInitError(msg: String?) {
                    Log.e(TAG, "❌ AudioRecord INIT ERROR: $msg")
                }
                override fun onWebRtcAudioRecordStartError(
                    code: org.webrtc.audio.JavaAudioDeviceModule.AudioRecordStartErrorCode?,
                    msg: String?
                ) {
                    Log.e(TAG, "❌ AudioRecord START ERROR [$code]: $msg")
                }
                override fun onWebRtcAudioRecordError(msg: String?) {
                    Log.e(TAG, "❌ AudioRecord RUNTIME ERROR: $msg")
                }
            })
            .setAudioRecordStateCallback(object :
                org.webrtc.audio.JavaAudioDeviceModule.AudioRecordStateCallback {
                override fun onWebRtcAudioRecordStart() {
                    Log.d(TAG, "✅ AudioRecord STARTED — microphone is capturing audio")
                }
                override fun onWebRtcAudioRecordStop() {
                    Log.d(TAG, "⚠️ AudioRecord STOPPED")
                }
            })
            .setAudioTrackErrorCallback(object :
                org.webrtc.audio.JavaAudioDeviceModule.AudioTrackErrorCallback {
                override fun onWebRtcAudioTrackInitError(msg: String?) {
                    Log.e(TAG, "❌ AudioTrack INIT ERROR: $msg")
                }
                override fun onWebRtcAudioTrackStartError(
                    code: org.webrtc.audio.JavaAudioDeviceModule.AudioTrackStartErrorCode?,
                    msg: String?
                ) {
                    Log.e(TAG, "❌ AudioTrack START ERROR [$code]: $msg")
                }
                override fun onWebRtcAudioTrackError(msg: String?) {
                    Log.e(TAG, "❌ AudioTrack RUNTIME ERROR: $msg")
                }
            })
            .createAudioDeviceModule()

            factory = PeerConnectionFactory.builder()
                .setOptions(PeerConnectionFactory.Options())
                .setAudioDeviceModule(audioDeviceModule)
                .createPeerConnectionFactory()

            audioDeviceModule.release()   // factory takes ownership
        }

        if (localAudioTrack == null) {
            createLocalAudioTrack()
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // ICE servers
    // ─────────────────────────────────────────────────────────────────────────

    fun setIceServers(servers: List<IceServerDto>) {
        val list = mutableListOf<PeerConnection.IceServer>()
        list.add(PeerConnection.IceServer.builder("stun:stun.l.google.com:19302").createIceServer())
        list.add(PeerConnection.IceServer.builder("stun:stun1.l.google.com:19302").createIceServer())
        list.addAll(servers.flatMap { dto ->
            val b = PeerConnection.IceServer.builder(dto.urls)
            dto.username?.let { b.setUsername(it) }
            dto.credential?.let { b.setPassword(it) }
            listOf(b.createIceServer())
        })
        iceServers = list
        Log.d(TAG, "ICE servers: ${list.size} total (${servers.size} from API + 2 STUN)")
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Local audio track
    // ─────────────────────────────────────────────────────────────────────────

    private fun createLocalAudioTrack() {
        factory?.let { f ->
            val constraints = MediaConstraints().apply {
                mandatory.add(MediaConstraints.KeyValuePair("googEchoCancellation",  "true"))
                mandatory.add(MediaConstraints.KeyValuePair("googAutoGainControl",   "true"))
                mandatory.add(MediaConstraints.KeyValuePair("googHighpassFilter",    "true"))
                mandatory.add(MediaConstraints.KeyValuePair("googNoiseSuppression",  "true"))
                mandatory.add(MediaConstraints.KeyValuePair("googEchoCancellation2", "true"))
                mandatory.add(MediaConstraints.KeyValuePair("googAutoGainControl2",  "true"))
                mandatory.add(MediaConstraints.KeyValuePair("googNoiseSuppression2", "true"))
            }
            audioSource     = f.createAudioSource(constraints)
            localAudioTrack = f.createAudioTrack("ARDAMSa0", audioSource)
            localAudioTrack?.setEnabled(true)
            Log.d(TAG, "✅ Local audio track created and ENABLED")
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // PeerConnection
    // ─────────────────────────────────────────────────────────────────────────

    fun createPeerConnection() {
        val oldPc = peerConnection
        if (oldPc != null) {
            peerConnection = null
            isRemoteDescriptionSet = false
            _connectionState.value = null
            // pendingIceCandidates intentionally NOT cleared — they survive PC recreation
            kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
                try {
                    oldPc.close()
                } catch (e: Exception) {
                    Log.e(TAG, "Error closing old peer connection during recreate", e)
                }
            }
        }

        val rtcConfig = PeerConnection.RTCConfiguration(iceServers).apply {
            sdpSemantics         = PeerConnection.SdpSemantics.UNIFIED_PLAN
            iceTransportsType    = PeerConnection.IceTransportsType.ALL
            continualGatheringPolicy = PeerConnection.ContinualGatheringPolicy.GATHER_CONTINUALLY
        }

        peerConnection = factory?.createPeerConnection(rtcConfig, peerConnectionObserver)

        // Add local track BEFORE createOffer/createAnswer so SDP has a=sendrecv.
        // If localAudioTrack is null here, our audio won't appear in the SDP at all.
        if (localAudioTrack != null) {
            localAudioTrack!!.setEnabled(true)   // defensive: ensure track is enabled
            peerConnection?.addTrack(localAudioTrack!!, listOf("ARDAMS"))
            Log.d(TAG, "✅ Local audio track added to PeerConnection (enabled=${localAudioTrack!!.enabled()})")
        } else {
            Log.e(TAG, "❌ localAudioTrack is NULL — init() was not called or track was destroyed!")
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Offer / Answer
    // ─────────────────────────────────────────────────────────────────────────

    fun createOffer() {
        val constraints = MediaConstraints().apply {
            mandatory.add(MediaConstraints.KeyValuePair("OfferToReceiveAudio", "true"))
        }

        peerConnection?.createOffer(object : SimpleSdpObserver() {
            override fun onCreateSuccess(sdp: SessionDescription?) {
                sdp ?: return
                Log.d(TAG, "Offer created — setting local description")
                // Emit _localSdp ONLY after setLocalDescription succeeds.
                // ICE gathering starts inside setLocalDescription; emitting before
                // that means the ViewModel sends the offer/answer before candidates
                // begin arriving, causing ordering issues on the remote side.
                peerConnection?.setLocalDescription(object : SimpleSdpObserver() {
                    override fun onSetSuccess() {
                        Log.d(TAG, "✅ Local description (offer) committed — ICE gathering started")
                        _localSdp.tryEmit(sdp)
                    }
                    override fun onSetFailure(p0: String?) {
                        Log.e(TAG, "❌ setLocalDescription (offer) FAILED: $p0")
                    }
                }, sdp)
            }
        }, constraints)
    }

    fun createAnswer() {
        val constraints = MediaConstraints().apply {
            mandatory.add(MediaConstraints.KeyValuePair("OfferToReceiveAudio", "true"))
        }
        peerConnection?.createAnswer(object : SimpleSdpObserver() {
            override fun onCreateSuccess(sdp: SessionDescription?) {
                sdp ?: return
                Log.d(TAG, "Answer created — setting local description")
                peerConnection?.setLocalDescription(object : SimpleSdpObserver() {
                    override fun onSetSuccess() {
                        Log.d(TAG, "✅ Local description (answer) committed — ICE gathering started")
                        _localSdp.tryEmit(sdp)
                    }
                    override fun onSetFailure(p0: String?) {
                        Log.e(TAG, "❌ setLocalDescription (answer) FAILED: $p0")
                    }
                }, sdp)
            }
        }, constraints)
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Remote description & ICE
    // ─────────────────────────────────────────────────────────────────────────

    private val pendingIceCandidates = mutableListOf<IceCandidate>()
    private var isRemoteDescriptionSet = false

    fun setRemoteDescription(sdp: SessionDescription) {
        peerConnection?.setRemoteDescription(object : SimpleSdpObserver() {
            override fun onSetSuccess() {
                Log.d(TAG, "✅ Remote description set — draining ${pendingIceCandidates.size} queued ICE candidates")
                isRemoteDescriptionSet = true
                drainPendingIceCandidates()
            }
            override fun onSetFailure(p0: String?) {
                Log.e(TAG, "❌ setRemoteDescription FAILED: $p0")
            }
        }, sdp)
    }

    fun addIceCandidate(candidate: IceCandidate) {
        if (isRemoteDescriptionSet) {
            peerConnection?.addIceCandidate(candidate)
        } else {
            pendingIceCandidates.add(candidate)
            Log.d(TAG, "ICE candidate queued. Queue size: ${pendingIceCandidates.size}")
        }
    }

    private fun drainPendingIceCandidates() {
        pendingIceCandidates.forEach { peerConnection?.addIceCandidate(it) }
        pendingIceCandidates.clear()
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Controls
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Full ICE restart: marks PeerConnection for restart THEN creates a new offer
     * with IceRestart=true so the new ICE credentials are exchanged with the remote.
     *
     * Callers (CallViewModel) must send the resulting _localSdp via call:offer after
     * this completes. Works for both the original offerer AND the answerer (Unified Plan).
     */
    fun createIceRestartOffer() {
        peerConnection?.restartIce()   // mark new ICE credentials on the existing PC
        val constraints = MediaConstraints().apply {
            mandatory.add(MediaConstraints.KeyValuePair("OfferToReceiveAudio", "true"))
            mandatory.add(MediaConstraints.KeyValuePair("IceRestart", "true"))
        }
        peerConnection?.createOffer(object : SimpleSdpObserver() {
            override fun onCreateSuccess(sdp: SessionDescription?) {
                sdp ?: return
                Log.d(TAG, "ICE-restart offer created — setting local description")
                peerConnection?.setLocalDescription(object : SimpleSdpObserver() {
                    override fun onSetSuccess() {
                        Log.d(TAG, "✅ ICE-restart local description committed — emitting new offer")
                        _localSdp.tryEmit(sdp)
                    }
                    override fun onSetFailure(p0: String?) {
                        Log.e(TAG, "❌ ICE-restart setLocalDescription FAILED: $p0")
                    }
                }, sdp)
            }
            override fun onCreateFailure(p0: String?) {
                Log.e(TAG, "❌ ICE-restart createOffer FAILED: $p0")
            }
        }, constraints)
    }

    /** Prepare for a fresh remote description after ICE restart answer arrives. */
    fun prepareForIceRestartAnswer() {
        // pendingIceCandidates collected BEFORE the new answer are stale — clear them.
        pendingIceCandidates.clear()
        // Keep isRemoteDescriptionSet=true so that new candidates after the new answer
        // are applied immediately. setRemoteDescription() will update it correctly.
        isRemoteDescriptionSet = false
    }

    fun setMicrophoneMute(mute: Boolean) {
        localAudioTrack?.setEnabled(!mute)
        Log.d(TAG, "Microphone ${if (mute) "MUTED" else "UNMUTED"} — track enabled=${localAudioTrack?.enabled()}")
    }

    fun setSpeakerphoneOn(isOn: Boolean) {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        am.isSpeakerphoneOn = isOn
        Log.d(TAG, "Speakerphone ${if (isOn) "ON" else "OFF"}")
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Teardown
    // ─────────────────────────────────────────────────────────────────────────

    fun closeConnection(onClosed: () -> Unit = {}) {
        val pcToClose = peerConnection
        peerConnection = null
        isRemoteDescriptionSet = false
        pendingIceCandidates.clear()
        _connectionState.value = null
        _localSdp.resetReplayCache()
        pendingOfferSdp = null
        processedOfferHash = 0   // reset so the next call can process its offer
        offerProcessingLocked = false

        // Always null out audio tracks immediately on close (not only in destroy()).
        // This guarantees that the next call's init() always creates fresh audio
        // infrastructure, preventing the "stale track reuse → native crash on 2nd call" bug.
        // Tracks are disposed AFTER the peer connection is fully closed (native safety).
        val trackToDispose = localAudioTrack
        val sourceToDispose = audioSource
        localAudioTrack = null
        audioSource = null

        if (pcToClose != null) {
            kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
                try {
                    pcToClose.close()
                } catch (e: Exception) {
                    Log.e(TAG, "Error closing peer connection in background", e)
                } finally {
                    try {
                        trackToDispose?.dispose()
                        sourceToDispose?.dispose()
                    } catch (e: Exception) {
                        Log.e(TAG, "Error disposing audio tracks after PC close", e)
                    }
                    onClosed()
                }
            }
        } else {
            try {
                trackToDispose?.dispose()
                sourceToDispose?.dispose()
            } catch (e: Exception) {
                Log.e(TAG, "Error disposing audio tracks (no PC to close)", e)
            }
            onClosed()
        }
    }

    fun destroy() {
        cachedTurnServers = null
        abandonAudioFocus()

        // closeConnection() now handles nulling + disposing the audio tracks (after PC close).
        // No separate track disposal needed here.
        closeConnection()

        val am = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        am.mode = AudioManager.MODE_NORMAL
        am.isSpeakerphoneOn = false
    }

    // ─────────────────────────────────────────────────────────────────────────
    // PeerConnection.Observer
    // ─────────────────────────────────────────────────────────────────────────

    private val peerConnectionObserver = object : PeerConnection.Observer {
        override fun onSignalingChange(p0: PeerConnection.SignalingState?) {
            Log.d(TAG, "Signaling state: $p0")
        }
        override fun onIceConnectionChange(s: PeerConnection.IceConnectionState?) {
            Log.d(TAG, "ICE connection state: $s")
        }
        override fun onIceConnectionReceivingChange(p0: Boolean) {}
        override fun onIceGatheringChange(s: PeerConnection.IceGatheringState?) {
            Log.d(TAG, "ICE gathering state: $s")
        }

        override fun onIceCandidate(candidate: IceCandidate?) {
            candidate?.let {
                Log.d(TAG, "Local ICE candidate: ${it.sdpMid}/${it.sdpMLineIndex} ${it.sdp.take(70)}")
                val emitted = _iceCandidates.tryEmit(it)
                if (!emitted) Log.e(TAG, "❌ ICE candidate buffer full — candidate dropped!")
            }
        }

        override fun onIceCandidatesRemoved(p0: Array<out IceCandidate>?) {}
        override fun onAddStream(p0: MediaStream?) {}
        override fun onRemoveStream(p0: MediaStream?) {}
        override fun onDataChannel(p0: DataChannel?) {}
        override fun onRenegotiationNeeded() {}

        override fun onAddTrack(receiver: RtpReceiver?, streams: Array<out MediaStream>?) {
            val track = receiver?.track()
            Log.d(TAG, "✅ Remote track added: kind=${track?.kind()} enabled=${track?.enabled()}")
        }

        override fun onConnectionChange(newState: PeerConnection.PeerConnectionState?) {
            Log.e(TAG, "PeerConnection state → $newState")
            _connectionState.value = newState
            when (newState) {
                PeerConnection.PeerConnectionState.CONNECTED ->
                    Log.e(TAG, "✅ CONNECTED — audio should flow both ways")
                PeerConnection.PeerConnectionState.FAILED -> {
                    Log.e(TAG, "❌ FAILED — signalling ViewModel for ICE restart")
                    // ICE restart is handled by CallViewModel (needs full offer/answer cycle)
                }
                PeerConnection.PeerConnectionState.DISCONNECTED ->
                    Log.e(TAG, "⚠️ DISCONNECTED")
                else -> {}
            }
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // SdpObserver helper
    // ─────────────────────────────────────────────────────────────────────────

    open class SimpleSdpObserver : SdpObserver {
        override fun onCreateSuccess(p0: SessionDescription?) {}
        override fun onSetSuccess() {}
        override fun onCreateFailure(p0: String?) { Log.e("WebRtcManager", "SdpObserver onCreateFailure: $p0") }
        override fun onSetFailure(p0: String?)    { Log.e("WebRtcManager", "SdpObserver onSetFailure: $p0") }
    }
}
