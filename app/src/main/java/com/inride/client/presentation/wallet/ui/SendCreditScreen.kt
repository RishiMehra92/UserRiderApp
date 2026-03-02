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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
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
import com.inride.client.presentation.theme.PoppinsButton
import com.inride.client.presentation.theme.PoppinsFamily
import com.inride.client.presentation.theme.PoppinsIconButton
import com.inride.client.presentation.theme.PoppinsText
import com.inride.client.presentation.theme.rememberAutoFocusRequester
import com.inride.client.presentation.theme.noRippleClickable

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

    val focusRequester = rememberAutoFocusRequester()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
        ) {
            // Toolbar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .background(Color.White)
                    .noRippleClickable { onBackClick() }
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(20.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_back_black_new),
                        contentDescription = "Back",
                        modifier = Modifier.size(20.dp)
                    )
                }

                PoppinsText(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    modifier = Modifier.padding(start = 4.dp)
                )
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
                    PoppinsText(
                        text = stringResource(R.string.enter_amount),
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 20.sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Currency + Amount input row
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        PoppinsText(
                            text = uiState.currency,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Color(0xFF888888)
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
                                color = InRideColors.Black
                            ),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            cursorBrush = SolidColor(InRideColors.DarkBlue),
                            decorationBox = { innerTextField ->
                                Box {
                                    if (uiState.amountText.isEmpty()) {
                                        PoppinsText(
                                            text = "0",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 40.sp,
                                            color = Color(0xFFCCCCCC)
                                        )
                                    }
                                    innerTextField()
                                }
                            },
                            modifier = Modifier
                                .width(120.dp)
                                .focusRequester(focusRequester)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))


                // Underline divider
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 25.dp)
                        .height(1.dp)
                        .background(Color(0xFFE7E7E7))
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Amount error
                AnimatedVisibility(visible = uiState.amountError != null) {
                    PoppinsText(
                        text = uiState.amountError ?: "",
                        fontSize = 13.sp,
                        color = InRideColors.Red,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                    )
                }

                Spacer(modifier = Modifier.height(15.dp))

                // Note section - when note is added
                AnimatedVisibility(visible = uiState.showNoteView) {
                    Column(modifier = Modifier.padding(horizontal = 25.dp)) {
                        Spacer(modifier = Modifier.height(8.dp))

                        PoppinsText(
                            text = stringResource(R.string.note_of_recipient),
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
                                PoppinsText(
                                    text = uiState.noteText,
                                    fontSize = 14.sp,
                                    color = Color.Black,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                // Add Note - pencil icon with divider
                AnimatedVisibility(visible = !uiState.showNoteView) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 25.dp)
                            .clickable { onAddNoteClick() },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.End
                    ) {
                        // Vertical divider line
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(24.dp)
                                .background(Color(0xFFE0E0E0))
                        )

                        Spacer(modifier = Modifier.width(12.dp))

                        // Pencil icon
                        Image(
                            painter = painterResource(R.drawable.ic_pencil),
                            contentDescription = "Add Note",
                            modifier = Modifier.size(20.dp),
                            colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(InRideColors.DarkBlue)
                        )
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

                        PoppinsText(
                            text = stringResource(R.string.send_credit_to),
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp,
                            color = InRideColors.GreyText
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        PoppinsText(
                            text = uiState.selectedName.ifEmpty { uiState.selectedPhone },
                            fontSize = 14.sp,
                            color = Color.Black
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        PoppinsText(
                            text = stringResource(R.string.change_contact),
                            fontSize = 14.sp,
                            color = InRideColors.DarkBlue,
                            modifier = Modifier.clickable { onChangeContactClick() }
                        )
                    }
                }
            }

            // Bottom button
            val buttonText = if (uiState.isContactSelected) {
                if (uiState.isSendCredits) stringResource(R.string.send_credit)
                else stringResource(R.string.send_request)
            } else {
                stringResource(R.string.done)
            }
            PoppinsButton(
                text = buttonText,
                onClick = onNextClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 25.dp)
                    .padding(bottom = 25.dp),
                fontWeight = FontWeight.SemiBold,
                isEnabled = uiState.isNextEnabled && !uiState.isLoading,
                isLoading = uiState.isLoading,
                disabledBackgroundColor = Color(0xFFB0B0C0)
            )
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
                PoppinsText(
                    text = "InRide",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(15.dp))

                PoppinsText(
                    text = message,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    color = Color(0xFF808080),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(20.dp))

                // OK button
                PoppinsButton(
                    text = stringResource(R.string.ok),
                    onClick = onOkClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp),
                    height = 35.dp,
                    fontSize = 14.sp
                )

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
                            PoppinsText(
                                text = stringResource(R.string.send_invites),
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
