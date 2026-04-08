package com.inride.client.presentation.auth.otp.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import com.inride.client.core.util.singleClick
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsText
import com.inride.client.presentation.theme.rememberAutoFocusRequester
import com.inride.client.presentation.theme.rememberKeyboardController
import com.inride.client.presentation.theme.noRippleClickable

// ─── Screen State ─────────────────────────────────────────────
data class OTPConfirmUiState(
    val phoneDisplay: String = "",
    val otpDigits: String = "",
    val isError: Boolean = false,
    val errorMessage: String = "",
    val isLoading: Boolean = false,
    val resendText: String = "",
    val callMeText: String = "",
    val isResendEnabled: Boolean = false,
    val isCallMeEnabled: Boolean = false
)

@OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)
@Composable
fun OTPConfirmScreen(
    uiState: OTPConfirmUiState,
    onBackClick: () -> Unit,
    onEditPhoneClick: () -> Unit,
    onOtpChange: (String) -> Unit,
    onResendClick: () -> Unit
) {
    val focusRequester = rememberAutoFocusRequester()
    val keyboardController = rememberKeyboardController()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(InRideColors.White)
            .navigationBarsPadding()
            .imePadding()
    ) {
        // ── Toolbar ──────────────────────────────────────────
        OTPToolbar(
            title = stringResource(R.string.enter_code),
            onBackClick = onBackClick
        )

        // ── Scrollable Content ───────────────────────────────
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(18.dp))

            // "A code was sent to"
            PoppinsText(
                text = stringResource(R.string.a_code_was_sent_to),
                fontSize = 16.sp,
                color = InRideColors.Black
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Phone number
            PoppinsText(
                text = uiState.phoneDisplay,
                fontWeight = FontWeight.Medium,
                fontSize = 16.sp,
                color = InRideColors.GreyIcon
            )

            Spacer(modifier = Modifier.height(8.dp))

            // "Edit Phone Number"
            PoppinsText(
                text = stringResource(R.string.edit_phone_number),
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = InRideColors.DarkBlue,
                modifier = Modifier.singleClick { onEditPhoneClick() }
            )

            Spacer(modifier = Modifier.height(24.dp))

            // ── OTP Input ────────────────────────────────────
            OTPInputField(
                otpDigits = uiState.otpDigits,
                isError = uiState.isError,
                onOtpChange = onOtpChange,
                focusRequester = focusRequester,
                onBoxClick = {
                    focusRequester.requestFocus()
                    keyboardController?.show()
                }
            )

            // Error text
            if (uiState.isError && uiState.errorMessage.isNotEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                PoppinsText(
                    text = uiState.errorMessage,
                    color = InRideColors.Red
                )
            }

            // Loading
            if (uiState.isLoading) {
                Spacer(modifier = Modifier.height(20.dp))
                CircularProgressIndicator(
                    color = InRideColors.DarkBlue,
                    strokeWidth = 2.dp,
                    modifier = Modifier
                        .size(40.dp)
                        .align(Alignment.CenterHorizontally)
                )
            }
        }

        // ── Bottom Bar: Resend Code ──────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PoppinsText(
                text = uiState.resendText,
                fontSize = 16.sp,
                color = if (uiState.isResendEnabled) InRideColors.DarkBlue else InRideColors.GreyIcon,
                modifier = Modifier.singleClick(enabled = uiState.isResendEnabled) {
                    onResendClick()
                }
            )
        }
    }
}

// ─── Toolbar ─────────────────────────────────────────────────
@Composable
private fun OTPToolbar(
    title: String,
    onBackClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .background(InRideColors.White)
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
            Icon(
                painter = painterResource(R.drawable.ic_back_black_new),
                contentDescription = stringResource(R.string.back),
                tint = Color.Unspecified,
                modifier = Modifier.size(24.dp)
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        PoppinsText(
            text = title,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = InRideColors.DarkBlue
        )
    }
}

// ─── OTP Input (4-digit boxes) ───────────────────────────────
@Composable
private fun OTPInputField(
    otpDigits: String,
    isError: Boolean,
    onOtpChange: (String) -> Unit,
    focusRequester: FocusRequester,
    onBoxClick: () -> Unit = {}
) {
    // Hidden BasicTextField that captures all keyboard input
    Box {
        BasicTextField(
            value = otpDigits,
            onValueChange = { newValue ->
                if (newValue.length <= 4 && newValue.all { it.isDigit() }) {
                    onOtpChange(newValue)
                }
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            textStyle = TextStyle(color = Color.Transparent, fontSize = 1.sp),
            modifier = Modifier
                .focusRequester(focusRequester)
                .fillMaxWidth()
                .height(1.dp),
            decorationBox = { _ -> }
        )

        // Visible OTP boxes
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            for (i in 0 until 4) {
                val digit = otpDigits.getOrNull(i)?.toString() ?: ""
                val isFocused = otpDigits.length == i
                val borderColor = when {
                    isError -> InRideColors.Red
                    isFocused -> InRideColors.DarkBlue
                    digit.isNotEmpty() -> InRideColors.DarkBlue
                    else -> Color(0xFFE0E0E0)
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                        .border(
                            width = if (isFocused) 2.dp else 1.5.dp,
                            color = borderColor,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clip(RoundedCornerShape(12.dp))
                        .singleClick { onBoxClick() },
                    contentAlignment = Alignment.Center
                ) {
                    PoppinsText(
                        text = digit,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 24.sp,
                        color = InRideColors.Black,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
