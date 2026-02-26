package com.inride.client.presentation.auth.login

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsFamily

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
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Back button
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

// ─── Phone Input Section ─────────────────────────────────────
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
    Column(modifier = Modifier.fillMaxWidth()) {
        // Phone input row
        val borderColor = if (isError) InRideColors.Red else InRideColors.DarkBlue

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 20.dp)
                .height(48.dp)
                .border(1.dp, borderColor, RoundedCornerShape(8.dp))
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
                        contentDescription = "Flag",
                        modifier = Modifier.size(26.dp, 24.dp),
                        contentScale = ContentScale.FillBounds
                    )
                } else if (countryState.flagResId != 0) {
                    Image(
                        painter = painterResource(countryState.flagResId),
                        contentDescription = "Flag",
                        modifier = Modifier.size(26.dp, 24.dp),
                        contentScale = ContentScale.FillBounds
                    )
                }

                Spacer(modifier = Modifier.width(4.dp))

                // Dropdown arrow
                Icon(
                    painter = painterResource(R.drawable.ic_arrow_down_countrycode),
                    contentDescription = "Select country",
                    tint = Color.Unspecified,
                    modifier = Modifier.size(12.dp)
                )

                Spacer(modifier = Modifier.width(8.dp))

                // Country code text
                Text(
                    text = countryState.dialCode,
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Normal,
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
                    Text(
                        text = "(XXX) XXX-XXX",
                        fontFamily = PoppinsFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 16.sp,
                        color = Color(0xFF595968)
                    )
                }

                BasicTextField(
                    value = phoneNumber,
                    onValueChange = onPhoneChange,
                    singleLine = true,
                    textStyle = TextStyle(
                        fontFamily = PoppinsFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 16.sp,
                        color = InRideColors.Black
                    ),
                    cursorBrush = SolidColor(InRideColors.Black),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Phone,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = { onDone() }
                    ),
                    visualTransformation = PhoneVisualTransformation(),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Clear button
            if (phoneNumber.isNotEmpty()) {
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    painter = painterResource(R.drawable.ic_cross_internal),
                    contentDescription = "Clear",
                    tint = Color.Unspecified,
                    modifier = Modifier
                        .size(20.dp)
                        .clickable { onClearPhone() }
                )
            }
        }

        // Error text
        if (isError) {
            Text(
                text = stringResource(R.string.incorrect_number),
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp,
                color = InRideColors.Red,
                modifier = Modifier.padding(start = 20.dp, top = 4.dp, end = 20.dp)
            )
        }

        // SMS subtitle
        if (smsSubtitle.isNotEmpty()) {
            Text(
                text = smsSubtitle,
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp,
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
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(InRideColors.DarkBlue)
            .clickable(enabled = !isLoading) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                color = InRideColors.White,
                strokeWidth = 2.dp,
                modifier = Modifier.size(24.dp)
            )
        } else {
            Text(
                text = stringResource(R.string.continue_text),
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
                color = InRideColors.White,
                textAlign = TextAlign.Center
            )
        }
    }
}

// ─── Phone Number Visual Transformation ─────────────────────
// Formats raw digits "987654321" → "(987) 654-321"
// Pattern: (XXX) XXX-XXX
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
                if (offset <= 3) return offset + 1       // inside (XXX
                if (offset <= 6) return offset + 3        // after ") "
                return offset + 4                          // after "-"
            }

            override fun transformedToOriginal(offset: Int): Int {
                if (offset <= 0) return 0
                if (offset <= 1) return 0                  // '('
                if (offset <= 4) return offset - 1         // inside (XXX)
                if (offset <= 6) return 3                  // ')' or ' '
                if (offset <= 9) return offset - 3         // after ") "
                if (offset <= 10) return 6                 // '-'
                return offset - 4                          // after "-"
            }
        }

        return TransformedText(AnnotatedString(formatted), offsetMapping)
    }
}
