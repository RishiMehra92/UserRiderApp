package com.inride.client.presentation.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsText

@Composable
fun AdddNoteLayout(
    onNoteChanged: (String) -> Unit = {},
    onDoneClick: () -> Unit = {}
) {
    var noteText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(InRideColors.White)
            .verticalScroll(rememberScrollState())
            .padding(25.dp)
    ) {
        // Note input
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .background(
                    color = InRideColors.White,
                    shape = RoundedCornerShape(8.dp)
                )
                .padding(0.dp),
            contentAlignment = Alignment.TopStart
        ) {
            BasicTextField(
                value = noteText,
                onValueChange = {
                    noteText = it
                    onNoteChanged(it)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .padding(20.dp),
                textStyle = TextStyle(
                    fontSize = 18.sp,
                    color = InRideColors.Black
                )
            )
        }

        // Done button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(0.dp, 25.dp)
                .height(60.dp)
                .background(
                    color = InRideColors.BlueLight,
                    shape = RoundedCornerShape(8.dp)
                )
                .clickable { onDoneClick() },
            contentAlignment = Alignment.Center
        ) {
            PoppinsText(
                text = "DONE",
                fontSize = 16.sp,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Medium,
                color = InRideColors.White
            )
        }
    }
}
