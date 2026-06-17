package com.inride.client.presentation.startbid.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import coil.compose.AsyncImage
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.components.PoppinsButton
import com.inride.client.presentation.theme.PoppinsFamily
import com.inride.client.presentation.components.PoppinsText


data class MoreOffersUiState(
    val title: String = "",
    val description: String = "",
    val getMoreOffersText: String = "",
    val changeFareText: String = "",
    val cancelRequestText: String = "",
    val showChangeFare: Boolean = true,
    val isCancelLoading: Boolean = false
)


data class FareAdjustUiState(
    val currentFare: Double = 0.0,
    val minFare: Double = 0.0,
    val maxFare: Double = 0.0,
    val currency: String = "",
    val fareErrorMessage: String? = null
)


data class MoreOffersCallbacks(
    val onGetMoreOffers: () -> Unit = {},
    val onChangeFare: () -> Unit = {},
    val onCancelRequest: () -> Unit = {}
)


data class FareAdjustCallbacks(
    val onFareChanged: (Double) -> Unit = {},
    val onTryAgain: () -> Unit = {},
    val onCancelRequest: () -> Unit = {}
)

// ═══════════════════════════════════════════════════════════════
// "Looking for drivers" top bar overlay
// ═══════════════════════════════════════════════════════════════

@Composable
fun LookingForDriversTopBar(
    countdownSeconds: Int,
    initialTimer: Int,
    onCancelRequest: () -> Unit,
    showTimer: Boolean = true,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PoppinsText(
            text = stringResource(R.string.looking_for_driver),
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = InRideColors.Black
        )

        if (showTimer) {
            Spacer(modifier = Modifier.width(8.dp))

            // Countdown with determinate circular progress (decreases with timer)
            Box(
                modifier = Modifier.size(32.dp),
                contentAlignment = Alignment.Center
            ) {
                val progress = if (initialTimer > 0) {
                    countdownSeconds.toFloat() / initialTimer.toFloat()
                } else {
                    1f
                }
                CircularProgressIndicator(
                    progress = progress.coerceIn(0f, 1f),
                    modifier = Modifier.size(32.dp),
                    color = InRideColors.BlueLight,
                    strokeWidth = 2.5.dp
                )
                PoppinsText(
                    text = "$countdownSeconds",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = InRideColors.Black
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        PoppinsText(
            text = stringResource(R.string.cancel_request),
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = InRideColors.Red,
            modifier = Modifier.clickable { onCancelRequest() }
        )
    }
}

data class ViewingDriverAvatar(
    val imageUrl: String = "",
    val name: String = "",
    /** Optional local drawable resource. When set, used instead of [imageUrl]. */
    val drawableRes: Int? = null
)

val DUMMY_DRIVER_AVATARS = listOf(
    ViewingDriverAvatar(name = "Driver 1",  drawableRes = R.drawable.driver1),
    ViewingDriverAvatar(name = "Driver 2",  drawableRes = R.drawable.driver2),
    ViewingDriverAvatar(name = "Driver 3",  drawableRes = R.drawable.driver3),
    ViewingDriverAvatar(name = "Driver 4",  drawableRes = R.drawable.driver4),
    ViewingDriverAvatar(name = "Driver 5",  drawableRes = R.drawable.driver5),
    ViewingDriverAvatar(name = "Driver 6",  drawableRes = R.drawable.driver6),
    ViewingDriverAvatar(name = "Driver 7",  drawableRes = R.drawable.driver7),
    ViewingDriverAvatar(name = "Driver 8",  drawableRes = R.drawable.driver8),
    ViewingDriverAvatar(name = "Driver 9",  drawableRes = R.drawable.driver9),
    ViewingDriverAvatar(name = "Driver 10", drawableRes = R.drawable.driver10),
    ViewingDriverAvatar(name = "Driver 11", drawableRes = R.drawable.driver11),
    ViewingDriverAvatar(name = "Driver 12", drawableRes = R.drawable.driver12),
    ViewingDriverAvatar(name = "Driver 13", drawableRes = R.drawable.driver13),
    ViewingDriverAvatar(name = "Driver 14", drawableRes = R.drawable.driver14),
    ViewingDriverAvatar(name = "Driver 15", drawableRes = R.drawable.driver15),
    ViewingDriverAvatar(name = "Driver 16", drawableRes = R.drawable.driver16),
    ViewingDriverAvatar(name = "Driver 17", drawableRes = R.drawable.driver17),
    ViewingDriverAvatar(name = "Driver 18", drawableRes = R.drawable.driver18),
    ViewingDriverAvatar(name = "Driver 19", drawableRes = R.drawable.driver19),
    ViewingDriverAvatar(name = "Driver 20", drawableRes = R.drawable.driver20),
    ViewingDriverAvatar(name = "Driver 21", drawableRes = R.drawable.driver21),
    ViewingDriverAvatar(name = "Driver 22", drawableRes = R.drawable.driver22),
    ViewingDriverAvatar(name = "Driver 23", drawableRes = R.drawable.driver23),
    ViewingDriverAvatar(name = "Driver 24", drawableRes = R.drawable.driver24),
    ViewingDriverAvatar(name = "Driver 25", drawableRes = R.drawable.driver25),
    ViewingDriverAvatar(name = "Driver 26", drawableRes = R.drawable.driver26),
    ViewingDriverAvatar(name = "Driver 27", drawableRes = R.drawable.driver27),
    ViewingDriverAvatar(name = "Driver 28", drawableRes = R.drawable.driver28),
    ViewingDriverAvatar(name = "Driver 29", drawableRes = R.drawable.driver29),
    ViewingDriverAvatar(name = "Driver 30", drawableRes = R.drawable.driver30),
    ViewingDriverAvatar(name = "Driver 31", drawableRes = R.drawable.driver31),
    ViewingDriverAvatar(name = "Driver 32", drawableRes = R.drawable.driver32),
    ViewingDriverAvatar(name = "Driver 33", drawableRes = R.drawable.driver33)
)

@Composable
fun DriverViewingStrip(
    viewingCount: Int,
    avatars: List<ViewingDriverAvatar>,
    isMatchingNearby: Boolean = false,
    modifier: Modifier = Modifier,
    maxVisible: Int = 5
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(
            bottomStart = 16.dp,
            bottomEnd = 16.dp
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Text: "Matching nearby drivers..." or "X drivers viewing your request"

            PoppinsText(
                text = if (isMatchingNearby) {
                    stringResource(R.string.matching_nearby_drivers)
                } else {
//                    stringResource(
//                        R.string.viewing_your_request,
//                        viewingCount,
//                        if (viewingCount == 1) stringResource(R.string.driver) else stringResource(R.string.drivers)
//                    )
                    if (viewingCount == 1)    stringResource(
                        R.string.viewing_your_request_single,
                        viewingCount,
                           //stringResource(R.string.driver
                         //  )
                    )else stringResource(
                            R.string.viewing_your_request,
                    viewingCount,
                    stringResource(R.string.drivers)
                    )
                },
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = InRideColors.DarkBlue,
                maxLines = 1,
                modifier = Modifier.weight(1f)
            )

            // Only show avatars when we have a count
            if (!isMatchingNearby && viewingCount > 0) {
                // Show up to viewingCount avatars (capped at maxVisible), plus "N+" badge
                val showCount = viewingCount.coerceAtMost(maxVisible)
                val visibleAvatars = avatars.take(showCount)
                // Show "7+" badge only when count reaches max (7)
                val showPlusBadge = viewingCount >= 10
                val avatarSize = 32.dp
                val overlapPx = 6.dp

                // Calculate total width for proper overlap layout
                val totalItems = visibleAvatars.size + if (showPlusBadge) 1 else 0
                val totalWidth = avatarSize + (overlapPx * 2) * (totalItems - 1)

                Box(
                    modifier = Modifier
                        .width(totalWidth)
                        .height(avatarSize)
                ) {
                    // Stack: first image at bottom, each next one overlaps on top,
                    // +N badge sits on the very top (highest zIndex)
                    visibleAvatars.forEachIndexed { index, avatar ->
                        val sharedModifier = Modifier
                            .size(avatarSize)
                            .offset(x = overlapPx * 2 * index)
                            .zIndex(index.toFloat())
                            .clip(CircleShape)
                            .border(2.dp, Color.White, CircleShape)

                        if (avatar.drawableRes != null) {
                            // Local drawable — no network call needed
                            Image(
                                painter = painterResource(avatar.drawableRes),
                                contentDescription = avatar.name,
                                contentScale = ContentScale.Crop,
                                modifier = sharedModifier
                            )
                        } else {
                            // Remote URL (real driver profile photo)
                            AsyncImage(
                                model = avatar.imageUrl.ifEmpty { null },
                                contentDescription = avatar.name,
                                placeholder = painterResource(R.drawable.ic_driver),
                                error = painterResource(R.drawable.ic_driver),
                                contentScale = ContentScale.Crop,
                                modifier = sharedModifier
                            )
                        }
                    }

                    // "+N" badge at the end — shows total viewingCount, on top of all avatars
                    if (showPlusBadge) {
                        Box(
                            modifier = Modifier
                                .size(avatarSize)
                                .offset(x = overlapPx * 2 * visibleAvatars.size)
                                .zIndex(totalItems.toFloat())
                                .clip(CircleShape)
                                .background(Color.White)
                                .border(2.dp, InRideColors.BlueLight, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            PoppinsText(
                                text = "${viewingCount}+",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = InRideColors.DarkBlue
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoreOffersBottomSheet(
    state: MoreOffersUiState,
    fareState: FareAdjustUiState,
    callbacks: MoreOffersCallbacks,
    onFareChanged: (Double) -> Unit,
    modifier: Modifier = Modifier
) {
    // Bottom sheet card (no Dialog window - now an overlay within the main window)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .navigationBarsPadding(),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        shadowElevation = 8.dp,
        color = Color.White
    ) {
        var lastClickTime by androidx.compose.runtime.remember { androidx.compose.runtime.mutableLongStateOf(0L) }
        val debounceClick = { action: () -> Unit ->
            val now = System.currentTimeMillis()
            if (now - lastClickTime > 1000L) {
                lastClickTime = now
                action()
            }
        }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .padding(top = 12.dp, bottom = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // ── Drag handle ──
                    Box(
                        modifier = Modifier
                            .width(40.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(Color(0xFFDDDDDD))
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // ── Title ──
                    PoppinsText(
                        text = state.title.ifEmpty { stringResource(R.string.didnt_find) },
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        color = InRideColors.Black,
                        fontSize = 20.sp,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // ── Description ──
                    PoppinsText(
                        text = state.description.ifEmpty {
                            stringResource(R.string.recemmend_try_again)
                        },
                        fontSize = 16.sp,
                        color = InRideColors.BlueLight,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp)
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // ── Fare section (only when change fare is available and range is valid) ──
                    if (state.showChangeFare && fareState.maxFare > fareState.minFare) {
                        // ── Current fare pill ──
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFF0F0F8))
                                .padding(horizontal = 20.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            PoppinsText(
                                text = "${fareState.currency} ${"%.0f".format(fareState.currentFare)}",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = InRideColors.Black
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // ── Min / Max labels ──
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            PoppinsText(
                                text = stringResource(R.string.minimum),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = InRideColors.Black
                            )
                            PoppinsText(
                                text = stringResource(R.string.max),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = InRideColors.Black
                            )
                        }

                        // ── Fare slider ──
                        val range = fareState.minFare.toFloat()..fareState.maxFare.toFloat()
                        val sliderColors = SliderDefaults.colors(
                            activeTrackColor = InRideColors.GreyLight2,
                            inactiveTrackColor = InRideColors.GreyLight2,
                            thumbColor = Color.Transparent
                        )
                        Slider(
                            value = fareState.currentFare.toFloat()
                                .coerceIn(range.start, range.endInclusive),
                            onValueChange = { newValue ->
                                onFareChanged(newValue.toDouble())
                            },
                            valueRange = range,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp),
                            colors = sliderColors,
                            thumb = {
                                Box(
                                    modifier = Modifier
                                        .shadow(elevation = 4.dp, shape = RoundedCornerShape(11.dp))
                                        .size(width = 36.dp, height = 22.dp)
                                        .background(
                                            color = InRideColors.BlueLight,
                                            shape = RoundedCornerShape(11.dp)
                                        )
                                )
                            },
                            track = { sliderState ->
                                SliderDefaults.Track(
                                    sliderState = sliderState,
                                    modifier = Modifier.height(8.dp),
                                    colors = sliderColors,
                                    thumbTrackGapSize = 0.dp
                                )
                            }
                        )

                        if (!fareState.fareErrorMessage.isNullOrEmpty()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            PoppinsText(
                                text = fareState.fareErrorMessage,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = InRideColors.Red,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // ── Side-by-side buttons: Try again | Cancel request ──
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Try again button (dark blue)
                        PoppinsButton(
                            text = state.getMoreOffersText.ifEmpty {
                                stringResource(R.string.try_again)
                            },
                            onClick = { debounceClick(callbacks.onGetMoreOffers) },
                            modifier = Modifier.weight(1f),
                            fontWeight = FontWeight.SemiBold,
                            backgroundColor = InRideColors.DarkBlue,
                            cornerRadius = 28.dp
                        )

                        // Cancel request button (red)
                        PoppinsButton(
                            text = state.cancelRequestText.ifEmpty {
                                stringResource(R.string.cancel_request)
                            },
                            onClick = { debounceClick(callbacks.onCancelRequest) },
                            isLoading = state.isCancelLoading,
                            isEnabled = !state.isCancelLoading,
                            modifier = Modifier.weight(1f),
                            fontWeight = FontWeight.SemiBold,
                            backgroundColor = InRideColors.Red,
                            cornerRadius = 28.dp
                        )
                    }
                }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FareAdjustmentBottomSheet(
    state: FareAdjustUiState,
    isRaiseFareLoading: Boolean,
    isCancelLoading: Boolean,
    callbacks: FareAdjustCallbacks,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .navigationBarsPadding(),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        colors = CardDefaults.cardColors(containerColor = InRideColors.White)
    ) {
        var lastClickTime by androidx.compose.runtime.remember { androidx.compose.runtime.mutableLongStateOf(0L) }
        val debounceClick = { action: () -> Unit ->
            val now = System.currentTimeMillis()
            if (now - lastClickTime > 1000L) {
                lastClickTime = now
                action()
            }
        }
        
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(top = 12.dp, bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // ── Drag handle ──
            Box(
                modifier = Modifier
                    .width(40.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color(0xFFDDDDDD))
            )

            Spacer(modifier = Modifier.height(20.dp))

            // ── Title ──
            PoppinsText(
                text = stringResource(R.string.current_fare),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = InRideColors.Black
            )

            Spacer(modifier = Modifier.height(16.dp))

            // ── Current fare pill ──
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFFF0F0F8))
                    .padding(horizontal = 24.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                PoppinsText(
                    text = "${state.currency} ${"%.0f".format(state.currentFare)}",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = InRideColors.Black
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ── Min / Max labels ──
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                PoppinsText(
                    text = stringResource(R.string.min),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = InRideColors.Black
                )
                PoppinsText(
                    text = stringResource(R.string.max),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = InRideColors.Black
                )
            }

            // ── Fare slider ──
            val range = state.minFare.toFloat()..state.maxFare.toFloat()
            val sliderColors = SliderDefaults.colors(
                activeTrackColor = InRideColors.BlueLight,
                inactiveTrackColor = Color(0xFFE0E0E0),
                thumbColor = Color.Transparent
            )
            Slider(
                value = state.currentFare.toFloat()
                    .coerceIn(range.start, range.endInclusive),
                onValueChange = { newValue ->
                    callbacks.onFareChanged(newValue.toDouble())
                },
                valueRange = range,
                modifier = Modifier.fillMaxWidth(),
                colors = sliderColors,
                thumb = {
                    Box(
                        modifier = Modifier
                            .shadow(elevation = 4.dp, shape = RoundedCornerShape(11.dp))
                            .size(width = 36.dp, height = 22.dp)
                            .background(
                                color = InRideColors.BlueLight,
                                shape = RoundedCornerShape(11.dp)
                            )
                    )
                },
                track = { sliderState ->
                    SliderDefaults.Track(
                        sliderState = sliderState,
                        modifier = Modifier.height(8.dp),
                        colors = sliderColors,
                        thumbTrackGapSize = 0.dp
                    )
                }
            )

            if (!state.fareErrorMessage.isNullOrEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                PoppinsText(
                    text = state.fareErrorMessage,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = InRideColors.Red,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // ── Side-by-side buttons: Raise Fare | Cancel Request ──
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PoppinsButton(
                    text = stringResource(R.string.raise_fare),
                    onClick = { debounceClick(callbacks.onTryAgain) },
                    isLoading = isRaiseFareLoading,
                    isEnabled = !isRaiseFareLoading,
                    modifier = Modifier.weight(1f),
                    backgroundColor = InRideColors.DarkBlue,
                    height = 50.dp,
                    cornerRadius = 28.dp
                )

                PoppinsButton(
                    text = stringResource(R.string.cancel_request),
                    onClick = { debounceClick(callbacks.onCancelRequest) },
                    isLoading = isCancelLoading,
                    isEnabled = !isCancelLoading,
                    modifier = Modifier.weight(1f),
                    backgroundColor = InRideColors.Red,
                    height = 50.dp,
                    cornerRadius = 28.dp
                )
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════
// Accept button with depleting timer animation
// ═══════════════════════════════════════════════════════════════


@Composable
fun AcceptButtonWithTimer(
    text: String,
    fraction: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 44.dp,
    cornerRadius: Dp = 24.dp
) {
    val shape = RoundedCornerShape(cornerRadius)
    val clampedFraction = fraction.coerceIn(0f, 1f)
    val fillColor = InRideColors.DarkBlue
    val trackColor = Color(0xFFB0B8C8) // lighter muted blue-grey for the depleted area

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(shape)
            .background(trackColor)
            .drawBehind {
                // Draw the dark blue fill from the left, shrinking as time runs out
                val fillWidth = size.width * clampedFraction
                drawRect(
                    color = fillColor,
                    size = Size(fillWidth, size.height)
                )
            }
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        androidx.compose.material3.Text(
            text = text,
            fontFamily = PoppinsFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = Color.White,
            textAlign = TextAlign.Center
        )
    }
}
