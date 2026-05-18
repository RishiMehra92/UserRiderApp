package com.inride.client.presentation.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.inride.client.presentation.theme.InRideColors

@Composable
fun SlidingTabBar(
    tabs: List<String>,
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    activeColor: Color = Color.White,
    activeTextColor: Color = InRideColors.DarkBlue,
    inactiveTextColor: Color = InRideColors.GreyText,
    backgroundColor: Color = InRideColors.GreyLight,
    cornerRadius: Dp = 28.dp,
    animDurationMs: Int = 300
) {
    require(tabs.isNotEmpty()) { "tabs must not be empty" }

    val safeIndex = selectedIndex.coerceIn(0, tabs.lastIndex)
    val tabCount = tabs.size
    val indicatorPadding = 4.dp
    val layoutDirection = LocalLayoutDirection.current
    val isRtl = layoutDirection == LayoutDirection.Rtl

    val animatedOffset by animateFloatAsState(
        targetValue = safeIndex.toFloat(),
        animationSpec = tween(durationMillis = animDurationMs, easing = FastOutSlowInEasing),
        label = "tab_slide"
    )

    SubcomposeLayout(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(cornerRadius))
            .background(backgroundColor)
    ) { constraints ->

        val tabRowPlaceable = subcompose("tabs") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start
            ) {
                tabs.forEachIndexed { index, label ->
                    val isSelected = index == safeIndex

                    val textColor by animateColorAsState(
                        targetValue = if (isSelected) activeTextColor else inactiveTextColor,
                        animationSpec = tween(durationMillis = animDurationMs),
                        label = "tab_text_color_$index"
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clickable(
                                indication = null,
                                interactionSource = remember { MutableInteractionSource() }
                            ) {
                                onTabSelected(index)
                            }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        PoppinsText(
                            text = label,
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp,
                            color = textColor
                        )
                    }
                }
            }
        }.first().measure(constraints)

        val totalWidth = tabRowPlaceable.width
        val totalHeight = tabRowPlaceable.height
        val tabWidthPx = totalWidth / tabCount
        val paddingPx = indicatorPadding.roundToPx()

        val indicatorPlaceable = subcompose("indicator") {
            Box(
                modifier = Modifier
                    .width(with(this@SubcomposeLayout) {
                        (tabWidthPx - paddingPx * 2).toDp()
                    })
                    .height(with(this@SubcomposeLayout) {
                        (totalHeight - paddingPx * 2).toDp()
                    })
                    .clip(RoundedCornerShape(cornerRadius - 4.dp))
                    .background(activeColor)
            )
        }.first().measure(Constraints())

        layout(totalWidth, totalHeight) {

            val indicatorX = if (isRtl) {
                (totalWidth - (tabWidthPx * (animatedOffset + 1)) + paddingPx).toInt()
            } else {
                (tabWidthPx * animatedOffset + paddingPx).toInt()
            }

            indicatorPlaceable.place(IntOffset(indicatorX, paddingPx))

            tabRowPlaceable.place(0, 0)
        }
    }
}