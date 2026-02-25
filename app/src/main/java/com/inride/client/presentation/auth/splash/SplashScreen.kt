package com.inride.client.presentation.auth.splash

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.rememberLottieComposition
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors

@Composable
fun SplashScreen(
    onScreenClick: () -> Unit
) {
    val composition = rememberLottieComposition(
        LottieCompositionSpec.RawRes(R.raw.green_customer)
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(InRideColors.DarkBlue)
            .clickable { onScreenClick() },
        contentAlignment = Alignment.Center
    ) {
        LottieAnimation(
            composition = composition.value,
            iterations = LottieConstants.IterateForever,
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 20.dp)
        )
    }
}
