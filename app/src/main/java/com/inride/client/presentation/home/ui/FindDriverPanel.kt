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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsButton
import com.inride.client.presentation.theme.PoppinsText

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
    val backgroundColorHex: String = ""  // e.g. "#678f0f" from popup_colur_code
)

/**
 * UI state for the cashback banner.
 */
data class CashbackBannerUiState(
    val isVisible: Boolean = false,
    val title: String = "",
    val description: String = "",
    val ridesLeft: String = ""
)

/**
 * UI state for the payment section.
 */
data class PaymentUiState(
    val paymentMode: String = "",
    val paymentIconRes: Int = R.drawable.ic_cash_new,
    val promoCode: String = "",
    val isPromoApplied: Boolean = false
)
data class FindDriverPanelCallbacks(
    val onApplyPromoClick: () -> Unit = {},
    val onHourlyRidesClick: () -> Unit = {},
    val onScheduleClick: () -> Unit = {},
    val onPaymentMethodClick: () -> Unit = {},
    val onDiscountsClick: () -> Unit = {},
    val onConfirmClick: () -> Unit = {},
    val onCashbackSwipe: () -> Unit = {}
)

// ─── Main panel composable ────────────────────────────────────


@Composable
fun FindDriverPanel(
    promoBanner: PromoBannerUiState,
    cashbackBanner: CashbackBannerUiState,
    payment: PaymentUiState,
    selectedVehicleName: String,
    isScheduleOn: Boolean,
    scheduleDateTime: String,
    isConfirmEnabled: Boolean,
    isLoading: Boolean = false,
    callbacks: FindDriverPanelCallbacks,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        // Promo banner
        if (promoBanner.isVisible) {
            PromoBanner(
                state = promoBanner,
                onApplyClick = callbacks.onApplyPromoClick
            )
        }

        // Cashback banner
        if (cashbackBanner.isVisible) {
            CashbackBanner(state = cashbackBanner)
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Action row: Hourly Rides | Schedule
        ActionRow(
            isScheduleOn = isScheduleOn,
            scheduleDateTime = scheduleDateTime,
            onHourlyRidesClick = callbacks.onHourlyRidesClick,
            onScheduleClick = callbacks.onScheduleClick
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Bottom payment bar + confirm button
        BottomPaymentBar(
            payment = payment,
            selectedVehicleName = selectedVehicleName,
            isScheduleOn = isScheduleOn,
            isConfirmEnabled = isConfirmEnabled,
            isLoading = isLoading,
            onPaymentMethodClick = callbacks.onPaymentMethodClick,
            onDiscountsClick = callbacks.onDiscountsClick,
            onConfirmClick = callbacks.onConfirmClick
        )
    }
}

// ─── Promo banner ─────────────────────────────────────────────

@Composable
fun PromoBanner(
    state: PromoBannerUiState,
    onApplyClick: () -> Unit,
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

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
            .background(bgColor)
            .padding(horizontal = 12.dp, vertical = 5.dp)
            .padding(top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Promo image
        AsyncImage(
            model = ImageRequest.Builder(context)
                .data(state.imageUrl.ifEmpty { null })
                .crossfade(true)
                .build(),
            contentDescription = "Promo",
            placeholder = painterResource(R.drawable.discount),
            error = painterResource(R.drawable.discount),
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
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            PoppinsText(
                text = state.description,
                fontSize = 10.sp,
                color = Color.White.copy(alpha = 0.9f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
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

// ─── Cashback banner ──────────────────────────────────────────

@Composable
fun CashbackBanner(
    state: CashbackBannerUiState,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0xFF8B9F1C))
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            PoppinsText(
                text = state.title,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            PoppinsText(
                text = state.description,
                fontSize = 11.sp,
                color = Color.White.copy(alpha = 0.9f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (state.ridesLeft.isNotEmpty()) {
            PoppinsText(
                text = state.ridesLeft,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White
            )
        }
    }
}

// ─── Action row (Hourly Rides / Schedule) ─────────────────────

@Composable
fun ActionRow(
    isScheduleOn: Boolean,
    scheduleDateTime: String,
    onHourlyRidesClick: () -> Unit,
    onScheduleClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Hourly Rides pill
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .border(1.dp, Color(0xFFD0D5DD), RoundedCornerShape(8.dp))
                .clickable { onHourlyRidesClick() }
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            PoppinsText(
                text = stringResource(R.string.hourly_ride),
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = InRideColors.Black
            )
        }

        // Schedule pill
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .border(1.dp, Color(0xFFD0D5DD), RoundedCornerShape(8.dp))
                .clickable { onScheduleClick() }
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(R.drawable.ic_schedule_marker),
                contentDescription = null,
                modifier = Modifier.size(16.dp)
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
                color = InRideColors.Black
            )
            Spacer(modifier = Modifier.width(4.dp))
            Image(
                painter = painterResource(R.drawable.ic_arrow_down),
                contentDescription = null,
                modifier = Modifier.size(12.dp)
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
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Color.White,
                RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
            )
            .padding(horizontal = 16.dp)
            .padding(top = 16.dp, bottom = 12.dp)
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
                    .clickable { onPaymentMethodClick() }
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PoppinsText(
                        text = "Payment Method",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = InRideColors.Black
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Image(
                        painter = painterResource(R.drawable.ic_arrow_up),
                        contentDescription = null,
                        modifier = Modifier.size(12.dp)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(payment.paymentIconRes),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    PoppinsText(
                        text = payment.paymentMode.ifEmpty {
                            stringResource(R.string.cash_payment)
                        },
                        fontSize = 12.sp,
                        color = InRideColors.GreyText
                    )
                }
            }

            // Discounts section
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onDiscountsClick() },
                horizontalAlignment = Alignment.End
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PoppinsText(
                        text = "Discounts",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = InRideColors.Black
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Image(
                        painter = painterResource(R.drawable.ic_arrow_up),
                        contentDescription = null,
                        modifier = Modifier.size(12.dp)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(R.drawable.ic_promo_new),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    PoppinsText(
                        text = if (payment.isPromoApplied && payment.promoCode.isNotEmpty()) {
                            payment.promoCode
                        } else {
                            stringResource(R.string.enter_code)
                        },
                        fontSize = 12.sp,
                        color = InRideColors.GreyText
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Confirm button — text changes based on schedule state
        PoppinsButton(
            text = if (isScheduleOn) {
                "Schedule $selectedVehicleName".trim()
            } else {
                "Select $selectedVehicleName".trim()
            },
            onClick = onConfirmClick,
            isEnabled = isConfirmEnabled,
            isLoading = isLoading,
            backgroundColor = InRideColors.DarkBlue,
            height = 50.dp,
            cornerRadius = 28.dp,
            modifier = Modifier.fillMaxWidth()
        )
    }
}