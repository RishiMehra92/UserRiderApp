package com.inride.client.presentation.supportchat.ui

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.inride.client.domain.models.chatscreen.SupportChatListModel
import com.inride.client.R
import com.inride.client.presentation.components.InRideToolbar
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsFamily
import com.inride.client.presentation.components.PoppinsText
import com.inride.client.presentation.theme.noRippleClickable
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalSoftwareKeyboardController

// ─────────────────────────────────────────────────────────────
// UI State
// ─────────────────────────────────────────────────────────────

data class SupportChatUiState(
    val title: String = "",
    val messages: List<SupportChatListModel> = emptyList(),
    val messageText: String = "",
    val isRecording: Boolean = false,
    val showRecordingPanel: Boolean = false,
    val recordingTime: String = "00:00",
    val ticketStatus: Int = 0, // -1=new, 0=open, 1=closed
    val isLoading: Boolean = false
)

// ─────────────────────────────────────────────────────────────
// Main Chat Screen
// ─────────────────────────────────────────────────────────────

@Composable
fun SupportChatScreen(
    uiState: SupportChatUiState,
    onBackClick: () -> Unit,
    onSendClick: () -> Unit,
    onAttachmentClick: () -> Unit,
    onDeleteRecording: () -> Unit,
    onMessageChange: (String) -> Unit,
    onRecordStart: () -> Unit,
    onRecordStop: () -> Unit,
    onImageClick: (String) -> Unit = {}
) {
    val listState = rememberLazyListState()

    // Scroll to bottom when messages change
    LaunchedEffect(uiState.messages.size) {
        if (uiState.messages.isNotEmpty()) {
            listState.animateScrollToItem(0)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .navigationBarsPadding()
            .statusBarsPadding()
            .imePadding()
    ) {
        // ─── Top Bar ───
        ChatTopBar(
            title = uiState.title,
            onBackClick = onBackClick
        )

        // ─── Chat Messages or Shimmer ───
        // Show shimmer only on initial load (no messages yet)
        if (uiState.isLoading && uiState.messages.isEmpty()) {
            ChatShimmerView(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            )
        } else {
            LazyColumn(
                state = listState,
                reverseLayout = true,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.Top
            ) {
                items(
                    items = uiState.messages,
                    key = { message ->
                        if (message.id != null && message.id != 0) {
                            message.id!!
                        } else {
                            "${message.message}_${message.createdAt}_${message.hashCode()}"
                        }
                    }
                ) { message ->
                    ChatMessageItem(
                        message = message,
                        onImageClick = onImageClick
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                }
            }
        }

        // ─── Bottom Input Area ───
        if (uiState.ticketStatus != 1) {
            ChatInputBar(
                messageText = uiState.messageText,
                showRecordingPanel = uiState.showRecordingPanel,
                recordingTime = uiState.recordingTime,
                onMessageChange = onMessageChange,
                onSendClick = onSendClick,
                onAttachmentClick = onAttachmentClick,
                onDeleteRecording = onDeleteRecording,
                onRecordStart = onRecordStart,
                onRecordStop = onRecordStop
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────
// Top Bar
// ─────────────────────────────────────────────────────────────

@Composable
private fun ChatTopBar(
    title: String,
    onBackClick: () -> Unit
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
            .background(Color.White)
            .noRippleClickable { onBackClick() }
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        // Back button
        Image(
            painter = painterResource(R.drawable.ic_back_black_new),
            contentDescription = "Back",
            modifier = Modifier
                .size(20.dp)
        )

        Spacer(modifier = Modifier.width(12.dp))

        // Profile icon
        Image(
            painter = painterResource(R.drawable.chat),
            contentDescription = "InRide",
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
        )

        Spacer(modifier = Modifier.width(10.dp))

        Column {
            PoppinsText(
                text = title,
                fontWeight = FontWeight.SemiBold,
                fontSize = 20.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            PoppinsText(
                text = "Last active",
                fontSize = 11.sp,
                color = InRideColors.GreyText
            )
        }
    }

    // Divider
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(InRideColors.GreyLight)
    )
}

// ─────────────────────────────────────────────────────────────
// Chat Message Item
// ─────────────────────────────────────────────────────────────

@Composable
private fun ChatMessageItem(
    message: SupportChatListModel,
    onImageClick: (String) -> Unit
) {
    val isSent = message.senderType == 2

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isSent) Arrangement.End else Arrangement.Start
    ) {
        when (message.messageType) {
            1 -> TextBubble(message = message, isSent = isSent)
            2 -> ImageBubble(message = message, isSent = isSent, onImageClick = onImageClick)
            3 -> AudioBubble(message = message, isSent = isSent)
            else -> TextBubble(message = message, isSent = isSent)
        }
    }
}

// ─────────────────────────────────────────────────────────────
// Text Bubble
// ─────────────────────────────────────────────────────────────

@Composable
private fun TextBubble(
    message: SupportChatListModel,
    isSent: Boolean
) {
    val screenWidth = LocalConfiguration.current.screenWidthDp.dp
    val bubbleColor = if (isSent) InRideColors.DarkBlue else InRideColors.GreyLight
    val textColor = if (isSent) Color.White else InRideColors.Black
    val timeColor = if (isSent) Color.White.copy(alpha = 0.7f) else InRideColors.GreyText

    val shape = if (isSent) {
        RoundedCornerShape(16.dp, 16.dp, 4.dp, 16.dp)
    } else {
        RoundedCornerShape(16.dp, 16.dp, 16.dp, 4.dp)
    }

    Column(
        modifier = Modifier
            .widthIn(max = screenWidth * 0.75f)
            .background(color = bubbleColor, shape = shape)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        horizontalAlignment = if (isSent) Alignment.End else Alignment.Start
    ) {
        PoppinsText(
            text = message.message.orEmpty(),
            fontSize = 14.sp,
            color = textColor
        )
        if (!message.createdAt.isNullOrEmpty()) {
            PoppinsText(
                text = formatChatTime(message.createdAt),
                fontSize = 10.sp,
                color = timeColor,
                modifier = Modifier.padding(top = 2.dp)
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────
// Image Bubble
// ─────────────────────────────────────────────────────────────

@Composable
private fun ImageBubble(
    message: SupportChatListModel,
    isSent: Boolean,
    onImageClick: (String) -> Unit
) {
    val screenWidth = LocalConfiguration.current.screenWidthDp.dp
    val bubbleColor = if (isSent) InRideColors.DarkBlue else InRideColors.GreyLight
    val timeColor = if (isSent) Color.White.copy(alpha = 0.7f) else InRideColors.GreyText

    val shape = if (isSent) {
        RoundedCornerShape(16.dp, 16.dp, 4.dp, 16.dp)
    } else {
        RoundedCornerShape(16.dp, 16.dp, 16.dp, 4.dp)
    }

    Column(
        modifier = Modifier
            .widthIn(max = screenWidth * 0.75f)
            .background(color = bubbleColor, shape = shape)
            .padding(4.dp),
        horizontalAlignment = if (isSent) Alignment.End else Alignment.Start
    ) {
        AsyncImage(
            model = message.message,
            contentDescription = "Image",
            modifier = Modifier
                .size(200.dp)
                .clip(RoundedCornerShape(12.dp))
                .clickable { onImageClick(message.message.orEmpty()) },
            contentScale = ContentScale.Crop
        )
        if (!message.createdAt.isNullOrEmpty()) {
            PoppinsText(
                text = formatChatTime(message.createdAt),
                fontSize = 10.sp,
                color = timeColor,
                modifier = Modifier.padding(top = 4.dp, end = 4.dp)
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────
// Audio Bubble
// ─────────────────────────────────────────────────────────────

@Composable
private fun AudioBubble(
    message: SupportChatListModel,
    isSent: Boolean
) {
    val screenWidth = LocalConfiguration.current.screenWidthDp.dp
    val bubbleColor = if (isSent) InRideColors.DarkBlue else InRideColors.GreyLight
    val textColor = if (isSent) Color.White else InRideColors.Black
    val timeColor = if (isSent) Color.White.copy(alpha = 0.7f) else InRideColors.GreyText

    val shape = if (isSent) {
        RoundedCornerShape(16.dp, 16.dp, 4.dp, 16.dp)
    } else {
        RoundedCornerShape(16.dp, 16.dp, 16.dp, 4.dp)
    }

    // Parse chat_details for duration if available
    val durationText = try {
        val details = org.json.JSONObject(message.chat_details ?: "{}")
        details.optString("length", "")
    } catch (_: Exception) { "" }

    Column(
        modifier = Modifier
            .widthIn(max = screenWidth * 0.75f)
            .background(color = bubbleColor, shape = shape)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        horizontalAlignment = if (isSent) Alignment.End else Alignment.Start
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(R.drawable.mic_blue),
                contentDescription = "Audio",
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                PoppinsText(
                    text = stringResource(R.string.voice_message_sent),
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    color = textColor
                )
                if (durationText.isNotEmpty()) {
                    PoppinsText(
                        text = durationText,
                        fontSize = 11.sp,
                        color = timeColor
                    )
                }
            }
        }
        if (!message.createdAt.isNullOrEmpty()) {
            PoppinsText(
                text = formatChatTime(message.createdAt),
                fontSize = 10.sp,
                color = timeColor,
                modifier = Modifier.padding(top = 2.dp)
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────
// Bottom Input Bar
// ─────────────────────────────────────────────────────────────

@Composable
private fun ChatInputBar(
    messageText: String,
    showRecordingPanel: Boolean,
    recordingTime: String,
    onMessageChange: (String) -> Unit,
    onSendClick: () -> Unit,
    onAttachmentClick: () -> Unit,
    onDeleteRecording: () -> Unit,
    onRecordStart: () -> Unit,
    onRecordStop: () -> Unit
) {
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
        keyboardController?.show()
    }

    // Divider
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(InRideColors.GreyLight)
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Attachment
        Image(
            painter = painterResource(R.drawable.attachment),
            contentDescription = "Attach",
            modifier = Modifier
                .size(32.dp)
                .clickable { onAttachmentClick() }
        )

        Spacer(modifier = Modifier.width(6.dp))

        if (showRecordingPanel) {
            // Recording panel
            RecordingPanel(
                recordingTime = recordingTime,
                onDeleteRecording = onDeleteRecording,
                modifier = Modifier.weight(1f)
            )
        } else {
            // Text input
            Box(
                modifier = Modifier
                    .weight(1f)
                    .background(
                        color = InRideColors.GreyLight,
                        shape = RoundedCornerShape(24.dp)
                    )
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                if (messageText.isEmpty()) {
                    PoppinsText(
                        text = stringResource(R.string.type_your_message_here),
                        fontSize = 14.sp,
                        color = InRideColors.GreyText
                    )
                }
                BasicTextField(
                    value = messageText,
                    onValueChange = onMessageChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester),
                    textStyle = TextStyle(
                        fontFamily = PoppinsFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 14.sp,
                        color = InRideColors.Black
                    ),
                    cursorBrush = SolidColor(InRideColors.DarkBlue),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    singleLine = false,
                    maxLines = 4
                )
            }
        }

        Spacer(modifier = Modifier.width(6.dp))

        // Send or Record button
        if (messageText.isNotEmpty() || showRecordingPanel) {
            val layoutDirection = LocalLayoutDirection.current
            Image(
                painter = painterResource(R.drawable.ic_send_icon),
                contentDescription = "Send",
                modifier = Modifier
                    .size(40.dp)
                    .graphicsLayer {
                        if (layoutDirection == LayoutDirection.Rtl) {
                            rotationY = 180f
                        }
                    }
                    .clickable { onSendClick() }
            )
        } else {
            // Record button (hold to record)
            Image(
                painter = painterResource(R.drawable.mic_blue),
                contentDescription = "Record",
                modifier = Modifier
                    .size(40.dp)
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onPress = {
                                onRecordStart()
                                tryAwaitRelease()
                                onRecordStop()
                            }
                        )
                    }
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────
// Recording Panel
// ─────────────────────────────────────────────────────────────

@Composable
private fun RecordingPanel(
    recordingTime: String,
    onDeleteRecording: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "blink")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(500),
            repeatMode = RepeatMode.Reverse
        ),
        label = "blinkAlpha"
    )

    Row(
        modifier = modifier
            .background(
                color = InRideColors.GreyLight,
                shape = RoundedCornerShape(24.dp)
            )
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Blinking red dot
        Box(
            modifier = Modifier
                .size(10.dp)
                .alpha(alpha)
                .background(color = InRideColors.Red, shape = CircleShape)
        )

        Spacer(modifier = Modifier.width(8.dp))

        // Timer
        PoppinsText(
            text = recordingTime,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.weight(1f))

        // Delete recording
        Image(
            painter = painterResource(R.drawable.delete),
            contentDescription = "Delete recording",
            modifier = Modifier
                .size(24.dp)
                .clickable { onDeleteRecording() }
        )
    }
}

// ─────────────────────────────────────────────────────────────
// Utility: Format chat timestamp
// ─────────────────────────────────────────────────────────────

private fun formatChatTime(createdAt: String?): String {
    if (createdAt.isNullOrEmpty()) return ""
    if (createdAt == "now") {
        return try {
            val outFormat = java.text.SimpleDateFormat("d MMM yyyy h:mma", java.util.Locale.ENGLISH)
            outFormat.format(java.util.Date())
        } catch (_: Exception) {
            "Now"
        }
    }
    val formats = listOf(
        "yyyy-MM-dd HH:mm:ss",
        "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
        "yyyy-MM-dd'T'HH:mm:ss'Z'",
        "yyyy-MM-dd'T'HH:mm:ss.SSS",
        "yyyy-MM-dd'T'HH:mm:ss"
    )
    var parsedDate: java.util.Date? = null
    for (fmt in formats) {
        try {
            val sdf = java.text.SimpleDateFormat(fmt, java.util.Locale.ENGLISH)
            if (fmt.contains("'Z'")) {
                sdf.timeZone = java.util.TimeZone.getTimeZone("UTC")
            }
            parsedDate = sdf.parse(createdAt)
            if (parsedDate != null) break
        } catch (_: Exception) {}
    }
    if (parsedDate == null) return createdAt
    return try {
        val outFormat = java.text.SimpleDateFormat("d MMM yyyy h:mma", java.util.Locale.ENGLISH)
        outFormat.format(parsedDate)
    } catch (_: Exception) {
        createdAt
    }
}

// ─────────────────────────────────────────────────────────────
// Chat Shimmer Loading View
// ─────────────────────────────────────────────────────────────

@Composable
private fun ChatShimmerView(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "chatShimmer")
    val translateAnim by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200),
            repeatMode = RepeatMode.Restart
        ),
        label = "chatShimmer"
    )
    val shimmerBrush = Brush.linearGradient(
        colors = listOf(
            Color(0xFFE0E0E0),
            Color(0xFFF5F5F5),
            Color(0xFFE0E0E0)
        ),
        start = Offset(translateAnim - 200f, 0f),
        end = Offset(translateAnim + 200f, 0f)
    )

    // Alternating left/right bubble placeholders
    data class BubbleSpec(val isSent: Boolean, val widthFraction: Float, val height: Int)
    val bubbles = listOf(
        BubbleSpec(isSent = false, widthFraction = 0.55f, height = 42),
        BubbleSpec(isSent = true, widthFraction = 0.65f, height = 50),
        BubbleSpec(isSent = false, widthFraction = 0.45f, height = 36),
        BubbleSpec(isSent = true, widthFraction = 0.50f, height = 42),
        BubbleSpec(isSent = false, widthFraction = 0.60f, height = 56),
        BubbleSpec(isSent = true, widthFraction = 0.40f, height = 36),
        BubbleSpec(isSent = false, widthFraction = 0.50f, height = 42),
        BubbleSpec(isSent = true, widthFraction = 0.55f, height = 50)
    )

    Column(
        modifier = modifier.padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        bubbles.forEach { spec ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = if (spec.isSent) Arrangement.End else Arrangement.Start
            ) {
                val shape = if (spec.isSent) {
                    RoundedCornerShape(16.dp, 16.dp, 4.dp, 16.dp)
                } else {
                    RoundedCornerShape(16.dp, 16.dp, 16.dp, 4.dp)
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth(spec.widthFraction)
                        .height(spec.height.dp)
                        .clip(shape)
                        .background(shimmerBrush)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
