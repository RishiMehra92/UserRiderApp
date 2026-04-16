package com.inride.client.presentation.ticket.ui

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsText
import com.inride.client.presentation.theme.noRippleClickable

// ─────────────────────────────────────────────────────────────
// UI STATE
// ─────────────────────────────────────────────────────────────

data class TicketUiState(
    val newMessageLabel: String = "",
    val showShimmer: Boolean = true,
    val rideGroups: List<RideGroupUi> = emptyList(),
    val showContactUs: Boolean = true,
    val showChatWithUs: Boolean = true,
    val showEmailSupport: Boolean = true,
    val appVersion: String = ""
)

data class RideGroupUi(
    val rides: List<RideItemUi> = emptyList()
)

data class RideItemUi(
    val engagementId: Int = 0,
    val pickupAddress: String = "",
    val dropAddress: String = "",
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

// ─────────────────────────────────────────────────────────────
// SCREEN
// ─────────────────────────────────────────────────────────────

@Composable
fun TicketScreen(
    uiState: TicketUiState,
    onBackClick: () -> Unit,
    onSupportInboxClick: () -> Unit,
    onRideClick: (RideItemUi) -> Unit,
    onBookAgainClick: (RideItemUi) -> Unit,
    onSelectOlderRideClick: () -> Unit,
    onContactUsClick: () -> Unit,
    onChatWithUsClick: () -> Unit,
    onEmailSupportClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // ── Toolbar ──
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .background(Color.White)
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_cross_internal_blue),
                    contentDescription = "Back",
                    tint = Color.Unspecified,
                    modifier = Modifier.size(24.dp)
                )
            }

            PoppinsText(
                text = stringResource(R.string.get_help),
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                modifier = Modifier.padding(start = 4.dp)
            )
        }

        // ── Scrollable content ──
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // ── "How can we help?" ──
            PoppinsText(
                text = stringResource(R.string.how_can_we_help),
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 10.dp)
            )

            // ── Support cases section ──
            PoppinsText(
                text = stringResource(R.string.support_case),
                fontWeight = FontWeight.Bold,
                //fontSize = 16.sp,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
            )

            // Support Inbox row
            SupportInboxRow(
                newMessageLabel = uiState.newMessageLabel,
                onClick = onSupportInboxClick
            )

            // ── Get help with a recent ride ──
            Spacer(modifier = Modifier.height(12.dp))
            PoppinsText(
                text = stringResource(R.string.get_help_with_recent_ride),
                fontWeight = FontWeight.Bold,
               // fontSize = 16.sp,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
            )

            // Ride history: shimmer or list
            if (uiState.showShimmer) {
                ShimmerRideRows()
            } else {
                uiState.rideGroups.forEach { group ->
                    group.rides.forEach { ride ->
                        RideRow(
                            ride = ride,
                            onClick = { onRideClick(ride) },
                            onBookAgain = { onBookAgainClick(ride) }
                        )
                    }
                }
            }

            // "Select an older ride" link
            PoppinsText(
                text = stringResource(R.string.select_an_older_ride),
                fontWeight = FontWeight.SemiBold,
               // fontSize = 16.sp,
                color = InRideColors.DarkBlue,
                modifier = Modifier
                    .clickable { onSelectOlderRideClick() }
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            )

            // ── Grey divider ──
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .background(Color(0xFFF5F5F5))
            )

            Spacer(modifier = Modifier.height(15.dp))

            // ── Contact / Chat / Email rows ──
            HelpRow(
                text = stringResource(R.string.contact_us),
                onClick = onContactUsClick
            )
            RowDivider()

            HelpRow(
                text = stringResource(R.string.chat_with_us_via_whatsapp),
                onClick = onChatWithUsClick
            )
            RowDivider()

            HelpRow(
                text = stringResource(R.string.e_mail_support),
                onClick = onEmailSupportClick
            )

            Spacer(modifier = Modifier.height(32.dp))

            // App Version Section matching design
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 40.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(R.drawable.icon_logo_version),
                    contentDescription = null,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                )

                Spacer(modifier = Modifier.height(14.dp))

                PoppinsText(
                    text = "App Version ${uiState.appVersion}",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = InRideColors.Black,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PoppinsText(
                        text = "InRide ",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = InRideColors.Black,
                        textAlign = TextAlign.Center
                    )

                    Icon(
                        painter = painterResource(R.drawable.new_saved_selected_location),
                        contentDescription = null,
                        tint = Color.Unspecified, // Keeping original color from XML (Blueish)
                        modifier = Modifier.size(18.dp)
                    )

                    PoppinsText(
                        text = " RIYADH",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = InRideColors.Black,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

// ─────────────────────────────────────────────────────────────
// Support Inbox Row
// ─────────────────────────────────────────────────────────────

@Composable
private fun SupportInboxRow(
    newMessageLabel: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Rounded icon container
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(Color(0xFFF0F0F5)),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(R.drawable.inbox),
                contentDescription = "Inbox",
                modifier = Modifier.size(22.dp)
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            PoppinsText(
                text = stringResource(R.string.support_inbox),
                fontWeight = FontWeight.Medium,
                fontSize = 15.sp,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(2.dp))
            PoppinsText(
                text = newMessageLabel.ifEmpty { stringResource(R.string.read_message) },
                fontSize = 13.sp,
                color = Color(0xFF9E9E9E),
                maxLines = 1
            )
        }

        Icon(
            painter = painterResource(R.drawable.baseline_keyboard_arrow_right_24),
            contentDescription = "Arrow",
            tint = Color.Unspecified,
            modifier = Modifier.size(28.dp)
        )
    }
}

// ─────────────────────────────────────────────────────────────
// Ride Row — matches screenshot: icon | date + address + status | amount + Book Again
// ─────────────────────────────────────────────────────────────

@Composable
private fun RideRow(
    ride: RideItemUi,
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
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Vehicle icon
            AsyncImage(
                model = ride.historyIconUrl,
                contentDescription = "Vehicle",
                modifier = Modifier.size(50.dp),
                contentScale = ContentScale.Fit,
                placeholder = painterResource(R.drawable.ic_driver),
                error = painterResource(
                    if (ride.historyIconUrl.isNotEmpty()) R.drawable.ic_driver
                    else R.drawable.ic_car_white
                )
            )

            Spacer(modifier = Modifier.width(12.dp))

            // Middle: date, address, status
            Column(modifier = Modifier.weight(1f)) {
                PoppinsText(
                    text = ride.dateText,
                    fontSize = 12.sp,
                    color = Color(0xFF999999)
                )
                PoppinsText(
                    text = ride.dropAddress,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                PoppinsText(
                    text = ride.statusText,
                    fontSize = 12.sp,
                    color = Color(0xFF999999)
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Right: amount + Book Again
            Column(
                horizontalAlignment = Alignment.End
            ) {
                PoppinsText(
                    text = "${ride.amount} ${ride.currency}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(InRideColors.DarkBlue)
                        .clickable { onBookAgain() }
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    PoppinsText(
                        text = stringResource(R.string.book_again),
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
                .padding(horizontal = 20.dp)
                .height(0.5.dp)
                .background(Color(0xFFE0E0E0))
        )
    }
}

// ─────────────────────────────────────────────────────────────
// Help Row
// ─────────────────────────────────────────────────────────────

@Composable
private fun HelpRow(
    text: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
            .clickable { onClick() }
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PoppinsText(
            text = text,
            fontWeight = FontWeight.Medium,
           // fontSize = 16.sp,
            maxLines = 1,
            modifier = Modifier.weight(1f)
        )
        Icon(
            painter = painterResource(R.drawable.baseline_keyboard_arrow_right_24),
            contentDescription = "Arrow",
            tint = Color.Unspecified,
            modifier = Modifier.size(28.dp)
        )
    }
}

@Composable
private fun RowDivider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .height(0.5.dp)
            .background(Color(0xFFE0E0E0))
    )
}

// ─────────────────────────────────────────────────────────────
// Shimmer
// ─────────────────────────────────────────────────────────────

@Composable
private fun ShimmerRideRows() {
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

    repeat(3) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(shimmerBrush)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.35f)
                            .height(10.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(shimmerBrush)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.7f)
                            .height(14.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(shimmerBrush)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.3f)
                            .height(10.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(shimmerBrush)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column(horizontalAlignment = Alignment.End) {
                    Box(
                        modifier = Modifier
                            .width(50.dp)
                            .height(14.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(shimmerBrush)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .width(75.dp)
                            .height(26.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(shimmerBrush)
                    )
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .height(0.5.dp)
                    .background(Color(0xFFE0E0E0))
            )
        }
    }
}
