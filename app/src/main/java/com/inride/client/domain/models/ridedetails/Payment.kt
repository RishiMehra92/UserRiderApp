package com.inride.client.domain.models.ridedetails

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class Payment(
    @SerializedName("lable") @Expose var lable: String? = null,
    @SerializedName("amount") @Expose var amount: String? = null
)
