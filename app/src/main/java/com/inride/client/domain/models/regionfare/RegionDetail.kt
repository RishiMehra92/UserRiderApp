package com.inride.client.domain.models.regionfare

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class RegionDetail(
    @SerializedName("key") @Expose var key: String? = null,
    @SerializedName("value") @Expose var value: String? = null,
    @SerializedName("type") @Expose var type: Int? = null
)
