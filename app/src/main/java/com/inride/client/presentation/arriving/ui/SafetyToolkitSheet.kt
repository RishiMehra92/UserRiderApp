package com.inride.client.presentation.arriving.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.R
import com.inride.client.presentation.arriving.model.ArrivingUiState
import com.inride.client.presentation.arriving.model.EmergencyState
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.InRideColors.GreyLight2
import com.inride.client.presentation.theme.InRideColors.RedNew
import com.inride.client.presentation.components.PoppinsText


@Composable
fun SafetyToolkitSheet(
    state: ArrivingUiState,
    onEmergencyAssist: () -> Unit,
    onShareTrip: () -> Unit,
    onInRideSupport: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
            .background(Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            // Drag handle
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .width(40.dp)
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(Color.LightGray)
                    .align(Alignment.CenterHorizontally)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Header row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                PoppinsText(
                    text = stringResource(R.string.safety_toolkit),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.Black
                )
                IconButton(onClick = onDismiss) {
                    Icon(
                        painter = painterResource(R.drawable.ic_cross_internal_blue),
                        contentDescription = stringResource(R.string.close),
                        modifier = Modifier.size(22.dp),
                        tint = Color.Unspecified
                    )
                }
            }

            // Subtitle
            PoppinsText(
                text = stringResource(R.string.safety_toolkit_subtitle),
                fontWeight = FontWeight.Medium,
                color = InRideColors.GreyLight3
            )

            Spacer(modifier = Modifier.height(16.dp))

            // ── Emergency Assist ──
            SafetyActionItem(
                iconRes = R.drawable.help_icon_ic_new,
                title = stringResource(R.string.emergency_assist),
                subtitle = stringResource(R.string.emergency_assist_subtitle),
                titleColor = RedNew,
                onClick = onEmergencyAssist
            )

            Divider(color = GreyLight2)

            // ── Share Trip Details ──
            SafetyActionItem(
                iconRes = R.drawable.share_new_ic_icon,
                title = stringResource(R.string.share_ride_details),
                subtitle = stringResource(R.string.share_ride_details_subtitle),
                titleColor = Color.Black,
                onClick = onShareTrip
            )

            Divider(color = GreyLight2)

            // ── In-Ride Support ──
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onInRideSupport)
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(R.drawable.call_icon_ic),
                    contentDescription = "InRide Support",
                    modifier = Modifier.size(35.dp),
                    tint = Color.Unspecified
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    PoppinsText(
                        text = stringResource(R.string.inride_support),
                        fontWeight = FontWeight.Medium,
                        color = Color.Black
                    )
                    if (state.safetyMessage.isNotBlank()) {
                        PoppinsText(
                            text = state.safetyMessage,
                            fontSize = 12.sp,
                            color = Color.Black
                        )
                    }
                }

                if (state.callbackTimerSeconds > 0) {
                    val minutes = state.callbackTimerSeconds / 60
                    val seconds = state.callbackTimerSeconds % 60
                    val timeStr = String.format("%02d:%02d", minutes, seconds)
                    PoppinsText(
                        text = timeStr,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        modifier = Modifier
                            .background(InRideColors.DarkBlue, RoundedCornerShape(20.dp))
                            .padding(horizontal = 12.dp, vertical = 3.dp)
                    )
                } else {
                    when (state.emergencyState) {
                        EmergencyState.CALLING -> {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                strokeWidth = 2.dp
                            )
                        }
                        EmergencyState.ACTIVE -> {
                            PoppinsText(
                                text = stringResource(R.string.disabled),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White,
                                modifier = Modifier
                                    .background(InRideColors.DarkBlue, RoundedCornerShape(20.dp))
                                    .padding(horizontal = 12.dp, vertical = 3.dp)
                            )
                        }
                        else -> {
                            PoppinsText(
                                text = stringResource(R.string.call_me),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White,
                                modifier = Modifier
                                    .background(InRideColors.DarkBlue, RoundedCornerShape(20.dp))
                                    .padding(horizontal = 12.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun SafetyActionItem(
    iconRes: Int,
    title: String,
    subtitle: String,
    titleColor: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(65.dp)
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = title,
            modifier = Modifier.size(35.dp),
            tint = Color.Unspecified
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            PoppinsText(
                text = title,
                fontWeight = FontWeight.Medium,
                color = titleColor
            )
            PoppinsText(
                text = subtitle,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = InRideColors.GreyLight3
            )
        }
    }
}
