package com.inride.client.presentation.arriving.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.inride.client.presentation.arriving.model.ArrivingUiState
import com.inride.client.presentation.arriving.model.RidePhase
import com.inride.client.presentation.arriving.viewmodel.ArrivingDriverViewModel
import com.inride.client.presentation.home.ui.DestinationSearchBar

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
    onCallDriver: () -> Unit,
    onCancelRide: () -> Unit,
    onChat: () -> Unit,
    onShareRide: () -> Unit,
    onSafety: () -> Unit,
    onUpdateFare: () -> Unit,
    onEditDestination: () -> Unit,
    onBackClick: () -> Unit,
    onEmergencyAssist: () -> Unit,
    onShareTripDetails: () -> Unit,
    onInRideSupport: () -> Unit,
    onEmergencyCall: () -> Unit,
    onDismissSafety: () -> Unit,
    onDismissEmergency: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()

    ArrivingDriverScreenContent(
        state = state,
        onCallDriver = onCallDriver,
        onCancelRide = onCancelRide,
        onChat = onChat,
        onShareRide = onShareRide,
        onSafety = onSafety,
        onUpdateFare = onUpdateFare,
        onEditDestination = onEditDestination,
        onBackClick = onBackClick,
        onEmergencyAssist = onEmergencyAssist,
        onShareTripDetails = onShareTripDetails,
        onInRideSupport = onInRideSupport,
        onEmergencyCall = onEmergencyCall,
        onDismissSafety = onDismissSafety,
        onDismissEmergency = onDismissEmergency,
        modifier = modifier
    )
}

@Composable
fun ArrivingDriverScreenContent(
    state: ArrivingUiState,
    onCallDriver: () -> Unit,
    onCancelRide: () -> Unit,
    onChat: () -> Unit,
    onShareRide: () -> Unit,
    onSafety: () -> Unit,
    onUpdateFare: () -> Unit,
    onEditDestination: () -> Unit,
    onBackClick: () -> Unit,
    onEmergencyAssist: () -> Unit,
    onShareTripDetails: () -> Unit,
    onInRideSupport: () -> Unit,
    onEmergencyCall: () -> Unit,
    onDismissSafety: () -> Unit,
    onDismissEmergency: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        // Destination search bar at the top — behind/above the bottom sheet
        if (state.dropAddress.isNotBlank()) {
            DestinationSearchBar(
                destinationText = state.dropAddress,
                onBackClick = onBackClick,
                onEditClick = onEditDestination,
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .padding(top = 10.dp)
            )
        }

        // Main bottom card — sits at the bottom of the screen
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
        ) {
            // ROR banner above the bottom sheet
            AnimatedVisibility(
                visible = state.showDriverFinishingBanner,
                enter = fadeIn() + slideInVertically { it },
                exit = fadeOut() + slideOutVertically { it }
            ) {
                DriverFinishingBanner(modifier = Modifier.padding(horizontal = 10.dp))
            }

            Spacer(modifier = Modifier.height(4.dp))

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
                        onShareRide = onShareRide,
                        onSafety = onSafety,
                        onUpdateFare = onUpdateFare,
                        onEditDestination = onEditDestination,
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(0.65f)
                    )
                }
            }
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
    }
}
