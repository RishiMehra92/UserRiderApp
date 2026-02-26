package com.inride.client.presentation.wallet.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsFamily

data class SendCreditUiState(
    val amountText: String = "",
    val currency: String = "SAR",
    val selectedName: String = "",
    val selectedPhone: String = "",
    val noteText: String = "",
    val isContactSelected: Boolean = false,
    val showNoteView: Boolean = false,
    val amountError: String? = null,
    val isNextEnabled: Boolean = false,
    val isLoading: Boolean = false,
    val isSendCredits: Boolean = true,
    val dialogMessage: String? = null,
    val showInviteInDialog: Boolean = false
)

@Composable
fun SendCreditScreen(
    uiState: SendCreditUiState,
    onBackClick: () -> Unit,
    onAmountChange: (String) -> Unit,
    onAddNoteClick: () -> Unit,
    onViewNoteClick: () -> Unit,
    onChangeContactClick: () -> Unit,
    onNextClick: () -> Unit,
    onDialogDismiss: () -> Unit,
    onSendInviteClick: () -> Unit
) {
    val title = if (uiState.isSendCredits) {
        stringResource(R.string.send_credits)
    } else {
        stringResource(R.string.request_credits)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Toolbar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .background(Color.White),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_back_black_new),
                    contentDescription = "Back",
                    modifier = Modifier
                        .padding(start = 16.dp)
                        .size(24.dp)
                        .clickable { onBackClick() }
                )
                Text(
                    text = title,
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 18.sp,
                    color = Color.Black,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 16.dp),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier
                    .size(24.dp)
                    .padding(end = 16.dp))
            }

            // Scrollable content
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            ) {
                Spacer(modifier = Modifier.height(25.dp))

                // Enter Amount section
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(R.string.enter_amount),
                        fontFamily = PoppinsFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 20.sp,
                        color = Color(0xFF3C3C3C)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Currency + Amount input row
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = uiState.currency,
                            fontFamily = PoppinsFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Color(0xFF999999)
                        )

                        Spacer(modifier = Modifier.width(10.dp))

                        BasicTextField(
                            value = uiState.amountText,
                            onValueChange = { newValue ->
                                if (newValue.length <= 3 && newValue.all { it.isDigit() }) {
                                    onAmountChange(newValue)
                                }
                            },
                            textStyle = TextStyle(
                                fontFamily = PoppinsFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 40.sp,
                                color = Color.Black
                            ),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            cursorBrush = SolidColor(Color.Black),
                            decorationBox = { innerTextField ->
                                Box {
                                    if (uiState.amountText.isEmpty()) {
                                        Text(
                                            text = "0",
                                            fontFamily = PoppinsFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 40.sp,
                                            color = Color(0xFF999999)
                                        )
                                    }
                                    innerTextField()
                                }
                            },
                            modifier = Modifier.width(120.dp)
                        )
                    }
                }

                // Underline divider
                Box(
                    modifier = Modifier
                        .width(200.dp)
                        .height(1.dp)
                        .align(Alignment.CenterHorizontally)
                        .background(Color(0xFFE7E7E7))
                )

                // Amount error
                AnimatedVisibility(visible = uiState.amountError != null) {
                    Text(
                        text = uiState.amountError ?: "",
                        fontFamily = PoppinsFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 13.sp,
                        color = Color(0xFFE53935),
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                    )
                }

                // Note section - when note is added
                AnimatedVisibility(visible = uiState.showNoteView) {
                    Column(modifier = Modifier.padding(horizontal = 25.dp)) {
                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = stringResource(R.string.note_of_recipient),
                            fontFamily = PoppinsFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp,
                            color = InRideColors.GreyText
                        )

                        Spacer(modifier = Modifier.height(5.dp))

                        // Note display box (clickable to edit)
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .clickable { onViewNoteClick() },
                            shape = RoundedCornerShape(8.dp),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp, Color(0xFFE0E0E0)
                            )
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 15.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                Text(
                                    text = uiState.noteText,
                                    fontFamily = PoppinsFamily,
                                    fontWeight = FontWeight.Normal,
                                    fontSize = 14.sp,
                                    color = Color.Black,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                // Add Note button - when no note yet
                AnimatedVisibility(visible = !uiState.showNoteView) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 25.dp)
                            .padding(top = 8.dp)
                            .height(45.dp)
                            .background(
                                InRideColors.DarkBlue,
                                RoundedCornerShape(28.dp)
                            )
                            .clickable { onAddNoteClick() },
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Image(
                                painter = painterResource(R.drawable.add_pencil),
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                                colorFilter = ColorFilter.tint(Color.White)

                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.add_note),
                                fontFamily = PoppinsFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 16.sp,
                                color = Color.White
                            )
                        }
                    }
                }

                // Contact section - visible after contact selected
                AnimatedVisibility(visible = uiState.isContactSelected) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 25.dp)
                    ) {
                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = stringResource(R.string.send_credit_to),
                            fontFamily = PoppinsFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp,
                            color = InRideColors.GreyText
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = uiState.selectedName.ifEmpty { uiState.selectedPhone },
                            fontFamily = PoppinsFamily,
                            fontWeight = FontWeight.Normal,
                            fontSize = 14.sp,
                            color = Color.Black
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = stringResource(R.string.change_contact),
                            fontFamily = PoppinsFamily,
                            fontWeight = FontWeight.Normal,
                            fontSize = 14.sp,
                            color = InRideColors.DarkBlue,
                            modifier = Modifier.clickable { onChangeContactClick() }
                        )
                    }
                }
            }

            // Bottom button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 25.dp)
                    .padding(bottom = 25.dp)
                    .height(45.dp)
                    .background(
                        if (uiState.isNextEnabled) InRideColors.DarkBlue
                        else Color(0xFFB0B0C0),
                        RoundedCornerShape(28.dp)
                    )
                    .clickable(enabled = uiState.isNextEnabled && !uiState.isLoading) {
                        onNextClick()
                    },
                contentAlignment = Alignment.Center
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier.size(30.dp),
                        strokeWidth = 3.dp
                    )
                } else {
                    val buttonText = if (uiState.isContactSelected) {
                        if (uiState.isSendCredits) stringResource(R.string.send_credit)
                        else stringResource(R.string.send_request)
                    } else {
                        stringResource(R.string.done)
                    }
                    Text(
                        text = buttonText,
                        fontFamily = PoppinsFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 16.sp,
                        color = Color.White
                    )
                }
            }
        }

        // Issue dialog
        if (uiState.dialogMessage != null) {
            IssueDialog(
                message = uiState.dialogMessage,
                showInvite = uiState.showInviteInDialog,
                onOkClick = onDialogDismiss,
                onSendInviteClick = onSendInviteClick
            )
        }
    }
}

@Composable
private fun IssueDialog(
    message: String,
    showInvite: Boolean,
    onOkClick: () -> Unit,
    onSendInviteClick: () -> Unit
) {
    Dialog(
        onDismissRequest = { },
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
                Text(
                    text = "InRide",
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = Color.Black,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(15.dp))

                Text(
                    text = message,
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    color = Color(0xFF808080),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(20.dp))

                // OK button
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp)
                        .height(35.dp)
                        .background(InRideColors.DarkBlue, RoundedCornerShape(28.dp))
                        .clickable { onOkClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.ok),
                        fontFamily = PoppinsFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color.White
                    )
                }

                // Send invite button
                if (showInvite) {
                    Spacer(modifier = Modifier.height(10.dp))

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp)
                            .height(35.dp)
                            .clickable { onSendInviteClick() },
                        shape = RoundedCornerShape(28.dp),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp, Color(0xFFE0E0E0)
                        ),
                        color = Color.White
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = stringResource(R.string.send_invites),
                                fontFamily = PoppinsFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Color.Black
                            )
                        }
                    }
                }
            }
        }
    }
}
