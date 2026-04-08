package com.inride.client.presentation.arriving.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.inride.client.R
import com.inride.client.presentation.arriving.model.PickupUpdateData
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsButton
import com.inride.client.presentation.theme.PoppinsText

/**
 * Bottom sheet shown when a user moves their pickup location,
 * displaying the potential fare change for confirmation.
 */
@Composable
fun PickupFareUpdateSheet(
    data: PickupUpdateData,
    onConfirm: (lat: Double, lng: Double, address: String, newFare: String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer(clip = false)
            .drawBehind {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.5f),
                            Color.Transparent
                        ),
                        startY = -40f,
                        endY = 0f
                    )
                )
            }
            .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
            .background(Color.White)
            .padding(bottom = 32.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
        ) {
            // Drag handle
            Spacer(modifier = Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .width(40.dp)
                    .height(5.dp)
                    .clip(RoundedCornerShape(2.5.dp))
                    .background(Color(0xFFE0E0E0))
                    .align(Alignment.CenterHorizontally)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Icon & Title
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(R.drawable.ic_source_no_driver), // Placeholder or specific location icon
                    contentDescription = null,
                    modifier = Modifier.size(24.dp),
                    tint = InRideColors.DarkBlue
                )
                Spacer(modifier = Modifier.width(12.dp))
                PoppinsText(
                    text = stringResource(R.string.update_pickup_location),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Address display
            PoppinsText(
                text = data.address,
                fontSize = 14.sp,
                color = Color.Black,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Fare comparison card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFFF8F9FF),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE8EAF6))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        PoppinsText(text = stringResource(R.string.current_fare), fontSize = 12.sp, color = Color.Gray)
                        PoppinsText(
                            text = data.oldFare,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                    }

                    Icon(
                        painter = painterResource(R.drawable.ic_right_arrow),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                        tint = Color.LightGray
                    )

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        PoppinsText(text = stringResource(R.string.new_fare), fontSize = 12.sp, color = Color.Gray)
                        PoppinsText(
                            text = data.newFare,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = InRideColors.DarkBlue
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Actions: Cancel | Confirm
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                PoppinsButton(
                    text = stringResource(R.string.cancel),
                    onClick = onDismiss,
                    backgroundColor = Color.White,
                    textColor = Color.Black,
                    borderColor = Color(0xFFE0E0E0),
                    modifier = Modifier.weight(1f)
                )

                PoppinsButton(
                    text = stringResource(R.string.confirm),
                    onClick = {
                        onConfirm(data.lat, data.lng, data.address, data.newFare)
                    },
                    backgroundColor = InRideColors.DarkBlue,
                    textColor = Color.White,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
