package com.inride.client.presentation.call.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.inride.client.presentation.components.PoppinsText
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Phone
import androidx.compose.foundation.clickable
import com.inride.client.core.network.call.service.CallForegroundService
import com.inride.client.R
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay

@AndroidEntryPoint
class ActiveCallActivity : ComponentActivity() {

    private val viewModel: CallViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = android.graphics.Color.parseColor("#1E1E1E")

        // Bind call data SYNCHRONOUSLY before setContent so _engagementId is non-null
        // when WebRTC events fire (webRtcJobSdp / webRtcJobIce). If done inside
        // LaunchedEffect(Unit), there's a race where the SDP/ICE collectors fire first
        // and drop events because _engagementId is still null.
        val engId      = intent.getStringExtra("engagementId") ?: ""
        val isOutgoing = intent.getBooleanExtra("isOutgoing", false)

        val hasPermission = androidx.core.content.ContextCompat.checkSelfPermission(this, android.Manifest.permission.RECORD_AUDIO) == android.content.pm.PackageManager.PERMISSION_GRANTED
        viewModel.hasAudioPermission = hasPermission

        if (isOutgoing) {
            val calleeId          = intent.getStringExtra("calleeId") ?: ""
            val calleeRole        = intent.getStringExtra("calleeRole") ?: "admin"
            val calleeDisplayName = intent.getStringExtra("calleeDisplayName") ?: "Unknown"
            val callerRole        = intent.getStringExtra("callerRole") ?: "driver"
            val callerNameStr     = intent.getStringExtra("callerName") ?: "Driver"
            viewModel.initOutgoingCall(
                eid               = engId,
                calleeId          = calleeId,
                calleeRole        = calleeRole,
                calleeDisplayName = calleeDisplayName,
                callerRole        = callerRole,
                callerName        = callerNameStr
            )
        } else {
            val callerNameStr = intent.getStringExtra("callerName") ?: "Unknown"
            val callId        = intent.getStringExtra("callId")
            // bindCallData also checks WebRtcManager.pendingOfferSdp and recovers the offer
            // if IncomingCallActivity's ViewModel was destroyed before processing completed.
            viewModel.bindCallData(engId, callId, callerNameStr, "")
        }

        // Start Foreground Service
        val serviceIntent = Intent(this, CallForegroundService::class.java).apply {
            action = CallForegroundService.ACTION_START
            putExtra("engagementId", engId)
            putExtra("callId", intent.getStringExtra("callId"))
            putExtra("callerName", intent.getStringExtra("callerName"))
        }
        ContextCompat.startForegroundService(this, serviceIntent)

        setContent {
            androidx.activity.compose.BackHandler {
                val intent = Intent(this@ActiveCallActivity, com.inride.client.presentation.home.HomeActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
                }
                startActivity(intent)
            }

            val callState by viewModel.callState.collectAsState()
            val callerName by viewModel.callerName.collectAsState()
            val isMuted by viewModel.isMuted.collectAsState()
            val isSpeakerOn by viewModel.isSpeakerOn.collectAsState()

            val context = androidx.compose.ui.platform.LocalContext.current
            val permissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
                androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
            ) { isGranted ->
                if (!isGranted) {
                    android.widget.Toast.makeText(context, "Microphone permission is required for the call.", android.widget.Toast.LENGTH_LONG).show()
                } else {
                    viewModel.hasAudioPermission = true
                    viewModel.processPendingOfferIfAny()
                }
            }

            LaunchedEffect(Unit) {
                if (androidx.core.content.ContextCompat.checkSelfPermission(
                        context,
                        android.Manifest.permission.RECORD_AUDIO
                    ) != android.content.pm.PackageManager.PERMISSION_GRANTED
                ) {
                    permissionLauncher.launch(android.Manifest.permission.RECORD_AUDIO)
                }
            }

            LaunchedEffect(callState) {
                if (callState == CallState.ENDED) {
                    val stopIntent = Intent(this@ActiveCallActivity, CallForegroundService::class.java).apply {
                        action = CallForegroundService.ACTION_STOP
                    }
                    startService(stopIntent)
                    
                    val fromNotifAction = intent.getBooleanExtra("fromNotificationAction", false)
                    if (fromNotifAction || isTaskRoot) {
                        val homeIntent = Intent(this@ActiveCallActivity, com.inride.client.presentation.home.HomeActivity::class.java).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                        }
                        startActivity(homeIntent)
                    }

                    finish()
                }
            }

            ActiveCallScreen(
                callerName = callerName ?: "Unknown",
                callState = callState,
                isMuted = isMuted,
                isSpeakerOn = isSpeakerOn,
                onMuteToggle = { viewModel.toggleMute() },
                onSpeakerToggle = { viewModel.toggleSpeaker() },
                onEndCall = { viewModel.endCall() }
            )
        }
    }
    
    override fun onDestroy() {
        super.onDestroy()
        val stopIntent = Intent(this, CallForegroundService::class.java).apply {
            action = CallForegroundService.ACTION_STOP
        }
        startService(stopIntent)
    }

    // onStop() intentionally NOT overridden here.
    // The call must survive the driver backgrounding the app (e.g. switching to Maps).
    // CallForegroundService keeps the call alive; endCall() is only called explicitly
    // by the user tapping the End button or by a call:ended socket event.
}

@Composable
fun ActiveCallScreen(
    callerName: String,
    callState: CallState,
    isMuted: Boolean,
    isSpeakerOn: Boolean,
    onMuteToggle: () -> Unit,
    onSpeakerToggle: () -> Unit,
    onEndCall: () -> Unit
) {
    var timerSeconds by remember { mutableStateOf(0) }

    LaunchedEffect(callState) {
        if (callState == CallState.ACTIVE) {
            while (true) {
                delay(1000)
                timerSeconds++
            }
        }
    }

    val minutes = timerSeconds / 60
    val seconds = timerSeconds % 60
    val timeString = String.format("%02d:%02d", minutes, seconds)

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color.Black
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {


            // Middle section
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Spacer(modifier = Modifier.height(100.dp))
                PulsingAvatar(callerName = callerName)
                Spacer(modifier = Modifier.height(32.dp))
                PoppinsText(
                    text = callerName,
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(8.dp))
                PoppinsText(
                    text = "Passenger calling",
                    color = Color.LightGray,
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.height(16.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Phone,
                        contentDescription = null,
                        tint = Color.Gray,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    PoppinsText(
                        text = when (callState) {
                            CallState.ACTIVE -> timeString
                            CallState.CONNECTING -> "Connecting..."
                            CallState.RINGING -> "Ringing..."
                            CallState.INCOMING -> "Incoming..."
                            else -> "Connected"
                        },
                        color = Color.Gray,
                        fontSize = 14.sp
                    )
                }
            }

            // Bottom section
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 60.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Audio
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .background(if (isSpeakerOn) Color.White else Color(0xFF333333), CircleShape)
                            .clickable { onSpeakerToggle() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = androidx.compose.ui.res.painterResource(id = R.drawable.speaker),
                            contentDescription = "Speaker",
                            tint = Color.Unspecified,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    PoppinsText(text = "Speaker", color = Color.White, fontSize = 14.sp)
                }

                // Mute
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .background(if (isMuted) Color.White else Color(0xFF333333), CircleShape)
                            .clickable { onMuteToggle() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter =if (isMuted) androidx.compose.ui.res.painterResource(id = R.drawable.unmute)else androidx.compose.ui.res.painterResource(id = R.drawable.mute  ),
                            contentDescription = "Mute",
                            tint = Color.Unspecified,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    PoppinsText(text = "Mute", color = Color.White, fontSize = 14.sp)
                }

                // End Call
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .background(Color(0xFFFF3B30), CircleShape)
                            .clickable { onEndCall() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = androidx.compose.ui.res.painterResource(id = com.inride.client.R.drawable.callrejected),
                            contentDescription = "End Call",
                            tint = Color.Unspecified,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    PoppinsText(text = "End", color = Color.White, fontSize = 14.sp)
                }
            }
        }
    }
}

@Composable
private fun PulsingAvatar(callerName: String) {
    val infiniteTransition = rememberInfiniteTransition()
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        )
    )
    val scale2 by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearOutSlowInEasing, delayMillis = 200),
            repeatMode = RepeatMode.Restart
        )
    )
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        )
    )

    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(200.dp)) {
        Box(
            modifier = Modifier
                .size(140.dp)
                .scale(scale2)
                .background(Color(0xFF558B2F).copy(alpha = alpha), CircleShape)
        )
        Box(
            modifier = Modifier
                .size(140.dp)
                .scale(scale)
                .background(Color(0xFF7CB342).copy(alpha = alpha), CircleShape)
        )
        // Outer dark ring
        Box(
            modifier = Modifier
                .size(150.dp)
                .background(Color(0xFF1E3315), CircleShape)
        )
        // Inner grey circle
        Box(
            modifier = Modifier
                .size(130.dp)
                .background(Color(0xFF555555), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            PoppinsText(
                text = "😊",
                fontSize = 60.sp
            )
        }
    }
}
