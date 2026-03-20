package com.inride.client.presentation.offeryourfare.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsFamily
import com.inride.client.presentation.theme.PoppinsText

// ═══════════════════════════════════════════════════════════════
// Data classes
// ═══════════════════════════════════════════════════════════════

data class OfferFareUiState(
    val title: String = "Offer your fare",
    val currentFare: Int = 0,
    val minFare: Int = 0,
    val maxFare: Int = 1,
    val currency: String = "",
    val isSarCurrency: Boolean = false,
    val recommendedTitle: String = "",
    val recommendedDesc: String = "",
    val errorTitle: String = "",
    val errorDesc: String = "",
    val isError: Boolean = false,
    val isLoading: Boolean = false,
    val bannerImageUrl: String = ""
)

data class OfferFareCallbacks(
    val onFareChanged: (Int) -> Unit = {},
    val onFareTextChanged: (String) -> Unit = {},
    val onConfirmClick: () -> Unit = {},
    val onBackClick: () -> Unit = {}
)

// ═══════════════════════════════════════════════════════════════
// Fare Input Field (currency + editable fare)
// ═══════════════════════════════════════════════════════════════

@Composable
fun FareInputField(
    currency: String,
    fareText: String,
    onFareTextChanged: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .border(2.dp, InRideColors.DarkBlue, RoundedCornerShape(12.dp))
            .padding(horizontal = 20.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            PoppinsText(
                text = currency,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = InRideColors.Black
            )
            Spacer(modifier = Modifier.width(4.dp))
            BasicTextField(
                value = fareText,
                onValueChange = { newValue ->
                    // Only allow digits, max 4 chars
                    val filtered = newValue.filter { it.isDigit() }.take(4)
                    onFareTextChanged(filtered)
                },
                textStyle = TextStyle(
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    color = InRideColors.Black
                ),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                cursorBrush = SolidColor(InRideColors.Black),
                modifier = Modifier.width(80.dp)
            )
        }
    }
}

// ═══════════════════════════════════════════════════════════════
// Fare Slider with +/- buttons
// ═══════════════════════════════════════════════════════════════

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FareSlider(
    currentFare: Int,
    minFare: Int,
    maxFare: Int,
    onFareChanged: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        PoppinsText(
            text = "Adjust your fare",
            fontSize = 14.sp,
            color = InRideColors.GreyText,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Minus button
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .clickable {
                        val newFare = (currentFare - 1).coerceAtLeast(minFare - 1)
                        onFareChanged(newFare)
                    }
                    .padding(4.dp),
                contentAlignment = Alignment.Center
            ) {
                PoppinsText(
                    text = "—",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = InRideColors.DarkBlue
                )
            }

            // Slider
            val range = (minFare - 1).toFloat()..(maxFare + 1).toFloat()
            Slider(
                value = currentFare.toFloat().coerceIn(range.start, range.endInclusive),
                onValueChange = { onFareChanged(it.toInt()) },
                valueRange = range,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp),
                colors = SliderDefaults.colors(
                    thumbColor = InRideColors.DarkBlue,
                    activeTrackColor = InRideColors.DarkBlue,
                    inactiveTrackColor = Color(0xFFE0E0E0)
                )
            )

            // Plus button
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .clickable {
                        val newFare = (currentFare + 1).coerceAtMost(maxFare + 1)
                        onFareChanged(newFare)
                    }
                    .padding(4.dp),
                contentAlignment = Alignment.Center
            ) {
                PoppinsText(
                    text = "+",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = InRideColors.DarkBlue
                )
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════
// Fare validation messages
// ═══════════════════════════════════════════════════════════════

@Composable
fun FareMessageSection(
    title: String,
    description: String,
    isError: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (title.isNotEmpty()) {
            PoppinsText(
                text = title,
                fontSize = 14.sp,
                color = if (isError) InRideColors.Red else InRideColors.GreyText,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (description.isNotEmpty()) {
            Spacer(modifier = Modifier.height(4.dp))
            PoppinsText(
                text = description,
                fontSize = 14.sp,
                color = InRideColors.GreyText,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
