package com.inride.client.presentation.home.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import com.inride.client.R
import com.inride.client.presentation.components.PoppinsText
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.core.common.Preferences
import kotlinx.coroutines.delay
import com.google.gson.GsonBuilder
import com.inride.client.domain.models.verifyOTP.InAppPopupData

@Composable
fun SmartStoryIconComponent(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var popupState by remember { mutableStateOf<InAppPopupUiState?>(null) }

    fun refreshData() {
        val popupJson = Preferences.get(context, Preferences.KEY_INAPP_POPUP_DATA)
        if (!popupJson.isNullOrEmpty()) {
            try {
                val gson = GsonBuilder().create()
                val popupData = gson.fromJson(popupJson, InAppPopupData::class.java)
                val stories = popupData.popupData
                if (popupData != null && !stories.isNullOrEmpty()) {
                    val bgColor = try {
                        val colorStr = popupData.popupColorCode ?: "#000000"
                        Color(android.graphics.Color.parseColor(colorStr))
                    } catch (_: Exception) { Color.Black }
                    
                    val storyItems = mutableListOf<StoryItem>()
                    for (story in stories) {
                        if (story.story_type == "TEXT") {
                            storyItems.add(StoryItem.TextItem(story.title ?: "", story.title_ar ?: ""))
                        } else if (story.story_type == "LINK") {
                            storyItems.add(StoryItem.LinkItem(story.linkText ?: "", story.linkText_ar ?: "", story.linkURL ?: ""))
                        }
                    }
                    popupState = InAppPopupUiState(
                        isVisible = true,
                        title = popupData.title ?: "",
                        descriptionEn = popupData.popupDescriptionEn ?: "",
                        descriptionAr = popupData.popupDescriptionAr ?: "",
                        backgroundColor = bgColor,
                        storyItems = storyItems
                    )
                } else {
                    popupState = null
                }
            } catch (e: Exception) {
                popupState = null
            }
        } else {
            popupState = null
        }
    }

    LaunchedEffect(Unit) {
        refreshData()
    }

    // Listen for preference changes
    androidx.compose.runtime.DisposableEffect(context) {
        val prefs = context.getSharedPreferences("iMobilityPreference", android.content.Context.MODE_PRIVATE)
        val listener = android.content.SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            if (key == Preferences.KEY_INAPP_POPUP_DATA) {
                refreshData()
            }
        }
        prefs.registerOnSharedPreferenceChangeListener(listener)
        onDispose {
            prefs.unregisterOnSharedPreferenceChangeListener(listener)
        }
    }

    popupState?.let { state ->
        Box(modifier = modifier) {
            StoryIconComponent(state = state)
        }
    }
}

@Composable
fun StoryIconComponent(
    state: InAppPopupUiState
) {
    if (state.storyItems.isEmpty()) return

    val context = LocalContext.current
    var isStoryOpen by remember { mutableStateOf(false) }

    // Check if viewed
    val savedCountStr = Preferences.get(context, "KEY_VIEWED_STORY_COUNT") ?: ""
    val savedCount = savedCountStr.toIntOrNull() ?: 0
    val allStoriesViewed = savedCount > 0 && savedCount == state.storyItems.size

    AnimatedVisibility(
        visible = true,
        enter = fadeIn(animationSpec = tween(90)) + scaleIn(initialScale = 0.8f, animationSpec = tween(90)),
        exit = fadeOut(animationSpec = tween(90)) + scaleOut(targetScale = 0.8f, animationSpec = tween(90))
    ) {
        Box(
            modifier = Modifier
                .size(43.dp)
                .clip(CircleShape)
                .border(
                    1.5.dp,
                    if (allStoriesViewed) Color.Gray else InRideColors.Green,
                    CircleShape
                )
                .clickable(
                    indication = null,
                    interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                ) { isStoryOpen = true },
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(R.drawable.story_logo),
                contentDescription = "Stories",
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
            )
        }
    }

    if (isStoryOpen) {
        Dialog(
            onDismissRequest = { 
                isStoryOpen = false 
                Preferences.save(context, "KEY_VIEWED_STORY_COUNT", state.storyItems.size.toString())
            },
            properties = DialogProperties(
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false
            )
        ) {
            val dialogWindowProvider = LocalView.current.parent as? DialogWindowProvider
            dialogWindowProvider?.window?.let { window ->
                window.setDimAmount(0f)
                window.setBackgroundDrawable(android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT))
                window.statusBarColor = android.graphics.Color.TRANSPARENT
                window.navigationBarColor = android.graphics.Color.TRANSPARENT
            }

            InAppStoryViewer(
                state = state.copy(isStoryOpen = true),
                onClose = {
                    isStoryOpen = false
                    Preferences.save(context, "KEY_VIEWED_STORY_COUNT", state.storyItems.size.toString())
                }
            )
        }
    }
}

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
    var currentStoryIndex by remember { mutableIntStateOf(0) }

    // Auto-progress timer for story segments
    var storyProgress by remember { mutableFloatStateOf(0f) }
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

    var dragOffset by remember { mutableFloatStateOf(0f) }
    val targetFraction = (dragOffset / 800f).coerceIn(0f, 1f)
    val animatedFraction by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "pressFraction"
    )
    val scale = 1f - (animatedFraction * 0.5f)
    val swipeShape = SwipeCircleShape(animatedFraction)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragStart = { },
                    onDragEnd = {
                        if (dragOffset > 300f) onClose()
                        dragOffset = 0f
                    },
                    onDragCancel = { dragOffset = 0f },
                    onVerticalDrag = { _, dragAmount ->
                        dragOffset += dragAmount
                    }
                )
            }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    clip = true
                    shape = swipeShape
                }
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
                    .statusBarsPadding()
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

                // Title and Close button
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp, start = 8.dp, end = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PoppinsText(
                        text = stringResource(R.string.in_ride_story),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )

                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                          //  .background(Color.White.copy(alpha = 0.2f))
                            .clickable { onClose() },
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.cross),
                            contentDescription = "Close",

                            modifier = Modifier.size(16.dp)
                        )
                    }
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
}

class SwipeCircleShape(private val fraction: Float) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val width = size.width
        val height = size.height
        val targetSize = minOf(width, height)
        
        // Scale width linearly
        val currentWidth = width - (width - targetSize) * fraction
        
        // Form a circle quickly by making height equal to width early in the swipe (by 20% swipe)
        val circleFraction = (fraction * 5f).coerceIn(0f, 1f)
        val currentHeight = height - (height - currentWidth) * circleFraction
        
        val left = (width - currentWidth) / 2f
        val top = (height - currentHeight) / 2f
        
        // Radius matches the rapid circle transformation
        val radius = (minOf(currentWidth, currentHeight) / 2f) * circleFraction
        
        return Outline.Rounded(
            RoundRect(
                left = left,
                top = top,
                right = left + currentWidth,
                bottom = top + currentHeight,
                cornerRadius = CornerRadius(radius)
            )
        )
    }
}
