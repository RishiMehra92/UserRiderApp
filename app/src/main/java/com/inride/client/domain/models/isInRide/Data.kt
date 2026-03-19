package com.inride.client.domain.models.isInRide

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class Data(
    @SerializedName("isInRide") @Expose var isInRide: Boolean? = null,
    @SerializedName("engagement_id") @Expose var engagementId: Int? = null
)
