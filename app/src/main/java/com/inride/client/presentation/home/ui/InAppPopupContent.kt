package com.inride.client.presentation.home.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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

// ─── Full-Screen Story Viewer ───────────────────────────────

/**
 * Full-screen story viewer with progress bars at top (Instagram-style),
 * X close button, and story content.
 */
@Composable
fun InAppStoryViewer(
    state: InAppPopupUiState,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (!state.isStoryOpen) return

    val context = LocalContext.current
    val totalStories = state.storyItems.size.coerceAtLeast(1)
    var currentStoryIndex by remember { mutableStateOf(0) }

    // Auto-progress timer for story segments
    var storyProgress by remember { mutableStateOf(0f) }
    val animatedProgress by animateFloatAsState(
        targetValue = storyProgress,
        animationSpec = tween(durationMillis = 100),
        label = "storyProgress"
    )

    LaunchedEffect(currentStoryIndex) {
        storyProgress = 0f
        // Auto advance each story after 5 seconds
        val steps = 50
        for (i in 1..steps) {
            delay(100L)
            storyProgress = i.toFloat() / steps
        }
        // Move to next story or close
        if (currentStoryIndex < totalStories - 1) {
            currentStoryIndex++
        } else {
            onClose()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(state.backgroundColor)
    ) {
        // Story content area
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 80.dp, bottom = 40.dp, start = 24.dp, end = 24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Title
            if (state.title.isNotEmpty()) {
                PoppinsText(
                    text = state.title,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Description
            val description = state.descriptionEn.ifEmpty { state.descriptionAr }
            if (description.isNotEmpty()) {
                PoppinsText(
                    text = description,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Normal,
                    color = Color(0xFFCCCCCC),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(20.dp))
            }

            // Current story item content
            if (state.storyItems.isNotEmpty() && currentStoryIndex < state.storyItems.size) {
                val item = state.storyItems[currentStoryIndex]
                when (item) {
                    is StoryItem.TextItem -> {
                        val text = item.title.ifEmpty { item.titleAr }
                        if (text.isNotEmpty()) {
                            PoppinsText(
                                text = text,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.White,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                    is StoryItem.LinkItem -> {
                        val linkText = item.linkText.ifEmpty { item.linkTextAr }
                        if (linkText.isNotEmpty()) {
                            PoppinsText(
                                text = linkText,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF64B5F6),
                                textDecoration = TextDecoration.Underline,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        if (item.linkUrl.isNotEmpty()) {
                                            try {
                                                val intent = Intent(
                                                    Intent.ACTION_VIEW,
                                                    Uri.parse(item.linkUrl)
                                                )
                                                context.startActivity(intent)
                                            } catch (_: Exception) {
                                            }
                                        }
                                    }
                            )
                        }
                    }
                }
            }
        }

        // Top bar: Progress segments + Close button
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopStart)
                .padding(top = 16.dp, start = 8.dp, end = 8.dp)
        ) {
            // Progress bar segments
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                for (i in 0 until totalStories) {
                    val segmentProgress = when {
                        i < currentStoryIndex -> 1f
                        i == currentStoryIndex -> animatedProgress
                        else -> 0f
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(3.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(Color(0x55FFFFFF))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(segmentProgress)
                                .height(3.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(Color.White)
                        )
                    }
                }
            }

            // Close button
            Box(
                modifier = Modifier
                    .align(Alignment.End)
                    .padding(top = 12.dp, end = 8.dp)
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(InRideColors.DarkBlue)
                    .clickable { onClose() },
                contentAlignment = Alignment.Center
            ) {
                PoppinsText(
                    text = "✕",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }

        // Tap left/right to navigate stories
        Row(modifier = Modifier.fillMaxSize()) {
            // Tap left = previous story
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
                    .clickable(
                        indication = null,
                        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                    ) {
                        if (currentStoryIndex > 0) {
                            currentStoryIndex--
                        }
                    }
            )
            // Tap right = next story
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
                    .clickable(
                        indication = null,
                        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                    ) {
                        if (currentStoryIndex < totalStories - 1) {
                            currentStoryIndex++
                        } else {
                            onClose()
                        }
                    }
            )
        }
    }
}
