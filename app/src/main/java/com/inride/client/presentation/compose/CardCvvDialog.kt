package com.inride.client.presentation.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsText

@Composable
fun CardCvvDialog(
    onGotItClick: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = InRideColors.White,
                shape = RoundedCornerShape(16.dp)
            )
            .verticalScroll(rememberScrollState())
            .padding(0.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Drag handle
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .padding(vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp, 6.dp)
                    .background(
                        color = InRideColors.GreyLight2,
                        shape = RoundedCornerShape(3.dp)
                    )
            )
        }

        // Title
        PoppinsText(
            text = "Security code",
            fontSize = 18.sp,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
            color = InRideColors.Black,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 25.dp, top = 20.dp, end = 25.dp)
        )

        // Description
        PoppinsText(
            text = "You can find this three digit code on the back of your card.",
            fontSize = 16.sp,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Normal,
            color = InRideColors.Black,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 25.dp, top = 20.dp, end = 25.dp)
        )

        // Card image
        Icon(
            painter = painterResource(id = R.drawable.ic_cvv_img),
            contentDescription = "CVV Image",
            modifier = Modifier
                .size(250.dp, 150.dp)
                .padding(start = 25.dp, top = 20.dp, end = 25.dp),
            tint = InRideColors.Black
        )

        // Got it button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(25.dp, 20.dp)
                .height(50.dp)
                .background(
                    color = InRideColors.BlueLight,
                    shape = RoundedCornerShape(8.dp)
                )
                .clickable { onGotItClick() },
            contentAlignment = Alignment.Center
        ) {
            PoppinsText(
                text = "Got it",
                fontSize = 16.sp,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Normal,
                color = InRideColors.White
            )
        }
    }
}
