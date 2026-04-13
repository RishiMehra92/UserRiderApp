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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsText

@Composable
fun DialogConfScheduleRideCompose(
    pickupLocation: String = "Your Pickup",
    pickupTime: String = "",
    onOkClick: () -> Unit = {},
    onManageClick: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .background(InRideColors.White, shape = RoundedCornerShape(12.dp))
            .padding(30.dp),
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
            color = InRideColors.Black
        )

        // Pickup Location Section
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            verticalAlignment = Alignment.Top
        ) {
            // Icon column
            Icon(
                painter = painterResource(id = R.drawable.ic_schedule_new),
                contentDescription = "Schedule",
                modifier = Modifier
                    .height(35.dp)
                    .padding(end = 12.dp),
                tint = InRideColors.DarkBlue
            )

            // Location details
            Column(
                modifier = Modifier.weight(1f)
            ) {
                PoppinsText(
                    text = "Your Pickup",
                    fontSize = 12.sp,
                    color = InRideColors.GreyIcon,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                )

                PoppinsText(
                    text = pickupLocation,
                    fontSize = 14.sp,
                    color = InRideColors.Black,
                    modifier = Modifier.padding(top = 4.dp)
                )

                PoppinsText(
                    text = pickupTime,
                    fontSize = 12.sp,
                    color = InRideColors.GreyIcon,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }

        // Divider
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(InRideColors.GreyLight)
        )

        // Ok Button
        PoppinsText(
            text = stringResource(R.string.okay_got_it),
            modifier = Modifier
                .fillMaxWidth()

                .background(InRideColors.DarkBlue, shape = RoundedCornerShape(8.dp))
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() }
                ) { onOkClick() }
                .padding(12.dp),
            fontSize = 18.sp,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
            color = InRideColors.White,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )

        // Manage Ride Button
        PoppinsText(
            text = stringResource(R.string.manage_this_ride),
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.Transparent)
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() }
                ) { onManageClick() }
                .padding(12.dp),
            fontSize = 16.sp,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Medium,
            color = InRideColors.Black,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}
