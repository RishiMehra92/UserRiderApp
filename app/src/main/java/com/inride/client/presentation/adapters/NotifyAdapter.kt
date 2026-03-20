package com.inride.client.presentation.adapters

import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.inride.client.presentation.activity.NotificationImageActivityNew
import com.inride.client.data.remote.response.notification.Datum
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsText

/**
 * Compose-based adapter for displaying individual notification items.
 * Replaces the RecyclerView-based NotifyAdapter.
 */
class NotifyAdapter(
    private val context: Context
) {
    private val notificationList: MutableState<ArrayList<Datum>> = mutableStateOf(ArrayList())
    private var totalRides: Int = 0

    fun setNotifications(notifications: ArrayList<Datum>, totalRidesCount: Int) {
        notificationList.value = notifications
        totalRides = totalRidesCount
    }

    @Composable
    fun NotificationsList() {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .background(InRideColors.White)
        ) {
            items(notificationList.value, key = { it.postId ?: it.title }) { notification ->
                NotificationItem(notification = notification)
            }
        }
    }

    @Composable
    private fun NotificationItem(notification: Datum) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .clickable {
                    launchNotificationDetails(notification)
                },
            shape = RoundedCornerShape(8.dp),
            colors = CardDefaults.cardColors(
                containerColor = InRideColors.White
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                // Notification Title
                PoppinsText(
                    text = notification.title ?: "",
                    color = InRideColors.Black,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                )

                // Notification Image (if available)
                if (!notification.image.isNullOrEmpty()) {
                    AsyncImage(
                        model = notification.image,
                        contentDescription = notification.title,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                            .padding(bottom = 8.dp),
                        contentScale = ContentScale.Crop
                    )
                }

                // Notification Description with Read More/Less
                NotificationDescription(
                    notification = notification,
                    onReadMoreClick = { launchNotificationDetails(notification) }
                )
            }
        }
    }

    @Composable
    private fun NotificationDescription(
        notification: Datum,
        onReadMoreClick: () -> Unit
    ) {
        val isExpanded = mutableStateOf(notification.isExpanded)

        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            PoppinsText(
                text = notification.message ?: "",
                color = InRideColors.Black,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                maxLines = if (isExpanded.value) Int.MAX_VALUE else 2,
                overflow = TextOverflow.Ellipsis
            )

            Log.i("NotificationAdapter", "Description: ${notification.message}")
            Log.i("NotificationAdapter", "Title: ${notification.title}")

            // Show Read More/Less only if text is truncated
            val lineCount = if (isExpanded.value) Int.MAX_VALUE else 2
            if (lineCount == 2) {
                TextButton(
                    onClick = {
                        isExpanded.value = !isExpanded.value
                        notification.isExpanded = !notification.isExpanded
                        onReadMoreClick()
                    },
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    PoppinsText(
                        text = if (isExpanded.value) "Read Less" else "Read More",
                        color = InRideColors.DarkBlue
                    )
                }
            }
        }
    }

    private fun launchNotificationDetails(notification: Datum) {
        val imageUrl = if (!notification.image.isNullOrEmpty()) notification.notification_image else ""
        Intent(context, NotificationImageActivityNew::class.java).apply {
            putExtra("imageUrl", imageUrl)
            putExtra("title", notification.title)
            putExtra("desc", notification.message)
            context.startActivity(this)
        }
    }

    interface Callback {
        fun onShowMoreClick()
    }
}
