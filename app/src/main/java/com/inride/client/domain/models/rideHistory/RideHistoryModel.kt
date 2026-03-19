package com.inride.client.domain.models.rideHistory

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class RideHistoryModel(
    @SerializedName("flag") @Expose var flag: Int? = null,
    @SerializedName("message") @Expose var message: String? = null,
    @SerializedName("data") @Expose var data: List<Datum>? = null
)
