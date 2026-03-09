package com.inride.client.presentation.home.ui

import android.content.Context
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.rememberNestedScrollInteropConnection
import com.google.common.reflect.TypeToken
import com.google.gson.GsonBuilder
import com.inride.client.Models.regionfare.Region
import com.inride.client.Models.settingModel.CityHourlyRate
import com.inride.client.R
import com.inride.client.common.Preferences

/**
 * Callbacks interface for vehicle region list events.
 * Replaces the tightly-coupled (mContext as HomeActivityNew) pattern.
 */
data class VehicleRegionListCallbacks(
    val onRegionSelected: (index: Int) -> Unit = {},
    val onInfoClick: (region: Region, isHourly: Boolean) -> Unit = { _, _ -> },
    val onFareAdjustClick: (region: Region) -> Unit = {},
    val onHourlyIncrement: (index: Int) -> Unit = {},
    val onHourlyDecrement: (index: Int) -> Unit = {},
    val onExpandBottomSheet: () -> Unit = {}
)

/**
 * LazyColumn-based vehicle list replacing both VehiclesRegionAdapter and VehiclesSecondRegionAdapter.
 *
 * @param regions The list of regions to display.
 * @param currency Currency string (e.g., "SAR").
 * @param isScheduleOn Whether scheduled ride mode is on.
 * @param maxItems Max items to show (use 3 for second/collapsed list, Int.MAX_VALUE for full list).
 * @param isSecondList If true, position 2 triggers bottom sheet expand instead of selection.
 * @param callbacks All event callbacks.
 * @param modifier Optional modifier.
 */
@Composable
fun VehicleRegionList(
    regions: List<Region>,
    currency: String,
    isScheduleOn: Boolean,
    maxItems: Int = Int.MAX_VALUE,
    isSecondList: Boolean = false,
    callbacks: VehicleRegionListCallbacks = VehicleRegionListCallbacks(),
    modifier: Modifier = Modifier
) {
    val displayRegions = if (maxItems < regions.size) regions.take(maxItems) else regions

    // nestedScroll interop ensures LazyColumn scroll works properly inside BottomSheetBehavior
    val nestedScrollInterop = rememberNestedScrollInteropConnection()

    LazyColumn(
        modifier = modifier
            .fillMaxWidth()
            .nestedScroll(nestedScrollInterop)
    ) {
        itemsIndexed(displayRegions) { index, region ->
            VehicleRegionItem(
                region = region,
                currency = currency,
                isScheduleOn = isScheduleOn,
                isSelected = region.isSelected,
                isBusy = region.busy,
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
                    if (isSecondList && index == 2) {
                        callbacks.onExpandBottomSheet()
                    } else {
                        callbacks.onRegionSelected(index)
                    }
                },
                onInfoClick = {
                    callbacks.onInfoClick(region, region.isHourly)
                },
                onFareAdjustClick = {
                    if (region.isSelected) {
                        callbacks.onFareAdjustClick(region)
                    }
                },
                onHourlyIncrement = {
                    callbacks.onHourlyIncrement(index)
                },
                onHourlyDecrement = {
                    callbacks.onHourlyDecrement(index)
                }
            )
        }
    }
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
