package com.inride.client.presentation.promotion

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsFamily

/**
 * UI state for the PromotionDetail (Referral Rewards) screen.
 */
data class PromotionDetailUiState(
    val toolbarTitle: String = "",
    val title: String = "",
    val description: String = "",
    val couponCode: String = "",
    val bgImageUrl: String = "",
    val bgColor: Color = Color.White,
    val fontColor: Color = Color(0xFF2F313E),
    val isLoading: Boolean = false,
    val showShimmer: Boolean = true,
    val showCopiedToast: Boolean = false
)

@Composable
fun PromotionDetailScreen(
    uiState: PromotionDetailUiState,
    onBackClick: () -> Unit,
    onCopyCodeClick: () -> Unit,
    onInviteFriendsClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(uiState.bgColor)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // ── Toolbar ──────────────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .background(uiState.bgColor),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clickable { onBackClick() },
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
                    text = uiState.toolbarTitle,
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = InRideColors.Black
                )
            }

            // ── Main content (fills between toolbar and bottom buttons) ──
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Top
            ) {
                Spacer(modifier = Modifier.height(18.dp))

                // Shimmer placeholder / background image
                if (uiState.showShimmer) {
                    Box(
                        modifier = Modifier
                            .size(180.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFE0E0E0))
                    )
                } else if (uiState.bgImageUrl.isNotEmpty()) {
                    AsyncImage(
                        model = uiState.bgImageUrl,
                        contentDescription = "Promo image",
                        modifier = Modifier.size(180.dp),
                        contentScale = ContentScale.Fit
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Title
                if (uiState.title.isNotEmpty()) {
                    Text(
                        text = uiState.title,
                        fontFamily = PoppinsFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = uiState.fontColor,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Description
                if (uiState.description.isNotEmpty()) {
                    Text(
                        text = uiState.description,
                        fontFamily = PoppinsFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 16.sp,
                        color = uiState.fontColor,
                        textAlign = TextAlign.Center,
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // ── "Copied" toast (above copy code box) ────────
            AnimatedVisibility(
                visible = uiState.showCopiedToast,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Box(
                    modifier = Modifier
                        .padding(bottom = 8.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFF2F313E))
                        .padding(horizontal = 15.dp, vertical = 5.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.copied),
                        fontFamily = PoppinsFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 18.sp,
                        color = Color.White,
                        maxLines = 1
                    )
                }
            }

            // ── Copy code box ───────────────────────────────
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .border(1.dp, Color(0xFFE0E0E0), RoundedCornerShape(8.dp))
                    .background(Color(0xFFF5F5F5))
                    .clickable { onCopyCodeClick() }
                    .padding(15.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.tap_to_copy_code),
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 12.sp,
                    color = InRideColors.Black,
                    textAlign = TextAlign.Center
                )
                if (uiState.couponCode.isNotEmpty()) {
                    Text(
                        text = uiState.couponCode,
                        fontFamily = PoppinsFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = InRideColors.Black,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // ── Invite Friends button (capsule) ─────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 20.dp)
                    .height(60.dp)
                    .clip(RoundedCornerShape(30.dp))
                    .background(InRideColors.DarkBlue)
                    .clickable { onInviteFriendsClick() },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.invite_friends),
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color.White
                )
            }
        }

        // ── Loading spinner overlay ─────────────────────────
        if (uiState.isLoading) {
            CircularProgressIndicator(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(40.dp),
                color = InRideColors.DarkBlue
            )
        }
    }
}
