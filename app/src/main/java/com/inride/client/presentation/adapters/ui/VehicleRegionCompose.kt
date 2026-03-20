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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import com.inride.client.data.remote.response.finddriver.Region
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsText

class VehicleRegionCompose(
    private val context: Context
) {
    private var items: List<Region> = emptyList()
    private var callback: VehicleRegionCallback? = null

    fun setItems(items: List<Region>, callback: VehicleRegionCallback) {
        this.items = items
        this.callback = callback
    }

    @Composable
    fun VehicleRegionList() {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(InRideColors.White)
        ) {
            items.forEach { item ->
                VehicleRegionItem(item)
            }
        }
    }

    @Composable
    private fun VehicleRegionItem(region: Region) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 2.dp)
                .clickable {
                    val position = items.indexOf(region)
                    callback?.onItemClick(position, region)
                },
            shape = androidx.compose.foundation.shape.RoundedCornerShape(7.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF9FAFB)),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Vehicle icon
                Icon(
                    painter = painterResource(id = R.drawable.ic_car_white),
                    contentDescription = null,
                    tint = InRideColors.Black,
                    modifier = Modifier.size(50.dp)
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 10.dp, end = 10.dp)
                ) {
                    // Vehicle name
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PoppinsText(
                            text = region.regionName ?: "",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = InRideColors.Black,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Icon(
                            painter = painterResource(id = R.drawable.info),
                            contentDescription = null,
                            tint = InRideColors.GreyIcon,
                            modifier = Modifier
                                .size(10.dp)
                                .padding(start = 3.dp, top = 4.dp)
                        )
                    }

                    // ETA
                    Row(
                        modifier = Modifier
                            .padding(top = 3.dp)
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_time_pink_new),
                            contentDescription = null,
                            tint = InRideColors.GreyIcon,
                            modifier = Modifier.size(10.dp)
                        )

                        PoppinsText(
                            text = "${region.eta ?: "-"} min",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Normal,
                            color = InRideColors.Black,
                            maxLines = 1,
                            modifier = Modifier.padding(start = 5.dp)
                        )
                    }

                    // Seats
                    Row(
                        modifier = Modifier
                            .padding(top = 3.dp)
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_people_new),
                            contentDescription = null,
                            tint = InRideColors.GreyIcon,
                            modifier = Modifier.size(10.dp)
                        )

                        PoppinsText(
                            text = "4 seats",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Normal,
                            color = InRideColors.Black,
                            maxLines = 1,
                            modifier = Modifier.padding(start = 5.dp)
                        )
                    }
                }

                // Fare
                Column(
                    modifier = Modifier.padding(end = 17.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    PoppinsText(
                        text = region.newFare ?: "0",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = InRideColors.Black,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Box(
                        modifier = Modifier
                            .padding(top = 3.dp)
                            .background(
                                color = InRideColors.Green,
                                shape = androidx.compose.foundation.shape.RoundedCornerShape(4.dp)
                            )
                            .padding(horizontal = 5.dp, vertical = 2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        PoppinsText(
                            text = "Adjustable",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Light,
                            color = InRideColors.White
                        )
                    }
                }
            }
        }
    }

    interface VehicleRegionCallback {
        fun onItemClick(position: Int, region: Region)
    }
}
