package com.inride.client.presentation.home.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.components.PoppinsButton
import com.inride.client.presentation.components.PoppinsText

/**
 * Data class holding information for the schedule confirmation sheet.
 */
data class ScheduleConfirmData(
    val pickupAddress: String,
    val dropAddress: String,
    val scheduleDateTime: String
)

/**
 * Compose bottom sheet content for "Your scheduled ride has been confirmed".
 * Replaces the XML-based confirm_schedule_dialog_layout.xml.
 *
 * @param data The schedule confirmation data (addresses + time)
 * @param onOkayClick Called when user taps "Okay Got It"
 * @param onManageRideClick Called when user taps "Manage This Ride"
 */
@Composable
fun ConfirmScheduleSheet(
    data: ScheduleConfirmData,
    onOkayClick: () -> Unit,
    onManageRideClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
            .background(Color.White)
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        // Title
        PoppinsText(
            text = stringResource(R.string.your_schedule_ride_has_been_confirmed),
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = InRideColors.Black,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Route: Pickup → Drop
        Row(
            modifier = Modifier.fillMaxWidth()
        ) {
            // Left: Source/Destination icons with dotted line
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 4.dp)
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_current_location),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                // Dotted line
                Column(
                    modifier = Modifier.height(50.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    repeat(5) {
                        Spacer(
                            modifier = Modifier
                                .width(2.dp)
                                .height(6.dp)
                                .background(InRideColors.BlueLight)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                }
                Image(
                    painter = painterResource(R.drawable.ic_search_place),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            // Right: Address texts
            Column(modifier = Modifier.weight(1f)) {
                // Pickup address
                PoppinsText(
                    text = data.pickupAddress,
                    fontSize = 15.sp,
                    color = InRideColors.Black,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(50.dp))

                // Drop address
                PoppinsText(
                    text = data.dropAddress,
                    fontSize = 15.sp,
                    color = InRideColors.Black,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Schedule date/time
        PoppinsText(
            text = data.scheduleDateTime,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = InRideColors.Black
        )

        Spacer(modifier = Modifier.height(20.dp))

        // "Okay Got It" button (outlined)
        PoppinsButton(
            text = stringResource(R.string.okay_got_it),
            onClick = onOkayClick,
            backgroundColor = Color.White,
            textColor = InRideColors.Black,
            borderColor = InRideColors.DarkBlue,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        // "Manage This Ride" button (filled)
        PoppinsButton(
            text = stringResource(R.string.manage_this_ride),
            onClick = onManageRideClick,
            backgroundColor = InRideColors.DarkBlue,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))
    }
}
