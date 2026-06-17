package com.inride.client.presentation.activity.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors

private val poppinsRegular = FontFamily(Font(R.font.poppins_regular))
private val poppinsSemiBold = FontFamily(Font(R.font.poppins_semibold))

// ── UI State ──

data class CallUiState(
    val engagementId: String = "",
    val callerId: String = "",
    val callerName: String = "",
    val callerImage: String? = null,
    val callerRole: String = "driver",
    val statusText: String = "Connecting...",
    val isSpeakerOn: Boolean = false,
    val isMuted: Boolean = false,
    val isIncomingCall: Boolean = false,
    val isCallConnected: Boolean = false
)

// ── Main Screen ──

@Composable
fun CallScreen(
    state: CallUiState,
    onSpeakerClick: () -> Unit,
    onMuteClick: () -> Unit,
    onEndCallClick: () -> Unit,
    onAcceptClick: () -> Unit,
    onRejectClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(100.dp))

        // ── Profile Image ──
        AsyncImage(
            model = state.callerImage,
            contentDescription = "Caller",
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape),
            contentScale = ContentScale.Crop,
            error = painterResource(R.drawable.placeholder),
            placeholder = painterResource(R.drawable.placeholder)
        )

        Spacer(modifier = Modifier.height(10.dp))

        // ── Driver Name ──
        Text(
            text = state.callerName,
            fontSize = 16.sp,
            fontFamily = poppinsSemiBold,
            color = InRideColors.DarkBlue
        )

        Spacer(modifier = Modifier.weight(1f))

        // ── Status Text ──
        Text(
            text = state.statusText,
            fontSize = 14.sp,
            fontFamily = poppinsRegular,
            color = InRideColors.DarkBlue,
            modifier = Modifier.padding(bottom = 15.dp)
        )

        // ── Call Controls ──
        if (state.isCallConnected) {
            ConnectedCallControls(
                isSpeakerOn = state.isSpeakerOn,
                isMuted = state.isMuted,
                onSpeakerClick = onSpeakerClick,
                onMuteClick = onMuteClick,
                onEndCallClick = onEndCallClick
            )
        } else {
            IncomingCallControls(
                onAcceptClick = onAcceptClick,
                onRejectClick = onRejectClick
            )
        }

        Spacer(modifier = Modifier.height(50.dp))
    }
}

// ── Connected Call Controls (Speaker, End, Mute) ──

@Composable
private fun ConnectedCallControls(
    isSpeakerOn: Boolean,
    isMuted: Boolean,
    onSpeakerClick: () -> Unit,
    onMuteClick: () -> Unit,
    onEndCallClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Speaker
        CallControlButton(
            iconRes = if (isSpeakerOn) R.drawable.speaker else R.drawable.speaker_mic,
            label = stringResource(R.string.speaker),
            onClick = onSpeakerClick
        )

        // End Call
        CallControlButton(
            iconRes = R.drawable.callrejected,
            label = stringResource(R.string.end_call),
            onClick = onEndCallClick
        )

        // Mute
        CallControlButton(
            iconRes = if (isMuted) R.drawable.unmute else R.drawable.mute,
            label = if (isMuted) "Unmute" else stringResource(R.string.mute),
            onClick = onMuteClick
        )
    }
}

// ── Incoming Call Controls (Accept / Reject) ──

@Composable
private fun IncomingCallControls(
    onAcceptClick: () -> Unit,
    onRejectClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(R.drawable.callaccpeted),
            contentDescription = "Accept",
            modifier = Modifier
                .size(50.dp)
                .clip(CircleShape)
                .clickable(onClick = onAcceptClick),
            tint = Color.Unspecified
        )

        Icon(
            painter = painterResource(R.drawable.callrejected),
            contentDescription = "Reject",
            modifier = Modifier
                .size(50.dp)
                .clip(CircleShape)
                .clickable(onClick = onRejectClick),
            tint = Color.Unspecified
        )
    }
}

// ── Single Control Button ──

@Composable
private fun CallControlButton(
    iconRes: Int,
    label: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = label,
            modifier = Modifier.size(50.dp),
            tint = Color.Unspecified
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = label,
            fontSize = 14.sp,
            fontFamily = poppinsRegular,
            color = Color.Black,
            textAlign = TextAlign.Center
        )
    }
}
