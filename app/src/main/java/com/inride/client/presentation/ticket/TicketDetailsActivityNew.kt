package com.inride.client.presentation.ticket

import android.content.BroadcastReceiver
import android.content.IntentFilter
import android.media.MediaPlayer
import android.net.ConnectivityManager
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import com.inride.client.R
import com.inride.client.presentation.theme.InRideTheme
import com.inride.client.core.receiver.MyReceiver
import dagger.hilt.android.AndroidEntryPoint
import com.inride.client.presentation.ticket.ui.TicketDetailsScreen
import com.inride.client.presentation.ticket.ui.TicketDetailsUiState
import com.inride.client.core.base.BaseComposeActivity


@AndroidEntryPoint
class TicketDetailsActivityNew : BaseComposeActivity() {

    private var uiState by mutableStateOf(TicketDetailsUiState())
    private var mReceiver: BroadcastReceiver? = null
    private var mediaPlayer: MediaPlayer? = null
    private var isPlaying = false
    private var descriptionData = ""

    companion object {
        private const val TAG = "TicketDetailsNew"
    }

    // ─────────────────────────────────────────────────────────────
    // LIFECYCLE
    // ─────────────────────────────────────────────────────────────

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        mReceiver = MyReceiver(this)
        @Suppress("DEPRECATION")
        registerReceiver(mReceiver, IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION))

        extractIntentData()

        setContent {
            InRideTheme {
                TicketDetailsScreen(
                    uiState = uiState,
                    onBackClick = { finish() },
                    onPlayClick = { handlePlayStop() }
                )
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        stopPlaying()
        try {
            if (mReceiver != null) unregisterReceiver(mReceiver)
        } catch (_: Exception) {
        }
    }

    // ─────────────────────────────────────────────────────────────
    // INTENT DATA
    // ─────────────────────────────────────────────────────────────

    private fun extractIntentData() {
        val statusData = intent.getIntExtra("status", 0)
        val subjectData = intent.getStringExtra("subject") ?: ""
        descriptionData = intent.getStringExtra("description") ?: ""
        val commentData = intent.getStringExtra("Comment") ?: ""

        // Status mapping (same as old Java code)
        val statusText: String
        val statusColor: Color
        when (statusData) {
            2, 3 -> {
                statusText = getString(R.string.status_pending)
                statusColor = Color(0xFFE00000) // theme_red_color
            }
            4, 5 -> {
                statusText = getString(R.string.status_closed)
                statusColor = Color(0xFF4CAF50) // green
            }
            else -> {
                statusText = getString(R.string.status_pending)
                statusColor = Color(0xFFE00000)
            }
        }

        // Voice ticket detection
        val isVoice = descriptionData.contains("https://")
        val displayDescription = if (isVoice) {
            getString(R.string.voice_ticket)
        } else {
            descriptionData
        }

        // Agent reply
        val agentReply = if (!commentData.isNullOrEmpty() && commentData != "null") {
            commentData
        } else {
            "No answer"
        }

        uiState = TicketDetailsUiState(
            statusText = statusText,
            statusColor = statusColor,
            subject = subjectData,
            description = displayDescription,
            agentReply = agentReply,
            isVoiceTicket = isVoice,
            isPlaying = false,
            isLoadingAudio = false,
            playButtonText = getString(R.string.play)
        )
    }

    // ─────────────────────────────────────────────────────────────
    // AUDIO PLAYBACK
    // ─────────────────────────────────────────────────────────────

    private fun handlePlayStop() {
        if (descriptionData.isEmpty() || !descriptionData.contains("https://")) {
            Toast.makeText(this, "Unable to play!", Toast.LENGTH_SHORT).show()
            return
        }

        if (!isPlaying) {
            startPlaying()
        } else {
            stopPlaying()
            isPlaying = false
            uiState = uiState.copy(
                isPlaying = false,
                isLoadingAudio = false,
                playButtonText = getString(R.string.play)
            )
        }
    }

    private fun startPlaying() {
        isPlaying = true
        uiState = uiState.copy(isLoadingAudio = true)

        try {
            mediaPlayer = MediaPlayer().apply {
                setOnCompletionListener {
                    this@TicketDetailsActivityNew.isPlaying = false
                    uiState = uiState.copy(
                        isPlaying = false,
                        playButtonText = getString(R.string.play)
                    )
                }
                setDataSource(descriptionData)
                prepareAsync()
                setOnPreparedListener {
                    uiState = uiState.copy(
                        isLoadingAudio = false,
                        isPlaying = true,
                        playButtonText = getString(R.string.stop)
                    )
                    start()
                }
                setOnErrorListener { _, _, _ ->
                    this@TicketDetailsActivityNew.isPlaying = false
                    uiState = uiState.copy(
                        isLoadingAudio = false,
                        isPlaying = false,
                        playButtonText = getString(R.string.play)
                    )
                    Toast.makeText(this@TicketDetailsActivityNew, "Unable to play!", Toast.LENGTH_SHORT).show()
                    true
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "prepare() failed", e)
            isPlaying = false
            uiState = uiState.copy(
                isLoadingAudio = false,
                isPlaying = false,
                playButtonText = getString(R.string.play)
            )
        }
    }

    private fun stopPlaying() {
        try {
            mediaPlayer?.release()
            mediaPlayer = null
        } catch (_: Exception) {
        }
    }
}
