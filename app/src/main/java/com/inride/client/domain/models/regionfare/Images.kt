package com.inride.client.domain.models.regionfare

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class Images(
    @SerializedName("history_icon") @Expose var historyIcon: String? = null
)
