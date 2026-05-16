package com.inride.client.presentation.arriving.ui

import androidx.compose.foundation.background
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.R
import com.inride.client.presentation.arriving.model.ArrivingUiState
import com.inride.client.presentation.arriving.model.EmergencyState
import com.inride.client.presentation.theme.InRideColors.GreyLight2
import com.inride.client.presentation.theme.InRideColors.GreyLight3
import com.inride.client.presentation.theme.InRideColors.RedNew
import com.inride.client.presentation.components.PoppinsText


@Composable
fun EmergencyAssistSheet(
    state: ArrivingUiState,
    onCallEmergency: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
            .background(Color.White)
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

        Spacer(modifier = Modifier.height(20.dp))

        // Header row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            PoppinsText(
                text = stringResource(R.string.emergency_assist),
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.Black
            )

            Row {
                // Loading animation (shown during emergency call)
                if (state.emergencyState == EmergencyState.CALLING) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(30.dp),
                        strokeWidth = 2.dp,
                        color = RedNew
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                // Close button
                IconButton(onClick = onDismiss) {
                    Icon(
                        painter = painterResource(R.drawable.dialog_cancel_ic),
                        contentDescription = stringResource(R.string.close),
                        modifier = Modifier.size(40.dp),
                        tint = Color.Unspecified
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Description
        PoppinsText(
            text = stringResource(R.string.emergency_assist_desc),
            color = GreyLight3
        )

        Spacer(modifier = Modifier.height(16.dp))

        // ── Ride address ──
        EmergencyInfoRow(
            iconRes = R.drawable.nav_ride,
            text = state.pickupAddress.ifBlank { stringResource(R.string.current_ride_location) }
        )

        Divider(color = GreyLight2, modifier = Modifier.padding(vertical = 8.dp))

        // ── Car details ──
        val carDetails = buildString {
            if (state.driverInfo.vehicleBrand.isNotBlank()) append(state.driverInfo.vehicleBrand)
            if (state.driverInfo.vehicleModel.isNotBlank()) append(" ${state.driverInfo.vehicleModel}")
            if (state.driverInfo.vehiclePlate.isNotBlank()) append(" - ${state.driverInfo.vehiclePlate}")
        }.trim()

        if (carDetails.isNotBlank()) {
            EmergencyInfoRow(
                iconRes = R.drawable.nav_ride,
                text = carDetails
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // ── Emergency call button ──
        Button(
            onClick = onCallEmergency,
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .padding(horizontal = 10.dp),
            shape = RoundedCornerShape(30.dp),
            colors = ButtonDefaults.buttonColors(containerColor = RedNew),
            enabled = state.emergencyState != EmergencyState.CALLING
        ) {
            if (state.emergencyState == EmergencyState.CALLING) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    strokeWidth = 2.dp,
                    color = Color.White
                )
            } else {
                PoppinsText(
                    text = if (state.emergencyNumber.isNotBlank())
                        stringResource(R.string.call_with_number, state.emergencyNumber)
                    else stringResource(R.string.call),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun EmergencyInfoRow(
    iconRes: Int,
    text: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            tint = Color.Unspecified
        )
        Spacer(modifier = Modifier.width(12.dp))
        PoppinsText(
            text = text,
            fontWeight = FontWeight.Medium,
            color = Color.Black,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
