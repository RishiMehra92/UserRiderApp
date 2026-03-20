package com.inride.client.presentation.adapters.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsText

/**
 * Composable for Timeout Dialog (ArrvingDriverActivityNew.java)
 * Shows timeout message when driver is not found
 */
@Composable
fun TimeoutDialog(
    onConfirm: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(InRideColors.White)
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Title
        PoppinsText(
            text = "Oops!",
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            color = InRideColors.Black,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp)
        )

        // Message
        PoppinsText(
            text = "No driver nearby. Try again",
            fontSize = 14.sp,
            color = InRideColors.Black,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp, bottom = 10.dp)
        )

        // OK Button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(35.dp)
                .background(
                    color = InRideColors.RedNew,
                    shape = RoundedCornerShape(8.dp)
                )
                .clickable { onConfirm() }
                .padding(horizontal = 25.dp, vertical = 5.dp),
            contentAlignment = Alignment.Center
        ) {
            PoppinsText(
                text = "OK",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = InRideColors.White,
                textAlign = TextAlign.Center
            )
        }
    }
}
