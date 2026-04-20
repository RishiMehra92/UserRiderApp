package com.inride.client.presentation.adapters.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.components.PoppinsButton
import com.inride.client.presentation.components.PoppinsText

/**
 * Premium-styled dialog shown when both Socket and API attempts fail.
 * Encourages the user to retry the connection.
 */
@Composable
fun DialogTryAgainCompose(
    onTryAgainClick: () -> Unit = {}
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
            text = "Connection Issue",
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = InRideColors.Black,
            textAlign = TextAlign.Center
        )

        // Message
        PoppinsText(
            text = "We are having trouble tracking the driver's live location. Please check your internet and try again.",
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 15.dp, bottom = 24.dp),
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = InRideColors.GreyText,
            textAlign = TextAlign.Center
        )

        // Try Again Button
        PoppinsButton(
            text = stringResource(R.string.try_again),
            onClick = { onTryAgainClick() },
            backgroundColor = InRideColors.DarkBlue
        )
    }
}
