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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsText

@Composable
fun DialogCancelRideCompose(
    onBackClick: () -> Unit = {},
    onConfirmClick: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .background(InRideColors.White, shape = RoundedCornerShape(12.dp))
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Title
        PoppinsText(
            text = "Do you really want to cancel the ride?",
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            fontSize = 16.sp,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
            color = InRideColors.Black,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )

        // Message
        PoppinsText(
            text = "You might have to wait longer if you cancel",
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp, bottom = 8.dp),
            fontSize = 14.sp,
            color = InRideColors.Black,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )

        // Button Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Back Button
            PoppinsText(
                text = "Back",
                modifier = Modifier
                    .weight(1f)
                    .height(35.dp)
                    .background(InRideColors.GreyButton, shape = RoundedCornerShape(20.dp))
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() }
                    ) { onBackClick() }
                    .padding(5.dp),
                fontSize = 15.sp,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                color = InRideColors.Black,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )

            // Confirm Button
            PoppinsText(
                text = "Confirm",
                modifier = Modifier
                    .weight(1f)
                    .height(35.dp)
                    .background(InRideColors.RedNew, shape = RoundedCornerShape(20.dp))
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() }
                    ) { onConfirmClick() }
                    .padding(5.dp),
                fontSize = 15.sp,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                color = InRideColors.White,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}
