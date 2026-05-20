package com.inride.client.presentation.home.ui

import com.inride.client.core.util.CurrencyUtils.formatCurrencyAmount
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import com.inride.client.core.util.singleClick
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.inride.client.domain.models.regionfare.Region
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.components.PoppinsText
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToInt


data class VehicleRegionDisplayData(
    val hourlyFareText: String = "",
    val hourlyTimeDisplay: String = "",
    val hourlyDescText: String = "",
    val hourlyDescIsError: Boolean = false,
    val hourlyMaxError: Boolean = false
)


@Composable
fun VehicleRegionItem(
    region: Region,
    currency: String,
    isScheduleOn: Boolean,
    isPromoApplied: Boolean,
    isSelected: Boolean,
    isBusy: Boolean,
    displayData: VehicleRegionDisplayData = VehicleRegionDisplayData(),
    onItemClick: () -> Unit,
    onInfoClick: () -> Unit,
    onFareAdjustClick: () -> Unit = {},
    onHourlyIncrement: () -> Unit = {},
    onHourlyDecrement: () -> Unit = {}
) {

    // Background shape based on selection state and busy state
    val bgColor = when {
        isSelected && !isBusy -> Color(0xFFF0F2FF) // light blue selected bg for normal vehicle
        else -> Color(0xFFF9FAFB) // default light gray
    }

    val borderColor = when {
        isSelected && !isBusy -> InRideColors.BlueLight
        isSelected && isBusy -> InRideColors.GreyLight3
        else -> InRideColors.GreyLight2
    }

    val borderWidth = if (isSelected) 1.dp else 0.dp

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .border(
                width = borderWidth,
                color = borderColor,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null // Remove ripple so touch doesn't show "focus" during drag
            ) { onItemClick() }
    ) {
        if (region.isHourly) {
            HourlyRegionContent(
                region = region,
                currency = currency,
                isScheduleOn = isScheduleOn,
                isSelected = isSelected,
                isBusy = isBusy,
                displayData = displayData,
                onInfoClick = onInfoClick,
                onHourlyIncrement = onHourlyIncrement,
                onHourlyDecrement = onHourlyDecrement
            )
        } else {
            StandardRegionContent(
                region = region,
                currency = currency,
                isScheduleOn = isScheduleOn,
                isPromoApplied = isPromoApplied,
                isSelected = isSelected,
                isBusy = isBusy,
                onInfoClick = onInfoClick,
                onFareAdjustClick = onFareAdjustClick
            )
        }

        // Fade overlay for inactive/busy regions (applied to unselected regions)
        if (isBusy && !isSelected) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .alpha(0.4f)
                    .background(Color.White)
            )
        }
    }
}

@Composable
private fun StandardRegionContent(
    region: Region,
    currency: String,
    isScheduleOn: Boolean,
    isPromoApplied: Boolean,
    isSelected: Boolean,
    isBusy: Boolean,
    onInfoClick: () -> Unit,
    onFareAdjustClick: () -> Unit
) {
      val context = LocalContext.current
     val textColor = if (isBusy) Color(0xFFAAAAAA) else InRideColors.Black

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Vehicle image
        AsyncImage(
            model = ImageRequest.Builder(context)
                .data(region.images?.historyIcon)
                .crossfade(true)
                .build(),
            contentDescription = region.regionName,
            placeholder = painterResource(R.drawable.ic_car_white),
            error = painterResource(R.drawable.ic_car_white),
            modifier = Modifier.size(50.dp)
                .alpha(if (isBusy)0.4f else 1f),
            contentScale = ContentScale.Fit
        )

        Spacer(modifier = Modifier.width(10.dp))

        // Vehicle details
        Column(modifier = Modifier.weight(1f)) {
            // Name
            Row(verticalAlignment = Alignment.CenterVertically) {
                PoppinsText(
                    text = region.regionName ?: "",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = textColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.width(3.dp))
                Image(
                    painter = painterResource(if ( isSelected && !isBusy) R.drawable.driver_sheet_info
                    else R.drawable.driver_sheet_deactivate_info),
                    contentDescription = "Info",
                    modifier = Modifier
                        .size(12.dp)
                        .alpha(if (isBusy) 0.5f else 1f)
                        .singleClick { onInfoClick() }
                )
            }
            // ETA row
            if (!isScheduleOn) {
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(
                            if ( isSelected && !isBusy) R.drawable.driver_sheet_active_time
                            else R.drawable.driver_sheet_deactive_time
                        ),
                        contentDescription = null,
                        modifier = Modifier.size(12.dp)
                            .alpha(if (isBusy) 0.5f else 1f)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    PoppinsText(
                        text = if (isBusy) {
                            stringResource(R.string.busy)
                        } else {
                            val min = stringResource(R.string.min).trim()
                            val away = stringResource(R.string.away).trim()
                            "${region.nearestDriverEta ?: 0} $min $away"
                        },
                        fontSize = 11.sp,
                        color = textColor
                    )
                }
            }

            // Seats + Arrival time
          //  if (isSelected) {
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(
                            if ( isSelected && !isBusy) R.drawable.driver_sheet_person
                            else R.drawable.driver_sheet_dective_person
                        ),
                        contentDescription = null,
                        modifier = Modifier.size(12.dp)
                            .alpha(if (isBusy) 0.5f else 1f)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    val seatsText = if (isBusy) {
                        "${region.maxPeople ?: 0}"
                    } else {
                        val arrivalTime = calculateArrivalTime(
                            region.nearestDriverEta ?: 0,
                            region.rideTime ?: 0
                        )
                        val arrivedBy = stringResource(R.string.arrived_by).trim()
                        "${region.maxPeople ?: 0} • $arrivedBy $arrivalTime"
                    }
                    PoppinsText(
                        text = seatsText,
                        fontSize = 11.sp,
                        color = textColor
                    )
                }
           // }
        }

        // Fare column
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(end = if ((region.promo_applied!=0)||isBusy) 30.dp else 0.dp)
        ) {
            val fare = region.fare ?: 0
            val fareRounded = fare.toFloat().roundToInt()

            if (region.promo_applied != 0) {
                // PROMO_PRICE: showing_applied_promo_fare
                android.util.Log.d("PROMO_PRICE", "showing_applied_promo_fare: promo_id=${region.promo_applied}")
                val promoFare = (region.after_promo_fare ?: 0.0).roundToInt()

                FareText(
                    currency = currency,
                    fare = promoFare,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    color = textColor
                )

                FareText(
                    currency = currency,
                    fare = fareRounded,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFFAAAAAA),
                    textDecoration = TextDecoration.LineThrough
                )
            } else {
                // PROMO_PRICE: showing_base_fare
                if (region.promo_applied != 0) {
                     // PROMO_PRICE: promo_available_not_applied
                     android.util.Log.d("PROMO_PRICE", "promo_available_not_applied: backend returned promo but user has not applied")
                }
                android.util.Log.d("PROMO_PRICE", "showing_base_fare: fare=$fareRounded")

                FareText(
                    currency = currency,
                    fare = fareRounded,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    color = textColor
                )
            }

            // "Offer Your Fare" button — hidden when promo applied,
            // active (blue) when selected, faded/greyed when unselected
            if (!isBusy){
                if (region.promo_applied == 0) {
                    Spacer(modifier = Modifier.height(4.dp))

                    val isActive = isSelected && !isBusy
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                when {
                                    isBusy -> Color(0xFFE0E0E0)
                                    isActive -> InRideColors.BlueLight
                                    else -> Color(0xFFB0B0B0) // faded grey for unselected
                                }
                            )
                            .then(
                                if (isActive) Modifier.singleClick { onFareAdjustClick() }
                                else Modifier
                            )
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        PoppinsText(
                            text = stringResource(R.string.offer_your_fare),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            color = when {
                                isBusy && !isSelected -> InRideColors.GreyText
                                isActive -> Color.White
                                else -> Color.White.copy(alpha = 0.7f)
                            }
                        )
                    }
                }
            }

        }
//        Column(horizontalAlignment = Alignment.End) {
//            val fare = region.fare ?: 0
//            val fareRounded = Math.round(fare.toFloat())
//
//            if (region.promo_applied != 0) {
//                // Strike-through original fare
//                val promoFare = (region.after_promo_fare ?: 0.0).roundToInt().toInt()
//                PoppinsText(
//                    text = formatFare(currency, fareRounded),
//                    fontSize = 12.sp,
//                    color = Color(0xFFAAAAAA),
//                    textDecoration = TextDecoration.LineThrough
//                )
//                PoppinsText(
//                    text = formatFare(currency, promoFare),
//                    fontWeight = FontWeight.Bold,
//                    fontSize = 14.sp,
//                    color = textColor
//                )
//            } else {
//                PoppinsText(
//                    text = formatFare(currency, fareRounded),
//                    fontWeight = FontWeight.Bold,
//                    fontSize = 14.sp,
//                    color = textColor
//                )
//
//                // Fare Adjustable button
//                if (isSelected) {
//                    Spacer(modifier = Modifier.height(4.dp))
//                    Box(
//                        modifier = Modifier
//                            .clip(RoundedCornerShape(14.dp))
//                            .background(
//                                if (isBusy) Color(0xFFE0E0E0) else InRideColors.DarkBlue
//                            )
//                            .clickable { if (!isBusy) onFareAdjustClick() }
//                            .padding(horizontal = 8.dp, vertical = 3.dp)
//                    ) {
//                        PoppinsText(
//                            text = stringResource(R.string.offer_your_fare),
//                            fontSize = 9.sp,
//                            fontWeight = FontWeight.Medium,
//                            color = if (isBusy) InRideColors.GreyText else Color.White
//                        )
//                    }
//                }
//            }
//        }

        // Info icon
      //  Spacer(modifier = Modifier.width(6.dp))

    }
}

@Composable
private fun HourlyRegionContent(
    region: Region,
    currency: String,
    isScheduleOn: Boolean,
    isSelected: Boolean,
    isBusy: Boolean,
    displayData: VehicleRegionDisplayData,
    onInfoClick: () -> Unit,
    onHourlyIncrement: () -> Unit,
    onHourlyDecrement: () -> Unit
) {
    println("isBusy=== ${isBusy}")
    val context = LocalContext.current
    val textColor = if (isBusy && !isSelected) Color(0xFFAAAAAA) else InRideColors.Black
    val buttonAlpha = if (isBusy && !isSelected) 0.5f else 1f

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Vehicle image
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(region.image_houry)
                    .crossfade(true)
                    .build(),
                contentDescription = region.regionName,
                placeholder = painterResource(R.drawable.ic_car_white),
                error = painterResource(R.drawable.ic_car_white),
                modifier = Modifier.size(50.dp),
                contentScale = ContentScale.Fit
            )

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                // Name
                PoppinsText(
                    text = region.regionName ?: "",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = textColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                // ETA
                if (!isScheduleOn) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(
                                if (isSelected) R.drawable.driver_sheet_active_time
                                else R.drawable.driver_sheet_deactive_time
                            ),
                            contentDescription = null,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        PoppinsText(
                            text = if (isBusy) {
                                stringResource(R.string.busy)
                            } else {
                                val min = stringResource(R.string.min).trim()
                                val away = stringResource(R.string.away).trim()
                                "${region.nearestDriverEta ?: 0} $min $away"
                            },
                            fontSize = 11.sp,
                            color = textColor
                        )
                    }
                }

                // Seats
               // if (isSelected) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(
                                if (isSelected) R.drawable.driver_sheet_person
                                else R.drawable.driver_sheet_dective_person
                            ),
                            contentDescription = null,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        PoppinsText(
                            text = " ${region.maxPeople ?: 0}",
                            fontSize = 11.sp,
                            color = textColor
                        )
              //      }
                }
            }

            // Info icon
            Image(
                painter = painterResource(if (isSelected) R.drawable.driver_sheet_info
                else R.drawable.driver_sheet_deactivate_info),
                contentDescription = "Info",
                modifier = Modifier
                    .size(20.dp)
                    .alpha(if (isBusy && !isSelected) 0.5f else 1f)
                    .singleClick { onInfoClick() }
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Hourly fare text
        PoppinsText(
            text = displayData.hourlyFareText,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(6.dp))

        // Increment/Decrement row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Decrease button
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .alpha(buttonAlpha)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFFE0E0E0))
                    .singleClick { if (!isBusy) onHourlyDecrement() },
                contentAlignment = Alignment.Center
            ) {
                PoppinsText(
                    text = "−",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = InRideColors.Black
                )
            }

            // Time display
            PoppinsText(
                text = displayData.hourlyTimeDisplay,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = textColor
            )

            // Increase button
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .alpha(buttonAlpha)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFFE0E0E0))
                    .singleClick { if (!isBusy) onHourlyIncrement() },
                contentAlignment = Alignment.Center
            ) {
                PoppinsText(
                    text = "+",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = InRideColors.Black
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Hourly description text
        PoppinsText(
            text = displayData.hourlyDescText,
            fontSize = 11.sp,
            color = if (displayData.hourlyDescIsError || displayData.hourlyMaxError) {
                InRideColors.Red
            } else {
                InRideColors.Black
            },
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

// ─── Helper functions ──────────────────────────────────────────

/**
 * Displays fare with Riyal icon for SAR currency, text-based currency otherwise.
 */
@Composable
private fun FareText(
    currency: String,
    fare: Int,
    fontWeight: FontWeight = FontWeight.Normal,
    fontSize: androidx.compose.ui.unit.TextUnit = 14.sp,
    color: Color = InRideColors.Black,
    textDecoration: TextDecoration? = null,
    iconSize: Dp = 14.dp
) {
    val isSar = currency.equals("SAR", ignoreCase = true)
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (isSar) {
            Image(
                painter = painterResource(R.drawable.saudi_riyal_symbol),
                contentDescription = "SAR",
                modifier = Modifier.size(iconSize),
                contentScale = ContentScale.Fit
            )
            Spacer(modifier = Modifier.width(3.dp))
        }
        PoppinsText(
            text = if (isSar) "$fare" else formatCurrencyAmount(LocalContext.current, fare.toString(), currency),
            fontWeight = fontWeight,
            fontSize = fontSize,
            color = color,
            textDecoration = textDecoration
        )
    }
}

private fun calculateArrivalTime(etaMinutes: Int, rideMinutes: Int): String {
    val calendar = Calendar.getInstance()
    calendar.add(Calendar.MINUTE, etaMinutes + rideMinutes)
    val sdf = SimpleDateFormat("hh:mm", Locale.getDefault())
    return sdf.format(calendar.time)
}
