package com.inride.client.presentation.home.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.components.PoppinsButton
import com.inride.client.presentation.theme.PoppinsFamily
import com.inride.client.presentation.components.PoppinsText
import kotlinx.coroutines.delay

// ─── State ──────────────────────────────────────────────────────

data class CancelRideSheetState(
    val isVisible: Boolean = false,
    val reasons: List<String> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String = "",
    val chargeMessage: String = "",
    val isROR: Boolean = false,
    val acceptTimeStr: String = "",
    val thresholdMinutes: Int = 0,
    val cancellationCharge: Double = 0.0,
    val currency: String = "SAR"
)


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CancelRideBottomSheet(
    state: CancelRideSheetState,
    onConfirmCancel: (reason: String) -> Unit,
    onDismiss: () -> Unit
) {
    if (!state.isVisible) return

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    // Step 0 = confirmation, Step 1 = reason selection, Step 2 = custom reason input
    var step by remember { mutableIntStateOf(0) }
    var selectedReasonIndex by remember { mutableIntStateOf(-1) }
    var customReason by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        dragHandle = null,
        scrimColor = Color(0x99000000)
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
                    state = state,
                    onBack = onDismiss,
                    onConfirm = { step = 1 }
                )
                1 -> ReasonSelectionStep(
                    reasons = state.reasons,
                    selectedIndex = selectedReasonIndex,
                    isLoading = state.isLoading,
                    errorMessage = state.errorMessage,
                    onReasonSelected = { selectedReasonIndex = it },
                    onOthersClick = {
                        selectedReasonIndex = -1
                        customReason = ""
                        step = 2
                    },
                    onDone = {
                        if (selectedReasonIndex >= 0 && selectedReasonIndex < state.reasons.size) {
                            onConfirmCancel(state.reasons[selectedReasonIndex])
                        }
                    },
                    onBack = { step = 0 }
                )
                2 -> CustomReasonStep(
                    customReason = customReason,
                    isLoading = state.isLoading,
                    errorMessage = state.errorMessage,
                    onReasonChanged = { customReason = it },
                    onDone = {
                        if (customReason.isNotBlank()) {
                            onConfirmCancel(customReason.trim())
                        }
                    },
                    onBack = { step = 1 }
                )
            }
        }
    }
}

// ─── Step 1: Confirmation ────────────────────────────────────────

@Composable
private fun ConfirmationStep(
    state: CancelRideSheetState,
    onBack: () -> Unit,
    onConfirm: () -> Unit
) {
    // Timer state — stable keys so the coroutine only restarts when threshold data changes
    var timerText by rememberSaveable(state.acceptTimeStr, state.thresholdMinutes) {
        mutableStateOf("")
    }
    var isChargeActive by rememberSaveable(state.acceptTimeStr, state.thresholdMinutes) {
        mutableStateOf(false)
    }

    LaunchedEffect(state.acceptTimeStr, state.thresholdMinutes) {
        android.util.Log.d(
            "CancelTimer",
            "accept_time=${state.acceptTimeStr} threshold=${state.thresholdMinutes}min " +
                    "charge=${state.cancellationCharge} ${state.currency}"
        )

        val hasThresholdData = state.thresholdMinutes > 0 && state.acceptTimeStr.isNotBlank()

        if (hasThresholdData) {
            val sdf = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.ENGLISH)
            val acceptMillis = try {
                sdf.parse(state.acceptTimeStr)?.time ?: 0L
            } catch (e: Exception) {
                android.util.Log.e("CancelTimer", "Failed to parse accept_time: ${state.acceptTimeStr}", e)
                0L
            }

            if (acceptMillis > 0L) {
                val targetMillis = acceptMillis + (state.thresholdMinutes * 60 * 1000L)
                // If the window already expired before the sheet opened, activate charge immediately
                val initialDiff = targetMillis - System.currentTimeMillis()
                if (initialDiff <= 0) {
                    isChargeActive = true
                    timerText = ""
                } else {
                    while (true) {
                        val diff = targetMillis - System.currentTimeMillis()
                        if (diff > 0) {
                            isChargeActive = false
                            val totalSecs = (diff / 1000).toInt()
                            val m = totalSecs / 60
                            val s = totalSecs % 60
                            timerText = String.format("%d:%02d", m, s)
                        } else {
                            isChargeActive = true
                            timerText = ""
                            break
                        }
                        delay(1000L)
                    }
                }
            } else {
                // accept_time couldn't be parsed — don't auto-trigger charge
                isChargeActive = false
                timerText = ""
            }
        } else {
            // No threshold data — don't auto-trigger charge warning
            // Charge is only shown once the timer countdown expires
            isChargeActive = false
            timerText = ""
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp)
            .padding(top = 16.dp, bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // ── Free cancellation countdown — top of sheet, red bold ─────
        if (timerText.isNotEmpty() && !isChargeActive) {
            PoppinsText(
                text = "Free Cancellation  $timerText",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFC62828),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        // Illustration
        androidx.compose.foundation.Image(
            painter = painterResource(R.drawable.cancel_ride),
            contentDescription = null,
            modifier = Modifier.size(160.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        PoppinsText(
            text = stringResource(R.string.cancel_your_ride),
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = InRideColors.Black,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        // ── Chargeable warning card (shown after free window expires) ─
        if (isChargeActive) {
            val chargeMsg = buildChargeMessage(state)
            if (chargeMsg.isNotEmpty()) {
                CancellationChargeWarning(message = chargeMsg)
                Spacer(modifier = Modifier.height(12.dp))
            }
        }

        PoppinsText(
            text = stringResource(R.string.cancelling_next_ride),
            fontSize = 13.sp,
            color = Color(0xFF757575),
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp)
        )

        Spacer(modifier = Modifier.height(28.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // "Cancel Ride" — red pill
            PoppinsButton(
                text = stringResource(R.string.cancel_ride),
                onClick = onConfirm,
                backgroundColor = Color(0xFFC62828),
                textColor = Color.White,
                cornerRadius = 28.dp,
                modifier = Modifier.fillMaxWidth()
            )
            // "No, keep my ride" — light gray pill
            PoppinsButton(
                text = stringResource(R.string.no_keep_my_ride),
                onClick = onBack,
                backgroundColor = Color(0xFFF2F2F5),
                textColor = InRideColors.Black,
                cornerRadius = 28.dp,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

// ─── Free Cancellation Chip ──────────────────────────────────────

@Composable
private fun FreeCancellationChip(timerText: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = Color(0xFFE8F5E9),
                shape = RoundedCornerShape(12.dp)
            )
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_ride_cancel),
            contentDescription = null,
            tint = Color(0xFF2E7D32),
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        PoppinsText(
            text = "Free cancellation ends in  $timerText",
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF2E7D32)
        )
    }
}

// ─── Cancellation Charge Warning ────────────────────────────────

@Composable
private fun CancellationChargeWarning(message: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = Color(0xFFFFEBEE),
                shape = RoundedCornerShape(12.dp)
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_ride_cancel),
            contentDescription = null,
            tint = Color(0xFFC62828),
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        PoppinsText(
            text = message,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFFC62828),
            modifier = Modifier.weight(1f)
        )
    }
}

// ─── Helpers ─────────────────────────────────────────────────────

@Composable
private fun buildChargeMessage(state: CancelRideSheetState): String {
    return when {
        state.cancellationCharge > 0.0 -> stringResource(
            R.string.cancellation_charge_of_will_be_applied,
            state.cancellationCharge,
            state.currency
        )
        state.chargeMessage.isNotEmpty() -> state.chargeMessage
        else -> ""
    }
}

// ─── Step 2: Reason Selection ────────────────────────────────────

@Composable
private fun ReasonSelectionStep(
    reasons: List<String>,
    selectedIndex: Int,
    isLoading: Boolean,
    errorMessage: String,
    onReasonSelected: (Int) -> Unit,
    onOthersClick: () -> Unit,
    onDone: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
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
                Divider(
                    color = Color(0xFFF0F0F0),
                    thickness = 1.dp,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }
        }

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

        PoppinsButton(
            text = stringResource(R.string.done),
            onClick = onDone,
            isEnabled = selectedIndex >= 0 && !isLoading,
            isLoading = isLoading,
            backgroundColor = InRideColors.DarkBlue,
            textColor = Color.White,
            cornerRadius = 28.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        )
    }
}

// ─── Step 3: Custom Reason Input ─────────────────────────────────

@Composable
private fun CustomReasonStep(
    customReason: String,
    isLoading: Boolean,
    errorMessage: String,
    onReasonChanged: (String) -> Unit,
    onDone: () -> Unit,
    onBack: () -> Unit
) {
    val focusRequester = remember { FocusRequester() }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 20.dp, bottom = 32.dp)
    ) {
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
                text = stringResource(R.string.cancellation_reason),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = InRideColors.Black
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        BasicTextField(
            value = customReason,
            onValueChange = onReasonChanged,
            textStyle = TextStyle(
                fontFamily = PoppinsFamily,
                fontSize = 15.sp,
                color = InRideColors.Black
            ),
            cursorBrush = SolidColor(InRideColors.DarkBlue),
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .padding(horizontal = 24.dp)
                .focusRequester(focusRequester),
            decorationBox = { innerTextField ->
                if (customReason.isEmpty()) {
                    PoppinsText(
                        text = stringResource(R.string.type_your_reason_here),
                        fontSize = 15.sp,
                        color = Color(0xFFBDBDBD)
                    )
                }
                innerTextField()
            }
        )

        Divider(
            color = InRideColors.DarkBlue,
            thickness = 1.5.dp,
            modifier = Modifier.padding(horizontal = 24.dp)
        )

        if (errorMessage.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            PoppinsText(
                text = errorMessage,
                fontSize = 12.sp,
                color = Color(0xFFE53935),
                modifier = Modifier.padding(horizontal = 24.dp)
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        PoppinsButton(
            text = stringResource(R.string.done),
            onClick = onDone,
            isEnabled = customReason.isNotBlank() && !isLoading,
            isLoading = isLoading,
            backgroundColor = InRideColors.DarkBlue,
            textColor = Color.White,
            cornerRadius = 28.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        )
    }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }
}

// ─── Reason Item ──────────────────────────────────────────────────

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

// ─── Others Item (kept for future use) ───────────────────────────

@Composable
private fun OthersItem(onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PoppinsText(
                text = stringResource(R.string.others),
                fontSize = 15.sp,
                fontWeight = FontWeight.Normal,
                color = InRideColors.Black,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Icon(
                painter = painterResource(R.drawable.ic_right_arrow),
                contentDescription = stringResource(R.string.others),
                tint = InRideColors.Black,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}
