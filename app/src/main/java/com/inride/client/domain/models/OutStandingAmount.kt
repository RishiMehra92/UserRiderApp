package com.inride.client.domain.models

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class OutStandingAmount(
    @SerializedName("message")
    @Expose
    var message: String? = null,

    @SerializedName("timer")
    @Expose
    var timer: String? = null,

    @SerializedName("amount")
    @Expose
    var amount: String? = null
)
