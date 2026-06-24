package com.inride.client.presentation.call.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import com.inride.client.presentation.components.PoppinsText
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Phone
import androidx.compose.foundation.clickable
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.Image
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.R
import com.inride.client.core.common.Preferences
import dagger.hilt.android.AndroidEntryPoint
import org.json.JSONObject

@AndroidEntryPoint
class IncomingCallActivity : ComponentActivity() {

    private val viewModel: CallViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = android.graphics.Color.WHITE
        window.decorView.systemUiVisibility = android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR

        // Dismiss the incoming call notification — no longer needed once UI is showing.
        (getSystemService(android.app.NotificationManager::class.java)).cancel(330)

        com.inride.client.core.network.call.ringtone.CallRingtoneManager.startIncomingRinging(this)

        var engagementId = ""
        var callId       = ""
        var callerName   = "Unknown"
        var callerRole   = ""
        var callerImage  = ""

        val messageJsonStr = intent.getStringExtra("messageJson")
        if (messageJsonStr != null) {
            try {
                val jObj = JSONObject(messageJsonStr)
                engagementId = jObj.optString("engagement_id")
                callId       = jObj.optString("call_id")
                callerName   = jObj.optString("caller_name", "Unknown")
                callerRole   = jObj.optString("caller_role", "")
                viewModel.initCall(engagementId, callId, callerName, callerRole)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        } else {
            engagementId = intent.getStringExtra("engagement_id") ?: intent.getStringExtra("EXTRA_ENGAGEMENT_ID") ?: ""
            callId       = intent.getStringExtra("call_id")        ?: intent.getStringExtra("EXTRA_CALL_ID")       ?: ""
            callerName   = intent.getStringExtra("caller_name")    ?: intent.getStringExtra("EXTRA_CALLER_NAME")   ?: "Unknown"
            callerRole   = intent.getStringExtra("caller_role")    ?: intent.getStringExtra("EXTRA_CALLER_ROLE")   ?: ""
            callerImage  = intent.getStringExtra("EXTRA_CALLER_IMAGE") ?: ""
            if (engagementId.isNotEmpty() || callId.isNotEmpty()) {
                viewModel.initCall(engagementId, callId, callerName, callerRole)
            }
        }

        // Persist call data so HomeActivity can restore the call screen if the user
        // kills and relaunches the app before accepting or rejecting.
        if (engagementId.isNotEmpty() || callId.isNotEmpty()) {
            val callJson = JSONObject().apply {
                put("engagement_id", engagementId)
                put("call_id",       callId)
                put("caller_name",   callerName)
                put("caller_role",   callerRole)
                put("caller_image",  callerImage)
                put("timestamp",     System.currentTimeMillis())
            }
            Preferences.save(this, Preferences.KEY_PENDING_INCOMING_CALL, callJson.toString())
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
                            putExtra("fromNotificationAction", intent.getBooleanExtra("fromNotificationAction", false))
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
        // Clear persisted call data — call is no longer in-flight from this screen.
        // This prevents HomeActivity from re-launching IncomingCallActivity after the call ends.
        Preferences.save(this, Preferences.KEY_PENDING_INCOMING_CALL, "")
        (getSystemService(android.app.NotificationManager::class.java))?.cancel(330)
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
    ) { onAccept() }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(80.dp))

            // ── App logo avatar ──────────────────────────────────────────────
            Box(
                modifier = Modifier
                    .size(150.dp)
                    .background(Color(0xFFEEEEEE), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                // ic_app_logo_round is the mipmap round PNG with transparent corners
                Image(
                    painter = painterResource(id = R.drawable.ic_app_logo_round),
                    contentDescription = "InRide",
                    modifier = Modifier
                        .size(108.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            }

            Spacer(Modifier.height(28.dp))

            // ── Caller name ──────────────────────────────────────────────────
            PoppinsText(
                text = callerName,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1A1A5E)
            )

            Spacer(Modifier.height(8.dp))

            // ── InRide Audio subtitle ────────────────────────────────────────
            PoppinsText(
                text = "InRide Audio",
                fontSize = 16.sp,
                color = Color(0xFF888888)
            )

            Spacer(Modifier.height(12.dp))

            // ── Status row ───────────────────────────────────────────────────
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Phone,
                    contentDescription = null,
                    tint = Color(0xFF888888),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                PoppinsText(
                    text = "Incoming Call",
                    fontSize = 16.sp,
                    color = Color(0xFF888888)
                )
            }

            Spacer(Modifier.weight(1f))

            // ── Action buttons ───────────────────────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 60.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Decline — callrejected.png is already a complete red-circle icon
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .clickable { onReject() },
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.callrejected),
                        contentDescription = "Decline",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit
                    )
                }

                // Accept — callaccpeted.png is already a complete green-circle icon
                Box(
                    modifier = Modifier
                        .size(76.dp)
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
                    Image(
                        painter = painterResource(id = R.drawable.callaccpeted),
                        contentDescription = "Accept",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit
                    )
                }
            }
        }
    }
}
