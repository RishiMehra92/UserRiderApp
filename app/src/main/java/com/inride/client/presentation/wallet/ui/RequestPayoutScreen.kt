package com.inride.client.presentation.wallet.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsFamily

// ─────────────────────────────────────────────────────────────
// UI State
// ─────────────────────────────────────────────────────────────

data class RequestPayoutUiState(
    val amount: String = "",
    val currency: String = "SAR",
    val walletBalance: String = "0",
    val selectedMethod: String = "",   // "account" or "stcpay"
    val isError: Boolean = false,
    val errorMessage: String = "",
    val isLoading: Boolean = false,
    val isNextEnabled: Boolean = false,
    val payoutNote: String = ""
)

// ─────────────────────────────────────────────────────────────
// Main Screen
// ─────────────────────────────────────────────────────────────

@Composable
fun RequestPayoutScreen(
    uiState: RequestPayoutUiState,
    onBackClick: () -> Unit,
    onAmountChange: (String) -> Unit,
    onMethodSelect: (String) -> Unit,
    onNextClick: () -> Unit
) {
    val focusManager = LocalFocusManager.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .imePadding()
    ) {
        // ── Toolbar ──
        PayoutToolbar(
            walletBalance = uiState.walletBalance,
            currency = uiState.currency,
            onBackClick = onBackClick
        )

        // ── Scrollable content ──
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(25.dp))

            // "Enter Amount" heading
            Text(
                text = stringResource(R.string.enter_amount),
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 20.sp,
                color = InRideColors.Black,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Currency + Amount input row
            AmountInputSection(
                amount = uiState.amount,
                currency = uiState.currency,
                onAmountChange = onAmountChange,
                onDone = {
                    focusManager.clearFocus()
                    onNextClick()
                }
            )

            // Divider under amount
            Box(
                modifier = Modifier
                    .width(200.dp)
                    .height(1.dp)
                    .background(Color(0xFFE7E7E7))
            )

            // Error message
            if (uiState.isError && uiState.errorMessage.isNotEmpty()) {
                Text(
                    text = uiState.errorMessage,
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 14.sp,
                    color = InRideColors.Red,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 20.dp, top = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(15.dp))

            // Note text
            if (uiState.payoutNote.isNotEmpty()) {
                Text(
                    text = uiState.payoutNote,
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 14.sp,
                    color = Color(0xFF888888),
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 30.dp)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // ── Withdraw method options ──
            FullWidthDivider()

            WithdrawMethodRow(
                label = stringResource(R.string.withdrawl_bank),
                isSelected = uiState.selectedMethod == "account",
                onClick = { onMethodSelect("account") }
            )

            FullWidthDivider()

            WithdrawMethodRow(
                label = stringResource(R.string.payout_by_stc_bank),
                isSelected = uiState.selectedMethod == "stcpay",
                onClick = { onMethodSelect("stcpay") }
            )

            FullWidthDivider()

            Spacer(modifier = Modifier.height(20.dp))
        }

        // ── Next Button ──
        NextButton(
            isEnabled = uiState.isNextEnabled,
            isLoading = uiState.isLoading,
            onClick = onNextClick,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 25.dp, vertical = 20.dp)
        )
    }
}

// ─────────────────────────────────────────────────────────────
// Toolbar: Back + "Withdraw" + "Wallet balance X.X ₹"
// ─────────────────────────────────────────────────────────────

@Composable
private fun PayoutToolbar(
    walletBalance: String,
    currency: String,
    onBackClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .background(Color.White)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Back button
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(20.dp))
                .clickable { onBackClick() },
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(R.drawable.ic_back_black_new),
                contentDescription = "Back",
                modifier = Modifier.size(20.dp)
            )
        }

        // Title
        Text(
            text = stringResource(R.string.withdrawl),
            fontFamily = PoppinsFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = InRideColors.Black,
            modifier = Modifier.padding(start = 4.dp)
        )

        Spacer(modifier = Modifier.weight(1f))

        // Wallet balance label on the right
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.wallet_balance),
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 12.sp,
                color = Color(0xFF888888)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "$walletBalance $currency",
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = InRideColors.Red
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────
// Amount Input: "SAR" label + large editable amount
// ─────────────────────────────────────────────────────────────

@Composable
private fun AmountInputSection(
    amount: String,
    currency: String,
    onAmountChange: (String) -> Unit,
    onDone: () -> Unit
) {
    Row(
        modifier = Modifier
            .padding(horizontal = 20.dp)
            .padding(bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Currency label
        Text(
            text = currency,
            fontFamily = PoppinsFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = Color(0xFF888888),
            modifier = Modifier.padding(end = 10.dp, top = 8.dp)
        )

        // Amount input
        Box(contentAlignment = Alignment.CenterStart) {
            if (amount.isEmpty()) {
                Text(
                    text = "00",
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 40.sp,
                    color = Color(0xFFCCCCCC)
                )
            }

            BasicTextField(
                value = amount,
                onValueChange = onAmountChange,
                singleLine = true,
                textStyle = TextStyle(
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 40.sp,
                    color = InRideColors.Black
                ),
                cursorBrush = SolidColor(InRideColors.DarkBlue),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = { onDone() }
                ),
                modifier = Modifier.width(120.dp)
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────
// Withdraw Method Row: label + radio icon
// ─────────────────────────────────────────────────────────────

@Composable
private fun WithdrawMethodRow(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
            .clickable { onClick() }
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontFamily = PoppinsFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 18.sp,
            color = InRideColors.Black,
            maxLines = 1,
            modifier = Modifier.weight(1f)
        )

        Image(
            painter = painterResource(
                id = if (isSelected) R.drawable.ic_selected_radio
                else R.drawable.ic_radio_button
            ),
            contentDescription = "Radio",
            modifier = Modifier.size(25.dp)
        )
    }
}

// ─────────────────────────────────────────────────────────────
// Next Button
// ─────────────────────────────────────────────────────────────

@Composable
private fun NextButton(
    isEnabled: Boolean,
    isLoading: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = if (isEnabled) InRideColors.DarkBlue else Color(0xFFE0E0E0)
    val textColor = if (isEnabled) Color.White else Color(0xFF888888)

    Box(
        modifier = modifier
            .height(55.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(bgColor)
            .clickable(enabled = isEnabled && !isLoading) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                color = Color.White,
                strokeWidth = 2.dp,
                modifier = Modifier.size(24.dp)
            )
        } else {
            Text(
                text = stringResource(R.string.next),
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = textColor,
                textAlign = TextAlign.Center
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────
// Divider
// ─────────────────────────────────────────────────────────────

@Composable
private fun FullWidthDivider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 15.dp)
            .height(1.dp)
            .background(Color(0xFFE7E7E7))
    )
}
