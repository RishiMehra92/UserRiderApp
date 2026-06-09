package com.inride.client.presentation.home.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Spring
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.components.PoppinsText
import kotlinx.coroutines.delay

// ─── Data models for InApp Popup ────────────────────────────

data class InAppPopupUiState(
    val isVisible: Boolean = false,
    val isStoryOpen: Boolean = false,
    val popupType: String = "",
    val backgroundColor: Color = Color.Black,
    val title: String = "",
    val descriptionEn: String = "",
    val descriptionAr: String = "",
    val storyItems: List<StoryItem> = emptyList()
)

sealed class StoryItem {
    data class TextItem(
        val title: String = "",
        val titleAr: String = ""
    ) : StoryItem()

    data class LinkItem(
        val linkText: String = "",
        val linkTextAr: String = "",
        val linkUrl: String = ""
    ) : StoryItem()
}

// ─── Banner Card (above bottom sheet) ───────────────────────

/**
 * Small dark banner card shown just above the Where-To bottom sheet.
 * Shows title + description with a chevron ">" to open the story viewer.
 */
@Composable
fun InAppPopupBanner(
    state: InAppPopupUiState,
    onBannerClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (!state.isVisible || state.isStoryOpen) return

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(state.backgroundColor)
            .clickable { onBannerClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Title + Description
            Column(modifier = Modifier.weight(1f)) {
                if (state.title.isNotEmpty()) {
                    PoppinsText(
                        text = state.title,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                val description = state.descriptionEn.ifEmpty { state.descriptionAr }
                if (description.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    PoppinsText(
                        text = description,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Normal,
                        color = Color(0xFFAAAAAA),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Chevron arrow ">"
            Image(
                painter = painterResource(R.drawable.arrow_forword_ic),
                contentDescription = "Open",
                modifier = Modifier.size(24.dp),
                colorFilter = ColorFilter.tint(Color.White)
            )
        }
    }
}


