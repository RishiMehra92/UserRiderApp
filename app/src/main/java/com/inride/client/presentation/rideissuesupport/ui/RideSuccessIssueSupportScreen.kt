package com.inride.client.presentation.rideissuesupport.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsButton
import com.inride.client.presentation.theme.PoppinsFamily
import com.inride.client.presentation.theme.PoppinsIconButton
import com.inride.client.presentation.theme.PoppinsText
import com.inride.client.presentation.theme.noRippleClickable

// ─── UI State ────────────────────────────────────────────────
data class RideSuccessIssueUiState(
    val issueHeading: String = "",
    val description: String = "",
    val feedbackText: String = "",
    val errorMessage: String? = null,
    val isLoading: Boolean = false,
    val showCallDriver: Boolean = true,
    val showSuccessDialog: Boolean = false
)

// ─── Screen ──────────────────────────────────────────────────

@Composable
fun RideSuccessIssueSupportScreen(
    uiState: RideSuccessIssueUiState,
    onBackClick: () -> Unit,
    onFeedbackChange: (String) -> Unit,
    onSubmitClick: () -> Unit,
    onCallDriverClick: () -> Unit,
    onSuccessDialogOk: () -> Unit
) {
    val editProfileColor = Color(0xFF8C8C8C)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {

            // ── Toolbar ──────────────────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .noRippleClickable({
                        onBackClick()
                    })
                    .background(Color.White)
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
//                    modifier = Modifier
//                        .size(48.dp)
//                        .noRippleClickable { onBackClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_back_black_new),
                        contentDescription = "Back",
                        modifier = Modifier.size(22.dp)
                    )
                }
                PoppinsText(
                    text = stringResource(R.string.support_main_title),
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = InRideColors.DarkBlue
                )
            }

            // ── Content ──────────────────────────────────────────
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(top = 20.dp)
            ) {
                // Issue title
                PoppinsText(
                    text = uiState.issueHeading,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = InRideColors.Black
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Description
                PoppinsText(
                    text = uiState.description,
                    fontSize = 14.sp,
                    color = editProfileColor,
                    lineHeight = 22.sp
                )

                Spacer(modifier = Modifier.height(15.dp))

                // Feedback text field
                BasicTextField(
                    value = uiState.feedbackText,
                    onValueChange = onFeedbackChange,
                    textStyle = TextStyle(
                        fontFamily = PoppinsFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 14.sp,
                        color = InRideColors.Black
                    ),
                    cursorBrush = SolidColor(InRideColors.Black),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFF5F5F5))
                        .padding(15.dp),
                    decorationBox = { innerTextField ->
                        Box {
                            if (uiState.feedbackText.isEmpty()) {
                                PoppinsText(
                                    text = stringResource(R.string.leave_a_comment),
                                    color = Color(0xFFAAAAAA),
                                    fontSize = 14.sp
                                )
                            }
                            innerTextField()
                        }
                    }
                )

                // Error message
                if (uiState.errorMessage != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    PoppinsText(
                        text = uiState.errorMessage,
                        fontSize = 13.sp,
                        color = InRideColors.Red
                    )
                }

                Spacer(modifier = Modifier.height(25.dp))

                // Submit button
                PoppinsButton(
                    text = stringResource(R.string.submit),
                    onClick = onSubmitClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    fontWeight = FontWeight.Bold
                )

                // Call Driver button
                if (uiState.showCallDriver) {
                    Spacer(modifier = Modifier.height(15.dp))

                    PoppinsIconButton(
                        text = stringResource(R.string.call_driver),
                        onClick = onCallDriverClick,
                        backgroundColor = Color(R.color.dark_blue),
                        textColor = Color(R.color.white),
                        roundEdge = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        fontWeight = FontWeight.Bold,
                        iconRes = R.drawable.ic_phone_white
                    )
                }

                Spacer(modifier = Modifier.height(25.dp))
            }
        }

        // ── Loading overlay ──────────────────────────────────────
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(50.dp),
                    color = InRideColors.DarkBlue
                )
            }
        }

        // ── Success Dialog ───────────────────────────────────────
        if (uiState.showSuccessDialog) {
            SubmitSuccessDialog(onOkClick = onSuccessDialogOk)
        }
    }
}

// ─── Success Dialog ──────────────────────────────────────────

@Composable
private fun SubmitSuccessDialog(onOkClick: () -> Unit) {
    Dialog(
        onDismissRequest = { /* non-cancellable */ },
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false)
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color.White,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(27.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                PoppinsText(
                    text = stringResource(R.string.thanks),
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = InRideColors.Black
                )

                Spacer(modifier = Modifier.height(15.dp))

                PoppinsText(
                    text = stringResource(R.string.we_have_received_),
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    color = Color(0xFF808080),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )

                Spacer(modifier = Modifier.height(20.dp))

                PoppinsButton(
                    text = stringResource(R.string.ok),
                    onClick = onOkClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp),
                    height = 35.dp,
                    fontSize = 14.sp
                )
            }
        }
    }
}
