package com.inride.client.presentation.call.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.inride.client.presentation.components.PoppinsText
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Phone
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.filled.Close
import com.inride.client.core.network.call.service.CallForegroundService
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay

@AndroidEntryPoint
class ActiveCallActivity : ComponentActivity() {

    private val viewModel: CallViewModel by viewModels()

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        // Intentionally empty. The back press should not work on the active call screen.
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = android.graphics.Color.WHITE
        window.decorView.systemUiVisibility = android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR

        // Bind call data SYNCHRONOUSLY before setContent so _engagementId is non-null
        // when WebRTC events fire (webRtcJobSdp / webRtcJobIce). If done inside
        // LaunchedEffect(Unit), there's a race where the SDP/ICE collectors fire first
        // and drop events because _engagementId is still null.
        val engId      = intent.getStringExtra("engagementId") ?: ""
        val isOutgoing = intent.getBooleanExtra("isOutgoing", false)

        val hasPermission = androidx.core.content.ContextCompat.checkSelfPermission(this, android.Manifest.permission.RECORD_AUDIO) == android.content.pm.PackageManager.PERMISSION_GRANTED
        viewModel.hasAudioPermission = hasPermission

        val launchOutgoingCall = {
            if (isOutgoing) {
                val calleeId          = intent.getStringExtra("calleeId") ?: ""
                val calleeRole        = intent.getStringExtra("calleeRole") ?: "admin"
                val calleeDisplayName = intent.getStringExtra("calleeDisplayName") ?: "Unknown"
                val callerRole        = intent.getStringExtra("callerRole") ?: "driver"
                val callerNameStr     = intent.getStringExtra("callerName") ?: "Driver"
                val carModel          = intent.getStringExtra("carModel") ?: ""
                val carColor          = intent.getStringExtra("carColor") ?: ""
                val licensePlate      = intent.getStringExtra("licensePlate") ?: ""
                val driverProfileUrl  = intent.getStringExtra("driverProfileUrl")
                viewModel.initOutgoingCall(
                    eid               = engId,
                    calleeId          = calleeId,
                    calleeRole        = calleeRole,
                    calleeDisplayName = calleeDisplayName,
                    callerRole        = callerRole,
                    callerName        = callerNameStr,
                    carModel          = carModel,
                    carColor          = carColor,
                    licensePlate      = licensePlate,
                    driverProfileUrl  = driverProfileUrl
                )
            }
        }

        if (hasPermission) {
            launchOutgoingCall()
        }

        if (!isOutgoing) {
            val callerNameStr = intent.getStringExtra("callerName") ?: "Unknown"
            val callerImageStr = intent.getStringExtra("callerImage") ?: ""
            val callId        = intent.getStringExtra("callId")
            var carModel      = (intent.getStringExtra("carModel")      ?: "").takeIf { it != "null" } ?: ""
            var carColor      = (intent.getStringExtra("carColor")      ?: "").takeIf { it != "null" } ?: ""
            var licensePlate  = (intent.getStringExtra("licensePlate")  ?: "").takeIf { it != "null" } ?: ""

            android.util.Log.d("VehicleCallLog", "[ActiveCallActivity] RAW intent extras → carModel='$carModel' carColor='$carColor' licensePlate='$licensePlate'")
            android.util.Log.d("VehicleCallLog", "[ActiveCallActivity] MyApplication cache → model='${com.inride.client.core.util.MyApplication.currentRideCarModel}' color='${com.inride.client.core.util.MyApplication.currentRideCarColor}' plate='${com.inride.client.core.util.MyApplication.currentRideLicensePlate}'")

            // Fallback to ArrivingDriverViewModel cache if intent extras are empty
            if (carModel.isBlank()) {
                val c = com.inride.client.core.util.MyApplication.currentRideCarModel
                if (c.isNotBlank()) { carModel = c; android.util.Log.d("VehicleCallLog", "[ActiveCallActivity] carModel from cache: '$carModel'") }
            }
            if (carColor.isBlank()) {
                val c = com.inride.client.core.util.MyApplication.currentRideCarColor
                if (c.isNotBlank()) { carColor = c; android.util.Log.d("VehicleCallLog", "[ActiveCallActivity] carColor from cache: '$carColor'") }
            }
            if (licensePlate.isBlank()) {
                val c = com.inride.client.core.util.MyApplication.currentRideLicensePlate
                if (c.isNotBlank()) { licensePlate = c; android.util.Log.d("VehicleCallLog", "[ActiveCallActivity] licensePlate from cache: '$licensePlate'") }
            }

            android.util.Log.d("VehicleCallLog", "[ActiveCallActivity] FINAL → carModel='$carModel' carColor='$carColor' licensePlate='$licensePlate'")

            // bindCallData also checks WebRtcManager.pendingOfferSdp and recovers the offer
            // if IncomingCallActivity's ViewModel was destroyed before processing completed.
            viewModel.bindCallData(engId, callId, callerNameStr, callerImageStr, "", carModel, carColor, licensePlate)
        }

        setContent {
            androidx.activity.compose.BackHandler {
                // Intentionally empty — back press is disabled during an active call.
                // User must use the End Call button to leave this screen.
            }

            val callState       by viewModel.callState.collectAsState()
            val callerName      by viewModel.callerName.collectAsState()
            val callDurationSeconds by viewModel.callDurationSeconds.collectAsState()
            val isMuted         by viewModel.isMuted.collectAsState()
            val isSpeakerOn     by viewModel.isSpeakerOn.collectAsState()
            val carModel        by viewModel.carModel.collectAsState()
            val carColor        by viewModel.carColor.collectAsState()
            val licensePlate    by viewModel.licensePlate.collectAsState()
            val driverProfileUrl by viewModel.driverProfileUrl.collectAsState()
            val callerImage     by viewModel.callerImage.collectAsState()
            val isUserBusy      by viewModel.isUserBusy.collectAsState()
            val isCallRejected  by viewModel.isCallRejected.collectAsState()
            val isCallCancelled by viewModel.isCallCancelled.collectAsState()
            val isPoorConnection by viewModel.isPoorConnection.collectAsState()

            var tts: android.speech.tts.TextToSpeech? by remember { mutableStateOf(null) }
            val context = androidx.compose.ui.platform.LocalContext.current
            LaunchedEffect(Unit) {
                tts = android.speech.tts.TextToSpeech(context) { status ->
                    if (status == android.speech.tts.TextToSpeech.SUCCESS) {
                        tts?.language = java.util.Locale.US
                    }
                }
            }
            DisposableEffect(Unit) {
                onDispose {
                    tts?.stop()
                    tts?.shutdown()
                }
            }

            LaunchedEffect(isPoorConnection) {
                if (isPoorConnection) {
                    tts?.speak("Poor internet connection", android.speech.tts.TextToSpeech.QUEUE_FLUSH, null, "poor_conn")
                }
            }
            var hasPermission by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(androidx.core.content.ContextCompat.checkSelfPermission(this@ActiveCallActivity, android.Manifest.permission.RECORD_AUDIO) == android.content.pm.PackageManager.PERMISSION_GRANTED) }
            var showSettingsDialog by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
            var showEndCallDialog by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
            var showCallRejectedDialog by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
            var showCallCancelledDialog by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }

            val finishAndGoHome = {
                val stopIntent = Intent(this@ActiveCallActivity, CallForegroundService::class.java).apply {
                    action = CallForegroundService.ACTION_STOP
                }
                startService(stopIntent)

                val homeIntent = Intent(this@ActiveCallActivity, com.inride.client.presentation.home.HomeActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
                    putExtra("RestoreActiveRide", true)
                }
                startActivity(homeIntent)

                finish()
                overridePendingTransition(0, 0)
            }


            val permissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
                androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
            ) { isGranted ->
                if (!isGranted) {
                    val shouldShowRationale = androidx.core.app.ActivityCompat.shouldShowRequestPermissionRationale(this@ActiveCallActivity, android.Manifest.permission.RECORD_AUDIO)
                    if (!shouldShowRationale) {
                        showSettingsDialog = true
                    } else {
                        android.widget.Toast.makeText(context, "Microphone permission is required for the call.", android.widget.Toast.LENGTH_LONG).show()
                        viewModel.endCall()
                    }
                } else {
                    hasPermission = true
                    viewModel.hasAudioPermission = true
                    startCallForegroundService()
                    launchOutgoingCall()
                    viewModel.processPendingOfferIfAny()
                }
            }

            LaunchedEffect(Unit) {
                if (!hasPermission) {
                    permissionLauncher.launch(android.Manifest.permission.RECORD_AUDIO)
                } else {
                    startCallForegroundService()
                }
            }

            if (showSettingsDialog) {
                AlertDialog(
                    onDismissRequest = {
                        viewModel.endCall()
                    },
                    title = { Text("Permission Required") },
                    text = { Text("Microphone access is required to make calls. Please enable it in Settings.") },
                    confirmButton = {
                        TextButton(onClick = {
                            val intent = Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                            intent.data = android.net.Uri.parse("package:" + packageName)
                            startActivity(intent)
                            finish()
                        }) { Text("Go to Settings") }
                    },
                    dismissButton = {
                        TextButton(onClick = {
                            viewModel.endCall()
                        }) { Text("Cancel") }
                    }
                )
            }

            LaunchedEffect(callState, isUserBusy, isCallRejected, isCallCancelled) {
                if (callState == CallState.ENDED && !isUserBusy && !isCallRejected && !isCallCancelled && !showEndCallDialog && !showCallRejectedDialog && !showCallCancelledDialog) {
                    showEndCallDialog = true
                } else if (callState == CallState.ENDED && isCallRejected && !showCallRejectedDialog) {
                    showCallRejectedDialog = true
                } else if (callState == CallState.ENDED && isCallCancelled && !showCallCancelledDialog) {
                    showCallCancelledDialog = true
                }
            }
            
            if (isUserBusy) {
                androidx.compose.ui.window.Dialog(onDismissRequest = { 
                    finishAndGoHome() 
                }) {
                    androidx.compose.foundation.layout.Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White, RoundedCornerShape(16.dp))
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .background(Color(0xFFE55353), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    painter = androidx.compose.ui.res.painterResource(id = R.drawable.callrejected),
                                    contentDescription = "Busy",
                                    tint = Color.Unspecified,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                            Spacer(Modifier.height(16.dp))
                            com.inride.client.presentation.components.PoppinsText(
                                text = "User is busy",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF1A1A5E)
                            )
                            Spacer(Modifier.height(8.dp))
                            com.inride.client.presentation.components.PoppinsText(
                                text = "The person you're calling is currently\non another call",
                                fontSize = 14.sp,
                                color = Color.Gray,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }
                
                LaunchedEffect(Unit) {
                    kotlinx.coroutines.delay(3000)
                    finishAndGoHome()
                }
            }
            
            if (showCallCancelledDialog) {
                val dialogContext = androidx.compose.ui.platform.LocalContext.current
                val endCallPlayer = androidx.compose.runtime.remember { 
                    try {
                        android.media.MediaPlayer.create(dialogContext, R.raw.end_call) 
                    } catch (e: Exception) { null }
                }

                androidx.compose.runtime.DisposableEffect(Unit) {
                    try {
                        endCallPlayer?.start()
                    } catch (e: Exception) {}
                    onDispose {
                        try {
                            if (endCallPlayer?.isPlaying == true) {
                                endCallPlayer.stop()
                            }
                            endCallPlayer?.release()
                        } catch (e: Exception) {}
                    }
                }

                androidx.compose.ui.window.Dialog(onDismissRequest = { 
                    showCallCancelledDialog = false
                    finishAndGoHome() 
                }) {
                    androidx.compose.foundation.layout.Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White, RoundedCornerShape(16.dp))
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .background(Color(0xFFE55353), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = androidx.compose.material.icons.Icons.Default.Close,
                                    contentDescription = "Call Cancelled",
                                    tint = Color.Unspecified,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                            Spacer(Modifier.height(16.dp))
                            com.inride.client.presentation.components.PoppinsText(
                                text = "Call Cancelled",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF1A1A5E)
                            )
                            Spacer(Modifier.height(8.dp))
                            com.inride.client.presentation.components.PoppinsText(
                                text = "The caller cancelled the call.",
                                fontSize = 14.sp,
                                color = Color.Gray,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }
                
                LaunchedEffect(Unit) {
                    kotlinx.coroutines.delay(3000)
                    showCallCancelledDialog = false
                    finishAndGoHome()
                }
            }

            if (showCallRejectedDialog) {
                val dialogContext = androidx.compose.ui.platform.LocalContext.current
                val endCallPlayer = androidx.compose.runtime.remember { 
                    try {
                        android.media.MediaPlayer.create(dialogContext, R.raw.end_call) 
                    } catch (e: Exception) { null }
                }

                androidx.compose.runtime.DisposableEffect(Unit) {
                    try {
                        endCallPlayer?.start()
                    } catch (e: Exception) {}
                    onDispose {
                        try {
                            if (endCallPlayer?.isPlaying == true) {
                                endCallPlayer.stop()
                            }
                            endCallPlayer?.release()
                        } catch (e: Exception) {}
                    }
                }

                androidx.compose.ui.window.Dialog(onDismissRequest = { 
                    showCallRejectedDialog = false
                    finishAndGoHome() 
                }) {
                    androidx.compose.foundation.layout.Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White, RoundedCornerShape(16.dp))
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .background(Color(0xFFE55353), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    painter = androidx.compose.ui.res.painterResource(id = R.drawable.callrejected),
                                    contentDescription = "Call Rejected",
                                    tint = Color.Unspecified,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                            Spacer(Modifier.height(16.dp))
                            com.inride.client.presentation.components.PoppinsText(
                                text = "Call Rejected",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF1A1A5E)
                            )
                            Spacer(Modifier.height(8.dp))
                            com.inride.client.presentation.components.PoppinsText(
                                text = "The other person declined your call.",
                                fontSize = 14.sp,
                                color = Color.Gray,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }
                
                LaunchedEffect(Unit) {
                    kotlinx.coroutines.delay(3000)
                    showCallRejectedDialog = false
                    finishAndGoHome()
                }
            }

            if (showEndCallDialog) {
                val dialogContext = androidx.compose.ui.platform.LocalContext.current
                val endCallPlayer = androidx.compose.runtime.remember { 
                    try {
                        android.media.MediaPlayer.create(dialogContext, R.raw.end_call) 
                    } catch (e: Exception) { null }
                }

                androidx.compose.runtime.DisposableEffect(Unit) {
                    try {
                        endCallPlayer?.start()
                    } catch (e: Exception) {}
                    onDispose {
                        try {
                            if (endCallPlayer?.isPlaying == true) {
                                endCallPlayer.stop()
                            }
                            endCallPlayer?.release()
                        } catch (e: Exception) {}
                    }
                }

                androidx.compose.ui.window.Dialog(onDismissRequest = { 
                    showEndCallDialog = false
                    finishAndGoHome() 
                }) {
                    androidx.compose.foundation.layout.Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White, RoundedCornerShape(16.dp))
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .background(Color(0xFFE55353), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    painter = androidx.compose.ui.res.painterResource(id = R.drawable.callrejected),
                                    contentDescription = "End Call",
                                    tint = Color.Unspecified,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                            Spacer(Modifier.height(16.dp))
                            com.inride.client.presentation.components.PoppinsText(
                                text = "Call Ended",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF1A1A5E)
                            )
                            Spacer(Modifier.height(8.dp))
                            com.inride.client.presentation.components.PoppinsText(
                                text = "The call has been ended.",
                                fontSize = 14.sp,
                                color = Color.Gray,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }
                
                LaunchedEffect(Unit) {
                    kotlinx.coroutines.delay(3000)
                    showEndCallDialog = false
                    finishAndGoHome()
                }
            }

            if (!hasPermission) {
                androidx.compose.material3.Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = androidx.compose.ui.graphics.Color.White
                ) {}
            } else if (isOutgoing) {
                OutgoingCallScreen(
                    driverName       = callerName ?: "Driver",
                    driverProfileUrl = driverProfileUrl,
                    carModel         = carModel,
                    carColor         = carColor,
                    licensePlate     = licensePlate,
                    callState        = callState,
                    callDurationSeconds = callDurationSeconds,
                    isMuted          = isMuted,
                    isSpeakerOn      = isSpeakerOn,
                    isPoorConnection = isPoorConnection,
                    onMuteToggle     = { viewModel.toggleMute() },
                    onSpeakerToggle  = { viewModel.toggleSpeaker() },
                    onCancelCall     = { viewModel.endCall() }
                )
            } else {
                ActiveCallScreen(
                    callerName    = callerName ?: "Unknown",
                    callerImage   = callerImage ?: "",
                    carModel      = carModel,
                    carColor      = carColor,
                    licensePlate  = licensePlate,
                    callState     = callState,
                    callDurationSeconds = callDurationSeconds,
                    isMuted       = isMuted,
                    isSpeakerOn   = isSpeakerOn,
                    isPoorConnection = isPoorConnection,
                    onMuteToggle  = { viewModel.toggleMute() },
                    onSpeakerToggle = { viewModel.toggleSpeaker() },
                    onEndCall     = { viewModel.endCall() }
                )
            }
        }
    }
    
    private fun startCallForegroundService() {
        val engId = intent.getStringExtra("engagementId") ?: ""
        val serviceIntent = Intent(this, CallForegroundService::class.java).apply {
            action = CallForegroundService.ACTION_START
            putExtra("engagementId", engId)
            putExtra("callId", intent.getStringExtra("callId"))
            putExtra("callerName", intent.getStringExtra("callerName"))
        }
        androidx.core.content.ContextCompat.startForegroundService(this, serviceIntent)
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
    callerImage: String,
    carModel: String,
    carColor: String,
    licensePlate: String,
    callState: CallState,
    callDurationSeconds: Int,
    isMuted: Boolean,
    isSpeakerOn: Boolean,
    isPoorConnection: Boolean,
    onMuteToggle: () -> Unit,
    onSpeakerToggle: () -> Unit,
    onEndCall: () -> Unit
) {
    val timeString = String.format("%02d:%02d", callDurationSeconds / 60, callDurationSeconds % 60)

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

            // ── App logo / Caller avatar ───────────────────────────────────────
            Box(
                modifier = Modifier
                    .size(150.dp)
                    .background(Color(0xFFEEEEEE), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (callerImage.isNotEmpty()) {
                    coil.compose.AsyncImage(
                        model = coil.request.ImageRequest.Builder(androidx.compose.ui.platform.LocalContext.current)
                            .data(callerImage)
                            .crossfade(true)
                            .error(R.drawable.ic_app_logo_round)
                            .placeholder(R.drawable.ic_app_logo_round)
                            .build(),
                        contentDescription = "Caller Avatar",
                        modifier = Modifier
                            .size(108.dp)
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    androidx.compose.foundation.Image(
                        painter = androidx.compose.ui.res.painterResource(id = R.drawable.ic_app_logo_round),
                        contentDescription = "InRide",
                        modifier = Modifier
                            .size(108.dp)
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            // ── Caller name ──────────────────────────────────────────────────
            PoppinsText(
                text = callerName,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1A1A5E)
            )

            Spacer(Modifier.height(6.dp))

            // ── Subtitle ─────────────────────────────────────────────────────
            PoppinsText(
                text = "InRide Audio",
                fontSize = 15.sp,
                color = Color(0xFF888888)
            )

            Spacer(Modifier.height(10.dp))

            // ── Status / timer row ────────────────────────────────────────────
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Phone,
                    contentDescription = null,
                    tint = Color(0xFF888888),
                    modifier = Modifier.size(15.dp)
                )
                Spacer(Modifier.width(6.dp))
                PoppinsText(
                    text = when (callState) {
                        CallState.ACTIVE     -> timeString
                        CallState.CONNECTING -> "Connecting..."
                        else                 -> "Connected"
                    },
                    fontSize = 15.sp,
                    color = Color(0xFF888888)
                )
            }
            if (isPoorConnection && callState == CallState.CONNECTING) {
                Spacer(Modifier.height(8.dp))
                PoppinsText(
                    text = "Poor internet connection",
                    fontSize = 14.sp,
                    color = Color(0xFFE55353)
                )
            }

            Spacer(Modifier.height(30.dp))

            // ── Vehicle Information Box ───────────────────────────────────────
            if (carModel.isNotEmpty() || licensePlate.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.6f)
                        .background(Color(0xFFF5F5F9), RoundedCornerShape(12.dp))
                        .padding(vertical = 12.dp, horizontal = 16.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (carModel.isNotEmpty()) {
                            val label = if (carColor.isNotEmpty()) "$carModel · $carColor" else carModel
                            PoppinsText(
                                text = label,
                                fontSize = 14.sp,
                                color = Color(0xFF4A4A68)
                            )
                        }
                        if (carModel.isNotEmpty() && licensePlate.isNotEmpty()) {
                            androidx.compose.material3.Divider(
                                color = Color(0xFFE0E0E8),
                                thickness = 1.dp,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }
                        if (licensePlate.isNotEmpty()) {
                            PoppinsText(
                                text = licensePlate,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF1A1A5E)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.weight(1f))

            // ── Bottom controls ──────────────────────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 56.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Speaker / Audio
                OutgoingCallButton(
                    iconId  = R.drawable.speaker,
                    label   = "Audio",
                    active  = isSpeakerOn,
                    isRed   = false,
                    onClick = onSpeakerToggle
                )

                // Mute
                OutgoingCallButton(
                    iconId  = if (isMuted) R.drawable.unmute else R.drawable.mute,
                    label   = "Mute",
                    active  = isMuted,
                    isRed   = false,
                    onClick = onMuteToggle
                )

                // End call
                OutgoingCallButton(
                    iconId  = R.drawable.callrejected,
                    label   = "End",
                    active  = false,
                    isRed   = true,
                    onClick = onEndCall
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Outgoing call screen — shown when the customer initiates the call
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun OutgoingCallScreen(
    driverName: String,
    driverProfileUrl: String?,
    carModel: String,
    carColor: String,
    licensePlate: String,
    callState: CallState,
    callDurationSeconds: Int,
    isMuted: Boolean,
    isSpeakerOn: Boolean,
    isPoorConnection: Boolean,
    onMuteToggle: () -> Unit,
    onSpeakerToggle: () -> Unit,
    onCancelCall: () -> Unit
) {
    val timeString = String.format("%02d:%02d", callDurationSeconds / 60, callDurationSeconds % 60)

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

            // ── Avatar ──────────────────────────────────────────────────────
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFD0D0D0)),
                contentAlignment = Alignment.Center
            ) {
                if (!driverProfileUrl.isNullOrEmpty()) {
                    AsyncImage(
                        model = driverProfileUrl,
                        contentDescription = "Driver photo",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    PoppinsText(
                        text = driverName.firstOrNull()?.uppercaseChar()?.toString() ?: "D",
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            // ── Driver name ─────────────────────────────────────────────────
            PoppinsText(
                text = driverName,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1A1A5E)
            )

            Spacer(Modifier.height(6.dp))

            // ── InRide Audio subtitle ────────────────────────────────────────
            PoppinsText(
                text = "InRide Audio",
                fontSize = 15.sp,
                color = Color(0xFF888888)
            )

            Spacer(Modifier.height(10.dp))

            // ── Status row (phone icon + label) ──────────────────────────────
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Phone,
                    contentDescription = null,
                    tint = Color(0xFF888888),
                    modifier = Modifier.size(15.dp)
                )
                Spacer(Modifier.width(6.dp))
                PoppinsText(
                    text = when (callState) {
                        CallState.ACTIVE   -> timeString
                        CallState.RINGING  -> "Ringing..."
                        else               -> "Calling..."
                    },
                    fontSize = 15.sp,
                    color = Color(0xFF888888)
                )
            }
            if (isPoorConnection && callState == CallState.CONNECTING) {
                Spacer(Modifier.height(8.dp))
                PoppinsText(
                    text = "Poor internet connection",
                    fontSize = 14.sp,
                    color = Color(0xFFE55353)
                )
            }

            Spacer(Modifier.height(40.dp))

            // ── Vehicle card ─────────────────────────────────────────────────
            if (carModel.isNotEmpty() || licensePlate.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.6f)
                        .background(Color(0xFFF5F5F9), RoundedCornerShape(12.dp))
                        .padding(vertical = 12.dp, horizontal = 16.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (carModel.isNotEmpty()) {
                            val label = if (carColor.isNotEmpty()) "$carModel · $carColor" else carModel
                            PoppinsText(
                                text = label,
                                fontSize = 14.sp,
                                color = Color(0xFF4A4A68)
                            )
                        }
                        if (carModel.isNotEmpty() && licensePlate.isNotEmpty()) {
                            androidx.compose.material3.Divider(
                                color = Color(0xFFE0E0E8),
                                thickness = 1.dp,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }
                        if (licensePlate.isNotEmpty()) {
                            PoppinsText(
                                text = licensePlate,
                                fontSize = 14.sp,
                                color = Color(0xFF0C0B3E),
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.weight(1f))

            // ── Bottom controls ──────────────────────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 56.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Audio / Speaker
                OutgoingCallButton(
                    iconId    = R.drawable.speaker,
                    label     = "Audio",
                    active    = isSpeakerOn,
                    isRed     = false,
                    onClick   = onSpeakerToggle
                )

                // Mute
                OutgoingCallButton(
                    iconId    = if (isMuted) R.drawable.unmute else R.drawable.mute,
                    label     = "Mute",
                    active    = isMuted,
                    isRed     = false,
                    onClick   = onMuteToggle
                )

                // Cancel
                OutgoingCallButton(
                    iconId    = R.drawable.callrejected,
                    label     = "Cancel",
                    active    = false,
                    isRed     = true,
                    onClick   = onCancelCall
                )
            }
        }
    }
}

@Composable
private fun OutgoingCallButton(
    iconId: Int,
    label: String,
    active: Boolean,
    isRed: Boolean,
    onClick: () -> Unit
) {
    val bgColor = when {
        isRed   -> InRideColors.Red
        active  -> InRideColors.BlueLight
        else    -> Color.White
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .background(bgColor, CircleShape)
                .then(
                    if (!isRed) Modifier.border(1.dp, Color(0xFFE0E0E0), CircleShape)
                    else Modifier
                )
                .clickable { onClick() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = androidx.compose.ui.res.painterResource(id = iconId),
                contentDescription = label,
                tint = Color.Unspecified,
                modifier = Modifier.size(28.dp)
            )
        }


        Spacer(Modifier.height(8.dp))
        PoppinsText(
            text = label,
            fontSize = 13.sp,
            color = Color(0xFF333333)
        )
    }
}


