package com.inride.client.presentation.activity.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.painterResource
import com.inride.client.R
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsButton
import com.inride.client.presentation.theme.PoppinsText

import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import android.content.Context

object SendEmailScreenHelper {
    @JvmStatic
    fun setupSendEmailScreen(
        composeView: ComposeView,
        title: String,
        onBackClick: () -> Unit,
        onSubmitClick: (String) -> Unit
    ) {
        composeView.apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                SendEmailScreen(
                    title = title,
                    onBackClick = onBackClick,
                    onSubmitClick = onSubmitClick
                )
            }
        }
    }
}

@Composable
fun SendEmailScreen(
    title: String = "Send Email",
    onBackClick: () -> Unit,
    onSubmitClick: (message: String) -> Unit
) {
    var message by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(InRideColors.White)
    ) {
        // Top bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .background(InRideColors.White)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_back_black_new),
                contentDescription = "Back",
                tint = InRideColors.Black,
                modifier = Modifier
                    .size(24.dp)
                    .clickable { onBackClick() }
            )
            PoppinsText(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = InRideColors.Black,
                modifier = Modifier.padding(start = 16.dp)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 25.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Description text
            PoppinsText(
                text = "Send us an email",
                modifier = Modifier
                    .padding(top = 15.dp)
                    .fillMaxWidth(),
                fontSize = 15.sp,
                fontWeight = FontWeight.Normal,
                color = Color(0xFF8A8A8A)
            )

            // Message input
            OutlinedTextField(
                value = message,
                onValueChange = { newValue ->
                    message = newValue
                    if (newValue.length > 0) {
                        errorMessage = ""
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
                    .padding(top = 10.dp),
                placeholder = {
                    Text(
                        text = "Write notes here",
                        color = Color(0xFFB0B0B0)
                    )
                },
                textStyle = androidx.compose.material3.LocalTextStyle.current.copy(
                    fontSize = 18.sp,
                    color = InRideColors.Black
                )
            )

            // Error text
            if (errorMessage.isNotEmpty()) {
                PoppinsText(
                    text = errorMessage,
                    modifier = Modifier.padding(top = 20.dp),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Normal,
                    color = InRideColors.Red
                )
            }

            // Submit button
            PoppinsButton(
                text = "Send Email",
                onClick = {
                    when {
                        message.length <= 0 -> {
                            errorMessage = "Please fill in required information"
                        }
                        message.length > 1000 -> {
                            errorMessage = "Message cannot exceed 1000 characters"
                        }
                        else -> {
                            errorMessage = ""
                            onSubmitClick(message)
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = 20.dp,
                        end = 20.dp,
                        top = 25.dp
                    ),
                backgroundColor = InRideColors.DarkBlue,
                textColor = InRideColors.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}