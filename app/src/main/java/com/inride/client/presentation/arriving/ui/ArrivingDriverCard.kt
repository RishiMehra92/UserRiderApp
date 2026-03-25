package com.inride.client.presentation.arriving.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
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

// ─── Theme Constants ────────────────────────────────────────────────────

internal val PoppinsFamily = FontFamily(
    Font(R.font.poppins_regular),
    Font(R.font.poppins_medium, FontWeight.Medium),
    Font(R.font.poppins_semibold, FontWeight.SemiBold),
    Font(R.font.poppins_bold, FontWeight.Bold)
)

internal val BlueNew = Color(0xFF1A73E8)
internal val DarkBlue = Color(0xFF1A237E)
internal val LightGrey = Color(0xFFF5F5F5)
internal val GreyDark = Color(0xFF757575)
internal val GreenOnline = Color(0xFF4CAF50)
internal val TextColor = Color(0xFF464646)
internal val RedStatus = Color(0xFFE53935)

// ─── Main Driver Card ───────────────────────────────────────────────────

/**
 * Main bottom sheet card shown when a driver is assigned.
 * Mirrors the XML structure: promo banner → warning → status header →
 * vehicle → driver row → company → addresses → fare → actions → cancel.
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
    onEditDestination: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        color = Color.White,
        shadowElevation = 8.dp,
        tonalElevation = 0.dp
    ) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
    ) {
        // ── Promo banner ──
        if (state.hasPromo) {
            PromoBanner(promoName = state.promoName)
        }

        // ── Customer warning banner ──
        if (state.showCustomerWarning && state.customerWarning.isNotBlank()) {
            WarningBanner(message = state.customerWarning)
        }

        // ── Waiting time banners ──
        if (state.waitingTimeInfo.showFreeWaiting) {
            WaitingTimeBanner(
                label = "Free time",
                time = state.waitingTimeInfo.freeWaitingTime,
                backgroundColor = BlueNew
            )
        }
        if (state.waitingTimeInfo.showPaidWaiting) {
            WaitingTimeBanner(
                label = "Paid time",
                time = state.waitingTimeInfo.paidWaitingTime,
                backgroundColor = Color.Red
            )
        }

        // ── Main content area with rounded top ──
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(LightGrey)
        ) {
            // ── Driver info section (rounded grey background) ──
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White, RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                    .padding(horizontal = 16.dp)
            ) {
                // Drag handle
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .width(40.dp)
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(Color.LightGray)
                        .align(Alignment.CenterHorizontally)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // ── ETA / Status Header ──
                RideStatusHeader(state = state)

                Spacer(modifier = Modifier.height(4.dp))

                // ── Vehicle details row ──
                VehicleDetailsRow(state = state)

                // ── Separator ──
                Divider(
                    modifier = Modifier.padding(vertical = 12.dp),
                    color = LightGrey
                )

                // ── Driver image, Chat, Safety row ──
                DriverActionRow(
                    state = state,
                    onChat = onChat,
                    onSafety = onSafety
                )

                // ── Company info card ──
                if (state.companyInfo != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    CompanyInfoCard(info = state.companyInfo)
                }

                Spacer(modifier = Modifier.height(8.dp))
            }

            // ── Ride Details Card (locations) ──
            Spacer(modifier = Modifier.height(4.dp))
            RideDetailsCard(
                state = state,
                onEditDestination = onEditDestination
            )

            // ── Payment Card ──
            Spacer(modifier = Modifier.height(4.dp))
            PaymentCard(state = state)

            // ── Actions Card (update fare, call, cancel) ──
            Spacer(modifier = Modifier.height(4.dp))
            ActionsCard(
                state = state,
                onUpdateFare = onUpdateFare,
                onCallDriver = onCallDriver,
                onCancelRide = onCancelRide,
                onShareRide = onShareRide
            )

            Spacer(modifier = Modifier.height(16.dp))
        } // end inner content Column
    } // end scrollable Column
    } // end Surface
}

// ─── Promo / Warning Banners ────────────────────────────────────────────

@Composable
private fun PromoBanner(promoName: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(GreenOnline)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Filled.Check,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
            tint = Color.White
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = promoName,
            fontSize = 12.sp,
            fontFamily = PoppinsFamily,
            fontWeight = FontWeight.Medium,
            color = Color.White,
            maxLines = 2
        )
    }
}

@Composable
private fun WarningBanner(message: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFFF9800))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = message,
            fontSize = 12.sp,
            fontFamily = PoppinsFamily,
            fontWeight = FontWeight.Medium,
            color = Color.White,
            textAlign = TextAlign.Center,
            maxLines = 2
        )
    }
}

@Composable
private fun WaitingTimeBanner(label: String, time: String, backgroundColor: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(backgroundColor)
            .padding(horizontal = 8.dp, vertical = 7.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontFamily = PoppinsFamily,
            fontWeight = FontWeight.Medium,
            color = Color.White
        )
        Text(
            text = time,
            fontSize = 12.sp,
            fontFamily = PoppinsFamily,
            fontWeight = FontWeight.Medium,
            color = Color.White
        )
    }
}

// ─── Status Header ──────────────────────────────────────────────────────

@Composable
private fun RideStatusHeader(state: ArrivingUiState) {
    val statusText = when {
        state.etaLabel.isNotBlank() -> state.etaLabel
        state.ridePhase == RidePhase.ARRIVED -> "Arrived at pickup"
        state.ridePhase == RidePhase.STARTED -> "Ride in progress"
        else -> "Arriving"
    }

    Text(
        text = statusText,
        fontSize = 18.sp,
        fontFamily = PoppinsFamily,
        fontWeight = FontWeight.Bold,
        color = Color.Black,
        modifier = Modifier.padding(start = 2.dp, top = 4.dp)
    )
}

// ─── Vehicle Details ────────────────────────────────────────────────────

@Composable
private fun VehicleDetailsRow(state: ArrivingUiState) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Vehicle brand, model, color
        Row(modifier = Modifier.weight(1f)) {
            if (state.driverInfo.vehicleBrand.isNotBlank()) {
                Text(
                    text = state.driverInfo.vehicleBrand,
                    fontSize = 14.sp,
                    fontFamily = PoppinsFamily,
                    color = TextColor
                )
            }
            if (state.driverInfo.vehicleModel.isNotBlank()) {
                Text(
                    text = ", ${state.driverInfo.vehicleModel}",
                    fontSize = 14.sp,
                    fontFamily = PoppinsFamily,
                    color = TextColor,
                    modifier = Modifier.padding(start = 2.dp)
                )
            }
            if (state.driverInfo.vehicleColor.isNotBlank()) {
                Text(
                    text = state.driverInfo.vehicleColor,
                    fontSize = 14.sp,
                    fontFamily = PoppinsFamily,
                    color = TextColor,
                    modifier = Modifier.padding(start = 5.dp)
                )
            }
        }
        // Car plate number
        if (state.driverInfo.vehiclePlate.isNotBlank()) {
            Text(
                text = state.driverInfo.vehiclePlate,
                fontSize = 14.sp,
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.SemiBold,
                color = TextColor,
                modifier = Modifier
                    .background(LightGrey, RoundedCornerShape(4.dp))
                    .padding(horizontal = 10.dp, vertical = 2.dp)
            )
        }
    }
}

// ─── Driver Image + Chat + Safety Row ───────────────────────────────────

@Composable
private fun DriverActionRow(
    state: ArrivingUiState,
    onChat: () -> Unit,
    onSafety: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Driver image + name
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.weight(1f)
        ) {
            Box(contentAlignment = Alignment.TopEnd) {
                AsyncImage(
                    model = state.driverInfo.imageUrl,
                    contentDescription = "Driver photo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(35.dp)
                        .clip(CircleShape)
                        .background(LightGrey),
                    placeholder = painterResource(R.drawable.ic_profile),
                    error = painterResource(R.drawable.ic_profile)
                )
                // Verified badge
                Icon(
                    painter = painterResource(R.drawable.ic_verified),
                    contentDescription = null,
                    modifier = Modifier.size(15.dp),
                    tint = Color.Unspecified
                )
            }
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = state.driverInfo.name,
                fontSize = 14.sp,
                fontFamily = PoppinsFamily,
                color = TextColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }

        // Chat button
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .weight(1f)
                .clickable(onClick = onChat)
        ) {
            Box {
                Icon(
                    painter = painterResource(R.drawable.ic_chat_icon),
                    contentDescription = "Chat",
                    modifier = Modifier.size(35.dp),
                    tint = Color.Unspecified
                )
                // Unread badge
                if (state.hasUnreadChat) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(Color.Red)
                            .align(Alignment.TopEnd)
                    )
                }
            }
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = "Chat",
                fontSize = 14.sp,
                fontFamily = PoppinsFamily,
                color = TextColor,
                textAlign = TextAlign.Center
            )
        }

        // Safety button
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .weight(1f)
                .clickable(onClick = onSafety)
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_securty),
                contentDescription = "Safety",
                modifier = Modifier.size(35.dp),
                tint = Color.Unspecified
            )
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = "Safety",
                fontSize = 14.sp,
                fontFamily = PoppinsFamily,
                color = TextColor,
                textAlign = TextAlign.Center
            )
        }
    }
}

// ─── Company Info ───────────────────────────────────────────────────────

@Composable
private fun CompanyInfoCard(info: CompanyInfo) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = LightGrey),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Company info text
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Driver provided by",
                        fontSize = 16.sp,
                        fontFamily = PoppinsFamily,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.Black,
                        modifier = Modifier.weight(1f)
                    )
                    // Verified badge
                    Text(
                        text = "Verified",
                        fontSize = 10.sp,
                        fontFamily = PoppinsFamily,
                        fontWeight = FontWeight.SemiBold,
                        color = BlueNew,
                        modifier = Modifier
                            .background(LightGrey, RoundedCornerShape(12.dp))
                            .padding(horizontal = 6.dp, vertical = 3.dp)
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = info.name,
                    fontSize = 11.sp,
                    fontFamily = PoppinsFamily,
                    color = TextColor
                )
                if (info.licenseNumber.isNotBlank()) {
                    Text(
                        text = info.licenseNumber,
                        fontSize = 11.sp,
                        fontFamily = PoppinsFamily,
                        color = TextColor
                    )
                }
                if (info.rating.isNotBlank()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = null,
                            modifier = Modifier.size(12.dp),
                            tint = Color(0xFFFFC107)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = info.rating,
                            fontSize = 11.sp,
                            fontFamily = PoppinsFamily,
                            color = TextColor
                        )
                    }
                }
            }

            // Company logo
            if (info.logoUrl.isNotBlank()) {
                AsyncImage(
                    model = info.logoUrl,
                    contentDescription = "Company logo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(45.dp)
                        .clip(CircleShape)
                        .background(LightGrey),
                    placeholder = painterResource(R.drawable.placeholder),
                    error = painterResource(R.drawable.placeholder)
                )
            }
        }
    }
}

// ─── Ride Details (Pickup/Drop) ─────────────────────────────────────────

@Composable
private fun RideDetailsCard(
    state: ArrivingUiState,
    onEditDestination: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(8.dp))
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(verticalAlignment = Alignment.Top) {
            // Location icons column
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(end = 12.dp, top = 4.dp)
            ) {
                // Source dot
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(GreenOnline)
                )
                // Connector line
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .height(30.dp)
                        .background(Color.LightGray)
                )
                // Destination dot
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(Color.Red)
                )
            }

            // Address text column
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = state.pickupAddress.ifBlank { "Pickup location" },
                    fontSize = 14.sp,
                    fontFamily = PoppinsFamily,
                    color = TextColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = state.dropAddress.ifBlank { "Drop location" },
                    fontSize = 14.sp,
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Medium,
                    color = TextColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Edit destination
        if (state.canEditDestination && state.ridePhase != RidePhase.STARTED) {
            Divider(
                modifier = Modifier.padding(vertical = 8.dp),
                color = LightGrey
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onEditDestination)
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_change_loc),
                    contentDescription = "Edit destination",
                    modifier = Modifier.size(20.dp),
                    tint = Color.Unspecified
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Edit destination",
                    fontSize = 14.sp,
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Medium,
                    color = Color.Black
                )
            }
        }
    }
}

// ─── Payment Card ───────────────────────────────────────────────────────

@Composable
private fun PaymentCard(state: ArrivingUiState) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(8.dp))
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(R.drawable.ic_cash_new),
                    contentDescription = "Payment",
                    modifier = Modifier.size(20.dp),
                    tint = Color.Unspecified
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Ride fare",
                    fontSize = 14.sp,
                    fontFamily = PoppinsFamily,
                    color = Color.Black
                )
            }
            Text(
                text = "${state.currency} ${state.fareAmount}",
                fontSize = 18.sp,
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.SemiBold,
                color = TextColor
            )
        }
        if (state.paymentDescription.isNotBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = state.paymentDescription,
                fontSize = 13.sp,
                fontFamily = PoppinsFamily,
                color = BlueNew
            )
        }
    }
}

// ─── Actions Card ───────────────────────────────────────────────────────

@Composable
private fun ActionsCard(
    state: ArrivingUiState,
    onUpdateFare: () -> Unit,
    onCallDriver: () -> Unit,
    onCancelRide: () -> Unit,
    onShareRide: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(8.dp))
            .padding(vertical = 4.dp)
    ) {
        // Update fare
        if (!state.isSlotMatched && state.ridePhase != RidePhase.STARTED) {
            ActionRow(
                iconRes = R.drawable.update_fare_icon_ic,
                label = "Update fare",
                onClick = onUpdateFare,
                showArrow = true
            )
        }

        // Call driver
        ActionRow(
            iconRes = R.drawable.contact_icon_ic,
            label = "Call driver phone",
            onClick = onCallDriver
        )

        // Cancel ride
        if (state.canCancel) {
            ActionRow(
                iconRes = R.drawable.ic_ride_cancel,
                label = "Cancel ride",
                onClick = onCancelRide,
                showArrow = true
            )
        }
    }
}

@Composable
private fun ActionRow(
    iconRes: Int,
    label: String,
    onClick: () -> Unit,
    showArrow: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = label,
            modifier = Modifier.size(20.dp),
            tint = Color.Unspecified
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = label,
            fontSize = 14.sp,
            fontFamily = PoppinsFamily,
            color = Color.Black,
            modifier = Modifier.weight(1f)
        )
        if (showArrow) {
            Icon(
                imageVector = Icons.Filled.KeyboardArrowRight,
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                tint = Color.Gray
            )
        }
    }
}

// ─── Looking For Driver Card ────────────────────────────────────────────

@Composable
fun LookingForDriverCard(
    progress: Int,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        color = Color.White,
        shadowElevation = 8.dp,
        tonalElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Drag handle
            Box(
                modifier = Modifier
                    .width(40.dp)
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(Color.LightGray)
                    .align(Alignment.CenterHorizontally)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Looking for driver",
                fontSize = 18.sp,
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Please wait while we find a driver for you",
                fontSize = 13.sp,
                fontFamily = PoppinsFamily,
                color = GreyDark
            )

            Spacer(modifier = Modifier.height(16.dp))

            LinearProgressIndicator(
                progress = progress / 100f,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = GreenOnline,
                trackColor = LightGrey
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

// ─── Driver Finishing Another Ride Banner ────────────────────────────────

@Composable
fun DriverFinishingBanner(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(8.dp))
            .padding(9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(R.drawable.ror),
            contentDescription = null,
            modifier = Modifier.size(18.dp),
            tint = Color.Unspecified
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = "Your driver is finishing another ride nearby",
            fontSize = 12.sp,
            fontFamily = PoppinsFamily,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )
    }
}
