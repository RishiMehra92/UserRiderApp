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
import androidx.compose.foundation.layout.width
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
import com.inride.client.domain.models.rideHistory.Datum__1
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsText

class RideHistoryCompose(
    private val context: Context
) {
    private var items: ArrayList<Datum__1> = arrayListOf()
    private var callback: RideHistoryCallback? = null

    fun setItems(items: ArrayList<Datum__1>, callback: RideHistoryCallback) {
        this.items = items
        this.callback = callback
    }

    @Composable
    fun RideHistoryList() {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(InRideColors.White)
        ) {
            items.forEach { item ->
                RideHistoryItem(item)
            }
        }
    }

    @Composable
    private fun RideHistoryItem(item: Datum__1) {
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
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Product type icon
                Icon(
                    painter = painterResource(id = R.drawable.ic_groceries_new_vector),
                    contentDescription = null,
                    tint = InRideColors.Black,
                    modifier = Modifier.size(30.dp)
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 8.dp)
                ) {
                    PoppinsText(
                        text = item.createdAt ?: "",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Normal,
                        color = Color(0xFF8E8D99),
                        maxLines = 1
                    )

                    PoppinsText(
                        text = item.pickupLocationAddress ?: "",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Normal,
                        color = InRideColors.Black,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 5.dp)
                    )

                    PoppinsText(
                        text = item.statusText ?: "",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Normal,
                        color = Color(0xFF8E8D99),
                        maxLines = 1,
                        modifier = Modifier.padding(top = 5.dp)
                    )
                }

                // Book Again Button
                Box(
                    modifier = Modifier
                        .background(
                            color = InRideColors.BlueLight,
                            shape = androidx.compose.foundation.shape.RoundedCornerShape(4.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 5.dp),
                    contentAlignment = Alignment.Center
                ) {
                    PoppinsText(
                        text = "Book Again",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Normal,
                        color = InRideColors.White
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

    interface RideHistoryCallback {
        fun onItemClick(position: Int, item: Datum__1)
    }
}
