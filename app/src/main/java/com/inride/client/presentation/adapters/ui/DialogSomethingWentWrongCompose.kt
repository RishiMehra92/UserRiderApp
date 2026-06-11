package com.inride.client.presentation.adapters.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Divider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.components.PoppinsButton
import com.inride.client.presentation.components.PoppinsText

@Composable
fun DialogSomethingWentWrongCompose(
    title: String? = null,
    message: String? = null,
    onCancelClick: () -> Unit = {},
    onTryAgainClick: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .background(InRideColors.White, shape = RoundedCornerShape(12.dp)),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Title
        PoppinsText(
            text = title ?: "InRide",
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 20.dp, bottom = 12.dp),
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = InRideColors.DarkBlue,
            textAlign = TextAlign.Center
        )
        
        Divider(
            color = Color(0xFFEFEFEF),
            thickness = 1.dp,
            modifier = Modifier.fillMaxWidth()
        )

        // Message
        PoppinsText(
            text = message ?: stringResource(R.string.we_are_unable_to_process_your_request),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 20.dp),
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFF4A4A4A),
            textAlign = TextAlign.Start
        )

        // Buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, bottom = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PoppinsButton(
                text = stringResource(R.string.cancel),
                onClick = onCancelClick,
                backgroundColor = InRideColors.White,
                textColor = InRideColors.DarkBlue,
                borderColor = Color(0xFFE0E0E0),
                modifier = Modifier.weight(1f)
            )

            PoppinsButton(
                text = stringResource(R.string.try_again),
                onClick = onTryAgainClick,
                backgroundColor = InRideColors.DarkBlue,
                textColor = InRideColors.White,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
