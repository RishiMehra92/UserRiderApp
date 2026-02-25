package com.inride.client.presentation.auth.splash

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsFamily

// ─── Update Required Dialog ─────────────────────────────────────
@Composable
fun UpdateDialog(
    title: String,
    message: String,
    isForceUpdate: Boolean,
    onUpdate: () -> Unit,
    onCancel: () -> Unit
) {
    Dialog(
        onDismissRequest = { /* non-cancelable */ },
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false)
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = InRideColors.White,
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = title,
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = InRideColors.Black,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(10.dp))
                Divider(color = Color(0xFFE0E0E0), thickness = 1.dp)
                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = message,
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 16.sp,
                    color = InRideColors.Black,
                    textAlign = TextAlign.Center,
                    lineHeight = 24.sp
                )

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (!isForceUpdate) {
                        DialogButton(
                            text = stringResource(R.string.cancel),
                            backgroundColor = Color(0xFFE0E0E0),
                            textColor = InRideColors.Black,
                            onClick = onCancel,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    DialogButton(
                        text = stringResource(R.string.update),
                        backgroundColor = InRideColors.Pink,
                        textColor = InRideColors.White,
                        onClick = onUpdate,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

// ─── Try Again / Something Went Wrong Dialog ────────────────────
@Composable
fun TryAgainDialog(
    title: String,
    message: String,
    onTryAgain: () -> Unit
) {
    Dialog(
        onDismissRequest = { /* non-cancelable */ },
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false)
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = InRideColors.White,
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = title,
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = InRideColors.Black,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = message,
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                    color = InRideColors.GreyIcon,
                    textAlign = TextAlign.Center,
                    lineHeight = 22.sp
                )

                Spacer(modifier = Modifier.height(24.dp))

                DialogButton(
                    text = stringResource(R.string.try_again),
                    backgroundColor = InRideColors.Pink,
                    textColor = InRideColors.White,
                    onClick = onTryAgain,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

// ─── Location Permission Dialog ─────────────────────────────────
@Composable
fun LocationPermissionDialog(
    onSettings: () -> Unit,
    onCancel: () -> Unit
) {
    Dialog(
        onDismissRequest = { /* non-cancelable */ },
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false)
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = InRideColors.White,
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.use_your_location),
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = InRideColors.Black,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = stringResource(R.string.location_desc),
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                    color = InRideColors.GreyIcon,
                    textAlign = TextAlign.Center,
                    lineHeight = 22.sp
                )

                Spacer(modifier = Modifier.height(24.dp))

                DialogButton(
                    text = stringResource(R.string.settings),
                    backgroundColor = InRideColors.Pink,
                    textColor = InRideColors.White,
                    onClick = onSettings,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                DialogButton(
                    text = stringResource(R.string.cancel),
                    backgroundColor = InRideColors.White,
                    textColor = InRideColors.Black,
                    borderColor = Color(0xFFE0E0E0),
                    onClick = onCancel,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

// ─── Reusable Dialog Button ─────────────────────────────────────
@Composable
private fun DialogButton(
    text: String,
    backgroundColor: Color,
    textColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    borderColor: Color? = null
) {
    val shape = RoundedCornerShape(24.dp)
    Text(
        text = text,
        fontFamily = PoppinsFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        color = textColor,
        textAlign = TextAlign.Center,
        modifier = modifier
            .clip(shape)
            .background(backgroundColor)
            .clickable { onClick() }
            .padding(vertical = 10.dp, horizontal = 16.dp)
    )
}
