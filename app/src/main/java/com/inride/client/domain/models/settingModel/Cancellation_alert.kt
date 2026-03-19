package com.inride.client.domain.models.settingModel

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class Cancellation_alert(
    @SerializedName("amount") @Expose var amount: Int? = null,
    @SerializedName("time") @Expose var time: Int? = null
)
