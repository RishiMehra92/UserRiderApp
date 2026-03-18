package com.inride.client.presentation.changelocation

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class EstimateFairModel {

    @SerializedName("flag")
    @Expose
    var flag: Int? = null

    @SerializedName("message")
    @Expose
    var message: String? = null

    @SerializedName("newFare")
    @Expose
    var newFare: Double? = null

    @SerializedName("oldFare")
    @Expose
    var oldFare: Double? = null

    @SerializedName("pool_fare_id")
    @Expose
    var poolFareId: Int? = null

    @SerializedName("old_pool_fare_id")
    @Expose
    var oldPoolFareId: Int? = null
}
