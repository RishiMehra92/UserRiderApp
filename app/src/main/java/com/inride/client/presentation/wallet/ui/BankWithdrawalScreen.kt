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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsFamily

// ─────────────────────────────────────────────────────────────
// UI State
// ─────────────────────────────────────────────────────────────

data class BankItem(
    val id: String,
    val name: String
)

data class BankWithdrawalUiState(
    val bankList: List<BankItem> = emptyList(),
    val selectedBank: BankItem? = null,
    val ibanNumber: String = "",
    val isDropdownOpen: Boolean = false,
    val isLoading: Boolean = false,
    val isBankListLoading: Boolean = false,
    val amount: String = "",
    val errorMessage: String = "",
    val requestIbanFocus: Boolean = false
)

// ─────────────────────────────────────────────────────────────
// Main Screen
// ─────────────────────────────────────────────────────────────

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun BankWithdrawalScreen(
    uiState: BankWithdrawalUiState,
    onBackClick: () -> Unit,
    onBankDropdownToggle: () -> Unit,
    onBankSelect: (BankItem) -> Unit,
    onIbanChange: (String) -> Unit,
    onIbanClear: () -> Unit,
    onSubmitClick: () -> Unit
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val ibanFocusRequester = FocusRequester()

    // When bank is selected, focus IBAN field and show keyboard
    LaunchedEffect(uiState.requestIbanFocus) {
        if (uiState.requestIbanFocus) {
            ibanFocusRequester.requestFocus()
            keyboardController?.show()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .imePadding()
    ) {
        // ── Toolbar ──
        BankWithdrawalToolbar(onBackClick = onBackClick)

        // ── Content ──
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(25.dp))

            // "Select Bank" label
            Text(
                text = stringResource(R.string.select_bank),
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
                color = InRideColors.Black
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Bank dropdown
            BankDropdown(
                selectedBank = uiState.selectedBank,
                isOpen = uiState.isDropdownOpen,
                bankList = uiState.bankList,
                isBankListLoading = uiState.isBankListLoading,
                onToggle = {
                    // Hide keyboard when opening the dropdown
                    keyboardController?.hide()
                    focusManager.clearFocus()
                    onBankDropdownToggle()
                },
                onSelect = onBankSelect
            )

            Spacer(modifier = Modifier.height(25.dp))

            // "Enter IBAN Number" label
            Text(
                text = stringResource(R.string.enter_iban_number),
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
                color = InRideColors.Black
            )

            Spacer(modifier = Modifier.height(10.dp))

            // IBAN input field
            IbanInputField(
                ibanNumber = uiState.ibanNumber,
                onIbanChange = onIbanChange,
                onClear = onIbanClear,
                focusRequester = ibanFocusRequester
            )

            // Error message
            if (uiState.errorMessage.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = uiState.errorMessage,
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 13.sp,
                    color = InRideColors.Red
                )
            }

            Spacer(modifier = Modifier.height(30.dp))
        }

        // ── Submit Button ──
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 25.dp, vertical = 20.dp)
                .height(55.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(InRideColors.DarkBlue)
                .clickable(enabled = !uiState.isLoading) { onSubmitClick() },
            contentAlignment = Alignment.Center
        ) {
            if (uiState.isLoading) {
                CircularProgressIndicator(
                    color = Color.White,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(24.dp)
                )
            } else {
                Text(
                    text = stringResource(R.string.send_request),
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// Toolbar
// ─────────────────────────────────────────────────────────────

@Composable
private fun BankWithdrawalToolbar(onBackClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .background(Color.White)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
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

        Text(
            text = stringResource(R.string.withdrawl),
            fontFamily = PoppinsFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = InRideColors.Black,
            modifier = Modifier.padding(start = 4.dp)
        )
    }
}

// ─────────────────────────────────────────────────────────────
// Bank Dropdown
// ─────────────────────────────────────────────────────────────

@Composable
private fun BankDropdown(
    selectedBank: BankItem?,
    isOpen: Boolean,
    bankList: List<BankItem>,
    isBankListLoading: Boolean,
    onToggle: () -> Unit,
    onSelect: (BankItem) -> Unit
) {
    Column {
        // Dropdown trigger
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .border(
                    width = 1.dp,
                    color = if (isOpen) InRideColors.DarkBlue else Color(0xFFD0D0D0),
                    shape = RoundedCornerShape(10.dp)
                )
                .clip(RoundedCornerShape(10.dp))
                .clickable { onToggle() }
                .padding(horizontal = 15.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = selectedBank?.name ?: stringResource(R.string.account_name),
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 15.sp,
                color = if (selectedBank != null) InRideColors.Black else Color(0xFFAAAAAA),
                modifier = Modifier.weight(1f)
            )

            Icon(
                painter = painterResource(R.drawable.ic_arrow_down_vector_otp),
                contentDescription = "Dropdown",
                tint = Color(0xFF888888),
                modifier = Modifier.size(24.dp)
            )
        }

        // Dropdown list
        AnimatedVisibility(visible = isOpen) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp)
                    .border(
                        width = 1.dp,
                        color = Color(0xFFD0D0D0),
                        shape = RoundedCornerShape(10.dp)
                    )
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.White)
            ) {
                if (isBankListLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = InRideColors.DarkBlue,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                } else if (bankList.isEmpty()) {
                    Text(
                        text = "No banks available",
                        fontFamily = PoppinsFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 14.sp,
                        color = Color(0xFF888888),
                        modifier = Modifier.padding(15.dp)
                    )
                } else {
                    bankList.forEachIndexed { index, bank ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelect(bank) }
                                .padding(horizontal = 15.dp, vertical = 14.dp)
                        ) {
                            Text(
                                text = bank.name,
                                fontFamily = PoppinsFamily,
                                fontWeight = if (selectedBank?.id == bank.id) FontWeight.SemiBold else FontWeight.Normal,
                                fontSize = 15.sp,
                                color = if (selectedBank?.id == bank.id) InRideColors.DarkBlue else InRideColors.Black
                            )
                        }
                        // Divider between items
                        if (index < bankList.size - 1) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp)
                                    .height(1.dp)
                                    .background(Color(0xFFEEEEEE))
                            )
                        }
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// IBAN Input Field with "SA" prefix and clear button
// ─────────────────────────────────────────────────────────────

@Composable
private fun IbanInputField(
    ibanNumber: String,
    onIbanChange: (String) -> Unit,
    onClear: () -> Unit,
    focusRequester: FocusRequester
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .border(
                width = 1.dp,
                color = Color(0xFFD0D0D0),
                shape = RoundedCornerShape(10.dp)
            )
            .clip(RoundedCornerShape(10.dp))
            .padding(horizontal = 15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // "SA" prefix
        Text(
            text = "SA",
            fontFamily = PoppinsFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = InRideColors.Black
        )

        Spacer(modifier = Modifier.width(4.dp))

        // Divider
        Box(
            modifier = Modifier
                .width(1.dp)
                .height(30.dp)
                .background(Color(0xFFD0D0D0))
        )

        Spacer(modifier = Modifier.width(10.dp))

        // IBAN input
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart
        ) {
            if (ibanNumber.isEmpty()) {
                Text(
                    text = stringResource(R.string.ibannumber),
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 15.sp,
                    color = Color(0xFFAAAAAA)
                )
            }

            BasicTextField(
                value = ibanNumber,
                onValueChange = { newValue ->
                    // Allow only alphanumeric characters for IBAN
                    val filtered = newValue.filter { it.isDigit() }
                    if (filtered.length <= 22) {
                        onIbanChange(filtered)
                    }
                },
                singleLine = true,
                textStyle = TextStyle(
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 15.sp,
                    color = InRideColors.Black
                ),
                cursorBrush = SolidColor(InRideColors.DarkBlue),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester)
            )
        }

        // Clear button
        if (ibanNumber.isNotEmpty()) {
            Spacer(modifier = Modifier.width(8.dp))
            Image(
                painter = painterResource(R.drawable.ic_close),
                contentDescription = "Clear",
                modifier = Modifier
                    .size(20.dp)
                    .clickable { onClear() }
            )
        }
    }
}
