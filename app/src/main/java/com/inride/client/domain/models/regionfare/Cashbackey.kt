package com.inride.client.domain.models.regionfare

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class Cashbackey(
    @SerializedName("key") @Expose var key: String? = null,
    @SerializedName("values") @Expose var values: String? = null
)
