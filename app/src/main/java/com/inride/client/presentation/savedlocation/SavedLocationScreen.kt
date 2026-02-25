package com.inride.client.presentation.savedlocation

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Divider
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsFamily

/**
 * UI state for the Saved Location screen.
 */
data class SavedLocationUiState(
    val locations: List<SavedLocationListItem> = emptyList(),
    val isShimmerLoading: Boolean = true,
    val showDeleteDialog: Boolean = false,
    val deleteTargetIndex: Int = -1
)

data class SavedLocationListItem(
    val id: Int = 0,
    val addressName: String = "",
    val addressDescription: String = ""
)

@Composable
fun SavedLocationScreen(
    uiState: SavedLocationUiState,
    onBackClick: () -> Unit,
    onDeleteClick: (Int) -> Unit,
    onDeleteConfirm: () -> Unit,
    onDeleteDismiss: () -> Unit
) {
    // ── Delete Address Dialog ─────────────────────────────────
    if (uiState.showDeleteDialog) {
        DeleteAddressDialog(
            onConfirm = onDeleteConfirm,
            onDismiss = onDeleteDismiss
        )
    }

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
                text = stringResource(R.string.add_location),
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = InRideColors.Black
            )
        }

        // ── Content ──────────────────────────────────────────
        if (uiState.isShimmerLoading) {
            ShimmerPlaceholder()
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 10.dp)
            ) {
                itemsIndexed(uiState.locations) { index, location ->
                    SavedLocationRow(
                        location = location,
                        onDeleteClick = { onDeleteClick(index) }
                    )
                }
            }
        }
    }
}

@Composable
private fun SavedLocationRow(
    location: SavedLocationListItem,
    onDeleteClick: () -> Unit
) {
    val greyView = Color(0xFFE0E0E0)

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Location icon + text
            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 20.dp, end = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_search_place),
                    contentDescription = "Location",
                    tint = Color.Unspecified,
                    modifier = Modifier.size(17.dp, 22.dp)
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = location.addressName,
                        fontFamily = PoppinsFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 14.sp,
                        color = InRideColors.Black,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (location.addressDescription.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = location.addressDescription,
                            fontFamily = PoppinsFamily,
                            fontWeight = FontWeight.Normal,
                            fontSize = 11.sp,
                            color = Color(0xFF6B6B6B),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Delete button area
            Box(
                modifier = Modifier
                    .size(width = 70.dp, height = 40.dp)
                    .padding(end = 8.dp)
                    .clickable { onDeleteClick() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.new_saved_location),
                    contentDescription = "Delete",
                    tint = Color.Unspecified,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        // Bottom divider
        Divider(
            color = greyView,
            thickness = 1.dp,
            modifier = Modifier.padding(horizontal = 25.dp)
        )
    }
}

// ─── Shimmer Loading Placeholder ─────────────────────────────
@Composable
private fun ShimmerPlaceholder() {
    val shimmerColors = listOf(
        Color(0xFFE0E0E0),
        Color(0xFFF5F5F5),
        Color(0xFFE0E0E0)
    )

    val transition = rememberInfiniteTransition(label = "shimmer")
    val translateAnim by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer"
    )

    val brush = Brush.linearGradient(
        colors = shimmerColors,
        start = Offset(translateAnim - 500f, 0f),
        end = Offset(translateAnim, 0f)
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 15.dp)
    ) {
        repeat(8) {
            ShimmerRow(brush)
        }
    }
}

@Composable
private fun ShimmerRow(brush: Brush) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 17.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Circle placeholder
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(brush)
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Box(
                modifier = Modifier
                    .width(100.dp)
                    .height(10.dp)
                    .background(brush)
            )
            Spacer(modifier = Modifier.height(5.dp))
            Box(
                modifier = Modifier
                    .width(150.dp)
                    .height(10.dp)
                    .background(brush)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        // Right circle placeholder
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(brush)
        )
    }
}

// ─── Delete Address Dialog ───────────────────────────────────
@Composable
private fun DeleteAddressDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val capsuleGrey = Color(0xFFF4F4F6)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(Color.White)
                .padding(27.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Title
            Text(
                text = stringResource(R.string.delete_address),
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = InRideColors.Black,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(15.dp))

            // Message
            Text(
                text = stringResource(R.string.address_delete_confirm_message),
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                color = InRideColors.Black,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(30.dp))

            // "No" button (grey capsule) — dismiss
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 15.dp)
                    .height(35.dp)
                    .clip(RoundedCornerShape(50.dp))
                    .background(capsuleGrey)
                    .clickable { onDismiss() },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.no),
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = InRideColors.Black
                )
            }

            Spacer(modifier = Modifier.height(15.dp))

            // "Yes" button (DarkBlue capsule) — confirm delete
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 15.dp)
                    .height(35.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(InRideColors.DarkBlue)
                    .clickable { onConfirm() },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.yes),
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color.White
                )
            }
        }
    }
}
