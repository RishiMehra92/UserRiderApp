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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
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
import com.inride.client.presentation.theme.PoppinsButton
import com.inride.client.presentation.theme.PoppinsText
import com.inride.client.presentation.theme.noRippleClickable
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import com.inride.client.presentation.theme.PoppinsFamily
import com.inride.client.presentation.components.CountryState
import com.inride.client.presentation.components.PhoneInputSection
 
// ─────────────────────────────────────────────────────────────
// UI State
// ─────────────────────────────────────────────────────────────

data class AddDifferenceWalletUiState(
    val amount: String = "",
    val currency: String = "SAR",
    val isCardPay: Boolean = true,
    val phoneNumber: String = "",
    val countryState: CountryState = CountryState(),
    val showPhoneInput: Boolean = false,
    val phoneError: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String = ""
)

// ─────────────────────────────────────────────────────────────
// Main Screen
// ─────────────────────────────────────────────────────────────

@Composable
fun AddDifferenceWalletScreen(
    uiState: AddDifferenceWalletUiState,
    onBackClick: () -> Unit,
    onCardPaySelected: () -> Unit,
    onStcPaySelected: () -> Unit,
    onPhoneChange: (String) -> Unit,
    onClearPhone: () -> Unit,
    onCountryCodeClick: () -> Unit,
    onPayClick: () -> Unit
) {
    val phoneFocusRequester = androidx.compose.runtime.remember { androidx.compose.ui.focus.FocusRequester() }

    // Auto-focus phone field when STC Pay is selected
    androidx.compose.runtime.LaunchedEffect(uiState.isCardPay) {
        if (!uiState.isCardPay) {
            phoneFocusRequester.requestFocus()
        }
    }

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
            DifferenceToolbar(onBackClick = onBackClick)

            // ── Scrollable Content ──
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(androidx.compose.foundation.rememberScrollState())
             ) {
                // ── Amount Section ──
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(55.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Center
                ) {
                    // Currency
                    PoppinsText(
                        text = uiState.currency,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )

                    Spacer(modifier = Modifier.width(10.dp))

                    // Fixed Amount (non-editable)
                    PoppinsText(
                        text = uiState.amount,
                        fontWeight = FontWeight.Bold,
                        fontSize = 40.sp
                    )
                }

                // Underline
                Box(
                    modifier = Modifier
                        .width(200.dp)
                        .height(1.dp)
                        .background(Color(0xFFE7E7E7))
                )

                // Wallet balance low warning
                if (uiState.errorMessage.isNotEmpty()) {
                    PoppinsText(
                        text = uiState.errorMessage,
                        fontSize = 13.sp,
                        color = Color(0xFFE00000),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 8.dp)
                    )
                }
            }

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
                    painter = painterResource(R.drawable.add_fund_new),
                    contentDescription = "Add fund",
                    modifier = Modifier.size(25.dp)
                )

                Spacer(modifier = Modifier.width(10.dp))

                PoppinsText(
                    text = stringResource(R.string.add_funds_from),
                    fontWeight = FontWeight.Bold,

                )
            }

            // ── Pay with Card Option ──
            PaymentMethodRow(
                iconRes = R.drawable.pay_with_card,
                label = stringResource(R.string.pay_with_card),
                isSelected = uiState.isCardPay,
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
            PaymentMethodRow(
                iconRes = R.drawable.stcpay,
                label = "STC Pay",
                isSelected = !uiState.isCardPay,
                onClick = onStcPaySelected
            )

            // ── Phone Number Input (STC only) ──

            // ── STC Pay Mobile Input Area ──
            AnimatedVisibility(visible = uiState.showPhoneInput) {
                PhoneInputSection(
                    phoneNumber = uiState.phoneNumber,
                    countryState = uiState.countryState,
                    isError = uiState.phoneError.isNotEmpty(),
                    onPhoneChange = onPhoneChange,
                    onClearPhone = onClearPhone,
                    onCountryCodeClick = onCountryCodeClick,
                    focusRequester = phoneFocusRequester,
                    onDone = onPayClick
                )
            }

            // Divider
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(Color(0xFFEEEEEE))
            )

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
                isEnabled = !uiState.isLoading,
                isLoading = uiState.isLoading
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────
// Toolbar
// ─────────────────────────────────────────────────────────────

@Composable
private fun DifferenceToolbar(onBackClick: () -> Unit) {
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
                modifier = Modifier.size(24.dp)
            )
        }

        PoppinsText(
            text = stringResource(R.string.add_funds),
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = InRideColors.DarkBlue,
            modifier = Modifier.padding(start = 4.dp)
        )
    }
}

// ─────────────────────────────────────────────────────────────
// Payment Method Row
// ─────────────────────────────────────────────────────────────

@Composable
private fun PaymentMethodRow(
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

        PoppinsText(
            text = label,
            modifier = Modifier.weight(1f),
            maxLines = 1
        )

        com.inride.client.presentation.components.InRideRadioButton(
            isSelected = isSelected,
            onClick = { }
        )
    }
}

