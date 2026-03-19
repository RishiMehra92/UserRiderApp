package com.inride.client.domain.models.hometab

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class HomeTabListModel(
    @SerializedName("flag") @Expose var flag: Int? = null,
    @SerializedName("message") @Expose var message: String? = null,
    @SerializedName("data") @Expose var data: kotlin.collections.List<Datum>? = null
)
