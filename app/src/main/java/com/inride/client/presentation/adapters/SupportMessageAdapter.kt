package com.inride.client.presentation.adapters

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.components.PoppinsText

/**
 * Compose-based adapter for displaying quick message templates in support chat.
 * Replaces the RecyclerView-based SupportMessageAdapter.kt
 */
@Composable
fun SupportMessageAdapter(
    names: List<String>,
    modifier: Modifier = Modifier,
    onMessageClick: (String) -> Unit = {}
) {
    LazyColumn(modifier = modifier) {
        items(names) { message ->
            SupportMessageItem(
                message = message,
                onMessageClick = onMessageClick
            )
        }
    }
}

@Composable
private fun SupportMessageItem(
    message: String,
    onMessageClick: (String) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .background(
                color = InRideColors.BlueLight,
                shape = RoundedCornerShape(12.dp)
            )
            .padding(12.dp)
    ) {
        PoppinsText(
            text = message,
            color = InRideColors.White,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
