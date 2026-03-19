package com.inride.client.presentation.adapters

import android.content.Context
import android.os.Handler
import android.os.Looper
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.inride.client.data.remote.response.notification.Datum
import com.inride.client.data.remote.response.notification.Push
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsText

/**
 * Compose-based nested adapter for grouping notifications by date heading.
 * Replaces the RecyclerView-based NotificationHeadingAdapter.
 */
class NotificationHeadingAdapter(
    private val context: Context
) {
    private val rideHistoryItems: MutableState<ArrayList<Push>> = mutableStateOf(ArrayList())
    private var totalRides: Int = 0
    private var myNotificationAdapter: NotifyAdapter? = null

    fun setList(slots: ArrayList<Push>, totalRidesCount: Int) {
        totalRides = totalRidesCount

        val currentItems = rideHistoryItems.value
        if (currentItems.isNotEmpty()) {
            val lastKey = currentItems.last().key
            slots.forEach { newPush ->
                if (newPush.key == lastKey) {
                    currentItems.last().data?.add(newPush.data as Datum)
                } else {
                    currentItems.add(newPush)
                }
            }
        } else {
            currentItems.addAll(slots)
        }

        Handler(Looper.getMainLooper()).postDelayed({
            rideHistoryItems.value = currentItems
        }, 600)
    }

    fun addItems(slots: ArrayList<Push>) {
        setList(slots, totalRides)
    }

    @Composable
    fun NotificationHeadingList() {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .background(InRideColors.White)
        ) {
            items(rideHistoryItems.value, key = { it.key ?: it.data.hashCode() }) { push ->
                NotificationHeadingItem(
                    push = push,
                    totalRides = totalRides
                )
            }
        }
    }

    @Composable
    private fun NotificationHeadingItem(
        push: Push,
        totalRides: Int
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(InRideColors.White)
        ) {
            // Date/Time Heading
            PoppinsText(
                text = push.key ?: "",
                color = InRideColors.Black,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
            )

            // Nested Notification Items
            if (myNotificationAdapter == null) {
                myNotificationAdapter = NotifyAdapter(context)
            }
            myNotificationAdapter?.setNotifications(push.data as? ArrayList<Datum> ?: ArrayList(), totalRides)
            myNotificationAdapter?.NotificationsList()
        }
    }
}
