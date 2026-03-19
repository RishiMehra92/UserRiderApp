package com.inride.client.presentation.adapters

import android.media.MediaPlayer
import android.os.Handler
import android.os.Looper
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.res.painterResource
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.inride.client.R
import com.inride.client.core.util.CustomWaveSeekBar
import com.inride.client.core.util.DateOperations
import com.inride.client.domain.models.chatscreen.SupportChatListModel
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsText
import org.json.JSONObject
import java.io.IOException

/**
 * Compose-based adapter for support chat messages with text, images, and audio.
 * Preserves all MediaPlayer and audio playback functionality.
 * Replaces the RecyclerView-based SupportChatAdapter.kt
 */
@Composable
fun SupportChatAdapter(
    messages: List<SupportChatListModel>,
    modifier: Modifier = Modifier
) {
    // Shared media player state
    val mediaPlayer = remember { mutableStateOf<MediaPlayer?>(null) }
    val playingIndex = remember { mutableIntStateOf(-1) }
    val waveformProgress = remember { mutableIntStateOf(0) }
    val dummyIntegerValue = remember { (0 until 100).map { (Math.random() * 100).toInt() as Integer } }
    val handler = remember { Handler(Looper.getMainLooper()) }
    val updateWaveform = remember { mutableStateOf<Runnable?>(null) }

    DisposableEffect(Unit) {
        onDispose {
            mediaPlayer.value?.release()
            mediaPlayer.value = null
            updateWaveform.value?.let { handler.removeCallbacks(it) }
        }
    }

    LazyColumn(modifier = modifier) {
        items(messages, key = { it.hashCode() }) { message ->
            val itemViewType = getMessageViewType(message)
            when (itemViewType) {
                1 -> SentTextMessage(message)
                2 -> ReceivedTextMessage(message)
                3, 5 -> SentImageOrAudioMessage(
                    message = message,
                    type = itemViewType,
                    dummyIntegerValue = dummyIntegerValue,
                    mediaPlayer = mediaPlayer,
                    playingIndex = playingIndex,
                    waveformProgress = waveformProgress,
                    handler = handler,
                    updateWaveform = updateWaveform,
                    messages = messages
                )
                4, 6 -> ReceivedImageOrAudioMessage(
                    message = message,
                    type = itemViewType,
                    dummyIntegerValue = dummyIntegerValue,
                    mediaPlayer = mediaPlayer,
                    playingIndex = playingIndex,
                    waveformProgress = waveformProgress,
                    handler = handler,
                    updateWaveform = updateWaveform,
                    messages = messages
                )
            }
        }
    }
}

@Composable
private fun SentTextMessage(message: SupportChatListModel) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.End
    ) {
        Column(
            modifier = Modifier
                .background(
                    color = InRideColors.BlueLight,
                    shape = RoundedCornerShape(12.dp)
                )
                .padding(12.dp),
            horizontalAlignment = Alignment.End
        ) {
            PoppinsText(
                text = message.message ?: "",
                color = InRideColors.White,
                fontSize = 14.sp
            )
            PoppinsText(
                text = message.createdAt?.takeIf { it.isNotBlank() }?.let {
                    DateOperations.parseChatDateChangeSupport(it)
                } ?: "now",
                color = InRideColors.White,
                fontSize = 10.sp,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@Composable
private fun ReceivedTextMessage(message: SupportChatListModel) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.Start
    ) {
        Column(
            modifier = Modifier
                .background(
                    color = InRideColors.GreyLight,
                    shape = RoundedCornerShape(12.dp)
                )
                .padding(12.dp),
            horizontalAlignment = Alignment.Start
        ) {
            PoppinsText(
                text = message.message ?: "",
                color = InRideColors.Black,
                fontSize = 14.sp
            )
            PoppinsText(
                text = message.createdAt?.takeIf { it.isNotBlank() && it != "now" }?.let {
                    DateOperations.parseChatDateChangeSupport(it)
                } ?: "now",
                color = InRideColors.Black,
                fontSize = 10.sp,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@Composable
private fun SentImageOrAudioMessage(
    message: SupportChatListModel,
    type: Int,
    dummyIntegerValue: List<Integer>,
    mediaPlayer: MutableState<MediaPlayer?>,
    playingIndex: MutableState<Int>,
    waveformProgress: MutableState<Int>,
    handler: Handler,
    updateWaveform: MutableState<Runnable?>,
    messages: List<SupportChatListModel>
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.End
    ) {
        Column(
            modifier = Modifier
                .background(
                    color = InRideColors.BlueLight,
                    shape = RoundedCornerShape(12.dp)
                )
                .padding(12.dp)
        ) {
            when (type) {
                3 -> {
                    // Image message
                    AsyncImage(
                        model = message.message,
                        contentDescription = "Sent image",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(200.dp)
                            .clip(RoundedCornerShape(8.dp))
                    )
                }
                else -> {
                    // Audio message (type 5)
                    AudioMessageContent(
                        message = message,
                        dummyIntegerValue = dummyIntegerValue,
                        mediaPlayer = mediaPlayer,
                        playingIndex = playingIndex,
                        waveformProgress = waveformProgress,
                        handler = handler,
                        updateWaveform = updateWaveform,
                        messages = messages,
                        isReceived = false
                    )
                }
            }
            PoppinsText(
                text = message.createdAt?.takeIf { it.isNotBlank() && it != "now" }?.let {
                    DateOperations.parseChatDateChangeSupport(it)
                } ?: "now",
                color = InRideColors.White,
                fontSize = 10.sp,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@Composable
private fun ReceivedImageOrAudioMessage(
    message: SupportChatListModel,
    type: Int,
    dummyIntegerValue: List<Integer>,
    mediaPlayer: MutableState<MediaPlayer?>,
    playingIndex: MutableState<Int>,
    waveformProgress: MutableState<Int>,
    handler: Handler,
    updateWaveform: MutableState<Runnable?>,
    messages: List<SupportChatListModel>
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.Start
    ) {
        Column(
            modifier = Modifier
                .background(
                    color = InRideColors.GreyLight,
                    shape = RoundedCornerShape(12.dp)
                )
                .padding(12.dp)
        ) {
            when (type) {
                4 -> {
                    // Image message
                    AsyncImage(
                        model = message.message,
                        contentDescription = "Received image",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(200.dp)
                            .clip(RoundedCornerShape(8.dp))
                    )
                }
                else -> {
                    // Audio message (type 6)
                    AudioMessageContent(
                        message = message,
                        dummyIntegerValue = dummyIntegerValue,
                        mediaPlayer = mediaPlayer,
                        playingIndex = playingIndex,
                        waveformProgress = waveformProgress,
                        handler = handler,
                        updateWaveform = updateWaveform,
                        messages = messages,
                        isReceived = true
                    )
                }
            }
            PoppinsText(
                text = message.createdAt?.takeIf { it.isNotBlank() && it != "now" }?.let {
                    DateOperations.parseChatDateChangeSupport(it)
                } ?: "now",
                color = InRideColors.Black,
                fontSize = 10.sp,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@Composable
private fun AudioMessageContent(
    message: SupportChatListModel,
    dummyIntegerValue: List<Integer>,
    mediaPlayer: MutableState<MediaPlayer?>,
    playingIndex: MutableState<Int>,
    waveformProgress: MutableState<Int>,
    handler: Handler,
    updateWaveform: MutableState<Runnable?>,
    messages: List<SupportChatListModel>,
    isReceived: Boolean
) {
    val isPlaying = remember { mutableStateOf(message.isPlay) }
    val duration = remember { mutableStateOf("") }
    val label = remember { mutableStateOf("") }

    // Parse chat details
    LaunchedEffect(message.chat_details) {
        message.chat_details?.let {
            try {
                val jsonObject = JSONObject(it)
                duration.value = jsonObject.getString("length")
                label.value = jsonObject.getString("label")
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        color = if (isReceived) InRideColors.GreyLight else InRideColors.BlueLight,
                        shape = RoundedCornerShape(50)
                    )
                    .clickable {
                        if (isPlaying.value) {
                            // Pause audio
                            messages.forEach { it.isPlay = false }
                            waveformProgress.value = 0
                            pauseAudio(mediaPlayer)
                            isPlaying.value = false
                        } else {
                            // Play audio
                            messages.forEach { it.isPlay = false }
                            message.isPlay = true
                            playAudio(
                                filePath = message.message ?: "",
                                mediaPlayer = mediaPlayer,
                                handler = handler,
                                updateWaveform = updateWaveform,
                                dummyIntegerValue = dummyIntegerValue,
                                waveformProgress = waveformProgress
                            )
                            isPlaying.value = true
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = if (isPlaying.value) R.drawable.pause_black else R.drawable.play_black),
                    contentDescription = if (isPlaying.value) "Pause" else "Play",
                    tint = if (isReceived) InRideColors.Black else InRideColors.White,
                    modifier = Modifier.size(24.dp)
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(8.dp)
            ) {
                if (label.value.isNotEmpty()) {
                    PoppinsText(
                        text = label.value,
                        fontSize = 12.sp,
                        color = if (isReceived) InRideColors.Black else InRideColors.White
                    )
                }
                if (duration.value.isNotEmpty()) {
                    PoppinsText(
                        text = duration.value,
                        fontSize = 10.sp,
                        color = if (isReceived) InRideColors.GreyIcon else InRideColors.GreyLight
                    )
                }
            }
        }

        // Waveform visualization (simplified progress bar representation)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .background(
                    color = if (isReceived) InRideColors.GreyLight else InRideColors.BlueLight.copy(alpha = 0.3f),
                    shape = RoundedCornerShape(2.dp)
                )
                .padding(horizontal = 8.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction = waveformProgress.value / 100f)
                    .height(4.dp)
                    .background(
                        color = if (isReceived) InRideColors.Black else InRideColors.White,
                        shape = RoundedCornerShape(2.dp)
                    )
            )
        }
    }
}

private fun playAudio(
    filePath: String,
    mediaPlayer: MutableState<MediaPlayer?>,
    handler: Handler,
    updateWaveform: MutableState<Runnable?>,
    dummyIntegerValue: List<Integer>,
    waveformProgress: MutableState<Int>
) {
    mediaPlayer.value?.release()
    mediaPlayer.value = MediaPlayer().apply {
        try {
            setDataSource(filePath)
            prepare()
            start()
            updateWaveformProgress(
                this,
                handler,
                updateWaveform,
                dummyIntegerValue,
                waveformProgress
            )
            setOnCompletionListener {
                stopAudio(
                    mediaPlayer = mediaPlayer,
                    handler = handler,
                    updateWaveform = updateWaveform,
                    waveformProgress = waveformProgress
                )
            }
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }
}

private fun updateWaveformProgress(
    mediaPlayer: MediaPlayer,
    handler: Handler,
    updateWaveform: MutableState<Runnable?>,
    dummyIntegerValue: List<Integer>,
    waveformProgress: MutableState<Int>
) {
    val runnable = object : Runnable {
        override fun run() {
            if (mediaPlayer.isPlaying) {
                val duration = mediaPlayer.duration
                val current = mediaPlayer.currentPosition
                val totalBars = dummyIntegerValue.size
                val progressIndex = ((current.toFloat() / duration) * totalBars).toInt()
                waveformProgress.value = progressIndex
                handler.postDelayed(this, 100)
            }
        }
    }
    updateWaveform.value = runnable
    handler.post(runnable)
}

private fun pauseAudio(mediaPlayer: MutableState<MediaPlayer?>) {
    mediaPlayer.value?.takeIf { it.isPlaying }?.apply {
        pause()
    }
}

private fun stopAudio(
    mediaPlayer: MutableState<MediaPlayer?>,
    handler: Handler,
    updateWaveform: MutableState<Runnable?>,
    waveformProgress: MutableState<Int>
) {
    mediaPlayer.value?.apply {
        stop()
        release()
    }
    mediaPlayer.value = null
    updateWaveform.value?.let { handler.removeCallbacks(it) }
    waveformProgress.value = 0
}

private fun getMessageViewType(message: SupportChatListModel): Int {
    return when {
        message.senderType == 2 && message.messageType == 1 -> 1  // Sent text
        message.senderType == 1 && message.messageType == 1 -> 2  // Received text
        message.senderType == 2 && message.messageType == 2 -> 3  // Sent image
        message.senderType == 1 && message.messageType == 2 -> 4  // Received image
        message.senderType == 2 && message.messageType == 3 -> 5  // Sent audio
        message.senderType == 1 && message.messageType == 3 -> 6  // Received audio
        else -> 2
    }
}
