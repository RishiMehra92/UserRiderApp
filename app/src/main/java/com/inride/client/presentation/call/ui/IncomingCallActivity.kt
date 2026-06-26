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
import androidx.compose.foundation.shape.RoundedCornerShape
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

    /**
     * Set to true when the user taps "Go to Settings" in the mic-permission dialog.
     * Checked in onResume() — if permission is granted on return, auto-accept the call.
     * This prevents the call from being ended during the Settings round-trip.
     */
    private var pendingAcceptAfterPermission = false

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        // Intentionally empty. The back press should not work on the incoming call screen.
    }

    override fun onResume() {
        super.onResume()

        // When the activity is visible (foreground), UPDATE the Foreground Service
        // to use a silent/low-priority notification. This hides the annoying heads-up banner
        // but KEEPS the foreground service running so the app survives if swiped from Recents!
        val serviceIntent = Intent(this, com.inride.client.core.network.call.service.IncomingCallForegroundService::class.java).apply {
            action = com.inride.client.core.network.call.service.IncomingCallForegroundService.ACTION_UPDATE_SILENT
        }
        try {
            startService(serviceIntent)
        } catch (e: Exception) {
            android.util.Log.e("IncomingCallActivity", "Failed to update service: ${e.message}")
        }

        if (pendingAcceptAfterPermission) {
            pendingAcceptAfterPermission = false
            val granted = androidx.core.content.ContextCompat.checkSelfPermission(
                this, android.Manifest.permission.RECORD_AUDIO
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
            if (granted) {
                // User returned from Settings and granted mic permission — auto-accept.
                viewModel.acceptCall()
            }
            // If still denied, the incoming call screen stays visible. User can tap Accept again.
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = android.graphics.Color.WHITE
        window.decorView.systemUiVisibility = android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR

        // Activity takes over the ringtone. CallRingtoneManager handles duplicate calls gracefully.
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
                callerImage  = jObj.optString("caller_image", "")
                val carModel = jObj.optString("car_model", "")
                val carColor = jObj.optString("car_color", "")
                val licensePlate = jObj.optString("license_plate", "")
                viewModel.initCall(engagementId, callId, callerName, callerImage, callerRole, carModel, carColor, licensePlate)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        } else {
            engagementId = intent.getStringExtra("engagement_id") ?: intent.getStringExtra("EXTRA_ENGAGEMENT_ID") ?: ""
            callId       = intent.getStringExtra("call_id")        ?: intent.getStringExtra("EXTRA_CALL_ID")       ?: ""
            callerName   = intent.getStringExtra("caller_name")    ?: intent.getStringExtra("EXTRA_CALLER_NAME")   ?: "Unknown"
            callerRole   = intent.getStringExtra("caller_role")    ?: intent.getStringExtra("EXTRA_CALLER_ROLE")   ?: ""
            callerImage  = intent.getStringExtra("EXTRA_CALLER_IMAGE") ?: ""

            // Extract vehicle info from intent extras (set by CallSocketManager / GCMIntentService)
            var carModel     = (intent.getStringExtra("EXTRA_CAR_MODEL")     ?: "").takeIf { it != "null" } ?: ""
            var carColor     = (intent.getStringExtra("EXTRA_CAR_COLOR")     ?: "").takeIf { it != "null" } ?: ""
            var licensePlate = (intent.getStringExtra("EXTRA_LICENSE_PLATE") ?: "").takeIf { it != "null" } ?: ""

            android.util.Log.d("VehicleCallLog", "[IncomingCallActivity] RAW intent extras → carModel='$carModel' carColor='$carColor' licensePlate='$licensePlate'")
            android.util.Log.d("VehicleCallLog", "[IncomingCallActivity] MyApplication cache → model='${com.inride.client.core.util.MyApplication.currentRideCarModel}' color='${com.inride.client.core.util.MyApplication.currentRideCarColor}' plate='${com.inride.client.core.util.MyApplication.currentRideLicensePlate}'")

            // Fallback: use ArrivingDriverViewModel cache stored in MyApplication
            if (carModel.isBlank()) {
                val cached = com.inride.client.core.util.MyApplication.currentRideCarModel
                if (cached.isNotBlank()) { carModel = cached; android.util.Log.d("VehicleCallLog", "[IncomingCallActivity] carModel from cache: '$carModel'") }
            }
            if (carColor.isBlank()) {
                val cached = com.inride.client.core.util.MyApplication.currentRideCarColor
                if (cached.isNotBlank()) { carColor = cached; android.util.Log.d("VehicleCallLog", "[IncomingCallActivity] carColor from cache: '$carColor'") }
            }
            if (licensePlate.isBlank()) {
                val cached = com.inride.client.core.util.MyApplication.currentRideLicensePlate
                if (cached.isNotBlank()) { licensePlate = cached; android.util.Log.d("VehicleCallLog", "[IncomingCallActivity] licensePlate from cache: '$licensePlate'") }
            }
            if (callerImage.isBlank()) {
                val cached = com.inride.client.core.util.MyApplication.currentRideDriverImage
                if (cached.isNotBlank()) callerImage = cached
            }

            android.util.Log.d("VehicleCallLog", "[IncomingCallActivity] FINAL → carModel='$carModel' carColor='$carColor' licensePlate='$licensePlate'")

            if (engagementId.isNotEmpty() || callId.isNotEmpty()) {
                viewModel.initCall(engagementId, callId, callerName, callerImage, callerRole, carModel, carColor, licensePlate)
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
            Preferences.save(this, Preferences.KEY_PENDING_INCOMING_CALL, "")
            finish()
            return
        }

        setContent {
            val callState by viewModel.callState.collectAsState()
            val callerName by viewModel.callerName.collectAsState()
            var showSettingsDialog by remember { mutableStateOf(false) }

            LaunchedEffect(callState, showSettingsDialog) {
                if (callState == CallState.CONNECTING || callState == CallState.ACTIVE) {
                    val activeIntent =
                        Intent(this@IncomingCallActivity, ActiveCallActivity::class.java).apply {
                            putExtra("engagementId", viewModel.engagementId.value)
                            putExtra("callId", viewModel.callId.value)
                            putExtra("callerName", viewModel.callerName.value)
                            putExtra("callerImage", viewModel.callerImage.value)
                            putExtra("carModel", viewModel.carModel.value)
                            putExtra("carColor", viewModel.carColor.value)
                            putExtra("licensePlate", viewModel.licensePlate.value)
                            putExtra("isOutgoing", false)
                            putExtra("fromNotificationAction", intent.getBooleanExtra("fromNotificationAction", false))
                        }
                    startActivity(activeIntent)
                    finish()
                } else if (callState == CallState.ENDED) {
                    // Don't auto-finish if the user is in the Settings permission-grant flow.
                    // Wait until they return — onResume() will handle it.
                    if (!showSettingsDialog && !pendingAcceptAfterPermission) {
                        kotlinx.coroutines.delay(500)
                        Preferences.save(this@IncomingCallActivity, Preferences.KEY_PENDING_INCOMING_CALL, "")
                        finish()
                    }
                }
            }

            IncomingCallScreen(
                callerName = callerName ?: "Unknown",
                callerImage = viewModel.callerImage.collectAsState().value ?: "",
                carModel = viewModel.carModel.collectAsState().value ?: "",
                carColor = viewModel.carColor.collectAsState().value ?: "",
                licensePlate = viewModel.licensePlate.collectAsState().value ?: "",
                showSettingsDialog = showSettingsDialog,
                onShowSettingsDialogChanged = { showSettingsDialog = it },
                onAccept = { viewModel.acceptCall() },
                onReject = {
                    viewModel.rejectCall()
                },
                onGoToSettings = {
                    // User wants to grant mic permission in app settings.
                    // Set flag so onResume() auto-accepts when they return with permission granted.
                    // The call is NOT rejected here.
                    pendingAcceptAfterPermission = true
                    // Try to open the app's permissions page directly (shows Microphone toggle).
                    // Falls back to app info if the direct permissions intent isn't available.
                    try {
                        val permissionsIntent = Intent("android.settings.APP_PERMISSIONS").apply {
                            putExtra("package", packageName)
                        }
                        startActivity(permissionsIntent)
                    } catch (e: Exception) {
                        val appInfoIntent = Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                            data = android.net.Uri.fromParts("package", packageName, null)
                        }
                        startActivity(appInfoIntent)
                    }
                },
                onFinishActivity = {
                    Preferences.save(this@IncomingCallActivity, Preferences.KEY_PENDING_INCOMING_CALL, "")
                    finish()
                }
            )
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        val state = viewModel.callState.value
        if (pendingAcceptAfterPermission) {
            // User went to system Settings to grant mic permission.
            // Do NOT stop the ringtone or clear call state here —
            // the call is still in-flight. HomeActivity.onResume() will
            // detect KEY_PENDING_INCOMING_CALL and relaunch this screen.
            android.util.Log.d("IncomingCallActivity", "onDestroy: pendingAcceptAfterPermission=true — preserving call state")
            return
        }

        if (state == com.inride.client.presentation.call.ui.CallState.RINGING || state == com.inride.client.presentation.call.ui.CallState.INCOMING) {
            // User swiped the app away or system killed the activity while it was still ringing.
            // Do NOT clear the persisted call data, so the notification/ForegroundService can keep it alive.
            android.util.Log.d("IncomingCallActivity", "onDestroy: Call is still ringing — preserving state for background service")
            return
        }

        com.inride.client.core.network.call.ringtone.CallRingtoneManager.stopRinging()
        // Clear persisted call data — call is no longer in-flight from this screen.
        // This prevents HomeActivity from re-launching IncomingCallActivity after the call ends.
        Preferences.save(this, Preferences.KEY_PENDING_INCOMING_CALL, "")
    }

    override fun onStop() {
        super.onStop()
        // If the user navigates away (e.g. presses Home) while the call is still ringing,
        // we update the Foreground Service to HIGH priority so the heads-up banner reappears.
        val state = viewModel.callState.value
        if (state == com.inride.client.presentation.call.ui.CallState.RINGING || state == com.inride.client.presentation.call.ui.CallState.INCOMING) {
            val serviceIntent = Intent(this, com.inride.client.core.network.call.service.IncomingCallForegroundService::class.java).apply {
                action = com.inride.client.core.network.call.service.IncomingCallForegroundService.ACTION_UPDATE_HIGH
            }
            try {
                startService(serviceIntent)
            } catch (e: Exception) {
                android.util.Log.e("IncomingCallActivity", "Failed to update foreground service from onStop: ${e.message}")
            }
        }
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        setIntent(intent)

        val engagementId = intent?.getStringExtra("engagement_id") ?: intent?.getStringExtra("EXTRA_ENGAGEMENT_ID") ?: ""
        val callId = intent?.getStringExtra("call_id") ?: intent?.getStringExtra("EXTRA_CALL_ID") ?: ""
        val callerName = intent?.getStringExtra("caller_name") ?: intent?.getStringExtra("EXTRA_CALLER_NAME") ?: "Unknown"
        val callerRole = intent?.getStringExtra("caller_role") ?: intent?.getStringExtra("EXTRA_CALLER_ROLE") ?: ""
        val callerImage = intent?.getStringExtra("EXTRA_CALLER_IMAGE") ?: ""
        val carModel = intent?.getStringExtra("EXTRA_CAR_MODEL") ?: ""
        val carColor = intent?.getStringExtra("EXTRA_CAR_COLOR") ?: ""
        val licensePlate = intent?.getStringExtra("EXTRA_LICENSE_PLATE") ?: ""

        if (engagementId.isNotEmpty() || callId.isNotEmpty()) {
            viewModel.initCall(engagementId, callId, callerName, callerImage, callerRole, carModel, carColor, licensePlate)
        }

        if (intent?.action == "ACTION_ACCEPT_CALL") {
            viewModel.acceptCall()
        } else if (intent?.action == "ACTION_DECLINE_CALL") {
            viewModel.rejectCall()
            Preferences.save(this, Preferences.KEY_PENDING_INCOMING_CALL, "")
            finish()
        }
    }
}

@Composable
fun IncomingCallScreen(
    callerName: String,
    callerImage: String,
    carModel: String,
    carColor: String,
    licensePlate: String,
    showSettingsDialog: Boolean,
    onShowSettingsDialogChanged: (Boolean) -> Unit,
    onAccept: () -> Unit,
    onReject: () -> Unit,
    onGoToSettings: () -> Unit,
    onFinishActivity: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val activity = context as? androidx.activity.ComponentActivity

    val permissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            onAccept()
        } else {
            // shouldShowRationale == false means "don't ask again" — must go to Settings
            val shouldShowRationale = activity?.let {
                androidx.core.app.ActivityCompat.shouldShowRequestPermissionRationale(
                    it, android.Manifest.permission.RECORD_AUDIO
                )
            } ?: true
            if (!shouldShowRationale) {
                // Show dialog with Settings option. Do NOT reject the call yet.
                onShowSettingsDialogChanged(true)
            } else {
                android.widget.Toast.makeText(
                    context,
                    "Microphone permission is required to answer the call.",
                    android.widget.Toast.LENGTH_LONG
                ).show()
                onReject()
            }
        }
    }

    if (showSettingsDialog) {
        AlertDialog(
            onDismissRequest = {
                // User pressed back or tapped outside the dialog.
                // Just close — do NOT reject the call. Screen stays visible; user can tap Accept again.
                onShowSettingsDialogChanged(false)
            },
            title = { Text("Permission Required") },
            text = { Text("Microphone access is required to answer calls. Please enable it in Settings.") },
            confirmButton = {
                TextButton(onClick = {
                    onShowSettingsDialogChanged(false)
                    // Delegate to Activity — it sets pendingAcceptAfterPermission before launching Settings.
                    // Call is NOT rejected here.
                    onGoToSettings()
                }) {
                    Text("Go to Settings")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    onShowSettingsDialogChanged(false)
                    // Explicit "Cancel" — user consciously chose not to answer the call
                    onReject()
                }) {
                    Text("Cancel")
                }
            }
        )
    }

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
                    Image(
                        painter = painterResource(id = R.drawable.ic_app_logo_round),
                        contentDescription = "InRide",
                        modifier = Modifier
                            .size(108.dp)
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                }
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

            // ── Action buttons ───────────────────────────────────────────────
            var isActionHandled by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }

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
                        .clickable {
                            if (!isActionHandled) {
                                isActionHandled = true
                                onReject()
                            }
                        },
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
                            if (!isActionHandled) {
                                if (androidx.core.content.ContextCompat.checkSelfPermission(
                                        context,
                                        android.Manifest.permission.RECORD_AUDIO
                                    ) == android.content.pm.PackageManager.PERMISSION_GRANTED
                                ) {
                                    isActionHandled = true
                                    onAccept()
                                } else {
                                    permissionLauncher.launch(android.Manifest.permission.RECORD_AUDIO)
                                }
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
