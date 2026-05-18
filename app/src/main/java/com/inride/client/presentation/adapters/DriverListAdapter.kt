package com.inride.client.presentation.adapters

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.foundation.Image
import com.inride.client.R
import com.inride.client.core.common.Preferences
import com.inride.client.domain.models.startbid.RideRequestDriverList
import com.inride.client.presentation.startbid.StartBidActivity
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.components.PoppinsButton
import com.inride.client.presentation.components.PoppinsText

@Composable
fun DriverList(
    drivers: ArrayList<RideRequestDriverList>,
    context: Context
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .background(InRideColors.White)
    ) {
        items(
            items = drivers,
            key = { it.driverID }
        ) { driver ->
            DriverListItem(
                driver = driver,
                context = context,
                drivers = drivers
            )
        }
    }
}

@Composable
fun DriverListItem(
    driver: RideRequestDriverList,
    context: Context,
    drivers: ArrayList<RideRequestDriverList>
) {
    val isLoading = remember { mutableStateOf(driver.isAcceptclick) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(InRideColors.White)
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = rememberAsyncImagePainter(
                    model = driver.driverImage.ifEmpty { R.drawable.ic_driver },
                    contentScale = ContentScale.Crop
                ),
                contentDescription = "Driver Image",
                modifier = Modifier
                    .size(60.dp)
                    .clip(CircleShape)
                    .background(InRideColors.GreyLight)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                PoppinsText(
                    text = "${driver.driverName} (${driver.total_ride_taken} ${stringResource(R.string.rides)})",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = InRideColors.Black
                )

                Spacer(modifier = Modifier.height(4.dp))

                PoppinsText(
                    text = "${driver.brand}-${driver.model}",
                    fontSize = 12.sp,
                    color = InRideColors.GreyText
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            PoppinsText(
                text = "${driver.rating}",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = InRideColors.BlueLight
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                PoppinsText(
                    text = stringResource(R.string.fare),
                    fontSize = 11.sp,
                    color = InRideColors.GreyText
                )
                PoppinsText(
                    text = "${driver.driverFare} ${Preferences.get(context, Preferences.CURRENCY)}",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (driver.isSamePrice) InRideColors.Green else InRideColors.Black
                )
            }

            Column(
                modifier = Modifier.weight(1f)
            ) {
                PoppinsText(
                    text = stringResource(R.string.time),
                    fontSize = 11.sp,
                    color = InRideColors.GreyText
                )
                PoppinsText(
                    text = com.inride.client.core.util.Utils.getLocalizedTime(context, driver.pickupTime),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = InRideColors.Black
                )
            }

            Column(
                modifier = Modifier.weight(1f)
            ) {
                PoppinsText(
                    text = stringResource(R.string.distance),
                    fontSize = 11.sp,
                    color = InRideColors.GreyText
                )
                PoppinsText(
                    text = com.inride.client.core.util.Utils.getLocalizedDistance(context, driver.pickupDistance),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = InRideColors.Black
                )
            }
        }

        if (driver.provider_name.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            PoppinsText(
                text = "${stringResource(R.string.provided_by)} ${driver.provider_name}",
                fontSize = 11.sp,
                color = InRideColors.GreyText,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        LinearProgressIndicator(
            progress = if (driver.driverActualTimer > 0) {
                driver.driverTimer.toFloat() / driver.driverActualTimer.toFloat()
            } else 0f,
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp)),
            color = InRideColors.BlueLight,
            trackColor = InRideColors.GreyLight
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)
        ) {
            if (isLoading.value) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(45.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(InRideColors.GreyLight),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = InRideColors.DarkBlue,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(24.dp)
                    )
                }
            } else {
                PoppinsButton(
                    text = stringResource(R.string.accept),
                    onClick = {
                        try {
                            isLoading.value = true
                            if (context is StartBidActivity) {
                                context.callAcceptRide(driver.driverID, driver.driverFare)
                            }
                        } catch (e: Exception) {
                            Toast.makeText(
                                context,
                                context.getString(R.string.something_went_wrong),
                                Toast.LENGTH_SHORT
                            ).show()
                            e.printStackTrace()
                        }
                    },
                    modifier = Modifier.weight(1f),
                    height = 45.dp
                )
            }

            PoppinsButton(
                text = stringResource(R.string.declined),
                onClick = {
                    try {
                        driver.driverTimer = 0
                        if (context is StartBidActivity) {
                            context.callDeclinedApi(driver.driverID, driver.driverFare)
                        }
                    } catch (e: Exception) {
                        Toast.makeText(
                            context,
                            context.getString(R.string.something_went_wrong),
                            Toast.LENGTH_SHORT
                        ).show()
                        e.printStackTrace()
                    }
                },
                modifier = Modifier.weight(1f),
                backgroundColor = InRideColors.GreyLight,
                textColor = InRideColors.Black,
                height = 45.dp
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(InRideColors.GreyLight)
        )
    }
}
