package com.inride.client.presentation.home.ui

import android.util.Log
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.Icon
import androidx.compose.ui.graphics.ColorFilter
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
import com.inride.client.R
import com.inride.client.domain.models.verifyOTP.ChasingPromotion
import com.inride.client.presentation.components.PoppinsText
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.noRippleClickable

object ChasingPromoSelector {
    data class Result(
        val selected: ChasingPromotion?,
        val next: ChasingPromotion?,
        val showEndFlag: Boolean
    )

    fun select(tiers: List<ChasingPromotion>): Result {
        // 1. Filter only active promotions
        val activeTiers = tiers.filter { it.isExpired == 0 }
        if (activeTiers.isEmpty()) {
            return Result(null, null, false)
        }

        // 2. Filter active promotions where is_selected == 1
        val selectedList = activeTiers.filter { it.isSelected == 1 }

        val selected = if (selectedList.size == 1) {
            selectedList[0]
        } else if (selectedList.size > 1) {
            // Choose the currently active range using ride_count / toRides / fromRides
            selectedList.firstOrNull { t ->
                val rideCount = t.rideCount
                val low = minOf(t.toRides, t.fromRides)
                val high = maxOf(t.toRides, t.fromRides)
                rideCount in low..high
            } ?: selectedList.firstOrNull { t ->
                val rideCount = t.rideCount
                val low = minOf(t.toRides, t.fromRides)
                rideCount < low
            } ?: selectedList.first()
        } else {
            // Fallback: use first active tier if none has isSelected == 1
            activeTiers.firstOrNull()
        }

        if (selected == null) {
            return Result(null, null, false)
        }

        // 3. Find next promotion after selected promotion in the activeTiers array
        val selectedIndex = activeTiers.indexOf(selected)
        val next = if (selectedIndex != -1 && selectedIndex < activeTiers.lastIndex) {
            activeTiers[selectedIndex + 1]
        } else {
            null
        }

        // 4. End flag is shown if there is no next active promotion
        val showEndFlag = next == null

        return Result(selected, next, showEndFlag)
    }
}

@Composable
fun ChasingPromoStrip(
    selectedPromotion: ChasingPromotion,
    nextPromotion: ChasingPromotion?,
    showEndFlag: Boolean,
    onClick: (() -> Unit)?,
    source: String,
    modifier: Modifier = Modifier
) {
    val navyBg = Color(0xFF0D1B3E)
    val activeGreen = Color(0xFFA6E22E)
    val inactiveColor = Color.White.copy(alpha = 0.25f)

    var showTermsDialog by remember { mutableStateOf(false) }

    // Left Discount label format
    val leftDiscountVal =
        if (selectedPromotion.discount != 0) selectedPromotion.discount else selectedPromotion.discountMaximum
    val leftDiscountLabel =
        if (selectedPromotion.promoType == 1) "$leftDiscountVal%" else "$leftDiscountVal"

    // Right side target/flag format
    val rightLabel = if (showEndFlag) {
        "🏁"
    } else if (nextPromotion != null) {
        val rightDiscountVal =
            if (nextPromotion.discount != 0) nextPromotion.discount else nextPromotion.discountMaximum
        if (nextPromotion.promoType == 1) "$rightDiscountVal%" else "$rightDiscountVal"
    } else {
        ""
    }

    val toRides = selectedPromotion.toRides
    val fromRides = selectedPromotion.fromRides
    val rideCount = selectedPromotion.rideCount

    val stepCount = maxOf(1, fromRides - toRides + 1)

    val activeSteps = when {
        rideCount < toRides -> 1
        rideCount >= fromRides -> stepCount
        else -> (rideCount - toRides + 2).coerceIn(1, stepCount)
    }

    val maxDisplaySteps = 8
    val displayStepCount = if (stepCount > maxDisplaySteps) maxDisplaySteps else stepCount
    val gap = if (displayStepCount > 6) 4.dp else 6.dp
    val displayActiveSteps = if (stepCount > maxDisplaySteps) {
        ((activeSteps.toFloat() / stepCount.toFloat()) * maxDisplaySteps).toInt()
            .coerceIn(1, maxDisplaySteps)
    } else {
        activeSteps
    }

    // Diagnostics / Progress UI Logging
    LaunchedEffect(selectedPromotion, source) {
        Log.d(
            "CHASING_PROMO_PROGRESS_UI",
            "selected_discount=$leftDiscountLabel\n" +
                    "next_discount=$rightLabel\n" +
                    "to_rides=$toRides\n" +
                    "from_rides=$fromRides\n" +
                    "ride_count=$rideCount\n" +
                    "step_count=$stepCount\n" +
                    "active_steps=$activeSteps\n" +
                    "calculation=RANGE_BASED\n" +
                    "render_style=DOT_SEGMENT_DOT"
        )
        Log.d(
            "CHASING_PROMO_PROGRESS_SPACING",
            "source=$source\n" +
                    "step_count=$stepCount\n" +
                    "active_steps=$activeSteps\n" +
                    "dot_size_dp=6\n" +
                    "segment_height_dp=6\n" +
                    "dot_segment_gap_dp=${if (stepCount > 8) 4 else 6}\n" +
                    "segment_weighted=true\n" +
                    "ios_spacing_matched=true"
        )
    }

//    if (showTermsDialog && selectedPromotion.termsNConds.isNotBlank()) {
//        AlertDialog(
//            onDismissRequest = { showTermsDialog = false },
//            title = {
//                PoppinsText(
//                    text = stringResource(R.string.terms_conditions_new),
//                    fontWeight = FontWeight.Bold,
//                    fontSize = 16.sp,
//                    color = InRideColors.Black
//                )
//            },
//            text = {
//                PoppinsText(
//                    text = selectedPromotion.termsNConds,
//                    fontSize = 14.sp,
//                    color = InRideColors.GreyText
//                )
//            },
//            confirmButton = {
//                TextButton(onClick = { showTermsDialog = false }) {
//                    PoppinsText(
//                        text = stringResource(R.string.ok),
//                        fontWeight = FontWeight.Bold,
//                        color = InRideColors.DarkBlue
//                    )
//                }
//            }
//        )
//    }

    val timerStr by com.inride.client.presentation.home.helper.ChasingPromotionManager.remainingTimeStr.collectAsState()

    // ── Sequenced strip animation ──────────────────────────────────────────────
    // Timeline (all times from app launch):
    //   ~150ms  setupChasingPromoBannerCompose() runs → this composable is created
    //   ~300ms  animateWhereToBottomSheet() fires (deferred) — sheet slides up
    //   ~400ms  sheet movement starts (100ms start delay)
    //   ~750ms  sheet fully settled at peek height
    //   ~666ms  delay(500) fires → stripVisible = true → strip slides in
    // The strip starts animating ~84ms before the sheet finishes settling, giving
    // a natural "sliding up from behind the sheet" layered entrance effect.
    var stripVisible by remember { mutableStateOf(false) }
    LaunchedEffect(timerStr) {
        if (timerStr.isNotEmpty()) {
            delay(500L)
            stripVisible = true
        } else {
            stripVisible = false
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.noRippleClickable() { onClick() } else Modifier)
    ) {
        // ─── Live Timer Display Row — slides in after where-to sheet is settled ───
        AnimatedVisibility(
            visible = stripVisible,
            enter = slideInVertically(
                initialOffsetY = { fullHeight -> fullHeight },
                animationSpec = tween(durationMillis = 400, easing = FastOutSlowInEasing)
            ),
            exit = slideOutVertically(
                targetOffsetY = { fullHeight -> fullHeight },
                animationSpec = tween(durationMillis = 300)
            )
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                        .background(navyBg, CircleShape)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_calendar),
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    PoppinsText(
                        text = stringResource(R.string.expires_in),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White.copy(alpha = 0.9f)
                    )

                    val parts = timerStr.split(" ")
                    if (parts.size >= 10) {
                        @Composable
                        fun TimerBox(value: String, label: String) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(end = 6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .background(
                                            Color.White.copy(alpha = 0.2f),
                                            RoundedCornerShape(100.dp)
                                        )
                                        .padding(horizontal = 4.dp, vertical = 1.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    PoppinsText(
                                        text = value,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                                Spacer(modifier = Modifier.width(3.dp))
                                PoppinsText(
                                    text = label.uppercase(),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.White
                                )
                            }
                        }
                        TimerBox(parts[2], parts[3])
                        TimerBox(parts[4], parts[5])
                        TimerBox(parts[6], parts[7])
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(
                                brush = Brush.linearGradient(
                                    colors = listOf(Color.White.copy(alpha = 0.3f), Color.White)
                                )
                            )
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
            }
        }

        // ─── Main Promo Content Card ───
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(elevation = 4.dp, shape = RoundedCornerShape(12.dp))
                .background(color = navyBg, shape = RoundedCornerShape(12.dp))
                .padding(
                    top = 12.dp,
                    bottom = 28.dp
                ) // Extended bottom padding to cover gaps under sheet corners
        ) {
            // Progress Row: [15%] ●━━●━━●━━● [20%] — labels inline at start/end of progress bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left discount label
                PoppinsText(
                    text = leftDiscountLabel,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = activeGreen
                )

                Spacer(modifier = Modifier.width(8.dp))

                // Progress dots + segments
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(displayStepCount) { index ->
                        val isDotActive = index < displayActiveSteps
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(if (isDotActive) activeGreen else inactiveColor)
                        )
                        if (index < displayStepCount - 1) {
                            val isSegmentActive = index + 1 < displayActiveSteps
                            Spacer(modifier = Modifier.width(gap))
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(if (isSegmentActive) activeGreen else inactiveColor)
                            )
                            Spacer(modifier = Modifier.width(gap))
                        }
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Right label (next tier % or 🏁)
                PoppinsText(
                    text = rightLabel,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White.copy(alpha = 0.6f)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Details Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (selectedPromotion.promoImage.isNotEmpty()) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(selectedPromotion.promoImage)
                            .crossfade(true)
                            .build(),
                        contentDescription = "Promo Image",
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .background(Color.White.copy(alpha = 0.15f), RoundedCornerShape(4.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(R.drawable.discount_new),
                            contentDescription = "Promo Icon",
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    PoppinsText(
                        text = selectedPromotion.title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    PoppinsText(
                        text = selectedPromotion.subDesc,
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.8f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Column(horizontalAlignment = Alignment.End) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable {
                            if (selectedPromotion.termsNConds.isNotBlank()) showTermsDialog = true
                        }
                    ) {
                        val statusText = if (selectedPromotion.cashbackeyList.isNotEmpty()) {
                            selectedPromotion.cashbackeyList[0].values
                                ?: "${selectedPromotion.rideCount}/${selectedPromotion.fromRides}"
                        } else {
                            "${selectedPromotion.rideCount}/${selectedPromotion.fromRides}"
                        }
                        PoppinsText(
                            text = statusText,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .noRippleClickable() {
                                    onClick?.invoke()
                                }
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
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.8f),

                    )
                }
            }
        }
    }
}
