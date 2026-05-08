package com.inride.client.presentation.home.ui

import android.content.Context
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.rememberNestedScrollInteropConnection
import androidx.compose.ui.unit.dp
import com.google.common.reflect.TypeToken
import com.google.gson.GsonBuilder
import com.inride.client.domain.models.regionfare.Region
import com.inride.client.domain.models.settingModel.CityHourlyRate
import com.inride.client.R
import com.inride.client.core.common.Preferences


data class VehicleRegionListCallbacks(
    val onRegionSelected: (index: Int) -> Unit = {},
    val onInfoClick: (region: Region, isHourly: Boolean) -> Unit = { _, _ -> },
    val onFareAdjustClick: (region: Region) -> Unit = {},
    val onHourlyIncrement: (index: Int) -> Unit = {},
    val onHourlyDecrement: (index: Int) -> Unit = {},
    val onExpandBottomSheet: () -> Unit = {}
)


@Composable
fun VehicleRegionList(
    regions: List<Region>,
    currency: String,
    isScheduleOn: Boolean,
    isPromoApplied: Boolean,
    maxItems: Int = Int.MAX_VALUE,
    isSecondList: Boolean = false,
    isBottomSheetExpanded: Boolean = false,
    callbacks: VehicleRegionListCallbacks = VehicleRegionListCallbacks(),
    modifier: Modifier = Modifier
) {
    // Defensive copy — the backing ArrayList may be mutated on another thread while
    // LazyColumn is measuring, causing IndexOutOfBoundsException.
    val displayRegions = if (maxItems < regions.size) {
        regions.take(maxItems)
    } else {
        regions.toList()
    }

    // When this is the full list, use LazyColumn with nested scroll interop
    // so the list structure stays stable across drag gestures.
    // We toggle `userScrollEnabled` based on expansion state to prevent
    // internal scrolling while the sheet is collapsed or dragging.
    if (maxItems == Int.MAX_VALUE) {
        val nestedScrollInterop = rememberNestedScrollInteropConnection()
        LazyColumn(
            modifier = modifier
                .fillMaxWidth()
                .nestedScroll(nestedScrollInterop)
        ) {
            itemsIndexed(displayRegions) { index, region ->
                VehicleRegionItemContent(
                    region = region,
                    currency = currency,
                    isScheduleOn = isScheduleOn,
                    isPromoApplied = isPromoApplied,
                    index = index,
                    isSecondList = isSecondList,
                    callbacks = callbacks
                )
            }
        }
    } else {
        // Plain Column for the abbreviated second list: NO scroll handling,
        // NO nested scroll interop. All touch/drag gestures pass through
        // to the parent View system.
        Column(
            modifier = if (isSecondList && maxItems == 2) {
                modifier.fillMaxWidth().heightIn(max = 120.dp)
            } else {
                modifier.fillMaxWidth()
            }
        ) {
            displayRegions.forEachIndexed { index, region ->
                VehicleRegionItemContent(
                    region = region,
                    currency = currency,
                    isScheduleOn = isScheduleOn,
                    isPromoApplied = isPromoApplied,
                    index = index,
                    isSecondList = isSecondList,
                    callbacks = callbacks
                )
            }
        }
    }
}

@Composable
private fun VehicleRegionItemContent(
    region: Region,
    currency: String,
    isScheduleOn: Boolean,
    isPromoApplied: Boolean,
    index: Int,
    isSecondList: Boolean,
    callbacks: VehicleRegionListCallbacks
) {
    VehicleRegionItem(
        region = region,
        currency = currency,
        isScheduleOn = isScheduleOn,
        isPromoApplied = isPromoApplied,
        isSelected = region.isSelected,
        // For scheduled rides, availability at "now" should not disable vehicle choices.
        isBusy = if (isScheduleOn) false else region.busy,
        displayData = if (region.isHourly) {
            VehicleRegionDisplayData(
                hourlyFareText = region.hourlyFareText ?: "",
                hourlyTimeDisplay = region.hourlyTimeDisplay ?: "",
                hourlyDescText = region.hourlyDescText ?: "",
                hourlyDescIsError = region.isIncreaseDec == 1,
                hourlyMaxError = region.isIncreaseDec == 2
            )
        } else {
            VehicleRegionDisplayData()
        },
        onItemClick = {
            callbacks.onRegionSelected(index)
        },
        onInfoClick = {
            callbacks.onInfoClick(region, region.isHourly)
        },
        onFareAdjustClick = {
            callbacks.onFareAdjustClick(region)
        },
        onHourlyIncrement = {
            callbacks.onHourlyIncrement(index)
        },
        onHourlyDecrement = {
            callbacks.onHourlyDecrement(index)
        }
    )
}

// ─── Hourly rate helper functions ───────────────────────────────
// These are extracted from the adapter and made available for use
// from the Activity to pre-compute display data on the Region objects.

object VehicleRegionHelper {

    /**
     * Find the initial hourly position matching the slot_matched ID.
     */
    fun findSelectedHourPosition(context: Context, region: Region): Int {
        val cityHourlyRates = loadHourlyRates(context)
        if (cityHourlyRates.isNullOrEmpty()) return 0

        for (rate in cityHourlyRates) {
            if (rate!!.regionId == region.regionId) {
                val hourlyRates = rate.hourlyRate
                if (!hourlyRates.isNullOrEmpty()) {
                    for (j in hourlyRates.indices) {
                        if (region.slot_matched == hourlyRates[j]?.id) {
                            return j
                        }
                    }
                }
            }
        }
        return 0
    }

    /**
     * Get fare + time + distance text for hourly region.
     * Returns something like: "120 SAR • 2.0 hrs • 50 KMS"
     */
    fun getHourlyFareText(context: Context, region: Region, currency: String): String {
        val cityHourlyRates = loadHourlyRates(context)
        if (cityHourlyRates.isNullOrEmpty()) return ""

        for (rate in cityHourlyRates) {
            if (rate?.regionId == region.regionId) {
                val hourlyRates = rate?.hourlyRate
                if (!hourlyRates.isNullOrEmpty()) {
                    val pos = region.hourlyPos
                    if (pos in hourlyRates.indices) {
                        val hr = hourlyRates[pos]
                        return "${hr?.fare} $currency • ${convertHoursToMinutes(context, hr?.hours ?: 0.0)} • ${hr?.maxDistance} ${context.getString(R.string.km)}"
                    }
                }
                break
            }
        }
        return ""
    }

    /**
     * Get the hourly time display and update region's slot data.
     * Returns the hours value as Double and sets slot_hour, slot_fare, slot_matched on region.
     */
    fun getHourlyTimeAndUpdateSlot(context: Context, region: Region, useSelectedSlot: Boolean = false): Double {
        val cityHourlyRates = loadHourlyRates(context)
        if (cityHourlyRates.isNullOrEmpty()) return 0.0

        for (rate in cityHourlyRates) {
            if (rate?.regionId == region.regionId) {
                val hourlyRates = rate?.hourlyRate
                if (!hourlyRates.isNullOrEmpty()) {
                    val pos = region.hourlyPos
                    if (pos in hourlyRates.indices) {
                        val hr = hourlyRates[pos]
                        region.slot_hour = hr?.hours.toString()
                        region.slot_fare = hr?.fare.toString()
                        if (useSelectedSlot) {
                            region.selected_slot_matched = hr?.id
                        } else {
                            region.slot_matched = hr?.regionId
                        }
                        return hr?.hours ?: 0.0
                    }
                }
                break
            }
        }
        return 0.0
    }

    /**
     * Get the total number of hourly rate options for a region.
     */
    fun getHourlyRateSize(context: Context, region: Region): Int {
        val cityHourlyRates = loadHourlyRates(context)
        if (cityHourlyRates.isNullOrEmpty()) return 0

        for (rate in cityHourlyRates) {
            if (rate?.regionId == region.regionId) {
                return rate?.hourlyRate?.size ?: 0
            }
        }
        return 0
    }

    /**
     * Convert decimal hours to readable time string.
     */
    fun convertHoursToMinutes(context: Context, hours: Double): String {
        return if (hours < 1.0) {
            val minutes = (hours * 60).toInt()
            if (minutes > 1) "$minutes ${context.getString(R.string.mins)}"
            else "$minutes ${context.getString(R.string.min)}"
        } else {
            "$hours ${context.getString(R.string.hrs)}"
        }
    }

    /**
     * Pre-compute all hourly display data for a region and set transient fields.
     * Call this after changing hourlyPos or whenever the list needs refreshing.
     */
    fun computeHourlyDisplayData(context: Context, region: Region, currency: String, useSelectedSlot: Boolean = false) {
        if (!region.isHourly) return

        val fareText = getHourlyFareText(context, region, currency)
        region.houry_fare_text = fareText

        val hours = getHourlyTimeAndUpdateSlot(context, region, useSelectedSlot)
        val timeDisplay = convertHoursToMinutes(context, hours)

        // Store computed values on transient fields (we'll add these to Region or use tags)
        // For now, set the text fields that the composable reads
        region.hourlyTimeDisplay = timeDisplay
        region.hourlyFareText = fareText

        // Description text
        when (region.isIncreaseDec) {
            1 -> {
                region.hourlyDescText = region.houry_fare_desc ?: ""
            }
            2 -> {
                region.hourlyDescText = region.max_houry_error_message ?: ""
            }
            else -> {
                region.hourlyDescText = region.houry_fare_desc ?: ""
            }
        }
    }

    private fun loadHourlyRates(context: Context): ArrayList<CityHourlyRate?>? {
        val gsonList = GsonBuilder().create()
        return try {
            gsonList.fromJson(
                Preferences.get(context, Preferences.HOURLY_LIST),
                object : TypeToken<MutableList<CityHourlyRate?>?>() {}.type
            )
        } catch (e: Exception) {
            null
        }
    }
}
