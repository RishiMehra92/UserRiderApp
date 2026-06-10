package com.inride.client.presentation.adapters.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.res.stringResource
import com.inride.client.R

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.ui.draw.clip

/**
 * Composable for Timeout Dialog (ArrvingDriverActivity.java)
 * Shows timeout message when driver is not found
 */
@Composable
fun TimeoutDialog(
    message: String = stringResource(R.string.no_driver_nearby_try_again),
    onRetry: (() -> Unit)? = null,
    onConfirm: () -> Unit = {}
) {
    var isClicked by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(InRideColors.White)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Title
        PoppinsText(
            text = stringResource(R.string.oops),
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            color = InRideColors.Black,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp)
        )

        // Message
        PoppinsText(
            text = message,
            fontSize = 14.sp,
            color = InRideColors.Black,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp, bottom = 10.dp)
        )

        // Buttons
        if (onRetry != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp, bottom = 10.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                // Retry Button
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(45.dp)
                        .padding(end = 8.dp)
                        .background(
                            color = androidx.compose.ui.graphics.Color(0xFFF3F4F6),
                            shape = RoundedCornerShape(16.dp)
                        )
                        .clickable(enabled = !isClicked) {
                            if (!isClicked) {
                                isClicked = true
                                onRetry()
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    PoppinsText(
                        text = stringResource(R.string.retry),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = InRideColors.Black,
                        textAlign = TextAlign.Center
                    )
                }

                // OK Button
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(45.dp)
                        .padding(start = 8.dp)
                        .background(
                            color = InRideColors.DarkBlue, // or a suitable dark theme color
                            shape = RoundedCornerShape(16.dp)
                        )
                        .clickable(enabled = !isClicked) {
                            if (!isClicked) {
                                isClicked = true
                                onConfirm()
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    PoppinsText(
                        text = stringResource(R.string.button_ok),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = InRideColors.White,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            // Original Single OK Button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(35.dp)
                    .background(
                        color = InRideColors.RedNew,
                        shape = RoundedCornerShape(8.dp)
                    )
                    .clickable(enabled = !isClicked) {
                        if (!isClicked) {
                            isClicked = true
                            onConfirm()
                        }
                    }
                    .padding(horizontal = 25.dp, vertical = 5.dp),
                contentAlignment = Alignment.Center
            ) {
                PoppinsText(
                    text = stringResource(R.string.button_ok),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = InRideColors.White,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
