package com.inride.client.presentation.wallet.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.components.PoppinsText

// ─────────────────────────────────────────────────────────────
// UI State
// ─────────────────────────────────────────────────────────────

data class MoneyTransferSuccessUiState(
    val message: String = ""
)

// ─────────────────────────────────────────────────────────────
// Main Screen
// ─────────────────────────────────────────────────────────────

@Composable
fun MoneyTransferSuccessScreen(
    uiState: MoneyTransferSuccessUiState,
    onBackToHomeClick: () -> Unit,
    onNewRequestClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // ── Center Content ──
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
                .padding(bottom = 80.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Success checkmark image
            Image(
                painter = painterResource(R.drawable.roket),
                contentDescription = "Success",
                modifier = Modifier.size(150.dp)
            )

            Spacer(modifier = Modifier.height(50.dp))

            // "Success!" text
            PoppinsText(
                text = stringResource(R.string.success),
                fontWeight = FontWeight.Medium,
                fontSize = 18.sp,
                color = InRideColors.Green,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Message text
            PoppinsText(
                text = uiState.message,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                color = InRideColors.GreyText,
                textAlign = TextAlign.Center
            )
        }

        // ── Bottom Buttons ──
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(horizontal = 10.dp)
                .padding(bottom = 10.dp, top = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Back to Home button (outlined)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(35.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .border(1.dp, InRideColors.Black, RoundedCornerShape(18.dp))
                    .background(Color.White)
                    .clickable { onBackToHomeClick() },
                contentAlignment = Alignment.Center
            ) {
                PoppinsText(
                    text = stringResource(R.string.back_to_home),
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = InRideColors.Black,
                    textAlign = TextAlign.Center
                )
            }

            // New Request button (filled)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(35.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(InRideColors.DarkBlue)
                    .clickable { onNewRequestClick() },
                contentAlignment = Alignment.Center
            ) {
                PoppinsText(
                    text = stringResource(R.string.new_request),
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
