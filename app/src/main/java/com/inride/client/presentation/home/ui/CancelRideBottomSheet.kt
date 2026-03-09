package com.inride.client.presentation.home.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsButton
import com.inride.client.presentation.theme.PoppinsText

// ─── State ──────────────────────────────────────────────────────


data class CancelRideSheetState(
    val isVisible: Boolean = false,
    val reasons: List<String> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String = "",
    val chargeMessage: String = "",
    val isROR: Boolean = false
)

// ─── Bottom Sheet ───────────────────────────────────────────────

/**
 * Compose ModalBottomSheet for cancelling a ride.
 * Two-step flow:
 *  1. Confirmation — "Do you really want to cancel?"
 *  2. Reason selection — pick a reason, then confirm cancellation.
 *
 * Replaces dialog_cancel_ride.xml + RideCancellationActivity.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CancelRideBottomSheet(
    state: CancelRideSheetState,
    onConfirmCancel: (reason: String) -> Unit,
    onDismiss: () -> Unit
) {
    if (!state.isVisible) return

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    // Step 0 = confirmation, Step 1 = reason selection
    var step by remember { mutableIntStateOf(0) }
    var selectedReasonIndex by remember { mutableIntStateOf(-1) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        dragHandle = null
    ) {
        AnimatedContent(
            targetState = step,
            transitionSpec = {
                (slideInHorizontally { it } + fadeIn())
                    .togetherWith(slideOutHorizontally { -it } + fadeOut())
            },
            label = "CancelRideStep"
        ) { currentStep ->
            when (currentStep) {
                0 -> ConfirmationStep(
                    chargeMessage = state.chargeMessage,
                    onBack = onDismiss,
                    onConfirm = { step = 1 }
                )
                1 -> ReasonSelectionStep(
                    reasons = state.reasons,
                    selectedIndex = selectedReasonIndex,
                    isLoading = state.isLoading,
                    errorMessage = state.errorMessage,
                    onReasonSelected = { selectedReasonIndex = it },
                    onCancelRide = {
                        if (selectedReasonIndex >= 0 && selectedReasonIndex < state.reasons.size) {
                            onConfirmCancel(state.reasons[selectedReasonIndex])
                        }
                    },
                    onBack = { step = 0 }
                )
            }
        }
    }
}

// ─── Step 1: Confirmation ───────────────────────────────────────

@Composable
private fun ConfirmationStep(
    chargeMessage: String,
    onBack: () -> Unit,
    onConfirm: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(top = 24.dp, bottom = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Cancel icon
        Icon(
            painter = painterResource(R.drawable.ic_ride_cancel),
            contentDescription = null,
            tint = Color.Unspecified,
            modifier = Modifier.size(48.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        PoppinsText(
            text = stringResource(R.string.do_you_really_want_to_cancel_the_ride),
            fontSize = 17.sp,
            fontWeight = FontWeight.SemiBold,
            color = InRideColors.Black,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Subtitle / charge warning
        val subtitle = chargeMessage.ifEmpty {
            stringResource(R.string.you_might_have_to_wait_longer_if_you_cancel)
        }
        PoppinsText(
            text = subtitle,
            fontSize = 14.sp,
            color = Color(0xFF6B6B6B),
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp)
        )

        Spacer(modifier = Modifier.height(28.dp))

        // Buttons: Back | Confirm
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Back button (outlined)
            PoppinsButton(
                text = stringResource(R.string.back),
                onClick = onBack,
                backgroundColor = Color.White,
                textColor = InRideColors.Black,
                borderColor = Color(0xFFE0E0E0),
                cornerRadius = 24.dp,
                modifier = Modifier.weight(1f)
            )

            // Confirm button (red)
            PoppinsButton(
                text = stringResource(R.string.confirm),
                onClick = onConfirm,
                backgroundColor = Color(0xFFE53935),
                textColor = Color.White,
                cornerRadius = 24.dp,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

// ─── Step 2: Reason Selection ───────────────────────────────────

@Composable
private fun ReasonSelectionStep(
    reasons: List<String>,
    selectedIndex: Int,
    isLoading: Boolean,
    errorMessage: String,
    onReasonSelected: (Int) -> Unit,
    onCancelRide: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 20.dp, bottom = 32.dp)
    ) {
        // Header with back arrow
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_back_black_new),
                contentDescription = "Back",
                tint = InRideColors.Black,
                modifier = Modifier
                    .size(24.dp)
                    .clickable { onBack() }
            )
            Spacer(modifier = Modifier.width(12.dp))
            PoppinsText(
                text = stringResource(R.string.oh_no_what_went_wrong),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = InRideColors.Black
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Reason list
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            itemsIndexed(reasons) { index, reason ->
                CancelReasonItem(
                    reason = reason,
                    isSelected = index == selectedIndex,
                    onClick = { onReasonSelected(index) }
                )
                if (index < reasons.lastIndex) {
                    Divider(
                        color = Color(0xFFF0F0F0),
                        thickness = 1.dp,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }
            }
        }

        // Error message
        if (errorMessage.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            PoppinsText(
                text = errorMessage,
                fontSize = 12.sp,
                color = Color(0xFFE53935),
                modifier = Modifier.padding(horizontal = 24.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Cancel Ride button
        PoppinsButton(
            text = stringResource(R.string.cancel_ride),
            onClick = onCancelRide,
            isEnabled = selectedIndex >= 0 && !isLoading,
            isLoading = isLoading,
            backgroundColor = Color(0xFFE53935),
            textColor = Color.White,
            cornerRadius = 28.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        )
    }
}

// ─── Reason Item ────────────────────────────────────────────────

@Composable
private fun CancelReasonItem(
    reason: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) Color(0xFFF5F5FF) else Color.Transparent
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PoppinsText(
                text = reason,
                fontSize = 15.sp,
                fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal,
                color = InRideColors.Black,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(12.dp))
            // Radio indicator
            Surface(
                modifier = Modifier.size(22.dp),
                shape = CircleShape,
                color = Color.Transparent,
                border = BorderStroke(
                    width = 2.dp,
                    color = if (isSelected) InRideColors.DarkBlue else Color(0xFFBDBDBD)
                )
            ) {
                if (isSelected) {
                    // Inner filled circle
                    Surface(
                        modifier = Modifier
                            .padding(4.dp)
                            .size(14.dp),
                        shape = CircleShape,
                        color = InRideColors.DarkBlue
                    ) {}
                }
            }
        }
    }
}
