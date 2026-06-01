package com.inride.client.presentation.compose

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.inride.client.core.network.NetworkMonitor
import com.inride.client.core.network.NetworkState
import com.inride.client.presentation.components.PoppinsText

val BannerRed = Color(0xFFC91D2B)
val BannerGreen = Color(0xFF32BB78)

/**
 * Standalone banner composable for embedding in XML-based activities via ComposeView.
 * Shows red "No internet connection" when offline, green "Back Online" for 3s when restored.
 */
@Composable
fun NoInternetBannerOnly() {
    val state by NetworkMonitor.networkState.collectAsState()

    val showBanner = state != NetworkState.CONNECTED
    val bannerColor = if (state == NetworkState.DISCONNECTED) BannerRed else BannerGreen
    val bannerText = if (state == NetworkState.DISCONNECTED) "No internet connection" else "Back Online"

    AnimatedVisibility(
        visible = showBanner,
        enter = expandVertically(),
        exit = shrinkVertically()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(bannerColor)
                .padding(top = 4.dp, bottom = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            PoppinsText(
                text = bannerText,
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * Wraps [content] with a no-internet banner at the top.
 * Status bar colour is handled by BaseComposeActivity / BaseActivity.
 */
@Composable
fun NetworkAwareContent(
    content: @Composable () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        NoInternetBannerOnly()

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            content()
            
            if (com.inride.client.core.network.retrofit.Constants.IS_DEV_MODE) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .background(Color.Red)
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    PoppinsText(
                        text = "DEBUG",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
