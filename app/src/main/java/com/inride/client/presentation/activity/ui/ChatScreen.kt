package com.inride.client.presentation.activity.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors

private val poppinsRegular = FontFamily(Font(R.font.poppins_regular))
private val poppinsMedium = FontFamily(Font(R.font.poppins_medium))

// ── UI State ──

data class ChatUiState(
    val messages: List<ChatMessageUi> = emptyList(),
    val quickMessages: List<String> = emptyList(),
    val userName: String = "",
    val vehicleDetail: String = "",
    val userImage: String? = null,
    val messageText: String = "",
    val currentUserId: Int = 0
)

data class ChatMessageUi(
    val id: Int,
    val message: String,
    val senderId: Int,
    val receiverId: Int,
    val createdAt: String,
    val isPending: Boolean = false
)

// ── Main Screen ──

@Composable
fun ChatScreen(
    state: ChatUiState,
    onBackClick: () -> Unit,
    onMessageTextChanged: (String) -> Unit,
    onSendClick: () -> Unit,
    onQuickMessageClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val focusRequester = remember { FocusRequester() }

    // Auto-open keyboard
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(300)
        focusRequester.requestFocus()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
            .imePadding()
    ) {
        // ── Toolbar ──
        ChatToolbar(
            userName = state.userName,
            vehicleDetail = state.vehicleDetail,
            userImage = state.userImage,
            onBackClick = onBackClick
        )

        // Shadow divider
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .shadow(3.dp)
        )

        // ── Chat Messages ──
        val listState = rememberLazyListState()

        LaunchedEffect(state.messages.size) {
            if (state.messages.isNotEmpty()) {
                listState.animateScrollToItem(0)
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .background(InRideColors.White),
            reverseLayout = true,
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(state.messages, key = { it.id }) { msg ->
                val isSentByMe = msg.senderId == state.currentUserId
                ChatBubble(message = msg.message, isSentByMe = isSentByMe, isPending = msg.isPending)
            }
        }

        // ── Quick messages + instruction ──
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(10.dp)
        ) {
            Text(
                text = stringResource(R.string.start_ur_convo) + state.userName,
                fontSize = 14.sp,
                fontFamily = poppinsRegular,
                color = Color(0xFF9E9E9E)
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(state.quickMessages) { msg ->
                    QuickMessageChip(text = msg, onClick = { onQuickMessageClick(msg) })
                }
            }
        }

        // ── Message Input ──
        MessageInputBar(
            text = state.messageText,
            onTextChanged = onMessageTextChanged,
            onSendClick = onSendClick,
            isRtl = isRtl,
            focusRequester = focusRequester
        )
    }
}

// ── Toolbar ──

@Composable
private fun ChatToolbar(
    userName: String,
    vehicleDetail: String,
    userImage: String?,
    onBackClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
            .background(Color.White),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
        if (isRtl) {
            android.util.Log.i("RTL_DEBUG", "toolbar_arrow_mirrored")
        }
        val backIcon = R.drawable.ic_back_black_new
        IconButton(onClick = onBackClick) {
            Icon(
                painter = painterResource(backIcon),
                contentDescription = "Back",
                modifier = Modifier.size(20.dp)
            )
        }

        AsyncImage(
            model = userImage,
            contentDescription = "Profile",
            modifier = Modifier
                .size(45.dp)
                .clip(CircleShape),
            contentScale = ContentScale.Crop,
            error = painterResource(R.drawable.ic_profile),
            placeholder = painterResource(R.drawable.ic_profile)
        )

        Spacer(modifier = Modifier.width(8.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = userName,
                fontSize = 18.sp,
                fontFamily = poppinsMedium,
                color = Color.Black,
                maxLines = 1
            )
            Text(
                text = vehicleDetail,
                fontSize = 14.sp,
                fontFamily = poppinsRegular,
                color = Color(0xFF9E9E9E),
                maxLines = 1
            )
        }
    }
}

// ── Chat Bubble ──

@Composable
private fun ChatBubble(message: String, isSentByMe: Boolean, isPending: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isSentByMe) Arrangement.End else Arrangement.Start
    ) {
        Column(horizontalAlignment = if (isSentByMe) Alignment.End else Alignment.Start) {
            Box(
                modifier = Modifier
                    .widthIn(max = 280.dp)
                    .clip(
                        RoundedCornerShape(
                            topStart = 12.dp,
                            topEnd = 12.dp,
                            bottomStart = if (isSentByMe) 12.dp else 2.dp,
                            bottomEnd = if (isSentByMe) 2.dp else 12.dp
                        )
                    )
                    .background(if (isSentByMe) InRideColors.DarkBlue else Color(0xFFE8E8E8))
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Text(
                    text = message,
                    fontSize = 15.sp,
                    fontFamily = poppinsRegular,
                    color = if (isSentByMe) Color.White else Color.Black
                )
            }
            if (isSentByMe) {
                Text(
                    text = if (isPending) "Sending..." else "Sent",
                    fontSize = 10.sp,
                    fontFamily = poppinsRegular,
                    color = Color.Gray,
                    modifier = Modifier.padding(top = 2.dp, end = 4.dp)
                )
            }
        }
    }
}

// ── Quick Message Chip ──

@Composable
private fun QuickMessageChip(text: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xFFF0F0F0))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(
            text = text,
            fontSize = 14.sp,
            fontFamily = poppinsRegular,
            color = Color.Black
        )
    }
}

// ── Message Input Bar ──

@Composable
private fun MessageInputBar(
    text: String,
    onTextChanged: (String) -> Unit,
    onSendClick: () -> Unit,
    isRtl: Boolean,
    focusRequester: FocusRequester
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
            .background(Color.White),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BasicTextField(
            value = text,
            onValueChange = onTextChanged,
            modifier = Modifier
                .weight(1f)
                .padding(start = 15.dp, end = 8.dp)
                .focusRequester(focusRequester),
            textStyle = TextStyle(
                fontSize = 18.sp,
                fontFamily = poppinsRegular,
                color = Color.Black
            ),
            singleLine = false,
            decorationBox = { innerTextField ->
                Box(contentAlignment = Alignment.CenterStart) {
                    if (text.isEmpty()) {
                        Text(
                            text = stringResource(R.string.type_your_message),
                            fontSize = 18.sp,
                            fontFamily = poppinsRegular,
                            color = Color(0xFF9E9E9E)
                        )
                    }
                    innerTextField()
                }
            }
        )

        IconButton(onClick = onSendClick, modifier = Modifier.size(50.dp)) {
            Icon(
                painter = painterResource(R.drawable.ic_send_icon),
                contentDescription = "Send",
                modifier = Modifier
                    .size(30.dp)
                    .graphicsLayer {
                        if (isRtl) {
                            rotationY = 180f
                        }
                    },
                tint = Color.Unspecified
            )
        }
    }
}
