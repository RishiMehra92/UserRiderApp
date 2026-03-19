package com.inride.client.domain.models.supportchat

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class SupportHistoryModel(
    @SerializedName("flag") @Expose var flag: Int? = null,
    @SerializedName("message") @Expose var message: String? = null,
    @SerializedName("data") @Expose var data: Data? = null
)
