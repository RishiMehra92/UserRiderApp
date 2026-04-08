package com.inride.client.presentation.auth.login.ui

import android.graphics.Bitmap
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import com.inride.client.core.util.singleClick
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Divider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.compose.SubcomposeAsyncImage
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsText
import kotlinx.coroutines.delay

// ─── Banner State ───────────────────────────────────────────────
sealed class BannerState {
    object Loading : BannerState()
    data class Banners(val urls: List<String>) : BannerState()
    object Fallback : BannerState()
}

// ─── Country State ──────────────────────────────────────────────
data class CountryState(
    val flagBitmap: Bitmap? = null,
    val flagResId: Int = 0,
    val dialCode: String = "+966"
)

@Composable
    fun ChooseLoginScreen(
    operatorLabel: String,
    operatorComment: String,
    bannerState: BannerState,
    countryState: CountryState,
    onPhoneClick: () -> Unit,
    onGoogleSignIn: () -> Unit,
    onTermsClick: () -> Unit,
    onPolicyClick: () -> Unit
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(InRideColors.White)
            .verticalScroll(scrollState)
            .padding(bottom = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // ── Operator Label (fixed min-height to prevent layout shift) ──
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 36.dp)
                .padding(top = 20.dp, start = 16.dp, end = 16.dp, bottom = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            if (operatorLabel.isNotEmpty()) {
                PoppinsText(
                    text = operatorLabel,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = InRideColors.DarkBlue,
                    textAlign = TextAlign.Center
                )
            }
        }

        // ── Banner / Image Area ─────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 15.dp)
                .aspectRatio(5f / 3f)
                .clip(RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            when (bannerState) {
                is BannerState.Loading -> {
                    ShimmerBox()
                }

                is BannerState.Banners -> {
                    AutoScrollBanner(urls = bannerState.urls)
                }

                is BannerState.Fallback -> {
                    // cursor_black.xml is a <shape> drawable — not supported by painterResource().
                    // Use a Box with the same solid color (#1E2046 dark_blue) instead.
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFF1E2046))
                    )
                }
            }
        }

        // ── Operator Comment ────────────────────────────────────
        if (operatorComment.isNotEmpty()) {
            // Break into two lines: keep short phrases together, wrap before longer trailing phrase
            val lastCommaIndex = operatorComment.lastIndexOf(", ")
            val formattedComment = if (lastCommaIndex > 0) {
                operatorComment.substring(0, lastCommaIndex + 1) + "\n" +
                        operatorComment.substring(lastCommaIndex + 2)
            } else {
                operatorComment
            }
            PoppinsText(
                text = formattedComment,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp,
                color = InRideColors.DarkBlue,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 25.dp, start = 25.dp, end = 25.dp)
            )
        }

        // ── Continue with Phone ─────────────────────────────────
        PoppinsText(
            text = stringResource(R.string.continue_with_phone_number),
            fontWeight = FontWeight.Bold,
            color = InRideColors.DarkBlue,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 30.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        // ── Phone Row ───────────────────────────────────────────
        PhoneRow(
            countryState = countryState,
            onClick = onPhoneClick
        )

        // ── OR Divider ──────────────────────────────────────────
        OrDivider(modifier = Modifier.padding(top = 20.dp))

        Spacer(modifier = Modifier.height(20.dp))

        // ── Google Sign-In Button ───────────────────────────────
        GoogleSignInButton(onClick = onGoogleSignIn)

        Spacer(modifier = Modifier.height(16.dp))

        // ── Terms & Privacy ─────────────────────────────────────
//        TermsText(
//            onTermsClick = onTermsClick,
//            onPolicyClick = onPolicyClick
//        )
    }
}

// ─── Shimmer Placeholder ────────────────────────────────────────
@Composable
private fun ShimmerBox() {
    val transition = rememberInfiniteTransition(label = "banner_shimmer")
    val translateAnim by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200),
            repeatMode = RepeatMode.Restart
        ),
        label = "banner_shimmer_translate"
    )
    val shimmerBrush = Brush.linearGradient(
        colors = listOf(
            Color(0xFFE0E0E0),
            Color(0xFFF5F5F5),
            Color(0xFFE0E0E0)
        ),
        start = Offset(translateAnim - 300f, 0f),
        end = Offset(translateAnim, 0f)
    )
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(12.dp))
            .background(shimmerBrush)
    )
}

// ─── Auto-Scroll Banner ────────────────────────────────────────
@Composable
private fun AutoScrollBanner(urls: List<String>) {
    var currentIndex by remember { mutableStateOf(0) }

    if (urls.size > 1) {
        LaunchedEffect(currentIndex) {
            delay(3000)
            currentIndex = (currentIndex + 1) % urls.size
        }
    }

    Crossfade(
        targetState = currentIndex,
        animationSpec = tween(durationMillis = 600),
        label = "banner_crossfade"
    ) { index ->
        SubcomposeAsyncImage(
            model = urls[index],
            contentDescription = stringResource(R.string.banner),
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize(),
            loading = { ShimmerBox() },
            error = {
                 Box(
                     modifier = Modifier
                         .fillMaxSize()
                         .background(InRideColors.GreyLight)
                 )
            }
        )
    }
}

// ─── Phone Input Row ────────────────────────────────────────────
@Composable
private fun PhoneRow(
    countryState: CountryState,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .height(48.dp)
            .border(1.5.dp, Color(0xFFE0E0E0), RoundedCornerShape(8.dp))
            .clip(RoundedCornerShape(8.dp))
            .singleClick { onClick() }
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Flag
        if (countryState.flagBitmap != null) {
            Image(
                bitmap = countryState.flagBitmap.asImageBitmap(),
                contentDescription = stringResource(R.string.flag),
                modifier = Modifier.size(26.dp, 24.dp),
                contentScale = ContentScale.FillBounds
            )
        } else if (countryState.flagResId != 0) {
            Image(
                painter = painterResource(countryState.flagResId),
                contentDescription = stringResource(R.string.flag),
                modifier = Modifier.size(26.dp, 24.dp),
                contentScale = ContentScale.FillBounds
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        // Country code
        PoppinsText(
            text = countryState.dialCode,
            color = InRideColors.Black
        )

        Spacer(modifier = Modifier.width(16.dp))

        // Placeholder
        PoppinsText(
            text =stringResource( R.string.phone_num),
            color = Color(0xFF595968)
        )
    }
}

// ─── OR Divider ─────────────────────────────────────────────────
@Composable
private fun OrDivider(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 25.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Divider(
            modifier = Modifier.weight(1f),
            color = Color(0xFF595968).copy(alpha = 0.3f),
            thickness = 1.dp
        )
        PoppinsText(
            text = stringResource(R.string.or_caps),
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
            color = Color(0xFF595968),
            modifier = Modifier.padding(horizontal = 10.dp)
        )
        Divider(
            modifier = Modifier.weight(1f),
            color = Color(0xFF595968).copy(alpha = 0.3f),
            thickness = 1.dp
        )
    }
}

// ─── Google Sign-In Button ──────────────────────────────────────
@Composable
private fun GoogleSignInButton(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp)
            .height(48.dp)
            .border(1.5.dp, InRideColors.DarkBlue, RoundedCornerShape(8.dp))
            .clip(RoundedCornerShape(8.dp))
            .singleClick { onClick() }
    ) {
        // Google icon pinned to the start
        Image(
            painter = painterResource(R.drawable.google_login),
            contentDescription = stringResource(R.string.google),
            modifier = Modifier
                .padding(start = 16.dp)
                .size(20.dp)
                .align(Alignment.CenterStart)
        )

        // Text centered across the full button width
        PoppinsText(
            text = stringResource(R.string.continue_with_google),
            fontWeight = FontWeight.Medium,
            color = InRideColors.DarkBlue,
            modifier = Modifier.align(Alignment.Center)
        )
    }
}

// ─── Terms Text ─────────────────────────────────────────────────
@Composable
private fun TermsText(
    onTermsClick: () -> Unit,
    onPolicyClick: () -> Unit
) {
    Row(
        modifier = Modifier.padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.Center
    ) {
        PoppinsText(
            text = stringResource(R.string.accept_terms_prefix),
            fontSize = 11.sp,
            color = Color(0xFF595968)
        )
    }
    Row(
        modifier = Modifier.padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.Center
    ) {
        PoppinsText(
            text = stringResource(R.string.terms_and_conditions),
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            color = InRideColors.DarkBlue,
            modifier = Modifier.singleClick { onTermsClick() }
        )
        PoppinsText(
            text = stringResource(R.string.and_with_spaces),
            fontSize = 11.sp,
            color = Color(0xFF595968)
        )
        PoppinsText(
            text = stringResource(R.string.privacy_policy),
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            color = InRideColors.DarkBlue,
            modifier = Modifier.singleClick { onPolicyClick() }
        )
    }
}
