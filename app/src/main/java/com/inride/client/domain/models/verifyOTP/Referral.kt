package com.inride.client.domain.models.verifyOTP

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class Referral(
    @SerializedName("title") @Expose var title: String? = null,
    @SerializedName("description") @Expose var description: String? = null
)
