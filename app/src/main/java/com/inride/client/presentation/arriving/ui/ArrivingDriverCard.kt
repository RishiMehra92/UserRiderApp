package com.inride.client.presentation.arriving.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.inride.client.R
import com.inride.client.presentation.arriving.model.*
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsText

@Composable
fun ArrivingDriverCard(
    state: ArrivingUiState,
    onCallDriver: () -> Unit,
    onCancelRide: () -> Unit,
    onChat: () -> Unit,
    onWhatsApp: () -> Unit,
    onShareRide: () -> Unit,
    onSafety: () -> Unit,
    onUpdateFare: () -> Unit,
    onEditDestination: () -> Unit,
    onUpdateCurrentLocation: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {

        // ── Customer warning banner (sits above the white card like screenshot) ──
        if (state.showCustomerWarning && state.customerWarning.isNotBlank()) {
            WarningBanner(message = state.customerWarning)
        }

        // ── Main white card ──
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White, RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                // ── Drag handle (same as vehicle listing) ──
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .width(40.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Color(0xFFD0D0D0))
                        .align(Alignment.CenterHorizontally)
                )
                Spacer(modifier = Modifier.height(8.dp))

                // ── Promo banner ──
                if (state.hasPromo) {
                    PromoBanner(promoName = state.promoName)
                }

                // ── Waiting time banners ──
                if (state.waitingTimeInfo.showFreeWaiting) {
                    WaitingTimeBanner(
                        label = "Free time",
                        time = state.waitingTimeInfo.freeWaitingTime,
                        backgroundColor = InRideColors.BlueLight
                    )
                }
                if (state.waitingTimeInfo.showPaidWaiting) {
                    WaitingTimeBanner(
                        label = "Paid time",
                        time = state.waitingTimeInfo.paidWaitingTime,
                        backgroundColor = Color.Red
                    )
                }

                // ── Arriving info section ──
                ArrivingInfoCard(state = state)

                // ── Cards area ──
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Spacer(modifier = Modifier.height(6.dp))

                    // ── Driver action buttons row ──
                    DriverActionRow(
                        state = state,
                        onChat = onChat,
                        onWhatsApp = onWhatsApp,
                        onCallDriver = onCallDriver,
                        onSafety = onSafety
                    )

                    // ── Company info card ──
                    if (state.companyInfo != null) {
                        Spacer(modifier = Modifier.height(12.dp))
                        CompanyInfoCard(info = state.companyInfo)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // ── Ride Details Card (locations) ──
                    RideDetailsCard(
                        state = state,
                        onEditDestination = onEditDestination,
                        onUpdateCurrentLocation = onUpdateCurrentLocation
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // ── Payment Card ──
                    PaymentCard(state = state)

                    Spacer(modifier = Modifier.height(12.dp))

                    // ── Actions Card ──
                    ActionsCard(
                        state = state,
                        onUpdateFare = onUpdateFare,
                        onCallDriver = onCallDriver,
                        onCancelRide = onCancelRide,
                        onShareRide = onShareRide
                    )

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        } // end main card Column
    }
}

// ─── Arriving Info Card (ETA + Vehicle + Plate) ────────────────────────

@Composable
private fun ArrivingInfoCard(state: ArrivingUiState) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            // Left side: ETA + vehicle + color
            Column(modifier = Modifier.weight(1f)) {
                // ETA status
                val statusText = when {
                    state.etaLabel.isNotBlank() -> state.etaLabel
                    state.ridePhase == RidePhase.ARRIVED -> "Arrived at pickup"
                    state.ridePhase == RidePhase.STARTED -> "Ride in progress"
                    else -> "Arriving"
                }
                PoppinsText(
                    text = statusText,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Vehicle info
                if (state.driverInfo.vehicleBrand.isNotBlank() || state.driverInfo.vehicleModel.isNotBlank()) {
                    PoppinsText(
                        text = buildString {
                            append("Vehicle - ")
                            if (state.driverInfo.vehicleBrand.isNotBlank()) append(state.driverInfo.vehicleBrand)
                            if (state.driverInfo.vehicleModel.isNotBlank()) {
                                if (state.driverInfo.vehicleBrand.isNotBlank()) append(" ")
                                append(state.driverInfo.vehicleModel)
                            }
                        },
                        fontSize = 13.sp,
                        color = InRideColors.Black
                    )
                }

                if (state.driverInfo.vehicleColor.isNotBlank()) {
                    PoppinsText(
                        text = "Color - ${state.driverInfo.vehicleColor}",
                        fontSize = 13.sp,
                        color = InRideColors.Black
                    )
                }
            }

            // Right side: License plate styled box
            if (state.driverInfo.vehiclePlate.isNotBlank()) {
                LicensePlateBox(plate = state.driverInfo.vehiclePlate)
            }
        }
    }
}

// ─── License Plate Box ─────────────────────────────────────────────────

@Composable
private fun LicensePlateBox(plate: String) {
    val plateShape = RoundedCornerShape(4.dp)
    val borderColor = Color(0xFFBDBDBD)
    // Basic attempt to split plate for displaying the alphanumeric layout nicely.
    val (part1, part2) = if (plate.contains(" ")) {
        val parts = plate.split(" ", limit = 2)
        parts[0] to parts[1]
    } else if (plate.length > 4) {
        plate.substring(0, 4) to plate.substring(4)
    } else {
        plate to ""
    }

    Row(
        modifier = Modifier
            .height(44.dp)
            .background(Color.White, plateShape)
            .border(1.dp, borderColor, plateShape),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left main section
        Column(modifier = Modifier.width(76.dp).fillMaxHeight()) {
            // Top section (empty)
            Row(modifier = Modifier.fillMaxWidth().weight(1f)) {
                Box(modifier = Modifier.weight(1f).fillMaxHeight())
                Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(borderColor))
                Box(modifier = Modifier.weight(1f).fillMaxHeight())
            }
            Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(borderColor))
            // Bottom section (plate text)
            Row(modifier = Modifier.fillMaxWidth().weight(1.3f)) {
                Box(modifier = Modifier.weight(1f)
                    .padding(horizontal = 5.dp)
                    .fillMaxHeight(), contentAlignment = Alignment.Center) {
                    PoppinsText(text = part1, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
                Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(borderColor))
                Box(modifier = Modifier.weight(1f).fillMaxHeight()
                    .padding(horizontal = 5.dp), contentAlignment = Alignment.Center) {
                    PoppinsText(text = part2, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        // Vertical divider for KSA section
        Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(borderColor))
        // KSA section
        Column(
            modifier = Modifier.width(20.dp).fillMaxHeight().padding(vertical = 3.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(modifier = Modifier.size(4.dp).background(borderColor, CircleShape))
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((-3).dp)) {
                PoppinsText("K", fontSize = 5.sp)
                PoppinsText("S", fontSize = 5.sp)
                PoppinsText("A", fontSize = 5.sp)
            }
            Box(modifier = Modifier.size(4.dp).background(Color.Black, CircleShape))
        }
    }
}

// ─── Promo / Warning Banners ────────────────────────────────────────────

@Composable
private fun PromoBanner(promoName: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(InRideColors.Green)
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
        PoppinsText(
            text = promoName,
            fontSize = 12.sp,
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
            .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
            .background(Color(0xFF706FC8))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        contentAlignment = Alignment.Center
    ) {
        PoppinsText(
            text = message,
            fontSize = 13.sp,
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
        PoppinsText(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = Color.White
        )
        PoppinsText(
            text = time,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = Color.White
        )
    }
}

// ─── Driver Action Row (Avatar, Chat, Whatsapp, Safety) ────────────────

@Composable
private fun DriverActionRow(
    state: ArrivingUiState,
    onChat: () -> Unit,
    onWhatsApp: () -> Unit,
    onCallDriver: () -> Unit,
    onSafety: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(InRideColors.White, RoundedCornerShape(12.dp))
            .border(1.dp, Color(0xFFEBEBEB), RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Driver avatar + name
        ActionIconColumn(
            onClick = {},
            label = state.driverInfo.name.ifBlank { "Driver" }
        ) {
            Box(contentAlignment = Alignment.TopEnd) {
                AsyncImage(
                    model = state.driverInfo.imageUrl,
                    contentDescription = "Driver photo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(InRideColors.GreyLight2),
                    placeholder = painterResource(R.drawable.ic_profile),
                    error = painterResource(R.drawable.ic_profile)
                )
                Icon(
                    painter = painterResource(R.drawable.ic_verified),
                    contentDescription = null,
                    modifier = Modifier.size(15.dp),
                    tint = Color.Unspecified
                )
            }
        }

        // Chat button
        ActionIconColumn(
            onClick = onChat,
            label = "Chat"
        ) {

                Icon(
                    painter = painterResource(R.drawable.ic_chat_icon),
                    contentDescription = "Chat",
                    modifier = Modifier.size(42.dp),
                    tint = Color.Unspecified
                )

             if (state.hasUnreadChat) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(Color.Red)
                        .align(Alignment.TopEnd)
                )
            }
        }

        // Whatsapp button
        ActionIconColumn(
            onClick = onWhatsApp,
            label = "Whatsapp"
        ) {

                Icon(
                    painter = painterResource(R.drawable.whatsapp),
                    contentDescription = "Whatsapp",
                    modifier = Modifier.size(42.dp),
                    tint = Color.Unspecified
                )

        }

        // Safety button
        ActionIconColumn(
            onClick = onSafety,
            label = "Safety"
        ) {

                Icon(
                    painter = painterResource(R.drawable.ic_securty),
                    contentDescription = "Safety",
                    modifier = Modifier.size(42.dp),
                    tint = Color.Unspecified
                )

        }
    }
}

@Composable
private fun ActionIconColumn(
    onClick: () -> Unit,
    label: String,
    content: @Composable BoxScope.() -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Box(content = content)
        Spacer(modifier = Modifier.height(6.dp))
        PoppinsText(
            text = label,
            fontSize = 11.sp,
            color = InRideColors.Black,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

// ─── Company Info ───────────────────────────────────────────────────────

@Composable
private fun CompanyInfoCard(info: CompanyInfo) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(InRideColors.White, RoundedCornerShape(12.dp))
            .border(1.dp, Color(0xFFEBEBEB), RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    PoppinsText(
                        text = "Driver provided by",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.Black,
                        modifier = Modifier.weight(1f)
                    )
                    PoppinsText(
                        text = "Verified",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = InRideColors.BlueLight,
                        modifier = Modifier
                            .background(InRideColors.GreyLight, RoundedCornerShape(12.dp))
                            .padding(horizontal = 6.dp, vertical = 3.dp)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                PoppinsText(text = info.name, fontSize = 11.sp, color = InRideColors.Black)
                if (info.licenseNumber.isNotBlank()) {
                    PoppinsText(text = info.licenseNumber, fontSize = 11.sp, color = InRideColors.Black)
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
                        PoppinsText(text = info.rating, fontSize = 11.sp, color = InRideColors.Black)
                    }
                }
            }
            if (info.logoUrl.isNotBlank()) {
                Spacer(modifier = Modifier.width(8.dp))
                AsyncImage(
                    model = info.logoUrl,
                    contentDescription = "Company logo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(45.dp)
                        .clip(CircleShape)
                        .background(InRideColors.GreyLight2),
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
    onEditDestination: () -> Unit,
    onUpdateCurrentLocation: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(InRideColors.White, RoundedCornerShape(12.dp))
            .border(1.dp, Color(0xFFEBEBEB), RoundedCornerShape(12.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(verticalAlignment = Alignment.Top) {
            // Location icons column with dotted line
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(end = 12.dp, top = 4.dp)
            ) {
                // Source icon
                Icon(
                    painter = painterResource(R.drawable.ic_search_place),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = Color.Unspecified
                )
                // Dotted connector line
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(50.dp)
                        .drawBehind {
                            drawLine(
                                color = Color(0xFFBDBDBD),
                                start = Offset(size.width / 2, 0f),
                                end = Offset(size.width / 2, size.height),
                                strokeWidth = 2f,
                                pathEffect = PathEffect.dashPathEffect(
                                    floatArrayOf(8f, 6f), 0f
                                )
                            )
                        }
                )
                // Destination icon
                Icon(
                    painter = painterResource(R.drawable.ic_current_location),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = Color.Unspecified
                )
            }

            // Address text column
            Column(modifier = Modifier.weight(1f)) {
                PoppinsText(
                    text = state.pickupAddress.ifBlank { "Pickup location" },
                    fontSize = 13.sp,
                    color = InRideColors.Black,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                // Update current location link
                if (state.ridePhase != RidePhase.STARTED) {
                    PoppinsText(
                        text = "Update current location",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = InRideColors.BlueLight,
                        modifier = Modifier
                            .padding(top = 4.dp, bottom = 4.dp)
                            .clickable(onClick = onUpdateCurrentLocation)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                PoppinsText(
                    text = state.dropAddress.ifBlank { "Drop location" },
                    fontSize = 13.sp,
                    color = InRideColors.Black,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Edit destination
        if (state.canEditDestination && state.ridePhase != RidePhase.STARTED) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onEditDestination)
                    .padding(top = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(R.drawable.edit_destination),
                    contentDescription = "Edit destination",
                    modifier = Modifier.size(20.dp),
                    tint = Color.Unspecified
                )
                Spacer(modifier = Modifier.width(8.dp))
                PoppinsText(
                    text = "Edit Destination",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = InRideColors.BlueLight
                )
            }
        }
    }
}

// ─── Payment Card ───────────────────────────────────────────────────────

@Composable
private fun PaymentCard(state: ArrivingUiState) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(InRideColors.White, RoundedCornerShape(12.dp))
            .border(1.dp, Color(0xFFEBEBEB), RoundedCornerShape(12.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painter = painterResource(R.drawable.ic_cash_new),
                contentDescription = "Payment",
                modifier = Modifier.size(24.dp),
                tint = Color.Unspecified
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                PoppinsText(
                    text = "Ride Fare",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.Black
                )
                if (state.paymentDescription.isNotBlank()) {
                    PoppinsText(
                        text = state.paymentDescription,
                        fontSize = 12.sp,
                        color = InRideColors.GreyLight3
                    )
                }
            }
        }
        PoppinsText(
            text = "${state.fareAmount} ${state.currency}",
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = InRideColors.Black
        )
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
            .background(InRideColors.White, RoundedCornerShape(12.dp))
            .border(1.dp, Color(0xFFEBEBEB), RoundedCornerShape(12.dp))
            .padding(vertical = 4.dp)
    ) {
        // Share ride details
        ActionRow(
            iconRes = R.drawable.share_ride_details,
            label = "Share ride details",
            onClick = onShareRide,
            showArrow = true
        )

        // Contact driver
        ActionRow(
            iconRes = R.drawable.contact_icon_ic,
            label = "Contact driver",
            onClick = onCallDriver,
            showArrow = true
        )

        // Cancel ride
        if (state.canCancel) {
            ActionRow(
                iconRes = R.drawable.ic_ride_cancel,
                label = "Cancel Ride",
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
            modifier = Modifier.size(22.dp),
            tint = Color.Unspecified
        )
        Spacer(modifier = Modifier.width(12.dp))
        PoppinsText(
            text = label,
            fontSize = 14.sp,
            color = Color.Black,
            modifier = Modifier.weight(1f)
        )
        if (showArrow) {
            Icon(
                imageVector = Icons.Filled.KeyboardArrowRight,
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                tint = InRideColors.BlueLight
            )
        }
    }
}


@Composable
fun LookingForDriverCard(
    progress: Int,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        // Top shadow gradient
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color(0x40000000))
                    )
                )
        )
    Surface(
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
        color = Color.White,
        shadowElevation = 0.dp,
        tonalElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(40.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color(0xFFD0D0D0))
                    .align(Alignment.CenterHorizontally)
            )

            Spacer(modifier = Modifier.height(16.dp))

            PoppinsText(
                text = "Looking for driver",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.Black
            )

            Spacer(modifier = Modifier.height(4.dp))

            PoppinsText(
                text = "Please wait while we find a driver for you",
                fontSize = 11.sp,
                color = InRideColors.GreyLight3
            )

            Spacer(modifier = Modifier.height(16.dp))

            LinearProgressIndicator(
                progress = progress / 100f,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = InRideColors.Green,
                trackColor = InRideColors.GreyLight2
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
    } // end outer Column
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
        PoppinsText(
            text = "Your driver is finishing another ride nearby",
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = Color.Black
        )
    }
}
