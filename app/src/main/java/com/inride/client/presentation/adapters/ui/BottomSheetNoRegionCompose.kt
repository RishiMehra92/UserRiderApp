package com.inride.client.presentation.adapters.ui

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.components.PoppinsText

class BottomSheetNoRegionCompose(
    private val context: Context
) {
    private var onBackClick: () -> Unit = {}
    private var onConfirmClick: () -> Unit = {}

    fun setCallbacks(
        onBack: () -> Unit,
        onConfirm: () -> Unit
    ) {
        this.onBackClick = onBack
        this.onConfirmClick = onConfirm
    }

    @Composable
    fun BottomSheetNoRegionContent() {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(InRideColors.White),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Close button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .padding(5.dp),
                contentAlignment = Alignment.TopEnd
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_cross_et_normal),
                    contentDescription = "Close",
                    modifier = Modifier
                        .size(20.dp)
                        .clickable { onBackClick() }
                        .padding(end = 5.dp),
                    tint = InRideColors.Black
                )
            }

            // No location icon
            Icon(
                painter = painterResource(id = R.drawable.no_location),
                contentDescription = "No Location",
                modifier = Modifier
                    .size(70.dp)
                    .padding(top = 10.dp),
                tint = Color.Unspecified
            )

            // Main message
            PoppinsText(
                text = stringResource(R.string.unfortunately_inride_is_currently_unavailable),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(15.dp, 10.dp),
                fontSize = 17.sp,
                color = InRideColors.Black,
                textAlign = TextAlign.Center
            )

            // Sub message
            PoppinsText(
                text = "Request InRide for your area",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(15.dp, 10.dp),
                fontSize = 12.sp,
                color = Color(0xFF666666),
                textAlign = TextAlign.Center
            )

            // Change Pickup button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp)
                    .padding(15.dp, 10.dp)
                    .background(
                        color = InRideColors.BlueLight,
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)
                    )
                    .clickable { onConfirmClick() },
                contentAlignment = Alignment.Center
            ) {
                PoppinsText(
                    text = "Change Pickup Location",
                    fontSize = 16.sp,
                    color = InRideColors.White
                )
            }
        }
    }
}
