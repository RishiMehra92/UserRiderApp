package com.inride.client.presentation.offeryourfare.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsFamily
import com.inride.client.presentation.components.PoppinsText

@Composable
fun FareInputField(
    currency: String,
    fareText: String,
    errorMessage: String?,
    onFareTextChanged: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .width(IntrinsicSize.Min)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFFE8EAF0), RoundedCornerShape(12.dp))
                .padding(horizontal = 24.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            androidx.compose.runtime.CompositionLocalProvider(
                androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Ltr
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PoppinsText(
                        text = currency,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = InRideColors.DarkBlue
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    BasicTextField(
                        value = fareText,
                        onValueChange = { newValue ->
                            val filtered = newValue.filter { it.isDigit() }.take(4)
                            onFareTextChanged(filtered)
                        },
                        textStyle = TextStyle(
                            fontFamily = PoppinsFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 28.sp,
                            color = InRideColors.DarkBlue,
                            textAlign = TextAlign.Start
                        ),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        cursorBrush = SolidColor(InRideColors.DarkBlue),
                        modifier = Modifier.widthIn(min = 24.dp)
                    )
                }
            }
        }

        if (!errorMessage.isNullOrEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            PoppinsText(
                text = errorMessage,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = InRideColors.Red,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp)
            )
        }
    }
}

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
//        PoppinsText(
//            text = stringResource(R.string.adjust_your_fare),
//            fontSize = 16.sp,
//            fontWeight = FontWeight.Medium,
//            color = Color(0xFF818391),
//            textAlign = TextAlign.Center
//        )

        Spacer(modifier = Modifier.height(20.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                PoppinsText(
                    text = stringResource(R.string.min_label),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    color = InRideColors.DarkBlue
                )
                PoppinsText(
                    text = stringResource(R.string.max_label),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    color = InRideColors.DarkBlue
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            val range = minFare.toFloat()..maxFare.toFloat()
            val sliderColors = SliderDefaults.colors(
                activeTrackColor = Color(0xFFE0E0E0),
                inactiveTrackColor = Color(0xFFE0E0E0),
                thumbColor = Color.Transparent
            )
            Slider(
                value = currentFare.toFloat().coerceIn(range.start, range.endInclusive),
                onValueChange = { onFareChanged(it.toInt()) },
                valueRange = range,
                modifier = Modifier.fillMaxWidth(),
                colors = sliderColors,
                thumb = {
                    Box(
                        modifier = Modifier
                            .shadow(elevation = 4.dp, shape = RoundedCornerShape(11.dp))
                            .size(width = 36.dp, height = 22.dp)
                            .background(
                                color = InRideColors.BlueLight,
                                shape = RoundedCornerShape(11.dp)
                            )
                    )
                },
                track = { sliderState ->
                    SliderDefaults.Track(
                        sliderState = sliderState,
                        modifier = Modifier.height(8.dp),
                        colors = sliderColors,
                        thumbTrackGapSize = 0.dp
                    )
                }
            )
        }
    }
}

@Composable
fun FareMessageSection(
    title: String,
    description: String,
    isError: Boolean,
    modifier: Modifier = Modifier
) {
    // If it's an error, don't show the message (as requested: "error wala message nahi dikhana hai")
    if (isError) return

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (title.isNotEmpty()) {
            PoppinsText(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF818391),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (description.isNotEmpty()) {
            Spacer(modifier = Modifier.height(4.dp))
            PoppinsText(
                text = description,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF818391),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
