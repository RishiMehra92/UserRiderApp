package com.inride.client.presentation.home.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.components.PoppinsButton
import com.inride.client.presentation.components.PoppinsText

@Composable
fun OutstandingBalanceDialog(
    amount: String,
    currency: String,
    onPayNow: () -> Unit,
    onCancel: () -> Unit
) {
    Dialog(
        onDismissRequest = onCancel,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = true
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.5f))
                .clickable(enabled = false) { } // Prevent clicks through to background
        ) {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .width(320.dp)
                    .background(Color.White, shape = RoundedCornerShape(16.dp))
                    .padding(24.dp),
                horizontalAlignment = Alignment.Start
            ) {
                PoppinsText(
                    text = stringResource(R.string.outstanding_title),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                    lineHeight = 28.sp,
                    textAlign = TextAlign.Start
                )

                Spacer(modifier = Modifier.height(16.dp))

                PoppinsText(
                    text = stringResource(R.string.outstanding_amount_label),
                    fontSize = 14.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Start
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Start
                ) {
                    val cleanAmount = amount.replace("-", "").replace(currency, "").trim()
                    
                    if (currency.isNotEmpty()) {
                        PoppinsText(
                            text = currency,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    
                    PoppinsText(
                        text = cleanAmount,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                PoppinsText(
                    text = stringResource(R.string.outstanding_description),
                    fontSize = 14.sp,
                    color = Color.DarkGray,
                    lineHeight = 20.sp,
                    textAlign = TextAlign.Start
                )

                Spacer(modifier = Modifier.height(32.dp))

                // Pay Now Button
                PoppinsButton(
                    text = stringResource(R.string.pay_now),
                    onClick = onPayNow,
                    backgroundColor = InRideColors.DarkBlue,
                    textColor = Color.White,
                    cornerRadius = 28.dp,
                    height = 50.dp,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Cancel Button
                PoppinsButton(
                    text = stringResource(R.string.cancel),
                    onClick = onCancel,
                    backgroundColor = Color.White,
                    textColor = InRideColors.Black,
                    borderColor = Color(0xFFE0E0E0),
                    cornerRadius = 28.dp,
                    height = 50.dp,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
