package com.inride.client.presentation.wallet.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.rememberLottieComposition
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsFamily

// ─────────────────────────────────────────────────────────────
// UI State
// ─────────────────────────────────────────────────────────────

enum class PaymentScreenState {
    PROCESSING,
    SUCCESS,
    FAILED
}

data class PayUiState(
    val screenState: PaymentScreenState = PaymentScreenState.PROCESSING,
    val statusText: String = "",
    val paymentMessage: String = ""
)

// ─────────────────────────────────────────────────────────────
// Main Screen
// ─────────────────────────────────────────────────────────────

@Composable
fun PayScreen(
    uiState: PayUiState,
    onDoneClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        when (uiState.screenState) {
            PaymentScreenState.PROCESSING -> {
                // Loading / Processing
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = InRideColors.DarkBlue,
                        modifier = Modifier.size(55.dp)
                    )
                }
            }

            PaymentScreenState.SUCCESS -> {
                PaymentResultContent(
                    lottieRes = R.raw.payment_done,
                    statusText = uiState.statusText,
                    paymentMessage = uiState.paymentMessage,
                    onDoneClick = onDoneClick
                )
            }

            PaymentScreenState.FAILED -> {
                PaymentResultContent(
                    lottieRes = R.raw.fail_transaction,
                    statusText = uiState.statusText,
                    paymentMessage = uiState.paymentMessage,
                    onDoneClick = onDoneClick
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// Payment Result Content
// ─────────────────────────────────────────────────────────────

@Composable
private fun PaymentResultContent(
    lottieRes: Int,
    statusText: String,
    paymentMessage: String,
    onDoneClick: () -> Unit
) {
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(lottieRes))

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        // Center content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 80.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Status text
            Text(
                text = statusText,
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 20.sp,
                color = InRideColors.Black,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(15.dp))

            // Lottie animation
            LottieAnimation(
                composition = composition,
                iterations = LottieConstants.IterateForever,
                modifier = Modifier.size(200.dp)
            )

            Spacer(modifier = Modifier.height(15.dp))

            // Payment message
            Text(
                text = paymentMessage,
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 20.sp,
                color = InRideColors.Black,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 5.dp)
            )
        }

        // Done button at bottom
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 15.dp)
                .width(150.dp)
                .height(55.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(InRideColors.DarkBlue)
                .clickable { onDoneClick() },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Done",
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 16.sp,
                color = Color.White,
                textAlign = TextAlign.Center
            )
        }
    }
}
