package com.inride.client.presentation.home.ui

import androidx.compose.animation.core.LinearEasing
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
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

// ─── State ─────────────────────────────────────────────────────


class PlacePickerState {
    var isVisible by mutableStateOf(false)
    var isSource by mutableStateOf(true)
    var placeName by mutableStateOf("")
    var placeAddress by mutableStateOf("")
    var buttonText by mutableStateOf("")
    var isNoRegion by mutableStateOf(false)
    var noRegionTitle by mutableStateOf("")
    var noRegionSubTitle by mutableStateOf("")
    var isLoading by mutableStateOf(true)
    var isProgressVisible by mutableStateOf(false)
    var isShadowVisible by mutableStateOf(true)
    /** Controls confirm button enabled state. Set to false when marker is outside geofence. */
    var isConfirmEnabled by mutableStateOf(true)

    var skipInitialShimmer = false
}

// ─── Main Overlay ──────────────────────────────────────────────

@Composable
    fun PlacePickerOverlay(
    state: PlacePickerState,
    onBackClick: () -> Unit,
    onMyLocationClick: () -> Unit,
    onConfirmClick: () -> Unit,
    onNoRegionConfirmClick: () -> Unit
) {
    if (!state.isVisible) return

    Box(modifier = Modifier.fillMaxSize()) {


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

        // ── Center marker image ──
        // Box fills the screen minus the 230dp bottom panel, so its centre
        // matches the Google Map's camera target (which has 230dp bottom padding).
        // The inner Column is shifted up 22dp so the pin TIP (bottom of the
        // 55dp image) — not the image centre — lands exactly on that point.
        // Math: column = 55dp (pin) + 11dp (shadow) = 66dp; centred → tip at
        //       centre + 22dp; offset(y = -22dp) → tip = centre ✓
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 230.dp)
                .align(Alignment.Center),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.offset(y = (-22).dp)
            ) {
                Image(
                    painter = painterResource(
                        id = if (!state.isConfirmEnabled) {
                            R.drawable.ic_source_no_driver
                        } else if (state.isSource) {
                            R.drawable.place_picker_marker
                        } else {
                            R.drawable.drop_pick_marker
                        }
                    ),
                    contentDescription = "Marker",
                    modifier = Modifier.height(55.dp),
                    contentScale = ContentScale.Fit
                )
                // Shadow dot at pin base (ground contact point)
                if (state.isConfirmEnabled) {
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
        }

        // ── Bottom section: google logo + my location + info panel ──
        Column(
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            // Row with Google logo and My Location button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Google logo
                Image(
                    painter = painterResource(id = R.drawable.map_logo_ic),
                    contentDescription = "Google",
                    modifier = Modifier
                        .width(80.dp)
                        .height(30.dp),
                    contentScale = ContentScale.Inside
                )

                // My Location button (white circle + current location icon)
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .shadow(2.dp, CircleShape)
                        .clip(CircleShape)
                        .background(Color.White)
                        .clickable { onMyLocationClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_current_location_black),
                        contentDescription = "My Location",
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            // ── Info Panel (bottom card) ──
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .background(
                        Color.White,
                        RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
                    )
            ) {
                if (state.isLoading && state.placeName.isEmpty() && state.placeAddress.isEmpty()) {
                    // Shimmer loading state (initial load only)
                    PlacePickerShimmer()
                } else if (state.isNoRegion) {
                    // No region found state
                    PlacePickerNoRegion(
                        title = state.noRegionTitle,
                        subtitle = state.noRegionSubTitle,
                        buttonText = state.buttonText,
                        onConfirmClick = onNoRegionConfirmClick
                    )
                } else {
                    // Data found state
                    PlacePickerDataFound(
                        placeName = state.placeName,
                        placeAddress = state.placeAddress,
                        buttonText = state.buttonText,
                        isLoading = state.isLoading,
                        isProgressVisible = state.isProgressVisible,
                        isConfirmEnabled = state.isConfirmEnabled,
                        onConfirmClick = onConfirmClick
                    )
                }
            }
        }
    }
}

// ─── Data Found Panel ──────────────────────────────────────────

@Composable
private fun PlacePickerDataFound(
    placeName: String,
    placeAddress: String,
    buttonText: String,
    isLoading: Boolean,
    isProgressVisible: Boolean,
    isConfirmEnabled: Boolean = true,
    onConfirmClick: () -> Unit
) {
    val showShimmer = isLoading || isProgressVisible

    // Shimmer brush for overlay
    val transition = rememberInfiniteTransition(label = "dataFoundShimmer")
    val shimmerX by transition.animateFloat(
        initialValue = -300f,
        targetValue = 900f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerX"
    )
    val shimmerBrush = Brush.linearGradient(
        colors = listOf(Color(0xFFE0E0E0), Color(0xFFF5F5F5), Color(0xFFE0E0E0)),
        start = Offset(shimmerX, 0f),
        end = Offset(shimmerX + 300f, 0f)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column (modifier = Modifier.padding(top = 16.dp)){
            // Place name (title) — always visible
            if (placeName.isNotEmpty()) {
                PoppinsText(
                    text = placeName,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF595968),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Place address (subtitle) — always visible
            if (placeAddress.isNotEmpty()) {
                PoppinsText(
                    text = placeAddress,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF2F313E),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 5.dp)
                )
            }
        }

        // Confirm button — shimmer placeholder when loading, real button otherwise
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            if (showShimmer) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(42.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .background(shimmerBrush)
                )
            } else {
                PoppinsButton(
                    text = buttonText,
                    onClick = onConfirmClick,
                    modifier = Modifier.fillMaxWidth(),
                    isEnabled = isConfirmEnabled,
                    isLoading = false
                )
            }
        }
    }
}

// ─── No Region Panel ───────────────────────────────────────────

@Composable
private fun PlacePickerNoRegion(
    title: String,
    subtitle: String,
    buttonText: String,
    onConfirmClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 15.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.padding(top = 16.dp)) {
            PoppinsText(
                text = title,
                fontSize = 22.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF2F313E),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            if (subtitle.isNotEmpty()) {
                PoppinsText(
                    text = subtitle,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Normal,
                    color = InRideColors.Black,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 10.dp)
                )
            }
        }

        PoppinsButton(
            text = buttonText,
            onClick = onConfirmClick,
            modifier = Modifier.fillMaxWidth(),
            backgroundColor = Color(0xFF9E9E9E) // button_capsule_gray equivalent
        )
    }
}

// ─── Shimmer Loading ───────────────────────────────────────────

@Composable
private fun PlacePickerShimmer() {
    val transition = rememberInfiniteTransition(label = "placePickerShimmer")
    val shimmerX by transition.animateFloat(
        initialValue = -300f,
        targetValue = 900f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerX"
    )
    val shimmerBrush = Brush.linearGradient(
        colors = listOf(Color(0xFFE0E0E0), Color(0xFFF5F5F5), Color(0xFFE0E0E0)),
        start = Offset(shimmerX, 0f),
        end = Offset(shimmerX + 300f, 0f)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top shimmer row (circle + text line)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(shimmerBrush)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Box(
                modifier = Modifier
                    .width(80.dp)
                    .height(10.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(shimmerBrush)
            )
        }

        // Bottom shimmer button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(42.dp)
                .padding(horizontal = 20.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(shimmerBrush)
        )
    }
}
