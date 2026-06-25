package com.inride.client.presentation.arriving.ui

import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.inride.client.R
import com.inride.client.core.util.Utils.toCapitalized
import com.inride.client.domain.models.LoginOtp.PlateStructure
import com.inride.client.presentation.arriving.model.*
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.components.PoppinsText
import com.inride.client.presentation.arriving.util.PlateMapper

@androidx.compose.material3.ExperimentalMaterial3Api
@Composable
fun ArrivingDriverCard(
    state: ArrivingUiState,
    onCallDriver: () -> Unit,
    onPhoneCallClick: () -> Unit,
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
    var showContactOptions by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer(clip = false)
            .drawBehind {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.5f),
                            Color.Transparent
                        ),
                        startY = -40f,
                        endY = 0f
                    )
                )
            }
            .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
            .background(Color.White)
    ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                // ── Drag handle ──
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
                        label =stringResource(R.string.free_time) ,//"Free waiting"
                        time = state.waitingTimeInfo.freeWaitingTime,
                        labelColor = InRideColors.Black,
                        timeColor = InRideColors.Green,
                        backgroundColor = InRideColors.GreyLight
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
                if (state.waitingTimeInfo.showPaidWaiting) {
                    WaitingTimeBanner(
                        label = stringResource(R.string.paid_time),//"Paid waiting",
                        time = state.waitingTimeInfo.paidWaitingTime,
                        labelColor =InRideColors.Black,
                        timeColor = InRideColors.Red,
                        backgroundColor = InRideColors.GreyLight
                    )
                    Spacer(modifier = Modifier.height(8.dp))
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
                        onPhoneCallClick = onPhoneCallClick,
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
                        onContactDriverClick = { showContactOptions = true },
                        onCancelRide = onCancelRide,
                        onShareRide = onShareRide
                    )

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }

    if (showContactOptions) {
        ContactOptionsBottomSheet(
            onDismiss = { showContactOptions = false },
            onPhoneCall = {
                showContactOptions = false
                onPhoneCallClick()
            },
            onSocketCall = {
                showContactOptions = false
                onCallDriver()
            }
        )
    }
}


// ─── Arriving Info Card (ETA + Vehicle + Plate) ────────────────────────

@Composable
private fun ArrivingInfoCard(state: ArrivingUiState) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, bottom = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            // Left side: ETA + Vehicle details
            Column(modifier = Modifier.weight(1f)) {
                // ETA status
                // For ROR: driver is still coming → never show "Driving to destination"
                val statusText = when {
                    state.isRideOnRideActive && state.etaLabel.isNotBlank() -> state.etaLabel
                    state.isRideOnRideActive -> stringResource(R.string.arriving)
                    state.etaLabel.isNotBlank() -> state.etaLabel
                    state.ridePhase == RidePhase.ARRIVED -> stringResource(R.string.arrived_for_pickup)
                    state.ridePhase == RidePhase.STARTED -> stringResource(R.string.driving_to_destination)
                    else -> stringResource(R.string.arriving)
                }
                PoppinsText(
                    text = statusText,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )

                Spacer(modifier = Modifier.height(6.dp))

                if (state.driverInfo.vehicleBrand.isNotBlank() || state.driverInfo.vehicleModel.isNotBlank() || state.driverInfo.vehicleColor.isNotBlank() || state.isLoading) {
                    PoppinsText(
                        text = buildString {
                            val brandInfo = buildString {
                                if (state.driverInfo.vehicleBrand.isNotBlank()) append(state.driverInfo.vehicleBrand)
                                if (state.driverInfo.vehicleModel.isNotBlank()) {
                                    if (isNotBlank()) append(" ")
                                    append(state.driverInfo.vehicleModel)
                                }
                                if (state.isLoading && state.driverInfo.vehicleBrand.isBlank()) append("BMW Series i")
                            }
                            append(brandInfo)
                            
                            val colorInfo = if (state.isLoading && state.driverInfo.vehicleColor.isBlank()) "Beige" else state.driverInfo.vehicleColor
                            if (colorInfo.isNotBlank()) {
                                if (brandInfo.isNotBlank()) append(" · ")
                                append(colorInfo)
                            }
                        },
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = InRideColors.Black
                    )
                }
            }

            // Right side: License plate box
            val ps = state.driverInfo.plateStructure
            Box(modifier = Modifier.padding(top = 2.dp)) {
                when {
                    PlateMapper.shouldShowStructuredPlate(ps) -> {
                        StructuredLicensePlate(plateStructure = ps!!)
                    }
                    state.driverInfo.vehiclePlate.isNotBlank() && state.driverInfo.showSimpleVehiclePlate ->
                        SimpleVehiclePlateBadge(plate = state.driverInfo.vehiclePlate)
                    state.driverInfo.vehiclePlate.isNotBlank() || state.isLoading ->
                        LicensePlateBox(plate = state.driverInfo.vehiclePlate.ifBlank { "ABC 1234" })
                }
            }
        }
    }
}

@Composable
private fun SimpleVehiclePlateBadge(plate: String) {
    Box(
        modifier = Modifier
            .background(Color(0xFFE8E8F0), RoundedCornerShape(4.dp))
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        PoppinsText(
            text = plate.uppercase(),
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = InRideColors.Black,
            maxLines = 1
        )
    }
}

// ─── License Plate Box ─────────────────────────────────────────────────

@Composable
private fun LicensePlateBox(plate: String) {
    val plateShape = RoundedCornerShape(4.dp)
    val borderColor = Color(0xFFBDBDBD)
    // Basic attempt to split plate for displaying the alphanumeric layout nicely.
    // Cleanup: Remove hyphens and force upper case as requested.
    val cleanedPlate = plate.replace("-", "").uppercase()
    val (part1, part2) = if (cleanedPlate.contains(" ")) {
        val parts = cleanedPlate.split(" ", limit = 2)
        parts[0] to parts[1]
    } else if (cleanedPlate.length > 4) {
        cleanedPlate.substring(0, 4) to cleanedPlate.substring(4)
    } else {
        cleanedPlate to ""
    }

    Row(
        modifier = Modifier
            .height(48.dp)
            .background(Color.White, plateShape)
            .border(1.dp, borderColor, plateShape),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left main section
        Column(modifier = Modifier.width(120.dp).fillMaxHeight()) {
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
                    .padding(horizontal = 0.dp), contentAlignment = Alignment.Center) {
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
            Icon(
                painter = painterResource(R.drawable.palm),
                contentDescription = null,
              //  modifier = Modifier.size(12.dp),
                tint = Color.Unspecified
            )
           // Box(modifier = Modifier.size(4.dp).background(borderColor, CircleShape))
//            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((-3).dp)) {
//                PoppinsText("K", fontSize = 6.sp, fontWeight = FontWeight.Medium)
//                PoppinsText("S", fontSize = 6.sp,fontWeight = FontWeight.Medium)
//                PoppinsText("A", fontSize = 6.sp,fontWeight = FontWeight.Medium)
//            }
//            Box(modifier = Modifier.size(4.dp).background(InRideColors.GreyLight3, CircleShape))
        }
    }
}

// ─── Structured Saudi License Plate ────────────────────────────────────────
// Matches iOS layout exactly:
//
//  ┌──────────────┬───────────┬───────┐
//  │  ٢٣٤١  (Ar) │ عرو  (Ar) │  🌴   │
//  ├──────────────┼───────────┤  KSA  │
//  │  2341  (En) │ ERU  (En) │       │
//  └──────────────┴───────────┴───────┘
//     ← Numbers col →← Letters col →← KSA →

@Composable
private fun StructuredLicensePlate(plateStructure: PlateStructure) {
    val borderColor = Color(0xFFBDBDBD)
    val plateShape = RoundedCornerShape(4.dp)

    // Build per-column display strings
    val arNumbers   = plateStructure.numbers?.mapNotNull { it.ar }.orEmpty().joinToString("")
    val enNumbers   = plateStructure.numbers?.mapNotNull { it.en }.orEmpty().joinToString("")
    val arAlphabets = plateStructure.alphabets?.mapNotNull { it.ar }.orEmpty().joinToString(" ")
    val enAlphabets = plateStructure.alphabets?.mapNotNull { it.en }.orEmpty().joinToString("")

    Row(
        modifier = Modifier
            .height(52.dp)
            .background(Color.White, plateShape)
            .border(1.dp, borderColor, plateShape),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // ── Column 1: Numbers (Arabic top / English bottom) ──
        PlateColumn(
            topText = arNumbers,
            bottomText = enNumbers,
            borderColor = borderColor,
            modifier = Modifier.width(60.dp)
        )
        // ── Vertical divider ──
        Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(borderColor))
        // ── Column 2: Alphabets (Arabic top / English bottom) ──
        PlateColumn(
            topText = arAlphabets,
            bottomText = enAlphabets,
            borderColor = borderColor,
            modifier = Modifier.width(50.dp)
        )
        // ── Vertical divider ──
        Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(borderColor))
        // ── KSA / Palm column ──
        Column(
            modifier = Modifier
                .width(22.dp)
                .fillMaxHeight()
                .padding(vertical = 3.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(
                painter = painterResource(R.drawable.palm),
                contentDescription = null,
                tint = Color.Unspecified
            )
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy((-2).dp)
            ) {
                PoppinsText("K", fontSize = 5.5.sp, fontWeight = FontWeight.Medium, color = Color.Black)
                PoppinsText("S", fontSize = 5.5.sp, fontWeight = FontWeight.Medium, color = Color.Black)
                PoppinsText("A", fontSize = 5.5.sp, fontWeight = FontWeight.Medium, color = Color.Black)
            }
        }
    }
}

/** Reusable sub-column: Arabic text on top half, English text on bottom half. */
@Composable
private fun PlateColumn(
    topText: String,
    bottomText: String,
    borderColor: Color,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxHeight()) {
        Box(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = topText,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(borderColor))
        Box(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            PoppinsText(
                text = bottomText,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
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
fun WarningBanner(message: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF6362C1))
            .padding(horizontal = 12.dp, vertical = 8.dp),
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
private fun WaitingTimeBanner(
    label: String,
    time: String,
    labelColor: Color,
    timeColor: Color,
    backgroundColor: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
           // .background(backgroundColor)
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        PoppinsText(
            text = label,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = labelColor
        )
        Box(
            modifier = Modifier
                .background(backgroundColor, RoundedCornerShape(6.dp))
                .padding(horizontal = 12.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            PoppinsText(
                text = time,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = timeColor,
                textAlign = TextAlign.Center
            )
        }
    }
}

// ─── Driver Action Row (Avatar, Chat, Whatsapp, Safety) ────────────────

@Composable
private fun DriverActionRow(
    state: ArrivingUiState,
    onChat: () -> Unit,
    onWhatsApp: () -> Unit,
    onCallDriver: () -> Unit,
    onPhoneCallClick: () -> Unit,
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
            label = state.driverInfo.name.toCapitalized().ifBlank { stringResource(R.string.driver) }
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

        // Chat button — disabled during ROR (driver is finishing another ride)
        ActionIconColumn(
            onClick = if (state.isRideOnRideActive) ({}) else onChat,
            label = stringResource(R.string.chat)
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_chat_icon),
                contentDescription = stringResource(R.string.chat),
                modifier = Modifier.size(42.dp),
                tint = if (state.isRideOnRideActive) Color(0xFFBDBDBD) else Color.Unspecified
            )
            if (!state.isRideOnRideActive && state.hasUnreadChat) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(Color.Red)
                        .align(Alignment.TopEnd)
                )
            }
        }

        // WhatsApp button — disabled during ROR
        ActionIconColumn(
            onClick = if (state.isRideOnRideActive) ({}) else onWhatsApp,
            label = stringResource(R.string.whatsapp)
        ) {
            Icon(
                painter = painterResource(R.drawable.whatsapp),
                contentDescription = stringResource(R.string.whatsapp),
                modifier = Modifier.size(42.dp),
                tint = if (state.isRideOnRideActive) Color(0xFFBDBDBD) else Color.Unspecified
            )
        }

        // Safety button — disabled during ROR
        ActionIconColumn(
            onClick = if (state.isRideOnRideActive) ({}) else onSafety,
            label = stringResource(R.string.safety)
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_securty),
                contentDescription = stringResource(R.string.safety),
                modifier = Modifier.size(42.dp),
                tint = if (state.isRideOnRideActive) Color(0xFFBDBDBD) else Color.Unspecified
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
            fontWeight = FontWeight.SemiBold,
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
                        text = stringResource(R.string.driver_provided_by),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.Black,
                        modifier = Modifier.weight(1f)
                    )
                    PoppinsText(
                        text = stringResource(R.string.verified),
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
    onUpdateCurrentLocation: () -> Unit,
    isReadOnly: Boolean = false
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(InRideColors.White, RoundedCornerShape(12.dp))
            .border(1.dp, Color(0xFFEBEBEB), RoundedCornerShape(12.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        // ── Pickup row: icon + address in same Row ──
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .background(InRideColors.BlueLight, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .background(Color.White, CircleShape)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            PoppinsText(
                text = state.pickupAddress.ifBlank { stringResource(R.string.pickup_location) },
                fontSize = 13.sp,
                color = InRideColors.Black,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // ── Middle section: dotted line runs continuously on the left ──
        Row(modifier = Modifier.height(IntrinsicSize.Min)) {
            // Dotted line centered under pickup icon (20dp icon → center at 10dp)
            Box(
                modifier = Modifier
                    .padding(start = 9.dp)
                    .width(2.dp)
                    .fillMaxHeight()
                    .drawBehind {
                        drawLine(
                            color = InRideColors.BlueLight,
                            start = Offset(size.width / 2, 0f),
                            end = Offset(size.width / 2, size.height),
                            strokeWidth = 2f,
                            pathEffect = PathEffect.dashPathEffect(
                                floatArrayOf(8f, 6f), 0f
                            )
                        )
                    }
            )

            // Right side content
            Column(
                modifier = Modifier
                    .padding(start = 21.dp)
                    .heightIn(min = 50.dp),
                verticalArrangement = Arrangement.Top // Moved to top to remove space from pickup address
            ) {
                if (!isReadOnly && state.ridePhase != RidePhase.STARTED && !state.isRideOnRideActive) {
                    Spacer(modifier = Modifier.height(3.dp))
                    PoppinsText(
                        text = stringResource(R.string.update_current_location),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = InRideColors.BlueLight,
                        modifier = Modifier
                            .clickable(onClick = onUpdateCurrentLocation)
                    )
                }
            }
        }

        // ── Drop row: icon + address in same Row ──
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .background(InRideColors.BlueLight, RoundedCornerShape(2.dp)),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .background(Color.White, RoundedCornerShape(1.dp))
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            PoppinsText(
                text = state.dropAddress.ifBlank { stringResource(R.string.drop_location) },
                fontSize = 13.sp,
                color = InRideColors.Black,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Edit destination — hidden during ROR (driver is finishing another ride)
        if (!isReadOnly && state.canEditDestination && !state.isRideOnRideActive) {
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
                    text = stringResource(R.string.edit_destination),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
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
                    text = stringResource(R.string.ride_fare),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.Black
                )
                if (state.paymentDescription.isNotBlank()) {
                    Spacer(modifier = Modifier.height(3.dp))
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
    onContactDriverClick: () -> Unit,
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
        // Share ride details — disabled during ROR
        if (state.isRideOnRideActive) {
            DisabledActionRow(
                iconRes = R.drawable.share_ride_details,
                label = stringResource(R.string.share_ride_details)
            )
        } else {
            ActionRow(
                iconRes = R.drawable.share_ride_details,
                label = stringResource(R.string.share_ride_details),
                onClick = onShareRide,
                showArrow = true
            )
        }

        // Contact Driver — disabled during ROR
        if (state.isRideOnRideActive) {
            DisabledActionRow(
                iconRes = R.drawable.ic_call,
                label = stringResource(R.string.contact_driver)
            )
        } else {
            ActionRow(
                iconRes = R.drawable.ic_call,
                label = stringResource(R.string.contact_driver),
                onClick = onContactDriverClick,
                showArrow = true
            )
        }
        // Cancel ride — always available
        if (state.canCancel) {
            ActionRow(
                iconRes = R.drawable.ic_ride_cancel,
                label = stringResource(R.string.cancel_ride),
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
                painter = painterResource(R.drawable.baseline_keyboard_arrow_right_24),
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                tint = InRideColors.BlueLight
            )
        }
    }
}


@Composable
fun LookingForDriverCard(
    timerSeconds: Int = 0,        // remaining countdown seconds (0 = no timer data yet)
    timerProgress: Float = 0f,    // 0f..1f fraction for progress bar
    totalSeconds: Int = 0,        // sessionRequestTime (for display only)
    onCancelRide: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer(clip = false)
            .drawBehind {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.5f),
                            Color.Transparent
                        ),
                        startY = -40f,
                        endY = 0f
                    )
                )
            }
            .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
            .background(Color.White)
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

            // Title row: "Looking for driver" + countdown on the right
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                PoppinsText(
                    text = stringResource(R.string.looking_for_driver),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.Black
                )
                // Show countdown only when we have a real timer value
                if (totalSeconds > 0) {
                    PoppinsText(
                        text = "${timerSeconds}s",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (timerSeconds <= 10) InRideColors.Red else InRideColors.Green
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            PoppinsText(
                text = stringResource(R.string.please_wait_finding_driver),
                fontSize = 11.sp,
                color = InRideColors.GreyLight3
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Determinate when we have sessionRequestTime from backend; indeterminate as fallback.
            if (totalSeconds > 0) {
                LinearProgressIndicator(
                    progress = timerProgress,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = if (timerSeconds <= 10) InRideColors.Red else InRideColors.Green,
                    trackColor = InRideColors.DarkBlue
                )
            } else {
                // Indeterminate fallback when no sessionRequestTime was provided
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = InRideColors.Green,
                    trackColor = InRideColors.DarkBlue
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun ReallocatingDriverCard(
    state: ArrivingUiState,
    onCancelRide: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer(clip = false)
            .drawBehind {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.5f),
                            Color.Transparent
                        ),
                        startY = -40f,
                        endY = 0f
                    )
                )
            }
            .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
            .background(Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Looking for driver card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(InRideColors.White, RoundedCornerShape(12.dp))
                    .border(1.dp, Color(0xFFEBEBEB), RoundedCornerShape(12.dp))
                    .padding(16.dp)
            ) {
                PoppinsText(
                    text = stringResource(R.string.looking_for_another_driver),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.Black
                )

                Spacer(modifier = Modifier.height(4.dp))

                PoppinsText(
                    text = stringResource(R.string.previous_driver_couldnt_confirm),
                    fontSize = 12.sp,
                    color = InRideColors.GreyLight3
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Thin progress bar below subtitle
                LinearProgressIndicator(
                    progress = state.reallocationProgress / 100f,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp)),
                    color = InRideColors.DarkBlue,
                    trackColor = Color(0xFFF2F2F2)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Profile placeholder
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_call),
                        contentDescription = null,
                        modifier = Modifier.size(56.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Address Card
            RideDetailsCard(
                state = state,
                onEditDestination = {},
                onUpdateCurrentLocation = {},
                isReadOnly = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Payment Card
            PaymentCard(state = state)

            Spacer(modifier = Modifier.height(12.dp))

            // Actions Card
            ReallocatingActionsCard(onCancelRide = onCancelRide)

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ReallocatingActionsCard(
    onCancelRide: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(InRideColors.White, RoundedCornerShape(12.dp))
            .border(1.dp, Color(0xFFEBEBEB), RoundedCornerShape(12.dp))
            .padding(vertical = 4.dp)
    ) {
        // Disabled Share ride details
        DisabledActionRow(
            iconRes = R.drawable.share_ride_details,
            label = stringResource(R.string.share_ride_details)
        )

        // Disabled Direct Phone Call
        DisabledActionRow(
            iconRes = R.drawable.ic_call,
            label = stringResource(R.string.callDriverByPhone)
        )

        // Enabled Cancel ride
        ActionRow(
            iconRes = R.drawable.ic_ride_cancel,
            label = stringResource(R.string.cancel_ride),
            onClick = onCancelRide,
            showArrow = true
        )
    }
}

@Composable
private fun DisabledActionRow(
    iconRes: Int,
    label: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = label,
            modifier = Modifier.size(22.dp),
            tint = Color(0xFFBDBDBD)
        )
        Spacer(modifier = Modifier.width(12.dp))
        PoppinsText(
            text = label,
            fontSize = 14.sp,
            color = Color(0xFFBDBDBD),
            modifier = Modifier.weight(1f)
        )
        Icon(
            painter = painterResource(R.drawable.baseline_keyboard_arrow_right_24),
            contentDescription = null,
            modifier = Modifier.size(24.dp),
            tint = Color(0xFFE0E0E0)
        )
    }
}

// ─── Driver Finishing Another Ride Banner ────────────────────────────────

@Composable
fun DriverFinishingBanner(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0xFF706FC8))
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
            text = stringResource(R.string.driver_finishing_another_ride),
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = Color.White
        )
    }
}

@androidx.compose.material3.ExperimentalMaterial3Api
@Composable
fun ContactOptionsBottomSheet(
    onDismiss: () -> Unit,
    onPhoneCall: () -> Unit,
    onSocketCall: () -> Unit
) {
    androidx.compose.material3.ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            PoppinsText(
                text = stringResource(R.string.contact_options),
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = InRideColors.Black
            )
            Spacer(modifier = Modifier.height(4.dp))
            PoppinsText(
                text = stringResource(R.string.carrier_rates_may_apply),
                fontSize = 16.sp,
                color = Color.Gray
            )
            Spacer(modifier = Modifier.height(24.dp))
            
            // Phone call option
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onPhoneCall() }
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(Color(0xFFF3F2FA), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_call),
                        contentDescription = "Phone Call",
                        modifier = Modifier.size(20.dp),
                        tint = Color.Unspecified
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                PoppinsText(
                    text = stringResource(R.string.call_captain_by_phone),
                    fontSize = 18.sp,
                    color = InRideColors.Black
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Socket call option
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSocketCall() }
                    .padding(vertical = 0.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_app_logo_round),
                        contentDescription = "InRide Call",
                        modifier = Modifier.size(36.dp)
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                PoppinsText(
                    text = stringResource(R.string.inride_call),
                    fontSize = 18.sp,
                    color = InRideColors.Black
                )
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
