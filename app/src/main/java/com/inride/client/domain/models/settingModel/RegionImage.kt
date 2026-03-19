package com.inride.client.domain.models.settingModel

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class RegionImage(
    @SerializedName("region_id") @Expose var regionId: Int? = null,
    @SerializedName("images") @Expose var images: Images? = null
)
