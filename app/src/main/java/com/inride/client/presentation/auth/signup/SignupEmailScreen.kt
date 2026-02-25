package com.inride.client.presentation.auth.signup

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsFamily

// ─── Screen State ─────────────────────────────────────────────
data class SignupEmailUiState(
    val email: String = "",
    val isEmailError: Boolean = false,
    val emailErrorMessage: String = "",
    val referralCode: String = "",
    val isReferralError: Boolean = false,
    val referralErrorMessage: String = "",
    val isLoading: Boolean = false
)

@Composable
fun SignupEmailScreen(
    uiState: SignupEmailUiState,
    onBackClick: () -> Unit,
    onEmailChange: (String) -> Unit,
    onClearEmail: () -> Unit,
    onReferralChange: (String) -> Unit,
    onClearReferral: () -> Unit,
    onContinueClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(InRideColors.White)
            .imePadding()
    ) {
        // ── Toolbar ──────────────────────────────────────────
        EmailToolbar(
            title = stringResource(R.string.enter_your_email),
            onBackClick = onBackClick
        )

        // ── Scrollable Content ───────────────────────────────
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(20.dp))

            // Email input
            EmailInputField(
                value = uiState.email,
                placeholder = stringResource(R.string.enter_your_email),
                isError = uiState.isEmailError,
                onValueChange = onEmailChange,
                onClear = onClearEmail,
                modifier = Modifier.padding(horizontal = 20.dp)
            )

            // Email error
            if (uiState.isEmailError && uiState.emailErrorMessage.isNotEmpty()) {
                Text(
                    text = uiState.emailErrorMessage,
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 14.sp,
                    color = InRideColors.Red,
                    modifier = Modifier.padding(start = 20.dp, top = 10.dp, end = 20.dp)
                )
            }

            Spacer(modifier = Modifier.height(30.dp))

            // Grey divider
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .background(Color(0xFFF7F7F7))
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Referral section title
            Text(
                text = stringResource(R.string.enter_referral_code),
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 22.sp,
                color = InRideColors.Black,
                modifier = Modifier.padding(horizontal = 20.dp)
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Referral input
            ReferralInputField(
                value = uiState.referralCode,
                placeholder = stringResource(R.string.referral_code_optional),
                isError = uiState.isReferralError,
                onValueChange = onReferralChange,
                onClear = onClearReferral,
                modifier = Modifier.padding(horizontal = 20.dp)
            )

            // Referral error
            if (uiState.isReferralError && uiState.referralErrorMessage.isNotEmpty()) {
                Text(
                    text = uiState.referralErrorMessage,
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 14.sp,
                    color = InRideColors.Red,
                    modifier = Modifier.padding(start = 20.dp, top = 10.dp, end = 20.dp)
                )
            }
        }

        // ── Continue Button / Loading ────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 20.dp)
                .height(48.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(InRideColors.DarkBlue)
                .clickable(enabled = !uiState.isLoading) { onContinueClick() },
            contentAlignment = Alignment.Center
        ) {
            if (uiState.isLoading) {
                CircularProgressIndicator(
                    color = InRideColors.White,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(24.dp)
                )
            } else {
                Text(
                    text = stringResource(R.string.continue_text),
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = InRideColors.White,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

// ─── Toolbar ─────────────────────────────────────────────────
@Composable
private fun EmailToolbar(
    title: String,
    onBackClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .background(InRideColors.White)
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
            Icon(
                painter = painterResource(R.drawable.ic_back_black_new),
                contentDescription = "Back",
                tint = Color.Unspecified,
                modifier = Modifier.size(24.dp)
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Text(
            text = title,
            fontFamily = PoppinsFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = InRideColors.DarkBlue
        )
    }
}

// ─── Email Input ─────────────────────────────────────────────
@Composable
private fun EmailInputField(
    value: String,
    placeholder: String,
    isError: Boolean,
    onValueChange: (String) -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor = if (isError) InRideColors.Red else InRideColors.DarkBlue

    Row(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, borderColor, RoundedCornerShape(8.dp))
            .clip(RoundedCornerShape(8.dp))
            .background(InRideColors.White)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 14.sp,
                    color = InRideColors.GreyIcon
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                textStyle = TextStyle(
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 14.sp,
                    color = InRideColors.Black
                ),
                cursorBrush = SolidColor(InRideColors.Black),
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (value.isNotEmpty()) {
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                painter = painterResource(R.drawable.ic_cross_internal),
                contentDescription = "Clear",
                tint = Color.Unspecified,
                modifier = Modifier
                    .size(20.dp)
                    .clickable { onClear() }
            )
        }
    }
}

// ─── Referral Input ──────────────────────────────────────────
@Composable
private fun ReferralInputField(
    value: String,
    placeholder: String,
    isError: Boolean,
    onValueChange: (String) -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor = if (isError) InRideColors.Red else Color(0xFFF7F7F7)
    val bgColor = if (isError) InRideColors.White else Color(0xFFF7F7F7)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .border(
                width = if (isError) 1.dp else 0.dp,
                color = borderColor,
                shape = RoundedCornerShape(8.dp)
            )
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 14.sp,
                    color = InRideColors.GreyIcon
                )
            }
            BasicTextField(
                value = value,
                onValueChange = { newValue ->
                    // Allow only uppercase letters and digits (matching old android:digits)
                    val filtered = newValue.uppercase().filter { it.isLetterOrDigit() }
                    onValueChange(filtered.take(20)) // maxLength=20
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Characters,
                    keyboardType = KeyboardType.Text
                ),
                textStyle = TextStyle(
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 14.sp,
                    color = InRideColors.Black
                ),
                cursorBrush = SolidColor(InRideColors.Black),
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (value.isNotEmpty()) {
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                painter = painterResource(R.drawable.ic_cross_internal),
                contentDescription = "Clear",
                tint = Color.Unspecified,
                modifier = Modifier
                    .size(20.dp)
                    .clickable { onClear() }
            )
        }
    }
}
