package com.inride.client.presentation.call.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import com.inride.client.presentation.components.PoppinsText
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Phone
import androidx.compose.foundation.clickable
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
import com.inride.client.R
import dagger.hilt.android.AndroidEntryPoint
import org.json.JSONObject

@AndroidEntryPoint
class IncomingCallActivity : ComponentActivity() {

    private val viewModel: CallViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = android.graphics.Color.parseColor("#1E1E1E")

        // Dismiss the incoming call notification that was used to launch this activity
        // (posted by SocketManager when flag=330 arrived; no longer needed once we're here).
        (getSystemService(android.app.NotificationManager::class.java)).cancel(330)

        com.inride.client.core.network.call.ringtone.CallRingtoneManager.startRinging(this)

        val messageJsonStr = intent.getStringExtra("messageJson")
        if (messageJsonStr != null) {
            try {
                val jObj = JSONObject(messageJsonStr)
                val engagementId = jObj.optString("engagement_id")
                val callId = jObj.optString("call_id")
                val callerName = jObj.optString("caller_name", "Unknown")
                val callerRole = jObj.optString("caller_role", "")
                viewModel.initCall(engagementId, callId, callerName, callerRole)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        } else {
            val engagementId = intent.getStringExtra("engagement_id") ?: intent.getStringExtra("EXTRA_ENGAGEMENT_ID") ?: ""
            val callId = intent.getStringExtra("call_id") ?: intent.getStringExtra("EXTRA_CALL_ID") ?: ""
            val callerName = intent.getStringExtra("caller_name") ?: intent.getStringExtra("EXTRA_CALLER_NAME") ?: "Unknown"
            val callerRole = intent.getStringExtra("caller_role") ?: intent.getStringExtra("EXTRA_CALLER_ROLE") ?: ""
            if (engagementId.isNotEmpty() || callId.isNotEmpty()) {
                viewModel.initCall(engagementId, callId, callerName, callerRole)
            }
        }

        if (intent.action == "ACTION_ACCEPT_CALL") {
            viewModel.acceptCall()
        } else if (intent.action == "ACTION_DECLINE_CALL") {
            viewModel.rejectCall()
            finish()
            return
        }

        setContent {
            val callState by viewModel.callState.collectAsState()
            val callerName by viewModel.callerName.collectAsState()

            LaunchedEffect(callState) {
                if (callState == CallState.CONNECTING || callState == CallState.ACTIVE) {
                    val activeIntent =
                        Intent(this@IncomingCallActivity, ActiveCallActivity::class.java).apply {
                            putExtra("engagementId", viewModel.engagementId.value)
                            putExtra("callId", viewModel.callId.value)
                            putExtra("callerName", viewModel.callerName.value)
                            putExtra("isOutgoing", false)
                        }
                    // Do NOT call viewModel.stopListening() here.
                    // Cancelling webRtcJobSdp/webRtcJobIce at this point would prevent the
                    // call:answer and local ICE candidates from being sent.
                    // ViewModel A (this) is kept alive; it dies naturally when the Activity
                    // is destroyed. ActiveCallActivity's ViewModel B takes over via
                    // registerListeners() + bindCallData() which also checks pendingOfferSdp.
                    startActivity(activeIntent)
                    finish()
                } else if (callState == CallState.ENDED) {
                    finish()
                }
            }

            IncomingCallScreen(
                callerName = callerName ?: "Unknown",
                onAccept = { viewModel.acceptCall() },
                onReject = { viewModel.rejectCall() }
            )
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        com.inride.client.core.network.call.ringtone.CallRingtoneManager.stopRinging()
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        setIntent(intent)
        (getSystemService(android.app.NotificationManager::class.java)).cancel(330)
        
        val engagementId = intent?.getStringExtra("engagement_id") ?: intent?.getStringExtra("EXTRA_ENGAGEMENT_ID") ?: ""
        val callId = intent?.getStringExtra("call_id") ?: intent?.getStringExtra("EXTRA_CALL_ID") ?: ""
        val callerName = intent?.getStringExtra("caller_name") ?: intent?.getStringExtra("EXTRA_CALLER_NAME") ?: "Unknown"
        val callerRole = intent?.getStringExtra("caller_role") ?: intent?.getStringExtra("EXTRA_CALLER_ROLE") ?: ""
        
        if (engagementId.isNotEmpty() || callId.isNotEmpty()) {
            viewModel.initCall(engagementId, callId, callerName, callerRole)
        }

        if (intent?.action == "ACTION_ACCEPT_CALL") {
            viewModel.acceptCall()
        } else if (intent?.action == "ACTION_DECLINE_CALL") {
            viewModel.rejectCall()
            finish()
        }
    }
}

    @Composable
    fun IncomingCallScreen(
        callerName: String,
        onAccept: () -> Unit,
        onReject: () -> Unit
    ) {
        val context = androidx.compose.ui.platform.LocalContext.current
        val permissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
            androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
        ) { isGranted ->
            // Whether granted or not, we accept the call (if denied, they just won't be heard)
            // But requesting it ensures they get the chance to allow it.
            onAccept()
        }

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
                        text = stringResource(R.string.passenger_calling),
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
                            text = stringResource(R.string.incoming_call),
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
                    // Reject Button
                    Box(
                        modifier = Modifier
                            .height(56.dp)
                            .width(140.dp)
                            .background(Color(0xFFFF3B30), androidx.compose.foundation.shape.RoundedCornerShape(28.dp))
                            .clickable { onReject() },
                        contentAlignment = Alignment.Center
                    ) {
                        PoppinsText(
                            text = "Decline",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    // Accept Button
                    Box(
                        modifier = Modifier
                            .height(56.dp)
                            .width(140.dp)
                            .background(Color(0xFF00C853), androidx.compose.foundation.shape.RoundedCornerShape(28.dp))
                            .clickable {
                                if (androidx.core.content.ContextCompat.checkSelfPermission(
                                        context,
                                        android.Manifest.permission.RECORD_AUDIO
                                    ) == android.content.pm.PackageManager.PERMISSION_GRANTED
                                ) {
                                     onAccept()
                                } else {
                                    permissionLauncher.launch(android.Manifest.permission.RECORD_AUDIO)
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        PoppinsText(
                            text = "Accept",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold
                        )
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


