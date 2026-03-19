package com.inride.client.domain.models.settingModel

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class RecommendedFare(
    @SerializedName("title") @Expose var title: String? = null,
    @SerializedName("desc") @Expose var desc: String? = null
)
