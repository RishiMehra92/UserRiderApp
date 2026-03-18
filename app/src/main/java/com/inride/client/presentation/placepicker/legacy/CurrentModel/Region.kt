package com.inride.client.presentation.placepicker.legacy.CurrentModel

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class Region {
    @SerializedName("region_name")
    @Expose
    var regionName: String? = null

    @SerializedName("vehicle_type")
    @Expose
    var vehicleType: Int? = null

    @SerializedName("region_id")
    @Expose
    var regionId: Int? = null
}
