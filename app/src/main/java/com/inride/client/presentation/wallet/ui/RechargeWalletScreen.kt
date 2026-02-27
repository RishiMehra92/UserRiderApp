package com.inride.client.presentation.wallet.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsButton
import com.inride.client.presentation.theme.PoppinsFamily
import com.inride.client.presentation.theme.rememberAutoFocusRequester
import com.inride.client.presentation.theme.noRippleClickable

// ─────────────────────────────────────────────────────────────
// UI State
// ─────────────────────────────────────────────────────────────

data class RechargeWalletUiState(
    val amountText: String = "",
    val currency: String = "SAR",
    val isCardPayment: Boolean = true,
    val phoneNumber: String = "",
    val countryCode: String = "",
    val showPhoneInput: Boolean = false,
    val amountError: String = "",
    val phoneError: String = "",
    val isPayEnabled: Boolean = false,
    val isLoading: Boolean = false
)

// ─────────────────────────────────────────────────────────────
// Main Screen
// ─────────────────────────────────────────────────────────────

@Composable
fun RechargeWalletScreen(
    uiState: RechargeWalletUiState,
    onBackClick: () -> Unit,
    onAmountChange: (String) -> Unit,
    onCardPaySelected: () -> Unit,
    onStcPaySelected: () -> Unit,
    onPhoneChange: (String) -> Unit,
    onClearPhone: () -> Unit,
    onPayClick: () -> Unit
) {
    val focusRequester = rememberAutoFocusRequester()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .imePadding()
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // ── Toolbar ──
            RechargeToolbar(onBackClick = onBackClick)

            // ── Scrollable Content ──
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            ) {
                // ── Amount Section ──
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Wrap currency + text field in a Column so underline matches their width
                    Column(
                        modifier = Modifier
                            .wrapContentWidth()
                            .widthIn(min = 100.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier
                                .wrapContentWidth()
                                .height(55.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Currency
                            Text(
                                text = uiState.currency,
                                fontFamily = PoppinsFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = InRideColors.Black
                            )

                            Spacer(modifier = Modifier.width(10.dp))

                            // Editable Amount — wraps to content width
                            BasicTextField(
                                value = uiState.amountText,
                                onValueChange = { newValue ->
                                    if (newValue.length <= 4 && newValue.all { it.isDigit() }) {
                                        onAmountChange(newValue)
                                    }
                                },
                                textStyle = TextStyle(
                                    fontFamily = PoppinsFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 40.sp,
                                    color = InRideColors.Black
                                ),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                cursorBrush = SolidColor(InRideColors.DarkBlue),
                                modifier = Modifier
                                    .wrapContentWidth()
                                    .focusRequester(focusRequester),
                                decorationBox = { innerTextField ->
                                    Box(contentAlignment = Alignment.CenterStart) {
                                        if (uiState.amountText.isEmpty()) {
                                            Text(
                                                text = "0.00",
                                                fontFamily = PoppinsFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 40.sp,
                                                color = Color(0xFFBBBBBB)
                                            )
                                        }
                                        innerTextField()
                                    }
                                }
                            )
                        }

                        // Underline — matches the width of the Row above
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(Color(0xFFE7E7E7))
                        )
                    }

                    // Amount error
                    AnimatedVisibility(visible = uiState.amountError.isNotEmpty()) {
                        Text(
                            text = uiState.amountError,
                            fontFamily = PoppinsFamily,
                            fontWeight = FontWeight.Normal,
                            fontSize = 13.sp,
                            color = Color(0xFFE00000),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 8.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // ── Grey Divider ──
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .background(Color(0xFFF2F2F2))
                )

                Spacer(modifier = Modifier.height(10.dp))

                // ── Add Funds From Header ──
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(R.drawable.add_fund),
                        contentDescription = "Add fund",
                        modifier = Modifier.size(25.dp)
                    )

                    Spacer(modifier = Modifier.width(10.dp))

                    Text(
                        text = stringResource(R.string.add_funds_from),
                        fontFamily = PoppinsFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = InRideColors.Black
                    )
                }

                // ── Pay with Card Option ──
                RechargePaymentRow(
                    iconRes = R.drawable.pay_with_card,
                    label = stringResource(R.string.pay_with_card),
                    isSelected = uiState.isCardPayment,
                    onClick = onCardPaySelected
                )

                // Divider
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(Color(0xFFEEEEEE))
                )

                // ── STC Pay Option ──
                RechargePaymentRow(
                    iconRes = R.drawable.stcpay,
                    label = "STC Pay",
                    isSelected = !uiState.isCardPayment,
                    onClick = onStcPaySelected
                )

                // Divider
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(Color(0xFFEEEEEE))
                )

                // ── Phone Number Input (STC only) ──
                AnimatedVisibility(visible = uiState.showPhoneInput) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 20.dp)
                    ) {
                        val borderColor = if (uiState.phoneError.isNotEmpty())
                            Color(0xFFE00000)
                        else
                            Color(0xFFDDDDDD)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(55.dp)
                                .border(1.dp, borderColor, RoundedCornerShape(8.dp))
                                .padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Country code
                            Text(
                                text = uiState.countryCode,
                                fontFamily = PoppinsFamily,
                                fontWeight = FontWeight.Normal,
                                fontSize = 18.sp,
                                color = InRideColors.Black
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            // Phone number input
                            BasicTextField(
                                value = uiState.phoneNumber,
                                onValueChange = { newValue ->
                                    if (newValue.length <= 13) {
                                        onPhoneChange(newValue)
                                    }
                                },
                                textStyle = TextStyle(
                                    fontFamily = PoppinsFamily,
                                    fontWeight = FontWeight.Normal,
                                    fontSize = 18.sp,
                                    color = InRideColors.Black
                                ),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                cursorBrush = SolidColor(InRideColors.DarkBlue),
                                modifier = Modifier.weight(1f)
                            )

                            // Clear button
                            if (uiState.phoneNumber.isNotEmpty()) {
                                Image(
                                    painter = painterResource(R.drawable.ic_cross_internal),
                                    contentDescription = "Clear",
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clickable { onClearPhone() }
                                )
                            }
                        }

                        // Phone error
                        AnimatedVisibility(visible = uiState.phoneError.isNotEmpty()) {
                            Text(
                                text = uiState.phoneError,
                                fontFamily = PoppinsFamily,
                                fontWeight = FontWeight.Normal,
                                fontSize = 14.sp,
                                color = Color(0xFFE00000),
                                modifier = Modifier.padding(top = 5.dp)
                            )
                        }
                    }
                }
            }

            // ── Pay Button ──
            PoppinsButton(
                text = stringResource(R.string.pay),
                onClick = onPayClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 25.dp)
                    .padding(bottom = 25.dp),
                fontWeight = FontWeight.Medium,
                isEnabled = uiState.isPayEnabled && !uiState.isLoading,
                isLoading = uiState.isLoading,
                disabledBackgroundColor = Color(0xFFCCCCCC)
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────
// Toolbar
// ─────────────────────────────────────────────────────────────

@Composable
private fun RechargeToolbar(onBackClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .background(Color.White)
            .noRippleClickable { onBackClick() }
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(20.dp)),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(R.drawable.ic_back_black_new),
                contentDescription = "Back",
                modifier = Modifier.size(20.dp)
            )
        }

        Text(
            text = stringResource(R.string.add_funds),
            fontFamily = PoppinsFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = InRideColors.Black,
            modifier = Modifier.padding(start = 4.dp)
        )
    }
}

// ─────────────────────────────────────────────────────────────
// Payment Method Row
// ─────────────────────────────────────────────────────────────

@Composable
private fun RechargePaymentRow(
    iconRes: Int,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(65.dp)
            .clickable { onClick() }
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(iconRes),
            contentDescription = label,
            modifier = Modifier.size(25.dp)
        )

        Spacer(modifier = Modifier.width(10.dp))

        Text(
            text = label,
            fontFamily = PoppinsFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 18.sp,
            color = InRideColors.Black,
            modifier = Modifier.weight(1f),
            maxLines = 1
        )

        Image(
            painter = painterResource(
                if (isSelected) R.drawable.cash_selected
                else R.drawable.un_cash_selected
            ),
            contentDescription = if (isSelected) "Selected" else "Not selected",
            modifier = Modifier
                .size(25.dp)
                .padding(end = 10.dp)
        )
    }
}
