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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.components.PoppinsText

/**
 * Composable for Delete Address Confirmation Dialog (HomeActivity.kt)
 */
@Composable
fun DeleteAddressDialog(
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
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Title
        PoppinsText(
            text = "Delete Address",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = InRideColors.Black,
            textAlign = TextAlign.Center
        )

        // Message
        PoppinsText(
            text = "Are you sure you want to delete this address?",
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = InRideColors.Black,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 15.dp)
        )

        // Buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(35.dp)
                    .background(
                        color = InRideColors.White,
                        shape = RoundedCornerShape(8.dp)
                    )
                    .border(1.dp, InRideColors.GreyButton, RoundedCornerShape(8.dp))
                    .clickable { onCancel() },
                contentAlignment = Alignment.Center
            ) {
                PoppinsText(
                    text = "No",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = InRideColors.Black
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(35.dp)
                    .background(
                        color = InRideColors.RedNew,
                        shape = RoundedCornerShape(8.dp)
                    )
                    .clickable { onConfirm() },
                contentAlignment = Alignment.Center
            ) {
                PoppinsText(
                    text = "Yes",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = InRideColors.White
                )
            }
        }
    }
}
