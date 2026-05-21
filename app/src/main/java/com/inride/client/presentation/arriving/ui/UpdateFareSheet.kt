package com.inride.client.presentation.arriving.ui

import com.inride.client.core.util.CurrencyUtils.formatCurrencyAmount
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.components.PoppinsButton
import com.inride.client.presentation.components.PoppinsText

/**
 * Bottom sheet for the "Fare Offer" / "Update Fare" feature.
 * Allows the user to enter a new fare amount higher than the current one.
 */
@Composable
fun UpdateFareSheet(
    currentFare: String,
    currency: String,
    onConfirm: (newFare: String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    var fareValue by remember { mutableStateOf("") }
    val currentAmount = currentFare.toDoubleOrNull() ?: 0.0
    val enteredAmount = fareValue.toDoubleOrNull() ?: 0.0
    val isAmountValid = enteredAmount > currentAmount

    Column(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer(clip = false)
            .drawBehind {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.5f),
                            Color.Transparent
                        ),
                        startY = -40f,
                        endY = 0f
                    )
                )
            }
            .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
            .background(Color.White)
            .padding(bottom = 32.dp)
            .navigationBarsPadding()
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
        ) {
            // Drag handle
            Spacer(modifier = Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .width(40.dp)
                    .height(5.dp)
                    .clip(RoundedCornerShape(2.5.dp))
                    .background(Color(0xFFE0E0E0))
                    .align(Alignment.CenterHorizontally)
            )

            Spacer(modifier = Modifier.height(24.dp))

            PoppinsText(
                text = stringResource(R.string.offer_your_fare),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )

            PoppinsText(
                text = stringResource(R.string.fare_offer_description),
                fontSize = 14.sp,
                color = Color.Gray,
                modifier = Modifier.padding(top = 4.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Current fare display
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFF1F3FD))
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                PoppinsText(text = stringResource(R.string.current_fare), color = Color.Gray)
                PoppinsText(
                    text = formatCurrencyAmount(LocalContext.current, currentFare.toString(), currency),
                    fontWeight = FontWeight.SemiBold,
                    color = Color.Black
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Input field
            OutlinedTextField(
                value = fareValue,
                onValueChange = { if (it.length <= 6) fareValue = it },
                label = { PoppinsText(stringResource(R.string.enter_your_offer)) },
                prefix = { PoppinsText("$currency ", fontWeight = FontWeight.Bold) },
                placeholder = { PoppinsText("0.00") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = InRideColors.DarkBlue,
                    unfocusedBorderColor = Color(0xFFE0E0E0)
                )
            )

            if (fareValue.isNotEmpty() && !isAmountValid) {
                PoppinsText(
                    text = stringResource(R.string.offer_too_low_error, currency, currentFare),
                    color = Color.Red,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 4.dp, start = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                PoppinsButton(
                    text = stringResource(R.string.cancel),
                    onClick = onDismiss,
                    backgroundColor = Color.White,
                    textColor = Color.Black,
                    borderColor = Color(0xFFE0E0E0),
                    modifier = Modifier.weight(1f)
                )

                PoppinsButton(
                    text = stringResource(R.string.confirm),
                    onClick = { if (isAmountValid) onConfirm(fareValue) },
                    backgroundColor = if (isAmountValid) InRideColors.DarkBlue else Color.LightGray,
                    textColor = Color.White,
                    isEnabled = isAmountValid,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
