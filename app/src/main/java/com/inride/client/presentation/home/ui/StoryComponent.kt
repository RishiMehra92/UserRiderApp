package com.inride.client.presentation.home.ui

import android.content.Intent
import android.media.MediaPlayer
import android.net.Uri
import android.widget.ImageView
import android.widget.VideoView
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.request.RequestOptions
import com.google.gson.GsonBuilder
import com.inride.client.R
import com.inride.client.core.common.Preferences
import com.inride.client.domain.models.verifyOTP.InAppPopupData
import com.inride.client.domain.models.verifyOTP.StoriesData
import com.inride.client.presentation.components.PoppinsText
import com.inride.client.presentation.theme.InRideColors
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

// ─────────────────────────────────────────────────────────────────────────────
//  Legacy UI-state models (kept for InAppPopupBanner in InAppPopupContent.kt)
// ─────────────────────────────────────────────────────────────────────────────

// ─────────────────────────────────────────────────────────────────────────────
//  Entry-point composable — reads data from SharedPreferences and shows icon
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun rememberStoryData(): Pair<List<StoriesData>, Boolean> {
    val context = LocalContext.current
    var stories by remember { mutableStateOf<List<StoriesData>>(emptyList()) }
    var isArabic by remember { mutableStateOf(false) }

    DisposableEffect(context) {
        val prefs = context.getSharedPreferences("iMobilityPreference", android.content.Context.MODE_PRIVATE)
        val listener = android.content.SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            if (key == Preferences.KEY_INAPP_POPUP_DATA || key == Preferences.KEY_LANGUAGE) {
                val popupJson = Preferences.get(context, Preferences.KEY_INAPP_POPUP_DATA)
                if (!popupJson.isNullOrEmpty()) {
                    try {
                        val gson = GsonBuilder().create()
                        val popupData = gson.fromJson(popupJson, InAppPopupData::class.java)
                        val loaded = popupData?.popupData
                        stories = loaded?.filter { story ->
                            val type = story.story_type?.uppercase() ?: ""
                            val hasImage = !story.imageURL.isNullOrBlank() || !story.imageURL_ar.isNullOrBlank()
                            val hasVideo = !story.videoURL.isNullOrBlank() || !story.videoURL_ar.isNullOrBlank()
                            val hasText = !story.title.isNullOrBlank() || !story.title_ar.isNullOrBlank()
                            
                            when (type) {
                                "IMAGE" -> hasImage
                                "VIDEO", "VIDEOS" -> hasVideo
                                "LINK", "TEXT" -> hasText
                                else -> hasText || hasImage || hasVideo
                            }
                        } ?: emptyList()
                    } catch (_: Exception) {
                        stories = emptyList()
                    }
                } else {
                    stories = emptyList()
                }
                isArabic = Preferences.get(context, Preferences.KEY_LANGUAGE).equals("ar", ignoreCase = true)
            }
        }
        
        prefs.registerOnSharedPreferenceChangeListener(listener)
        // Force initial load
        listener.onSharedPreferenceChanged(prefs, Preferences.KEY_INAPP_POPUP_DATA)
        
        onDispose {
            prefs.unregisterOnSharedPreferenceChangeListener(listener)
        }
    }
    
    return Pair(stories, isArabic)
}

@Composable
fun SmartStoryIconComponent(modifier: Modifier = Modifier) {
    val (stories, isArabic) = rememberStoryData()

    if (stories.isNotEmpty()) {
        Box(modifier = modifier) {
            StoryIconButton(stories = stories, isArabic = isArabic)
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
//  Story icon (circle) — shows the ring and opens the full-screen viewer
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun StoryIconButton(
    stories: List<StoriesData>,
    isArabic: Boolean
) {
    val context = LocalContext.current
    var isStoryOpen by remember { mutableStateOf(false) }

    // Re-read viewed count every time the story dialog closes (isStoryOpen → false)
    // so the border turns grey immediately after the user finishes all stories.
    val allViewed = remember(isStoryOpen) {
        val savedCountStr = Preferences.get(context, "KEY_VIEWED_STORY_COUNT")
        val savedCount = savedCountStr.toIntOrNull() ?: 0
        savedCount > 0 && savedCount >= stories.size
    }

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
                    if (allViewed) Color.Gray else InRideColors.Green,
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
                Preferences.save(context, "KEY_VIEWED_STORY_COUNT", stories.size.toString())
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

            StoriesScreen(
                stories = stories,
                isArabic = isArabic,
                onFinish = {
                    isStoryOpen = false
                    Preferences.save(context, "KEY_VIEWED_STORY_COUNT", stories.size.toString())
                }
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
//  Full-screen Story Screen  (Instagram-style)
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun StoriesScreen(
    stories: List<StoriesData>,
    isArabic: Boolean,
    onFinish: () -> Unit
) {
    val context = LocalContext.current
    var currentIndex by remember { mutableIntStateOf(0) }
    var isPaused by remember { mutableStateOf(false) }
    var progress by remember { mutableFloatStateOf(0f) }

    val scope = rememberCoroutineScope()
    var timerJob by remember { mutableStateOf<Job?>(null) }

    val currentStory = stories.getOrNull(currentIndex)

    // ── Preload ALL image stories upfront so they appear instantly ────────
    LaunchedEffect(Unit) {
        stories.forEach { story ->
            val type = story.story_type?.uppercase() ?: ""
            if (type == "IMAGE") {
                val url = (if (isArabic) story.imageURL_ar else story.imageURL) ?: ""
                if (url.isNotEmpty()) {
                    try {
                        Glide.with(context.applicationContext)
                            .downloadOnly()
                            .load(url)
                            .diskCacheStrategy(DiskCacheStrategy.DATA)
                            .preload()
                    } catch (_: Exception) {}
                }
            }
        }
    }

    // ── Navigation helpers ────────────────────────────────────────────────
    fun goNext() {
        timerJob?.cancel()
        progress = 0f
        if (currentIndex < stories.size - 1) {
            currentIndex++
        } else {
            onFinish()
        }
    }

    fun goPrev() {
        timerJob?.cancel()
        progress = 0f
        if (currentIndex > 0) currentIndex--
    }

    fun startTimer(durationMs: Long) {
        timerJob?.cancel()
        timerJob = scope.launch {
            val steps = 100
            val stepDelay = durationMs / steps
            var step = 0
            while (isActive && step <= steps) {
                if (!isPaused) {
                    progress = step / steps.toFloat()
                    step++
                }
                delay(stepDelay)
            }
            if (isActive) goNext()
        }
    }

    // Start timer when story changes (non-video types)
    LaunchedEffect(currentIndex) {
        val story = stories.getOrNull(currentIndex) ?: return@LaunchedEffect
        val type = story.story_type?.uppercase() ?: ""
        if (type != "VIDEO" && type != "VIDEOS") {
            progress = 0f
            startTimer(5000L)
        }
    }

    // ── Swipe-down to dismiss ─────────────────────────────────────────────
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
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragStart = { isPaused = true },
                    onDragEnd = {
                        isPaused = false
                        if (dragOffset > 300f) onFinish()
                        dragOffset = 0f
                    },
                    onDragCancel = {
                        isPaused = false
                        dragOffset = 0f
                    },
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
                .background(Color.Black)
        ) {
            // ── Story content ─────────────────────────────────────────────
            if (currentStory != null) {
                androidx.compose.animation.Crossfade(
                    targetState = currentStory,
                    animationSpec = tween(durationMillis = 300),
                    label = "StoryCrossfade"
                ) { story ->
                    StoryContent(
                        story = story,
                        isArabic = isArabic,
                        isPaused = isPaused,
                        onVideoProgress = { p -> progress = p },
                        onVideoEnded = { goNext() }
                    )
                }
            }

            // ── Top gradient overlay ──────────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .align(Alignment.TopCenter)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xCC000000), Color.Transparent)
                        )
                    )
            )
            // ── Bottom gradient overlay ───────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, Color(0xCC000000))
                        )
                    )
            )

            // ── Touch zones: left = prev, right = next, hold = pause ──────
            Row(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onPress = {
                                    isPaused = true
                                    tryAwaitRelease()
                                    isPaused = false
                                },
                                onTap = { goPrev() }
                            )
                        }
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onPress = {
                                    isPaused = true
                                    tryAwaitRelease()
                                    isPaused = false
                                },
                                onTap = { goNext() }
                            )
                        }
                )
            }

            // ── Top UI: progress bars + title + close ─────────────────────
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .systemBarsPadding()
                    .padding(top = 16.dp, start = 12.dp, end = 12.dp)
            ) {
                // Segmented progress bars
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    stories.forEachIndexed { idx, _ ->
                        val segProgress = when {
                            idx < currentIndex -> 1f
                            idx == currentIndex -> progress
                            else -> 0f
                        }
                        StoryProgressSegment(
                            progress = segProgress,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PoppinsText(
                        text = stringResource(R.string.in_ride_story),
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .clickable { onFinish() },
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
        } // end inner box (scaled+clipped)

        // ── Link overlay (rendered outside the scale/clip box so it's always tappable) ──
        if (stories.isNotEmpty()) {
            val story = stories[currentIndex]
            val linkLabel = story.linkText ?: story.linkURL
            val linkUrl = story.linkURL
            if (!linkLabel.isNullOrEmpty() && !linkUrl.isNullOrEmpty()) {
                StoryLinkOverlay(linkLabel = linkLabel, linkUrl = linkUrl)
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
//  Story Content dispatcher
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun StoryContent(
    story: StoriesData,
    isArabic: Boolean,
    isPaused: Boolean,
    onVideoProgress: (Float) -> Unit,
    onVideoEnded: () -> Unit
) {
    val storyType = story.story_type?.uppercase() ?: ""

    when (storyType) {
        "IMAGE" -> {
            val url = (if (isArabic) story.imageURL_ar else story.imageURL) ?: ""
            GlideStoryImage(url = url, modifier = Modifier.fillMaxSize())
        }

        "VIDEO", "VIDEOS" -> {
            val url = (if (isArabic) story.videoURL_ar else story.videoURL) ?: ""
            StoryVideoPlayer(
                videoUrl = url,
                isPaused = isPaused,
                onProgress = onVideoProgress,
                onEnded = onVideoEnded,
                modifier = Modifier.fillMaxSize()
            )
        }

        "LINK" -> {
            val title = (if (isArabic) story.title_ar else story.title) ?: ""
            StoryTextContent(title = title, body = "")
        }

        else -> {
            // TEXT (default)
            val title = (if (isArabic) story.title_ar else story.title) ?: ""
            StoryTextContent(title = title, body = "")
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
//  Glide image (via AndroidView)
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun GlideStoryImage(url: String, modifier: Modifier = Modifier) {
    AndroidView(
        factory = { ctx ->
            ImageView(ctx).apply {
                scaleType = ImageView.ScaleType.CENTER_CROP
            }
        },
        update = { imageView ->
            if (url.isNotEmpty()) {
                Glide.with(imageView.context)
                    .load(url)
                    .apply(
                        RequestOptions()
                            .diskCacheStrategy(DiskCacheStrategy.DATA)
                    )
                    .transition(com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions.withCrossFade(200))
                    .into(imageView)
            }
        },
        modifier = modifier
    )
}

// ─────────────────────────────────────────────────────────────────────────────
//  VideoView-based player (no ExoPlayer dependency needed)
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun StoryVideoPlayer(
    videoUrl: String,
    isPaused: Boolean,
    onProgress: (Float) -> Unit,
    onEnded: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    var progressJob by remember { mutableStateOf<Job?>(null) }

    val videoView = remember { mutableStateOf<VideoView?>(null) }

    LaunchedEffect(isPaused) {
        videoView.value?.let { vv ->
            if (isPaused) vv.pause() else if (!vv.isPlaying) vv.start()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            progressJob?.cancel()
            videoView.value?.stopPlayback()
        }
    }

    AndroidView(
        factory = { ctx ->
            VideoView(ctx).apply {
                videoView.value = this
                if (videoUrl.isNotEmpty()) {
                    setVideoURI(Uri.parse(videoUrl))
                    setOnPreparedListener { mp ->
                        mp.isLooping = false
                        start()
                        progressJob?.cancel()
                        progressJob = scope.launch {
                            while (isActive) {
                                val duration = mp.duration
                                val position = currentPosition
                                if (duration > 0) {
                                    onProgress(position.toFloat() / duration.toFloat())
                                }
                                delay(50)
                            }
                        }
                    }
                    setOnCompletionListener {
                        progressJob?.cancel()
                        onEnded()
                    }
                }
            }
        },
        modifier = modifier
    )
}

// ─────────────────────────────────────────────────────────────────────────────
//  Text / Link story content
//  topSafeArea: space occupied by systemBarsPadding + progress bar + title row
//  ≈ statusBar(~24dp) + 16dp top padding + 3dp bar + 12dp spacer + 40dp row = ~95dp
//  Using 110dp gives a comfortable gap below the close button.
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun StoryTextContent(
    title: String,
    body: String
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1A1A2E))
            // Push content below the top bar (progress + title + close)
            .padding(top = 100.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (title.isNotEmpty()) {
                PoppinsText(
                    text = title,
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
            if (body.isNotEmpty()) {
                PoppinsText(
                    text = body,
                    color = Color(0xDDFFFFFF),
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
//  Clickable link overlay (shown for LINK-type stories)
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun StoryLinkOverlay(linkLabel: String, linkUrl: String) {
    val context = LocalContext.current
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            onClick = {
                try {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(linkUrl)))
                } catch (_: Exception) {}
            },
            shape = RoundedCornerShape(12.dp),
            color = Color(0x99000000),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF56CCF2)),
            tonalElevation = 0.dp
        ) {
            PoppinsText(
                text = linkLabel,
                color = Color(0xFF56CCF2),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 32.dp, vertical = 16.dp)
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
//  Animated progress bar segment
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun StoryProgressSegment(
    progress: Float,
    modifier: Modifier = Modifier
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 100, easing = LinearEasing),
        label = "segmentProgress"
    )

    Box(
        modifier = modifier
            .height(3.dp)
            .clip(RoundedCornerShape(100.dp))
            .background(Color(0x55FFFFFF))
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(animatedProgress)
                .background(Color.White)
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
//  Swipe-circle shape (shrinks + circles on swipe-down)
// ─────────────────────────────────────────────────────────────────────────────
class SwipeCircleShape(private val fraction: Float) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val width = size.width
        val height = size.height
        val targetSize = minOf(width, height)

        val currentWidth = width - (width - targetSize) * fraction
        val circleFraction = (fraction * 5f).coerceIn(0f, 1f)
        val currentHeight = height - (height - currentWidth) * circleFraction

        val left = (width - currentWidth) / 2f
        val top = (height - currentHeight) / 2f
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

// ─────────────────────────────────────────────────────────────────────────────
//  Legacy alias kept for InAppPopupContent.kt / HomeActivity references
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun StoryIconComponent(state: InAppPopupUiState) {
    // Forward to new implementation using raw StoriesData list
    val (stories, isArabic) = rememberStoryData()

    if (stories.isNotEmpty()) {
        StoryIconButton(stories = stories, isArabic = isArabic)
    }
}

// ─────────────────────────────────────────────────────────────────────────────
//  Legacy InAppStoryViewer kept for HomeActivity backward-compat
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun InAppStoryViewer(
    state: InAppPopupUiState,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (!state.isStoryOpen) return

    val (stories, isArabic) = rememberStoryData()

    if (stories.isNotEmpty()) {
        StoriesScreen(
            stories = stories,
            isArabic = isArabic,
            onFinish = onClose,
            modifier = modifier
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
//  StoriesScreen overload that accepts modifier (for InAppStoryViewer compat)
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun StoriesScreen(
    stories: List<StoriesData>,
    isArabic: Boolean,
    onFinish: () -> Unit,
    modifier: Modifier
) {
    Box(modifier = modifier) {
        StoriesScreen(stories = stories, isArabic = isArabic, onFinish = onFinish)
    }
}
