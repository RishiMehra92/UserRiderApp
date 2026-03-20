package com.inride.client.presentation.adapters.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsText

@Composable
fun ConfirmScheduleDialogCompose(
    pickupLocation: String = "233 main shayam nagar near mount carmal school indore",
    pickupTime: String = "",
    dropLocation: String = "233 main shayam nagar near mount carmal school indore",
    scheduleTime: String = "04 feb, 10:12 PM",
    onOkClick: () -> Unit = {},
    onManageRideClick: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .background(InRideColors.White, shape = RoundedCornerShape(12.dp))
            .padding(25.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Title
        PoppinsText(
            text = "Your schedule ride has been confirmed",
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            fontSize = 18.sp,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
            color = InRideColors.Black,
            textAlign = androidx.compose.ui.text.style.TextAlign.Start
        )

        // Location Section
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            verticalAlignment = Alignment.Top
        ) {
            // Icon column
            Column(
                modifier = Modifier
                    .padding(end = 30.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_source_front),
                    contentDescription = "Pickup",
                    modifier = Modifier.height(20.dp),
                    tint = InRideColors.DarkBlue
                )

                Box(
                    modifier = Modifier
                        .height(42.dp)
                        .width(4.dp)
                        .background(InRideColors.GreyLight)
                )

                Icon(
                    painter = painterResource(id = R.drawable.ic_destination_front),
                    contentDescription = "Drop",
                    modifier = Modifier.height(20.dp),
                    tint = InRideColors.DarkBlue
                )
            }

            // Location details
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(top = 20.dp)
            ) {
                // Pickup
                PoppinsText(
                    text = "Your Pickup",
                    fontSize = 12.sp,
                    color = InRideColors.GreyIcon,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                )

                PoppinsText(
                    text = pickupLocation,
                    fontSize = 16.sp,
                    color = InRideColors.Black,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Normal,
                    modifier = Modifier.padding(top = 4.dp),
                    maxLines = 1
                )

                PoppinsText(
                    text = pickupTime,
                    fontSize = 14.sp,
                    color = InRideColors.GreyIcon,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Normal,
                    modifier = Modifier.padding(top = 10.dp, bottom = 30.dp)
                )

                // Drop location
                PoppinsText(
                    text = dropLocation,
                    fontSize = 16.sp,
                    color = InRideColors.Black,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Normal,
                    maxLines = 1
                )
            }
        }

        // Schedule time
        PoppinsText(
            text = scheduleTime,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            fontSize = 12.sp,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
            color = InRideColors.Black
        )

        // OK Button
        PoppinsText(
            text = "Okay got it",
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .background(InRideColors.GreyButton, shape = RoundedCornerShape(8.dp))
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() }
                ) { onOkClick() }
                .padding(12.dp),
            fontSize = 14.sp,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
            color = InRideColors.Black,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )

        // Manage Ride Button
        PoppinsText(
            text = "Manage this ride",
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .background(InRideColors.DarkBlue, shape = RoundedCornerShape(8.dp))
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() }
                ) { onManageRideClick() }
                .padding(12.dp),
            fontSize = 14.sp,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
            color = InRideColors.White,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}
