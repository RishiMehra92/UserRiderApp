package com.inride.client.presentation.adapters.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsText

@Composable
fun DialogPromoCodeCompose(
    initialCode: String = "",
    isLoading: Boolean = false,
    isApplyEnabled: Boolean = false,
    errorMessage: String = "",
    onCodeChange: (String) -> Unit = {},
    onApplyClick: () -> Unit = {},
    onCloseClick: () -> Unit = {}
) {
    val promoCode = remember { mutableStateOf(initialCode) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .background(InRideColors.White, shape = RoundedCornerShape(16.dp))
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PoppinsText(
                text = "Enter Promo Code",
                modifier = Modifier.weight(1f),
                fontSize = 18.sp,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                color = InRideColors.Black
            )

            IconButton(
                onClick = onCloseClick,
                modifier = Modifier.height(20.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.down_arrow_ic),
                    contentDescription = "Close",
                    tint = InRideColors.Black
                )
            }
        }

        // Input Field
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(55.dp)
                .border(1.dp, InRideColors.GreyLight2, shape = RoundedCornerShape(8.dp))
                .background(InRideColors.White),
            contentAlignment = Alignment.CenterStart
        ) {
            BasicTextField(
                value = promoCode.value,
                onValueChange = {
                    promoCode.value = it.uppercase()
                    onCodeChange(it.uppercase())
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(15.dp),
                textStyle = androidx.compose.ui.text.TextStyle(
                    color = InRideColors.Black,
                    fontSize = 14.sp,
                    fontFamily = com.inride.client.presentation.theme.PoppinsFamily
                ),
                singleLine = true
            )
        }

        // Error Message
        if (errorMessage.isNotEmpty()) {
            PoppinsText(
                text = errorMessage,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp, start = 10.dp),
                fontSize = 12.sp,
                color = InRideColors.Red
            )
        }

        // Apply Button
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .background(InRideColors.GreyButton, shape = RoundedCornerShape(8.dp))
                    .padding(top = 20.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.height(24.dp),
                    color = InRideColors.DarkBlue,
                    strokeWidth = 2.dp
                )
            }
        } else {
            PoppinsText(
                text = "Apply Code",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .background(
                        if (isApplyEnabled) InRideColors.DarkBlue else InRideColors.GreyButton,
                        shape = RoundedCornerShape(8.dp)
                    )
                    .clickable(
                        enabled = isApplyEnabled,
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() }
                    ) { onApplyClick() }
                    .padding(12.dp),
                fontSize = 16.sp,
                fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
                color = if (isApplyEnabled) InRideColors.White else InRideColors.GreyIcon,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}
