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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.R
import com.inride.client.presentation.arriving.model.ArrivingUiState
import com.inride.client.presentation.arriving.model.EmergencyState

/**
 * Safety Toolkit bottom sheet overlay.
 * Replaces slidingLayoutSafty from the XML layout.
 *
 * Contains:
 * - Emergency assist button
 * - Share trip details button
 * - In-ride support (call operator)
 */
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
            .background(Color.White, RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
    ) {
        // Blue spacer at top
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(20.dp)
                .background(BlueNew)
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White, RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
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
                Text(
                    text = "Safety toolkit",
                    fontSize = 18.sp,
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                IconButton(onClick = onDismiss) {
                    Icon(
                        painter = painterResource(R.drawable.ic_cross_internal),
                        contentDescription = "Close",
                        modifier = Modifier.size(30.dp),
                        tint = Color.Unspecified
                    )
                }
            }

            // Subtitle
            Text(
                text = "These features help you stay safe",
                fontSize = 14.sp,
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.SemiBold,
                color = Color.Black
            )

            Spacer(modifier = Modifier.height(16.dp))

            // ── Emergency Assist ──
            SafetyActionItem(
                iconRes = R.drawable.help_icon_ic_new,
                title = "Emergency assist",
                subtitle = "Alert to local authority",
                titleColor = RedStatus,
                onClick = onEmergencyAssist
            )

            Divider(color = LightGrey)

            // ── Share Trip Details ──
            SafetyActionItem(
                iconRes = R.drawable.share_new_ic_icon,
                title = "Share trip details",
                subtitle = "Let your friends track your trip",
                titleColor = Color.Black,
                onClick = onShareTrip
            )

            Divider(color = LightGrey)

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
                    contentDescription = "In-ride support",
                    modifier = Modifier.size(35.dp),
                    tint = Color.Unspecified
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "In-ride support",
                        fontSize = 15.sp,
                        fontFamily = PoppinsFamily,
                        fontWeight = FontWeight.Medium,
                        color = Color.Black
                    )
                    if (state.safetyMessage.isNotBlank()) {
                        Text(
                            text = state.safetyMessage,
                            fontSize = 12.sp,
                            fontFamily = PoppinsFamily,
                            color = Color.Black
                        )
                    }
                }

                when (state.emergencyState) {
                    EmergencyState.CALLING -> {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.dp
                        )
                    }
                    EmergencyState.ACTIVE -> {
                        Text(
                            text = "Disabled",
                            fontSize = 12.sp,
                            fontFamily = PoppinsFamily,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            modifier = Modifier
                                .background(BlueNew, RoundedCornerShape(20.dp))
                                .padding(horizontal = 12.dp, vertical = 3.dp)
                        )
                    }
                    else -> {
                        Text(
                            text = "Call me",
                            fontSize = 12.sp,
                            fontFamily = PoppinsFamily,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            modifier = Modifier
                                .background(BlueNew, RoundedCornerShape(20.dp))
                                .padding(horizontal = 12.dp, vertical = 3.dp)
                        )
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
            Text(
                text = title,
                fontSize = 15.sp,
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.Medium,
                color = titleColor
            )
            Text(
                text = subtitle,
                fontSize = 12.sp,
                fontFamily = PoppinsFamily,
                color = Color.Black
            )
        }
    }
}
