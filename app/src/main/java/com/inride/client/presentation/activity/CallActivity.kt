package com.inride.client.presentation.activity

import android.Manifest
import android.content.pm.PackageManager
import android.media.AudioManager
import android.media.Ringtone
import android.media.RingtoneManager
import android.media.audiofx.AcousticEchoCanceler
import android.media.audiofx.NoiseSuppressor
import android.os.Build
import android.os.Bundle
import android.os.CountDownTimer
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.inride.client.R
import com.inride.client.core.base.BaseActivity
import com.inride.client.core.call.CallManager
import com.inride.client.core.call.CallState
import com.inride.client.presentation.activity.ui.CallScreen
import com.inride.client.presentation.activity.ui.CallUiState
import com.inride.client.presentation.theme.InRideTheme
import kotlinx.coroutines.launch

class CallActivity : BaseActivity() {

    private var uiState by mutableStateOf(CallUiState())

    private var audioManager: AudioManager? = null
    private var ringtone: Ringtone? = null
    private var ringtoneTimer: CountDownTimer? = null
    private var echoCanceler: AcousticEchoCanceler? = null
    private var noiseSuppressor: NoiseSuppressor? = null
    private val mainHandler = Handler(Looper.getMainLooper())
    private var callTimerRunnable: Runnable? = null
    private var callStartTime: Long = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // ── Parse intent extras ──
        val engagementId = intent.getStringExtra(EXTRA_ENGAGEMENT_ID).orEmpty()
        val callerId     = intent.getStringExtra(EXTRA_CALLER_ID).orEmpty()
        val callerName   = intent.getStringExtra(EXTRA_CALLER_NAME).orEmpty()
        val callerRole   = intent.getStringExtra(EXTRA_CALLER_ROLE).orEmpty()
        val callerImage  = intent.getStringExtra(EXTRA_CALLER_IMAGE)
        val isIncoming   = intent.getBooleanExtra(EXTRA_IS_INCOMING, true)

        uiState = uiState.copy(
            engagementId  = engagementId,
            callerId      = callerId,
            callerName    = callerName,
            callerRole    = callerRole,
            callerImage   = callerImage,
            isIncomingCall = isIncoming,
            isCallConnected = false,
            statusText    = if (isIncoming) "Incoming Call" else "Calling…"
        )

        setContent {
            InRideTheme {
                CallScreen(
                    state          = uiState,
                    onSpeakerClick = { toggleSpeaker() },
                    onMuteClick    = { toggleMute() },
                    onEndCallClick = { handleEndCall() },
                    onAcceptClick  = { handleAccept() },
                    onRejectClick  = { handleReject() }
                )
            }
        }

        setupAudio()
        requestMicPermissionIfNeeded()

        // Connect call socket
        CallManager.connect(this)

        // Outgoing call — initiate after socket connects (CallManager handles call:accepted)
        if (!isIncoming && callerId.isNotEmpty()) {
            val myName = com.inride.client.core.common.Preferences.get(this,
                com.inride.client.core.common.Preferences.USER_NAME).ifEmpty { "Customer" }
            CallManager.initiateCall(engagementId, callerId, callerRole, myName)
        }

        // Start ringtone for incoming calls
        if (isIncoming) startRinging()

        observeCallState()
    }

    // ── Observe CallManager state ─────────────────────────────────────────────

    private fun observeCallState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                CallManager.callState.collect { state ->
                    Log.d(TAG, "CallState → $state")
                    when (state) {
                        is CallState.Active -> {
                            stopRinging()
                            uiState = uiState.copy(
                                isCallConnected = true,
                                isIncomingCall  = false,
                                statusText      = "00:00"
                            )
                            startCallTimer()
                        }
                        is CallState.Ended -> {
                            stopRinging()
                            stopCallTimer()
                            finish()
                        }
                        is CallState.Error -> {
                            stopRinging()
                            stopCallTimer()
                            Toast.makeText(this@CallActivity, state.message, Toast.LENGTH_SHORT).show()
                            finish()
                        }
                        is CallState.Ringing -> {
                            // Update caller info if arriving from socket (foreground launch)
                            if (uiState.engagementId.isEmpty()) {
                                uiState = uiState.copy(
                                    engagementId  = state.engagementId,
                                    callerId      = state.callerId,
                                    callerName    = state.callerName,
                                    callerRole    = state.callerRole,
                                    callerImage   = state.callerImage.ifEmpty { null },
                                    isIncomingCall = true,
                                    statusText    = "Incoming Call"
                                )
                                startRinging()
                            }
                        }
                        else -> {}
                    }
                }
            }
        }
    }

    // ── User actions ──────────────────────────────────────────────────────────

    private fun handleAccept() {
        stopRinging()
        uiState = uiState.copy(statusText = "Connecting…")
        CallManager.acceptCall(uiState.engagementId)
    }

    private fun handleReject() {
        stopRinging()
        CallManager.rejectCall(uiState.engagementId)
        finish()
    }

    private fun handleEndCall() {
        stopCallTimer()
        CallManager.endCall()
        finish()
    }

    private fun toggleSpeaker() {
        val am = audioManager ?: return
        am.isSpeakerphoneOn = !am.isSpeakerphoneOn
        uiState = uiState.copy(isSpeakerOn = am.isSpeakerphoneOn)
    }

    private fun toggleMute() {
        val am = audioManager ?: return
        am.isMicrophoneMute = !am.isMicrophoneMute
        CallManager.setMuted(am.isMicrophoneMute)
        uiState = uiState.copy(isMuted = am.isMicrophoneMute)
    }

    // ── Audio ─────────────────────────────────────────────────────────────────

    private fun setupAudio() {
        audioManager = getSystemService(AUDIO_SERVICE) as AudioManager
        audioManager?.mode = AudioManager.MODE_IN_COMMUNICATION
        audioManager?.isSpeakerphoneOn = false

        // Hardware echo cancellation / noise suppression for earpiece calls
        try {
            val dummyId = audioManager.hashCode()
            if (AcousticEchoCanceler.isAvailable())
                echoCanceler = AcousticEchoCanceler.create(dummyId)?.apply { enabled = true }
            if (NoiseSuppressor.isAvailable())
                noiseSuppressor = NoiseSuppressor.create(dummyId)?.apply { enabled = true }
        } catch (_: Exception) {}
    }

    private fun startRinging() {
        val am = audioManager ?: return
        am.setStreamVolume(
            AudioManager.STREAM_RING,
            am.getStreamMaxVolume(AudioManager.STREAM_RING),
            0
        )
        val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
        ringtone = RingtoneManager.getRingtone(applicationContext, uri)?.apply {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                audioAttributes = android.media.AudioAttributes.Builder()
                    .setUsage(android.media.AudioAttributes.USAGE_NOTIFICATION_RINGTONE)
                    .setContentType(android.media.AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
                isLooping = true
            }
            play()
        }
        // Auto-dismiss after 30 seconds if not answered
        ringtoneTimer?.cancel()
        ringtoneTimer = object : CountDownTimer(30_000, 1_000) {
            override fun onTick(ms: Long) {}
            override fun onFinish() {
                CallManager.rejectCall(uiState.engagementId)
                finish()
            }
        }.start()
    }

    private fun stopRinging() {
        ringtoneTimer?.cancel()
        ringtoneTimer = null
        ringtone?.takeIf { it.isPlaying }?.stop()
        ringtone = null
        audioManager?.mode = AudioManager.MODE_IN_COMMUNICATION
    }

    // ── Call timer ────────────────────────────────────────────────────────────

    private fun startCallTimer() {
        callStartTime = System.currentTimeMillis()
        callTimerRunnable = object : Runnable {
            override fun run() {
                val elapsed = (System.currentTimeMillis() - callStartTime) / 1000
                val mins = elapsed / 60
                val secs = elapsed % 60
                uiState = uiState.copy(statusText = String.format("%02d:%02d", mins, secs))
                mainHandler.postDelayed(this, 1_000)
            }
        }
        mainHandler.post(callTimerRunnable!!)
    }

    private fun stopCallTimer() {
        callTimerRunnable?.let { mainHandler.removeCallbacks(it) }
        callTimerRunnable = null
    }

    // ── Permissions ───────────────────────────────────────────────────────────

    private fun requestMicPermissionIfNeeded() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.RECORD_AUDIO), RC_MIC)
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<String>, grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == RC_MIC && grantResults.getOrNull(0) != PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(this, getString(R.string.unable_to_place_call), Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    // ── Lifecycle ─────────────────────────────────────────────────────────────

    override fun onResume() {
        super.onResume()
        activity = this
    }

    override fun onDestroy() {
        activity = null
        stopRinging()
        stopCallTimer()
        echoCanceler?.release()
        noiseSuppressor?.release()
        // Disconnect call socket when leaving the call screen
        CallManager.disconnect()
        super.onDestroy()
    }

    companion object {
        private const val TAG = "CallActivity"
        private const val RC_MIC = 2

        // Intent extra keys — shared with GCMIntentService and CallManager
        const val EXTRA_ENGAGEMENT_ID = "engagement_id"
        const val EXTRA_CALLER_ID     = "caller_id"
        const val EXTRA_CALLER_NAME   = "caller_name"
        const val EXTRA_CALLER_ROLE   = "caller_role"
        const val EXTRA_CALLER_IMAGE  = "caller_image"
        const val EXTRA_IS_INCOMING   = "is_incoming"

        var activity: BaseActivity? = null
    }
}
