package com.inride.client.presentation.ridehistory.ui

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsButton
import com.inride.client.presentation.theme.PoppinsText
import com.inride.client.presentation.theme.noRippleClickable

// ─────────────────────────────────────────────────────────────
// UI State
// ─────────────────────────────────────────────────────────────

data class ScheduleRideDetailUiState(
    val pickupTime: String = "",
    val vehicleType: String = "",
    val status: String = "",
    val fare: String = "0",
    val currency: String = "",
    val driverName: String = "",
    val vehicleNo: String = "",
    val colorText: String = "",
    val brandName: String = "",
    val modelName: String = "",
    val phoneNo: String = "",
    val driverImage: String = "",
    val pickupAddress: String = "",
    val dropAddress: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val opDropLatitude: Double = 0.0,
    val opDropLongitude: Double = 0.0,
    // Cancel dialog state
    val showCancelDialog: Boolean = false,
    val isCancelling: Boolean = false
)

// ─────────────────────────────────────────────────────────────
// Main Screen
// ─────────────────────────────────────────────────────────────

@Composable
fun ScheduleRideDetailsScreen(
    uiState: ScheduleRideDetailUiState,
    mapView: @Composable () -> Unit,
    onBackClick: () -> Unit,
    onCallSupportClick: () -> Unit,
    onCancelRideClick: () -> Unit,
    onCallDriverClick: () -> Unit,
    // Cancel dialog callbacks
    onDismissCancelDialog: () -> Unit,
    onConfirmCancel: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // Toolbar
        ToolbarSection(
            title = uiState.pickupTime,
            onBackClick = onBackClick
        )

        // Scrollable content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // Map card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 20.dp)
                    .height(130.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF6F7178))
            ) {
                mapView()
            }

            // Payment mode row
            PaymentModeRow()

            // Divider
            Divider()

            // Driver info section
            DriverInfoSection(
                uiState = uiState,
                onCallDriverClick = onCallDriverClick
            )

            // Divider
            Divider()

            // Cancel Ride button
            if (uiState.status != "Cancelled") {
                PoppinsText(
                    text = stringResource(R.string.cancel_ride),
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                    color = Color(0xFFB73133),
                    modifier = Modifier
                        .clickable { onCancelRideClick() }
                        .padding(start = 30.dp, end = 10.dp, top = 15.dp, bottom = 13.dp)
                )
            } else {
                PoppinsText(
                    text = uiState.status,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                    color = Color(0xFF6F7178),
                    modifier = Modifier
                        .padding(start = 30.dp, end = 10.dp, top = 15.dp, bottom = 13.dp)
                )
            }
        }
    }

    // Cancel dialog
    if (uiState.showCancelDialog) {
        CancelScheduleRideDialog(
            isCancelling = uiState.isCancelling,
            onKeepRide = onDismissCancelDialog,
            onConfirmCancel = onConfirmCancel
        )
    }
}

@Composable
private fun ToolbarSection(
    title: String,
    onBackClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .noRippleClickable({
                onBackClick()
            })
            .background(Color.White)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(43.dp),

            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_back_black_new),
                contentDescription = "Back",
                modifier = Modifier.size(17.dp)
            )
        }

        PoppinsText(
            text = title,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            color = InRideColors.Black
        )
    }
}

// ─────────────────────────────────────────────────────────────
// Payment Mode
// ─────────────────────────────────────────────────────────────

@Composable
private fun PaymentModeRow() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 15.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(id = R.drawable.icon_cash),
            contentDescription = "Cash",
            modifier = Modifier.size(30.dp),
            contentScale = ContentScale.Inside
        )
        Spacer(modifier = Modifier.width(10.dp))
        PoppinsText(
            text = "Cash",
            fontSize = 14.sp,
            color = InRideColors.Black,
            maxLines = 1
        )
    }
}

// ─────────────────────────────────────────────────────────────
// Driver Info Section
// ─────────────────────────────────────────────────────────────

@Composable
private fun DriverInfoSection(
    uiState: ScheduleRideDetailUiState,
    onCallDriverClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 15.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Driver image
        AsyncImage(
            model = uiState.driverImage.ifEmpty { null },
            contentDescription = "Driver",
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape),
            contentScale = ContentScale.Crop,
            placeholder = painterResource(id = R.drawable.ic_driver),
            error = painterResource(id = R.drawable.ic_driver)
        )

        Spacer(modifier = Modifier.width(10.dp))

        // Ride info column
        Column(modifier = Modifier.weight(1f)) {
            // Vehicle type (status) - fare currency
            val rideTitle = "${uiState.vehicleType} (${uiState.status}) - ${uiState.fare} ${uiState.currency}"
            PoppinsText(
                text = rideTitle,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = InRideColors.Black,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(3.dp))

            // Driver details or default message
            val detailsText = when (uiState.status) {
                "Ride Scheduled", "Cancelled" -> {
                    "Driver details will appear here once a InRide driver is assigned."
                }
                else -> {
                    "${uiState.driverName} - ${uiState.modelName}\n${uiState.brandName}, ${uiState.colorText}, ${uiState.vehicleNo}"
                }
            }
            PoppinsText(
                text = detailsText,
                fontSize = 12.sp,
                color = Color(0xFF878787),
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Call driver icon (only if driver is assigned)
        if (uiState.status != "Ride Scheduled" && uiState.status != "Cancelled") {
            Spacer(modifier = Modifier.width(8.dp))
            Image(
                painter = painterResource(id = R.drawable.call_icon_ic),
                contentDescription = "Call driver",
                modifier = Modifier
                    .size(30.dp)
                    .clickable { onCallDriverClick() }
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────
// Divider
// ─────────────────────────────────────────────────────────────

@Composable
private fun Divider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(Color(0xFFEEEEEE))
    )
}

// ─────────────────────────────────────────────────────────────
// Cancel Schedule Ride Dialog
// ─────────────────────────────────────────────────────────────

@Composable
fun CancelScheduleRideDialog(
    isCancelling: Boolean,
    onKeepRide: () -> Unit,
    onConfirmCancel: () -> Unit
) {
    Dialog(
        onDismissRequest = { if (!isCancelling) onKeepRide() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.BottomCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                    .background(Color.White)
                    .padding(30.dp)
            ) {
                // Title
                PoppinsText(
                    text = stringResource(R.string.are_you_sure_you_want_to_cancel),
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = InRideColors.Black
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Message
                PoppinsText(
                    text = stringResource(R.string.we_re_finding_your_nearest_driver),
                    fontSize = 16.sp,
                    color = InRideColors.Black
                )

                Spacer(modifier = Modifier.height(30.dp))

                // Buttons row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // No, Keep Ride button
                    PoppinsButton(
                        text = stringResource(R.string.no_keep_ride),
                        onClick = { if (!isCancelling) onKeepRide() },
                        backgroundColor = Color.White,
                        textColor = InRideColors.Black,
                        borderColor = Color(0xFFDDDDDD),
                        height = 40.dp,
                        cornerRadius = 20.dp,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f)
                    )

                    Spacer(modifier = Modifier.width(16.dp))

                    // Yes, Cancel button
                    PoppinsButton(
                        text = if (isCancelling) "" else stringResource(R.string.yes_cancel),
                        onClick = { if (!isCancelling) onConfirmCancel() },
                        backgroundColor = Color(0xFFB73133),
                        textColor = Color.White,
                        height = 40.dp,
                        cornerRadius = 20.dp,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        isLoading = isCancelling,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}
