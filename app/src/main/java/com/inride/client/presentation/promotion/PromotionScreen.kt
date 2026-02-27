package com.inride.client.presentation.promotion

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
import androidx.compose.material3.Text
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
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsFamily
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
    val maxCashbackLabel: String = "",
    val timeLeftText: String = "",
    val isApplied: Boolean = false,
    val isFirst: Boolean = false,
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
    val cashBackListJson: String = ""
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
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .background(Color.White)
                .noRippleClickable { onBackClick() }
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_back_black_new),
                    contentDescription = "Back",
                    tint = InRideColors.Black,
                    modifier = Modifier.size(22.dp)
                )
            }
            Text(
                text = stringResource(R.string.promotions),
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = InRideColors.Black
            )
        }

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
            Text(
                text = stringResource(R.string.referral_rewards),
                fontFamily = PoppinsFamily,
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
                        Text(
                            text = stringResource(R.string.your_upcoming_promo),
                            fontFamily = PoppinsFamily,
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
                        Text(
                            text = stringResource(R.string.your_promotion),
                            fontFamily = PoppinsFamily,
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
    val bgColor = if (item.isFirst) Color(0xFF1E2046) else Color(0xFFF0F0F0)
    val textColor = if (item.isFirst) Color.White else Color(0xFF595968)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .clickable { onClick() }
            .padding(8.dp)
    ) {
        // Title
        Text(
            text = item.title,
            fontFamily = PoppinsFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            color = textColor
        )

        Spacer(modifier = Modifier.height(5.dp))

        // Max cashback
        Text(
            text = item.maxCashbackLabel,
            fontFamily = PoppinsFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 12.sp,
            color = textColor
        )

        Spacer(modifier = Modifier.height(5.dp))

        // White divider
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(Color.White)
        )

        Spacer(modifier = Modifier.height(5.dp))

        // Bottom row: Next promotion / Applied badge / Time left
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            // Next promotion (only for non-first items)
            if (!item.isFirst) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.next),
                        contentDescription = "Next",
                        modifier = Modifier.size(20.dp, 14.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = stringResource(R.string.next_promotion),
                        fontFamily = PoppinsFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 12.sp,
                        color = Color(0xFF595968)
                    )
                }
            }

            // Applied badge
            if (item.isApplied) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.check_mark),
                        contentDescription = "Applied",
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = stringResource(R.string.applied),
                        fontFamily = PoppinsFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = if (item.isFirst) Color.White else Color(0xFF595968)
                    )
                }
            }

            // Time left (aligned to end)
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = item.timeLeftText,
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 12.sp,
                color = textColor
            )
        }
    }
}
