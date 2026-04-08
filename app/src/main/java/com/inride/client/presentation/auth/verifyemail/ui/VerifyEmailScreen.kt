package com.inride.client.presentation.auth.verifyemail.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsText
import com.inride.client.presentation.theme.PoppinsButton
import com.inride.client.presentation.theme.PoppinsFamily
import com.inride.client.presentation.theme.PoppinsTextField
import com.inride.client.presentation.theme.noRippleClickable
import com.inride.client.presentation.theme.rememberAutoFocusRequester
import androidx.compose.ui.focus.focusRequester

/**
 * UI state for the Verify Email screen.
 */
data class VerifyEmailUiState(
    val email: String = "",
    val isEmailVerified: Boolean = false,
    val isError: Boolean = false,
    val showVerifyButton: Boolean = false,
    val showMessage: Boolean = false,
    val messageText: String = "",
    val showDidntReceive: Boolean = false,
    val showSendAgain: Boolean = false,
    val showVerifiedBadge: Boolean = false,
    val isLoading: Boolean = false,
    val showNewEmailSentToast: Boolean = false
)

@OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)
@Composable
fun VerifyEmailScreen(
    uiState: VerifyEmailUiState,
    onBackClick: () -> Unit,
    onEmailChanged: (String) -> Unit,
    onClearEmail: () -> Unit,
    onVerifyClick: () -> Unit,
    onSendAgainClick: () -> Unit
) {
    val focusRequester = rememberAutoFocusRequester()
    val editprofileColor = Color(0xFF8C8C8C)
    val greenNew = Color(0xFF32BB78)

    Box(modifier = Modifier.fillMaxSize().background(Color.White)) {
        Column(modifier = Modifier.fillMaxSize()) {

            // ── Toolbar ──────────────────────────────────────────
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
                        .size(48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_back_black_new),
                        contentDescription = stringResource(R.string.back),
                        tint = InRideColors.Black,
                        modifier = Modifier.size(24.dp)
                    )
                }
                PoppinsText(
                    text = stringResource(R.string.your_email),
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = InRideColors.Black
                )
            }

            // ── Content ──────────────────────────────────────────
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(top = 20.dp)
            ) {

                // Email input field
                PoppinsTextField(
                    value = uiState.email,
                    onValueChange = onEmailChanged,
                    placeholder = stringResource(R.string.enter_your_email),
                    placeholderColor = InRideColors.GreyIcon,
                    borderColor = if (uiState.isError) InRideColors.Red else Color(0xFFE0E0E0),
                    focusedBorderColor = if (uiState.isError) InRideColors.Red else InRideColors.DarkBlue,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    focusRequester = focusRequester,
                    contentPadding = 10.dp,
                    trailingIcon = if (uiState.email.isNotEmpty()) {
                        {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_cross_internal),
                                contentDescription = stringResource(R.string.clear),
                                tint = Color.Unspecified,
                                modifier = Modifier
                                    .size(18.dp)
                                    .clickable { onClearEmail() }
                            )
                        }
                    } else null
                )

                // Verified badge row
                if (uiState.showVerifiedBadge) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(42.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_verified_blue),
                            contentDescription = stringResource(R.string.verified),
                            tint = Color.Unspecified,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        PoppinsText(
                            text = stringResource(R.string.email_verified),
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp,
                            color = InRideColors.Black
                        )
                    }
                }

                // Message text ("We will send...", error, success)
                if (uiState.showMessage) {
                    Spacer(modifier = Modifier.height(15.dp))
                    PoppinsText(
                        text = uiState.messageText,
                        color = editprofileColor
                    )
                }

                // "Didn't receive email?"
                if (uiState.showDidntReceive) {
                    Spacer(modifier = Modifier.height(10.dp))
                    PoppinsText(
                        text = stringResource(R.string.didnt_receive_email),
                        color = editprofileColor
                    )
                }

                // "Send again" link
                if (uiState.showSendAgain) {
                    Spacer(modifier = Modifier.height(10.dp))
                    PoppinsText(
                        text = stringResource(R.string.send_again),
                        color = greenNew,
                        modifier = Modifier
                            .clickable { onSendAgainClick() }
                            .padding(5.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // ── Verify Button at bottom ──────────────────────────
            if (uiState.showVerifyButton) {
                PoppinsButton(
                    text = stringResource(R.string.verify_email),
                    onClick = { onVerifyClick() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 20.dp)
                )
            }
        }

        // ── Loading overlay ──────────────────────────────────────
        if (uiState.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(60.dp),
                    color = InRideColors.DarkBlue
                )
            }
        }

        // ── "A new email sent" snackbar-like toast ───────────────
        AnimatedVisibility(
            visible = uiState.showNewEmailSentToast,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 10.dp, vertical = 15.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF2F313E)),
                contentAlignment = Alignment.Center
            ) {
                PoppinsText(
                    text = stringResource(R.string.new_email_sent),
                    fontSize = 18.sp,
                    color = Color.White,
                    maxLines = 1
                )
            }
        }
    }
}
