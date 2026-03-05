package com.inride.client.presentation.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsText

/**
 * A reusable sliding tab bar with smooth indicator animation.
 *
 * @param tabs              List of tab titles to display.
 * @param selectedIndex     Currently selected tab index (0-based).
 * @param onTabSelected     Callback with the index of the tapped tab.
 * @param modifier          Optional modifier for the container.
 * @param activeColor       Background color of the sliding indicator.
 * @param activeTextColor   Text color for the selected tab.
 * @param inactiveTextColor Text color for unselected tabs.
 * @param backgroundColor   Background color of the tab bar track.
 * @param cornerRadius      Corner radius of the bar and indicator.
 * @param animDurationMs    Duration of the slide animation in ms.
 */
@Composable
fun SlidingTabBar(
    tabs: List<String>,
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    activeColor: Color = InRideColors.DarkBlue,
    activeTextColor: Color = Color.White,
    inactiveTextColor: Color = Color(0xFF595969),
    backgroundColor: Color = Color(0xFFF2F2F2),
    cornerRadius: Dp = 28.dp,
    animDurationMs: Int = 300
) {
    require(tabs.isNotEmpty()) { "tabs must not be empty" }
    val safeIndex = selectedIndex.coerceIn(0, tabs.lastIndex)
    val tabCount = tabs.size
    val indicatorPadding = 4.dp

    // Animate indicator position (0f..tabCount-1)
    val animatedOffset by animateFloatAsState(
        targetValue = safeIndex.toFloat(),
        animationSpec = tween(durationMillis = animDurationMs, easing = FastOutSlowInEasing),
        label = "tab_slide"
    )

    // Use SubcomposeLayout so indicator height matches the measured Row height
    SubcomposeLayout(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(cornerRadius))
            .background(backgroundColor)
    ) { constraints ->
        // 1. Measure the tab row to get its natural height
        val tabRowPlaceable = subcompose("tabs") {
            Row(modifier = Modifier.fillMaxWidth()) {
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
                            ) { onTabSelected(index) }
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

        // 2. Measure the indicator to fill (tabWidth - padding) x (height - padding)
        val indicatorPlaceable = subcompose("indicator") {
            Box(
                modifier = Modifier
                    .width(with(this@SubcomposeLayout) { (tabWidthPx - paddingPx * 2).toDp() })
                    .height(with(this@SubcomposeLayout) { (totalHeight - paddingPx * 2).toDp() })
                    .clip(RoundedCornerShape(cornerRadius - 4.dp))
                    .background(activeColor)
            )
        }.first().measure(Constraints())

        layout(totalWidth, totalHeight) {
            // Place indicator (animated horizontal offset, vertically centered)
            val indicatorX = (tabWidthPx * animatedOffset + paddingPx).toInt()
            indicatorPlaceable.place(IntOffset(indicatorX, paddingPx))

            // Place tab row on top
            tabRowPlaceable.place(0, 0)
        }
    }
}
