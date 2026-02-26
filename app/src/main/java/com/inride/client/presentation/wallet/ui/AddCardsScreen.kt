package com.inride.client.presentation.wallet.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsFamily

// ─────────────────────────────────────────────────────────────
// UI State
// ─────────────────────────────────────────────────────────────

data class AddCardsUiState(
    val cardHolder: String = "",
    val cardNumber: String = "",
    val expMonth: String = "",
    val expYear: String = "",
    val cvv: String = "",
    val cardIconRes: Int = R.drawable.ic_debitcard,
    val focusYearField: Boolean = false,
    val focusCvvField: Boolean = false,
    val focusMonthField: Boolean = false,
    val showExpInfoDialog: Boolean = false,
    val showCvvInfoDialog: Boolean = false
)

// ─────────────────────────────────────────────────────────────
// Main Screen
// ─────────────────────────────────────────────────────────────

@Composable
fun AddCardsScreen(
    uiState: AddCardsUiState,
    onBackClick: () -> Unit,
    onCardHolderChange: (String) -> Unit,
    onCardNumberChange: (String) -> Unit,
    onExpMonthChange: (String) -> Unit,
    onExpYearChange: (String) -> Unit,
    onCvvChange: (String) -> Unit,
    onExpInfoClick: () -> Unit,
    onCvvInfoClick: () -> Unit,
    onAddCardClick: () -> Unit,
    onExpInfoDismiss: () -> Unit,
    onCvvInfoDismiss: () -> Unit
) {
    val yearFocusRequester = remember { FocusRequester() }
    val cvvFocusRequester = remember { FocusRequester() }
    val monthFocusRequester = remember { FocusRequester() }

    // Auto-focus year field when month is complete
    LaunchedEffect(uiState.focusYearField) {
        if (uiState.focusYearField) {
            yearFocusRequester.requestFocus()
        }
    }

    // Auto-focus CVV field when year is complete
    LaunchedEffect(uiState.focusCvvField) {
        if (uiState.focusCvvField) {
            cvvFocusRequester.requestFocus()
        }
    }

    // Focus back to month when year is cleared
    LaunchedEffect(uiState.focusMonthField) {
        if (uiState.focusMonthField) {
            monthFocusRequester.requestFocus()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // ── Toolbar ──
            AddCardsToolbar(onBackClick = onBackClick)

            // ── Secure Info ──
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 10.dp, top = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_lock),
                    contentDescription = "Lock",
                    modifier = Modifier.size(20.dp)
                )

                Spacer(modifier = Modifier.width(10.dp))

                Text(
                    text = "Your payment info is stored securely",
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 16.sp,
                    color = InRideColors.GreyText
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // ── Card Form ──
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF9FAFB)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    // Card Holder
                    CardFormField(
                        label = "Card holder",
                        value = uiState.cardHolder,
                        onValueChange = { if (it.length <= 20) onCardHolderChange(it) },
                        keyboardType = KeyboardType.Text
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Card Number
                    CardFormFieldWithIcon(
                        label = "Card number",
                        value = uiState.cardNumber,
                        onValueChange = { if (it.length <= 16 && it.all { c -> c.isDigit() }) onCardNumberChange(it) },
                        keyboardType = KeyboardType.Number,
                        trailingIconRes = uiState.cardIconRes
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Expiry Date & CVV Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(40.dp)
                    ) {
                        // Expiry Date Section
                        Column(modifier = Modifier.width(120.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Expiry date",
                                    fontFamily = PoppinsFamily,
                                    fontWeight = FontWeight.Normal,
                                    fontSize = 16.sp,
                                    color = InRideColors.GreyText
                                )

                                Image(
                                    painter = painterResource(R.drawable.ic_info_icon),
                                    contentDescription = "Expiry info",
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clickable { onExpInfoClick() }
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(45.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Month
                                BasicTextField(
                                    value = uiState.expMonth,
                                    onValueChange = { if (it.length <= 2 && it.all { c -> c.isDigit() }) onExpMonthChange(it) },
                                    textStyle = TextStyle(
                                        fontFamily = PoppinsFamily,
                                        fontWeight = FontWeight.Normal,
                                        fontSize = 16.sp,
                                        color = InRideColors.Black,
                                        textAlign = TextAlign.Center
                                    ),
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    cursorBrush = SolidColor(InRideColors.DarkBlue),
                                    modifier = Modifier
                                        .weight(1f)
                                        .focusRequester(monthFocusRequester),
                                    decorationBox = { innerTextField ->
                                        Box(contentAlignment = Alignment.Center) {
                                            if (uiState.expMonth.isEmpty()) {
                                                Text(
                                                    text = "MM",
                                                    fontFamily = PoppinsFamily,
                                                    fontSize = 14.sp,
                                                    color = Color(0xFFBBBBBB),
                                                    textAlign = TextAlign.Center
                                                )
                                            }
                                            innerTextField()
                                        }
                                    }
                                )

                                Text(
                                    text = "/",
                                    fontFamily = PoppinsFamily,
                                    fontSize = 16.sp,
                                    color = InRideColors.GreyText,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 2.dp)
                                )

                                // Year
                                BasicTextField(
                                    value = uiState.expYear,
                                    onValueChange = { if (it.length <= 2 && it.all { c -> c.isDigit() }) onExpYearChange(it) },
                                    textStyle = TextStyle(
                                        fontFamily = PoppinsFamily,
                                        fontWeight = FontWeight.Normal,
                                        fontSize = 16.sp,
                                        color = InRideColors.Black,
                                        textAlign = TextAlign.Center
                                    ),
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    cursorBrush = SolidColor(InRideColors.DarkBlue),
                                    modifier = Modifier
                                        .weight(1f)
                                        .focusRequester(yearFocusRequester),
                                    decorationBox = { innerTextField ->
                                        Box(contentAlignment = Alignment.Center) {
                                            if (uiState.expYear.isEmpty()) {
                                                Text(
                                                    text = "YY",
                                                    fontFamily = PoppinsFamily,
                                                    fontSize = 14.sp,
                                                    color = Color(0xFFBBBBBB),
                                                    textAlign = TextAlign.Center
                                                )
                                            }
                                            innerTextField()
                                        }
                                    }
                                )
                            }

                            // Underline
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(1.dp)
                                    .background(InRideColors.DarkBlue)
                            )
                        }

                        // CVV Section
                        Column(modifier = Modifier.width(120.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "CVV",
                                    fontFamily = PoppinsFamily,
                                    fontWeight = FontWeight.Normal,
                                    fontSize = 16.sp,
                                    color = InRideColors.GreyText
                                )

                                Image(
                                    painter = painterResource(R.drawable.ic_info_icon),
                                    contentDescription = "CVV info",
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clickable { onCvvInfoClick() }
                                )
                            }

                            BasicTextField(
                                value = uiState.cvv,
                                onValueChange = { if (it.length <= 3 && it.all { c -> c.isDigit() }) onCvvChange(it) },
                                textStyle = TextStyle(
                                    fontFamily = PoppinsFamily,
                                    fontWeight = FontWeight.Normal,
                                    fontSize = 16.sp,
                                    color = InRideColors.Black,
                                    textAlign = TextAlign.Center
                                ),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                visualTransformation = PasswordVisualTransformation(),
                                cursorBrush = SolidColor(InRideColors.DarkBlue),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(45.dp)
                                    .focusRequester(cvvFocusRequester),
                                decorationBox = { innerTextField ->
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.fillMaxSize()
                                    ) {
                                        if (uiState.cvv.isEmpty()) {
                                            Text(
                                                text = "***",
                                                fontFamily = PoppinsFamily,
                                                fontSize = 14.sp,
                                                color = Color(0xFFBBBBBB),
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                        innerTextField()
                                    }
                                }
                            )

                            // Underline
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(1.dp)
                                    .background(InRideColors.DarkBlue)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // ── Card Brand Icons ──
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_visa),
                    contentDescription = "Visa",
                    modifier = Modifier
                        .size(width = 40.dp, height = 35.dp)
                        .padding(horizontal = 4.dp),
                    contentScale = ContentScale.Fit
                )

                Spacer(modifier = Modifier.width(14.dp))

                Image(
                    painter = painterResource(R.drawable.ic_master),
                    contentDescription = "Mastercard",
                    modifier = Modifier
                        .size(width = 40.dp, height = 35.dp)
                        .padding(horizontal = 4.dp),
                    contentScale = ContentScale.Fit
                )

                Spacer(modifier = Modifier.width(14.dp))

                Image(
                    painter = painterResource(R.drawable.ic_mada),
                    contentDescription = "Mada",
                    modifier = Modifier
                        .size(width = 40.dp, height = 35.dp)
                        .padding(horizontal = 4.dp),
                    contentScale = ContentScale.Fit
                )
            }

            Spacer(modifier = Modifier.height(40.dp))

            // ── Verification Notice ──
            Text(
                text = "In order to verify your account we may charge your account with small amount that will be refunded.",
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 16.sp,
                color = InRideColors.GreyText,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
            )

            Spacer(modifier = Modifier.height(25.dp))

            // ── Add Card Button ──
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
                    .height(48.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(InRideColors.DarkBlue)
                    .clickable { onAddCardClick() },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.add_card),
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 16.sp,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
        }

        // ── Expiry Date Info Bottom Sheet ──
        if (uiState.showExpInfoDialog) {
            InfoBottomSheet(
                title = "Expiration date",
                description = "You can find this date on the front of your card. Usually its under your card number.",
                imageRes = R.drawable.ic_exp_date,
                onDismiss = onExpInfoDismiss
            )
        }

        // ── CVV Info Bottom Sheet ──
        if (uiState.showCvvInfoDialog) {
            InfoBottomSheet(
                title = "Security code",
                description = "You can find this three digit code on the back of your card.",
                imageRes = R.drawable.ic_cvv_img,
                onDismiss = onCvvInfoDismiss
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────
// Toolbar
// ─────────────────────────────────────────────────────────────

@Composable
private fun AddCardsToolbar(onBackClick: () -> Unit) {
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
            text = stringResource(R.string.add_card),
            fontFamily = PoppinsFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = InRideColors.Black,
            modifier = Modifier.padding(start = 4.dp)
        )
    }
}

// ─────────────────────────────────────────────────────────────
// Card Form Field (simple)
// ─────────────────────────────────────────────────────────────

@Composable
private fun CardFormField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    keyboardType: KeyboardType
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            fontFamily = PoppinsFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 16.sp,
            color = InRideColors.GreyText
        )

        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            textStyle = TextStyle(
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 16.sp,
                color = InRideColors.Black
            ),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            cursorBrush = SolidColor(InRideColors.DarkBlue),
            modifier = Modifier
                .fillMaxWidth()
                .height(45.dp),
            decorationBox = { innerTextField ->
                Box(
                    contentAlignment = Alignment.CenterStart,
                    modifier = Modifier.fillMaxSize()
                ) {
                    innerTextField()
                }
            }
        )

        // Underline
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(InRideColors.DarkBlue)
        )
    }
}

// ─────────────────────────────────────────────────────────────
// Card Form Field with trailing icon
// ─────────────────────────────────────────────────────────────

@Composable
private fun CardFormFieldWithIcon(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    keyboardType: KeyboardType,
    trailingIconRes: Int
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            fontFamily = PoppinsFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 16.sp,
            color = InRideColors.GreyText
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(45.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                textStyle = TextStyle(
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 16.sp,
                    color = InRideColors.Black
                ),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                cursorBrush = SolidColor(InRideColors.DarkBlue),
                modifier = Modifier.weight(1f),
                decorationBox = { innerTextField ->
                    Box(
                        contentAlignment = Alignment.CenterStart,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        innerTextField()
                    }
                }
            )

            Image(
                painter = painterResource(trailingIconRes),
                contentDescription = "Card type",
                modifier = Modifier.size(32.dp),
                contentScale = ContentScale.Fit
            )
        }

        // Underline
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(InRideColors.DarkBlue)
        )
    }
}

// ─────────────────────────────────────────────────────────────
// Info Bottom Sheet (Compose version of BottomSheetDialog)
// ─────────────────────────────────────────────────────────────

@Composable
private fun InfoBottomSheet(
    title: String,
    description: String,
    imageRes: Int,
    onDismiss: () -> Unit
) {
    // Scrim
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.5f))
            .clickable(enabled = false) { },
        contentAlignment = Alignment.BottomCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                .background(Color.White)
                .padding(bottom = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Drag handle
            Box(
                modifier = Modifier
                    .padding(top = 8.dp)
                    .width(40.dp)
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(Color(0xFFDDDDDD))
            )

            Spacer(modifier = Modifier.height(5.dp))

            // Title
            Text(
                text = title,
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = InRideColors.Black,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 25.dp, vertical = 2.dp)
            )

            Spacer(modifier = Modifier.height(5.dp))

            // Description
            Text(
                text = description,
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 16.sp,
                color = InRideColors.Black,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 25.dp, vertical = 2.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Card Image
            Image(
                painter = painterResource(imageRes),
                contentDescription = title,
                modifier = Modifier
                    .width(250.dp)
                    .height(150.dp),
                contentScale = ContentScale.Fit
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Got It Button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 25.dp)
                    .height(48.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(InRideColors.DarkBlue)
                    .clickable { onDismiss() },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Got it",
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 16.sp,
                    color = Color.White
                )
            }
        }
    }
}
