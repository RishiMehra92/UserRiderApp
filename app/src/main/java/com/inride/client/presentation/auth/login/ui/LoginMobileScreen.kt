package com.inride.client.presentation.auth.login.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.components.PoppinsButton
import com.inride.client.presentation.components.CountryState
import com.inride.client.presentation.components.PhoneInputSection
import com.inride.client.presentation.components.InRideToolbar

// ─── Screen State ─────────────────────────────────────────────
data class LoginMobileUiState(
    val toolbarTitle: String = "",
    val phoneNumber: String = "",
    val countryState: CountryState = CountryState(),
    val isError: Boolean = false,
    val smsSubtitle: String = "",
    val isLoading: Boolean = false
)

@Composable
fun LoginMobileScreen(
    uiState: LoginMobileUiState,
    onBackClick: () -> Unit,
    onPhoneChange: (String) -> Unit,
    onClearPhone: () -> Unit,
    onCountryCodeClick: () -> Unit,
    onContinueClick: () -> Unit,
    onTitleClick: () -> Unit = {}
) {
    val focusManager = LocalFocusManager.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(InRideColors.White)
            .imePadding()
    ) {
        // ── Toolbar ──────────────────────────────────────────
        InRideToolbar(
            title = uiState.toolbarTitle,
            onBackClick = onBackClick,
            onTitleClick = onTitleClick
        )

        // ── Phone input area ─────────────────────────────────
        PhoneInputSection(
            phoneNumber = uiState.phoneNumber,
            countryState = uiState.countryState,
            isError = uiState.isError,
            smsSubtitle = uiState.smsSubtitle,
            onPhoneChange = onPhoneChange,
            onClearPhone = onClearPhone,
            onCountryCodeClick = onCountryCodeClick,
            onDone = {
                focusManager.clearFocus()
                onContinueClick()
            }
        )

        // ── Spacer pushes button to bottom ───────────────────
        Spacer(modifier = Modifier.weight(1f))

        // ── Continue Button ──────────────────────────────────
        val isPhoneValid = com.inride.client.presentation.components.isPhoneLengthValidForCountry(
            uiState.countryState.dialCode,
            uiState.phoneNumber.length
        )

        ContinueButton(
            isLoading = uiState.isLoading,
            isEnabled = isPhoneValid,
            onClick = onContinueClick,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 30.dp, vertical = 25.dp)
        )
    }
}



// ─── Continue Button ─────────────────────────────────────────
@Composable
private fun ContinueButton(
    isLoading: Boolean,
    isEnabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    PoppinsButton(
        text = stringResource(R.string.continue_text),
        onClick = onClick,
        modifier = modifier,
        fontWeight = FontWeight.SemiBold,
        isLoading = isLoading,
        isEnabled = isEnabled
    )
}

