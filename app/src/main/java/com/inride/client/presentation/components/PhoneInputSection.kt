package com.inride.client.presentation.components

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.input.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsFamily
import com.inride.client.presentation.theme.rememberAutoFocusRequester

// ─── Country State ──────────────────────────────────────────────
data class CountryState(
    val flagBitmap: Bitmap? = null,
    val flagResId: Int = 0,
    val dialCode: String = "+966"
)

// ─── Phone Input Section ─────────────────────────────────────
@Composable
fun PhoneInputSection(
    phoneNumber: String,
    countryState: CountryState,
    isError: Boolean,
    smsSubtitle: String = "",
    focusRequester: FocusRequester? = null,
    onPhoneChange: (String) -> Unit,
    onClearPhone: () -> Unit,
    onCountryCodeClick: () -> Unit,
    onDone: () -> Unit = {}
) {
    val localFocusRequester = focusRequester ?: rememberAutoFocusRequester()

    // Use TextFieldValue to control cursor position — 
    // ensures cursor is at the end when data exists or changes
    var textFieldValue by remember(phoneNumber) {
        mutableStateOf(
            TextFieldValue(
                text = phoneNumber,
                selection = TextRange(phoneNumber.length)
            )
        )
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        // Phone input row
        val borderColor = if (isError) InRideColors.Red else InRideColors.DarkBlue

        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 20.dp)
                    .height(52.dp)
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

                    // Country code text (prefixed with LRM Unicode marker to render LTR under Arabic context)
                    PoppinsText(
                        text = "\u200E${countryState.dialCode}",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = InRideColors.Black,
                        textAlign = TextAlign.Left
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
                            color = Color(0xFFA5A5A5),
                            fontSize = 16.sp,
                            textAlign = TextAlign.Left
                        )
                    }

                    BasicTextField(
                        value = textFieldValue,
                        onValueChange = { newValue ->
                            // Strip everything except digits, enforce max 10
                            val digitsOnly = newValue.text.replace("[^\\d]".toRegex(), "").take(10)
                            if (digitsOnly != phoneNumber) {
                                onPhoneChange(digitsOnly)
                            } else {
                                // Even if text didn't change (e.g. cursor movement), update internal state
                                textFieldValue = newValue
                            }
                        },
                        textStyle = TextStyle(
                            fontFamily = PoppinsFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 16.sp,
                            color = InRideColors.Black,
                            textAlign = TextAlign.Left,
                            textDirection = TextDirection.Ltr
                        ),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = { onDone() }
                        ),
                        visualTransformation = PhoneVisualTransformation(),
                        cursorBrush = SolidColor(InRideColors.Black),
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(localFocusRequester)
                    )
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

// ─── Phone Number Visual Transformation ─────────────────────
//class PhoneVisualTransformation : VisualTransformation {
//    override fun filter(text: AnnotatedString): TransformedText {
//        val digits = text.text
//        val out = StringBuilder()
//        for (i in digits.indices) {
//            when (i) {
//                0 -> out.append('(')
//                3 -> out.append(") ")
//                6 -> out.append('-')
//            }
//            out.append(digits[i])
//        }
//        val formatted = out.toString()
//        val offsetMapping = object : OffsetMapping {
//            override fun originalToTransformed(offset: Int): Int {
//                if (offset <= 0) return 0
//                if (offset <= 3) return offset + 1
//                if (offset <= 6) return offset + 3
//                return offset + 4
//            }
//            override fun transformedToOriginal(offset: Int): Int {
//                if (offset <= 0) return 0
//                if (offset <= 1) return 0
//                if (offset <= 4) return offset - 1
//                if (offset <= 6) return 3
//                if (offset <= 9) return offset - 3
//                if (offset <= 10) return 6
//                return offset - 4
//            }
//        }
//        return TransformedText(AnnotatedString(formatted), offsetMapping)
//    }
//}

class PhoneVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val digits = text.text
        val out = StringBuilder()
        
        // Force the visual string to render as Left-to-Right by prepending LRM
        out.append("\u200E")

        for (i in digits.indices) {
            // Add separator
            when (i) {
                3, 6 -> out.append("-")
            }
            out.append(digits[i])
        }

        val formatted = out.toString()

        val offsetMapping = object : OffsetMapping {

            override fun originalToTransformed(offset: Int): Int {
                val baseShift = 1
                return when {
                    offset <= 3 -> offset + baseShift
                    offset <= 6 -> offset + 1 + baseShift
                    else -> offset + 2 + baseShift
                }
            }

            override fun transformedToOriginal(offset: Int): Int {
                if (offset <= 1) return 0
                val adjustedOffset = offset - 1
                return when {
                    adjustedOffset <= 3 -> adjustedOffset
                    adjustedOffset <= 7 -> adjustedOffset - 1
                    else -> adjustedOffset - 2
                }
            }
        }

        return TransformedText(
            AnnotatedString(formatted),
            offsetMapping
        )
    }
}