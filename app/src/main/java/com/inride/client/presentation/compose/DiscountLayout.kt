package com.inride.client.presentation.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsText
import com.inride.client.presentation.theme.PoppinsTextField

@Composable
fun DiscountLayout(
    onPromoCodeChanged: (String) -> Unit = {},
    onActivateClick: () -> Unit = {},
    onCloseClick: () -> Unit = {}
) {
    var promoCode by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = InRideColors.White,
                shape = RoundedCornerShape(10.dp)
            )
            .padding(10.dp)
    ) {
        Column {
            // Header with close button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PoppinsText(
                    text = "Add Promo Code",
                    fontSize = 15.sp,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Normal,
                    color = InRideColors.Black,
                    modifier = Modifier.weight(1f)
                )

                Icon(
                    painter = painterResource(id = R.drawable.cross_button),
                    contentDescription = "Close",
                    modifier = Modifier
                        .size(20.dp)
                        .clickable { onCloseClick() },
                    tint = InRideColors.Black
                )
            }

            // Promo code input
            PoppinsTextField(
                value = promoCode,
                onValueChange = {
                    promoCode = it
                    onPromoCodeChanged(it)
                },
                placeholder = "Enter promo code",
                placeholderColor = InRideColors.GreyLight,
                minHeight = 40.dp,
                cornerRadius = 4.dp,
                modifier = Modifier.padding(5.dp)
            )

            // Activate button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(5.dp)
                    .height(45.dp)
                    .background(
                        color = InRideColors.Black,
                        shape = RoundedCornerShape(4.dp)
                    )
                    .clickable { onActivateClick() },
                contentAlignment = Alignment.Center
            ) {
                PoppinsText(
                    text = "Activate Code",
                    fontSize = 14.sp,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Normal,
                    color = InRideColors.White
                )
            }
        }
    }
}
