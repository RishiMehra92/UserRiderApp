package com.inride.client.presentation.wallet

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsFamily

// ─────────────────────────────────────────────────────────────
// UI State
// ─────────────────────────────────────────────────────────────

data class WalletBalanceUiState(
    val walletBalance: String = "0",
    val currency: String = "",
    val isWalletEnabled: Boolean = true,
    val isWalletPaymentOn: Boolean = false,
    val isLoading: Boolean = false,
    val walletAmountLabel: String = ""
)

// ─────────────────────────────────────────────────────────────
// Main Screen
// ─────────────────────────────────────────────────────────────

@Composable
fun WalletBalanceScreen(
    uiState: WalletBalanceUiState,
    onBackClick: () -> Unit,
    onSeeTransactionsClick: () -> Unit,
    onAddFundsClick: () -> Unit,
    onCashPaymentClick: () -> Unit,
    onWalletToggle: (Boolean) -> Unit,
    onAddCardClick: () -> Unit,
    onWithdrawalRequestClick: () -> Unit,
    onWithdrawalHistoryClick: () -> Unit,
    onSendCreditsClick: () -> Unit,
    onRequestCreditsClick: () -> Unit,
    onTransferHistoryClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // ── Toolbar ──
            ToolbarRow(
                title = stringResource(R.string.payments),
                onBackClick = onBackClick
            )

            // ── Scrollable content ──
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 20.dp)
            ) {
                // ── Wallet Balance Card ──
                WalletBalanceCard(
                    balance = uiState.walletBalance,
                    currency = uiState.currency
                )

                Spacer(modifier = Modifier.height(15.dp))

                // ── See Transactions ──
                Text(
                    text = stringResource(R.string.see_transactions),
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 18.sp,
                    color = InRideColors.DarkBlue,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSeeTransactionsClick() }
                        .padding(vertical = 2.dp)
                )

                Spacer(modifier = Modifier.height(15.dp))
                SectionDividerThick()
                Spacer(modifier = Modifier.height(15.dp))

                // ── Payment Methods Section ──
                SectionHeader(text = stringResource(R.string.payment_methods))

                Spacer(modifier = Modifier.height(15.dp))

                // Add Funds row
                if (uiState.isWalletEnabled) {
                    MenuRow(
                        iconRes = R.drawable.icon_cash,
                        label = stringResource(R.string.add_funds),
                        onClick = onAddFundsClick
                    )

                    LineDivider()
                }

                // Cash Payment row
                CashPaymentRow(
                    isSelected = !uiState.isWalletPaymentOn,
                    onClick = onCashPaymentClick
                )

                if (uiState.isWalletEnabled) {
                    LineDivider()

                    // Wallet Payment row with switch
                    WalletPaymentRow(
                        isOn = uiState.isWalletPaymentOn,
                        walletAmountLabel = uiState.walletAmountLabel,
                        onToggle = onWalletToggle
                    )
                }

                Spacer(modifier = Modifier.height(15.dp))
                SectionDividerThick()
                Spacer(modifier = Modifier.height(15.dp))

                // ── Withdrawal Request Section ──
                SectionHeader(text = stringResource(R.string.withdrawl_request))

                Spacer(modifier = Modifier.height(15.dp))

                MenuRow(
                    iconRes = R.drawable.requestwithdraw,
                    label = stringResource(R.string.withdrawl_request),
                    onClick = onWithdrawalRequestClick
                )

                LineDivider()

                MenuRow(
                    iconRes = R.drawable.transferhistory,
                    label = stringResource(R.string.withdrawal_history),
                    onClick = onWithdrawalHistoryClick
                )

                LineDivider()

                Spacer(modifier = Modifier.height(15.dp))
                SectionDividerThick()
                Spacer(modifier = Modifier.height(15.dp))

                // ── Transfer Someone Section ──
                SectionHeader(text = stringResource(R.string.transfer_someone))

                Spacer(modifier = Modifier.height(15.dp))

                MenuRow(
                    iconRes = R.drawable.sent,
                    label = stringResource(R.string.send_credits),
                    onClick = onSendCreditsClick
                )

                LineDivider()

                MenuRow(
                    iconRes = R.drawable.requestcredit,
                    label = stringResource(R.string.request_credits),
                    onClick = onRequestCreditsClick
                )

                LineDivider()

                MenuRow(
                    iconRes = R.drawable.transferhistory,
                    label = stringResource(R.string.transfer_history),
                    onClick = onTransferHistoryClick
                )

                Spacer(modifier = Modifier.height(20.dp))
            }
        }

        // ── Loading overlay ──
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = InRideColors.DarkBlue)
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// Toolbar
// ─────────────────────────────────────────────────────────────

@Composable
private fun ToolbarRow(title: String, onBackClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .background(Color.White)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clickable { onBackClick() },
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_back_black_new),
                contentDescription = "Back",
                modifier = Modifier.size(20.dp)
            )
        }

        Text(
            text = title,
            fontFamily = PoppinsFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = InRideColors.Black,
            modifier = Modifier.padding(start = 8.dp)
        )
    }
}

// ─────────────────────────────────────────────────────────────
// Wallet Balance Card
// ─────────────────────────────────────────────────────────────

@Composable
private fun WalletBalanceCard(balance: String, currency: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF9FAFB))
    ) {
        Column(
            modifier = Modifier.padding(
                start = 10.dp, end = 10.dp, top = 10.dp, bottom = 10.dp
            )
        ) {
            Text(
                text = stringResource(R.string.wallet_balance),
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 18.sp,
                color = InRideColors.Black
            )

            Spacer(modifier = Modifier.height(5.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = balance,
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    color = InRideColors.Black
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = currency,
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    color = InRideColors.Black
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// Menu Row (icon + label + arrow)
// ─────────────────────────────────────────────────────────────

@Composable
private fun MenuRow(
    iconRes: Int,
    label: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(40.dp)
            .clickable { onClick() },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(id = iconRes),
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
            maxLines = 1,
            modifier = Modifier.weight(1f)
        )

        Image(
            painter = painterResource(id = R.drawable.baseline_keyboard_arrow_right_24),
            contentDescription = "Arrow",
            modifier = Modifier.size(30.dp)
        )
    }
}

// ─────────────────────────────────────────────────────────────
// Cash Payment Row (icon + label + radio icon)
// ─────────────────────────────────────────────────────────────

@Composable
private fun CashPaymentRow(
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(40.dp)
            .clickable { onClick() },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(id = R.drawable.icon_cash),
            contentDescription = "Cash",
            modifier = Modifier.size(25.dp),
            colorFilter = ColorFilter.tint(Color.Unspecified)
        )

        Spacer(modifier = Modifier.width(10.dp))

        Text(
            text = stringResource(R.string.cash_payment),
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
            modifier = Modifier.size(30.dp)
        )
    }
}

// ─────────────────────────────────────────────────────────────
// Wallet Payment Row (icon + label + switch + amount subtitle)
// ─────────────────────────────────────────────────────────────

@Composable
private fun WalletPaymentRow(
    isOn: Boolean,
    walletAmountLabel: String,
    onToggle: (Boolean) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = R.drawable.wallet_icon_new),
                contentDescription = "Wallet",
                modifier = Modifier.size(25.dp),
                colorFilter = ColorFilter.tint(Color.Unspecified)
            )

            Spacer(modifier = Modifier.width(10.dp))

            Text(
                text = stringResource(R.string.wallet_payment),
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 18.sp,
                color = InRideColors.Black,
                maxLines = 1,
                modifier = Modifier.weight(1f)
            )

            Switch(
                checked = isOn,
                onCheckedChange = { onToggle(it) },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = InRideColors.DarkBlue,
                    uncheckedThumbColor = Color.White,
                    uncheckedTrackColor = Color(0xFFCCCCCC)
                )
            )
        }

        // Wallet amount subtitle
        if (walletAmountLabel.isNotEmpty()) {
            Row(modifier = Modifier.padding(start = 35.dp)) {
                Text(
                    text = stringResource(R.string.your_wallet_payment),
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 11.sp,
                    color = Color(0xFF888888)
                )
                Text(
                    text = walletAmountLabel,
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 11.sp,
                    color = Color(0xFF888888)
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// Section Header
// ─────────────────────────────────────────────────────────────

@Composable
private fun SectionHeader(text: String) {
    Text(
        text = text,
        fontFamily = PoppinsFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        color = InRideColors.Black,
        modifier = Modifier.padding(vertical = 2.dp)
    )
}

// ─────────────────────────────────────────────────────────────
// Dividers
// ─────────────────────────────────────────────────────────────

@Composable
private fun LineDivider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
            .height(1.dp)
            .background(Color(0xFFE0E0E0))
    )
}

@Composable
private fun SectionDividerThick() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(7.dp)
            .background(Color(0xFFF5F5F5))
    )
}
