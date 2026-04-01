package com.inride.client.presentation.arriving.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.material3.rememberStandardBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.inride.client.presentation.arriving.model.ArrivingUiState
import com.inride.client.presentation.arriving.model.RidePhase
import com.inride.client.presentation.arriving.viewmodel.ArrivingDriverViewModel
import com.inride.client.presentation.home.ui.PlacePickerOverlay
import com.inride.client.presentation.home.ui.PlacePickerState

/**
 * Root Compose screen for ArrvingDriverActivityNew.
 * Replaces the XML bottom sheet (slidingLayoutAssigning) content.
 *
 * This composable is hosted in a ComposeView that overlays the Google Map.
 * It does NOT replace the map — only the bottom sheet and overlays.
 */
@Composable
fun ArrivingDriverScreen(
    viewModel: ArrivingDriverViewModel,
    placePickerState: PlacePickerState,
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
    onPlacePickerBack: () -> Unit,
    onPlacePickerMyLocation: () -> Unit,
    onPlacePickerConfirm: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()

    ArrivingDriverScreenContent(
        state = state,
        placePickerState = placePickerState,
        onCallDriver = onCallDriver,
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
        onPlacePickerBack = onPlacePickerBack,
        onPlacePickerMyLocation = onPlacePickerMyLocation,
        onPlacePickerConfirm = onPlacePickerConfirm,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArrivingDriverScreenContent(
    state: ArrivingUiState,
    placePickerState: PlacePickerState,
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
    onPlacePickerBack: () -> Unit,
    onPlacePickerMyLocation: () -> Unit,
    onPlacePickerConfirm: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scaffoldState = rememberBottomSheetScaffoldState(
        bottomSheetState = rememberStandardBottomSheetState(
            initialValue = SheetValue.PartiallyExpanded,
            skipHiddenState = true
        )
    )

    val configuration = LocalConfiguration.current
    val peekHeight = (configuration.screenHeightDp * 0.75f).dp
    val maxHeight = (configuration.screenHeightDp * 0.85f).dp

    Box(modifier = modifier.fillMaxSize()) {
        // BottomSheetScaffold for native expand/collapse drag over map
        BottomSheetScaffold(
            scaffoldState = scaffoldState,
            sheetPeekHeight = peekHeight, // 75% of screen height
            sheetContainerColor = Color.Transparent, // We draw our own backgrounds
            sheetShadowElevation = 0.dp, // Removes default Material 3 shadow
            sheetTonalElevation = 0.dp, // Removes default Material 3 tonal overlay
            sheetShape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp), // Fixes the grey corner bleed!
            sheetDragHandle = null, // We have our own drag handle inside ArrivingDriverCard
            sheetContent = {
                // Global Clipping Column ensures only the TOP-MOST visible item 
                // gets the 20dp rounded corners against the map.
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = maxHeight)
                        .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                ) {


                    // ROR banner at the very top (above white card/warning/promo)
                    AnimatedVisibility(
                        visible = state.showDriverFinishingBanner,
                        enter = fadeIn() + slideInVertically { it },
                        exit = fadeOut() + slideOutVertically { it }
                    ) {
                        DriverFinishingBanner(modifier = Modifier.fillMaxWidth())
                    }

                    // Warning banner (moved from inside card to top-level stack)
                    AnimatedVisibility(
                        visible = state.showCustomerWarning && state.customerWarning.isNotBlank(),
                        enter = fadeIn() + slideInVertically { it },
                        exit = fadeOut() + slideOutVertically { it }
                    ) {
                        WarningBanner(message = state.customerWarning)
                    }


                    // No spacers needed between banners if we want a seamless stack!

                    // Main bottom sheet content
                    when (state.ridePhase) {
                        RidePhase.WAITING_SESSION -> {
                            LookingForDriverCard(
                                progress = state.lookingProgress,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        else -> {
                            ArrivingDriverCard(
                                state = state,
                                onCallDriver = onCallDriver,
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
            // Standard screen content is empty, underlying map handles the visual background
        }

        // Safety toolkit overlay
        AnimatedVisibility(
            visible = state.showSafetySheet,
            enter = slideInVertically { it },
            exit = slideOutVertically { it },
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Dim background
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xA1B8BAC6))
                        .clickable(
                            indication = null,
                            interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                        ) { onDismissSafety() }
                )
                SafetyToolkitSheet(
                    state = state,
                    onEmergencyAssist = onEmergencyAssist,
                    onShareTrip = onShareTripDetails,
                    onInRideSupport = onInRideSupport,
                    onDismiss = onDismissSafety,
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                )
            }
        }

        // Emergency assist overlay
        AnimatedVisibility(
            visible = state.showEmergencySheet,
            enter = slideInVertically { it },
            exit = slideOutVertically { it },
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xA1B8BAC6))
                        .clickable(
                            indication = null,
                            interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                        ) { onDismissEmergency() }
                )
                EmergencyAssistSheet(
                    state = state,
                    onCallEmergency = onEmergencyCall,
                    onDismiss = onDismissEmergency,
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                )
            }
        }

        // ── Place Picker Overlay (Set on Map for updating pickup location) ──
        PlacePickerOverlay(
            state = placePickerState,
            onBackClick = onPlacePickerBack,
            onMyLocationClick = onPlacePickerMyLocation,
            onConfirmClick = onPlacePickerConfirm,
            onNoRegionConfirmClick = onPlacePickerBack
        )
    }
}
