package com.inride.client.presentation.ridehistory

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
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
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.AsyncImage
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsButton
import com.inride.client.presentation.theme.PoppinsFamily
import com.inride.client.presentation.theme.noRippleClickable

// ─────────────────────────────────────────────────────────────
// UI State
// ─────────────────────────────────────────────────────────────

data class RideDetailUiState(
    val isLoading: Boolean = true,
    val title: String = "",          // "You cancelled the ride" or "Ride with DriverName"
    val dateText: String = "",       // "9 Feb 2026, 01:04 PM"
    val driverImage: String = "",
    val pickupAddress: String = "",
    val dropAddress: String = "",
    val pickupTime: String = "",
    val dropTime: String = "",
    val totalAmount: String = "",    // "₹ 0"
    val isCancelled: Boolean = false,
    val needHelpText: String = "",
    val paymentItems: List<PaymentItemUi> = emptyList(),
    val showInvoice: Boolean = false,
    val mapReady: Boolean = false
)

data class PaymentItemUi(
    val label: String = "",
    val amount: String = ""
)


@Composable
fun RideDetailScreen(
    uiState: RideDetailUiState,
    onBackClick: () -> Unit,
    onNeedHelpClick: () -> Unit,
    onBookAgainClick: () -> Unit,
    onInvoiceClick: () -> Unit,
    mapView: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .background(Color.White)
                .noRippleClickable { onBackClick() }
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(40.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_back_black_new),
                    contentDescription = "Back",
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        if (uiState.isLoading) {
            RideDetailShimmer()
        } else {
            // ── Scrollable content ──
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                // ── Title + Date + Driver Image ──
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = uiState.title,
                            fontFamily = PoppinsFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = InRideColors.Black
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = uiState.dateText,
                            fontFamily = PoppinsFamily,
                            fontWeight = FontWeight.Normal,
                            fontSize = 14.sp,
                            color = Color(0xFF999999)
                        )
                    }

                    if (uiState.driverImage.isNotEmpty()) {
                        Spacer(modifier = Modifier.width(12.dp))
                        AsyncImage(
                            model = uiState.driverImage,
                            contentDescription = "Driver",
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop,
                            placeholder = painterResource(R.drawable.ic_driver),
                            error = painterResource(R.drawable.ic_driver)
                        )
                    }
                }

                // ── Google Map ──
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(8.dp))
                ) {
                    mapView()
                }

                Spacer(modifier = Modifier.height(20.dp))

                // ── Pickup Address ──
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    // Source icon + vertical line
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Image(
                            painter = painterResource(R.drawable.cash_selected),
                            contentDescription = "Pickup",
                            modifier = Modifier.size(22.dp)
                        )
                        // Connecting line
                        Box(
                            modifier = Modifier
                                .width(2.dp)
                                .height(40.dp)
                                .background(InRideColors.DarkBlue)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Text(
                        text = uiState.pickupAddress,
                        fontFamily = PoppinsFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 15.sp,
                        color = InRideColors.Black,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 0.dp)
                    )
                }

                // ── Drop Address ──
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Image(
                        painter = painterResource(R.drawable.un_cash_selected),
                        contentDescription = "Drop",
                        modifier = Modifier.size(22.dp)
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Text(
                        text = uiState.dropAddress,
                        fontFamily = PoppinsFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 15.sp,
                        color = InRideColors.Black,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // ── Additional note ──
                Text(
                    text = stringResource(R.string.aditionalnote),
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 13.sp,
                    color = Color(0xFF999999),
                    modifier = Modifier.padding(horizontal = 20.dp)
                )

                Spacer(modifier = Modifier.height(24.dp))

                // ── Need Help Button ──
                PoppinsButton(
                    text = uiState.needHelpText,
                    onClick = onNeedHelpClick,
                    modifier = Modifier.padding(horizontal = 35.dp),
                    backgroundColor = Color(0xFFF2F2F2),
                    textColor = InRideColors.DarkBlue,
                    cornerRadius = 30.dp,
                    height = 48.dp
                )

                Spacer(modifier = Modifier.height(14.dp))

                // ── Book Again Button ──
                PoppinsButton(
                    text = stringResource(R.string.book_again),
                    onClick = onBookAgainClick,
                    modifier = Modifier.padding(horizontal = 35.dp),
                    backgroundColor = Color(0xFFF2F2F2),
                    textColor = InRideColors.DarkBlue,
                    cornerRadius = 30.dp,
                    height = 48.dp
                )

                Spacer(modifier = Modifier.height(20.dp))

                // ── Blue divider ──
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .background(Color(0xFFE8EAF6))
                )

                Spacer(modifier = Modifier.height(16.dp))

                // ── Payment Header ──
                Text(
                    text = stringResource(R.string.Payment),
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = InRideColors.Black,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                // ── Payment divider ──
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .height(0.5.dp)
                        .background(Color(0xFFE0E0E0))
                )

                Spacer(modifier = Modifier.height(8.dp))

                // ── Payment items ──
                uiState.paymentItems.forEach { item ->
                    PaymentRow(label = item.label, amount = item.amount)
                }

                // ── Total row ──
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(R.drawable.icon_cash),
                        contentDescription = "Cash",
                        modifier = Modifier.size(20.dp)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = stringResource(R.string.total),
                        fontFamily = PoppinsFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = InRideColors.Black,
                        modifier = Modifier.weight(1f)
                    )

                    Text(
                        text = uiState.totalAmount,
                        fontFamily = PoppinsFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = InRideColors.Black
                    )
                }

                // ── Invoice Button ──
                if (uiState.showInvoice) {
                    Spacer(modifier = Modifier.height(10.dp))
                    PoppinsButton(
                        text = stringResource(R.string.get_invoice),
                        onClick = onInvoiceClick,
                        modifier = Modifier.padding(horizontal = 40.dp),
                        backgroundColor = InRideColors.DarkBlue,
                        textColor = Color.White,
                        cornerRadius = 30.dp,
                        height = 48.dp
                    )
                }

                Spacer(modifier = Modifier.height(30.dp))
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// Payment Row
// ─────────────────────────────────────────────────────────────

@Composable
private fun PaymentRow(label: String, amount: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontFamily = PoppinsFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 15.sp,
            color = InRideColors.Black,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = amount,
            fontFamily = PoppinsFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 15.sp,
            color = InRideColors.Black
        )
    }
}

// ─────────────────────────────────────────────────────────────
// Shimmer
// ─────────────────────────────────────────────────────────────

@Composable
private fun RideDetailShimmer() {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val translateAnim by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer"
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        // Title shimmer
        Row(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.7f)
                        .height(20.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(shimmerBrush)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.4f)
                        .height(14.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(shimmerBrush)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(shimmerBrush)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Map shimmer
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(shimmerBrush)
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Address shimmer
        repeat(2) {
            Row(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(shimmerBrush)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.8f)
                            .height(14.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(shimmerBrush)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.5f)
                            .height(14.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(shimmerBrush)
                    )
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Buttons shimmer
        repeat(2) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .height(50.dp)
                    .clip(RoundedCornerShape(30.dp))
                    .background(shimmerBrush)
            )
            Spacer(modifier = Modifier.height(14.dp))
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Payment shimmer
        Box(
            modifier = Modifier
                .fillMaxWidth(0.3f)
                .height(20.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(shimmerBrush)
        )
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .width(80.dp)
                    .height(16.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(shimmerBrush)
            )
            Box(
                modifier = Modifier
                    .width(60.dp)
                    .height(16.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(shimmerBrush)
            )
        }
    }
}
