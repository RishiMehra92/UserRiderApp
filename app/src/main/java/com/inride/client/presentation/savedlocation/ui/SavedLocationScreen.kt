package com.inride.client.presentation.savedlocation.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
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
import com.inride.client.presentation.theme.PoppinsButton
import com.inride.client.presentation.theme.PoppinsText
import com.inride.client.presentation.theme.noRippleClickable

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
                    modifier = Modifier.size(24.dp)
                )
            }
            PoppinsText(
                text = stringResource(R.string.saved_locations),
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = InRideColors.DarkBlue
            )
        }

        // ── Content ──────────────────────────────────────────
        if (uiState.isShimmerLoading) {
            ShimmerPlaceholder()
        } else if (uiState.locations.isEmpty()) {
            // No addresses — show empty state
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                PoppinsText(
                    text = stringResource(R.string.no_location_found),
                    fontSize = 15.sp,
                    color = Color(0xFF999999),
                    textAlign = TextAlign.Center
                )
            }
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
                    PoppinsText(
                        text = location.addressName,
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (location.addressDescription.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(3.dp))
                        PoppinsText(
                            text = location.addressDescription,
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
                    painter = painterResource(id = R.drawable.delet_save_address),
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
        repeat(15) {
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
            PoppinsText(
                text = stringResource(R.string.delete_address),
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(15.dp))

            // Message
            PoppinsText(
                text = stringResource(R.string.address_delete_confirm_message),
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(30.dp))

            // Buttons in a single row
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 5.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // "No" button (grey capsule) — dismiss
                PoppinsButton(
                    text = stringResource(R.string.no),
                    onClick = { onDismiss() },
                    height = 35.dp,
                    fontSize = 14.sp,
                    backgroundColor = Color(0xFFF4F4F6),
                    textColor = InRideColors.Black,
                    cornerRadius = 50.dp,
                    modifier = Modifier.weight(1f)
                )

                // "Yes" button (DarkBlue capsule) — confirm delete
                PoppinsButton(
                    text = stringResource(R.string.yes),
                    onClick = { onConfirm() },
                    height = 35.dp,
                    fontSize = 14.sp,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
