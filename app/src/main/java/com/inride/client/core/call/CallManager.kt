package com.inride.client.core.call

import android.content.Context
import android.content.Intent
import android.util.Log
import com.inride.client.core.common.Preferences
import com.inride.client.core.util.MyApplication
import com.inride.client.presentation.activity.CallActivity
import io.socket.client.IO
import io.socket.client.Socket
import io.socket.engineio.client.transports.WebSocket
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import org.webrtc.*
import org.webrtc.audio.JavaAudioDeviceModule
import java.io.IOException
import java.net.URI

/**
 * Singleton managing the WebRTC call socket and PeerConnection lifecycle.
 *
 * Call socket: wss://api-dev.inride-admin.com  path=/engagement/socket.io
 * Connects as: { user_id: <userId>, role: "customer" }
 *
 * Signaling flow (customer = callee):
 *   call:incoming  → update state to Ringing, show CallActivity
 *   user accepts   → emit call:accept
 *   call:offer     → setRemoteDesc + createAnswer + emit call:answer
 *   call:ice       → addIceCandidate
 *   call:ended     → cleanup
 */
object CallManager {

    private const val TAG = "CallManager"
    private const val CALL_SOCKET_PATH = "/engagement/socket.io"
    private const val TURN_CREDS_ENDPOINT = "/engagement/v8/call/turn-credentials"
    private const val CALL_SERVER_URL = "https://api-dev.inride-admin.com"

    // ── Public state ──────────────────────────────────────────────────────────

    private val _callState = MutableStateFlow<CallState>(CallState.Idle)
    val callState: StateFlow<CallState> = _callState.asStateFlow()

    // ── Internal state ────────────────────────────────────────────────────────

    private var socket: Socket? = null
    private var peerConnectionFactory: PeerConnectionFactory? = null
    private var peerConnection: PeerConnection? = null
    private var localAudioTrack: AudioTrack? = null
    private var audioSource: AudioSource? = null
    private var currentEngagementId: String = ""
    private var iceServers: List<PeerConnection.IceServer> = buildStunServers()
    private val httpClient = OkHttpClient()

    private fun buildStunServers() = listOf(
        PeerConnection.IceServer.builder("stun:stun.l.google.com:19302").createIceServer(),
        PeerConnection.IceServer.builder("stun:stun1.l.google.com:19302").createIceServer(),
        PeerConnection.IceServer.builder("stun:stun.cloudflare.com:3478").createIceServer()
    )

    // ── Connection ────────────────────────────────────────────────────────────

    fun connect(context: Context) {
        if (socket?.connected() == true) return

        initPeerConnectionFactory(context)

        val userId = Preferences.get(context, Preferences.KEY_USER_ID)
        val opts = IO.Options.builder()
            .setPath(CALL_SOCKET_PATH)
            .setQuery("user_id=$userId&role=customer")
            .setTransports(arrayOf(WebSocket.NAME))
            .setReconnection(true)
            .setReconnectionDelay(1000L)
            .setReconnectionAttempts(5)
            .build()

        _callState.value = CallState.Connecting
        try {
            socket = IO.socket(URI.create(CALL_SERVER_URL), opts)
            registerSocketEvents(context)
            socket?.connect()
            Log.d(TAG, "Connecting call socket (user=$userId)")
        } catch (e: Exception) {
            Log.e(TAG, "Socket connect error", e)
            _callState.value = CallState.Error(e.message ?: "Connection failed")
        }
    }

    fun disconnect() {
        cleanupPeerConnection()
        socket?.disconnect()
        socket = null
        _callState.value = CallState.Idle
    }

    // ── Socket events ─────────────────────────────────────────────────────────

    private fun registerSocketEvents(context: Context) {
        val s = socket ?: return

        s.on(Socket.EVENT_CONNECT) {
            Log.d(TAG, "Call socket connected id=${s.id()}")
            fetchTurnCredentials(context)
        }

        s.on(Socket.EVENT_DISCONNECT) { args ->
            Log.w(TAG, "Call socket disconnected: ${args.getOrNull(0)}")
        }

        s.on(Socket.EVENT_CONNECT_ERROR) { args ->
            Log.e(TAG, "Call socket error: ${args.getOrNull(0)}")
            _callState.value = CallState.Error("Socket error: ${args.getOrNull(0)}")
        }

        // ── Inbound call events ──

        s.on("call:incoming") { args ->
            val data = args.getOrNull(0) as? JSONObject ?: return@on
            val engagementId = data.optString("engagement_id")
            val callerId    = data.optString("caller_id")
            val callerName  = data.optString("caller_name", "Driver")
            val callerRole  = data.optString("caller_role", "driver")
            val callerImage = data.optString("caller_image", "")
            currentEngagementId = engagementId
            Log.d(TAG, "call:incoming from $callerName (eng=$engagementId)")
            _callState.value = CallState.Ringing(engagementId, callerId, callerName, callerRole, callerImage)
            // Launch CallActivity for the foreground case (background handled via FCM flag 330)
            launchCallActivityFromSocket(context, engagementId, callerId, callerName, callerRole, callerImage)
        }

        s.on("call:ringing") { args ->
            val data = args.getOrNull(0) as? JSONObject
            currentEngagementId = data?.optString("engagement_id") ?: currentEngagementId
            Log.d(TAG, "call:ringing callId=${data?.optString("call_id")}")
        }

        // Caller side: callee accepted → create and send offer
        s.on("call:accepted") {
            Log.d(TAG, "call:accepted — creating SDP offer")
            createAndSendOffer()
        }

        // Callee side: received offer → create and send answer
        s.on("call:offer") { args ->
            val data   = args.getOrNull(0) as? JSONObject ?: return@on
            val sdpObj = data.optJSONObject("sdp") ?: return@on
            val sdp = SessionDescription(
                sdpTypeFrom(sdpObj.optString("type")),
                sdpObj.optString("sdp")
            )
            Log.d(TAG, "call:offer received — handling")
            handleOffer(sdp)
        }

        // Caller side: received answer → set remote description
        s.on("call:answer") { args ->
            val data   = args.getOrNull(0) as? JSONObject ?: return@on
            val sdpObj = data.optJSONObject("sdp") ?: return@on
            val sdp = SessionDescription(
                sdpTypeFrom(sdpObj.optString("type")),
                sdpObj.optString("sdp")
            )
            Log.d(TAG, "call:answer received — call going active")
            peerConnection?.setRemoteDescription(SimpleSdpObserver("setRemoteAnswer"), sdp)
            _callState.value = CallState.Active(currentEngagementId)
        }

        s.on("call:ice") { args ->
            val data      = args.getOrNull(0) as? JSONObject ?: return@on
            val candObj   = data.optJSONObject("candidate") ?: return@on
            val candidate = IceCandidate(
                candObj.optString("sdpMid"),
                candObj.optInt("sdpMLineIndex"),
                candObj.optString("candidate")
            )
            peerConnection?.addIceCandidate(candidate)
        }

        s.on("call:rejected") {
            Log.d(TAG, "call:rejected")
            _callState.value = CallState.Ended(0)
            cleanupPeerConnection()
        }

        s.on("call:missed") { args ->
            val data = args.getOrNull(0) as? JSONObject
            Log.d(TAG, "call:missed reason=${data?.optString("reason")}")
            _callState.value = CallState.Ended(0)
            cleanupPeerConnection()
        }

        s.on("call:ended") { args ->
            val data     = args.getOrNull(0) as? JSONObject
            val duration = data?.optInt("duration_seconds", 0) ?: 0
            Log.d(TAG, "call:ended duration=${duration}s")
            _callState.value = CallState.Ended(duration)
            cleanupPeerConnection()
        }

        s.on("call:error") { args ->
            val data    = args.getOrNull(0) as? JSONObject
            val message = data?.optString("message", "Unknown error") ?: "Unknown error"
            Log.e(TAG, "call:error: $message")
            _callState.value = CallState.Error(message)
        }
    }

    // ── Call actions ──────────────────────────────────────────────────────────

    fun acceptCall(engagementId: String) {
        currentEngagementId = engagementId
        socket?.emit("call:accept", JSONObject().put("engagement_id", engagementId))
        Log.d(TAG, "Emitted call:accept eng=$engagementId")
    }

    fun rejectCall(engagementId: String) {
        socket?.emit("call:reject", JSONObject().put("engagement_id", engagementId))
        _callState.value = CallState.Idle
        cleanupPeerConnection()
        Log.d(TAG, "Emitted call:reject eng=$engagementId")
    }

    fun endCall() {
        socket?.emit("call:end", JSONObject().put("engagement_id", currentEngagementId))
        _callState.value = CallState.Ended(0)
        cleanupPeerConnection()
        Log.d(TAG, "Emitted call:end eng=$currentEngagementId")
    }

    /** Initiate an outgoing call (customer → driver). */
    fun initiateCall(
        engagementId: String,
        calleeId: String,
        calleeRole: String,
        callerName: String
    ) {
        currentEngagementId = engagementId
        val data = JSONObject().apply {
            put("engagement_id", engagementId)
            put("callee_id",     calleeId)
            put("callee_role",   calleeRole)
            put("caller_role",   "customer")
            put("caller_name",   callerName)
        }
        socket?.emit("call:initiate", data)
        Log.d(TAG, "Emitted call:initiate → $calleeRole#$calleeId eng=$engagementId")
    }

    fun setMuted(muted: Boolean) {
        localAudioTrack?.setEnabled(!muted)
    }

    // ── WebRTC — offer (caller side) ──────────────────────────────────────────

    private fun createAndSendOffer() {
        val pc = getOrCreatePeerConnection() ?: return
        val constraints = MediaConstraints().apply {
            mandatory.add(MediaConstraints.KeyValuePair("OfferToReceiveAudio", "true"))
            mandatory.add(MediaConstraints.KeyValuePair("OfferToReceiveVideo", "false"))
        }
        pc.createOffer(object : SdpObserver {
            override fun onCreateSuccess(sdp: SessionDescription?) {
                sdp ?: return
                pc.setLocalDescription(SimpleSdpObserver("setLocalOffer"), sdp)
                socket?.emit("call:offer", JSONObject().apply {
                    put("engagement_id", currentEngagementId)
                    put("sdp", JSONObject().apply {
                        put("type", sdp.type.canonicalForm())
                        put("sdp",  sdp.description)
                    })
                })
                Log.d(TAG, "Sent SDP offer")
            }
            override fun onSetSuccess() {}
            override fun onCreateFailure(e: String?) { Log.e(TAG, "createOffer failed: $e") }
            override fun onSetFailure(e: String?)    { Log.e(TAG, "setLocal(offer) failed: $e") }
        }, constraints)
    }

    // ── WebRTC — answer (callee side) ─────────────────────────────────────────

    private fun handleOffer(remoteSdp: SessionDescription) {
        val pc = getOrCreatePeerConnection() ?: return
        pc.setRemoteDescription(object : SdpObserver {
            override fun onSetSuccess() {
                pc.createAnswer(object : SdpObserver {
                    override fun onCreateSuccess(sdp: SessionDescription?) {
                        sdp ?: return
                        pc.setLocalDescription(SimpleSdpObserver("setLocalAnswer"), sdp)
                        socket?.emit("call:answer", JSONObject().apply {
                            put("engagement_id", currentEngagementId)
                            put("sdp", JSONObject().apply {
                                put("type", sdp.type.canonicalForm())
                                put("sdp",  sdp.description)
                            })
                        })
                        _callState.value = CallState.Active(currentEngagementId)
                        Log.d(TAG, "Sent SDP answer")
                    }
                    override fun onSetSuccess() {}
                    override fun onCreateFailure(e: String?) { Log.e(TAG, "createAnswer failed: $e") }
                    override fun onSetFailure(e: String?)    { Log.e(TAG, "setLocal(answer) failed: $e") }
                }, MediaConstraints())
            }
            override fun onSetFailure(e: String?)    { Log.e(TAG, "setRemote(offer) failed: $e") }
            override fun onCreateSuccess(p0: SessionDescription?) {}
            override fun onCreateFailure(p0: String?) {}
        }, remoteSdp)
    }

    // ── PeerConnection ────────────────────────────────────────────────────────

    private fun getOrCreatePeerConnection(): PeerConnection? {
        if (peerConnection != null) return peerConnection

        val factory = peerConnectionFactory ?: return null

        val rtcConfig = PeerConnection.RTCConfiguration(iceServers).apply {
            iceTransportsType  = PeerConnection.IceTransportsType.ALL
            bundlePolicy       = PeerConnection.BundlePolicy.MAXBUNDLE
            rtcpMuxPolicy      = PeerConnection.RtcpMuxPolicy.REQUIRE
            iceCandidatePoolSize = 10
            sdpSemantics       = PeerConnection.SdpSemantics.UNIFIED_PLAN
        }

        peerConnection = factory.createPeerConnection(rtcConfig, object : PeerConnection.Observer {
            override fun onIceCandidate(candidate: IceCandidate?) {
                candidate ?: return
                socket?.emit("call:ice", JSONObject().apply {
                    put("engagement_id", currentEngagementId)
                    put("candidate", JSONObject().apply {
                        put("sdpMid",        candidate.sdpMid)
                        put("sdpMLineIndex", candidate.sdpMLineIndex)
                        put("candidate",     candidate.sdp)
                    })
                })
            }
            override fun onIceConnectionChange(state: PeerConnection.IceConnectionState?) {
                Log.d(TAG, "ICE: $state")
                when (state) {
                    PeerConnection.IceConnectionState.CONNECTED,
                    PeerConnection.IceConnectionState.COMPLETED ->
                        _callState.value = CallState.Active(currentEngagementId)
                    PeerConnection.IceConnectionState.FAILED ->
                        _callState.value = CallState.Error("ICE connection failed")
                    else -> {}
                }
            }
            override fun onAddTrack(receiver: RtpReceiver?, streams: Array<out MediaStream>?) {
                Log.d(TAG, "Remote audio track received")
            }
            override fun onTrack(transceiver: RtpTransceiver?) {}
            override fun onSignalingChange(s: PeerConnection.SignalingState?)         {}
            override fun onIceConnectionReceivingChange(r: Boolean)                   {}
            override fun onIceGatheringChange(s: PeerConnection.IceGatheringState?)   {}
            override fun onIceCandidatesRemoved(c: Array<out IceCandidate>?)          {}
            override fun onAddStream(s: MediaStream?)                                 {}
            override fun onRemoveStream(s: MediaStream?)                              {}
            override fun onDataChannel(d: DataChannel?)                               {}
            override fun onRenegotiationNeeded()                                      {}
        })

        // Attach local audio
        val audioConstraints = MediaConstraints().apply {
            mandatory.add(MediaConstraints.KeyValuePair("echoCancellation", "true"))
            mandatory.add(MediaConstraints.KeyValuePair("noiseSuppression",  "true"))
            mandatory.add(MediaConstraints.KeyValuePair("autoGainControl",   "true"))
        }
        audioSource    = factory.createAudioSource(audioConstraints)
        localAudioTrack = factory.createAudioTrack("audio0", audioSource)
        peerConnection?.addTrack(localAudioTrack, listOf("stream0"))

        return peerConnection
    }

    private fun cleanupPeerConnection() {
        localAudioTrack?.setEnabled(false)
        localAudioTrack?.dispose()
        localAudioTrack = null
        audioSource?.dispose()
        audioSource = null
        peerConnection?.close()
        peerConnection = null
        currentEngagementId = ""
    }

    // ── PeerConnectionFactory (init once per process) ─────────────────────────

    private fun initPeerConnectionFactory(context: Context) {
        if (peerConnectionFactory != null) return
        PeerConnectionFactory.initialize(
            PeerConnectionFactory.InitializationOptions.builder(context.applicationContext)
                .setEnableInternalTracer(false)
                .createInitializationOptions()
        )
        val audioDeviceModule = JavaAudioDeviceModule.builder(context.applicationContext)
            .setUseHardwareAcousticEchoCanceler(true)
            .setUseHardwareNoiseSuppressor(true)
            .createAudioDeviceModule()

        peerConnectionFactory = PeerConnectionFactory.builder()
            .setAudioDeviceModule(audioDeviceModule)
            .createPeerConnectionFactory()
    }

    // ── TURN credentials ──────────────────────────────────────────────────────

    private fun fetchTurnCredentials(context: Context) {
        val userId      = Preferences.get(context, Preferences.KEY_USER_ID)
        val accessToken = Preferences.get(context, Preferences.ACCESS_TOKEN)

        val body = JSONObject().put("customer_id", userId).toString()
            .toRequestBody("application/json".toMediaType())

        val request = Request.Builder()
            .url("$CALL_SERVER_URL$TURN_CREDS_ENDPOINT")
            .post(body)
            .apply { if (accessToken.isNotBlank()) header("operator-token", accessToken) }
            .build()

        httpClient.newCall(request).enqueue(object : okhttp3.Callback {
            override fun onResponse(call: okhttp3.Call, response: okhttp3.Response) {
                try {
                    val json = JSONObject(response.body?.string() ?: return)
                    val data = json.optJSONObject("data") ?: return
                    val servers = buildStunServers().toMutableList()

                    val iceArray = data.optJSONArray("iceServers")
                    if (iceArray != null) {
                        for (i in 0 until iceArray.length()) {
                            val entry    = iceArray.optJSONObject(i) ?: continue
                            val urls     = entry.optString("urls")
                            val username = entry.optString("username", "")
                            val cred     = entry.optString("credential", "")
                            servers.add(
                                PeerConnection.IceServer.builder(urls)
                                    .setUsername(username).setPassword(cred).createIceServer()
                            )
                            // Add TCP variant — bypasses mobile carrier UDP firewall
                            if (urls.startsWith("turn:") && !urls.contains("?transport=")) {
                                servers.add(
                                    PeerConnection.IceServer.builder("$urls?transport=tcp")
                                        .setUsername(username).setPassword(cred).createIceServer()
                                )
                            }
                        }
                    } else {
                        // Legacy single-URL format
                        val urls = data.optString("urls", "")
                        if (urls.isNotBlank()) {
                            val u = data.optString("username", "")
                            val c = data.optString("credential", "")
                            servers.add(PeerConnection.IceServer.builder(urls)
                                .setUsername(u).setPassword(c).createIceServer())
                        }
                    }
                    iceServers = servers
                    Log.d(TAG, "TURN loaded: ${servers.size} ICE servers")
                } catch (e: Exception) {
                    Log.e(TAG, "TURN parse error", e)
                }
            }
            override fun onFailure(call: okhttp3.Call, e: IOException) {
                Log.w(TAG, "TURN fetch failed (STUN-only fallback): ${e.message}")
            }
        })
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private fun sdpTypeFrom(type: String) = when (type) {
        "offer"   -> SessionDescription.Type.OFFER
        "answer"  -> SessionDescription.Type.ANSWER
        "pranswer" -> SessionDescription.Type.PRANSWER
        else      -> SessionDescription.Type.OFFER
    }

    private fun launchCallActivityFromSocket(
        context: Context,
        engagementId: String,
        callerId: String,
        callerName: String,
        callerRole: String,
        callerImage: String
    ) {
        // Only launch when app is in foreground (background case is handled by FCM push)
        if (MyApplication.appMinimized) return
        val intent = Intent(context.applicationContext, CallActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            putExtra(CallActivity.EXTRA_ENGAGEMENT_ID, engagementId)
            putExtra(CallActivity.EXTRA_CALLER_ID,     callerId)
            putExtra(CallActivity.EXTRA_CALLER_NAME,   callerName)
            putExtra(CallActivity.EXTRA_CALLER_ROLE,   callerRole)
            putExtra(CallActivity.EXTRA_CALLER_IMAGE,  callerImage)
            putExtra(CallActivity.EXTRA_IS_INCOMING,   true)
        }
        context.applicationContext.startActivity(intent)
    }

    private class SimpleSdpObserver(private val tag: String) : SdpObserver {
        override fun onCreateSuccess(p0: SessionDescription?) {}
        override fun onSetSuccess()                           { Log.d(TAG, "$tag: set success") }
        override fun onCreateFailure(e: String?)              { Log.e(TAG, "$tag: createFailure: $e") }
        override fun onSetFailure(e: String?)                 { Log.e(TAG, "$tag: setFailure: $e") }
    }
}
