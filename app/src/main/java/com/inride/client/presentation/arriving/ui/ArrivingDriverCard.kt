package com.inride.client.presentation.arriving.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.inride.client.R
import com.inride.client.presentation.arriving.model.*

private val PoppinsFamily = FontFamily(
    Font(R.font.poppins_regular),
    Font(R.font.poppins_medium, FontWeight.Medium),
    Font(R.font.poppins_semibold, FontWeight.SemiBold),
    Font(R.font.poppins_bold, FontWeight.Bold)
)

private val DarkBlue = Color(0xFF1A237E)
private val LightGrey = Color(0xFFF5F5F5)
private val GreenOnline = Color(0xFF4CAF50)

/**
 * Main driver info card shown in the bottom sheet.
 * Displays driver details, ETA, and action buttons.
 */
@Composable
fun ArrivingDriverCard(
    state: ArrivingUiState,
    onCallDriver: () -> Unit,
    onCancelRide: () -> Unit,
    onChat: () -> Unit,
    onShareRide: () -> Unit,
    onSafety: () -> Unit,
    onUpdateFare: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
            .padding(16.dp)
    ) {
        // Drag handle
        Box(
            modifier = Modifier
                .width(40.dp)
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(Color.LightGray)
                .align(Alignment.CenterHorizontally)
        )

        Spacer(modifier = Modifier.height(12.dp))

        // ETA Header
        EtaHeader(state = state)

        Spacer(modifier = Modifier.height(16.dp))

        // Driver Info Row
        DriverInfoRow(state = state)

        // Vehicle Details
        if (state.driverInfo.vehiclePlate.isNotBlank()) {
            Spacer(modifier = Modifier.height(12.dp))
            VehicleDetails(state = state)
        }

        // Company Info
        if (state.companyInfo != null) {
            Spacer(modifier = Modifier.height(12.dp))
            CompanyInfoCard(info = state.companyInfo)
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Address Section
        AddressSection(
            pickupAddress = state.pickupAddress,
            dropAddress = state.dropAddress
        )

        // Fare Section
        if (state.fareAmount.isNotBlank()) {
            Spacer(modifier = Modifier.height(12.dp))
            FareSection(
                fare = state.fareAmount,
                currency = state.currency,
                paymentDescription = state.paymentDescription,
                canUpdateFare = state.ridePhase == RidePhase.ACCEPTED,
                onUpdateFare = onUpdateFare
            )
        }

        // Waiting Time
        if (state.waitingTimeInfo.showFreeWaiting || state.waitingTimeInfo.showPaidWaiting) {
            Spacer(modifier = Modifier.height(12.dp))
            WaitingTimeSection(info = state.waitingTimeInfo)
        }

        // Promo/Coupon
        if (state.hasPromo) {
            Spacer(modifier = Modifier.height(8.dp))
            PromoSection(promoName = state.promoName)
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Action Buttons Row
        ActionButtonsRow(
            state = state,
            onCallDriver = onCallDriver,
            onChat = onChat,
            onShareRide = onShareRide,
            onSafety = onSafety
        )

        // Cancel Button
        if (state.canCancel) {
            Spacer(modifier = Modifier.height(12.dp))
            CancelRideButton(onClick = onCancelRide)
        }
    }
}

@Composable
private fun EtaHeader(state: ArrivingUiState) {
    val headerText = when (state.ridePhase) {
        RidePhase.ACCEPTED -> "Driver is on the way"
        RidePhase.ARRIVED -> "Driver has arrived"
        RidePhase.STARTED -> "Ride in progress"
        RidePhase.RIDE_ON_RIDE -> "Heading to next pickup"
        RidePhase.WAITING_SESSION -> "Finding your driver..."
        else -> ""
    }

    Column {
        Text(
            text = headerText,
            fontSize = 16.sp,
            fontFamily = PoppinsFamily,
            fontWeight = FontWeight.SemiBold,
            color = DarkBlue
        )
        if (state.etaLabel.isNotBlank()) {
            Text(
                text = state.etaLabel,
                fontSize = 14.sp,
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.Medium,
                color = Color.Gray
            )
        }
    }
}

@Composable
private fun DriverInfoRow(state: ArrivingUiState) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Driver Image
        Box(contentAlignment = Alignment.BottomEnd) {
            AsyncImage(
                model = state.driverInfo.imageUrl,
                contentDescription = "Driver photo",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(LightGrey)
            )
            // Online indicator
            Box(
                modifier = Modifier
                    .size(14.dp)
                    .clip(CircleShape)
                    .background(GreenOnline)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        // Name & Rating
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = state.driverInfo.name,
                fontSize = 16.sp,
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.SemiBold,
                color = Color.Black,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (state.driverInfo.rating.isNotBlank()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = "Rating",
                        modifier = Modifier.size(14.dp),
                        tint = Color(0xFFFFC107)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = state.driverInfo.rating,
                        fontSize = 13.sp,
                        fontFamily = PoppinsFamily,
                        color = Color.Gray
                    )
                }
            }
        }
    }
}

@Composable
private fun VehicleDetails(state: ArrivingUiState) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(LightGrey, RoundedCornerShape(8.dp))
            .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        VehicleDetailItem(
            label = "Plate",
            value = state.driverInfo.vehiclePlate
        )
        VehicleDetailItem(
            label = "Model",
            value = state.driverInfo.vehicleModel
        )
        VehicleDetailItem(
            label = "Color",
            value = state.driverInfo.vehicleColor
        )
    }
}

@Composable
private fun VehicleDetailItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontFamily = PoppinsFamily,
            color = Color.Gray
        )
        Text(
            text = value,
            fontSize = 13.sp,
            fontFamily = PoppinsFamily,
            fontWeight = FontWeight.Medium,
            color = Color.Black,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun CompanyInfoCard(info: CompanyInfo) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(LightGrey, RoundedCornerShape(8.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = info.name,
                fontSize = 13.sp,
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.Medium,
                color = Color.Black
            )
            if (info.licenseNumber.isNotBlank()) {
                Text(
                    text = "License: ${info.licenseNumber}",
                    fontSize = 11.sp,
                    fontFamily = PoppinsFamily,
                    color = Color.Gray
                )
            }
        }
        if (info.rating.isNotBlank()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = "Company rating",
                    modifier = Modifier.size(14.dp),
                    tint = Color(0xFFFFC107)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = info.rating,
                    fontSize = 13.sp,
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun AddressSection(pickupAddress: String, dropAddress: String) {
    Column(modifier = Modifier.fillMaxWidth()) {
        // Pickup
        Row(verticalAlignment = Alignment.Top) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .offset(y = 5.dp)
                    .clip(CircleShape)
                    .background(GreenOnline)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = pickupAddress.ifBlank { "Pickup location" },
                fontSize = 13.sp,
                fontFamily = PoppinsFamily,
                color = Color.Black,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (dropAddress.isNotBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            // Drop
            Row(verticalAlignment = Alignment.Top) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .offset(y = 5.dp)
                        .clip(CircleShape)
                        .background(Color.Red)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = dropAddress,
                    fontSize = 13.sp,
                    fontFamily = PoppinsFamily,
                    color = Color.Black,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun FareSection(
    fare: String,
    currency: String,
    paymentDescription: String,
    canUpdateFare: Boolean,
    onUpdateFare: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(LightGrey, RoundedCornerShape(8.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(
                text = "$currency $fare",
                fontSize = 18.sp,
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.Bold,
                color = DarkBlue
            )
            if (paymentDescription.isNotBlank()) {
                Text(
                    text = paymentDescription,
                    fontSize = 11.sp,
                    fontFamily = PoppinsFamily,
                    color = Color.Gray
                )
            }
        }
        if (canUpdateFare) {
            TextButton(onClick = onUpdateFare) {
                Text(
                    text = "Update Fare",
                    fontSize = 12.sp,
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Medium,
                    color = DarkBlue
                )
            }
        }
    }
}

@Composable
private fun WaitingTimeSection(info: WaitingTimeInfo) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (info.showFreeWaiting) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .background(Color(0xFFE8F5E9), RoundedCornerShape(8.dp))
                    .padding(12.dp)
            ) {
                Column {
                    Text("Free wait", fontSize = 11.sp, fontFamily = PoppinsFamily, color = Color.Gray)
                    Text(
                        text = info.freeWaitingTime,
                        fontSize = 16.sp,
                        fontFamily = PoppinsFamily,
                        fontWeight = FontWeight.SemiBold,
                        color = GreenOnline
                    )
                }
            }
        }
        if (info.showPaidWaiting) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .background(Color(0xFFFFF3E0), RoundedCornerShape(8.dp))
                    .padding(12.dp)
            ) {
                Column {
                    Text("Paid wait", fontSize = 11.sp, fontFamily = PoppinsFamily, color = Color.Gray)
                    Text(
                        text = info.paidWaitingTime,
                        fontSize = 16.sp,
                        fontFamily = PoppinsFamily,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFFFF9800)
                    )
                }
            }
        }
    }
}

@Composable
private fun PromoSection(promoName: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFE8F5E9), RoundedCornerShape(8.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Filled.Check,
            contentDescription = "Promo",
            modifier = Modifier.size(16.dp),
            tint = GreenOnline
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = promoName,
            fontSize = 12.sp,
            fontFamily = PoppinsFamily,
            fontWeight = FontWeight.Medium,
            color = GreenOnline
        )
    }
}

@Composable
private fun ActionButtonsRow(
    state: ArrivingUiState,
    onCallDriver: () -> Unit,
    onChat: () -> Unit,
    onShareRide: () -> Unit,
    onSafety: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        ActionButton(
            icon = Icons.Filled.Call,
            label = "Call",
            onClick = onCallDriver
        )
        ActionButton(
            icon = Icons.Filled.Email,
            label = "Chat",
            onClick = onChat,
            showBadge = state.hasUnreadChat
        )
        ActionButton(
            icon = Icons.Filled.Share,
            label = "Share",
            onClick = onShareRide
        )
        ActionButton(
            icon = Icons.Filled.Info,
            label = "Safety",
            onClick = onSafety
        )
    }
}

@Composable
private fun ActionButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    showBadge: Boolean = false
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(8.dp)
    ) {
        Box {
            Icon(
                imageVector = icon,
                contentDescription = label,
                modifier = Modifier.size(28.dp),
                tint = DarkBlue
            )
            if (showBadge) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(Color.Red)
                        .align(Alignment.TopEnd)
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            fontFamily = PoppinsFamily,
            color = Color.Gray,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun CancelRideButton(onClick: () -> Unit) {
    TextButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "Cancel Ride",
            fontSize = 14.sp,
            fontFamily = PoppinsFamily,
            fontWeight = FontWeight.Medium,
            color = Color.Red
        )
    }
}
