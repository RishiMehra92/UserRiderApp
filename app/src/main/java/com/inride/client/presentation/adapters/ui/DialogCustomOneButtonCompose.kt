package com.inride.client.presentation.adapters.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.height
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsText

@Composable
fun DialogCustomOneButtonCompose(
    title: String = "",
    message: String = "",
    buttonText: String = "OK",
    onButtonClick: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxWidth(0.8f)
            .wrapContentHeight()
            .background(InRideColors.White, shape = RoundedCornerShape(12.dp))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Title (shown if not empty)
        if (title.isNotEmpty()) {
            PoppinsText(
                text = title,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                fontSize = 18.sp,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                color = InRideColors.Black,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }

        // Message
        PoppinsText(
            text = message,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            fontSize = 17.sp,
            color = InRideColors.Black,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            lineHeight = 20.sp
        )

        // Divider
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
                .background(InRideColors.GreyLight)
                .height(1.dp)
        )

        // Button
        PoppinsText(
            text = buttonText,
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() }
                ) { onButtonClick() }
                .padding(vertical = 12.dp),
            fontSize = 14.sp,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Medium,
            color = InRideColors.Black,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}
