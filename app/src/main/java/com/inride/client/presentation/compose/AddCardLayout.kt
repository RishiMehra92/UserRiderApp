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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsText

@Composable
fun AddCardLayout(
    onCardHolderChanged: (String) -> Unit = {},
    onCardNumberChanged: (String) -> Unit = {},
    onExpiryMonthChanged: (String) -> Unit = {},
    onExpiryYearChanged: (String) -> Unit = {},
    onCVVChanged: (String) -> Unit = {},
    onAddCardClick: () -> Unit = {}
) {
    var cardHolder by remember { mutableStateOf("") }
    var cardNumber by remember { mutableStateOf("") }
    var expiryMonth by remember { mutableStateOf("") }
    var expiryYear by remember { mutableStateOf("") }
    var cvv by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(InRideColors.White)
            .verticalScroll(rememberScrollState())
    ) {
        // Secure info section
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp, 20.dp, 10.dp, 0.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_lock),
                contentDescription = "Lock",
                modifier = Modifier.size(20.dp),
                tint = InRideColors.GreyIcon
            )
            PoppinsText(
                text = "Your payment info is stored securely",
                fontSize = 16.sp,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Normal,
                color = InRideColors.GreyIcon,
                modifier = Modifier.padding(start = 10.dp)
            )
        }

        // Card View
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp, 20.dp, 10.dp, 0.dp)
                .background(
                    color = InRideColors.GreyLight3,
                    shape = RoundedCornerShape(8.dp)
                )
                .padding(14.dp, 10.dp)
        ) {
            Column {
                // Card Holder
                PoppinsText(
                    text = "Card holder",
                    fontSize = 16.sp,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Normal,
                    color = InRideColors.GreyIcon
                )
                BasicTextField(
                    value = cardHolder,
                    onValueChange = {
                        cardHolder = it.take(20)
                        onCardHolderChanged(cardHolder)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(0.dp, 10.dp),
                    textStyle = androidx.compose.material3.MaterialTheme.typography.bodyMedium.copy(
                        color = InRideColors.Black
                    )
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(InRideColors.DarkBlue)
                )

                // Card Number
                PoppinsText(
                    text = "Card number",
                    fontSize = 16.sp,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Normal,
                    color = InRideColors.GreyIcon,
                    modifier = Modifier.padding(top = 10.dp)
                )
                BasicTextField(
                    value = cardNumber,
                    onValueChange = {
                        cardNumber = it.take(16).filter { c -> c.isDigit() }
                        onCardNumberChanged(cardNumber)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(0.dp, 10.dp),
                    textStyle = androidx.compose.material3.MaterialTheme.typography.bodyMedium.copy(
                        color = InRideColors.Black
                    ),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(InRideColors.DarkBlue)
                )

                // Expiry Date and CVV
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        PoppinsText(
                            text = "Expiry date",
                            fontSize = 16.sp,
                            fontWeight = androidx.compose.ui.text.font.FontWeight.Normal,
                            color = InRideColors.GreyIcon
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 10.dp)
                        ) {
                            BasicTextField(
                                value = expiryMonth,
                                onValueChange = {
                                    expiryMonth = it.take(2).filter { c -> c.isDigit() }
                                    onExpiryMonthChanged(expiryMonth)
                                },
                                modifier = Modifier.weight(1f),
                                textStyle = androidx.compose.material3.MaterialTheme.typography.bodyMedium.copy(
                                    color = InRideColors.Black
                                ),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                            )

                            PoppinsText(
                                text = "/",
                                fontSize = 16.sp,
                                fontWeight = androidx.compose.ui.text.font.FontWeight.Normal,
                                color = InRideColors.GreyIcon,
                                modifier = Modifier
                                    .weight(1.5f)
                                    .padding(horizontal = 5.dp)
                            )

                            BasicTextField(
                                value = expiryYear,
                                onValueChange = {
                                    expiryYear = it.take(2).filter { c -> c.isDigit() }
                                    onExpiryYearChanged(expiryYear)
                                },
                                modifier = Modifier.weight(1f),
                                textStyle = androidx.compose.material3.MaterialTheme.typography.bodyMedium.copy(
                                    color = InRideColors.Black
                                ),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(InRideColors.DarkBlue)
                        )
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 40.dp)
                    ) {
                        PoppinsText(
                            text = "CVV",
                            fontSize = 16.sp,
                            fontWeight = androidx.compose.ui.text.font.FontWeight.Normal,
                            color = InRideColors.GreyIcon
                        )

                        BasicTextField(
                            value = cvv,
                            onValueChange = {
                                cvv = it.take(3).filter { c -> c.isDigit() }
                                onCVVChanged(cvv)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 10.dp),
                            textStyle = androidx.compose.material3.MaterialTheme.typography.bodyMedium.copy(
                                color = InRideColors.Black
                            ),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            visualTransformation = PasswordVisualTransformation()
                        )

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(InRideColors.DarkBlue)
                        )
                    }
                }
            }
        }

        // Card logos
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp, 25.dp)
                .height(50.dp),
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_visa),
                contentDescription = "Visa",
                modifier = Modifier.size(40.dp, 35.dp),
                tint = InRideColors.Black
            )
            Icon(
                painter = painterResource(id = R.drawable.ic_master),
                contentDescription = "Mastercard",
                modifier = Modifier
                    .size(40.dp, 35.dp)
                    .padding(horizontal = 14.dp),
                tint = InRideColors.Black
            )
            Icon(
                painter = painterResource(id = R.drawable.ic_mada),
                contentDescription = "Mada",
                modifier = Modifier.size(40.dp, 35.dp),
                tint = InRideColors.Black
            )
        }

        // Verification note
        PoppinsText(
            text = "In order to verify your account we may charge your account with small amount that will be refunded.",
            fontSize = 16.sp,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Normal,
            color = InRideColors.GreyIcon,
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp, 40.dp, 10.dp, 0.dp),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )

        // Add Card button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp, 25.dp)
                .height(50.dp)
                .background(
                    color = InRideColors.BlueLight,
                    shape = RoundedCornerShape(8.dp)
                )
                .clickable { onAddCardClick() },
            contentAlignment = Alignment.Center
        ) {
            PoppinsText(
                text = "Add Card",
                fontSize = 16.sp,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Medium,
                color = InRideColors.White
            )
        }
    }
}
