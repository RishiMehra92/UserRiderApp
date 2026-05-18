package com.inride.client.presentation.adapters.ui

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.components.PoppinsText

class BottomSheetSTCPayCompose(
    private val context: Context
) {
    private var onBackClick: () -> Unit = {}
    private var onSubmitClick: (stcNumber: String) -> Unit = {}

    fun setCallbacks(
        onBack: () -> Unit,
        onSubmit: (String) -> Unit
    ) {
        this.onBackClick = onBack
        this.onSubmitClick = onSubmit
    }

    @Composable
    fun BottomSheetSTCPayContent() {
        val stcNumberState = remember { mutableStateOf(TextFieldValue("")) }
        val stcText = stcNumberState.value.text
        val isReady = stcText.isNotEmpty()

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(InRideColors.White)
                .padding(horizontal = 20.dp, vertical = 24.dp)
        ) {
            // Drag handle
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(bottom = 16.dp)
                    .height(4.dp)
                    .fillMaxWidth(0.15f)
                    .background(Color(0xFFDDDDDD), RoundedCornerShape(2.dp))
            )

            // Title
            PoppinsText(
                text = stringResource(R.string.confirm_your_stc_bank_number),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = InRideColors.Black,
                textAlign = TextAlign.Center
            )

            // STC number input
            BasicTextField(
                value = stcNumberState.value,
                onValueChange = { stcNumberState.value = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                textStyle = TextStyle(
                    fontSize = 22.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = InRideColors.Black
                ),
                decorationBox = { innerTextField ->
                    Column {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            if (stcText.isEmpty()) {
                                PoppinsText(
                                    text = stringResource(R.string.enter_stc_bank_number),
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFFAAAAAA)
                                )
                            }
                            innerTextField()
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(InRideColors.DarkBlue)
                        )
                    }
                }
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Note
            PoppinsText(
                text = stringResource(R.string.stcNote),
                modifier = Modifier.fillMaxWidth(),
                fontSize = 12.sp,
                fontWeight = FontWeight.Normal,
                color = Color(0xFF666666)
            )

            Spacer(modifier = Modifier.height(28.dp))

            // Back button (outlined)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .border(1.5.dp, InRideColors.DarkBlue, RoundedCornerShape(26.dp))
                    .clickable { onBackClick() },
                contentAlignment = Alignment.Center
            ) {
                PoppinsText(
                    text = stringResource(R.string.back),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = InRideColors.DarkBlue
                )
            }

            // Send Request button — only shown once user starts typing
            if (isReady) {
                Spacer(modifier = Modifier.height(12.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .background(InRideColors.DarkBlue, RoundedCornerShape(26.dp))
                        .clickable { onSubmitClick(stcText) },
                    contentAlignment = Alignment.Center
                ) {
                    PoppinsText(
                        text = stringResource(R.string.send_request),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = InRideColors.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
