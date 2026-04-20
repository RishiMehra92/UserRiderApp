package com.inride.client.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsFamily

@Composable
fun PoppinsButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    backgroundColor: Color = InRideColors.DarkBlue,
    disabledBackgroundColor: Color = Color(0xFFCCCCCC),
    textColor: Color = InRideColors.White,
    disabledTextColor: Color = InRideColors.White,
    fontSize: TextUnit = 16.sp,
    fontWeight: FontWeight = FontWeight.Bold,
    height: Dp = 45.dp,
    cornerRadius: Dp = 24.dp,
    isEnabled: Boolean = true,
    isLoading: Boolean = false,
    borderColor: Color? = null,
    borderWidth: Dp = 1.5.dp
) {
    val bgColor = if (isEnabled || isLoading) backgroundColor else disabledBackgroundColor
    val txtColor = if (isEnabled || isLoading) textColor else disabledTextColor
    val shape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = modifier
            .fillMaxWidth()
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
                color = textColor,
                strokeWidth = 2.dp,
                modifier = Modifier.size(24.dp)
            )
        } else {
            Text(
                text = text,
                fontFamily = PoppinsFamily,
                fontWeight = fontWeight,
                fontSize = fontSize,
                color = txtColor,
                textAlign = TextAlign.Center
            )
        }
    }
}
