package com.inride.client.domain.models.rideHistory

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class Datum(
    @SerializedName("key") @Expose var key: String? = null,
    @SerializedName("data") @Expose var data: List<Datum__1>? = null
)
