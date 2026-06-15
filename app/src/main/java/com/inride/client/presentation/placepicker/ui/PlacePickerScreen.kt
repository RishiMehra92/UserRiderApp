package com.inride.client.presentation.placepicker.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.components.PoppinsButton
import com.inride.client.presentation.components.PoppinsText
import com.inride.client.presentation.theme.noRippleClickable

// ─── UI State ────────────────────────────────────────────────────
data class PlacePickerUiState(
    val placeName: String = "",
    val placeAddress: String = "",
    val isLoading: Boolean = false,
    val isShimmerLoading: Boolean = true,
    val panelTitle: String = "Confirm Location",
    val buttonText: String = "Save Location",
    val isRegionUnavailable: Boolean = false,
    val regionMessage: String = "",
    val regionSubtext: String = "",
    val regionButtonText: String = "",
    val isOutOfRange: Boolean = false,
    val outOfRangeMessage: String = "Location must be within 120m",
    val isSourceType: Int = 0
)

// ─── Main Overlay ────────────────────────────────────────────────
@Composable
fun PlacePickerOverlayScreen(
    uiState: PlacePickerUiState,
    onBackClick: () -> Unit,
    onMyLocationClick: () -> Unit,
    onConfirmClick: () -> Unit
) {
    val configuration = androidx.compose.ui.platform.LocalConfiguration.current
    val screenHeightDp = configuration.screenHeightDp.dp

    Box(modifier = Modifier.fillMaxSize()) {
        // ── Back Button (top-left) ──────────────────────────
        Box(
            modifier = Modifier
                .padding(start = 10.dp, top = 30.dp)
                .noRippleClickable() { onBackClick() }
                .align(Alignment.TopStart),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_circle_back),
                contentDescription = "Back",

                modifier = Modifier.size(40.dp)

            )
        }

        // ── Center Marker Pin ───────────────────────────────
        // The Box fills the screen minus the 230dp bottom panel, so its center
        // matches the Google Map's camera target exactly.
        // The inner Column is shifted up by 22dp so the pin TIP (bottom of the
        // 55dp image) — not the image center — lands on the camera target.
        // Derivation: Column height = 55 (pin) + 11 (shadow) = 66dp.
        //   Box centers column → pin bottom = map_center + 22dp.
        //   offset(y = -22dp) → pin bottom = map_center ✓
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 230.dp)
                .align(Alignment.Center),
            contentAlignment = Alignment.Center
        ) {
            val isErrorState = uiState.isOutOfRange || uiState.isRegionUnavailable
            val errorIcon = if (uiState.isSourceType == 1) R.drawable.ic_source_no_driver else R.drawable.ic_destination_no_driver

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                // Shift up so pin tip (bottom) aligns with map camera center
                modifier = Modifier.offset(y = (-22).dp)
            ) {
                Image(
                    painter = painterResource(
                        id = if (isErrorState) errorIcon else R.drawable.drop_pick_marker
                    ),
                    contentDescription = "Marker",
                    modifier = Modifier
                        .width(34.dp)
                        .height(55.dp),
                    contentScale = ContentScale.Fit
                )
                // Shadow dot at pin base (ground contact point)
                if (!isErrorState)
                Image(
                    painter = painterResource(id = R.drawable.ic_shadow_dot),
                    contentDescription = null,
                    modifier = Modifier
                        .width(8.dp)
                        .height(11.dp)
                        .offset(y = (-8).dp)
                )
            }
        }
//        Image(
//            painter = painterResource(R.drawable.place_picker_marker),
//            contentDescription = "Marker",
//            modifier = Modifier
//                .size(width = 40.dp, height = 67.dp)
//                .align(Alignment.Center)
//                .offset(y = (-24).dp) // offset up so pin tip hits center
//        )

        // ── My Location Button (above bottom panel) ────────
        Image(
            painter = painterResource(R.drawable.move_current_location),
            contentDescription = "My Location",
            modifier = Modifier
                .padding(end = 18.dp, bottom = 220.dp)
                .size(44.dp)
                .shadow(4.dp, CircleShape)
                .clip(CircleShape)
                .noRippleClickable { onMyLocationClick() }
                .align(Alignment.BottomEnd)
        )

        // ── Bottom Panel ────────────────────────────────────
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                .background(Color.White)
                .padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            if (uiState.isShimmerLoading) {
                BottomPanelShimmer()
            } else if (uiState.isRegionUnavailable) {
                // Region unavailable state
                RegionUnavailableContent(
                    message = uiState.regionMessage,
                    subtext = uiState.regionSubtext,
                    buttonText = uiState.regionButtonText,
                    onConfirmClick = onConfirmClick
                )
            } else {
                // Normal state — show place details + confirm button
                PlaceDetailsContent(
                    panelTitle = uiState.panelTitle,
                    placeName = uiState.placeName,
                    placeAddress = uiState.placeAddress,
                    isLoading = uiState.isLoading || uiState.isShimmerLoading,
                    buttonText = uiState.buttonText,
                    isOutOfRange = uiState.isOutOfRange,
                    outOfRangeMessage = uiState.outOfRangeMessage,
                    onConfirmClick = onConfirmClick
                )
            }
        }
    }
}

// ─── Place Details Content ───────────────────────────────────────
@Composable
private fun PlaceDetailsContent(
    panelTitle: String,
    placeName: String,
    placeAddress: String,
    isLoading: Boolean,
    buttonText: String,
    isOutOfRange: Boolean,
    outOfRangeMessage: String,
    onConfirmClick: () -> Unit
) {
    PoppinsText(
        text = panelTitle,
        fontWeight = FontWeight.Bold,
        fontSize = 17.sp,
        color = InRideColors.Black
    )

    if (isOutOfRange) {
        Spacer(modifier = Modifier.height(8.dp))
        PoppinsText(
            text = outOfRangeMessage,
            fontSize = 13.sp,
            color = Color.Red,
            fontWeight = FontWeight.Medium
        )
    }

    Spacer(modifier = Modifier.height(16.dp))

    if (placeName.isNotEmpty()) {
        PoppinsText(
            text = placeName,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp,
            color = InRideColors.Black,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
    if (placeAddress.isNotEmpty()) {
        Spacer(modifier = Modifier.height(4.dp))
        PoppinsText(
            text = placeAddress,
            fontSize = 13.sp,
            color = Color(0xFF6B6B6B),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }

    Spacer(modifier = Modifier.height(20.dp))

    if (isLoading || isOutOfRange) {
        // Show shimmer instead of disabled button as requested
        ButtonShimmer()
    } else {
        PoppinsButton(
            text = buttonText,
            height = 42.dp,
            onClick = onConfirmClick,
            modifier = Modifier.fillMaxWidth(),
            isEnabled = true
        )
    }
}

@Composable
private fun ButtonShimmer() {
    val shimmerColors = listOf(
        Color(0xFFE0E0E0),
        Color(0xFFF5F5F5),
        Color(0xFFE0E0E0)
    )
    val transition = rememberInfiniteTransition(label = "btnShimmer")
    val translateAnim by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "btnShimmer"
    )
    val brush = Brush.linearGradient(
        colors = shimmerColors,
        start = Offset(translateAnim - 500f, 0f),
        end = Offset(translateAnim, 0f)
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(42.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(brush)
    )
}

// ─── Region Unavailable Content ──────────────────────────────────
@Composable
private fun RegionUnavailableContent(
    message: String,
    subtext: String,
    buttonText: String,
    onConfirmClick: () -> Unit
) {
    PoppinsText(
        text = message,
        fontWeight = FontWeight.Bold,
        fontSize = 17.sp,
        color = InRideColors.Black,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )

    Spacer(modifier = Modifier.height(10.dp))

    PoppinsText(
        text = subtext,
        fontSize = 13.sp,
        color = Color(0xFF6B6B6B)
    )

    Spacer(modifier = Modifier.height(30.dp))

    PoppinsButton(
        text = buttonText,
        onClick = onConfirmClick,
        isEnabled = false,
        modifier = Modifier.fillMaxWidth()
    )
}

// ─── Bottom Panel Shimmer ────────────────────────────────────────
@Composable
private fun BottomPanelShimmer() {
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
            animation = tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer"
    )

    val brush = Brush.linearGradient(
        colors = shimmerColors,
        start = Offset(translateAnim - 500f, 0f),
        end = Offset(translateAnim, 0f)
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        // Title shimmer
        Box(
            modifier = Modifier
                .width(160.dp)
                .height(16.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(brush)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Name shimmer
        Box(
            modifier = Modifier
                .fillMaxWidth(0.6f)
                .height(14.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(brush)
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Address shimmer
        Box(
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .height(12.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(brush)
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Button shimmer
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(25.dp))
                .background(brush)
        )
    }
}
