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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsButton
import com.inride.client.presentation.theme.PoppinsFamily

// ─────────────────────────────────────────────────────────────
// UI State models
// ─────────────────────────────────────────────────────────────

data class RideTransactionsUiState(
    val selectedTab: RideTab = RideTab.RECENT,
    // Recent rides
    val recentShowShimmer: Boolean = true,
    val recentIsLoading: Boolean = false,
    val recentRideGroups: List<RecentRideGroupUi> = emptyList(),
    val recentShowEmpty: Boolean = false,
    val recentShowLoadMore: Boolean = false,
    val recentShowBottomProgress: Boolean = false,
    // Schedule rides
    val scheduleShowShimmer: Boolean = true,
    val scheduleIsLoading: Boolean = false,
    val scheduleRides: List<ScheduleRideItemUi> = emptyList(),
    val scheduleShowEmpty: Boolean = false
)

enum class RideTab { RECENT, SCHEDULE }

data class RecentRideGroupUi(
    val monthLabel: String = "",
    val rides: List<RecentRideItemUi> = emptyList()
)

data class RecentRideItemUi(
    val engagementId: Int = 0,
    val dropAddress: String = "",
    val pickupAddress: String = "",
    val dateText: String = "",
    val statusText: String = "",
    val amount: String = "",
    val currency: String = "",
    val historyIconUrl: String = "",
    val status: Int = 0,
    val dropLatitude: Double = 0.0,
    val dropLongitude: Double = 0.0,
    val opDropLatitude: Double = 0.0,
    val opDropLongitude: Double = 0.0
)

data class ScheduleRideItemUi(
    val engagementId: String = "",
    val pickupAddress: String = "",
    val destinationAddress: String = "",
    val vehicleName: String = "",
    val scheduledIconUrl: String = "",
    val pickupTime: String? = null,
    val statusText: String = "",
    val rideStatus: String = "",
    val showDelete: Boolean = false,
    // Navigation extras
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val opDropLatitude: Double = 0.0,
    val opDropLongitude: Double = 0.0,
    val fare: Int = 0,
    val driverName: String = "",
    val vehicleNo: String = "",
    val colorText: String = "",
    val phoneNo: String = "",
    val brandText: String = "",
    val modelText: String = "",
    val driverImage: String = ""
)

// ─────────────────────────────────────────────────────────────
// Main Screen
// ─────────────────────────────────────────────────────────────

@Composable
fun RideTransactionsScreen(
    uiState: RideTransactionsUiState,
    onBackClick: () -> Unit,
    onTabSelected: (RideTab) -> Unit,
    // Recent rides callbacks
    onRecentRideClick: (RecentRideItemUi) -> Unit,
    onBookAgainClick: (RecentRideItemUi) -> Unit,
    onLoadMoreClick: () -> Unit,
    onGetRideClick: () -> Unit,
    onReachEnd: () -> Unit,
    // Schedule rides callbacks
    onScheduleRideClick: (ScheduleRideItemUi) -> Unit,
    onDeleteScheduleClick: (ScheduleRideItemUi) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // ── Toolbar ──────────────────────────────────────────
        ToolbarRow(
            title = stringResource(R.string.ride_history),
            onBackClick = onBackClick
        )

        // ── Tab bar ──────────────────────────────────────────
        TabBar(
            selectedTab = uiState.selectedTab,
            onTabSelected = onTabSelected
        )

        // ── Tab content ──────────────────────────────────────
        when (uiState.selectedTab) {
            RideTab.RECENT -> RecentRidesContent(
                uiState = uiState,
                onRideClick = onRecentRideClick,
                onBookAgainClick = onBookAgainClick,
                onLoadMoreClick = onLoadMoreClick,
                onGetRideClick = onGetRideClick,
                onReachEnd = onReachEnd
            )
            RideTab.SCHEDULE -> ScheduleRidesContent(
                uiState = uiState,
                onRideClick = onScheduleRideClick,
                onDeleteClick = onDeleteScheduleClick
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────
// Toolbar
// ─────────────────────────────────────────────────────────────

@Composable
private fun ToolbarRow(
    title: String,
    onBackClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .background(Color.White)
            .clickable { onBackClick() }
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_back_black_new),
            contentDescription = "Back",
            modifier = Modifier
                .size(24.dp)
        )

        Spacer(modifier = Modifier.width(12.dp))

        Text(
            text = title,
            fontFamily = PoppinsFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            color = InRideColors.Black
        )
    }
}

// ─────────────────────────────────────────────────────────────
// Tab bar — CardView-style two tabs
// ─────────────────────────────────────────────────────────────

@Composable
private fun TabBar(
    selectedTab: RideTab,
    onTabSelected: (RideTab) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 10.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(Color(0xFFF2F2F2)),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        TabItem(
            text = stringResource(R.string.recent_ride),
            isSelected = selectedTab == RideTab.RECENT,
            onClick = { onTabSelected(RideTab.RECENT) },
            modifier = Modifier.weight(1f)
        )
        TabItem(
            text = stringResource(R.string.schedule_rides),
            isSelected = selectedTab == RideTab.SCHEDULE,
            onClick = { onTabSelected(RideTab.SCHEDULE) },
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun TabItem(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = if (isSelected) InRideColors.DarkBlue else Color.Transparent
    val textColor = if (isSelected) Color.White else Color(0xFF595969)

    Box(
        modifier = modifier
            .padding(4.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(bgColor)
            .clickable { onClick() }
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontFamily = PoppinsFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            color = textColor
        )
    }
}

// ─────────────────────────────────────────────────────────────
// Recent Rides Tab Content
// ─────────────────────────────────────────────────────────────

@Composable
private fun RecentRidesContent(
    uiState: RideTransactionsUiState,
    onRideClick: (RecentRideItemUi) -> Unit,
    onBookAgainClick: (RecentRideItemUi) -> Unit,
    onLoadMoreClick: () -> Unit,
    onGetRideClick: () -> Unit,
    onReachEnd: () -> Unit
) {
    when {
        uiState.recentShowShimmer -> {
            ShimmerList(itemCount = 20)
        }
        uiState.recentShowEmpty -> {
            EmptyState(
                message = stringResource(R.string.you_have_no_ride),
                buttonText = stringResource(R.string.get_a_ride),
                onButtonClick = onGetRideClick
            )
        }
        else -> {
            val listState = rememberLazyListState()

            // Detect reaching end for pagination
            val reachedEnd = remember {
                derivedStateOf {
                    val lastVisibleItem = listState.layoutInfo.visibleItemsInfo.lastOrNull()
                    lastVisibleItem != null &&
                            lastVisibleItem.index >= listState.layoutInfo.totalItemsCount - 1
                }
            }

            LaunchedEffect(reachedEnd) {
                snapshotFlow { reachedEnd.value }
                    .collect { isEnd ->
                        if (isEnd && !uiState.recentIsLoading) {
                            onReachEnd()
                        }
                    }
            }

            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize()
            ) {
                uiState.recentRideGroups.forEach { group ->
                    // Month header
                    if (group.monthLabel.isNotEmpty()) {
                        item(key = "header_${group.monthLabel}") {
                            Text(
                                text = group.monthLabel.uppercase(),
                                fontFamily = PoppinsFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = InRideColors.Black,
                                modifier = Modifier.padding(
                                    start = 16.dp,
                                    end = 16.dp,
                                    top = 16.dp,
                                    bottom = 8.dp
                                )
                            )
                        }
                    }

                    // Rides in this group
                    items(
                        items = group.rides,
                        key = { "ride_${it.engagementId}" }
                    ) { ride ->
                        RecentRideRow(
                            ride = ride,
                            onClick = { onRideClick(ride) },
                            onBookAgain = { onBookAgainClick(ride) }
                        )
                    }
                }

                // Show more / bottom loading
                if (uiState.recentShowLoadMore) {
                    item(key = "show_more") {
                        ShowMoreRow(onClick = onLoadMoreClick)
                    }
                }

                if (uiState.recentShowBottomProgress) {
                    item(key = "bottom_progress") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            ShimmerBox(
                                modifier = Modifier
                                    .fillMaxWidth(0.6f)
                                    .height(12.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// Recent Ride Row
// ─────────────────────────────────────────────────────────────

@Composable
private fun RecentRideRow(
    ride: RecentRideItemUi,
    onClick: () -> Unit,
    onBookAgain: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Vehicle icon — larger to match screenshot
            AsyncImage(
                model = ride.historyIconUrl,
                contentDescription = "Vehicle",
                modifier = Modifier.size(50.dp),
                contentScale = ContentScale.Fit,
                placeholder = painterResource(id = R.drawable.ic_driver),
                error = painterResource(
                    id = if (ride.historyIconUrl.isNotEmpty()) R.drawable.ic_driver
                    else R.drawable.ic_car_white
                )
            )

            Spacer(modifier = Modifier.width(12.dp))

            // Middle: date, address, status
            Column(modifier = Modifier.weight(1f)) {
                // Date
                Text(
                    text = ride.dateText,
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 12.sp,
                    color = Color(0xFF999999)
                )

                // Drop address
                Text(
                    text = ride.dropAddress,
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = InRideColors.Black,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                // Status
                Text(
                    text = ride.statusText,
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 12.sp,
                    color = Color(0xFF999999)
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Right: amount + Book Again
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.Center
            ) {
                // Amount
                Text(
                    text = "${ride.amount} ${ride.currency}",
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = InRideColors.Black
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Book Again button
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(InRideColors.DarkBlue)
                        .clickable { onBookAgain() }
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.book_again),
                        fontFamily = PoppinsFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp,
                        color = Color.White
                    )
                }
            }
        }

        // Divider
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .height(0.5.dp)
                .background(Color(0xFFE0E0E0))
        )
    }
}

// ─────────────────────────────────────────────────────────────
// Schedule Rides Tab Content
// ─────────────────────────────────────────────────────────────

@Composable
private fun ScheduleRidesContent(
    uiState: RideTransactionsUiState,
    onRideClick: (ScheduleRideItemUi) -> Unit,
    onDeleteClick: (ScheduleRideItemUi) -> Unit
) {
    when {
        uiState.scheduleShowShimmer -> {
            ShimmerList(itemCount = 20)
        }
        uiState.scheduleShowEmpty -> {
            EmptyState(
                message = stringResource(R.string.no_data_available),
                buttonText = null,
                onButtonClick = {}
            )
        }
        else -> {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(
                    items = uiState.scheduleRides,
                    key = { "schedule_${it.engagementId}" }
                ) { ride ->
                    ScheduleRideRow(
                        ride = ride,
                        onClick = { onRideClick(ride) },
                        onDelete = { onDeleteClick(ride) }
                    )
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// Schedule Ride Row
// ─────────────────────────────────────────────────────────────

@Composable
private fun ScheduleRideRow(
    ride: ScheduleRideItemUi,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Vehicle icon
            AsyncImage(
                model = ride.scheduledIconUrl,
                contentDescription = "Vehicle",
                modifier = Modifier.size(30.dp),
                contentScale = ContentScale.Fit,
                placeholder = painterResource(id = R.drawable.ic_driver),
                error = painterResource(
                    id = if (ride.scheduledIconUrl.isNotEmpty()) R.drawable.ic_driver
                    else R.drawable.ic_car_white
                )
            )

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                // Date/time
                ride.pickupTime?.let { time ->
                    Text(
                        text = time,
                        fontFamily = PoppinsFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 11.sp,
                        color = Color(0xFF999999)
                    )
                }

                // Pickup address
                Text(
                    text = ride.pickupAddress,
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    color = InRideColors.Black,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                // Status
                Text(
                    text = ride.statusText,
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 11.sp,
                    color = Color(0xFF999999)
                )
            }

            // Delete icon (only for "Ride Scheduled")
            if (ride.showDelete) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clickable { onDelete() },
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_delete_feed),
                        contentDescription = "Delete",
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Divider
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(0.5.dp)
                .background(Color(0xFFE0E0E0))
        )
    }
}

// ─────────────────────────────────────────────────────────────
// Show More Row
// ─────────────────────────────────────────────────────────────

@Composable
private fun ShowMoreRow(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = stringResource(R.string.show_more),
            fontFamily = PoppinsFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            color = InRideColors.DarkBlue
        )
    }
}

// ─────────────────────────────────────────────────────────────
// Empty State
// ─────────────────────────────────────────────────────────────

@Composable
private fun EmptyState(
    message: String,
    buttonText: String?,
    onButtonClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = message,
            fontFamily = PoppinsFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 16.sp,
            color = Color(0xFF999999),
            textAlign = TextAlign.Center
        )

        if (buttonText != null) {
            Spacer(modifier = Modifier.height(20.dp))

            PoppinsButton(
                text = buttonText,
                onClick = { onButtonClick() },
                fontSize = 14.sp,
                modifier = Modifier.padding(horizontal = 32.dp, vertical = 12.dp)
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────
// Shimmer helpers
// ─────────────────────────────────────────────────────────────

@Composable
private fun ShimmerList(itemCount: Int) {
    LazyColumn(
        modifier = Modifier.fillMaxSize()
    ) {
        items(itemCount) {
            ShimmerRow()
        }
    }
}

@Composable
private fun ShimmerRow() {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Vehicle icon placeholder
            ShimmerBox(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(8.dp))
            )

            Spacer(modifier = Modifier.width(12.dp))

            // Middle: date, address, status placeholders
            Column(modifier = Modifier.weight(1f)) {
                ShimmerBox(
                    modifier = Modifier
                        .fillMaxWidth(0.35f)
                        .height(10.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                ShimmerBox(
                    modifier = Modifier
                        .fillMaxWidth(0.85f)
                        .height(14.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                ShimmerBox(
                    modifier = Modifier
                        .fillMaxWidth(0.4f)
                        .height(10.dp)
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Right: amount + button placeholders
            Column(horizontalAlignment = Alignment.End) {
                ShimmerBox(
                    modifier = Modifier
                        .width(60.dp)
                        .height(14.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                ShimmerBox(
                    modifier = Modifier
                        .width(80.dp)
                        .height(28.dp)
                        .clip(RoundedCornerShape(20.dp))
                )
            }
        }

        // Divider placeholder
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .height(0.5.dp)
                .background(Color(0xFFE0E0E0))
        )
    }
}

@Composable
private fun ShimmerBox(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val translateAnim = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_translate"
    )

    val shimmerBrush = Brush.linearGradient(
        colors = listOf(
            Color(0xFFE0E0E0),
            Color(0xFFF5F5F5),
            Color(0xFFE0E0E0)
        ),
        start = Offset(translateAnim.value - 200f, 0f),
        end = Offset(translateAnim.value, 0f)
    )

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(shimmerBrush)
    )
}
