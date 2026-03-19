package com.inride.client.domain.models.verifyOTP

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class ReverseApiPriority(
    @SerializedName("priorityOrder") @Expose var priorityOrder: Int? = null,
    @SerializedName("mapName") @Expose var mapName: String? = null,
    @SerializedName("info") @Expose var info: Info__1? = null
)
