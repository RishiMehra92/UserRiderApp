package com.inride.client.presentation.arriving.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
 import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.clickable
import androidx.compose.ui.text.style.TextAlign
 import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.material3.rememberStandardBottomSheetState
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.border
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Phone
import com.inride.client.R
import com.inride.client.presentation.arriving.model.ArrivingUiState
import com.inride.client.presentation.arriving.model.RidePhase
import com.inride.client.presentation.arriving.viewmodel.ArrivingDriverViewModel
import com.inride.client.presentation.components.PoppinsText


// Consistent scrim color used across all modal bottom sheets —
// matches the dark overlay style visible when the system share sheet opens
private val SheetScrimColor = Color(0x99000000)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArrivingDriverScreen(
    viewModel: ArrivingDriverViewModel,
    onCallDriver: () -> Unit,
    onCancelRide: () -> Unit,
    onChat: () -> Unit,
    onWhatsApp: () -> Unit,
    onShareRide: () -> Unit,
    onSafety: () -> Unit,
    onUpdateFare: () -> Unit,
    onEditDestination: () -> Unit,
    onUpdateCurrentLocation: () -> Unit,
    onBackClick: () -> Unit,
    onEmergencyAssist: () -> Unit,
    onShareTripDetails: () -> Unit,
    onInRideSupport: () -> Unit,
    onEmergencyCall: () -> Unit,
    onDismissSafety: () -> Unit,
    onDismissEmergency: () -> Unit,
    onMyLocationClick: () -> Unit,
    onDismissUpdateFare: () -> Unit,
    onConfirmUpdateFare: (newFare: String) -> Unit,
    onBottomSheetHeightChanged: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()
    val context = androidx.compose.ui.platform.LocalContext.current

    ArrivingDriverScreenContent(
        state = state,
        onCallDriver = onCallDriver,
        onPhoneCallClick = {
            val phone = state.driverInfo.phoneNumber
            if (phone.isNotBlank()) {
                val intent = android.content.Intent(android.content.Intent.ACTION_DIAL).apply {
                    data = android.net.Uri.parse("tel:$phone")
                }
                context.startActivity(intent)
            }
        },
        onCancelRide = onCancelRide,
        onChat = onChat,
        onWhatsApp = onWhatsApp,
        onShareRide = onShareRide,
        onSafety = onSafety,
        onUpdateFare = onUpdateFare,
        onEditDestination = onEditDestination,
        onUpdateCurrentLocation = onUpdateCurrentLocation,
        onBackClick = onBackClick,
        onEmergencyAssist = onEmergencyAssist,
        onShareTripDetails = onShareTripDetails,
        onInRideSupport = onInRideSupport,
        onEmergencyCall = onEmergencyCall,
        onDismissSafety = onDismissSafety,
        onDismissEmergency = onDismissEmergency,
        onMyLocationClick = onMyLocationClick,
        onDismissUpdateFare = onDismissUpdateFare,
        onConfirmUpdateFare = onConfirmUpdateFare,
        onRetryReallocationTimeout = { viewModel.retryReallocation() },
        onConfirmReallocationTimeout = { viewModel.dismissReallocationTimeoutDialog() },
        onDismissReallocationCancel = { viewModel.dismissReallocationCancelConfirm() },
        onConfirmReallocationCancel = { viewModel.confirmReallocationCancel() },
        onRetryLooking = { viewModel.retryLooking() },
        onDismissLooking = { viewModel.dismissLookingTimeoutDialog() },
        onBottomSheetHeightChanged = onBottomSheetHeightChanged,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArrivingDriverScreenContent(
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
    onBackClick: () -> Unit,
    onEmergencyAssist: () -> Unit,
    onShareTripDetails: () -> Unit,
    onInRideSupport: () -> Unit,
    onEmergencyCall: () -> Unit,
    onDismissSafety: () -> Unit,
    onDismissEmergency: () -> Unit,
    onMyLocationClick: () -> Unit,
    onDismissUpdateFare: () -> Unit,
    onConfirmUpdateFare: (newFare: String) -> Unit,
    onRetryReallocationTimeout: () -> Unit,
    onConfirmReallocationTimeout: () -> Unit,
    onDismissReallocationCancel: () -> Unit,
    onConfirmReallocationCancel: () -> Unit,
    onRetryLooking: () -> Unit,
    onDismissLooking: () -> Unit,
    onBottomSheetHeightChanged: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val scaffoldState = rememberBottomSheetScaffoldState(
        bottomSheetState = rememberStandardBottomSheetState(
            initialValue = SheetValue.PartiallyExpanded,
            skipHiddenState = true
        )
    )

    val configuration = LocalConfiguration.current
    val peekHeight = (configuration.screenHeightDp * 0.48f).dp
    val maxHeight = (configuration.screenHeightDp * 0.75f).dp
    val density = androidx.compose.ui.platform.LocalDensity.current

    Box(modifier = modifier.fillMaxSize()) {
        // ── Callback Timer Bar ──
        if (state.callbackTimerSeconds > 0 && !state.isReallocating) {
            val minutes = state.callbackTimerSeconds / 60
            val seconds = state.callbackTimerSeconds % 60
            val timeStr = String.format("%02d:%02d", minutes, seconds)
            
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp)
                    .background(Color.Red)
                    .padding(top = 12.dp)
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                PoppinsText(
                    text = stringResource(R.string.request_callback, timeStr),
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
        }

        // ── Active Call Bar ──
        if (com.inride.client.core.util.MyApplication.isCallActive && !state.isReallocating) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = if (state.callbackTimerSeconds > 0) 55.dp else 0.dp)
                    .height(55.dp)
                    .background(com.inride.client.presentation.theme.InRideColors.BlueLight)
                    .clickable { onCallDriver() }
                    .padding(top = 12.dp)
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Phone,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    PoppinsText(
                        text = stringResource(R.string.return_to_call),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            }
        }
        // ── Back Button Removed ──


         BottomSheetScaffold(
            scaffoldState = scaffoldState,
            sheetPeekHeight = peekHeight,
            containerColor = Color.Transparent,
            contentColor = Color.Transparent,
            sheetContainerColor = Color.Transparent,
            sheetShadowElevation = 0.dp,
            sheetTonalElevation = 0.dp,
            sheetShape = RoundedCornerShape(0.dp),
            sheetDragHandle = {},
            sheetContent = {

                // Warning banner background color peeks behind the white card's
                // rounded corners — same pattern as promo banner in vehicle listing
                val showWarning = state.showCustomerWarning && state.customerWarning.isNotBlank()

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = maxHeight)
                        .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                        .background(
                            if (showWarning) Color(0xFF6362C1)
                            else Color.Transparent
                        )
                ) {

                    // ROR banner at the very top
                    AnimatedVisibility(
                        visible = state.showDriverFinishingBanner && !state.isReallocating && state.ridePhase != RidePhase.WAITING_SESSION && state.ridePhase != RidePhase.REALLOCATING,
                        enter = fadeIn() + slideInVertically { it },
                        exit = fadeOut() + slideOutVertically { it }
                    ) {
                        DriverFinishingBanner(modifier = Modifier.fillMaxWidth())
                    }

                    // Warning banner text — sits above the white card.
                    // The purple background on the parent Column peeks
                    // behind the card's rounded top corners.
                    AnimatedVisibility(
                        visible = showWarning,
                        enter = fadeIn() + slideInVertically { it },
                        exit = fadeOut() + slideOutVertically { it }
                    ) {
                        WarningBanner(message = state.customerWarning)
                    }

                    // Main bottom sheet content
                    when (state.ridePhase) {
                        RidePhase.WAITING_SESSION -> {
                            LookingForDriverCard(
                                timerSeconds = state.lookingTimerSeconds,
                                timerProgress = state.lookingProgress,
                                totalSeconds = state.lookingTotalSeconds,
                                onCancelRide = onCancelRide,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        RidePhase.REALLOCATING -> {
                            ReallocatingDriverCard(
                                state = state,
                                onCancelRide = onCancelRide,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        else -> {
                            ArrivingDriverCard(
                                state = state,
                                onCallDriver = onCallDriver,
                                onPhoneCallClick = onPhoneCallClick,
                                onCancelRide = onCancelRide,
                                onChat = onChat,
                                onWhatsApp = onWhatsApp,
                                onShareRide = onShareRide,
                                onSafety = onSafety,
                                onUpdateFare = onUpdateFare,
                                onEditDestination = onEditDestination,
                                onUpdateCurrentLocation = onUpdateCurrentLocation,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        ) {
            // Empty — native map renders underneath this Compose layer
        }


        // ── My location button — floats above bottom sheet, dynamic offset ──
        val sheetOffset = try { scaffoldState.bottomSheetState.requireOffset() } catch (e: Exception) { 0f }
        val screenHeightPx = with(androidx.compose.ui.platform.LocalDensity.current) { configuration.screenHeightDp.dp.toPx() }
        val sheetHeightPx = if (sheetOffset > 0) (screenHeightPx - sheetOffset) else 0f
        val sheetHeightDp = with(androidx.compose.ui.platform.LocalDensity.current) { sheetHeightPx.toDp() }
        
        // Report height change back to activity to adjust native map padding
        androidx.compose.runtime.LaunchedEffect(sheetHeightPx) {
            onBottomSheetHeightChanged(sheetHeightPx.toInt())
        }

        IconButton(
            onClick = onMyLocationClick,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 12.dp, bottom = sheetHeightDp + 12.dp)
                .size(44.dp)
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_current_location_black),
                contentDescription = stringResource(R.string.my_location),
                tint = Color.Unspecified,
                modifier = Modifier.size(44.dp)
            )
        }

        // ── Safety toolkit sheet ──
        if (state.showSafetySheet) {
            ModalBottomSheet(
                onDismissRequest = onDismissSafety,
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                containerColor = Color.White,
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                dragHandle = null,
                scrimColor = SheetScrimColor
            ) {
                SafetyToolkitSheet(
                    state = state,
                    onEmergencyAssist = onEmergencyAssist,
                    onShareTrip = onShareTripDetails,
                    onInRideSupport = onInRideSupport,
                    onDismiss = onDismissSafety,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // ── Emergency assist sheet ──
        // scrimColor = Transparent because Safety sheet already provides the scrim underneath.
        // Showing both scrims causes double-darkening (much darker than Cancel/Share).
        if (state.showEmergencySheet) {
            ModalBottomSheet(
                onDismissRequest = onDismissEmergency,
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                containerColor = Color.White,
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                dragHandle = null,
                scrimColor = Color.Transparent
            ) {
                EmergencyAssistSheet(
                    state = state,
                    onCallEmergency = onEmergencyCall,
                    onDismiss = onDismissEmergency,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // ── Custom Fare Offer sheet ──
        if (state.showUpdateFareSheet) {
            ModalBottomSheet(
                onDismissRequest = onDismissUpdateFare,
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                containerColor = Color.White,
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                dragHandle = null,
                scrimColor = SheetScrimColor
            ) {
                UpdateFareSheet(
                    currentFare = state.currentRideFare,
                    currency = state.currency,
                    onConfirm = onConfirmUpdateFare,
                    onDismiss = onDismissUpdateFare,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // ── Reallocation Timeout Dialog ──
        if (state.showReallocationTimeoutDialog) {
            androidx.compose.ui.window.Dialog(
                onDismissRequest = { /* No-op, force click on button */ }
            ) {
                com.inride.client.presentation.adapters.ui.TimeoutDialog(
                    message = stringResource(R.string.reallocation_timeout_desc),
                    onRetry = onRetryReallocationTimeout,
                    onConfirm = onConfirmReallocationTimeout
                )
            }
        }

        // ── Looking Timeout Dialog (flag 131 / natural timer expiry) ──
        if (state.showLookingTimeoutDialog) {
            androidx.compose.ui.window.Dialog(
                onDismissRequest = { /* No-op, force click on button */ }
            ) {
                com.inride.client.presentation.adapters.ui.TimeoutDialog(
                    message = stringResource(R.string.no_driver_nearby_try_again),
                    onRetry = onRetryLooking,
                    onConfirm = onDismissLooking
                )
            }
        }

        // ── Reallocation Cancel Confirm Dialog ──
        if (state.showReallocationCancelConfirmDialog) {
            androidx.compose.ui.window.Dialog(
                onDismissRequest = onDismissReallocationCancel
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White)
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    com.inride.client.presentation.components.PoppinsText(
                        text = stringResource(R.string.cancel_ride),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    com.inride.client.presentation.components.PoppinsText(
                        text = stringResource(R.string.are_you_sure_you_want_to_cancel),
                        fontSize = 14.sp,
                        color = Color.Black,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // "No" button
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(45.dp)
                                .background(Color(0xFFF3F4F6), RoundedCornerShape(24.dp))
                                .clickable { onDismissReallocationCancel() },
                            contentAlignment = Alignment.Center
                        ) {
                            com.inride.client.presentation.components.PoppinsText(
                                text = stringResource(R.string.no),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black
                            )
                        }

                        // "Yes" button
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(45.dp)
                                .background(com.inride.client.presentation.theme.InRideColors.DarkBlue, RoundedCornerShape(24.dp))
                                .clickable { onConfirmReallocationCancel() },
                            contentAlignment = Alignment.Center
                        ) {
                            com.inride.client.presentation.components.PoppinsText(
                                text = stringResource(R.string.yes),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}
