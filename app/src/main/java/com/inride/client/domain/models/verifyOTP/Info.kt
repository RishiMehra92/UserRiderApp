package com.inride.client.domain.models.verifyOTP

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class Info(
    @SerializedName("URL") @Expose var url: String? = null
)
