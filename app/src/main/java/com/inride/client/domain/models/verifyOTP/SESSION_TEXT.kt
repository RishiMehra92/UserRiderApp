package com.inride.client.domain.models.verifyOTP

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class SESSION_TEXT(
    @SerializedName("OFFER_YOUR_FARE") @Expose var OFFER_YOUR_FARE: String? = null,
    @SerializedName("RECOMMENDED_FARE") @Expose var RECOMMENDED_FARE: String? = null,
    @SerializedName("FARE_INCREASE") @Expose var FARE_INCREASE: String? = null
)
