package com.inride.client.presentation.arriving

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.material3.rememberStandardBottomSheetState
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsText
import com.inride.client.presentation.theme.noRippleClickable

/**
 * Compose UI for the ArrivingDriver screen bottom sheet content.
 *
 * The Google Map is rendered via AndroidView in the Activity and is NOT part of this composable.
 * This composable renders only the bottom sheet overlay UI:
 *   - Driver info card (name, car plate, vehicle details, image)
 *   - ETA / ride status text
 *   - Pickup & drop addresses
 *   - Fare & payment info
 *   - Action buttons (call, chat, cancel, safety, update fare)
 *   - Waiting time / hourly timers
 *   - Promotion & warning banners
 *   - Company info card
 *   - Safety panel
 *   - "Looking for driver" state
 */

// ─── Bottom Sheet Content ─────────────────────────────────────────
@Composable
fun ArrvingDriverBottomSheetContent(
    uiState: ArrvingDriverUiState,
    showRebookLooking: Boolean,
    sessionProgress: Int,
    sessionMax: Int,
    onCallDriverClick: () -> Unit,
    onChatClick: () -> Unit,
    onAudioCallClick: () -> Unit,
    onCancelRideClick: () -> Unit,
    onUpdateFareClick: () -> Unit,
    onDropLocationClick: () -> Unit,
    onSafetyClick: () -> Unit,
    onCurrentPolylineClick: () -> Unit,
    onShareRideClick: () -> Unit
) {
    if (showRebookLooking) {
        LookingForDriverCard(
            progress = sessionProgress,
            max = sessionMax
        )
    } else {
        DriverInfoContent(
            uiState = uiState,
            onCallDriverClick = onCallDriverClick,
            onChatClick = onChatClick,
            onAudioCallClick = onAudioCallClick,
            onCancelRideClick = onCancelRideClick,
            onUpdateFareClick = onUpdateFareClick,
            onDropLocationClick = onDropLocationClick,
            onSafetyClick = onSafetyClick,
            onShareRideClick = onShareRideClick
        )
    }
}

// ─── Main Driver Info Content ─────────────────────────────────────
@Composable
private fun DriverInfoContent(
    uiState: ArrvingDriverUiState,
    onCallDriverClick: () -> Unit,
    onChatClick: () -> Unit,
    onAudioCallClick: () -> Unit,
    onCancelRideClick: () -> Unit,
    onUpdateFareClick: () -> Unit,
    onDropLocationClick: () -> Unit,
    onSafetyClick: () -> Unit,
    onShareRideClick: () -> Unit
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp)
    ) {
        // ── Loading indicator ──
        AnimatedVisibility(visible = uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = InRideColors.DarkBlue,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        // ── "Driver finishing another ride" banner ──
        AnimatedVisibility(visible = uiState.showDriverFinishAnother) {
            DriverFinishingAnotherBanner()
        }

        Spacer(modifier = Modifier.height(12.dp))

        // ── ETA / Status Text ──
        if (uiState.etaDisplayText.isNotEmpty()) {
            PoppinsText(
                text = uiState.etaDisplayText,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = InRideColors.DarkBlue
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        // ── Driver Card ──
        DriverInfoCard(
            driverName = uiState.driverName,
            driverCarPlate = uiState.driverCarPlate,
            driverImage = uiState.driverImage,
            vehicleBrand = uiState.vehicleBrand,
            vehicleModel = uiState.vehicleModel,
            vehicleColor = uiState.vehicleColor
        )

        Spacer(modifier = Modifier.height(12.dp))

        // ── Action Buttons Row ──
        ActionButtonsRow(
            showCallDriver = uiState.showCallDriver,
            showAudioCall = uiState.showAudioCall,
            showChatBadge = uiState.showChatBadge,
            onCallClick = onCallDriverClick,
            onChatClick = onChatClick,
            onAudioCallClick = onAudioCallClick,
            onSafetyClick = onSafetyClick,
            onShareClick = onShareRideClick
        )

        Spacer(modifier = Modifier.height(12.dp))

        // ── Customer Warning Banner ──
        AnimatedVisibility(visible = uiState.showCustomerWarning) {
            WarningBanner(text = uiState.customerWarning)
        }

        // ── Promotion Banner ──
        AnimatedVisibility(visible = uiState.showPromotion) {
            PromotionBanner(text = uiState.promotionText)
        }

        // ── Waiting Time Timers ──
        if (uiState.showFreeWaitingTime || uiState.showPaidWaitingTime) {
            WaitingTimeSection(
                showFreeTime = uiState.showFreeWaitingTime,
                freeTimeText = uiState.freeWaitingTimeText,
                showPaidTime = uiState.showPaidWaitingTime,
                paidTimeText = uiState.paidWaitingTimeText,
                showHourlyTimer = uiState.showHourlyTimer
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        // ── Company Info Card ──
        AnimatedVisibility(visible = uiState.showCompanyInfo) {
            CompanyInfoCard(
                companyName = uiState.taxiCompanyName,
                licenseNo = uiState.licenseNo,
                rating = uiState.companyRating
            )
        }

        DividerLine()

        // ── Pickup & Drop Addresses ──
        AddressSection(
            pickupAddress = uiState.pickupAddress,
            dropAddress = uiState.dropAddress,
            onDropLocationClick = onDropLocationClick,
            showDropLocation = uiState.showDropLocation
        )

        DividerLine()

        // ── Fare & Payment ──
        FareSection(
            fareAmount = uiState.fareAmount,
            currency = uiState.currency,
            paymentDescription = uiState.paymentDescription
        )

        DividerLine()

        // ── Update Fare Button ──
        AnimatedVisibility(visible = uiState.showUpdateFare) {
            UpdateFareButton(onClick = onUpdateFareClick)
        }

        // ── Cancel Ride Button ──
        AnimatedVisibility(visible = uiState.showCancelRide) {
            CancelRideButton(
                text = uiState.cancelButtonText.ifEmpty {
                    stringResource(R.string.cancel_ride)
                },
                onClick = onCancelRideClick
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

// ─── Driver Info Card ─────────────────────────────────────────────
@Composable
private fun DriverInfoCard(
    driverName: String,
    driverCarPlate: String,
    driverImage: String,
    vehicleBrand: String,
    vehicleModel: String,
    vehicleColor: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Driver image
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(driverImage.ifEmpty { null })
                .crossfade(true)
                .placeholder(R.drawable.ic_profile)
                .error(R.drawable.ic_profile)
                .build(),
            contentDescription = "Driver",
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape),
            contentScale = ContentScale.Crop
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            // Driver name
            PoppinsText(
                text = driverName,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = InRideColors.DarkBlue
            )

            // Car plate
            if (driverCarPlate.isNotEmpty()) {
                PoppinsText(
                    text = driverCarPlate,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = InRideColors.DarkBlue
                )
            }

            // Vehicle info
            val vehicleInfo = buildString {
                if (vehicleBrand.isNotEmpty() && vehicleBrand != "null") append(vehicleBrand)
                if (vehicleModel.isNotEmpty() && vehicleModel != "null") {
                    if (isNotEmpty()) append(", ")
                    append(vehicleModel)
                }
            }
            if (vehicleInfo.isNotEmpty()) {
                PoppinsText(
                    text = vehicleInfo,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Normal,
                    color = Color(0xFF666666)
                )
            }

            // Vehicle color
            if (vehicleColor.isNotEmpty() && vehicleColor != "null") {
                PoppinsText(
                    text = vehicleColor,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Normal,
                    color = Color(0xFF666666)
                )
            }
        }
    }
}

// ─── Action Buttons Row ───────────────────────────────────────────
@Composable
private fun ActionButtonsRow(
    showCallDriver: Boolean,
    showAudioCall: Boolean,
    showChatBadge: Boolean,
    onCallClick: () -> Unit,
    onChatClick: () -> Unit,
    onAudioCallClick: () -> Unit,
    onSafetyClick: () -> Unit,
    onShareClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Call driver
        if (showCallDriver) {
            ActionButton(
                iconRes = R.drawable.contact_icon_ic,
                label = stringResource(R.string.call),
                onClick = onCallClick
            )
        }

        // Audio call
        if (showAudioCall) {
            ActionButton(
                iconRes = R.drawable.call_icon_ic,
                label = stringResource(R.string.call),
                onClick = onAudioCallClick
            )
        }

        // Chat
        ActionButton(
            iconRes = R.drawable.ic_chat_icon,
            label = stringResource(R.string.chat),
            onClick = onChatClick,
            showBadge = showChatBadge
        )

        // Safety
        ActionButton(
            iconRes = R.drawable.ic_securty,
            label = stringResource(R.string.safty),
            onClick = onSafetyClick
        )

        // Share ride
        ActionButton(
            iconRes = R.drawable.share_new_ic_icon,
            label = stringResource(R.string.share_detail),
            onClick = onShareClick
        )
    }
}

@Composable
private fun ActionButton(
    iconRes: Int,
    label: String,
    onClick: () -> Unit,
    showBadge: Boolean = false
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .noRippleClickable { onClick() }
            .padding(8.dp)
    ) {
        Box {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = label,
                tint = Color.Unspecified,
                modifier = Modifier.size(28.dp)
            )
            if (showBadge) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(InRideColors.Red)
                        .align(Alignment.TopEnd)
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        PoppinsText(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = InRideColors.DarkBlue
        )
    }
}

// ─── Address Section ──────────────────────────────────────────────
@Composable
private fun AddressSection(
    pickupAddress: String,
    dropAddress: String,
    onDropLocationClick: () -> Unit,
    showDropLocation: Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
    ) {
        // Pickup
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painter = painterResource(R.drawable.ic_source_front),
                contentDescription = null,
                tint = Color.Unspecified,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            PoppinsText(
                text = pickupAddress,
                fontSize = 13.sp,
                fontWeight = FontWeight.Normal,
                color = InRideColors.Black,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        }

        if (showDropLocation && dropAddress.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))

            // Drop
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.noRippleClickable { onDropLocationClick() }
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_destination_front),
                    contentDescription = null,
                    tint = Color.Unspecified,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                PoppinsText(
                    text = dropAddress,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Normal,
                    color = InRideColors.Black,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    painter = painterResource(R.drawable.editpencil),
                    contentDescription = "Edit drop location",
                    tint = Color.Unspecified,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

// ─── Fare Section ─────────────────────────────────────────────────
@Composable
private fun FareSection(
    fareAmount: String,
    currency: String,
    paymentDescription: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
    ) {
        PoppinsText(
            text = "$currency$fareAmount",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = InRideColors.DarkBlue
        )
        if (paymentDescription.isNotEmpty()) {
            PoppinsText(
                text = paymentDescription,
                fontSize = 12.sp,
                fontWeight = FontWeight.Normal,
                color = Color(0xFF888888)
            )
        }
    }
}

// ─── Waiting Time Section ─────────────────────────────────────────
@Composable
private fun WaitingTimeSection(
    showFreeTime: Boolean,
    freeTimeText: String,
    showPaidTime: Boolean,
    paidTimeText: String,
    showHourlyTimer: Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        val freeLabel = if (showHourlyTimer) {
            stringResource(R.string.reserverd_time)
        } else {
            stringResource(R.string.free_time)
        }
        val paidLabel = if (showHourlyTimer) {
            stringResource(R.string.extra_time)
        } else {
            stringResource(R.string.paid_time)
        }

        if (showFreeTime) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                PoppinsText(
                    text = freeLabel,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = InRideColors.Green
                )
                PoppinsText(
                    text = freeTimeText,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = InRideColors.Green
                )
            }
        }

        if (showPaidTime) {
            if (showFreeTime) Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                PoppinsText(
                    text = paidLabel,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = InRideColors.Red
                )
                PoppinsText(
                    text = paidTimeText,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = InRideColors.Red
                )
            }
        }
    }
}

// ─── Company Info Card ────────────────────────────────────────────
@Composable
private fun CompanyInfoCard(
    companyName: String,
    licenseNo: String,
    rating: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .border(1.dp, Color(0xFFE0E0E0), RoundedCornerShape(8.dp))
            .padding(12.dp)
    ) {
        PoppinsText(
            text = companyName,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = InRideColors.DarkBlue
        )
        if (licenseNo.isNotEmpty()) {
            PoppinsText(
                text = licenseNo,
                fontSize = 12.sp,
                fontWeight = FontWeight.Normal,
                color = Color(0xFF666666)
            )
        }
        if (rating.isNotEmpty()) {
            PoppinsText(
                text = rating,
                fontSize = 12.sp,
                fontWeight = FontWeight.Normal,
                color = Color(0xFF666666)
            )
        }
    }
}

// ─── Promotion Banner ─────────────────────────────────────────────
@Composable
private fun PromotionBanner(text: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .background(Color(0xFFE8F5E9), RoundedCornerShape(8.dp))
            .padding(12.dp)
    ) {
        PoppinsText(
            text = text,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = InRideColors.Green
        )
    }
}

// ─── Warning Banner ───────────────────────────────────────────────
@Composable
private fun WarningBanner(text: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .background(Color(0xFFFFF3E0), RoundedCornerShape(8.dp))
            .padding(12.dp)
    ) {
        PoppinsText(
            text = text,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFFE65100)
        )
    }
}

// ─── Driver Finishing Another Banner ──────────────────────────────
@Composable
private fun DriverFinishingAnotherBanner() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .background(Color(0xFFFFF8E1), RoundedCornerShape(8.dp))
            .padding(12.dp)
    ) {
        PoppinsText(
            text = "Your driver is finishing another ride nearby",
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFFF57F17)
        )
    }
}

// ─── Update Fare Button ───────────────────────────────────────────
@Composable
private fun UpdateFareButton(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .background(InRideColors.DarkBlue, RoundedCornerShape(8.dp))
            .noRippleClickable { onClick() }
            .padding(vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        PoppinsText(
            text = stringResource(R.string.update_fare),
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = InRideColors.White
        )
    }
}

// ─── Cancel Ride Button ───────────────────────────────────────────
@Composable
private fun CancelRideButton(
    text: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .border(1.dp, InRideColors.Red, RoundedCornerShape(8.dp))
            .noRippleClickable { onClick() }
            .padding(vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        PoppinsText(
            text = text,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = InRideColors.Red
        )
    }
}

// ─── Looking For Driver Card ──────────────────────────────────────
@Composable
private fun LookingForDriverCard(
    progress: Int,
    max: Int
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        PoppinsText(
            text = stringResource(R.string.looking_for_driver),
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = InRideColors.DarkBlue
        )

        Spacer(modifier = Modifier.height(16.dp))

        LinearProgressIndicator(
            progress = if (max > 0) progress.toFloat() / max.toFloat() else 0f,
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = InRideColors.DarkBlue,
            trackColor = Color(0xFFE0E0E0)
        )

        Spacer(modifier = Modifier.height(8.dp))

        PoppinsText(
            text = stringResource(R.string.please_wait),
            fontSize = 13.sp,
            fontWeight = FontWeight.Normal,
            color = Color(0xFF888888)
        )
    }
}

// ─── Safety Panel ─────────────────────────────────────────────────
@Composable
fun SafetyPanel(
    isEmergencyActive: Boolean,
    isSafetyLoading: Boolean,
    safetyMessage: String,
    onCallEmergencyClick: () -> Unit,
    onActivateSafetyClick: () -> Unit,
    onDeactivateSafetyClick: () -> Unit,
    onShareRideClick: () -> Unit,
    onCloseClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(InRideColors.White)
            .padding(16.dp)
    ) {
        // Close button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_cross_internal),
                contentDescription = "Close",
                tint = Color.Unspecified,
                modifier = Modifier
                    .size(24.dp)
                    .noRippleClickable { onCloseClick() }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Emergency call button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(InRideColors.Red, RoundedCornerShape(8.dp))
                .noRippleClickable { onCallEmergencyClick() }
                .padding(vertical = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            PoppinsText(
                text = "911",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = InRideColors.White
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Share ride details
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, InRideColors.DarkBlue, RoundedCornerShape(8.dp))
                .noRippleClickable { onShareRideClick() }
                .padding(vertical = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            PoppinsText(
                text = stringResource(R.string.share_detail),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = InRideColors.DarkBlue
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Safety message
        if (safetyMessage.isNotEmpty()) {
            PoppinsText(
                text = safetyMessage,
                fontSize = 13.sp,
                fontWeight = FontWeight.Normal,
                color = Color(0xFF666666)
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        // Safety toggle button
        if (isSafetyLoading) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = InRideColors.DarkBlue,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(24.dp)
                )
            }
        } else {
            if (!isEmergencyActive) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFFF5722), RoundedCornerShape(8.dp))
                        .noRippleClickable { onActivateSafetyClick() }
                        .padding(vertical = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    PoppinsText(
                        text = stringResource(R.string.operation_team_call),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = InRideColors.White
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(InRideColors.Green, RoundedCornerShape(8.dp))
                        .noRippleClickable { onDeactivateSafetyClick() }
                        .padding(vertical = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    PoppinsText(
                        text = stringResource(R.string.everything_is_ok_i_don_t_need_help),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = InRideColors.White
                    )
                }
            }
        }
    }
}

// ─── Current Polyline FAB ─────────────────────────────────────────
@Composable
fun CurrentPolylineFab(
    visible: Boolean,
    onClick: () -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(InRideColors.White)
                .border(1.dp, Color(0xFFE0E0E0), CircleShape)
                .noRippleClickable { onClick() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_current_location),
                contentDescription = "Current location",
                tint = Color.Unspecified,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

// ─── Divider ──────────────────────────────────────────────────────
@Composable
private fun DividerLine() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(Color(0xFFF2F2F2))
    )
}
