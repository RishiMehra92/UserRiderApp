package com.inride.client.domain.models.RideResponse

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class Discount(
    @SerializedName("key") @Expose var key: String? = null,
    @SerializedName("value") @Expose var value: Int? = null
)
