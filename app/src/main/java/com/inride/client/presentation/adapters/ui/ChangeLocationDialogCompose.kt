package com.inride.client.presentation.adapters.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsText

/**
 * Composable for Change Location Dialog (ChangeDropLocationActivityNew.kt)
 * Shows fare update information with source and destination locations
 */
@Composable
fun ChangeLocationDialog(
    pickupLocation: String = "",
    dropLocation: String = "",
    oldFare: String = "",
    newFare: String = "",
    onConfirm: () -> Unit = {},
    onCancel: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = InRideColors.White,
                shape = RoundedCornerShape(16.dp)
            )
            .padding(27.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Title
        PoppinsText(
            text = "New Destination Fare",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = InRideColors.Black,
            textAlign = TextAlign.Center
        )

        // Location row with icons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(
                modifier = Modifier,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_source_front),
                    contentDescription = "Source",
                    tint = InRideColors.GreyIcon,
                    modifier = Modifier.size(25.dp)
                )

                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .height(30.dp)
                        .background(InRideColors.GreyLight)
                )

                Icon(
                    painter = painterResource(id = R.drawable.ic_destination_front),
                    contentDescription = "Destination",
                    tint = InRideColors.GreyIcon,
                    modifier = Modifier.size(25.dp)
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 10.dp)
            ) {
                PoppinsText(
                    text = pickupLocation,
                    fontSize = 14.sp,
                    color = InRideColors.GreyText,
                    maxLines = 1
                )

                Box(
                    modifier = Modifier
                        .height(30.dp)
                        .fillMaxWidth()
                )

                PoppinsText(
                    text = dropLocation,
                    fontSize = 14.sp,
                    color = InRideColors.GreyText,
                    maxLines = 1
                )
            }
        }

        // Divider
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(InRideColors.GreyLight)
                .padding(top = 15.dp)
        )

        // Old Fare
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(id = R.drawable.icon_cash),
                    contentDescription = "Cash",
                    tint = InRideColors.GreyIcon,
                    modifier = Modifier.size(23.dp, 19.dp)
                )

                PoppinsText(
                    text = "Previous Fare",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = InRideColors.Black,
                    modifier = Modifier.padding(start = 10.dp)
                )
            }

            PoppinsText(
                text = oldFare,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = InRideColors.Black
            )
        }

        // Divider
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(InRideColors.GreyLight)
                .padding(top = 15.dp)
        )

        // New Fare
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(id = R.drawable.icon_cash),
                    contentDescription = "Cash",
                    tint = InRideColors.GreyIcon,
                    modifier = Modifier.size(23.dp, 19.dp)
                )

                PoppinsText(
                    text = "New Fare",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = InRideColors.Black,
                    modifier = Modifier.padding(start = 10.dp)
                )
            }

            PoppinsText(
                text = newFare,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = InRideColors.Black
            )
        }

        // Divider
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(InRideColors.GreyLight)
                .padding(top = 15.dp)
        )

        // Confirmation message
        PoppinsText(
            text = "Please confirm the fare update",
            fontSize = 14.sp,
            color = InRideColors.GreyText,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 20.dp, bottom = 25.dp)
        )

        // Buttons
        Row(
            modifier = Modifier
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
                    .background(
                        color = InRideColors.White,
                        shape = RoundedCornerShape(8.dp)
                    )
                    .border(1.dp, InRideColors.GreyButton, RoundedCornerShape(8.dp))
                    .clickable { onCancel() },
                contentAlignment = Alignment.Center
            ) {
                PoppinsText(
                    text = "Cancel",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = InRideColors.Black
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
                    .background(
                        color = InRideColors.LightPink,
                        shape = RoundedCornerShape(8.dp)
                    )
                    .clickable { onConfirm() },
                contentAlignment = Alignment.Center
            ) {
                PoppinsText(
                    text = "Confirm",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = InRideColors.White
                )
            }
        }
    }
}

