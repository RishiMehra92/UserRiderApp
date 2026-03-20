package com.inride.client.presentation.adapters.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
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
fun DialogLowWalletCompose(
    onOkClick: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .background(InRideColors.White, shape = RoundedCornerShape(12.dp))
            .padding(27.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Title
        PoppinsText(
            text = "Low Wallet",
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            fontSize = 15.sp,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
            color = InRideColors.Black,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )

        // Message
        PoppinsText(
            text = "You'll lose your data and ride history from InRide app",
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 15.dp, bottom = 8.dp),
            fontSize = 13.sp,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Medium,
            color = InRideColors.GreyIcon,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )

        // OK Button
        PoppinsText(
            text = "OK",
            modifier = Modifier
                .fillMaxWidth()
                .height(35.dp)
                .background(InRideColors.RedNew, shape = RoundedCornerShape(20.dp))
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() }
                ) { onOkClick() }
                .padding(10.dp),
            fontSize = 14.sp,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
            color = InRideColors.White,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}
