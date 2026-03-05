package com.inride.client.presentation.home.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.inride.client.Models.regionfare.Driver
import com.inride.client.Models.regionfare.Region
import com.inride.client.Models.regionfare.RegionFareModel
import com.inride.client.Models.settingModel.CityHourlyRate
import com.inride.client.presentation.home.repository.RideRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class RideViewModel @Inject constructor(
    private val rideRepository: RideRepository
) : ViewModel() {

    // Region data
    val regions: ArrayList<Region?> = ArrayList()
    val oldRegions: ArrayList<Region?> = ArrayList()
    val secondRegions: ArrayList<Region?> = ArrayList()
    var regionHourlyRate: ArrayList<CityHourlyRate?>? = ArrayList()

    // Driver data
    val driverList: ArrayList<Driver?> = ArrayList()

    // Ride state
    private val _regionFareResponse = MutableLiveData<RegionFareModel?>()
    val regionFareResponse: LiveData<RegionFareModel?> = _regionFareResponse

    var sourceLatitude: Double = 0.0
    var destinationLatitude: Double = 0.0
    var sourceLongitude: Double = 0.0
    var destinationLongitude: Double = 0.0
    var rideTime: String = ""
    var rideDistance: String = ""
    var mCurrency: String? = null
    var isToLong: Boolean = false
    var isPromoVisible: Boolean = false
    var isOfferFareShow: Boolean = false

    // Schedule state
    var isScheduleON: Boolean = false
    var scheduleDateTime: String = ""
    var scheduleDateTimeFormate: String = ""

    // Payment
    var paymentPreference: String? = ""
    var appliedPromo: Int = 0

    fun setRegionFare(response: RegionFareModel?) {
        _regionFareResponse.value = response
    }

    fun clearRegions() {
        regions.clear()
        oldRegions.clear()
        secondRegions.clear()
    }

    fun populateRegions(response: RegionFareModel) {
        if (oldRegions.isEmpty()) {
            for (i in response.regions.indices) {
                oldRegions.add(i, response.regions[i])
                regions.add(i, response.regions[i])
            }
            for (i in response.regions.indices) {
                if (i <= 1) {
                    secondRegions.add(i, response.regions[i])
                }
            }
        }
    }

    fun updateRegionsFromResponse(responseRegions: List<Region>) {
        updateRegionList(regions, responseRegions)
        updateRegionList(oldRegions, responseRegions)
        updateRegionList(secondRegions, responseRegions)
    }

    private fun updateRegionList(targetList: ArrayList<Region?>, responseRegions: List<Region>) {
        if (targetList.isEmpty()) return
        for (i in targetList.indices) {
            val regId = targetList[i]?.regionId ?: continue
            val isOldSelected = targetList[i]?.isSelected ?: false
            for (j in responseRegions.indices) {
                if (regId == responseRegions[j].regionId) {
                    targetList[i]?.isSelected = isOldSelected
                    targetList[i]?.rideTime = responseRegions[j].rideTime
                    targetList[i]?.maxPeople = responseRegions[j].maxPeople
                    targetList[i]?.fare = responseRegions[j].fare
                    targetList[i]?.minFare = responseRegions[j].minFare
                    targetList[i]?.maxFare = responseRegions[j].maxFare
                    targetList[i]?.promo_applied = responseRegions[j].promo_applied
                    targetList[i]?.after_promo_fare = responseRegions[j].after_promo_fare ?: 0.0
                    val driverEta = responseRegions[j].nearestDriverEta
                    targetList[i]?.isBusy = driverEta == 0
                    targetList[i]?.nearestDriverEta = driverEta
                }
            }
        }
    }
}