package com.inride.client.presentation.adapters

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsText

class OfferFareBottomSheetCompose(
    private val context: Context
) {
    private var onConfirmClick: (String) -> Unit = {}
    private var onCancelClick: () -> Unit = {}

    fun setCallbacks(onConfirm: (String) -> Unit, onCancel: () -> Unit) {
        this.onConfirmClick = onConfirm
        this.onCancelClick = onCancel
    }

    @Composable
    fun OfferFareBottomSheet() {
        val offerPrice = remember { mutableStateOf("") }
        val isLoading = remember { mutableStateOf(false) }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(InRideColors.White)
                .padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            // Header bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .background(
                        color = Color(0xFFD9D9D9),
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(3.5.dp)
                    )
                    .align(Alignment.CenterHorizontally)
                    .padding(bottom = 10.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween
            ) {
                PoppinsText(
                    text = "Offer your fare",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = InRideColors.Black
                )

                IconButton(
                    onClick = { onCancelClick() },
                    modifier = Modifier.padding(end = 0.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.dialog_cancel_ic),
                        contentDescription = "Cancel",
                        tint = InRideColors.Black,
                        modifier = Modifier
                    )
                }
            }

            // Price input
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 15.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Center
            ) {
                PoppinsText(
                    text = "Rs.",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = InRideColors.Black
                )

                BasicTextField(
                    value = offerPrice.value,
                    onValueChange = { newValue ->
                        if (newValue.length <= 5 && newValue.all { it.isDigit() || it == '.' }) {
                            offerPrice.value = newValue
                        }
                    },
                    modifier = Modifier
                        .padding(start = 3.dp)
                        .width(100.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    textStyle = androidx.compose.ui.text.TextStyle(
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = InRideColors.Black,
                        textAlign = TextAlign.Center
                    ),
                    decorationBox = { innerTextField ->
                        Box {
                            if (offerPrice.value.isEmpty()) {
                                PoppinsText(
                                    text = "0.00",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFD9D9D9),
                                    textAlign = TextAlign.Center
                                )
                            }
                            innerTextField()
                        }
                    }
                )
            }

            // Divider
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .padding(horizontal = 16.dp, vertical = 5.dp)
                    .background(Color(0xFFD9D9D9))
            )

            // Info messages
            PoppinsText(
                text = "Recommended fare for this ride",
                fontSize = 14.sp,
                fontWeight = FontWeight.Normal,
                color = Color(0xFF6B6B6B),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp)
            )

            PoppinsText(
                text = "You can offer lower fare to get accepted faster",
                fontSize = 14.sp,
                fontWeight = FontWeight.Normal,
                color = Color(0xFF6B6B6B),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 3.dp)
            )

            // Buttons
            if (!isLoading.value) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(55.dp)
                        .background(
                            color = InRideColors.BlueLight,
                            shape = androidx.compose.foundation.shape.RoundedCornerShape(20.dp)
                        )
                        .padding(vertical = 20.dp)
                        .padding(top = 20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    androidx.compose.foundation.clickable {
                        if (offerPrice.value.isNotEmpty()) {
                            onConfirmClick(offerPrice.value)
                        }
                    }
                    PoppinsText(
                        text = "Request Now",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = InRideColors.White
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(55.dp)
                        .background(
                            color = InRideColors.BlueLight,
                            shape = androidx.compose.foundation.shape.RoundedCornerShape(20.dp)
                        )
                        .padding(vertical = 20.dp)
                        .padding(top = 20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    PoppinsText(
                        text = "Loading...",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = InRideColors.White
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp)
                    .background(
                        color = Color(0xFFE0E0E0),
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(20.dp)
                    )
                    .padding(vertical = 20.dp)
                    .padding(top = 20.dp),
                contentAlignment = Alignment.Center
            ) {
                androidx.compose.foundation.clickable {
                    onCancelClick()
                }
                PoppinsText(
                    text = "Back",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = InRideColors.Black
                )
            }
        }
    }
}

@Composable
private fun Box.width(width: androidx.compose.ui.unit.Dp): Modifier {
    return Modifier.width(width)
}

private fun Modifier.width(width: androidx.compose.ui.unit.Dp): Modifier {
    return this.then(
        Modifier.width(width)
    )
}
