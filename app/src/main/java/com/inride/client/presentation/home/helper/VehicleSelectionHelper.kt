package com.inride.client.presentation.home.helper

import android.view.View
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.inride.client.domain.models.regionfare.Region
import com.inride.client.presentation.home.HomeActivityNew
import com.inride.client.presentation.home.ui.VehicleRegionHelper
import com.inride.client.presentation.home.ui.VehicleRegionListCallbacks

class VehicleSelectionHelper(private val activity: HomeActivityNew) {

    fun createVehicleListCallbacks(isSecondList: Boolean): VehicleRegionListCallbacks {
        return VehicleRegionListCallbacks(
            onRegionSelected = { index -> handleRegionSelected(index, isSecondList) },
            onInfoClick = { region, isHourly ->
                // Show Compose region detail bottom sheet
                activity.regionDetailSheetRegion = region
                activity.regionDetailSheetIsHourly = isHourly
            },
            onFareAdjustClick = { region ->
                activity.gotoOfferFareActivity(region)
            },
            onHourlyIncrement = { index -> handleHourlyIncrement(index, isSecondList) },
            onHourlyDecrement = { index -> handleHourlyDecrement(index, isSecondList) },
            onExpandBottomSheet = {
                // Expand to full vehicle list (75% max height)
                activity.behaviorConfirm?.state = BottomSheetBehavior.STATE_EXPANDED
            }
        )
    }

    fun handleRegionSelected(index: Int, isSecondList: Boolean) {
        // Unified sheet always uses the main regions list
        @Suppress("UNCHECKED_CAST")
        val targetList = (activity.regions as? ArrayList<Region>) ?: return

        if (index in targetList.indices && targetList[index].isSelected) {
            // Already selected — open Compose vehicle detail bottom sheet
            val region = targetList[index]
            activity.regionDetailSheetRegion = region
            activity.regionDetailSheetIsHourly = region.isHourly
            return
        }

        activity.regions.filterNotNull().forEach { it.isSelected = false }
        activity.Oldregions.filterNotNull().forEach { it.isSelected = false }
        activity.Secondregions.filterNotNull().forEach { it.isSelected = false }

        if (index in targetList.indices) {
            targetList[index].isSelected = true
            
            // Sync selection state to other lists
            activity.Oldregions.getOrNull(index)?.isSelected = true
            activity.Secondregions.getOrNull(index)?.isSelected = true
            
            activity.changeConfirmButtonName(targetList[index].regionName)
            MarkerHelper().changeTimeInMarkerRegion(
                "1",
                @Suppress("UNCHECKED_CAST")
                (activity.regions as? MutableList<Region?>),
                index,
                activity.sourceLatitude,
                activity.sourceLongitude,
                activity.destinationLatitude,
                activity.destinationLongitude,
                activity.isScheduleON,
                activity.scheduleDateTime,
                activity.mMap,
                activity,
                activity.markersCustomers,
                activity.layoutInflater
            )
        }
        activity.refreshVehicleLists()
    }

    fun handleHourlyIncrement(index: Int, isSecondList: Boolean) {
        val targetList = if (isSecondList) activity.Secondregions else activity.regions
        val region = targetList.getOrNull(index) ?: return
        if (region.hourlyPos < VehicleRegionHelper.getHourlyRateSize(activity, region) - 1) {
            region.hourlyPos = region.hourlyPos + 1
            VehicleRegionHelper.computeHourlyDisplayData(activity, region, activity.mCurrency ?: "")
            activity.refreshVehicleLists()
        }
    }

    fun handleHourlyDecrement(index: Int, isSecondList: Boolean) {
        val targetList = if (isSecondList) activity.Secondregions else activity.regions
        val region = targetList.getOrNull(index) ?: return
        if (region.hourlyPos > 0) {
            region.hourlyPos = region.hourlyPos - 1
            VehicleRegionHelper.computeHourlyDisplayData(activity, region, activity.mCurrency ?: "")
            activity.refreshVehicleLists()
        }
    }
}
