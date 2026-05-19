package com.inride.client.presentation.adapters.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.components.PoppinsText

/**
 * Composable for Fare Request Dialog (ArrvingDriverActivity.java)
 * Shows a bottom sheet for driver to request fare update
 */
@Composable
fun FareRequestDialog(
    onRequestClick: (String) -> Unit = {},
    onCancelClick: () -> Unit = {},
    isLoading: Boolean = false
) {
    val farePrice = remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = InRideColors.White,
                shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
            )
            .padding(horizontal = 10.dp, vertical = 10.dp)
    ) {
        // Handle bar
        Box(
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(top = 8.dp)
                .width(30.dp)
                .height(7.dp)
                .background(
                    color = InRideColors.GreyLight2,
                    shape = RoundedCornerShape(3.5.dp)
                )
        )

        // Title
        PoppinsText(
            text = stringResource(R.string.offer_your_fare),
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = InRideColors.Black,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp)
        )

        // Close button
        IconButton(
            onClick = onCancelClick,
            modifier = Modifier
                .align(Alignment.End)
                .padding(end = 8.dp, top = 0.dp)
                .size(24.dp)
        ) {
            Icon(
                painter = painterResource(id = R.drawable.dialog_cancel_ic),
                contentDescription = "Close",
                tint = InRideColors.Black
            )
        }

        // Price input
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 15.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            PoppinsText(
                text = "Rs.",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = InRideColors.Black,
                modifier = Modifier.padding(end = 3.dp)
            )

            BasicTextField(
                value = farePrice.value,
                onValueChange = { newValue ->
                    if (newValue.length <= 5 && newValue.all { it.isDigit() }) {
                        farePrice.value = newValue
                    }
                },
                modifier = Modifier.width(100.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                textStyle = androidx.compose.ui.text.TextStyle(
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = InRideColors.Black,
                    textAlign = TextAlign.Center
                ),
                decorationBox = { innerTextField ->
                    if (farePrice.value.isEmpty()) {
                        PoppinsText(
                            text = "0.00",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = InRideColors.GreyLight,
                            textAlign = TextAlign.Center
                        )
                    }
                    innerTextField()
                },
                maxLines = 1,
                singleLine = true
            )
        }

        // Divider
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(InRideColors.GreyLight)
                .padding(horizontal = 16.dp, vertical = 5.dp)
        )

        // Recommended text
        PoppinsText(
            text = "Recommended",
            fontSize = 14.sp,
            color = InRideColors.GreyText,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 15.dp, vertical = 10.dp)
        )

        PoppinsText(
            text = "Reason for change",
            fontSize = 14.sp,
            color = InRideColors.GreyText,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 15.dp, vertical = 3.dp)
        )

        // Request button
        if (!isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp)
                    .background(
                        color = InRideColors.BlueLight,
                        shape = RoundedCornerShape(8.dp)
                    )
                    .clickable { onRequestClick(farePrice.value) }
                    .padding(horizontal = 20.dp, vertical = 8.dp)
                    .padding(top = 20.dp),
                contentAlignment = Alignment.Center
            ) {
                PoppinsText(
                    text = "Request Now",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = InRideColors.White
                )
            }
        } else {
            // Loading button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp)
                    .background(
                        color = InRideColors.BlueLight,
                        shape = RoundedCornerShape(8.dp)
                    )
                    .padding(horizontal = 20.dp, vertical = 8.dp)
                    .padding(top = 20.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = InRideColors.White,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        // Back button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(55.dp)
                .background(
                    color = InRideColors.LightPink,
                    shape = RoundedCornerShape(8.dp)
                )
                .clickable { onCancelClick() }
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .padding(top = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            PoppinsText(
                text = "Back",
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = InRideColors.White
            )
        }
    }
}

