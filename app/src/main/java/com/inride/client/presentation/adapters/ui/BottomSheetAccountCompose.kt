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
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.components.PoppinsText

class BottomSheetAccountCompose(
    private val context: Context
) {
    private var onBackClick: () -> Unit = {}
    private var onSubmitClick: (accountName: String, iban: String) -> Unit = { _, _ -> }
    private var isLoading: Boolean = false

    fun setCallbacks(
        onBack: () -> Unit,
        onSubmit: (String, String) -> Unit
    ) {
        this.onBackClick = onBack
        this.onSubmitClick = onSubmit
    }

    fun setLoading(loading: Boolean) {
        isLoading = loading
    }

    @Composable
    fun BottomSheetAccountContent() {
        val accountNameState = remember { mutableStateOf(TextFieldValue("")) }
        val ibanState = remember { mutableStateOf(TextFieldValue("")) }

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
                    text = "Confirm Bank Account",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 40.dp),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = InRideColors.Black,
                    textAlign = TextAlign.Center
                )

                // Account Name TextField
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 40.dp)
                ) {
                    BasicTextField(
                        value = accountNameState.value,
                        onValueChange = { accountNameState.value = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(InRideColors.White),
                        singleLine = true,
                        decorationBox = { innerTextField ->
                            if (accountNameState.value.text.isEmpty()) {
                                PoppinsText(
                                    text = "Account Name",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFF888888)
                                )
                            }
                            innerTextField()
                        }
                    )
                    PoppinsText(
                        text = accountNameState.value.text,
                        fontSize = 16.sp,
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

                // IBAN TextField
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 20.dp)
                ) {
                    BasicTextField(
                        value = ibanState.value,
                        onValueChange = { ibanState.value = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(InRideColors.White),
                        singleLine = true,
                        decorationBox = { innerTextField ->
                            if (ibanState.value.text.isEmpty()) {
                                PoppinsText(
                                    text = "IBAN Number",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFF888888)
                                )
                            }
                            innerTextField()
                        }
                    )
                    PoppinsText(
                        text = ibanState.value.text,
                        fontSize = 16.sp,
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
                            color = InRideColors.BlueLight,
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
