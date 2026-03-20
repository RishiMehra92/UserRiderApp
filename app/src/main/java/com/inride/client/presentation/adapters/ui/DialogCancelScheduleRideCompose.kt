package com.inride.client.presentation.adapters.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsText

@Composable
fun DialogCancelScheduleRideCompose(
    isLoading: Boolean = false,
    onKeepRideClick: () -> Unit = {},
    onCancelClick: () -> Unit = {}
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
            text = "Are you sure you want to cancel?",
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            fontSize = 18.sp,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
            color = InRideColors.Black,
            textAlign = androidx.compose.ui.text.style.TextAlign.Start
        )

        // Message
        PoppinsText(
            text = "We're finding your nearest driver",
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp, bottom = 8.dp),
            fontSize = 16.sp,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
            color = InRideColors.Black,
            textAlign = androidx.compose.ui.text.style.TextAlign.Start
        )

        // Button Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // No Keep Ride Button
            PoppinsText(
                text = "No, keep ride",
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
                    .background(InRideColors.GreyButton, shape = RoundedCornerShape(20.dp))
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() }
                    ) { onKeepRideClick() }
                    .padding(8.dp),
                fontSize = 16.sp,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Medium,
                color = InRideColors.Black,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )

            // Spacer
            androidx.compose.foundation.layout.Spacer(
                modifier = Modifier
                    .weight(1.5f)
                    .height(40.dp)
            )

            // Yes Cancel Button
            if (isLoading) {
                androidx.compose.foundation.layout.Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .background(InRideColors.RedNew, shape = RoundedCornerShape(20.dp))
                        .padding(8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.height(20.dp),
                        color = InRideColors.White,
                        strokeWidth = 2.dp
                    )
                }
            } else {
                PoppinsText(
                    text = "Yes, cancel",
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .background(InRideColors.RedNew, shape = RoundedCornerShape(20.dp))
                        .clickable(
                            indication = null,
                            interactionSource = remember { MutableInteractionSource() }
                        ) { onCancelClick() }
                        .padding(8.dp),
                    fontSize = 16.sp,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Medium,
                    color = InRideColors.White,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        }
    }
}
