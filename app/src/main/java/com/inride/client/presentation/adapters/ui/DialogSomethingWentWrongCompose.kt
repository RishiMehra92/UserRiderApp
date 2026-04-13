package com.inride.client.presentation.adapters.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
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
import com.inride.client.presentation.theme.PoppinsButton
import com.inride.client.presentation.theme.PoppinsText

@Composable
fun DialogSomethingWentWrongCompose(
    title: String? = null,
    message: String? = null,
    onCloseClick: () -> Unit = {}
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
            text = title ?: stringResource(R.string.something_went_wrong),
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
            text = message ?: "An unexpected error occurred. Please try again later.",
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 15.dp, bottom = 24.dp),
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = InRideColors.GreyText,
            textAlign = TextAlign.Center
        )

        // Close Button
        PoppinsButton(
            text = stringResource(R.string.ok),
            onClick = { onCloseClick() },
            backgroundColor = InRideColors.DarkBlue
        )
    }
}
