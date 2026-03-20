package com.inride.client.presentation.adapters.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.inride.client.presentation.theme.InRideColors

@Composable
fun DialogLoadingBoxCompose() {
    Box(
        modifier = Modifier
            .width(60.dp)
            .height(60.dp)
            .background(Color.Transparent),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(
            modifier = Modifier
                .width(60.dp)
                .height(60.dp),
            color = InRideColors.BlueLight,
            strokeWidth = 4.dp
        )
    }
}
