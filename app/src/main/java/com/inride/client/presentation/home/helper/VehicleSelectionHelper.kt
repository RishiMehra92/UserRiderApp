package com.inride.client.presentation.home.helper

import android.view.View
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.inride.client.Models.regionfare.Region
import com.inride.client.common.MyBottomSheetDialog
import com.inride.client.presentation.home.HomeActivityNew
import com.inride.client.presentation.home.ui.VehicleRegionHelper
import com.inride.client.presentation.home.ui.VehicleRegionListCallbacks

class VehicleSelectionHelper(private val activity: HomeActivityNew) {

    fun createVehicleListCallbacks(isSecondList: Boolean): VehicleRegionListCallbacks {
        return VehicleRegionListCallbacks(
            onRegionSelected = { index -> handleRegionSelected(index, isSecondList) },
            onInfoClick = { region, isHourly ->
                val dialog = MyBottomSheetDialog.newInstance(region, isHourly)
                dialog.show(activity.supportFragmentManager, "RegionInfoDialog")
            },
            onFareAdjustClick = { region ->
                activity.gotoOfferFareActivity(region)
            },
            onHourlyIncrement = { index -> handleHourlyIncrement(index, isSecondList) },
            onHourlyDecrement = { index -> handleHourlyDecrement(index, isSecondList) },
            onExpandBottomSheet = {
                activity.behaviorConfirm?.state = BottomSheetBehavior.STATE_EXPANDED
            }
        )
    }

    fun handleRegionSelected(index: Int, isSecondList: Boolean) {
        val targetList = if (isSecondList) {
            @Suppress("UNCHECKED_CAST")
            (activity.Secondregions as? ArrayList<Region>) ?: return
        } else {
            if (activity.behaviorConfirm?.state == BottomSheetBehavior.STATE_EXPANDED) {
                @Suppress("UNCHECKED_CAST")
                (activity.Oldregions as? ArrayList<Region>) ?: return
            } else {
                @Suppress("UNCHECKED_CAST")
                (activity.regions as? ArrayList<Region>) ?: return
            }
        }

        activity.regions.filterNotNull().forEach { it.isSelected = false }
        activity.Oldregions.filterNotNull().forEach { it.isSelected = false }
        activity.Secondregions.filterNotNull().forEach { it.isSelected = false }

        if (index in targetList.indices) {
            targetList[index].isSelected = true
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
