package com.inride.client.presentation.adapters

import android.content.Context
import android.graphics.drawable.Drawable
import android.os.Handler
import android.os.Looper
import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.style.ImageSpan
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.fragment.app.FragmentManager
import coil.compose.AsyncImage
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.common.reflect.TypeToken
import com.google.gson.GsonBuilder
import com.inride.client.domain.models.regionfare.Region
import com.inride.client.domain.models.settingModel.CityHourlyRate
import com.inride.client.R
import com.inride.client.core.util.MyApplication
import com.inride.client.core.common.MyBottomSheetDialog
import com.inride.client.core.common.Preferences
import com.inride.client.presentation.dialog.DialogPopup
import com.inride.client.presentation.home.HomeActivityNew
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsText
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * Jetpack Compose version of VehiclesRegionAdapter
 * Displays vehicle/region selector with two view modes: regular and hourly
 * Includes complex functionality: fare displays, ETA, seat counts, promo handling, and region reordering
 */
@Composable
fun VehiclesRegionAdapterCompose(
    mContext: Context,
    fragmentManager: FragmentManager,
    regions: ArrayList<Region?>?,
    currency: String,
    behaviorConfirm: BottomSheetBehavior<*>,
    Oldregions: ArrayList<Region?>?,
    Secondregions: ArrayList<Region?>,
    onSecondRegionDataChanged: (() -> Unit)? = null,
    isScheduleON: Boolean,
    modifier: Modifier = Modifier
) {
    val helper = remember {
        VehiclesRegionAdapterHelper(
            mContext = mContext,
            fragmentManager = fragmentManager,
            regions = regions,
            currency = currency,
            behaviorConfirm = behaviorConfirm,
            Oldregions = Oldregions,
            Secondregions = Secondregions,
            onSecondRegionDataChanged = onSecondRegionDataChanged,
            isScheduleON = isScheduleON
        )
    }

    if (regions != null) {
        LazyColumn(modifier = modifier) {
            itemsIndexed(regions) { position, region ->
                if (region != null) {
                    VehicleRegionItem(
                        region = region,
                        position = position,
                        regions = regions,
                        Oldregions = Oldregions,
                        Secondregions = Secondregions,
                        currency = currency,
                        mContext = mContext,
                        fragmentManager = fragmentManager,
                        behaviorConfirm = behaviorConfirm,
                        onSecondRegionDataChanged = onSecondRegionDataChanged,
                        isScheduleON = isScheduleON,
                        helper = helper
                    )
                }
            }
        }
    }
}

@Composable
private fun VehicleRegionItem(
    region: Region,
    position: Int,
    regions: ArrayList<Region?>?,
    Oldregions: ArrayList<Region?>?,
    Secondregions: ArrayList<Region?>,
    currency: String,
    mContext: Context,
    fragmentManager: FragmentManager,
    behaviorConfirm: BottomSheetBehavior<*>,
    onSecondRegionDataChanged: (() -> Unit)? = null,
    isScheduleON: Boolean,
    helper: VehiclesRegionAdapterHelper,
    modifier: Modifier = Modifier
) {
    if (region.isHourly) {
        HourlyVehicleItem(
            region = region,
            position = position,
            regions = regions,
            Oldregions = Oldregions,
            Secondregions = Secondregions,
            currency = currency,
            mContext = mContext,
            fragmentManager = fragmentManager,
            behaviorConfirm = behaviorConfirm,
            onSecondRegionDataChanged = onSecondRegionDataChanged,
            isScheduleON = isScheduleON,
            helper = helper,
            modifier = modifier
        )
    } else {
        RegularVehicleItem(
            region = region,
            position = position,
            regions = regions,
            Oldregions = Oldregions,
            Secondregions = Secondregions,
            currency = currency,
            mContext = mContext,
            fragmentManager = fragmentManager,
            behaviorConfirm = behaviorConfirm,
            onSecondRegionDataChanged = onSecondRegionDataChanged,
            isScheduleON = isScheduleON,
            helper = helper,
            modifier = modifier
        )
    }
}

@Composable
private fun RegularVehicleItem(
    region: Region,
    position: Int,
    regions: ArrayList<Region?>?,
    Oldregions: ArrayList<Region?>?,
    Secondregions: ArrayList<Region?>,
    currency: String,
    mContext: Context,
    fragmentManager: FragmentManager,
    behaviorConfirm: BottomSheetBehavior<*>,
    onSecondRegionDataChanged: (() -> Unit)? = null,
    isScheduleON: Boolean,
    helper: VehiclesRegionAdapterHelper,
    modifier: Modifier = Modifier
) {
    val (hourlyRateIncreaseDec, setHourlyRateIncreaseDec) = remember { mutableStateOf(region.isIncreaseDec) }

    val backgroundColor = when {
        region.isSelected && !region.busy -> InRideColors.DarkBlue.copy(alpha = 0.1f)
        region.isSelected && region.busy -> InRideColors.White.copy(alpha = 0.5f)
        else -> InRideColors.White
    }

    val fare = Math.round((region.fare ?: 0).toFloat()).toInt()
    val isBusy = region.busy
    val hasPromo = region.promo_applied != 0

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(backgroundColor, RoundedCornerShape(8.dp))
            .clickable {
                if (MyApplication.getInstance().isOnline()) {
                    behaviorConfirm.state = BottomSheetBehavior.STATE_COLLAPSED
                    if (region.isSelected) {
                        val bottomSheet = MyBottomSheetDialog.newInstance(region, false)
                        bottomSheet.show(fragmentManager, "BottomSheet")
                    } else {
                        helper.selectRegion(position, regions, Oldregions, Secondregions, mContext)
                    }
                    Log.e("clicked main button", "----------")
                } else {
                    DialogPopup.alertPopup(
                        mContext,
                        "",
                        mContext.getString(R.string.connection_lost_desc)
                    )
                }
            }
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Vehicle Image
            AsyncImage(
                model = region.images?.historyIcon,
                contentDescription = region.regionName,
                modifier = Modifier
                    .size(60.dp)
                    .background(InRideColors.GreyLight, RoundedCornerShape(8.dp)),
                contentScale = androidx.compose.ui.layout.ContentScale.Crop
            )

            Column(modifier = Modifier.weight(1f)) {
                // Vehicle Name
                PoppinsText(
                    text = region.regionName ?: "",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (isBusy) InRideColors.GreyIcon else InRideColors.Black
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Fare Display
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (hasPromo) {
                        val promofare = Math.round(region.after_promo_fare ?: 0.0).toInt()
                        PoppinsText(
                            text = "$currency $fare",
                            fontSize = 12.sp,
                            textDecoration = TextDecoration.LineThrough,
                            color = if (isBusy) InRideColors.GreyIcon else InRideColors.Black
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        PoppinsText(
                            text = "$currency $promofare",
                            fontSize = 12.sp,
                            color = InRideColors.DarkBlue
                        )
                    } else {
                        PoppinsText(
                            text = "$currency $fare",
                            fontSize = 12.sp,
                            color = if (isBusy) InRideColors.GreyIcon else InRideColors.Black
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Seats and ETA (if not schedule mode)
                if (!isScheduleON) {
                    if (isBusy) {
                        PoppinsText(
                            text = stringResource(id = R.string.busy),
                            fontSize = 11.sp,
                            color = InRideColors.Red
                        )
                    } else {
                        val eta = (region.nearestDriverEta ?: 0).toString()
                        val timeStr = "$eta ${mContext.getString(R.string.min)} ${mContext.getString(R.string.away)}"

                        val currentTimeNow = Calendar.getInstance()
                        val timeToReachCustomer = region.nearestDriverEta ?: 0
                        val timeToReachDestination = region.rideTime ?: 0
                        currentTimeNow.add(Calendar.MINUTE, (timeToReachCustomer + timeToReachDestination))
                        val sdf = SimpleDateFormat("hh:mm", Locale.getDefault())
                        val arrivedByTime = sdf.format(currentTimeNow.time)

                        PoppinsText(
                            text = "${region.maxPeople} • ${mContext.getString(R.string.arrived_by)} $arrivedByTime",
                            fontSize = 11.sp,
                            color = if (isBusy) InRideColors.GreyIcon else InRideColors.Black
                        )
                    }
                }
            }

            // Info icon and Adjust Fare Button
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_info_icon),
                    contentDescription = null,
                    modifier = Modifier
                        .size(20.dp)
                        .alpha(if (isBusy) 0.5f else 1f),
                    tint = if (region.isSelected) InRideColors.DarkBlue else InRideColors.GreyIcon
                )

                Box(
                    modifier = Modifier
                        .background(
                            if (isBusy) InRideColors.GreyLight else InRideColors.DarkBlue,
                            RoundedCornerShape(16.dp)
                        )
                        .clickable {
                            if (region.isSelected) {
                                (mContext as HomeActivityNew).gotoOfferFareActivity(region)
                            }
                        }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    PoppinsText(
                        text = stringResource(id = R.string.adjust_your_fare),
                        fontSize = 11.sp,
                        color = if (isBusy) InRideColors.GreyIcon else InRideColors.White
                    )
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(8.dp))
}

@Composable
private fun HourlyVehicleItem(
    region: Region,
    position: Int,
    regions: ArrayList<Region?>?,
    Oldregions: ArrayList<Region?>?,
    Secondregions: ArrayList<Region?>,
    currency: String,
    mContext: Context,
    fragmentManager: FragmentManager,
    behaviorConfirm: BottomSheetBehavior<*>,
    onSecondRegionDataChanged: (() -> Unit)? = null,
    isScheduleON: Boolean,
    helper: VehiclesRegionAdapterHelper,
    modifier: Modifier = Modifier
) {
    val isBusy = region.busy
    val fareColor = when (region.isIncreaseDec) {
        1 -> InRideColors.Red
        2 -> InRideColors.Red
        else -> InRideColors.Black
    }

    val hourlyRateColor = when (region.isIncreaseDec) {
        1 -> InRideColors.Red
        2 -> InRideColors.Red
        else -> InRideColors.Black
    }

    val hourlyTimeStr = helper.convertHoursToMinutesIfBelowOne(helper.checkTime(region))
    val fareDisplay = if (currency.equals("SAR", ignoreCase = true)) {
        helper.checkHoursTimeDistance(region)
    } else {
        helper.checkHoursTimeDistance(region)
    }

    val backgroundColor = when {
        region.isSelected && !isBusy -> InRideColors.DarkBlue.copy(alpha = 0.1f)
        region.isSelected && isBusy -> InRideColors.White.copy(alpha = 0.5f)
        else -> InRideColors.White
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(backgroundColor, RoundedCornerShape(8.dp))
            .clickable {
                if (MyApplication.getInstance().isOnline()) {
                    behaviorConfirm.state = BottomSheetBehavior.STATE_COLLAPSED
                    if (region.isSelected) {
                        val bottomSheet = MyBottomSheetDialog.newInstance(region, true)
                        bottomSheet.show(fragmentManager, "BottomSheet")
                    } else {
                        helper.selectRegion(position, regions, Oldregions, Secondregions, mContext)
                    }
                } else {
                    DialogPopup.alertPopup(
                        mContext,
                        "",
                        mContext.getString(R.string.connection_lost_desc)
                    )
                }
            }
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Vehicle Image
            AsyncImage(
                model = region.image_houry,
                contentDescription = region.regionName,
                modifier = Modifier
                    .size(60.dp)
                    .background(InRideColors.GreyLight, RoundedCornerShape(8.dp)),
                contentScale = androidx.compose.ui.layout.ContentScale.Crop
            )

            Column(modifier = Modifier.weight(1f)) {
                // Vehicle Name
                PoppinsText(
                    text = region.regionName ?: "",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (isBusy) InRideColors.GreyIcon else InRideColors.Black
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Hourly Fare Display
                PoppinsText(
                    text = fareDisplay,
                    fontSize = 12.sp,
                    color = if (isBusy) InRideColors.GreyIcon else fareColor
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Hourly description
                PoppinsText(
                    text = region.houry_fare_desc ?: "",
                    fontSize = 11.sp,
                    color = hourlyRateColor
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Time and Seats (if not schedule mode)
                if (!isScheduleON) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_time_pink_new),
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = if (region.isSelected) InRideColors.DarkBlue else InRideColors.GreyIcon
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        PoppinsText(
                            text = hourlyTimeStr,
                            fontSize = 11.sp,
                            color = if (isBusy) InRideColors.GreyIcon else InRideColors.Black
                        )

                        Spacer(modifier = Modifier.width(12.dp))

                        Icon(
                            painter = painterResource(id = R.drawable.ic_seat_new),
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = if (region.isSelected) InRideColors.DarkBlue else InRideColors.GreyIcon
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        PoppinsText(
                            text = " ${region.maxPeople}",
                            fontSize = 11.sp,
                            color = if (isBusy) InRideColors.GreyIcon else InRideColors.Black
                        )
                    }

                    if (!isBusy) {
                        Spacer(modifier = Modifier.height(4.dp))
                        PoppinsText(
                            text = if (isBusy) stringResource(id = R.string.busy) else "${region.nearestDriverEta ?: 0} ${mContext.getString(R.string.min)} ${mContext.getString(R.string.away)}",
                            fontSize = 11.sp,
                            color = if (isBusy) InRideColors.Red else InRideColors.Black
                        )
                    }
                } else {
                    if (region.isSelected) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_seat_new),
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = InRideColors.DarkBlue
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            PoppinsText(
                                text = " ${region.maxPeople}",
                                fontSize = 11.sp,
                                color = InRideColors.Black
                            )
                        }
                    }
                }
            }

            // Increase/Decrease buttons for hourly
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(
                    onClick = {
                        if (!isBusy) {
                            if (helper.getHourlyRateSize(region) == (region.hourlyPos + 1)) {
                                region.isIncreaseDec = 2
                            } else {
                                region.isIncreaseDec = 0
                                region.hourlyPos = region.hourlyPos + 1
                            }
                        }
                    },
                    modifier = Modifier
                        .size(32.dp)
                        .alpha(if (isBusy) 0.5f else 1f)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_arrow_up),
                        contentDescription = "Increase",
                        tint = InRideColors.DarkBlue
                    )
                }

                IconButton(
                    onClick = {
                        if (!isBusy) {
                            if (region.hourlyPos == helper.setSelectedHour(region)) {
                                region.isIncreaseDec = 1
                            } else {
                                region.isIncreaseDec = 0
                                region.hourlyPos = region.hourlyPos - 1
                            }
                        }
                    },
                    modifier = Modifier
                        .size(32.dp)
                        .alpha(if (isBusy) 0.5f else 1f)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_arrow_down),
                        contentDescription = "Decrease",
                        tint = InRideColors.DarkBlue
                    )
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(8.dp))
}

/**
 * Helper class for VehiclesRegionAdapter containing all business logic
 */
class VehiclesRegionAdapterHelper(
    val mContext: Context,
    val fragmentManager: FragmentManager,
    val regions: ArrayList<Region?>?,
    val currency: String,
    val behaviorConfirm: BottomSheetBehavior<*>,
    val Oldregions: ArrayList<Region?>?,
    val Secondregions: ArrayList<Region?>,
    val onSecondRegionDataChanged: (() -> Unit)? = null,
    val isScheduleON: Boolean
) {
    init {
        initializeRegions()
    }

    private fun initializeRegions() {
        regions?.forEachIndexed { i, region ->
            if (region != null) {
                region.isSelected = (i == 0)
                region.busy = (region.nearestDriverEta == 0)
                region.hourlyPos = setSelectedHour(region)
            }
        }
        regions?.get(0)?.regionName?.let {
            (mContext as HomeActivityNew).changeConfirmButtonName(it)
        }

        Oldregions?.forEachIndexed { i, region ->
            if (region != null) {
                region.isSelected = (i == 0)
                region.busy = (region.nearestDriverEta == 0)
                region.hourlyPos = setSelectedHour(region)
            }
        }
        Oldregions?.get(0)?.regionName?.let {
            (mContext as HomeActivityNew).changeConfirmButtonName(it)
        }
    }

    fun selectRegion(
        position: Int,
        regions: ArrayList<Region?>?,
        Oldregions: ArrayList<Region?>?,
        Secondregions: ArrayList<Region?>,
        mContext: Context
    ) {
        regions?.forEachIndexed { i, region ->
            region?.isSelected = false
        }

        regions?.get(position)?.isSelected = true

        if (position == 0) {
            regions?.clear()
            regions?.addAll(Oldregions ?: arrayListOf())

            val handler = Handler(Looper.getMainLooper())
            handler.postDelayed({
                (mContext as HomeActivityNew).changeConfirmButtonName(regions?.get(position)?.regionName)
                (mContext as HomeActivityNew).changeTimeInMarkerRegion("3", regions, position)
            }, 400)
        } else {
            regions?.remove(regions[position])
            regions?.add(1, regions[position])
            (mContext as HomeActivityNew).changeConfirmButtonName(regions?.get(1)?.regionName)
            (mContext as HomeActivityNew).changeTimeInMarkerRegion("4", regions, 1)
        }

        Secondregions.clear()
        regions?.let { Secondregions.addAll(it) }

        val handler = Handler(Looper.getMainLooper())
        handler.postDelayed({
            onSecondRegionDataChanged?.invoke()
        }, 200)
    }

    fun setSelectedHour(regionObj: Region?): Int {
        if (regionObj == null) return 0
        var cityHourlyRates: ArrayList<CityHourlyRate?>? = ArrayList<CityHourlyRate?>()
        val gsonList = GsonBuilder().create()
        cityHourlyRates = gsonList.fromJson<ArrayList<CityHourlyRate?>?>(
            Preferences.get(mContext, Preferences.HOURLY_LIST),
            object : TypeToken<MutableList<CityHourlyRate?>?>() {}.type
        )

        if (cityHourlyRates != null && cityHourlyRates.size > 0) {
            for (i in cityHourlyRates.indices) {
                if (cityHourlyRates[i]!!.regionId == regionObj.regionId) {
                    if (cityHourlyRates[i]!!.hourlyRate != null && cityHourlyRates[i]!!.hourlyRate!!.isNotEmpty()) {
                        for (j in cityHourlyRates[i]!!.hourlyRate!!.indices) {
                            if (regionObj.slot_matched == cityHourlyRates[i]!!.hourlyRate!![j]!!.id) {
                                return j
                            }
                        }
                    }
                }
            }
        }
        return 0
    }

    fun checkHoursTimeDistance(regionObj: Region?): String {
        if (regionObj == null) return ""
        var cityHourlyRates: ArrayList<CityHourlyRate?>? = ArrayList<CityHourlyRate?>()
        val gsonList = GsonBuilder().create()
        cityHourlyRates = gsonList.fromJson<ArrayList<CityHourlyRate?>?>(
            Preferences.get(mContext, Preferences.HOURLY_LIST),
            object : TypeToken<MutableList<CityHourlyRate?>?>() {}.type
        )

        if (cityHourlyRates != null && cityHourlyRates.isNotEmpty()) {
            for (i in cityHourlyRates.indices) {
                if (cityHourlyRates[i]!!.regionId == regionObj.regionId) {
                    if (cityHourlyRates[i]!!.hourlyRate != null && cityHourlyRates[i]!!.hourlyRate!!.isNotEmpty()) {
                        for (j in cityHourlyRates[i]!!.hourlyRate!!.indices) {
                            if (regionObj.hourlyPos == j) {
                                val getFare = cityHourlyRates[i]!!.hourlyRate!![j]!!.fare.toString() + " " + currency + " • " +
                                        convertHoursToMinutesIfBelowOne(cityHourlyRates[i]!!.hourlyRate!![j]!!.hours ?: 0.0) + " • " +
                                        cityHourlyRates[i]!!.hourlyRate!![j]!!.maxDistance + " KMS"
                                return getFare
                            }
                        }
                    }
                    break
                }
            }
        }
        return ""
    }

    fun priceWithImage(regionObj: Region?, drawable: Drawable): SpannableStringBuilder {
        if (regionObj == null) return SpannableStringBuilder("")
        val ssb = SpannableStringBuilder()

        var cityHourlyRates: ArrayList<CityHourlyRate?>? = ArrayList<CityHourlyRate?>()
        val gsonList = GsonBuilder().create()
        cityHourlyRates = gsonList.fromJson<ArrayList<CityHourlyRate?>?>(
            Preferences.get(mContext, Preferences.HOURLY_LIST),
            object : TypeToken<MutableList<CityHourlyRate?>?>() {}.type
        )

        if (cityHourlyRates != null && cityHourlyRates.isNotEmpty()) {
            for (i in cityHourlyRates.indices) {
                if (cityHourlyRates[i]!!.regionId == regionObj.regionId) {
                    if (cityHourlyRates[i]!!.hourlyRate != null && cityHourlyRates[i]!!.hourlyRate!!.isNotEmpty()) {
                        for (j in cityHourlyRates[i]!!.hourlyRate!!.indices) {
                            if (regionObj.hourlyPos == j) {
                                val start = ssb.length
                                ssb.append(" ")
                                val end = ssb.length

                                val imageSpan = ImageSpan(drawable, ImageSpan.ALIGN_CENTER)
                                ssb.setSpan(imageSpan, start, end, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)

                                ssb.append(" ")
                                ssb.append(cityHourlyRates[i]!!.hourlyRate!![j]!!.fare.toString() + " ")
                                ssb.append(" • ")
                                ssb.append(convertHoursToMinutesIfBelowOne(cityHourlyRates[i]!!.hourlyRate?.get(j)?.hours ?: 0.0))
                                ssb.append(" • ")
                                ssb.append(cityHourlyRates[i]!!.hourlyRate!![j]!!.maxDistance.toString() + " " + mContext.getString(R.string.km))

                                return ssb
                            }
                        }
                    }
                    break
                }
            }
        }
        return ssb
    }

    fun checkTime(regionObj: Region?): Double {
        if (regionObj == null) return 0.0
        var cityHourlyRates: ArrayList<CityHourlyRate?>? = ArrayList<CityHourlyRate?>()
        val gsonList = GsonBuilder().create()
        cityHourlyRates = gsonList.fromJson<ArrayList<CityHourlyRate?>?>(
            Preferences.get(mContext, Preferences.HOURLY_LIST),
            object : TypeToken<MutableList<CityHourlyRate?>?>() {}.type
        )

        if (!cityHourlyRates.isNullOrEmpty()) {
            for (i in cityHourlyRates.indices) {
                if (cityHourlyRates[i]!!.regionId == regionObj.regionId) {
                    if (cityHourlyRates[i]!!.hourlyRate != null && cityHourlyRates[i]!!.hourlyRate!!.isNotEmpty()) {
                        for (j in cityHourlyRates[i]!!.hourlyRate!!.indices) {
                            if (regionObj.hourlyPos == j) {
                                val getHoursInDec = cityHourlyRates[i]!!.hourlyRate!![j]!!.hours
                                regionObj.slot_hour = getHoursInDec.toString()
                                regionObj.slot_fare = cityHourlyRates[i]!!.hourlyRate!![j]!!.fare.toString()
                                regionObj.slot_matched = cityHourlyRates[i]!!.hourlyRate!![j]!!.regionId
                                return getHoursInDec ?: 0.0
                            }
                        }
                    }
                    break
                }
            }
        }
        return 0.0
    }

    fun getHourlyRateSize(regionObj: Region?): Int {
        if (regionObj == null) return 0
        var cityHourlyRates: ArrayList<CityHourlyRate?>? = ArrayList<CityHourlyRate?>()
        val gsonList = GsonBuilder().create()
        cityHourlyRates = gsonList.fromJson<ArrayList<CityHourlyRate?>?>(
            Preferences.get(mContext, Preferences.HOURLY_LIST),
            object : TypeToken<MutableList<CityHourlyRate?>?>() {}.type
        )

        if (cityHourlyRates != null && cityHourlyRates.isNotEmpty()) {
            for (i in cityHourlyRates.indices) {
                if (cityHourlyRates[i]!!.regionId == regionObj.regionId) {
                    return cityHourlyRates[i]!!.hourlyRate!!.size
                }
            }
        }
        return 0
    }

    fun convertHoursToMinutesIfBelowOne(hours: Double): String {
        if (hours < 1.0) {
            val minutes = (hours * 60).toInt()
            return if (minutes > 1) {
                "$minutes ${mContext.getString(R.string.mins)}"
            } else {
                "$minutes ${mContext.getString(R.string.min)}"
            }
        } else {
            return "$hours ${mContext.getString(R.string.hrs)}"
        }
    }

    val selectedRegion: Region?
        get() {
            if (regions != null && regions.size > 0) {
                for (i in regions.indices) {
                    if (regions[i]?.isSelected == true) return regions[i]
                }
                return regions[0]
            } else {
                return Region()
            }
        }
}
