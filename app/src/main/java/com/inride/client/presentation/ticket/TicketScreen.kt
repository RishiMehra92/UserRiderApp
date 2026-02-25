package com.inride.client.presentation.ticket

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import com.inride.client.presentation.theme.PoppinsFamily

// ─────────────────────────────────────────────────────────────
// UI STATE
// ─────────────────────────────────────────────────────────────

data class TicketUiState(
    val newMessageLabel: String = "",
    val showShimmer: Boolean = true,
    val rideGroups: List<RideGroupUi> = emptyList(),
    val showContactUs: Boolean = true,
    val showChatWithUs: Boolean = true,
    val showEmailSupport: Boolean = true
)

data class RideGroupUi(
    val rides: List<RideItemUi> = emptyList()
)

data class RideItemUi(
    val engagementId: Int = 0,
    val pickupAddress: String = "",
    val dateText: String = "",
    val statusText: String = "",
    val historyIconUrl: String = "",
    val status: Int = 0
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
        // ── Toolbar ──────────────────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .background(Color.White),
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
                text = stringResource(R.string.issue_box),
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = InRideColors.Black
            )
        }

        // ── Scrollable content ───────────────────────────────
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(top = 20.dp)
        ) {
            // ── Section: Support case ────────────────────────
            SectionHeader(text = stringResource(R.string.support_case))

            // Support Inbox row
            SupportInboxRow(
                newMessageLabel = uiState.newMessageLabel,
                onClick = onSupportInboxClick
            )

            // ── Section: Get help with recent ride ───────────
            Spacer(modifier = Modifier.height(20.dp))
            SectionHeader(text = stringResource(R.string.get_help_with_recent_ride))

            // Ride history: shimmer or list
            if (uiState.showShimmer) {
                ShimmerRideRows()
            } else {
                uiState.rideGroups.forEach { group ->
                    group.rides.forEach { ride ->
                        RideRow(
                            ride = ride,
                            onClick = { onRideClick(ride) }
                        )
                    }
                }
            }

            // "Select an older ride" link
            Text(
                text = stringResource(R.string.select_an_older_ride),
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 18.sp,
                color = InRideColors.DarkBlue,
                modifier = Modifier
                    .padding(horizontal = 20.dp, vertical = 10.dp)
                    .clickable { onSelectOlderRideClick() }
                    .padding(5.dp)
            )

            // ── Grey divider ─────────────────────────────────
            Spacer(modifier = Modifier.height(15.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .background(Color(0xFFF5F5F5))
            )
            Spacer(modifier = Modifier.height(15.dp))

            // ── Section: Get Help ────────────────────────────
            Text(
                text = stringResource(R.string.get_help),
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = InRideColors.Black,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 2.dp)
            )

            Spacer(modifier = Modifier.height(15.dp))

            // Contact Us
            HelpRow(
                text = stringResource(R.string.contact_us),
                onClick = onContactUsClick
            )
            RowDivider()

            // Chat with us (via WhatsApp)
            HelpRow(
                text = stringResource(R.string.chat_with_us_via_whatsapp),
                onClick = onChatWithUsClick
            )
            RowDivider()

            // E-mail Support
            HelpRow(
                text = stringResource(R.string.e_mail_support),
                onClick = onEmailSupportClick
            )

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

// ─────────────────────────────────────────────────────────────
// COMPOSABLES
// ─────────────────────────────────────────────────────────────

@Composable
private fun SectionHeader(text: String) {
    Text(
        text = text,
        fontFamily = PoppinsFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        color = Color(0xFF4A4A4A),
        modifier = Modifier.padding(horizontal = 20.dp)
    )
}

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
        Image(
            painter = painterResource(id = R.drawable.inbox_support_icon_ic),
            contentDescription = "Inbox",
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(15.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.support_inbox),
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 15.sp,
                color = InRideColors.Black,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = newMessageLabel.ifEmpty { stringResource(R.string.read_message) },
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 12.sp,
                color = Color(0xFF9E9E9E),
                maxLines = 1
            )
        }
        Icon(
            painter = painterResource(id = R.drawable.baseline_keyboard_arrow_right_24),
            contentDescription = "Arrow",
            tint = Color.Unspecified,
            modifier = Modifier.size(30.dp)
        )
    }
}

@Composable
private fun RideRow(
    ride: RideItemUi,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Ride icon
        if (ride.historyIconUrl.isNotEmpty()) {
            AsyncImage(
                model = ride.historyIconUrl,
                contentDescription = "Ride icon",
                modifier = Modifier.size(35.dp)
            )
        } else {
            Image(
                painter = painterResource(id = R.drawable.ic_white_circle),
                contentDescription = "Ride",
                modifier = Modifier.size(35.dp)
            )
        }

        Spacer(modifier = Modifier.width(15.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = ride.pickupAddress,
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 15.sp,
                color = InRideColors.Black,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = ride.dateText,
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 11.sp,
                color = Color(0xFF9E9E9E),
                maxLines = 1
            )
        }

        Text(
            text = ride.statusText,
            fontFamily = PoppinsFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 12.sp,
            color = Color(0xFF9E9E9E),
            textAlign = TextAlign.End
        )
    }
}

@Composable
private fun HelpRow(
    text: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(65.dp)
            .clickable { onClick() }
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = text,
            fontFamily = PoppinsFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 18.sp,
            color = InRideColors.Black,
            maxLines = 1,
            modifier = Modifier.weight(1f)
        )
        Icon(
            painter = painterResource(id = R.drawable.baseline_keyboard_arrow_right_24),
            contentDescription = "Arrow",
            tint = Color.Unspecified,
            modifier = Modifier.size(30.dp)
        )
    }
}

@Composable
private fun RowDivider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .height(1.dp)
            .background(Color(0xFFE0E0E0))
    )
}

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
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(35.dp)
                    .clip(RoundedCornerShape(17.dp))
                    .background(shimmerBrush)
            )
            Spacer(modifier = Modifier.width(15.dp))
            Column(modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.6f)
                        .height(14.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(shimmerBrush)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.4f)
                        .height(10.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(shimmerBrush)
                )
            }
            Box(
                modifier = Modifier
                    .width(60.dp)
                    .height(12.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(shimmerBrush)
            )
        }
    }
}
