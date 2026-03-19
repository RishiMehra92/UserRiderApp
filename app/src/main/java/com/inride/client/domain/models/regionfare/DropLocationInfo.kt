package com.inride.client.domain.models.regionfare

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class DropLocationInfo(
    @SerializedName("eta") @Expose var eta: Int? = null,
    @SerializedName("distance") @Expose var distance: String? = null
)
