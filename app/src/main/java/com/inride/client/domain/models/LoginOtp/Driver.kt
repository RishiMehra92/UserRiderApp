package com.inride.client.domain.models.LoginOtp

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class Driver(
    @SerializedName("driver_id")
    @Expose
    var driverId: Int? = null,

    @SerializedName("user_name")
    @Expose
    var userName: String? = null,

    @SerializedName("latitude")
    @Expose
    var latitude: Double? = null,

    @SerializedName("longitude")
    @Expose
    var longitude: Double? = null,

    @SerializedName("vehicle_type")
    @Expose
    var vehicleType: Int? = null,

    @SerializedName("bearing")
    @Expose
    var bearing: Double? = null,

    @SerializedName("operator_id")
    @Expose
    var operatorId: Int? = null,

    @SerializedName("city_id")
    @Expose
    var cityId: Int? = null,

    @SerializedName("battery_percentage")
    @Expose
    var batteryPercentage: Int? = null,

    @SerializedName("distance")
    @Expose
    var distance: Double? = null,

    @SerializedName("region_ids")
    @Expose
    var regionIds: List<Any>? = null
)
