package com.inride.client.presentation.promotion.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.R
import com.inride.client.presentation.components.InRideToolbar
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.components.PoppinsText
import com.inride.client.presentation.theme.noRippleClickable

/**
 * UI state for the Promotion screen.
 */
data class PromotionUiState(
    val promotions: List<PromotionItemUi> = emptyList(),
    val isLoading: Boolean = false,
    val showEmpty: Boolean = false
)

data class PromotionItemUi(
    val title: String = "",
    /** Label for the cashback row, e.g. "Maximum Discount" */
    val maxCashbackLabel: String = "",
    /** Pre-formatted value, e.g. "₹30" from cashbackeyList[0].values */
    val maxCashbackValue: String = "",
    val timeLeftText: String = "",
    /**
     * True when ride_count >= fromRides — the user has already passed this tier.
     * Shows a red "Expired" badge and "→ Next Promotion" in the footer.
     */
    val isExpired: Boolean = false,
    /**
     * True when is_selected == 1 AND NOT expired — the currently active tier.
     * Shows dark navy background and "✓ Applied" in the footer.
     */
    val isApplied: Boolean = false,
    /**
     * True when ride_count < toRides and not applied — the user hasn't reached this tier yet.
     * Shows "→ Next Promotion" in the footer.
     */
    val isNextPromotion: Boolean = false,
    // Extras for detail navigation
    val description: String = "",
    val promoImage: String = "",
    val discountMax: Int = 0,
    val expiryDate: String = "",
    val usedPromo: String = "",
    val perUserLimit: Int = 0,
    val rideArea: String = "",
    val bgColor: String = "",
    val fontColor: String = "#2F313E",
    val termsNConds: String = "",
    val cashBackListJson: String = "",
    val subDesc: String = ""
)

@Composable
fun PromotionScreen(
    uiState: PromotionUiState,
    onBackClick: () -> Unit,
    onReferralRewardsClick: () -> Unit,
    onPromotionClick: (PromotionItemUi) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // ── Toolbar ──────────────────────────────────────────
        InRideToolbar(
            title = stringResource(R.string.promotions),
            onBackClick = onBackClick
        )


        // ── Referral Rewards Row ────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onReferralRewardsClick() }
                .padding(horizontal = 20.dp, vertical = 30.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = R.drawable.reffral),
                contentDescription = "Gift",
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(20.dp))
            PoppinsText(
                text = stringResource(R.string.referral_rewards),
                fontWeight = FontWeight.Medium,
                fontSize = 16.sp,
                color = InRideColors.Black,
                modifier = Modifier.weight(1f)
            )
            Icon(
                painter = painterResource(id = R.drawable.forward_arrow_right_24),
                contentDescription = "Arrow",
                tint = Color.Unspecified,
               // modifier = Modifier.size(11.dp, 15.dp)
            )
        }

        // ── Divider ─────────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .height(1.dp)
                .background(Color(0xFFE0E0E0))
        )

        // ── Grey spacer ─────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .background(Color(0xFFF5F5F5))
        )

        // ── Content ─────────────────────────────────────────
        Box(modifier = Modifier.fillMaxSize()) {
            when {
                uiState.isLoading -> {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .size(50.dp)
                            .align(Alignment.Center),
                        color = InRideColors.DarkBlue
                    )
                }
                uiState.showEmpty -> {
                    // Empty state
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.nav_offer),
                            contentDescription = "No promotions",
                            modifier = Modifier.size(25.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        PoppinsText(
                            text = stringResource(R.string.your_upcoming_promo),
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp,
                            color = InRideColors.Black
                        )
                    }
                }
                else -> {
                    // Promotions list
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 20.dp)
                    ) {
                        Spacer(modifier = Modifier.height(15.dp))
                        PoppinsText(
                            text = stringResource(R.string.your_promotion),
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = InRideColors.Black
                        )
                        Spacer(modifier = Modifier.height(15.dp))

                        LazyColumn(
                            modifier = Modifier.fillMaxSize()
                        ) {
                            itemsIndexed(uiState.promotions) { _, item ->
                                PromotionCard(
                                    item = item,
                                    onClick = { onPromotionClick(item) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PromotionCard(
    item: PromotionItemUi,
    onClick: () -> Unit
) {
    // Applied → dark navy; Expired → light grey
    val bgColor = if (item.isApplied) Color(0xFF1E2046) else Color(0xFFF0F0F0)
    val textColor = if (item.isApplied) Color.White else Color(0xFF595968)
    val dividerColor = if (item.isApplied) Color.White.copy(alpha = 0.3f) else Color(0xFFDDDDDD)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        // ── Title row + Expired badge ──────────────────────────
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                PoppinsText(
                    text = item.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = textColor
                )
                if (item.subDesc.isNotEmpty()) {
                    PoppinsText(
                        text = item.subDesc,
                        fontSize = 11.sp,
                        color = textColor.copy(alpha = 0.8f),
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
            if (item.isExpired) {
                PoppinsText(
                    text = stringResource(R.string.expired),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    color = Color(0xFFE53935)   // Material Red 600
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // ── Cashback row: label on left, value on right ────────
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            PoppinsText(
                text = item.maxCashbackLabel,
                fontSize = 12.sp,
                color = textColor
            )
            PoppinsText(
                text = item.maxCashbackValue,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = textColor
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // ── Divider ────────────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(dividerColor)
        )

        Spacer(modifier = Modifier.height(8.dp))

        // ── Footer row ─────────────────────────────────────────
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            when {
                item.isApplied -> {
                    // ✓ Applied
                    Image(
                        painter = painterResource(id = R.drawable.check_mark),
                        contentDescription = "Applied",
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    PoppinsText(
                        text = stringResource(R.string.applied),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = Color.White
                    )
                }
                item.isNextPromotion -> {
                    // → Next Promotion
                    val context = androidx.compose.ui.platform.LocalContext.current
                    val isArabic = com.inride.client.core.util.LocaleHelper.getLanguage(context) == "ar" || java.util.Locale.getDefault().language == "ar"
                    val nextIcon = if (isArabic) R.drawable.left_arrow else R.drawable.next
                    Image(
                        painter = painterResource(id = nextIcon),
                        contentDescription = "Next",
                        modifier = Modifier.size(20.dp, 14.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    PoppinsText(
                        text = stringResource(R.string.next_promotion),
                        fontSize = 12.sp,
                        color = Color(0xFF595968)
                    )
                }
                else -> { /* pending/other — no left badge */ }
            }

            Spacer(modifier = Modifier.weight(1f))
            PoppinsText(
                text = item.timeLeftText,
                fontSize = 12.sp,
                color = textColor
            )
        }
    }
}
