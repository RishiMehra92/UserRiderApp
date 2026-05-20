package com.inride.client.presentation.components

import androidx.compose.foundation.Image
 import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.R
import androidx.compose.ui.res.stringResource
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsFamily
import androidx.compose.runtime.*

@Composable
fun CurrencyAmountInput(
    amount: String,
    currency: String,
    onAmountChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "0",
    maxLength: Int = 3,
    focusRequester: FocusRequester? = null,
    onDone: (() -> Unit)? = null,
    amountFontSize: TextUnit = 40.sp,
    currencyFontSize: TextUnit = 14.sp,
    minFieldWidth: Dp = 50.dp,
    maxFieldWidth: Dp = 150.dp,
    currencyTopPadding: Dp = 6.dp
) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        androidx.compose.runtime.CompositionLocalProvider(
            androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Ltr
        ) {
            Row(
                modifier = Modifier.align(Alignment.Center),
                verticalAlignment = Alignment.Top) {
            // Currency label / Icon — sits at the top-left of the amount digits
            if (currency == "SAR") {
                PoppinsText(
                    text = stringResource(id = R.string.sar),
                    fontWeight = FontWeight.Bold,
                    fontSize = currencyFontSize,
                    color = Color(0xFF888888),
                    modifier = Modifier.padding(top = currencyTopPadding, end = 4.dp)
                )
            } else {
                PoppinsText(
                    text = currency,
                    fontWeight = FontWeight.Bold,
                    fontSize = currencyFontSize,
                    color = Color(0xFF888888),
                    modifier = Modifier.padding(top = currencyTopPadding, end = 4.dp)
                )
            }

            // Amount field
            var textFieldValueState by remember {
                mutableStateOf(
                    TextFieldValue(
                        text = amount,
                        selection = TextRange(amount.length)
                    )
                )
            }

            // Sync state with prop if prop changes from outside
            LaunchedEffect(amount) {
                if (amount != textFieldValueState.text) {
                    textFieldValueState = textFieldValueState.copy(
                        text = amount,
                        selection = TextRange(amount.length)
                    )
                }
            }

            BasicTextField(
                value = textFieldValueState,
                onValueChange = { newValue ->
                    if (newValue.text.length <= maxLength && newValue.text.all { it.isDigit() }) {
                        textFieldValueState = newValue
                        onAmountChange(newValue.text)
                    }
                },
                textStyle = TextStyle(
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = amountFontSize,
                    color = InRideColors.Black
                ),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = if (onDone != null) ImeAction.Done else ImeAction.Default
                ),
                keyboardActions = if (onDone != null) {
                    KeyboardActions(onDone = { onDone() })
                } else {
                    KeyboardActions.Default
                },
                singleLine = true,
                cursorBrush = SolidColor(InRideColors.DarkBlue),
                decorationBox = { innerTextField ->
                    Box {
                        if (amount.isEmpty()) {
                            PoppinsText(
                                text = placeholder,
                                fontWeight = FontWeight.Bold,
                                fontSize = amountFontSize,
                                color = Color(0xFFCCCCCC)
                            )
                        }
                        innerTextField()
                    }
                },
                modifier = Modifier
                    .widthIn(min = minFieldWidth, max = maxFieldWidth)
                    .then(
                        if (focusRequester != null) Modifier.focusRequester(focusRequester)
                        else Modifier
                    )
            )
            }
        }
    }
}
