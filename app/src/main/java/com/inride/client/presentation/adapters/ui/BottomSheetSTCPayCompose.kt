package com.inride.client.presentation.adapters.ui

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.components.PoppinsText

class BottomSheetSTCPayCompose(
    private val context: Context,
    private val noteText: String = "Please enter valid amount"
) {
    private var onBackClick: () -> Unit = {}
    private var onSubmitClick: (stcNumber: String) -> Unit = { }
    private var isLoading: Boolean = false

    fun setCallbacks(
        onBack: () -> Unit,
        onSubmit: (String) -> Unit
    ) {
        this.onBackClick = onBack
        this.onSubmitClick = onSubmit
    }

    fun setLoading(loading: Boolean) {
        isLoading = loading
    }

    @Composable
    fun BottomSheetSTCPayContent() {
        val stcNumberState = remember { mutableStateOf(TextFieldValue("")) }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(InRideColors.White)
        ) {
            // Scrollable content area
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(10.dp)
                    .background(InRideColors.White)
            ) {
                // Header title
                PoppinsText(
                    text = "Confirm STC Pay",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 40.dp),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = InRideColors.Black,
                    textAlign = TextAlign.Center
                )

                // STC Number TextField
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 40.dp)
                ) {
                    BasicTextField(
                        value = stcNumberState.value,
                        onValueChange = {
                            if (it.text.length <= 10) {
                                stcNumberState.value = it
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(InRideColors.White),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        decorationBox = { innerTextField ->
                            if (stcNumberState.value.text.isEmpty()) {
                                PoppinsText(
                                    text = "05132435435",
                                    fontSize = 30.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF888888)
                                )
                            }
                            innerTextField()
                        }
                    )
                    PoppinsText(
                        text = stcNumberState.value.text,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold,
                        color = InRideColors.Black,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                // Divider
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(Color(0xFFE7E7E7))
                        .padding(horizontal = 10.dp)
                )

                // Note text
                PoppinsText(
                    text = noteText,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp, 8.dp, 10.dp, 5.dp),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Normal,
                    color = Color(0xFF666666)
                )
            }

            // Button bar at bottom
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp, 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Back button
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(55.dp)
                        .background(
                            color = Color(0xFFEEEEEE),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .padding(end = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    PoppinsText(
                        text = "Back",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF666666),
                        modifier = Modifier.padding(4.dp)
                    )
                }

                // Submit button
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(55.dp)
                        .background(
                            color = if (stcNumberState.value.text.length == 10)
                                InRideColors.BlueLight
                            else
                                Color(0xFFB0B0B0),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .padding(start = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    PoppinsText(
                        text = "Send Request",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = InRideColors.White,
                        modifier = Modifier.padding(4.dp)
                    )
                }
            }
        }
    }
}
