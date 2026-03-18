package com.inride.client.domain.models.settingModel

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class CityHourlyRate {
    @SerializedName("region_id")
    @Expose
    var regionId: Int? = null

    @SerializedName("hourly_rate")
    @Expose
    var hourlyRate: MutableList<HourlyRate?>? = null

    var isSelected: Boolean = false
    var isBusy: Boolean = false
    var nearestDriverEta: Int? = null
}