package com.inride.client.domain.models.verifyOTP

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class ForceUpdate(
    @SerializedName("title") @Expose var title: String? = null,
    @SerializedName("text") @Expose var text: String? = null,
    @SerializedName("is_force") @Expose var is_force: Int? = null,
    @SerializedName("cur_version") @Expose var cur_version: Int? = null,
    @SerializedName("link") @Expose var link: String? = null
)
