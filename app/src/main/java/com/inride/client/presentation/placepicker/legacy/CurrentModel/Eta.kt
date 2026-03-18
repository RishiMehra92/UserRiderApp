package com.inride.client.presentation.placepicker.legacy.CurrentModel

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class Eta {
    @SerializedName("ride_distance")
    @Expose
    var rideDistance: Double? = null

    @SerializedName("ride_time")
    @Expose
    var rideTime: Double? = null

    @SerializedName("fare")
    @Expose
    var fare: Int? = null
}
