package com.inride.client.presentation.auth.splash.ui

import com.inride.client.core.util.AppLogger


import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.rememberLottieComposition
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors
import kotlinx.coroutines.delay
import androidx.compose.runtime.getValue
import kotlin.math.min

private const val MAX_SPLASH_MS = 2000L  // 2 seconds — login done by ~800ms, rest is animation
private val logger = AppLogger.create<SplashScreenLogger>()
private class SplashScreenLogger
@Composable
fun SplashScreen(
    onScreenClick: () -> Unit,
    onAnimationComplete: () -> Unit = {}
) {
    val composition by rememberLottieComposition(
        LottieCompositionSpec.RawRes(R.raw.green_customer)
    )

    // Use actual Lottie duration but cap at 5 seconds
    LaunchedEffect(composition) {
        val comp = composition ?: return@LaunchedEffect
        val duration = min(comp.duration.toLong(), MAX_SPLASH_MS)
        logger.d("⏱ Lottie duration=${comp.duration}ms, using=${duration}ms")
        delay(duration)
        onAnimationComplete()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(InRideColors.DarkBlue)
            .clickable { onScreenClick() },
        contentAlignment = Alignment.Center
    ) {
        LottieAnimation(
            composition = composition,
            iterations = 1,
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 20.dp)
        )
    }
}
