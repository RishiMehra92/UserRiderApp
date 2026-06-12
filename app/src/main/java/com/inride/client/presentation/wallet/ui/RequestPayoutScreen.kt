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

import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.R
import com.inride.client.presentation.components.CurrencyAmountInput
import com.inride.client.presentation.components.InRideRadioButton
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.components.PoppinsButton
import com.inride.client.presentation.components.PoppinsText
import com.inride.client.presentation.theme.rememberAutoFocusRequester
import com.inride.client.presentation.theme.noRippleClickable
import java.util.Locale

data class RequestPayoutUiState(
    val amount: String = "",
    val currency: String = "SAR",
    val walletBalance: String = "0",
    val selectedMethod: String = "",
    val isError: Boolean = false,
    val errorMessage: String = "",
    val isLoading: Boolean = false,
    val isNextEnabled: Boolean = false,
    val payoutNote: String = ""
)

@Composable
fun RequestPayoutScreen(
    uiState: RequestPayoutUiState,
    onBackClick: () -> Unit,
    onAmountChange: (String) -> Unit,
    onMethodSelect: (String) -> Unit,
    onNextClick: () -> Unit,
    onAddNoteClick: () -> Unit = {}
) {
    val focusManager = LocalFocusManager.current
    val focusRequester = rememberAutoFocusRequester()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .imePadding()
    ) {
        // Toolbar
        PayoutToolbar(
            walletBalance = uiState.walletBalance,
            currency = uiState.currency,
            onBackClick = onBackClick
        )

        // Scrollable content
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(25.dp))

            // Currency + Amount input row
            val isArabic = Locale.getDefault().language == "ar"

            // Currency + Amount centered as a single unit
            Box(modifier = Modifier.padding(
                start =  150.dp, //else 0.dp,
                end = if (isArabic) 150.dp else 0.dp
            )) {
                CurrencyAmountInput(
                    amount = uiState.amount,
                    currency = uiState.currency,
                    onAmountChange = onAmountChange,
                    modifier = Modifier.fillMaxWidth(),
                    currencyFontSize = 40.sp,
                    placeholder = "0",
                    currencyTopPadding = 0.dp,
                    onDone = {
                        focusManager.clearFocus()
                        onNextClick()
                    },
                    focusRequester = focusRequester

                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Error message
            if (uiState.isError && uiState.errorMessage.isNotEmpty()) {
                PoppinsText(
                    text = uiState.errorMessage,
                    fontSize = 14.sp,
                    color = InRideColors.Red,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 20.dp, top = 8.dp)
                )
            }else{
                Spacer(modifier = Modifier.height(10.dp))

                // Add Note — plain text, tappable
                PoppinsText(
                    text = if (uiState.payoutNote.isEmpty())
                        stringResource(R.string.add_notes)
                    else
                        uiState.payoutNote,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (uiState.payoutNote.isEmpty()) InRideColors.DarkBlue else Color(0xFF888888),
                    textAlign = TextAlign.Center,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onAddNoteClick() }
                        .padding(horizontal = 25.dp, vertical = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Withdraw method options
            FullWidthDivider()

            WithdrawMethodRow(
                label = stringResource(R.string.withdrawl_bank),
                isSelected = uiState.selectedMethod == "account",
                onClick = { onMethodSelect("account") }
            )

            FullWidthDivider()

            WithdrawMethodRow(
                label = stringResource(R.string.withdraw_by_stc_bank),
                isSelected = uiState.selectedMethod == "stcpay",
                onClick = { onMethodSelect("stcpay") }
            )

         //   FullWidthDivider()

            Spacer(modifier = Modifier.height(20.dp))
        }

        // Next Button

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

        PoppinsText(
            text = stringResource(R.string.withdrawl),
            fontWeight = FontWeight.SemiBold,
            fontSize = 20.sp,
            color = InRideColors.DarkBlue,
            modifier = Modifier.padding(start = 4.dp)
        )

        Spacer(modifier = Modifier.weight(1f))

        Row(verticalAlignment = Alignment.CenterVertically) {
            PoppinsText(
                text = stringResource(R.string.wallet_balance),
                fontSize = 12.sp,
                color = Color(0xFF888888)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                PoppinsText(
                    text = walletBalance,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = InRideColors.Red
                )
                Spacer(modifier = Modifier.width(4.dp))
                if (currency == "SAR") {
                    PoppinsText(
                        text = stringResource(R.string.sar),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = InRideColors.Red
                    )
                } else {
                    PoppinsText(
                        text = currency,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = InRideColors.Red
                    )
                }
            }
        }
    }
}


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
        PoppinsText(
            text = label,
            fontSize = 18.sp,
            maxLines = 1,
            modifier = Modifier.weight(1f)
        )

        InRideRadioButton(
            isSelected = isSelected,
            size = 25.dp
        )
    }
}

@Composable
private fun NextButton(
    isEnabled: Boolean,
    isLoading: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    PoppinsButton(
        text = stringResource(R.string.next),
        onClick = onClick,
        modifier = modifier,
        fontSize = 18.sp,
        isEnabled = isEnabled && !isLoading,
        isLoading = isLoading,
        disabledBackgroundColor = Color(0xFFE0E0E0),
        disabledTextColor = Color(0xFF888888)
    )
}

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
