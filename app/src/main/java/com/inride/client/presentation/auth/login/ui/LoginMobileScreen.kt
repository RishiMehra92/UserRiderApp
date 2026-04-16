package com.inride.client.presentation.auth.login.ui

import android.graphics.Bitmap
import androidx.compose.foundation.background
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsText
import com.inride.client.presentation.theme.rememberAutoFocusRequester
import com.inride.client.presentation.theme.PoppinsButton
import com.inride.client.presentation.theme.PoppinsFamily
import com.inride.client.presentation.theme.noRippleClickable
import com.inride.client.presentation.components.CountryState
import com.inride.client.presentation.components.PhoneInputSection
import com.inride.client.presentation.components.PhoneVisualTransformation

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
    onContinueClick: () -> Unit
) {
    val focusManager = LocalFocusManager.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(InRideColors.White)
            .imePadding()
    ) {
        // ── Toolbar ──────────────────────────────────────────
        LoginToolbar(
            title = uiState.toolbarTitle,
            onBackClick = onBackClick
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
        ContinueButton(
            isLoading = uiState.isLoading,
            onClick = onContinueClick,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 30.dp, vertical = 25.dp)
        )
    }
}

// ─── Toolbar ─────────────────────────────────────────────────
@Composable
private fun LoginToolbar(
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
        // Back button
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
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        PoppinsText(
            text = title,
            fontWeight = FontWeight.SemiBold,
            fontSize = 20.sp,
            color = InRideColors.DarkBlue
        )
    }
}


// ─── Continue Button ─────────────────────────────────────────
@Composable
private fun ContinueButton(
    isLoading: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    PoppinsButton(
        text = stringResource(R.string.continue_text),
        onClick = onClick,
        modifier = modifier,
        fontWeight = FontWeight.SemiBold,
        isLoading = isLoading
    )
}

