package com.inride.client.presentation.placepicker.legacy.CurrentModel

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class MatchCity {
    @SerializedName("city_id")
    @Expose
    var cityId: Int? = null

    @SerializedName("city_name")
    @Expose
    var cityName: String? = null

    @SerializedName("currency")
    @Expose
    var currency: String? = null

    @SerializedName("latitude")
    @Expose
    var latitude: Double? = null

    @SerializedName("longitude")
    @Expose
    var longitude: Double? = null

    @SerializedName("max_distance_threshold")
    @Expose
    var maxDistanceThreshold: Int? = null
}
