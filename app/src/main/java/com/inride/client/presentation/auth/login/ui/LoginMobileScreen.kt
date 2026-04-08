package com.inride.client.presentation.auth.login.ui

import android.graphics.Bitmap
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

// ─── Phone Input Section ─────────────────────────────────────
@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun PhoneInputSection(
    phoneNumber: String,
    countryState: CountryState,
    isError: Boolean,
    smsSubtitle: String,
    onPhoneChange: (String) -> Unit,
    onClearPhone: () -> Unit,
    onCountryCodeClick: () -> Unit,
    onDone: () -> Unit
) {
    val focusRequester = rememberAutoFocusRequester()

    Column(modifier = Modifier.fillMaxWidth()) {
        // Phone input row
        val borderColor = if (isError) InRideColors.Red else InRideColors.DarkBlue

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 20.dp)
                .height(48.dp)
                .border(1.5.dp, borderColor, RoundedCornerShape(8.dp))
                .clip(RoundedCornerShape(8.dp))
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Flag + country code (clickable to open picker)
            Row(
                modifier = Modifier
                    .clickable { onCountryCodeClick() },
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Flag
                if (countryState.flagBitmap != null) {
                    Image(
                        bitmap = countryState.flagBitmap.asImageBitmap(),
                        contentDescription = stringResource(R.string.flag),
                        modifier = Modifier.size(26.dp, 24.dp),
                        contentScale = ContentScale.FillBounds
                    )
                } else if (countryState.flagResId != 0) {
                    Image(
                        painter = painterResource(countryState.flagResId),
                        contentDescription = stringResource(R.string.flag),
                        modifier = Modifier.size(26.dp, 24.dp),
                        contentScale = ContentScale.FillBounds
                    )
                }

                Spacer(modifier = Modifier.width(4.dp))

                // Dropdown arrow
                Icon(
                    painter = painterResource(R.drawable.ic_arrow_down_countrycode),
                    contentDescription = stringResource(R.string.select_country),
                    tint = Color.Unspecified,
                    modifier = Modifier.size(12.dp)
                )

                Spacer(modifier = Modifier.width(8.dp))

                // Country code text
                PoppinsText(
                    text = countryState.dialCode,
                    fontSize = 16.sp,
                    color = InRideColors.Black
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Phone number input
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                if (phoneNumber.isEmpty()) {
                    PoppinsText(
                        text = stringResource(R.string.sample_phone_number),
                        fontSize = 16.sp,
                        color = Color(0xFF595968)
                    )
                }

                // Use TextFieldValue to control cursor position —
                // place cursor at end when field already has a number
                var textFieldValue by remember(phoneNumber) {
                    mutableStateOf(
                        TextFieldValue(
                            text = phoneNumber,
                            selection = TextRange(phoneNumber.length)
                        )
                    )
                }

                CompositionLocalProvider(
                    LocalLayoutDirection provides LayoutDirection.Ltr
                ) {
                    BasicTextField(
                        value = textFieldValue,
                        onValueChange = { newValue ->
                            // Strip everything except digits, enforce max 10
                            val digitsOnly = newValue.text.replace("[^\\d]".toRegex(), "").take(10)
                            if (digitsOnly != phoneNumber) {
                                onPhoneChange(digitsOnly)
                            }
                        },
                        singleLine = true,
                        textStyle = TextStyle(
                            fontFamily = PoppinsFamily,
                            fontWeight = FontWeight.Normal,
                            fontSize = 16.sp,
                            color = InRideColors.Black
                        ),
                        cursorBrush = SolidColor(InRideColors.Black),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = { onDone() }
                        ),
                        visualTransformation = PhoneVisualTransformation(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(focusRequester)
                    )
                }
            }

            // Clear button
            if (phoneNumber.isNotEmpty()) {
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    painter = painterResource(R.drawable.ic_cross_internal),
                    contentDescription = stringResource(R.string.clear),
                    tint = Color.Unspecified,
                    modifier = Modifier
                        .size(20.dp)
                        .clickable { onClearPhone() }
                )
            }
        }

        // Error text
        if (isError) {
            PoppinsText(
                text = stringResource(R.string.incorrect_number),
                color = InRideColors.Red,
                modifier = Modifier.padding(start = 20.dp, top = 4.dp, end = 20.dp)
            )
        }

        // SMS subtitle
        if (smsSubtitle.isNotEmpty()) {
            PoppinsText(
                text = smsSubtitle,
                color = Color(0xFF595968),
                modifier = Modifier.padding(start = 20.dp, top = 10.dp, end = 20.dp)
            )
        }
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

// ─── Phone Number Visual Transformation ─────────────────────
// Formats raw digits "598120099" → "(598) 120-099"
// Pattern: (XXX) XXX-XXX(X)  — supports 9 or 10 digits
class PhoneVisualTransformation : VisualTransformation {

    override fun filter(text: AnnotatedString): TransformedText {
        val digits = text.text
        val out = StringBuilder()

        for (i in digits.indices) {
            when (i) {
                0 -> out.append('(')
                3 -> out.append(") ")
                6 -> out.append('-')
            }
            out.append(digits[i])
        }

        val formatted = out.toString()

        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                if (offset <= 0) return 0
                if (offset <= 3) return offset + 1        // inside (123
                if (offset <= 6) return offset + 3        // inside ) 456
                return offset + 4                         // after -7890
            }

            override fun transformedToOriginal(offset: Int): Int {
                if (offset <= 0) return 0
                if (offset <= 1) return 0                  // '('
                if (offset <= 4) return offset - 1         // inside (123
                if (offset <= 6) return 3                  // ')' or ' '
                if (offset <= 9) return offset - 3         // inside 456
                if (offset <= 10) return 6                 // '-'
                return offset - 4                          // after -
            }
        }

        return TransformedText(AnnotatedString(formatted), offsetMapping)
    }
}
