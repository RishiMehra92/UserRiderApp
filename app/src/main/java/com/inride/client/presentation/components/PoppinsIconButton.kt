package com.inride.client.presentation.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.presentation.theme.InRideColors

/**
 * Reusable Icon + Text button composable used across the entire app.
 * Combines an Icon and PoppinsText into a single clickable button.
 *
 * Two common usage patterns:
 * 1. Filled button — set [backgroundColor] (e.g. DarkBlue) for a solid button
 * 2. Outlined / transparent row — leave [backgroundColor] as Transparent
 */
@Composable
fun PoppinsIconButton(
    text: String,
    @DrawableRes iconRes: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    backgroundColor: Color = Color.Transparent,
    disabledBackgroundColor: Color = Color(0xFFCCCCCC),
    textColor: Color? = null,
    disabledTextColor: Color? = null,
    iconTint: Color = Color.Unspecified,
    iconSize: Dp = 20.dp,
    fontSize: TextUnit = 14.sp,
    fontWeight: FontWeight = FontWeight.Medium,
    height: Dp = 48.dp,
    cornerRadius: Dp = 8.dp,
    roundEdge: Boolean = false,
    spacing: Dp = 8.dp,
    isEnabled: Boolean = true,
    isLoading: Boolean = false,
    borderColor: Color? = null,
    borderWidth: Dp = 1.dp,
    iconAtEnd: Boolean = false,
    fillMaxWidth: Boolean = true
) {
    val effectiveCornerRadius = if (roundEdge) height / 2 else cornerRadius
    val shape = RoundedCornerShape(effectiveCornerRadius)

    val defaultTextColor = textColor ?: InRideColors.DarkBlue
    val activeTextColor = if (roundEdge) {
        defaultTextColor
    } else {
        val defaultDisabledTextColor = disabledTextColor ?: defaultTextColor
        if (isEnabled && !isLoading) defaultTextColor else defaultDisabledTextColor
    }
    val bgColor = if (roundEdge) {
        backgroundColor
    } else {
        if (isEnabled && !isLoading) backgroundColor else disabledBackgroundColor
    }

    Box(
        modifier = modifier
            .then(if (fillMaxWidth) Modifier.fillMaxWidth() else Modifier)
            .height(height)
            .clip(shape)
            .then(
                if (borderColor != null) Modifier.border(borderWidth, borderColor, shape)
                else Modifier
            )
            .background(bgColor)
            .clickable(enabled = isEnabled && !isLoading) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                color = activeTextColor,
                strokeWidth = 2.dp,
                modifier = Modifier.size(24.dp)
            )
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!iconAtEnd) {
                    Icon(
                        painter = painterResource(iconRes),
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(iconSize)
                    )
                    Spacer(modifier = Modifier.width(spacing))
                }

                PoppinsText(
                    text = text,
                    fontWeight = fontWeight,
                    fontSize = fontSize,
                    color = activeTextColor
                )

                if (iconAtEnd) {
                    Spacer(modifier = Modifier.width(spacing))
                    Icon(
                        painter = painterResource(iconRes),
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(iconSize)
                    )
                }
            }
        }
    }
}
