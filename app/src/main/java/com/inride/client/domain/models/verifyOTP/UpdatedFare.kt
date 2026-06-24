package com.inride.client.domain.models.verifyOTP

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class UpdatedFare(
    @SerializedName("raisedBy") @Expose var raisedBy: Int? = null,
    @SerializedName("message") @Expose var message: String? = null,
    @SerializedName("fare") @Expose var fare: String? = null
)
