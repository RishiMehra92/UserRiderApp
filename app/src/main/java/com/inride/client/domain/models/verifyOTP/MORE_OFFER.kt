package com.inride.client.domain.models.verifyOTP

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class MORE_OFFER(
    @SerializedName("DINNOT") @Expose var DINNOT: String? = null,
    @SerializedName("WE_RECOMMENT") @Expose var WE_RECOMMENT: String? = null,
    @SerializedName("GETMORE_OFFER") @Expose var GETMORE_OFFER: String? = null,
    @SerializedName("CHANGE_FARE") @Expose var CHANGE_FARE: String? = null,
    @SerializedName("CANCEL_REQUEST") @Expose var CANCEL_REQUEST: String? = null
)
