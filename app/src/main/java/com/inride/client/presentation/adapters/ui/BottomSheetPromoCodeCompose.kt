package com.inride.client.presentation.adapters.ui

import android.content.Context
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.components.PoppinsText

class BottomSheetPromoCodeCompose(
    private val context: Context
) {
    private var onBackClick: () -> Unit = {}
    private var onSubmitClick: (promoCode: String) -> Unit = { }

    fun setCallbacks(
        onBack: () -> Unit,
        onSubmit: (String) -> Unit
    ) {
        this.onBackClick = onBack
        this.onSubmitClick = onSubmit
    }

    @Composable
    fun BottomSheetPromoCodeContent() {
        val promoCodeState = remember { mutableStateOf(TextFieldValue("")) }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(InRideColors.White)
                .padding(16.dp)
        ) {
            // Header row with title and close button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp)
                    .height(40.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PoppinsText(
                    text = "Enter Promo Code",
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 15.dp, end = 15.dp),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = InRideColors.Black
                )

                Icon(
                    painter = painterResource(id = R.drawable.cross_button),
                    contentDescription = "Close",
                    modifier = Modifier
                        .size(20.dp)
                        .clickable { onBackClick() },
                    tint = InRideColors.Black
                )
            }

            // Promo code input field
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp)
                    .padding(6.dp, 20.dp)
                    .background(
                        color = Color(0xFFFAFAFA),
                        shape = RoundedCornerShape(8.dp)
                    )
                    .padding(start = 15.dp, end = 33.dp)
            ) {
                BasicTextField(
                    value = promoCodeState.value,
                    onValueChange = { promoCodeState.value = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.CenterStart),
                    singleLine = true,
                    decorationBox = { innerTextField ->
                        if (promoCodeState.value.text.isEmpty()) {
                            PoppinsText(
                                text = "Enter Promo Code",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF888888)
                            )
                        }
                        innerTextField()
                    }
                )

                // Clear button
                if (promoCodeState.value.text.isNotEmpty()) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_cross_internal),
                        contentDescription = "Clear",
                        modifier = Modifier
                            .size(18.dp)
                            .align(Alignment.CenterEnd)
                            .padding(end = 10.dp)
                            .clickable { promoCodeState.value = TextFieldValue("") },
                        tint = InRideColors.Black
                    )
                }
            }

            // Submit button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp)
                    .padding(20.dp, 13.dp)
                    .background(
                        color = InRideColors.BlueLight,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .clickable {
                        onSubmitClick(promoCodeState.value.text)
                    },
                contentAlignment = Alignment.Center
            ) {
                PoppinsText(
                    text = "Submit",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = InRideColors.White
                )
            }
        }
    }
}
