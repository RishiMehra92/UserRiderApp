package com.inride.client.presentation.call.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import com.inride.client.presentation.components.PoppinsText
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ── Shared background container ───────────────────────────────────────────────

/**
 * Dark gradient background used by BOTH IncomingCallScreen and ActiveCallScreen.
 * Content is arranged top-to-bottom with top padding already applied.
 */
@Composable
fun CallBaseScreen(content: @Composable ColumnScope.() -> Unit) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color.Transparent
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF1A1A2E), Color(0xFF16213E), Color(0xFF0F3460))
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 80.dp, start = 24.dp, end = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                content()
            }
        }
    }
}

// ── Pulsing avatar ─────────────────────────────────────────────────────────────

/**
 * Circle avatar with the caller's initial and a soft pulsing ring animation.
 * Identical on both incoming and outgoing screens.
 */
@Composable
fun CallAvatar(callerName: String, size: Dp = 110.dp) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")

    val pulse1Scale by infiniteTransition.animateFloat(
        initialValue = 1f, targetValue = 1.5f,
        animationSpec = infiniteRepeatable(
            tween(1400, easing = FastOutSlowInEasing), RepeatMode.Restart
        ), label = "pulse1Scale"
    )
    val pulse1Alpha by infiniteTransition.animateFloat(
        initialValue = 0.5f, targetValue = 0f,
        animationSpec = infiniteRepeatable(
            tween(1400, easing = FastOutSlowInEasing), RepeatMode.Restart
        ), label = "pulse1Alpha"
    )
    val pulse2Scale by infiniteTransition.animateFloat(
        initialValue = 1f, targetValue = 1.8f,
        animationSpec = infiniteRepeatable(
            tween(1800, delayMillis = 300, easing = FastOutSlowInEasing), RepeatMode.Restart
        ), label = "pulse2Scale"
    )
    val pulse2Alpha by infiniteTransition.animateFloat(
        initialValue = 0.3f, targetValue = 0f,
        animationSpec = infiniteRepeatable(
            tween(1800, delayMillis = 300, easing = FastOutSlowInEasing), RepeatMode.Restart
        ), label = "pulse2Alpha"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(size * 1.8f)
    ) {
        // Outer pulse ring
        Box(
            modifier = Modifier
                .size(size)
                .scale(pulse2Scale)
                .alpha(pulse2Alpha)
                .background(Color(0xFF00E676).copy(alpha = 0.2f), shape = CircleShape)
        )
        // Inner pulse ring
        Box(
            modifier = Modifier
                .size(size)
                .scale(pulse1Scale)
                .alpha(pulse1Alpha)
                .background(Color(0xFF00E676).copy(alpha = 0.35f), shape = CircleShape)
        )
        // Avatar circle
        Box(
            modifier = Modifier
                .size(size)
                .background(
                    Brush.radialGradient(listOf(Color(0xFF00C853), Color(0xFF007E33))),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            PoppinsText(
                text = callerName.take(1).uppercase(),
                color = Color.White,
                fontSize = (size.value * 0.38f).sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        }
    }
}

// ── Animated "..." status text ─────────────────────────────────────────────────

/**
 * Displays "[text]..." with animated trailing dots cycling 1→2→3→1.
 * Used for "Incoming Call..." and "Calling..." states.
 */
@Composable
fun AnimatedStatusText(text: String, color: Color) {
    var dotCount by remember { mutableStateOf(1) }
    LaunchedEffect(Unit) {
        while (true) {
            kotlinx.coroutines.delay(500)
            dotCount = (dotCount % 3) + 1
        }
    }
    val dots = ".".repeat(dotCount)
    PoppinsText(
        text = "$text$dots",
        color = color,
        fontSize = 16.sp,
        fontWeight = FontWeight.Medium
    )
}

// ── Round action button (Accept/Reject/Mute/End) ──────────────────────────────

/**
 * Circular call action button with an icon on top and a label below.
 * Used for Accept, Reject, Mute, End Call.
 */
@Composable
fun CallActionButton(
    label: String,
    icon: String,
    backgroundColor: Color,
    textColor: Color = Color.White,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(horizontal = 8.dp)
    ) {
        androidx.compose.material3.IconButton(
            onClick = onClick,
            modifier = Modifier
                .size(70.dp)
                .background(backgroundColor, shape = CircleShape)
        ) {
            PoppinsText(
                text = icon,
                fontSize = 24.sp,
                color = textColor,
                textAlign = TextAlign.Center
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        PoppinsText(
            text = label,
            color = Color.White.copy(alpha = 0.85f),
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )
    }
}
