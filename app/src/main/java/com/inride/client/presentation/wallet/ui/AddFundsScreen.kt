package com.inride.client.presentation.wallet.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsFamily

// ─────────────────────────────────────────────────────────────
// UI State
// ─────────────────────────────────────────────────────────────

data class AmountOption(
    val amount: Int,
    val imageUrl: String,
    val isSelected: Boolean = false
)

data class AddFundsUiState(
    val amountText: String = "",
    val currency: String = "",
    val amountOptions: List<AmountOption> = emptyList(),
    val selectedOptionIndex: Int = -1,
    val isLoading: Boolean = false,
    val isButtonsEnabled: Boolean = false,
    val buttonLabel: String = ""
)

// ─────────────────────────────────────────────────────────────
// Main Screen
// ─────────────────────────────────────────────────────────────

@Composable
fun AddFundsScreen(
    uiState: AddFundsUiState,
    onBackClick: () -> Unit,
    onAmountChange: (String) -> Unit,
    onAmountOptionClick: (Int) -> Unit,
    onPayWithCardClick: () -> Unit,
    onPayWithSTCClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .imePadding()
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // ── Toolbar ──
            AddFundsToolbar(onBackClick = onBackClick)

            // ── Enter Amount Section ──
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.enter_amount),
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = InRideColors.Black,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(5.dp))

                Text(
                    text = uiState.currency.ifEmpty { "SAR" },
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = InRideColors.Black,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(5.dp))

                // Amount input
                BasicTextField(
                    value = uiState.amountText,
                    onValueChange = { newValue ->
                        if (newValue.length <= 5 && newValue.all { it.isDigit() }) {
                            onAmountChange(newValue)
                        }
                    },
                    textStyle = TextStyle(
                        fontFamily = PoppinsFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 28.sp,
                        color = InRideColors.Black,
                        textAlign = TextAlign.Center
                    ),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    cursorBrush = SolidColor(InRideColors.DarkBlue),
                    decorationBox = { innerTextField ->
                        Box(contentAlignment = Alignment.Center) {
                            if (uiState.amountText.isEmpty()) {
                                Text(
                                    text = "50.00",
                                    fontFamily = PoppinsFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 28.sp,
                                    color = Color(0xFFBBBBBB),
                                    textAlign = TextAlign.Center
                                )
                            }
                            innerTextField()
                        }
                    },
                    modifier = Modifier.width(150.dp)
                )

                // Underline
                Box(
                    modifier = Modifier
                        .width(100.dp)
                        .height(1.dp)
                        .background(InRideColors.Black)
                )

                Spacer(modifier = Modifier.height(20.dp))

                // ── "or" Divider ──
                OrDivider()
            }

            Spacer(modifier = Modifier.height(10.dp))

            // ── Amount Options List ──
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 15.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(uiState.amountOptions) { index, option ->
                    AmountOptionItem(
                        option = option,
                        onClick = { onAmountOptionClick(index) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // ── Bottom Buttons ──
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 15.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Pay with Card button
                PayButton(
                    text = uiState.buttonLabel.ifEmpty { stringResource(R.string.add) },
                    isEnabled = uiState.isButtonsEnabled,
                    onClick = onPayWithCardClick,
                    modifier = Modifier.weight(1f)
                )

                // STC Pay button
                PayButton(
                    text = "STC Pay",
                    isEnabled = uiState.isButtonsEnabled,
                    onClick = onPayWithSTCClick,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // ── Loading Overlay ──
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.3f)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = InRideColors.DarkBlue,
                    modifier = Modifier.size(60.dp)
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// Toolbar
// ─────────────────────────────────────────────────────────────

@Composable
private fun AddFundsToolbar(onBackClick: () -> Unit) {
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
            text = stringResource(R.string.addbalance),
            fontFamily = PoppinsFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = InRideColors.Black,
            modifier = Modifier.padding(start = 4.dp)
        )
    }
}

// ─────────────────────────────────────────────────────────────
// "or" Divider
// ─────────────────────────────────────────────────────────────

@Composable
private fun OrDivider() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 45.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(0.5.dp)
                .background(Color(0xFF888888))
        )

        Text(
            text = stringResource(R.string.or),
            fontFamily = PoppinsFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 14.sp,
            color = Color(0xFF888888),
            modifier = Modifier.padding(horizontal = 5.dp)
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .height(0.5.dp)
                .background(Color(0xFF888888))
        )
    }
}

// ─────────────────────────────────────────────────────────────
// Amount Option Item (image card)
// ─────────────────────────────────────────────────────────────

@Composable
private fun AmountOptionItem(
    option: AmountOption,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .then(
                if (option.isSelected) {
                    Modifier.border(2.dp, InRideColors.DarkBlue, RoundedCornerShape(8.dp))
                } else {
                    Modifier
                }
            )
            .clickable { onClick() }
    ) {
        AsyncImage(
            model = option.imageUrl,
            contentDescription = "Amount ${option.amount}",
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp)),
            contentScale = ContentScale.FillWidth
        )

        // Selected indicator
        if (option.isSelected) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .size(24.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(InRideColors.DarkBlue),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "✓",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// Pay Button
// ─────────────────────────────────────────────────────────────

@Composable
private fun PayButton(
    text: String,
    isEnabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = if (isEnabled) InRideColors.DarkBlue else Color(0xFFCCCCCC)
    val textColor = if (isEnabled) Color.White else Color(0xFFFFFFFF)

    Box(
        modifier = modifier
            .height(45.dp)
            .clip(RoundedCornerShape(23.dp))
            .background(bgColor)
            .clickable(enabled = isEnabled) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontFamily = PoppinsFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = textColor,
            textAlign = TextAlign.Center
        )
    }
}
