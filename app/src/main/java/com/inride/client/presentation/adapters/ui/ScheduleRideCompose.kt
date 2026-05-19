package com.inride.client.presentation.adapters.ui

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.R
import com.inride.client.presentation.ridehistory.UpcomingRide
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.components.PoppinsText

class ScheduleRideCompose(
    private val context: Context
) {
    private var items: List<UpcomingRide> = emptyList()
    private var callback: ScheduleRideCallback? = null

    fun setItems(items: List<UpcomingRide>, callback: ScheduleRideCallback) {
        this.items = items
        this.callback = callback
    }

    @Composable
    fun ScheduleRideList() {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(InRideColors.White)
        ) {
            items.forEach { item ->
                ScheduleRideItem(item)
            }
        }
    }

    @Composable
    private fun ScheduleRideItem(item: UpcomingRide) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    val position = items.indexOf(item)
                    callback?.onItemClick(position, item)
                }
                .background(InRideColors.White)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Schedule icon
                Icon(
                    painter = painterResource(id = R.drawable.ic_schedule_new),
                    contentDescription = null,
                    tint = InRideColors.Black,
                    modifier = Modifier.size(30.dp)
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 10.dp)
                ) {
                    PoppinsText(
                        text = item.pickUpAddress ?: "",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Normal,
                        color = InRideColors.Black,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    PoppinsText(
                        text = item.pickUpTime?.let { "\u200E$it" } ?: "",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Normal,
                        color = Color(0xFF8E8D99),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 5.dp)
                    )
                }

                // Status and Amount
                Column(
                    modifier = Modifier.padding(end = 20.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    PoppinsText(
                        text = item.status_text ?: "",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Normal,
                        color = Color(0xFF8E8D99)
                    )

                    PoppinsText(
                        text = item.fare.toString(),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = InRideColors.Black,
                        modifier = Modifier.padding(top = 5.dp)
                    )
                }
            }

            // Divider
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .padding(horizontal = 25.dp)
                    .background(Color(0xFFD9D9D9))
            )
        }
    }

    interface ScheduleRideCallback {
        fun onItemClick(position: Int, item: UpcomingRide)
        fun onDeleteClick(engagementId: String)
    }
}
