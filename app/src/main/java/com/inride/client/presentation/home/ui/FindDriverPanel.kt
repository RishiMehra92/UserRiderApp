package com.inride.client.presentation.home.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.inride.client.domain.models.verifyOTP.ChasingPromotion
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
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

import coil.compose.AsyncImage
import coil.request.ImageRequest
import androidx.compose.ui.draw.drawBehind
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.components.PoppinsButton
import com.inride.client.presentation.components.PoppinsText

// ─── Data classes ──────────────────────────────────────────────

/**
 * UI state for the promo banner displayed above the vehicle list.
 */
data class PromoBannerUiState(
    val isVisible: Boolean = false,
    val title: String = "",
    val description: String = "",
    val imageUrl: String = "",
    val isApplied: Boolean = false,
    val isOutstanding: Boolean = false,
    val backgroundColorHex: String = "",  // e.g. "#678f0f" from popup_colur_code
    /** Show multi-ride progress bar (only when max_per_user > 1). */
    val showProgress: Boolean = false,
    /** 1-based current step: (rides_taken + 1).coerceAtMost(progressTotal). */
    val progressCurrent: Int = 0,
    /** max_per_user value from backend. */
    val progressTotal: Int = 0
)


data class PaymentUiState(
    val paymentMode: String = "",
    val paymentIconRes: Int = R.drawable.ic_cash_new,
    val promoCode: String = "",
    val isPromoApplied: Boolean = false
)

/**
 * Multi-ride progress row: numbered step circles connected by bars.
 * Green = completed or active step; muted white = remaining steps.
 *
 * @param progressCurrent 1-based current step index, e.g. 1 when rides_taken == 0.
 * @param progressTotal   max_per_user value (total number of steps to show).
 */
@Composable
private fun PromoProgressRow(
    progressCurrent: Int,
    progressTotal: Int,
    modifier: Modifier = Modifier
) {
    val activeColor = Color(0xFFA6E22E)               // green for completed / active
    val inactiveColor = Color.White.copy(alpha = 0.35f) // muted for remaining steps

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (progressTotal <= 10) {
            // Steps + connecting bars — weight(1f) on bars fills remaining space evenly
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (i in 1..progressTotal) {
                    val isActiveStep = i <= progressCurrent

                    // Numbered step circle
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(if (isActiveStep) activeColor else inactiveColor),
                        contentAlignment = Alignment.Center
                    ) {
                        PoppinsText(
                            text = "$i",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    // Connecting bar (not drawn after the last step)
                    if (i < progressTotal) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(3.dp)
                                .background(if (isActiveStep) activeColor else inactiveColor)
                        )
                    }
                }
            }
        } else {
            // Sleek continuous progress indicator for large values
            val progressFraction = if (progressTotal > 0) progressCurrent.toFloat() / progressTotal.toFloat() else 0f
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(inactiveColor)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progressFraction)
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(activeColor)
                )
            }
        }

        Spacer(modifier = Modifier.width(10.dp))

        // Step counter label e.g. "1/5"
        PoppinsText(
            text = "$progressCurrent/$progressTotal",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
    }
}

@Composable
fun PromoBanner(
    state: PromoBannerUiState,
    onApplyClick: () -> Unit,
    onClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    // Use dynamic background color from API, fallback to olive green
    val bgColor = remember(state.backgroundColorHex) {
        try {
            if (state.backgroundColorHex.isNotEmpty()) {
                Color(android.graphics.Color.parseColor(state.backgroundColorHex))
            } else {
                Color(0xFF8B9F1C)
            }
        } catch (_: Exception) {
            Color(0xFF8B9F1C)
        }
    }

    if (state.isOutstanding) {
        // ── Outstanding balance banner (no progress UI) ──────────────────────────
        Row(
            modifier = modifier
                .fillMaxWidth()
                .clickable { onClick() }
                .shadow(elevation = 8.dp, shape = RoundedCornerShape(12.dp))
                .background(color = InRideColors.DarkBlue, shape = RoundedCornerShape(12.dp))
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                PoppinsText(
                    text = state.title,
                    fontWeight = FontWeight.Medium,
                    fontSize = 15.sp,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    } else {
        // ── Normal promo banner (optional multi-ride progress UI) ─────────────────
        Column(
            modifier = modifier
                .fillMaxWidth()
                .padding(vertical = 0.dp)
                .shadow(elevation = 4.dp, shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                .background(color = bgColor, shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                .clickable { onClick() }
        ) {
            // Progress row — only when max_per_user > 1
            if (state.showProgress && state.progressTotal > 1) {
                PromoProgressRow(
                    progressCurrent = state.progressCurrent,
                    progressTotal = state.progressTotal,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 0.dp)
                )
            }

            // Promo content row: icon + title/description + Apply Code
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, top = 12.dp, end = 16.dp, bottom = 24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Promo image (restored to before title and desc)
                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(state.imageUrl.ifEmpty { null })
                        .crossfade(true)
                        .build(),
                    contentDescription = "Promo",
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(6.dp)),
                    contentScale = ContentScale.Crop
                )

                Spacer(modifier = Modifier.width(8.dp))

                // Title + description
                Column(modifier = Modifier.weight(1f)) {
                    PoppinsText(
                        text = state.title,
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (state.description.isNotEmpty()) {
                        PoppinsText(
                            text = state.description,
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.9f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                // Apply Code button
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(100.dp))
                        .background(Color.White)
                        .clickable { onApplyClick() }
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    PoppinsText(
                        text = if (state.isApplied) stringResource(R.string.applied)
                        else stringResource(R.string.apply_code),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = bgColor
                    )
                }
            }
        }
    }
}


@Composable
fun ActionRow(
    isScheduleOn: Boolean,
    scheduleDateTime: String,
    onHourlyRidesClick: () -> Unit,
    onScheduleClick: () -> Unit,
    isHourlyEnabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 0.dp),
        horizontalArrangement = if (isHourlyEnabled) Arrangement.SpaceBetween else Arrangement.End,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Hourly Rides pill — only visible when hourly rides are enabled
        if (isHourlyEnabled) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .border(1.dp, InRideColors.BlueLight, RoundedCornerShape(10.dp))
                    .clickable { onHourlyRidesClick() }
                    .padding(start = 8.dp, top = 3.dp, bottom = 3.dp, end = 8.dp),
            ) {
                PoppinsText(
                    text = stringResource(R.string.hourly_ride),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = InRideColors.BlueLight
                )
            }
        }

        // Schedule pill
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .border(1.dp, InRideColors.BlueLight, RoundedCornerShape(10.dp))
                .clickable { onScheduleClick() }
                .padding(start = 8.dp, top = 3.dp, bottom = 3.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(R.drawable.driver_sheet_active_time),
                contentDescription = null,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            PoppinsText(
                text = if (isScheduleOn && scheduleDateTime.isNotEmpty()) {
                    scheduleDateTime
                } else {
                    stringResource(R.string.Now)
                },
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = InRideColors.BlueLight
            )
            Spacer(modifier = Modifier.width(4.dp))
            Image(
                painter = painterResource(R.drawable.ic_arrow_down),
                contentDescription = null,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

// ─── Bottom payment bar ───────────────────────────────────────

@Composable
fun BottomPaymentBar(
    payment: PaymentUiState,
    selectedVehicleName: String,
    isScheduleOn: Boolean = false,
    isConfirmEnabled: Boolean,
    isLoading: Boolean,
    onPaymentMethodClick: () -> Unit,
    onDiscountsClick: () -> Unit,
    onConfirmClick: () -> Unit,
    modifier: Modifier = Modifier
) {


        Box(
            modifier = Modifier
                .fillMaxWidth()
                // Implement top-only shadow using vertical gradient drawn behind the box
                .drawBehind {
                    val shadowColor = Color.Black.copy(alpha = 0.08f)
                    val shadowHeight = 12.dp.toPx()
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(shadowColor, Color.Transparent),
                            startY = -shadowHeight,
                            endY = 0f
                        ),
                        topLeft = Offset(0f, -shadowHeight),
                        size = androidx.compose.ui.geometry.Size(size.width, shadowHeight)
                    )
                }
                .clip(RoundedCornerShape(16.dp))
                .background(InRideColors.White)
                .border(
                    width = 1.dp,
                    color = InRideColors.GreyLight2,
                    shape = RoundedCornerShape(16.dp)
                )
        ) {

            Column(
                modifier = Modifier.fillMaxWidth()
            ) {

                Column(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .padding(top = 8.dp, bottom = 12.dp)
                ) {
                    // Payment Method + Discounts row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Payment Method section
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onPaymentMethodClick() }
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                PoppinsText(
                                    text = stringResource(R.string.payment_method),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = InRideColors.Black
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Image(
                                    painter = painterResource(R.drawable.ic_arrow_up),
                                    contentDescription = null,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Image(
                                    painter = painterResource(
                                        if (payment.paymentMode.isEmpty()) R.drawable.wallet
                                        else payment.paymentIconRes
                                    ),
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                PoppinsText(
                                    text = payment.paymentMode.ifEmpty {
                                        stringResource(R.string.cash_payment)
                                    },
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = InRideColors.GreyText
                                )
                            }
                        }

                        // Discounts section
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onDiscountsClick() }
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                            horizontalAlignment = Alignment.End
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                PoppinsText(
                                    text = stringResource(R.string.discount),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = InRideColors.Black
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Image(
                                    painter = painterResource(R.drawable.ic_arrow_up),
                                    contentDescription = null,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Image(
                                    painter = painterResource(
                                        if (payment.isPromoApplied) R.drawable.discount_new
                                        else R.drawable.ic_promo_new
                                    ),
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                PoppinsText(
                                    text = if (payment.isPromoApplied && payment.promoCode.isNotEmpty()) {
                                        payment.promoCode
                                    } else {
                                        stringResource(R.string.enter_code)
                                    },
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = InRideColors.GreyText
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Confirm button — shimmer while vehicle name is loading, then show actual button
                    if (selectedVehicleName.isEmpty()) {
                        // Shimmer placeholder matching button dimensions
                        val transition = rememberInfiniteTransition(label = "buttonShimmer")
                        val shimmerX by transition.animateFloat(
                            initialValue = -300f,
                            targetValue = 900f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(durationMillis = 1200, easing = LinearEasing),
                                repeatMode = RepeatMode.Restart
                            ),
                            label = "shimmerX"
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .clip(RoundedCornerShape(28.dp))
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(
                                            Color(0xFFE0E0E0),
                                            Color(0xFFF5F5F5),
                                            Color(0xFFE0E0E0)
                                        ),
                                        start = Offset(shimmerX, 0f),
                                        end = Offset(shimmerX + 300f, 0f)
                                    )
                                )
                        )
                    } else {
                        PoppinsButton(
                            text = if (isScheduleOn && selectedVehicleName.isNotEmpty()) {
                                "${stringResource(R.string.schedule_ride)} $selectedVehicleName".trim()
                            } else {
                                "${stringResource(R.string.select)} $selectedVehicleName".trim()
                            },
                            onClick = onConfirmClick,
                            isEnabled = isConfirmEnabled,
                            isLoading = isLoading,
                            backgroundColor = InRideColors.DarkBlue,
                            cornerRadius = 28.dp,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
              //  Spacer(modifier = Modifier.height(100.dp))
            }
        }
   // }
}

// ─── Chasing Promotion Banner ─────────────────────────────────────────────────

/**
 * UI state for the chasing-promotion (returning-user campaign) banner.
 * Populated from the `chasing_promotion` list in the login/sync response.
 */
data class ChasingPromoBannerUiState(
    val isVisible: Boolean = false,
    val tiers: List<ChasingPromotion> = emptyList(),
    val ridesTaken: Int = 0,
    val maxPerUser: Int = 0
) {
    /** The active tier (is_selected == 1), or null if none. */
    val selectedTier: ChasingPromotion? get() = tiers.firstOrNull { it.isSelected == 1 }

    /** 1-based position of the selected tier. e.g. item at index 2 → 3. 0 if none selected. */
    val selectedPosition: Int
        get() {
            val idx = tiers.indexOfFirst { it.isSelected == 1 }
            return if (idx >= 0) idx + 1 else 0
        }

    /**
     * Number of tiers COMPLETED before the selected one (0-based index of selected tier).
     * e.g. is_selected on index 2 → completedCount = 2, so display shows "2/3".
     * This represents "you have passed N milestones out of total".
     */
    val completedCount: Int
        get() {
            val idx = tiers.indexOfFirst { it.isSelected == 1 }
            return if (idx >= 0) idx else 0
        }

    /** Terms of the currently selected (is_selected == 1) tier. */
    val selectedTerms: String?
        get() = selectedTier?.termsNConds?.takeIf { it.isNotBlank() }
}

/**
 * Chasing-promotion banner matching the design:
 *  • Dark navy background
 *  • Progress bar: percentage labels connected by coloured bars (active = green)
 *  • Title + sub_desc from the selected tier
 *  • Ride Status counter + ℹ️ icon that opens a terms dialog
 */
@Composable
fun ChasingPromoBanner(
    state: ChasingPromoBannerUiState,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    // Guard: hide if no data or no selected tier
    if (!state.isVisible || state.tiers.isEmpty() || state.selectedTier == null) return

    val navyBg = Color(0xFF0D1B3E)
    val activeGreen = Color(0xFFA6E22E)
    val inactiveBar = Color.White.copy(alpha = 0.25f)
    val labelColor = Color.White
    // Re-capture as a non-null local val so the compiler can smart-cast it.
    // The guard above already checked state.selectedTier == null, but since
    // selectedTier is a computed property (get()), Kotlin can't smart-cast
    // across a second property access — hence ?: return for safety.
    val selectedTier = state.selectedTier ?: return
    val total = state.tiers.size
    val selectedPosition = state.selectedPosition
    // completedCount = 0-based index of the selected tier = number of tiers the user has PASSED.
    // e.g. is_selected on index 2 → completedCount=2, display shows "2/3" (completed 2 of 3 milestones).
    val completedCount = state.completedCount

    // Diagnostic log (once per composition)
    androidx.compose.runtime.LaunchedEffect(state) {
        android.util.Log.d("CHASING_PROMO", "ChasingPromoBanner composed: tiers=$total selectedPos=$selectedPosition completedCount=$completedCount title=${selectedTier?.title} subDesc=${selectedTier?.subDesc}")
    }



    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 0.dp)
            .shadow(elevation = 4.dp, shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
            .background(color = navyBg, shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .padding(start = 16.dp, top = 10.dp, end = 16.dp, bottom = 22.dp)
    ) {
        if (state.maxPerUser > 1) {
            PromoProgressRow(
                progressCurrent = state.ridesTaken,
                progressTotal = state.maxPerUser,
                modifier = Modifier.padding(bottom = 12.dp)
            )
        }

        // ── Progress bar row: label — bar — label — bar — … ──────────────────
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            state.tiers.forEachIndexed { idx, tier ->
                // A tier is "reached" when the user's ride_count has met or exceeded its fromRides threshold.
                // ride_count is the same across all tiers (it's the user's total rides).
                val isReached = tier.rideCount >= tier.fromRides
                val isActive = tier.isSelected == 1

                // Discount label: use `discount` field; append % only for promo_type == 1.
                val discountLabel = if (tier.promoType == 1) "${tier.discount}%" else "${tier.discount}"
                PoppinsText(
                    text = discountLabel,
                    fontSize = 10.sp,
                    fontWeight = if (isReached) FontWeight.Bold else FontWeight.Normal,
                    color = if (isReached) activeGreen else labelColor.copy(alpha = 0.5f)
                )

                // Connecting bar between this tier and the next:
                // highlight green if the current tier is reached (bar "fills in" after the milestone is met).
                if (idx < state.tiers.lastIndex) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(3.dp)
                            .padding(horizontal = 4.dp)
                            .background(
                                color = if (isReached) activeGreen else inactiveBar,
                                shape = RoundedCornerShape(2.dp)
                            )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // ── Icon + Title/SubDesc row + Ride Status ───────────────────────────
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Promo Image from API or fallback to percentage badge
            if (selectedTier.promoImage.isNotEmpty()) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(selectedTier.promoImage)
                        .crossfade(true)
                        .build(),
                    contentDescription = "Promo Icon",
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(Color.White.copy(alpha = 0.15f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    PoppinsText(text = "%", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = activeGreen)
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            // Title + description
            Column(modifier = Modifier.weight(1f)) {
                PoppinsText(
                    text = selectedTier?.title ?: "",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                PoppinsText(
                    text = selectedTier?.subDesc ?: "",
                    fontSize = 11.sp,
                    color = Color.White.copy(alpha = 0.8f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Ride status + info icon
            Column(horizontalAlignment = Alignment.End) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PoppinsText(
                        // Show ride_count / fromRides of the selected tier
                        // e.g. ride_count=5, fromRides=9 → "5/9"
                        text = "${selectedTier.rideCount}/${selectedTier.fromRides}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    // ℹ️ info icon — tappable to show terms
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .background(Color.White.copy(alpha = 0.2f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        PoppinsText(
                            text = "i",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
                PoppinsText(
                    text = stringResource(R.string.ride_status),
                    fontSize = 9.sp,
                    color = Color.White.copy(alpha = 0.6f)
                )
            }
        }
    }
}