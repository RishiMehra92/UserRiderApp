package com.inride.client.domain.models.LoginOtp

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class Cancellation(
    @SerializedName("message")
    @Expose
    var message: String? = null,

    @SerializedName("reasons")
    @Expose
    var reasons: List<String>? = null,

    @SerializedName("addn_reason")
    @Expose
    var addnReason: String? = null
)
