package com.inride.client.presentation.activity

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.Ringtone
import android.media.RingtoneManager
import android.media.audiofx.AcousticEchoCanceler
import android.media.audiofx.BassBoost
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
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.inride.client.R
import com.inride.client.core.base.BaseActivity
import com.inride.client.core.common.Preferences
import com.inride.client.core.network.retrofit.ApiClient
import com.inride.client.core.network.retrofit.ApiInterface
import com.inride.client.core.util.MyApplication
import com.inride.client.domain.models.LoginOtp.LastEngagementInfo
import com.inride.client.presentation.activity.ui.CallScreen
import com.inride.client.presentation.activity.ui.CallUiState
import com.inride.client.presentation.incomingcall.ChatNotificationRequest
import com.inride.client.presentation.incomingcall.NotificationMessageRequest
import com.inride.client.presentation.theme.InRideTheme
import com.sip.app.EventManager
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.IOException

class CallActivity : BaseActivity() {

    private var uiState by mutableStateOf(CallUiState())

    private var mAudioMgr: AudioManager? = null
    private var lastEngagementInfo: LastEngagementInfo? = null
    private var callerName: String = ""
    private var callerID: String = ""
    private var callStatus: String = ""

    private var mEchoCanceler: AcousticEchoCanceler? = null
    private var mNoiseSuppressor: NoiseSuppressor? = null
    private var audioSessionId = 0
    private var ringtone: Ringtone? = null
    private var countDownTimer: CountDownTimer? = null
    private var mediaPlayer: MediaPlayer? = null
    private val mainHandler = Handler(Looper.getMainLooper())
    private var timerRunnable: Runnable? = null
    private var timerStartTime: Long = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Read intent extras
        callerName = intent.getStringExtra("callerName").orEmpty()
        callerID = intent.getStringExtra("callerID").orEmpty()
        val callerImage = intent.getStringExtra("callerImage")

        val isIncoming = callerID.isEmpty()
        callStatus = if (callerName.equals("Incoming", ignoreCase = true)) "Incoming" else ""

        uiState = uiState.copy(
            callerName = callerName,
            callerImage = callerImage,
            isCallConnected = !isIncoming,
            isIncomingCall = isIncoming,
            statusText = if (isIncoming) "Connecting..." else ""
        )

        // Set Compose content
        setContent {
            InRideTheme {
                CallScreen(
                    state = uiState,
                    onSpeakerClick = { toggleSpeaker() },
                    onMuteClick = { toggleMute() },
                    onEndCallClick = { endCall() },
                    onAcceptClick = { acceptCall() },
                    onRejectClick = { rejectCall() }
                )
            }
        }

        // Register broadcast receiver
        LocalBroadcastManager.getInstance(this).registerReceiver(
            mMessageReceiver, IntentFilter(EventManager.BROADCAST_EVENT)
        )

        // Audio setup
        setupAudio()

        // Permission check
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.RECORD_AUDIO), 2)
        }

        // Handle incoming vs outgoing
        if (callStatus.equals("Incoming", ignoreCase = true)) {
            initiateRingtone()
            playRingtone()
            uiState = uiState.copy(statusText = "Incoming Call")
        }

        if (callerID.isNotEmpty()) {
            uiState = uiState.copy(isCallConnected = true)
            initiateCall()
        } else {
            uiState = uiState.copy(isCallConnected = false)
            acknowledgeReadyToReceiveCall()
            uiState = uiState.copy(statusText = "Connecting...")
        }
    }

    override fun onResume() {
        super.onResume()
        activity = this
    }

    // ── Audio Setup ──

    private fun setupAudio() {
        mAudioMgr = getSystemService(AUDIO_SERVICE) as AudioManager?
        mAudioMgr?.mode = AudioManager.MODE_IN_COMMUNICATION
        mAudioMgr?.isSpeakerphoneOn = false

        try {
            val silentPlayer = MediaPlayer().apply {
                @Suppress("DEPRECATION")
                setAudioStreamType(AudioManager.STREAM_VOICE_CALL)
                setVolume(0f, 0f)
                prepare()
            }
            audioSessionId = silentPlayer.audioSessionId
            BassBoost(0, audioSessionId).enabled = true
        } catch (e: Exception) {
            Log.e("AudioEffect", "Error initializing audio effects", e)
        }

        if (AcousticEchoCanceler.isAvailable()) {
            mEchoCanceler = AcousticEchoCanceler.create(audioSessionId)?.apply { enabled = true }
        }
        if (NoiseSuppressor.isAvailable()) {
            mNoiseSuppressor = NoiseSuppressor.create(audioSessionId)?.apply { enabled = true }
        }
    }

    // ── Call Actions ──

    private fun acceptCall() {
        try {
            MyApplication.eventManager?.accept()
            stopRingtone()
            uiState = uiState.copy(isCallConnected = true)
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, getString(R.string.unable_to_place_call), Toast.LENGTH_SHORT).show()
        }
    }

    private fun rejectCall() {
        MyApplication.eventManager?.reject()
        finish()
    }

    private fun toggleSpeaker() {
        val audioMgr = mAudioMgr ?: return
        if (audioMgr.isSpeakerphoneOn) {
            audioMgr.isSpeakerphoneOn = false
            audioMgr.mode = AudioManager.MODE_NORMAL
        } else {
            audioMgr.mode = AudioManager.MODE_IN_COMMUNICATION
            audioMgr.isSpeakerphoneOn = true
        }
        uiState = uiState.copy(isSpeakerOn = audioMgr.isSpeakerphoneOn)
    }

    private fun toggleMute() {
        val audioMgr = mAudioMgr ?: return
        audioMgr.isMicrophoneMute = !audioMgr.isMicrophoneMute
        uiState = uiState.copy(isMuted = audioMgr.isMicrophoneMute)
    }

    fun endCall() {
        try {
            MyApplication.eventManager?.hangup()
        } catch (e: Exception) {
            Toast.makeText(this, getString(R.string.something_went_wrong), Toast.LENGTH_SHORT).show()
            e.printStackTrace()
        }
    }

    // ── Broadcast Receiver ──

    private val mMessageReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent) {
            runOnUiThread {
                val event = intent.getIntExtra(EventManager.BROADCAST_VALUE, -1)
                when (event) {
                    EventManager.REG_FAILED -> {
                        uiState = uiState.copy(statusText = "Failed")
                        Toast.makeText(this@CallActivity, getString(R.string.unable_to_connect_server), Toast.LENGTH_SHORT).show()
                        finish()
                    }
                    EventManager.REGISTERED -> {
                        informServerToSendPushToCallee()
                        uiState = uiState.copy(statusText = "Registered")
                    }
                    EventManager.INCOMINGCALL -> {
                        initiateRingtone()
                        playRingtone()
                        uiState = uiState.copy(statusText = "Incoming Call")
                    }
                    EventManager.RINGING -> {
                        uiState = uiState.copy(statusText = "Ringing")
                    }
                    EventManager.CALL_PICKEDUP -> {
                        stopRingtone()
                        startTimer()
                        uiState = uiState.copy(statusText = "Connected", isCallConnected = true)
                    }
                    EventManager.REMOTE_HANGUP -> {
                        stopRingtone()
                        uiState = uiState.copy(statusText = "Disconnected")
                        finish()
                    }
                }
            }
        }
    }

    // ── SIP Call Initiation ──

    private fun initiateCall() {
        if (!MyApplication.getInstance().isOnline()) return

        val apiInterface = ApiClient.client.create(ApiInterface::class.java)
        val accessToken = Preferences.get(context, Preferences.ACCESS_TOKEN)
        val sipServer = Preferences.get(context, Preferences.KEY_SIP_SERVER)
        val otherUserDomain = "sip:$callerID@$sipServer"

        val chatNotificationRequest = ChatNotificationRequest().apply {
            access_token = accessToken
            notification_flag = 1323
            user_id = callerID.toInt()
            sender_name = Preferences.get(this@CallActivity, Preferences.USER_NAME)
            sender_image = Preferences.get(this@CallActivity, Preferences.USER_IMAGE)
            notification_title = "Calling"
            user_type = 0
        }

        val notificationMessageRequest = NotificationMessageRequest().apply {
            myid = callerID
            mypassword = callerID
            domain = sipServer
            otheruseruri = otherUserDomain
            otherusername = Preferences.get(this@CallActivity, Preferences.USER_NAME)
        }

        chatNotificationRequest.notification_message = Gson().toJson(notificationMessageRequest)

        apiInterface.sendChatNotification(chatNotificationRequest)
            ?.enqueue(object : Callback<JsonObject?> {
                override fun onResponse(call: Call<JsonObject?>, response: Response<JsonObject?>) {
                    mainHandler.postDelayed({
                        MyApplication.eventManager?.call(otherUserDomain)
                        playOutgoingSound()
                        initiateRingtone()
                    }, 1000)
                }

                override fun onFailure(call: Call<JsonObject?>, t: Throwable) {
                    t.printStackTrace()
                    if (!isDialodShow()) {
                        somethingWentWrongDialog()
                    }
                }
            })
    }

    private fun informServerToSendPushToCallee() {}
    private fun acknowledgeReadyToReceiveCall() {}

    // ── Ringtone ──

    private fun playRingtone() {
        mAudioMgr?.let {
            it.setStreamVolume(AudioManager.STREAM_MUSIC, it.getStreamMaxVolume(AudioManager.STREAM_MUSIC), 0)
            it.mode = AudioManager.MODE_NORMAL
            it.isSpeakerphoneOn = true
        }

        val ringtoneUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
        ringtone = RingtoneManager.getRingtone(applicationContext, ringtoneUri)?.apply {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                audioAttributes = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_NOTIFICATION_RINGTONE)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
                isLooping = true
            }
            play()
        }
    }

    private fun stopRingtone() {
        cancelRingtoneTimer()
        ringtone?.takeIf { it.isPlaying }?.stop()
    }

    private fun initiateRingtone() {
        countDownTimer?.cancel()
        countDownTimer = object : CountDownTimer(30000, 1000) {
            override fun onTick(millisUntilFinished: Long) {}
            override fun onFinish() {
                endCall()
                stopRingtone()
                stopTimer()
                stopOutgoingSound()
            }
        }.start()
    }

    private fun cancelRingtoneTimer() {
        countDownTimer?.cancel()
        countDownTimer = null
    }

    // ── Call Timer ──

    private fun startTimer() {
        timerStartTime = System.currentTimeMillis()
        timerRunnable = object : Runnable {
            override fun run() {
                val elapsed = System.currentTimeMillis() - timerStartTime
                var seconds = (elapsed / 1000).toInt()
                val minutes = seconds / 60
                seconds %= 60
                uiState = uiState.copy(statusText = String.format("%02d:%02d", minutes, seconds))
                mainHandler.postDelayed(this, 1000)
            }
        }
        mainHandler.postDelayed(timerRunnable!!, 1000)
    }

    private fun stopTimer() {
        timerRunnable?.let { mainHandler.removeCallbacks(it) }
    }

    // ── Outgoing Sound ──

    private fun playOutgoingSound() {
        mediaPlayer = MediaPlayer.create(this, R.raw.outgoing_call)?.apply {
            val audioManager = getSystemService(AUDIO_SERVICE) as? AudioManager
            audioManager?.mode = AudioManager.MODE_IN_COMMUNICATION
            audioManager?.isSpeakerphoneOn = false
            isLooping = true
            start()
        }
    }

    private fun stopOutgoingSound() {
        mediaPlayer?.takeIf { it.isPlaying }?.apply {
            stop()
            release()
        }
        mediaPlayer = null
    }

    // ── Lifecycle ──

    override fun onDestroy() {
        LocalBroadcastManager.getInstance(this).unregisterReceiver(mMessageReceiver)
        activity = null
        mEchoCanceler?.release()
        mNoiseSuppressor?.release()
        stopOutgoingSound()
        stopRingtone()
        stopTimer()
        super.onDestroy()
    }

    companion object {
        var activity: BaseActivity? = null
    }
}
