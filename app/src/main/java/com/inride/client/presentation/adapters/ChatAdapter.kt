package com.inride.client.presentation.adapters

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.core.common.Preferences
import com.inride.client.core.util.DateOperations
import com.inride.client.domain.models.chatscreen.ChatListModel
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.components.PoppinsText

@Composable
fun ChatList(
    messages: MutableList<ChatListModel?>,
    context: Context,
    customerName: String? = null
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .background(InRideColors.White)
    ) {
        items(
            items = messages,
            key = { it?.chatMessageId ?: System.currentTimeMillis() }
        ) { message ->
            if (message != null) {
                ChatMessageItem(
                    message = message,
                    context = context,
                    isSent = message.senderId.toString() == Preferences.get(context, Preferences.KEY_USER_ID),
                    customerName = customerName
                )
            }
        }
    }
}

@Composable
fun ChatMessageItem(
    message: ChatListModel,
    context: Context,
    isSent: Boolean,
    customerName: String? = null
) {
    val time = DateOperations.parseChatDateChange(message.createdAt ?: "")

    if (isSent) {
        SentChatBubble(
            text = message.message ?: "",
            time = time
        )
    } else {
        ReceivedChatBubble(
            text = message.message ?: "",
            time = time,
            senderName = customerName
        )
    }
}

@Composable
fun SentChatBubble(
    text: String,
    time: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp, horizontal = 8.dp),
        horizontalArrangement = Arrangement.End
    ) {
        Column(
            horizontalAlignment = Alignment.End
        ) {
            Box(
                modifier = Modifier
                    .wrapContentWidth()
                    .background(
                        color = InRideColors.BlueLight,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .padding(12.dp)
            ) {
                PoppinsText(
                    text = text,
                    fontSize = 14.sp,
                    color = InRideColors.White
                )
            }
            PoppinsText(
                text = time,
                fontSize = 11.sp,
                color = InRideColors.GreyText,
                modifier = Modifier.padding(top = 4.dp, end = 4.dp)
            )
        }
    }
}

@Composable
fun ReceivedChatBubble(
    text: String,
    time: String,
    senderName: String? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp, horizontal = 8.dp),
        horizontalArrangement = Arrangement.Start
    ) {
        Column(
            horizontalAlignment = Alignment.Start
        ) {
            if (!senderName.isNullOrEmpty()) {
                PoppinsText(
                    text = senderName,
                    fontSize = 12.sp,
                    color = InRideColors.GreyText,
                    modifier = Modifier.padding(bottom = 4.dp, start = 4.dp)
                )
            }
            Box(
                modifier = Modifier
                    .wrapContentWidth()
                    .background(
                        color = InRideColors.GreyLight,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .padding(12.dp)
            ) {
                PoppinsText(
                    text = text,
                    fontSize = 14.sp,
                    color = InRideColors.Black
                )
            }
            PoppinsText(
                text = time,
                fontSize = 11.sp,
                color = InRideColors.GreyText,
                modifier = Modifier.padding(top = 4.dp, start = 4.dp)
            )
        }
    }
}
