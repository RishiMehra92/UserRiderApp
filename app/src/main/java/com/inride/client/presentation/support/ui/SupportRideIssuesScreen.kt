package com.inride.client.presentation.support.ui

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.inride.client.R
import com.inride.client.presentation.components.InRideToolbar
import com.inride.client.presentation.components.PoppinsText
import com.inride.client.presentation.theme.noRippleClickable

// ─────────────────────────────────────────────────────────────
// UI State
// ─────────────────────────────────────────────────────────────

data class RideDetailUi(
    val selectedSegment: Int = 0,
    val driverName: String = "",
    val driverCarNumber: String = "",
    val pickupAddress: String = "",
    val dropAddress: String = "",
    val pickupTime: String = "-",
    val dropTime: String = "-",
    val date: String = "",
    val amount: String = "",
    val currency: String = "",
    val driverProfilePic: String = ""
)

data class FaqItemUi(
    val supportId: Int = 0,
    val text: String = "",
    val originalDatum: com.inride.client.data.remote.response.rideissue.Datum? = null
)

data class SupportRideIssuesUiState(
    val title: String = "",
    val isLoading: Boolean = false,
    val rideDetail: RideDetailUi? = null,
    val faqItems: List<FaqItemUi> = emptyList()
)

// ─────────────────────────────────────────────────────────────
// Main Screen
// ─────────────────────────────────────────────────────────────

@Composable
fun SupportRideIssuesScreen(
    uiState: SupportRideIssuesUiState,
    onBackClick: () -> Unit,
    onFaqItemClick: (FaqItemUi) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // ── Toolbar ──
        TopBar(
            title = uiState.title.ifEmpty { stringResource(R.string.support_main_title) },
            onBackClick = onBackClick
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize()
        ) {
            // ── Ride Short Info ──
//            uiState.rideDetail?.let { rideDetail ->
//                item {
//                    RideShortInfo(rideDetail = rideDetail)
//
//                    // Divider below ride info
//                    Box(
//                        modifier = Modifier
//                            .fillMaxWidth()
//                            .height(8.dp)
//                            .background(Color(0xFFF5F5F5))
//                    )
//                }
//            }

            // ── "Ride Issue" heading ──
            item {
                PoppinsText(
                    text = stringResource(R.string.ride_issue),
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = Color.Black,
                    modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 20.dp)
                )
            }

            item {
                PoppinsText(
                    text = stringResource(R.string.issue_info),
                    fontSize = 15.sp,
                    color = Color(0xFF999999),
                    modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 15.dp)
                )
            }

            // ── FAQ list: shimmer or items ──
            if (uiState.isLoading) {
                item {
                    ShimmerFaqRows()
                }
            } else {
                item {
                    Spacer(modifier = Modifier.height(25.dp))
                }
                items(
                    items = uiState.faqItems,
                    key = { it.supportId }
                ) { faqItem ->
                    FaqItemRow(
                        text = faqItem.text,
                        onClick = { onFaqItemClick(faqItem) }
                    )
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// Top Bar
// ─────────────────────────────────────────────────────────────

@Composable
private fun TopBar(
    title: String,
    onBackClick: () -> Unit
) {
    InRideToolbar(
        title=title,
        onBackClick=onBackClick
    )

    // Shadow/Divider
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(Color(0xFFE0E0E0))
    )
}


// ─────────────────────────────────────────────────────────────
// FAQ Item Row
// ─────────────────────────────────────────────────────────────

@Composable
private fun FaqItemRow(
    text: String,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        // Separator
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .height(1.dp)
                .background(Color(0xFFE0E0E0))
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PoppinsText(
                text = text,
                fontSize = 15.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )

            Icon(
                painter = painterResource(R.drawable.forward_arrow_right_24),
                contentDescription = "Arrow",
                tint = Color.Unspecified,
                modifier = Modifier.size(23.dp, 30.dp)
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────
// Shimmer Loading
// ─────────────────────────────────────────────────────────────

@Composable
private fun ShimmerFaqRows() {
    val transition = rememberInfiniteTransition(label = "faqShimmer")
    val translateAnim by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200),
            repeatMode = RepeatMode.Restart
        ),
        label = "faqShimmer"
    )
    val shimmerBrush = Brush.linearGradient(
        colors = listOf(
            Color(0xFFE0E0E0),
            Color(0xFFF5F5F5),
            Color(0xFFE0E0E0)
        ),
        start = Offset(translateAnim - 200f, 0f),
        end = Offset(translateAnim + 200f, 0f)
    )

    Column(modifier = Modifier.padding(top = 25.dp)) {
        repeat(6) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Separator shimmer
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .height(1.dp)
                        .background(Color(0xFFE0E0E0))
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(16.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(shimmerBrush)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Box(
                        modifier = Modifier
                            .size(20.dp, 20.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(shimmerBrush)
                    )
                }
            }
        }
    }
}
