package com.inride.client.presentation.auth.signup.ui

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
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.autofill.AutofillNode
import androidx.compose.ui.autofill.AutofillType
import androidx.compose.ui.composed
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalAutofill
import androidx.compose.ui.platform.LocalAutofillTree
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.components.InRideToolbar
import com.inride.client.presentation.components.PoppinsText
import com.inride.client.presentation.components.PoppinsButton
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
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(InRideColors.White)
            .imePadding()
    ) {
        // ── Toolbar ──────────────────────────────────────────
        InRideToolbar(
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
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .focusRequester(focusRequester)
            )

            // Email error
            if (uiState.isEmailError && uiState.emailErrorMessage.isNotEmpty()) {
                PoppinsText(
                    text = uiState.emailErrorMessage,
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
            PoppinsText(
                text = stringResource(R.string.enter_referral_code),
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
                PoppinsText(
                    text = uiState.referralErrorMessage,
                    color = InRideColors.Red,
                    modifier = Modifier.padding(start = 20.dp, top = 10.dp, end = 20.dp)
                )
            }
        }

        // ── Continue Button / Loading ────────────────────────
        PoppinsButton(
            text = stringResource(R.string.continue_text),
            onClick = { onContinueClick() },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 20.dp),
            isLoading = uiState.isLoading,
            isEnabled = !uiState.isLoading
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
            .border(1.5.dp, borderColor, RoundedCornerShape(8.dp))
            .clip(RoundedCornerShape(8.dp))
            .background(InRideColors.White)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            if (value.isEmpty()) {
                PoppinsText(
                    text = placeholder,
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
                modifier = Modifier
                    .fillMaxWidth()
                    .autofill(
                        autofillTypes = listOf(AutofillType.EmailAddress),
                        onFill = onValueChange
                    )
            )
        }

        if (value.isNotEmpty()) {
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                painter = painterResource(R.drawable.ic_cross_internal),
                contentDescription = stringResource(R.string.clear),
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
                width = if (isError) 1.5.dp else 0.dp,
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
                PoppinsText(
                    text = placeholder,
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
                    keyboardType = KeyboardType.Text,
                    autoCorrect = false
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
                contentDescription = stringResource(R.string.clear),
                tint = Color.Unspecified,
                modifier = Modifier
                    .size(20.dp)
                    .clickable { onClear() }
            )
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
private fun Modifier.autofill(
    autofillTypes: List<AutofillType>,
    onFill: (String) -> Unit
) = composed {
    val autofill = LocalAutofill.current
    val autofillNode = remember { AutofillNode(onFill = onFill, autofillTypes = autofillTypes) }
    
    LocalAutofillTree.current += autofillNode

    this
        .onGloballyPositioned { 
            autofillNode.boundingBox = it.boundsInWindow() 
        }
        .onFocusChanged { focusState ->
            autofill?.run {
                if (focusState.isFocused) {
                    requestAutofillForNode(autofillNode)
                } else {
                    cancelAutofillForNode(autofillNode)
                }
            }
        }
}
